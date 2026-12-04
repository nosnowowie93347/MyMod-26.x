package net.princesssj.firstmod.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.princesssj.firstmod.block.custom.IWrenchable;
import net.princesssj.firstmod.block.custom.ConnectionMode;

public class WrenchItem extends Item {
    public WrenchItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        if (state.getBlock() instanceof IWrenchable wrenchable) {
            if (!level.isClientSide()) {
                if (player != null && player.isShiftKeyDown()) {
                    // Shift + Right-Click: dismantle block cleanly into player's inventory or drop
                    Block.dropResources(state, level, pos, level.getBlockEntity(pos), player, context.getItemInHand());
                    level.removeBlock(pos, false);
                } else {
                    // Determine which arm/face of the pipe the player clicked
                    Direction targetedSide = getTargetedSide(pos, context.getClickLocation(), context.getClickedFace());
                    ConnectionMode newMode = wrenchable.cycleSideMode(level, pos, state, targetedSide);
                    if (player != null && newMode != null) {
                        player.sendOverlayMessage(
                                Component.literal("Pipe [" + targetedSide.getName() + "]: " + newMode.getSerializedName().toUpperCase())
                        );
                    }

                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    /**
     * Detects whether the player clicked one of the pipe's outer arm hitboxes
     * or the center core (falling back to the clicked face).
     */
    private static Direction getTargetedSide(BlockPos pos, Vec3 hitVec, Direction clickedFace) {
        double dx = hitVec.x - (pos.getX() + 0.5);
        double dy = hitVec.y - (pos.getY() + 0.5);
        double dz = hitVec.z - (pos.getZ() + 0.5);

        // Core extends +/- 0.25 from center (4px to 12px); clicks beyond +/- 0.25 are on an arm
        double threshold = 0.1875;
        if (Math.abs(dx) > threshold) return dx > 0 ? Direction.EAST : Direction.WEST;
        if (Math.abs(dy) > threshold) return dy > 0 ? Direction.UP : Direction.DOWN;
        if (Math.abs(dz) > threshold) return dz > 0 ? Direction.SOUTH : Direction.NORTH;

        return clickedFace;
    }
}
