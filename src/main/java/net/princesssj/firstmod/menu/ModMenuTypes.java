package net.princesssj.firstmod.menu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.menu.custom.CoalGeneratorMenu;
import net.princesssj.firstmod.menu.custom.ColliderControllerMenu;
import net.princesssj.firstmod.menu.custom.CrystallizerMenu;
import net.princesssj.firstmod.menu.custom.MatrixControllerMenu;
import net.princesssj.firstmod.menu.custom.WarturtleMenu;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(Registries.MENU, FirstMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<CrystallizerMenu>> CRYSTALLIZER_MENU =
            registerMenuType("crystallizer_menu", CrystallizerMenu::new);
    public static final DeferredHolder<MenuType<?>, MenuType<CoalGeneratorMenu>> COAL_GENERATOR_MENU =
            registerMenuType("coal_generator_menu", CoalGeneratorMenu::new);
    public static final DeferredHolder<MenuType<?>, MenuType<MatrixControllerMenu>> MATRIX_CONTROLLER_MENU =
            registerMenuType("matrix_controller_menu", MatrixControllerMenu::new);
    public static final DeferredHolder<MenuType<?>, MenuType<ColliderControllerMenu>> COLLIDER_CONTROLLER_MENU =
            registerMenuType("collider_controller_menu", ColliderControllerMenu::new);

    public static final DeferredHolder<MenuType<?>, MenuType<WarturtleMenu>> WARTURTLE_MENU =
            registerMenuType("warturtle_menu", WarturtleMenu::create);

    private static <T extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<T>> registerMenuType(String name,
                                                                                                               IContainerFactory<T> factory) {
        return MENU_TYPES.register(name, () -> IMenuTypeExtension.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENU_TYPES.register(eventBus);
    }
}
