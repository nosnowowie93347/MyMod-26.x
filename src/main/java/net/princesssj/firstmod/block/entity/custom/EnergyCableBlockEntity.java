package net.princesssj.firstmod.block.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.princesssj.firstmod.block.custom.ConnectionMode;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class EnergyCableBlockEntity extends BlockEntity {
    public static final int MAX_TRANSFER = 15000;

    public int getMaxTransfer() {
        return MAX_TRANSFER;
    }

    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(100000, MAX_TRANSFER, MAX_TRANSFER) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            super.onEnergyChanged(previousAmount);
            EnergyCableBlockEntity.this.setChanged();
        }
    };

    private final Map<Direction, ConnectionMode> sideModes = new EnumMap<>(Direction.class);
    private final Map<Direction, SidedCableEnergyHandler> sidedHandlers = new EnumMap<>(Direction.class);
    private @Nullable Direction lastReceivedFrom = null;

    public EnergyCableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_CABLE_BE.get(), pos, state);
        for (Direction dir : Direction.values()) {
            sideModes.put(dir, ConnectionMode.NORMAL);
            sidedHandlers.put(dir, new SidedCableEnergyHandler(dir));
        }
    }

    public ConnectionMode getSideMode(Direction side) {
        return sideModes.getOrDefault(side, ConnectionMode.NORMAL);
    }

    public ConnectionMode cycleSideMode(Direction side) {
        ConnectionMode next = getSideMode(side).next();
        sideModes.put(side, next);
        setChanged();
        return next;
    }

    public @Nullable EnergyHandler getEnergyHandler(@Nullable Direction side) {
        if (side == null) {
            return energyStorage;
        }
        if (!getSideMode(side).isConnected()) {
            return null;
        }
        return sidedHandlers.get(side);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        // 1. Actively pull FE from any side configured to EXTRACT
        for (Direction dir : Direction.values()) {
            if (getSideMode(dir) != ConnectionMode.EXTRACT) {
                continue;
            }
            int space = energyStorage.getCapacityAsInt() - energyStorage.getAmountAsInt();
            if (space <= 0) {
                break;
            }
            EnergyHandler source = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
            if (source != null) {
                int toPull = Math.min(space, MAX_TRANSFER);
                try (Transaction transaction = Transaction.openRoot()) {
                    int extracted = source.extract(toPull, transaction);
                    if (extracted > 0) {
                        energyStorage.set(energyStorage.getAmountAsInt() + extracted);
                        lastReceivedFrom = dir;
                        transaction.commit();
                    }
                }
            }
        }

        // 2. Push stored FE to valid receivers (NORMAL or INSERT sides, excluding EXTRACT/NONE and lastReceivedFrom)
        int stored = energyStorage.getAmountAsInt();
        if (stored <= 0) {
            lastReceivedFrom = null;
            return;
        }

        List<EnergyHandler> targets = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (dir == lastReceivedFrom) {
                continue;
            }
            ConnectionMode mode = getSideMode(dir);
            if (mode != ConnectionMode.NORMAL && mode != ConnectionMode.INSERT) {
                continue;
            }
            EnergyHandler neighbor = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(dir), dir.getOpposite());
            if (neighbor != null) {
                targets.add(neighbor);
            }
        }

        if (!targets.isEmpty()) {
            int perTarget = Math.max(1, Math.min(stored, MAX_TRANSFER) / targets.size());
            for (EnergyHandler target : targets) {
                int current = energyStorage.getAmountAsInt();
                if (current <= 0) break;

                int toSend = Math.min(current, perTarget);
                try (Transaction transaction = Transaction.openRoot()) {
                    int accepted = target.insert(toSend, transaction);
                    if (accepted > 0) {
                        energyStorage.set(current - accepted);
                        transaction.commit();
                    }
                }
            }
        }

        lastReceivedFrom = null;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putChild("energy", energyStorage);
        for (Direction dir : Direction.values()) {
            output.putString("mode_" + dir.getName(), getSideMode(dir).getSerializedName());
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("energy").ifPresent(energyStorage::deserialize);
        for (Direction dir : Direction.values()) {
            String saved = input.getStringOr("mode_" + dir.getName(), ConnectionMode.NORMAL.getSerializedName());
            for (ConnectionMode mode : ConnectionMode.values()) {
                if (mode.getSerializedName().equals(saved)) {
                    sideModes.put(dir, mode);
                    break;
                }
            }
        }
    }

    private class SidedCableEnergyHandler implements EnergyHandler {
        private final Direction side;

        private SidedCableEnergyHandler(Direction side) {
            this.side = side;
        }

        @Override
        public long getAmountAsLong() {
            return energyStorage.getAmountAsLong();
        }

        @Override
        public long getCapacityAsLong() {
            return energyStorage.getCapacityAsLong();
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            ConnectionMode mode = getSideMode(side);
            // INSERT-only and NONE sides reject external machines pushing into the cable
            if (mode == ConnectionMode.INSERT || mode == ConnectionMode.NONE) {
                return 0;
            }
            int inserted = energyStorage.insert(amount, transaction);
            if (inserted > 0) {
                lastReceivedFrom = side;
            }
            return inserted;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            ConnectionMode mode = getSideMode(side);
            // EXTRACT-only and NONE sides reject external machines pulling from the cable
            if (mode == ConnectionMode.EXTRACT || mode == ConnectionMode.NONE) {
                return 0;
            }
            return energyStorage.extract(amount, transaction);
        }
    }
}
