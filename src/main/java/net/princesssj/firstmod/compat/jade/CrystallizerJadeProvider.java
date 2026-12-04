package net.princesssj.firstmod.compat.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.princesssj.firstmod.block.entity.custom.CrystallizerBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class CrystallizerJadeProvider {
    public enum Server implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof CrystallizerBlockEntity be) {
                data.putInt("Progress", be.getProgress());
                data.putInt("MaxProgress", be.getMaxProgress());
            }
        }

        @Override
        public Identifier getUid() {
            return ModJadePlugin.CRYSTALLIZER_DATA;
        }
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();

            int progress = data.getIntOr("Progress", 0);
            int maxProgress = data.getIntOr("MaxProgress", 72);
            if (progress > 0 && maxProgress > 0) {
                int percent = (int) ((progress / (float) maxProgress) * 100);
                tooltip.add(Component.literal("Progress: " + percent + "%"));
            }
        }

        @Override
        public Identifier getUid() {
            return ModJadePlugin.CRYSTALLIZER_DATA;
        }
    }
}
