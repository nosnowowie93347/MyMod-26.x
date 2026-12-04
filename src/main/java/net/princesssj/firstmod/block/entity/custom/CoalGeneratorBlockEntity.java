package net.princesssj.firstmod.block.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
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
import net.princesssj.firstmod.block.custom.CoalGeneratorBlock;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import net.princesssj.firstmod.menu.custom.CoalGeneratorMenu;
import org.jspecify.annotations.Nullable;

public class CoalGeneratorBlockEntity extends BlockEntity implements MenuProvider {
    public final ItemStacksResourceHandler inventory = new ItemStacksResourceHandler(1) {
        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            CoalGeneratorBlockEntity.this.setChanged();
        }
    };

    // 50,000 FE capacity, 0 max insert (generator only outputs), 500 FE/t max extract
    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(50000, 0, 5000) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            super.onEnergyChanged(previousAmount);
            CoalGeneratorBlockEntity.this.setChanged();
        }
    };

    private static final int FUEL_SLOT = 0;
    private static final int FE_GENERATED_PER_TICK = 200;
    private static final int FE_TRANSFER_PER_TICK = 800;

    private final ContainerData data;
    private int burnTime = 0;
    private int maxBurnTime = 0;

    public CoalGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COAL_GENERATOR_BE.get(), pos, state);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> CoalGeneratorBlockEntity.this.burnTime;
                    case 1 -> CoalGeneratorBlockEntity.this.maxBurnTime;
                    case 2 -> CoalGeneratorBlockEntity.this.energyStorage.getAmountAsInt();
                    case 3 -> CoalGeneratorBlockEntity.this.energyStorage.getCapacityAsInt();
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> CoalGeneratorBlockEntity.this.burnTime = value;
                    case 1 -> CoalGeneratorBlockEntity.this.maxBurnTime = value;
                    case 2 -> CoalGeneratorBlockEntity.this.energyStorage.set(value);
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
        return Component.translatable("block.firstmod.coal_generator");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CoalGeneratorMenu(containerId, playerInventory, this, this.inventory, this.data);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        boolean wasBurning = burnTime > 0;
        boolean dirty = false;

        if (burnTime > 0) {
            burnTime--;
            int newEnergy = Math.min(energyStorage.getCapacityAsInt(), energyStorage.getAmountAsInt() + FE_GENERATED_PER_TICK);
            energyStorage.set(newEnergy);
            dirty = true;
        }

        // Start burning a new fuel item if not currently burning and internal buffer isn't full
        if (burnTime <= 0 && energyStorage.getAmountAsInt() < energyStorage.getCapacityAsInt()) {
            ItemStack fuelStack = inventory.getResource(FUEL_SLOT).toStack(inventory.getAmountAsInt(FUEL_SLOT));
            int fuelBurnTime = level.fuelValues().burnDuration(fuelStack);

            if (fuelBurnTime > 0) {
                this.burnTime = fuelBurnTime;
                this.maxBurnTime = fuelBurnTime;

                try (Transaction transaction = Transaction.openRoot()) {
                    ItemStackTemplate remainder = fuelStack.getItem().getCraftingRemainder(fuelStack);
                    inventory.extract(FUEL_SLOT, inventory.getResource(FUEL_SLOT), 1, transaction);
                    if (remainder != null && inventory.getResource(FUEL_SLOT).isEmpty()) {
                        ItemStack remainderStack = remainder.create();
                        if (!remainderStack.isEmpty()) {
                            inventory.insert(FUEL_SLOT, ItemResource.of(remainderStack), remainderStack.getCount(), transaction);
                        }
                    }
                    transaction.commit();
                }
                dirty = true;
            }
        }

        // Push FE to adjacent machines
        if (energyStorage.getAmountAsInt() > 0) {
            pushEnergy(level, pos);
        }

        if (wasBurning != (burnTime > 0)) {
            level.setBlockAndUpdate(pos, state.setValue(CoalGeneratorBlock.LIT, burnTime > 0));
            dirty = true;
        }

        if (dirty) {
            setChanged(level, pos, state);
        }
    }

    private void pushEnergy(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            int available = energyStorage.getAmountAsInt();
            if (available <= 0) {
                break;
            }

            EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null) {
                int toSend = Math.min(available, FE_TRANSFER_PER_TICK);
                try (Transaction transaction = Transaction.openRoot()) {
                    int accepted = target.insert(toSend, transaction);
                    if (accepted > 0) {
                        energyStorage.set(available - accepted);
                        transaction.commit();
                    }
                }
            }
        }
    }

    public void drops() {
        SimpleContainer inv = new SimpleContainer(inventory.size());
        for (int i = 0; i < inventory.size(); i++) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inventory, i);
            inv.setItem(i, new ItemStack(itemAccess.getResource().getItem(), itemAccess.getAmount()));
        }
        Containers.dropContents(this.level, this.worldPosition, inv);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("coal_generator.burn_time", burnTime);
        output.putInt("coal_generator.max_burn_time", maxBurnTime);
        output.putChild("inventory", inventory);
        output.putChild("energy", energyStorage);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        burnTime = input.getIntOr("coal_generator.burn_time", 0);
        maxBurnTime = input.getIntOr("coal_generator.max_burn_time", 0);
        input.child("inventory").ifPresent(inventory::deserialize);
        input.child("energy").ifPresent(energyStorage::deserialize);
    }

    public int getBurnTime() { return burnTime; }
}
