package net.princesssj.firstmod;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.block.entity.ModBlockEntities;
import net.princesssj.firstmod.block.entity.custom.EnergyCableBlockEntity;
import net.princesssj.firstmod.data.ModDataComponents;
import net.princesssj.firstmod.effect.ModEffects;
import net.princesssj.firstmod.entity.ModEntities;
import net.princesssj.firstmod.item.ModItems;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.princesssj.firstmod.potion.ModPotions;
import net.princesssj.firstmod.recipe.ModRecipes;
import net.princesssj.firstmod.sound.ModSounds;
import net.princesssj.firstmod.stat.ModStats;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(FirstMod.MOD_ID)
public class FirstMod {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "firstmod";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public FirstMod(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);

        ModDataComponents.register(modEventBus);
        ModStats.register(modEventBus);

        ModSounds.register(modEventBus);
        ModEffects.register(modEventBus);

        ModPotions.register(modEventBus);

        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);

        ModRecipes.register(modEventBus);

        ModEntities.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (FirstMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::registerCapabilities);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.AZURITE);
            event.accept(ModItems.RAW_AZURITE);
        }
        if(event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.ONION);
        }
        if(event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.AZURITE_SWORD);
            event.accept(ModItems.AZURITE_AXE);
            event.accept(ModItems.AZURITE_SPEAR);
            event.accept(ModItems.AZURITE_HELMET);
            event.accept(ModItems.AZURITE_CHESTPLATE);
            event.accept(ModItems.AZURITE_LEGGINGS);
            event.accept(ModItems.AZURITE_BOOTS);
            event.accept(ModItems.AZURITE_HORSE_ARMOR);
        }
        if(event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModBlocks.ENERGY_CABLE);
            event.accept(ModBlocks.COAL_GENERATOR);
            event.accept(ModBlocks.CREATIVE_ENERGY_SOURCE);
            event.accept(ModItems.AZURITE_PICKAXE);
            event.accept(ModItems.AZURITE_SHOVEL);
            event.accept(ModItems.AZURITE_HOE);
        }

        if(event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.AZURITE_BLOCK);
            event.accept(ModBlocks.AZURITE_DOOR);
            event.accept(ModBlocks.AZURITE_TRAPDOOR);
            event.accept(ModBlocks.AZURITE_FENCE);
            event.accept(ModBlocks.AZURITE_FENCE_GATE);
            event.accept(ModBlocks.AZURITE_STAIRS);
            event.accept(ModBlocks.AZURITE_SLAB);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
    public void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.CRYSTALLIZER_BE.get(),
                (be, side) -> be.energyStorage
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

        // Make sure your item handler capability is also registered if you haven't already:
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.CRYSTALLIZER_BE.get(),
                (be, side) -> be.inventory
        );
    }
}
