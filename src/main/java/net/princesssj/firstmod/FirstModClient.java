package net.princesssj.firstmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.princesssj.firstmod.entity.ModEntities;
import net.princesssj.firstmod.entity.client.*;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.princesssj.firstmod.item.ModItems;
import net.princesssj.firstmod.menu.ModMenuTypes;
 import net.princesssj.firstmod.menu.custom.CrystallizerMenu;
import net.princesssj.firstmod.menu.custom.CrystallizerScreen;
import net.princesssj.firstmod.menu.custom.WarturtleScreen;
import net.princesssj.firstmod.menu.custom.WarturtleMenu;


import static net.princesssj.firstmod.menu.ModMenuTypes.WARTURTLE_MENU;
import static net.princesssj.firstmod.menu.ModMenuTypes.CRYSTALLIZER_MENU;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = FirstMod.MOD_ID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = FirstMod.MOD_ID, value = Dist.CLIENT)
public class FirstModClient {
    public FirstModClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayerLocations.DODO, DodoModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayerLocations.WARTURTLE, WarturtleModel::createBodyLayer);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        FirstMod.LOGGER.info("HELLO FROM CLIENT SETUP");
        FirstMod.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

        EntityRenderers.register(ModEntities.DODO.get(), DodoRenderer::new);
        EntityRenderers.register(ModEntities.WARTURTLE.get(), WarturtleRenderer::new);
    }

    @SubscribeEvent
    public static void onComputeFovModifierEvent(ComputeFovModifierEvent event) {
        if(event.getPlayer().isUsingItem() && event.getPlayer().getUseItem().getItem() == ModItems.AZURITE_BOW.get()) {
            float fovModifier = 1f;
            int ticksUsingItem = event.getPlayer().getTicksUsingItem();
            float deltaTicks = (float)ticksUsingItem / 20f;
            if(deltaTicks > 1f) {
                deltaTicks = 1f;
            } else {
                deltaTicks *= deltaTicks;
            }
            fovModifier *= 1f - deltaTicks * 0.15f;
            event.setNewFovModifier(fovModifier);
        }
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(CRYSTALLIZER_MENU.get(), CrystallizerScreen::new);
        event.register(WARTURTLE_MENU.get(), WarturtleScreen::new);
    }
}