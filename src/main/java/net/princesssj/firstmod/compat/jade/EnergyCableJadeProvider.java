package net.princesssj.firstmod.compat.jade;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.princesssj.firstmod.block.custom.ConnectionMode;
import net.princesssj.firstmod.block.custom.EnergyCableBlock;
import net.princesssj.firstmod.block.entity.custom.EnergyCableBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class EnergyCableJadeProvider {
    public enum Server implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (accessor.getBlockEntity() instanceof EnergyCableBlockEntity be) {
                data.putInt("Energy", be.energyStorage.getAmountAsInt());
                data.putInt("MaxEnergy", be.energyStorage.getCapacityAsInt());
                data.putInt("MaxTransfer", be.getMaxTransfer());
            }
        }

        @Override
        public Identifier getUid() {
            return ModJadePlugin.ENERGY_CABLE_DATA;
        }
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();

            int energy = data.getIntOr("Energy", 0);
            int maxEnergy = data.getIntOr("MaxEnergy", 100000);
            int maxTransfer = data.getIntOr("MaxTransfer", EnergyCableBlockEntity.MAX_TRANSFER);

            tooltip.add(Component.literal("Buffer: " + energy + " / " + maxEnergy + " FE"));
            tooltip.add(Component.literal("Max Transfer: " + maxTransfer + " FE/t"));

            BlockState state = accessor.getBlockState();
            int connections = 0;
            for (Direction dir : Direction.values()) {
                if (state.getValue(EnergyCableBlock.PROPERTY_BY_DIRECTION.get(dir)).isConnected()) {
                    connections++;
                }
            }
            tooltip.add(Component.literal("Connections: " + connections + " / 6"));

            ConnectionMode lookedMode = state.getValue(EnergyCableBlock.PROPERTY_BY_DIRECTION.get(accessor.getSide()));
            tooltip.add(Component.literal("Side (" + accessor.getSide().getName() + "): " + lookedMode.getSerializedName().toUpperCase()));
        }

        @Override
        public Identifier getUid() {
            return ModJadePlugin.ENERGY_CABLE_DATA;
        }
    }
}
