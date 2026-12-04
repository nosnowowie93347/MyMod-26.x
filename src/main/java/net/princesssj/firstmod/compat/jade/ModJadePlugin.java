package net.princesssj.firstmod.compat.jade;

import net.minecraft.resources.Identifier;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.custom.CoalGeneratorBlock;
import net.princesssj.firstmod.block.custom.CrystallizerBlock;
import net.princesssj.firstmod.block.custom.EnergyCableBlock;
import net.princesssj.firstmod.block.entity.custom.CoalGeneratorBlockEntity;
import net.princesssj.firstmod.block.entity.custom.CrystallizerBlockEntity;
import net.princesssj.firstmod.block.entity.custom.EnergyCableBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class ModJadePlugin implements IWailaPlugin {
    public static final Identifier CRYSTALLIZER_DATA = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "crystallizer_data");
    public static final Identifier COAL_GENERATOR_DATA = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "coal_generator_data");
    public static final Identifier ENERGY_CABLE_DATA = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "energy_cable_data");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(CrystallizerJadeProvider.Server.INSTANCE, CrystallizerBlockEntity.class);
        registration.registerBlockDataProvider(CoalGeneratorJadeProvider.Server.INSTANCE, CoalGeneratorBlockEntity.class);
        registration.registerBlockDataProvider(EnergyCableJadeProvider.Server.INSTANCE, EnergyCableBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(CrystallizerJadeProvider.Client.INSTANCE, CrystallizerBlock.class);
        registration.registerBlockComponent(CoalGeneratorJadeProvider.Client.INSTANCE, CoalGeneratorBlock.class);
        registration.registerBlockComponent(EnergyCableJadeProvider.Client.INSTANCE, EnergyCableBlock.class);
    }
}
