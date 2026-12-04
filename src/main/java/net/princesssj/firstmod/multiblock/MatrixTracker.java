package net.princesssj.firstmod.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Keeps track of loaded controllers so a placed or broken matrix block can tell
 * the right controller to re-check its structure. Server side only.
 */
public final class MatrixTracker {
    private static final Map<Level, Set<BlockPos>> CONTROLLERS = new WeakHashMap<>();

    private MatrixTracker() {}

    static void add(Level level, BlockPos controllerPos) {
        CONTROLLERS.computeIfAbsent(level, l -> new HashSet<>()).add(controllerPos.immutable());
    }

    static void remove(Level level, BlockPos controllerPos) {
        Set<BlockPos> set = CONTROLLERS.get(level);
        if (set != null) set.remove(controllerPos);
    }

    /** Call whenever a matrix block is placed or removed. */
    public static void notifyChange(Level level, BlockPos changedPos) {
        Set<BlockPos> set = CONTROLLERS.get(level);
        if (set == null || set.isEmpty()) return;
        for (BlockPos controllerPos : List.copyOf(set)) {
            if (level.getBlockEntity(controllerPos) instanceof MatrixControllerBlockEntity controller
                    && controller.isAffectedBy(changedPos)) {
                controller.markForRevalidation();
            }
        }
    }
}
