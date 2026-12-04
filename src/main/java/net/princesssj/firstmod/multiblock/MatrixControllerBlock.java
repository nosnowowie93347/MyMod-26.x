package net.princesssj.firstmod.multiblock;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.princesssj.firstmod.block.entity.ModBlockEntities; // adjust to wherever yours lives
import org.jetbrains.annotations.Nullable;

public class MatrixControllerBlock extends BaseEntityBlock implements MatrixPart {
    public static final MapCodec<MatrixControllerBlock> CODEC = simpleCodec(MatrixControllerBlock::new);

    public MatrixControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public MatrixPartType getMatrixPartType() {
        return MatrixPartType.CONTROLLER;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MatrixControllerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level instanceof ServerLevel
                ? createTickerHelper(type, ModBlockEntities.MATRIX_CONTROLLER.get(), MatrixControllerBlockEntity::serverTick)
                : null;
    }

    /** Right-click to see whether it formed and how full it is (handy until you have a GUI). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel && level.getBlockEntity(pos) instanceof MatrixControllerBlockEntity controller) {
            if (!controller.isFormed()) {
                for (Component line : controller.getStatusLines()) {
                    player.sendSystemMessage(line);
                }
            }
            player.openMenu((MenuProvider) controller, pos);
        }
        return InteractionResult.SUCCESS;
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
