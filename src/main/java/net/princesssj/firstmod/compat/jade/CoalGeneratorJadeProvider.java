package net.princesssj.firstmod.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.princesssj.firstmod.block.entity.custom.CoalGeneratorBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class CoalGeneratorJadeProvider {
    public enum Server implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof CoalGeneratorBlockEntity be) {
                data.putInt("BurnTime", be.getBurnTime());
                int count = be.inventory.getAmountAsInt(0);
                if (count > 0 && !be.inventory.getResource(0).isEmpty()) {
                    data.store("Fuel", ItemStack.CODEC, be.inventory.getResource(0).toStack(count));
                }
            }
        }

        @Override
        public Identifier getUid() {
            return ModJadePlugin.COAL_GENERATOR_DATA;
        }
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();

            data.read("Fuel", ItemStack.CODEC).ifPresent(fuel ->
                    tooltip.add(Component.literal("Fuel: " + fuel.getCount() + "x " + fuel.getHoverName().getString()))
            );

            int burnTime = data.getIntOr("BurnTime", 0);
            if (burnTime > 0) {
                tooltip.add(Component.literal("Burn Time: " + (burnTime / 20) + "s"));
            }
        }

        @Override
        public Identifier getUid() {
            return ModJadePlugin.COAL_GENERATOR_DATA;
        }
    }
}
