package net.princesssj.firstmod;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import net.princesssj.firstmod.block.entity.custom.CrystallizerBlockEntity;
import net.princesssj.firstmod.block.entity.custom.EnergyCableBlockEntity;
import net.princesssj.firstmod.data.ModDataComponents;
import net.princesssj.firstmod.effect.ModEffects;
import net.princesssj.firstmod.entity.ModEntities;
import net.princesssj.firstmod.item.ModCreativeModeTabs;
import net.princesssj.firstmod.item.ModItems;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.princesssj.firstmod.potion.ModPotions;
import net.princesssj.firstmod.recipe.ModRecipes;
import net.princesssj.firstmod.sound.ModSounds;
import net.princesssj.firstmod.stat.ModStats;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(FirstMod.MOD_ID)
public class FirstMod {
    public static final String MOD_ID = "firstmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FirstMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);

        ModDataComponents.register(modEventBus);
        ModStats.register(modEventBus);

        ModSounds.register(modEventBus);
        ModEffects.register(modEventBus);

        ModPotions.register(modEventBus);

        ModCreativeModeTabs.register(modEventBus);

        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);

        ModRecipes.register(modEventBus);

        ModEntities.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);

        modEventBus.addListener(this::registerCapabilities);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }

    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.CRYSTALLIZER_BE.get(),
                CrystallizerBlockEntity::getEnergyHandler
        );

        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.CREATIVE_ENERGY_BE.get(),
                (be, side) -> be.energyStorage
        );

        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.ENERGY_CABLE_BE.get(),
                EnergyCableBlockEntity::getEnergyHandler
        );

        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.COAL_GENERATOR_BE.get(),
                (be, side) -> be.energyStorage
        );
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.COAL_GENERATOR_BE.get(),
                (be, side) -> be.inventory
        );

        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.CRYSTALLIZER_BE.get(),
                (be, side) -> be.inventory
        );

        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.MATRIX_PORT.get(),
                (be, side) -> be.getEnergyHandler()
        );

        // Collider multiblock ports
        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.COLLIDER_POWER_PORT.get(),
                (be, side) -> be.getEnergyHandler()
        );
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.COLLIDER_ITEM_PORT.get(),
                (be, side) -> be.getItemHandler()
        );
    }
}
