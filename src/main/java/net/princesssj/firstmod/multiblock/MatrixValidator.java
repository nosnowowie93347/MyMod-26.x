package net.princesssj.firstmod.multiblock;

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

/**
 * Checks whether the blocks around a controller form a valid matrix:
 * a hollow box (MIN_SIZE..MAX_SIZE on each side) with casing on every edge,
 * casing/glass/ports/the controller on the faces, and only cells, providers
 * or air inside.
 */
public final class MatrixValidator {
    public static final int MIN_SIZE = 3;
    public static final int MAX_SIZE = 18;

    public enum Status { FORMED, INVALID, NOT_LOADED }

    public record Result(Status status, String message, BlockPos min, BlockPos max,
                         int cells, int providers, List<BlockPos> ports) {

        public static Result invalid(String message) {
            return new Result(Status.INVALID, message, BlockPos.ZERO, BlockPos.ZERO, 0, 0, List.of());
        }

        static Result notLoaded() {
            return new Result(Status.NOT_LOADED, "Part of the structure isn't loaded", BlockPos.ZERO, BlockPos.ZERO, 0, 0, List.of());
        }

        public boolean formed() {
            return status == Status.FORMED;
        }
    }

    private MatrixValidator() {}

    public static Result validate(Level level, BlockPos controllerPos) {
        // ---- 1. Flood-fill across wall blocks to find the bounding box.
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

            // Bailing out here also keeps the flood-fill from running forever
            // if someone builds a giant wall of casing.
            if (maxX - minX >= MAX_SIZE || maxY - minY >= MAX_SIZE || maxZ - minZ >= MAX_SIZE) {
                return Result.invalid("Bigger than " + MAX_SIZE + " blocks on a side (or touching other matrix blocks)");
            }

            for (Direction dir : Direction.values()) {
                BlockPos next = p.relative(dir);
                if (visited.contains(next)) continue;
                if (!level.isLoaded(next)) return Result.notLoaded();
                MatrixPartType type = typeOf(level.getBlockState(next));
                if (type != null && type.isShell()) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        if (maxX - minX + 1 < MIN_SIZE || maxY - minY + 1 < MIN_SIZE || maxZ - minZ + 1 < MIN_SIZE) {
            return Result.invalid("Must be at least " + MIN_SIZE + "x" + MIN_SIZE + "x" + MIN_SIZE);
        }

        // ---- 2. Check every block in the box.
        int cells = 0, providers = 0, controllers = 0;
        List<BlockPos> ports = new ArrayList<>();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    pos.set(x, y, z);
                    int outerSides = (x == minX || x == maxX ? 1 : 0)
                                   + (y == minY || y == maxY ? 1 : 0)
                                   + (z == minZ || z == maxZ ? 1 : 0);
                    BlockState state = level.getBlockState(pos);
                    MatrixPartType type = typeOf(state);

                    if (outerSides >= 2) {
                        // Edge or corner
                        if (type != MatrixPartType.CASING) {
                            return Result.invalid("Edges and corners must be casing (" + pos.toShortString() + ")");
                        }
                    } else if (outerSides == 1) {
                        // Face
                        if (type == null || !type.isShell()) {
                            return Result.invalid("Gap in the wall at " + pos.toShortString());
                        }
                        if (type == MatrixPartType.CONTROLLER) controllers++;
                        if (type == MatrixPartType.PORT) ports.add(pos.immutable());
                    } else {
                        // Interior
                        if (type == MatrixPartType.CELL) cells++;
                        else if (type == MatrixPartType.PROVIDER) providers++;
                        else if (!state.isAir()) {
                            return Result.invalid("Only cells, providers or air can go inside (" + pos.toShortString() + ")");
                        }
                    }
                }
            }
        }

        if (controllers != 1) {
            return Result.invalid("Needs exactly one controller (found " + controllers + ")");
        }
        if (cells == 0) {
            return Result.invalid("Needs at least one energy cell inside");
        }

        return new Result(Status.FORMED, "Formed",
                new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ),
                cells, providers, List.copyOf(ports));
    }

    @Nullable
    private static MatrixPartType typeOf(BlockState state) {
        return state.getBlock() instanceof MatrixPart part ? part.getMatrixPartType() : null;
    }
}
