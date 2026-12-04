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
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class EnergyCableBlockEntity extends BlockEntity {
    private static final int MAX_TRANSFER = 500;

    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(1000, MAX_TRANSFER, MAX_TRANSFER) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            super.onEnergyChanged(previousAmount);
            EnergyCableBlockEntity.this.setChanged();
        }
    };

    // Per-side wrappers so we know which direction pushed energy into this cable
    private final Map<Direction, SidedCableEnergyHandler> sidedHandlers = new EnumMap<>(Direction.class);
    private @Nullable Direction lastReceivedFrom = null;

    public EnergyCableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENERGY_CABLE_BE.get(), pos, state);
        for (Direction dir : Direction.values()) {
            sidedHandlers.put(dir, new SidedCableEnergyHandler(dir));
        }
    }

    public EnergyHandler getEnergyHandler(@Nullable Direction side) {
        return side == null ? energyStorage : sidedHandlers.get(side);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        int stored = energyStorage.getAmountAsInt();
        if (stored <= 0) {
            lastReceivedFrom = null;
            return;
        }

        // Collect all valid adjacent energy receivers (excluding the side that just fed this cable)
        List<EnergyHandler> targets = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            if (dir == lastReceivedFrom) {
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
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("energy").ifPresent(energyStorage::deserialize);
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
        public int insert(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
            int inserted = energyStorage.insert(amount, transaction);
            if (inserted > 0) {
                lastReceivedFrom = side;
            }
            return inserted;
        }

        @Override
        public int extract(int amount, net.neoforged.neoforge.transfer.transaction.TransactionContext transaction) {
            return energyStorage.extract(amount, transaction);
        }
    }
}
