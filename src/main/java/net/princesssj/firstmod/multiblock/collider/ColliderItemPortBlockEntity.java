package net.princesssj.firstmod.multiblock.collider;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import org.jetbrains.annotations.Nullable;

public class ColliderItemPortBlockEntity extends BlockEntity {
    @Nullable
    private BlockPos controllerPos;

    private final ResourceHandler<ItemResource> sidedItemHandler = new ResourceHandler<>() {
        @Nullable
        private ItemStacksResourceHandler inv() {
            if (controllerPos == null || level == null) return null;
            if (level.getBlockEntity(controllerPos) instanceof ColliderControllerBlockEntity controller && controller.isFormed()) {
                return controller.inventory;
            }
            return null;
        }

        @Override
        public int size() {
            ItemStacksResourceHandler h = inv();
            return h != null ? h.size() : 0;
        }

        @Override
        public ItemResource getResource(int index) {
            ItemStacksResourceHandler h = inv();
            return h != null ? h.getResource(index) : ItemResource.EMPTY;
        }

        @Override
        public long getAmountAsLong(int index) {
            ItemStacksResourceHandler h = inv();
            return h != null ? h.getAmountAsLong(index) : 0L;
        }

        @Override
        public long getCapacityAsLong(int index, ItemResource resource) {
            ItemStacksResourceHandler h = inv();
            return h != null ? h.getCapacityAsLong(index, resource) : 0L;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            // Only allow external insertion into slot 0 (input)
            return index == 0;
        }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
            ItemStacksResourceHandler h = inv();
            if (h == null || index != 0) return 0;
            return h.insert(0, resource, amount, transaction);
        }

        @Override
        public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
            ItemStacksResourceHandler h = inv();
            if (h == null || index != 1) return 0;
            return h.extract(1, resource, amount, transaction);
        }
    };

    public ColliderItemPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COLLIDER_ITEM_PORT.get(), pos, state);
    }

    public void setController(@Nullable BlockPos controllerPos) {
        this.controllerPos = controllerPos;
    }

    public ResourceHandler<ItemResource> getItemHandler() {
        return sidedItemHandler;
    }
}
