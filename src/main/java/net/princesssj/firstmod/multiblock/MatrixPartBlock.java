package net.princesssj.firstmod.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Plain matrix block with no block entity: casing, glass, energy cell, energy provider.
 * Register each one with its type, e.g. p -> new MatrixPartBlock(MatrixPartType.CASING, p)
 */
public class MatrixPartBlock extends Block implements MatrixPart {
    private final MatrixPartType type;

    public MatrixPartBlock(MatrixPartType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public MatrixPartType getMatrixPartType() {
        return type;
    }

    /** Hide the faces between two matrix glass blocks, like vanilla glass does. */
    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return type == MatrixPartType.GLASS && adjacentState.is(this)
                || super.skipRendering(state, adjacentState, direction);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel && !oldState.is(state.getBlock())) {
            MatrixTracker.notifyChange(level, pos);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        MatrixTracker.notifyChange(level, pos);
    }
}
