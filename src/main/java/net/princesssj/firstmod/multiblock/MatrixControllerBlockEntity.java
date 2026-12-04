package net.princesssj.firstmod.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.princesssj.firstmod.block.entity.ModBlockEntities; // adjust to wherever yours lives
import net.princesssj.firstmod.energy.LongEnergyStorage;
import org.jetbrains.annotations.Nullable;
// Add these imports to MatrixControllerBlockEntity.java
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.princesssj.firstmod.menu.custom.MatrixControllerMenu;


import java.util.ArrayList;
import java.util.List;

public class MatrixControllerBlockEntity extends BlockEntity implements MenuProvider {

    /** FE stored per energy cell. */
    public static final long CELL_CAPACITY = 4_000_000_000L;
    /** FE/t (in and out, each) per energy provider. */
    public static final long PROVIDER_RATE = 128_000L;

    private final LongEnergyStorage storage = new LongEnergyStorage(0L, 0L, this::setChanged);
    private MatrixValidator.Result structure = MatrixValidator.Result.invalid("Not checked yet");
    private boolean needsValidation = true;

    public MatrixControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MATRIX_CONTROLLER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MatrixControllerBlockEntity be) {
        be.storage.resetTickBudget();
        if (be.needsValidation) {
            be.validate();
        }
    }

    private void validate() {
        if (level == null) return;
        needsValidation = false;

        MatrixValidator.Result result = MatrixValidator.validate(level, worldPosition);
        if (result.status() == MatrixValidator.Status.NOT_LOADED) {
            needsValidation = true; // try again next tick
            return;
        }

        List<BlockPos> oldPorts = structure.ports();
        structure = result;

        for (BlockPos p : oldPorts) {
            if (!result.ports().contains(p) && level.getBlockEntity(p) instanceof MatrixPortBlockEntity port) {
                port.setController(null);
            }
        }
        for (BlockPos p : result.ports()) {
            if (level.getBlockEntity(p) instanceof MatrixPortBlockEntity port) {
                port.setController(worldPosition);
            }
        }

        if (result.formed()) {
            storage.setLimits(
                    multiplySaturated(result.cells(), CELL_CAPACITY),
                    multiplySaturated(result.providers(), PROVIDER_RATE));
        }
        // When the structure breaks we leave the limits alone on purpose: dropping
        // capacity to 0 would clamp (= delete) all stored energy every time someone
        // knocks out a single casing block. Ports stop working instead, and the
        // energy is clamped only if it re-forms with fewer cells.
        setChanged();
    }

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            long energy = storage.getAmountAsLong();
            long capacity = storage.getCapacityAsLong();
            long maxTransfer = storage.getLongMaxTransfer();
            BlockPos size = structure.formed()
                    ? structure.max().subtract(structure.min()).offset(1, 1, 1)
                    : BlockPos.ZERO;

            return switch (index) {
                case 0 -> (int) (energy & 0xFFFFFFFFL);
                case 1 -> (int) (energy >>> 32);
                case 2 -> (int) (capacity & 0xFFFFFFFFL);
                case 3 -> (int) (capacity >>> 32);
                case 4 -> (int) (maxTransfer & 0xFFFFFFFFL);
                case 5 -> (int) (maxTransfer >>> 32);
                case 6 -> structure.formed() ? 1 : 0;
                case 7 -> structure.cells();
                case 8 -> structure.providers();
                case 9 -> size.getX();
                case 10 -> size.getY();
                case 11 -> size.getZ();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Client-side values are read directly from the menu's SimpleContainerData
        }

        @Override
        public int getCount() {
            return 12;
        }
    };

    private static long multiplySaturated(long a, long b) {
        try {
            return Math.multiplyExact(a, b);
        } catch (ArithmeticException e) {
            return Long.MAX_VALUE;
        }
    }

    // ---------------------------------------------------------------- Used by other classes

    public void markForRevalidation() {
        needsValidation = true;
    }

    public boolean isFormed() {
        return structure.formed();
    }

    /** The storage, or null if the structure isn't formed. */
    @Nullable
    public LongEnergyStorage getFormedStorage() {
        return structure.formed() ? storage : null;
    }

    /** Whether a block change at this position could affect this matrix. */
    boolean isAffectedBy(BlockPos changed) {
        if (structure.formed()) {
            BlockPos a = structure.min();
            BlockPos b = structure.max();
            return changed.getX() >= a.getX() - 1 && changed.getX() <= b.getX() + 1
                && changed.getY() >= a.getY() - 1 && changed.getY() <= b.getY() + 1
                && changed.getZ() >= a.getZ() - 1 && changed.getZ() <= b.getZ() + 1;
        }
        int r = MatrixValidator.MAX_SIZE;
        return Math.abs(changed.getX() - worldPosition.getX()) < r
            && Math.abs(changed.getY() - worldPosition.getY()) < r
            && Math.abs(changed.getZ() - worldPosition.getZ()) < r;
    }

    public List<Component> getStatusLines() {
        List<Component> lines = new ArrayList<>();
        if (!structure.formed()) {
            lines.add(Component.literal("Not formed: " + structure.message()));
            return lines;
        }
        BlockPos size = structure.max().subtract(structure.min()).offset(1, 1, 1);
        lines.add(Component.literal("Formed " + size.getX() + "x" + size.getY() + "x" + size.getZ()
                + " | " + structure.cells() + " cells, " + structure.providers() + " providers"));
        lines.add(Component.literal(String.format("%,d / %,d FE",
                storage.getAmountAsLong(), storage.getCapacityAsLong())));
        lines.add(Component.literal(String.format("Max I/O: %,d FE/t", storage.getLongMaxTransfer())));
        return lines;
    }

    // ---------------------------------------------------------------- Lifecycle

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel) {
            MatrixTracker.add(level, worldPosition);
            needsValidation = true;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel) {
            MatrixTracker.remove(level, worldPosition);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level instanceof ServerLevel) {
            MatrixTracker.remove(level, worldPosition);
        }
    }

    // ---------------------------------------------------------------- Saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        storage.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        storage.deserialize(input);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.firstmod.matrix_controller");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new MatrixControllerMenu(containerId, playerInventory, this, this.data);
    }
}
