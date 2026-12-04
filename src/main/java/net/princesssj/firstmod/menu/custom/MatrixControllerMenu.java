package net.princesssj.firstmod.menu.custom;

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
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.princesssj.firstmod.multiblock.MatrixControllerBlockEntity;

public class MatrixControllerMenu extends AbstractContainerMenu {
    public final MatrixControllerBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    // Client constructor
    public MatrixControllerMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(12));
    }

    // Server constructor
    public MatrixControllerMenu(int containerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenuTypes.MATRIX_CONTROLLER_MENU.get(), containerId);
        this.blockEntity = (MatrixControllerBlockEntity) entity;
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
        addDataSlots(data);
    }

    public long getEnergy() {
        return combineLong(data.get(0), data.get(1));
    }

    public long getCapacity() {
        return combineLong(data.get(2), data.get(3));
    }

    public long getMaxTransfer() {
        return combineLong(data.get(4), data.get(5));
    }

    public boolean isFormed() {
        return data.get(6) == 1;
    }

    public int getCells() {
        return data.get(7);
    }

    public int getProviders() {
        return data.get(8);
    }

    public String getDimensionsText() {
        return data.get(9) + "x" + data.get(10) + "x" + data.get(11);
    }

    private static long combineLong(int low, int high) {
        return (Integer.toUnsignedLong(high) << 32) | Integer.toUnsignedLong(low);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()),
                player, ModBlocks.MATRIX_CONTROLLER.get());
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
