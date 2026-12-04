package net.princesssj.firstmod.multiblock.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class ColliderHelper {
    private ColliderHelper() {}

    public static void notifyNearbyControllers(Level level, BlockPos origin) {
        if (level.isClientSide()) return;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-5, -5, -5), origin.offset(5, 5, 5))) {
            if (level.getBlockEntity(pos) instanceof ColliderControllerBlockEntity controller) {
                controller.markForRevalidation();
            }
        }
    }
}
