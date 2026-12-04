package net.princesssj.firstmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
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
import net.princesssj.firstmod.item.ModItems;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.princesssj.firstmod.menu.custom.*;

import static net.princesssj.firstmod.menu.ModMenuTypes.CRYSTALLIZER_MENU;
import static net.princesssj.firstmod.menu.ModMenuTypes.WARTURTLE_MENU;

@Mod(value = FirstMod.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = FirstMod.MOD_ID, value = Dist.CLIENT)
public class FirstModClient {
    public FirstModClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModModelLayerLocations.DODO, DodoModel::createBodyLayer);
        event.registerLayerDefinition(ModModelLayerLocations.WARTURTLE, WarturtleModel::createBodyLayer);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        FirstMod.LOGGER.info("HELLO FROM CLIENT SETUP");
        FirstMod.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

        EntityRenderers.register(ModEntities.DODO.get(), DodoRenderer::new);
        EntityRenderers.register(ModEntities.WARTURTLE.get(), WarturtleRenderer::new);
    }

    @SubscribeEvent
    public static void onComputeFovModifierEvent(ComputeFovModifierEvent event) {
        if (event.getPlayer().isUsingItem() && event.getPlayer().getUseItem().getItem() == ModItems.AZURITE_BOW.get()) {
            float fovModifier = 1f;
            int ticksUsingItem = event.getPlayer().getTicksUsingItem();
            float deltaTicks = (float) ticksUsingItem / 20f;
            if (deltaTicks > 1f) {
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
        event.register(ModMenuTypes.COAL_GENERATOR_MENU.get(), CoalGeneratorScreen::new);
        event.register(ModMenuTypes.MATRIX_CONTROLLER_MENU.get(), MatrixControllerScreen::new);
        event.register(ModMenuTypes.COLLIDER_CONTROLLER_MENU.get(), ColliderControllerScreen::new);
        event.register(WARTURTLE_MENU.get(), WarturtleScreen::new);
    }
}
