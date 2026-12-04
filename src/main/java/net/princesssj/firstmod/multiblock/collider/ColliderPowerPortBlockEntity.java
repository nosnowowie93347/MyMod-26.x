package net.princesssj.firstmod.multiblock.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import net.princesssj.firstmod.energy.LongEnergyStorage;
import net.princesssj.firstmod.energy.PortEnergyHandler;
import org.jetbrains.annotations.Nullable;

public class ColliderPowerPortBlockEntity extends BlockEntity {
    @Nullable
    private BlockPos controllerPos;
    private final PortEnergyHandler energyHandler = new PortEnergyHandler(this::getColliderStorage, () -> false);

    public ColliderPowerPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COLLIDER_POWER_PORT.get(), pos, state);
    }

    @Nullable
    private LongEnergyStorage getColliderStorage() {
        if (controllerPos == null || level == null) return null;
        return level.getBlockEntity(controllerPos) instanceof ColliderControllerBlockEntity controller
                ? controller.getFormedStorage()
                : null;
    }

    public void setController(@Nullable BlockPos controllerPos) {
        this.controllerPos = controllerPos;
    }

    public PortEnergyHandler getEnergyHandler() {
        return energyHandler;
    }
}
