package net.princesssj.firstmod.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface IWrenchable {
    @Nullable ConnectionMode cycleSideMode(Level level, BlockPos pos, BlockState state, Direction side);
}
