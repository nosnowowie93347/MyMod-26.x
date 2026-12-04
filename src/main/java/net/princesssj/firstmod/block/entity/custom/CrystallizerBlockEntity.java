package net.princesssj.firstmod.block.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.princesssj.firstmod.block.custom.CrystallizerBlock;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import net.princesssj.firstmod.menu.custom.CrystallizerMenu;
import net.princesssj.firstmod.recipe.ModRecipes;
import net.princesssj.firstmod.recipe.custom.CrystallizerRecipe;
import net.princesssj.firstmod.recipe.custom.CrystallizerRecipeInput;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class CrystallizerBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStacksResourceHandler inventory = new ItemStacksResourceHandler(3) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            CrystallizerBlockEntity.this.setChanged();
        }
    };

    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 1;
    private static final int BATTERY_SLOT = 2;
    private int getCurrentEnergyCost() {
        return getCurrentRecipe()
                .map(holder -> holder.value().energyCost())
                .orElse(40);
    }

    // 10,000 FE capacity, 500 FE/t max insert, 0 FE/t max extract (machines don't output power)
    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(10000, 500, 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            super.onEnergyChanged(previousAmount);
            CrystallizerBlockEntity.this.setChanged();
        }
    };

    public @Nullable EnergyHandler getEnergyHandler(@Nullable Direction side) {
        // Return energyStorage on the top face (and null for WTHIT/Jade inspection).
        // Change `side == Direction.UP` to `true` if you want all sides to accept power.
        if (side == null || side == Direction.UP) {
            return energyStorage;
        }
        return null;
    }
    private final ContainerData data;
    private int progress = 0;
    private int maxProgress = 72;

    public CrystallizerBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.CRYSTALLIZER_BE.get(), worldPosition, blockState);
        this.data = new ContainerData() {
            @Override
            public int get(int dataId) {
                return switch (dataId) {
                    case 0 -> CrystallizerBlockEntity.this.progress;
                    case 1 -> CrystallizerBlockEntity.this.maxProgress;
                    case 2 -> CrystallizerBlockEntity.this.energyStorage.getAmountAsInt();
                    case 3 -> CrystallizerBlockEntity.this.energyStorage.getCapacityAsInt();
                    default -> 0;
                };
            }

            @Override
            public void set(int dataId, int value) {
                switch (dataId) {
                    case 0 -> CrystallizerBlockEntity.this.progress = value;
                    case 1 -> CrystallizerBlockEntity.this.maxProgress = value;
                    case 2 -> CrystallizerBlockEntity.this.energyStorage.set(value);
                }
            }

            @Override
            public int getCount() {
                return 4;
            }
        };
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.firstmod.crystallizer");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CrystallizerMenu(containerId, inventory, this, this.inventory, this.data);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("crystallizer.progress", progress);
        output.putInt("crystallizer.max_progress", maxProgress);

        output.putChild("inventory", inventory);
        output.putChild("energy", energyStorage);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("crystallizer.progress", 0);
        maxProgress = input.getIntOr("crystallizer.max_progress", 72);

        input.child("inventory").ifPresent(inventory::deserialize);

        input.child("energy").ifPresent(energyStorage::deserialize);
    }

    public void drops() {
        SimpleContainer inv = new SimpleContainer(inventory.size());
        for (int i = 0; i < inventory.size(); i++) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, i);
            inv.setItem(i, new ItemStack(itemAccess.getResource().getItem(), itemAccess.getAmount()));
        }
        Containers.dropContents(this.level, this.worldPosition, inv);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        chargeFromBatterySlot();

        if (hasRecipe() && isOutputSlotEmptyOrReceivable() && hasEnoughEnergy()) {
            increaseCraftingProgress();
            extractEnergy();
            setChanged(level, pos, state);
            level.setBlockAndUpdate(pos, state.setValue(CrystallizerBlock.LIT, true));

            if (hasCraftingFinished()) {
                craftItem();
                resetProgress();
            }
        } else {
            resetProgress();
            level.setBlockAndUpdate(pos, state.setValue(CrystallizerBlock.LIT, false));
        }
    }

    private void chargeFromBatterySlot() {
        if (inventory.size() <= BATTERY_SLOT) return;

        if (inventory.getResource(BATTERY_SLOT).isEmpty()) {
            return;
        }

        int spaceAvailable = energyStorage.getCapacityAsInt() - energyStorage.getAmountAsInt();
        if (spaceAvailable <= 0) {
            return;
        }

        // Wrap slot 2 in ItemAccess so NeoForge can mutate/update the item stack when FE is extracted
        ItemAccess batteryAccess = ItemAccess.forHandlerIndex(inventory, BATTERY_SLOT);
        EnergyHandler itemEnergy = batteryAccess.getCapability(Capabilities.Energy.ITEM);

        if (itemEnergy != null) {
            int maxTransfer = Math.min(spaceAvailable, 500);
            try (Transaction transaction = Transaction.openRoot()) {
                int extracted = itemEnergy.extract(maxTransfer, transaction);
                if (extracted > 0) {
                    int accepted = energyStorage.insert(extracted, transaction);
                    if (accepted == extracted) {
                        transaction.commit();
                    }
                }
            }
        }
    }


    private boolean hasEnoughEnergy() {
        return energyStorage.getAmountAsInt() >= getCurrentEnergyCost();
    }

    private void extractEnergy() {
        energyStorage.set(energyStorage.getAmountAsInt() - getCurrentEnergyCost());
    }

    private void craftItem() {
        Optional<RecipeHolder<CrystallizerRecipe>> recipe = getCurrentRecipe();
        ItemStack output = recipe.get().value().assemble(new CrystallizerRecipeInput(inventory.getResource(INPUT_SLOT).toStack()));

        try (Transaction transaction = Transaction.openRoot()) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, OUTPUT_SLOT);

            inventory.extract(INPUT_SLOT, inventory.getResource(INPUT_SLOT), 1, transaction);
            inventory.set(OUTPUT_SLOT, ItemResource.of(output), itemAccess.getAmount() + output.getCount());

            transaction.commit();
        }
    }

    private boolean hasRecipe() {
        Optional<RecipeHolder<CrystallizerRecipe>> recipe = getCurrentRecipe();
        if (recipe.isEmpty()) {
            return false;
        }

        ItemStack output = recipe.get().value().assemble(new CrystallizerRecipeInput(inventory.getResource(INPUT_SLOT).toStack()));

        boolean outputSlotAmount = canInsertAmountIntoOutputSlot(output.getCount());
        boolean outputSlotItem = canInsertItemIntoOutputSlot(output);

        return outputSlotAmount && outputSlotItem;
    }

    private Optional<RecipeHolder<CrystallizerRecipe>> getCurrentRecipe() {
        return ((ServerLevel) level).recipeAccess()
                .getRecipeFor(ModRecipes.CRYSTALLIZER_TYPE.get(),
                        new CrystallizerRecipeInput(inventory.getResource(INPUT_SLOT).toStack()), level);
    }

    private boolean canInsertItemIntoOutputSlot(ItemStack output) {
        return inventory.getResource(OUTPUT_SLOT).isEmpty() ||
                inventory.getResource(OUTPUT_SLOT).is(output.getItem());
    }

    private boolean canInsertAmountIntoOutputSlot(int count) {
        int maxCount = inventory.getResource(OUTPUT_SLOT).isEmpty() ? 64 : inventory.getResource(OUTPUT_SLOT).getMaxStackSize();
        int currentCount = inventory.getAmountAsInt(OUTPUT_SLOT);

        return maxCount >= currentCount + count;
    }

    private boolean isOutputSlotEmptyOrReceivable() {
        return inventory.getResource(OUTPUT_SLOT).isEmpty() ||
                inventory.getResource(OUTPUT_SLOT).test(stack -> stack.count() < stack.getMaxStackSize());
    }

    private boolean hasCraftingFinished() {
        return progress >= maxProgress;
    }

    private void increaseCraftingProgress() {
        progress++;
    }

    private void resetProgress() {
        progress = 0;
        maxProgress = 72;
    }

    /* BLOCK ENTITY SYNC */
    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        return saveWithoutMetadata(pRegistries);
    }

    @Override
    public void onDataPacket(Connection net, ValueInput valueInput) {
        super.onDataPacket(net, valueInput);
    }

    public int getProgress() { return progress; }

    public int getMaxProgress() { return maxProgress; }
}
