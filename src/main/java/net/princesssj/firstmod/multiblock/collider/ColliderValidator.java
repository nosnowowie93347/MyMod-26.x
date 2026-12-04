package net.princesssj.firstmod.multiblock.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ColliderValidator {
    public static final int SIZE = 5;

    public enum Status { FORMED, INVALID, NOT_LOADED }

    public record Result(Status status, String message, BlockPos min, BlockPos max,
                         int coils, List<BlockPos> powerPorts, List<BlockPos> itemPorts) {
        public static Result invalid(String msg) {
            return new Result(Status.INVALID, msg, BlockPos.ZERO, BlockPos.ZERO, 0, List.of(), List.of());
        }
        static Result notLoaded() {
            return new Result(Status.NOT_LOADED, "Structure chunks not loaded", BlockPos.ZERO, BlockPos.ZERO, 0, List.of(), List.of());
        }
        public boolean formed() {
            return status == Status.FORMED;
        }
    }

    private ColliderValidator() {}

    public static Result validate(Level level, BlockPos controllerPos) {
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(controllerPos);
        queue.add(controllerPos);

        int minX = controllerPos.getX(), minY = controllerPos.getY(), minZ = controllerPos.getZ();
        int maxX = minX, maxY = minY, maxZ = minZ;

        while (!queue.isEmpty()) {
            BlockPos p = queue.poll();
            minX = Math.min(minX, p.getX()); maxX = Math.max(maxX, p.getX());
            minY = Math.min(minY, p.getY()); maxY = Math.max(maxY, p.getY());
            minZ = Math.min(minZ, p.getZ()); maxZ = Math.max(maxZ, p.getZ());

            if (maxX - minX >= SIZE || maxY - minY >= SIZE || maxZ - minZ >= SIZE) {
                return Result.invalid("Collider must be exactly 5x5x5");
            }

            for (Direction dir : Direction.values()) {
                BlockPos next = p.relative(dir);
                if (visited.contains(next)) continue;
                if (!level.isLoaded(next)) return Result.notLoaded();
                ColliderPartType type = typeOf(level.getBlockState(next));
                if (type != null && type.isShell()) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        if (maxX - minX + 1 != SIZE || maxY - minY + 1 != SIZE || maxZ - minZ + 1 != SIZE) {
            return Result.invalid("Collider must be exactly 5x5x5");
        }

        int controllers = 0, cores = 0, coils = 0;
        List<BlockPos> powerPorts = new ArrayList<>();
        List<BlockPos> itemPorts = new ArrayList<>();
        BlockPos center = new BlockPos(minX + 2, minY + 2, minZ + 2);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    int outerSides = (x == minX || x == maxX ? 1 : 0)
                            + (y == minY || y == maxY ? 1 : 0)
                            + (z == minZ || z == maxZ ? 1 : 0);
                    BlockState state = level.getBlockState(pos);
                    ColliderPartType type = typeOf(state);

                    if (outerSides >= 2) {
                        if (type != ColliderPartType.CASING) {
                            return Result.invalid("Edges and corners must be Collider Casing (" + pos.toShortString() + ")");
                        }
                    } else if (outerSides == 1) {
                        if (type == null || !type.isShell()) {
                            return Result.invalid("Gap in outer shell at " + pos.toShortString());
                        }
                        if (type == ColliderPartType.CONTROLLER) controllers++;
                        if (type == ColliderPartType.POWER_PORT) powerPorts.add(pos.immutable());
                        if (type == ColliderPartType.ITEM_PORT) itemPorts.add(pos.immutable());
                    } else {
                        if (pos.equals(center)) {
                            if (type != ColliderPartType.CORE) {
                                return Result.invalid("Center block must be a Singularity Core");
                            }
                            cores++;
                        } else if (type == ColliderPartType.COIL) {
                            coils++;
                        } else if (!state.isAir()) {
                            return Result.invalid("Invalid interior block at " + pos.toShortString());
                        }
                    }
                }
            }
        }

        if (controllers != 1) return Result.invalid("Needs exactly 1 Collider Controller");
        if (cores != 1) return Result.invalid("Needs 1 Singularity Core in the center");
        if (coils < 4) return Result.invalid("Needs at least 4 Magnetic Coils inside (found " + coils + ")");

        return new Result(Status.FORMED, "Formed",
                new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ),
                coils, List.copyOf(powerPorts), List.copyOf(itemPorts));
    }

    @Nullable
    private static ColliderPartType typeOf(BlockState state) {
        return state.getBlock() instanceof ColliderPart part ? part.getColliderPartType() : null;
    }
}
