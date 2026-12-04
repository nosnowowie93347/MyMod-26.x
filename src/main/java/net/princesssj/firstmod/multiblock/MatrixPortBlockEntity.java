package net.princesssj.firstmod.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.princesssj.firstmod.block.entity.ModBlockEntities; // adjust to wherever yours lives
import net.princesssj.firstmod.energy.LongEnergyStorage;
import net.princesssj.firstmod.energy.PortEnergyHandler;
import org.jetbrains.annotations.Nullable;

public class MatrixPortBlockEntity extends BlockEntity {
    /** Set by the controller when the structure forms. Not saved: it's re-set on every validation. */
    @Nullable
    private BlockPos controllerPos;
    private boolean outputMode;
    private final PortEnergyHandler energyHandler = new PortEnergyHandler(this::getMatrixStorage, () -> outputMode);

    public MatrixPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MATRIX_PORT.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MatrixPortBlockEntity be) {
        if (be.outputMode) {
            be.pushToNeighbors();
        }
    }

    @Nullable
    private LongEnergyStorage getMatrixStorage() {
        if (controllerPos == null || level == null) return null;
        return level.getBlockEntity(controllerPos) instanceof MatrixControllerBlockEntity controller
                ? controller.getFormedStorage()
                : null;
    }

    /** In output mode the port actively pushes energy into whatever is next to it. */
    private void pushToNeighbors() {
        LongEnergyStorage storage = getMatrixStorage();
        if (storage == null || level == null) return;

        for (Direction dir : Direction.values()) {
            if (storage.getAmountAsLong() <= 0) return;
            BlockPos targetPos = worldPosition.relative(dir);
            if (!level.isLoaded(targetPos)) continue;
            // Skip our own walls and ports, otherwise energy would just loop around.
            if (level.getBlockState(targetPos).getBlock() instanceof MatrixPart) continue;

            EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, targetPos, dir.getOpposite());
            if (target != null) {
                moveEnergy(storage, target);
            }
        }
    }

    private static void moveEnergy(EnergyHandler from, EnergyHandler to) {
        try (Transaction tx = Transaction.openRoot()) {
            // Find out how much the target will actually take. The nested
            // transaction is never committed, so this test is rolled back.
            int accepted;
            try (Transaction test = Transaction.open(tx)) {
                int offered = from.extract(Integer.MAX_VALUE, test);
                accepted = to.insert(offered, test);
            }
            if (accepted <= 0) return;

            int extracted = from.extract(accepted, tx);
            int inserted = to.insert(extracted, tx);
            if (inserted == extracted) {
                tx.commit();
            }
        }
    }

    // ---------------------------------------------------------------- Used by other classes

    public void setController(@Nullable BlockPos controllerPos) {
        this.controllerPos = controllerPos;
    }

    public PortEnergyHandler getEnergyHandler() {
        return energyHandler;
    }

    public boolean isOutputMode() {
        return outputMode;
    }

    public void toggleMode() {
        outputMode = !outputMode;
        setChanged();
    }

    // ---------------------------------------------------------------- Saving

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("OutputMode", outputMode);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        outputMode = input.getBooleanOr("OutputMode", false);
    }
}
