package net.princesssj.firstmod.multiblock.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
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
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import net.princesssj.firstmod.energy.LongEnergyStorage;
import net.princesssj.firstmod.menu.custom.ColliderControllerMenu;
import net.princesssj.firstmod.recipe.ModRecipes;
import net.princesssj.firstmod.recipe.custom.ColliderRecipe;
import net.princesssj.firstmod.recipe.custom.ColliderRecipeInput;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class ColliderControllerBlockEntity extends BlockEntity implements MenuProvider {
    // 10 Billion FE internal buffer, 10 Million FE/t max input
    public static final long BUFFER_CAPACITY = 10_000_000_000L;
    public static final long MAX_INPUT_RATE = 10_000_000L;

    private final LongEnergyStorage storage = new LongEnergyStorage(BUFFER_CAPACITY, MAX_INPUT_RATE, this::setChanged);

    // Slot 0 = Input, Slot 1 = Output
    public final ItemStacksResourceHandler inventory = new ItemStacksResourceHandler(2) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            if (index == 0) {
                ColliderControllerBlockEntity.this.progress = 0;
            }
            ColliderControllerBlockEntity.this.setChanged();
        }
    };

    private ColliderValidator.Result structure = ColliderValidator.Result.invalid("Not checked yet");
    private boolean needsValidation = true;
    private int progress = 0;
    private int maxProgress = 400;

    public ColliderControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COLLIDER_CONTROLLER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ColliderControllerBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        be.storage.resetTickBudget();
        if (be.needsValidation) {
            be.validate();
        }
        if (!be.structure.formed()) {
            be.progress = 0;
            return;
        }

        Optional<RecipeHolder<ColliderRecipe>> recipeOpt = be.getCurrentRecipe(serverLevel);
        if (recipeOpt.isPresent() && be.canInsertOutput(recipeOpt.get().value())) {
            ColliderRecipe recipe = recipeOpt.get().value();

            // Each coil beyond 4 increases speed (and FE/t draw) by 15%
            double speedMultiplier = 1.0 + Math.max(0, be.structure.coils() - 4) * 0.15;
            long feCostThisTick = (long) (recipe.energyPerTick() * speedMultiplier);
            be.maxProgress = Math.max(20, (int) (recipe.duration() / speedMultiplier));

            if (be.storage.getAmountAsLong() >= feCostThisTick) {
                be.consumeEnergy(feCostThisTick);
                be.progress++;
                be.setChanged();

                if (be.progress >= be.maxProgress) {
                    be.finishCraft(recipe);
                    be.progress = 0;
                }

            }
        } else if (be.progress > 0) {
            be.progress = 0;
            be.setChanged();
        }
    }

    private Optional<RecipeHolder<ColliderRecipe>> getCurrentRecipe(ServerLevel level) {
        ItemResource inputRes = inventory.getResource(0);
        int count = inventory.getAmountAsInt(0);
        if (inputRes.isEmpty() || count <= 0) {
            return Optional.empty();
        }
        ColliderRecipeInput recipeInput = new ColliderRecipeInput(inputRes.toStack(count));
        return level.recipeAccess().getRecipeFor(ModRecipes.COLLIDER_TYPE.get(), recipeInput, level);
    }

    private boolean canInsertOutput(ColliderRecipe recipe) {
        ItemStack result = recipe.assemble(new ColliderRecipeInput(ItemStack.EMPTY));
        if (result == null || result.isEmpty()) return false;

        ItemResource outputRes = inventory.getResource(1);
        int currentOut = inventory.getAmountAsInt(1);
        if (outputRes.isEmpty()) {
            return result.getCount() <= result.getMaxStackSize();
        }
        return outputRes.matches(result) && currentOut + result.getCount() <= result.getMaxStackSize();
    }

    private void finishCraft(ColliderRecipe recipe) {
        ItemStack result = recipe.assemble(new ColliderRecipeInput(ItemStack.EMPTY));
        try (Transaction tx = Transaction.openRoot()) {
            inventory.extract(0, inventory.getResource(0), 1, tx);
            int currentOut = inventory.getAmountAsInt(1);
            inventory.set(1, ItemResource.of(result), currentOut + result.getCount());
            tx.commit();
        }
    }


    private void consumeEnergy(long amount) {
        try (Transaction tx = Transaction.openRoot()) {
            storage.extractInternal(amount, tx);
            tx.commit();
        }
    }

    private void validate() {
        if (level == null) return;
        needsValidation = false;

        ColliderValidator.Result result = ColliderValidator.validate(level, worldPosition);
        if (result.status() == ColliderValidator.Status.NOT_LOADED) {
            needsValidation = true;
            return;
        }

        List<BlockPos> oldPowerPorts = structure.powerPorts();
        List<BlockPos> oldItemPorts = structure.itemPorts();
        structure = result;

        for (BlockPos p : oldPowerPorts) {
            if (!result.powerPorts().contains(p) && level.getBlockEntity(p) instanceof ColliderPowerPortBlockEntity port) {
                port.setController(null);
            }
        }
        for (BlockPos p : result.powerPorts()) {
            if (level.getBlockEntity(p) instanceof ColliderPowerPortBlockEntity port) {
                port.setController(worldPosition);
            }
        }

        for (BlockPos p : oldItemPorts) {
            if (!result.itemPorts().contains(p) && level.getBlockEntity(p) instanceof ColliderItemPortBlockEntity port) {
                port.setController(null);
            }
        }
        for (BlockPos p : result.itemPorts()) {
            if (level.getBlockEntity(p) instanceof ColliderItemPortBlockEntity port) {
                port.setController(worldPosition);
            }
        }

        setChanged();
    }

    @Nullable
    public LongEnergyStorage getFormedStorage() {
        return structure.formed() ? storage : null;
    }

    public boolean isFormed() {
        return structure.formed();
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public int getCoilCount() {
        return structure.coils();
    }

    public String getStructureMessage() {
        return structure.message();
    }

    public void markForRevalidation() {
        needsValidation = true;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        storage.serialize(output);
        output.putChild("inventory", inventory);
        output.putInt("progress", progress);
        output.putInt("maxProgress", maxProgress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        storage.deserialize(input);
        input.child("inventory").ifPresent(inventory::deserialize);
        progress = input.getIntOr("progress", 0);
        maxProgress = input.getIntOr("maxProgress", 400);
    }


    @Override
    public Component getDisplayName() {
        return Component.translatable("block.firstmod.collider_controller");
    }

    private long currentFePerTick = 0L;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> (int) (storage.getAmountAsLong() & 0xFFFFFFFFL);
                case 1 -> (int) (storage.getAmountAsLong() >>> 32);
                case 2 -> (int) (BUFFER_CAPACITY & 0xFFFFFFFFL);
                case 3 -> (int) (BUFFER_CAPACITY >>> 32);
                case 4 -> (int) (currentFePerTick & 0xFFFFFFFFL);
                case 5 -> (int) (currentFePerTick >>> 32);
                case 6 -> progress;
                case 7 -> maxProgress;
                case 8 -> structure.formed() ? 1 : 0;
                case 9 -> structure.coils();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Synced server -> client only
        }

        @Override
        public int getCount() {
            return 10;
        }
    };

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ColliderControllerMenu(containerId, playerInventory, this, this.inventory, this.data);
    }
}
