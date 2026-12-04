package net.princesssj.firstmod.menu.custom;

import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.princesssj.firstmod.multiblock.collider.ColliderControllerBlockEntity;

public class ColliderControllerMenu extends AbstractContainerMenu {

    public final ColliderControllerBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public ColliderControllerMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new ItemStacksResourceHandler(2), new SimpleContainerData(10));
    }

    public ColliderControllerMenu(int containerId, Inventory inv, BlockEntity entity,
                                  ItemStacksResourceHandler handler, ContainerData data) {
        super(ModMenuTypes.COLLIDER_CONTROLLER_MENU.get(), containerId);
        this.blockEntity = (ColliderControllerBlockEntity) entity;
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

        // Slot 36: Input, Slot 37: Output
        this.addSlot(new ResourceHandlerSlot(handler, handler::set, 0, 56, 38));
        this.addSlot(new ResourceHandlerSlot(handler, handler::set, 1, 116, 38) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addDataSlots(data);
    }


    public long getEnergy() { return combineLong(data.get(0), data.get(1)); }
    public long getCapacity() { return combineLong(data.get(2), data.get(3)); }
    public long getFePerTick() { return combineLong(data.get(4), data.get(5)); }
    public int getProgress() { return data.get(6); }
    public int getMaxProgress() { return data.get(7); }
    public boolean isFormed() { return data.get(8) == 1; }
    public int getCoils() { return data.get(9); }


    public int getScaledProgress(int arrowWidth) {
        int max = getMaxProgress();
        return max > 0 ? (getProgress() * arrowWidth) / max : 0;
    }

    private static long combineLong(int low, int high) {
        return (Integer.toUnsignedLong(high) << 32) | Integer.toUnsignedLong(low);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = slots.get(index);
        if (!sourceSlot.hasItem()) return ItemStack.EMPTY;
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();

        if (index < 36) {
            if (!moveItemStackTo(sourceStack, 36, 37, false)) return ItemStack.EMPTY;
        } else if (index < 38) {
            if (!moveItemStackTo(sourceStack, 0, 36, false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }

        if (sourceStack.isEmpty()) sourceSlot.set(ItemStack.EMPTY);
        else sourceSlot.setChanged();

        sourceSlot.onTake(player, sourceStack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.COLLIDER_CONTROLLER.get());
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 96 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 154));
        }
    }
}
