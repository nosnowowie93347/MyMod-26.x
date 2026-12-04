package net.princesssj.firstmod.block.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.block.entity.custom.CoalGeneratorBlockEntity;
import net.princesssj.firstmod.block.entity.custom.CreativeEnergyBlockEntity;
import net.princesssj.firstmod.block.entity.custom.CrystallizerBlockEntity;
import net.princesssj.firstmod.block.entity.custom.EnergyCableBlockEntity;
import net.princesssj.firstmod.multiblock.MatrixControllerBlockEntity;
import net.princesssj.firstmod.multiblock.MatrixPortBlockEntity;
import net.princesssj.firstmod.multiblock.collider.ColliderControllerBlockEntity;
import net.princesssj.firstmod.multiblock.collider.ColliderItemPortBlockEntity;
import net.princesssj.firstmod.multiblock.collider.ColliderPowerPortBlockEntity;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, FirstMod.MOD_ID);

    public static final Supplier<BlockEntityType<CrystallizerBlockEntity>> CRYSTALLIZER_BE =
            BLOCK_ENTITIES.register("crystallizer_be", () -> new BlockEntityType<>(
                    CrystallizerBlockEntity::new, ModBlocks.CRYSTALLIZER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativeEnergyBlockEntity>> CREATIVE_ENERGY_BE =
            BLOCK_ENTITIES.register("creative_energy_be", () -> new BlockEntityType<>(
                    CreativeEnergyBlockEntity::new, ModBlocks.CREATIVE_ENERGY_SOURCE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalGeneratorBlockEntity>> COAL_GENERATOR_BE =
            BLOCK_ENTITIES.register("coal_generator_be", () -> new BlockEntityType<>(
                    CoalGeneratorBlockEntity::new, ModBlocks.COAL_GENERATOR.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCableBlockEntity>> ENERGY_CABLE_BE =
            BLOCK_ENTITIES.register("energy_cable_be", () -> new BlockEntityType<>(
                    EnergyCableBlockEntity::new, ModBlocks.ENERGY_CABLE.get()));

    // ---------------------------------------------------------------- Energy matrix
    // Names must stay MATRIX_CONTROLLER / MATRIX_PORT: the matrix classes refer to them.
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MatrixControllerBlockEntity>> MATRIX_CONTROLLER =
            BLOCK_ENTITIES.register("matrix_controller_be", () -> new BlockEntityType<>(
                    MatrixControllerBlockEntity::new, ModBlocks.MATRIX_CONTROLLER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MatrixPortBlockEntity>> MATRIX_PORT =
            BLOCK_ENTITIES.register("matrix_port_be", () -> new BlockEntityType<>(
                    MatrixPortBlockEntity::new, ModBlocks.MATRIX_PORT.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColliderControllerBlockEntity>> COLLIDER_CONTROLLER =
            BLOCK_ENTITIES.register("collider_controller_be", () -> new BlockEntityType<>(
                    ColliderControllerBlockEntity::new, ModBlocks.COLLIDER_CONTROLLER.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColliderItemPortBlockEntity>> COLLIDER_ITEM_PORT =
            BLOCK_ENTITIES.register("collider_item_port_be", () -> new BlockEntityType<>(
                    ColliderItemPortBlockEntity::new, ModBlocks.COLLIDER_ITEM_PORT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ColliderPowerPortBlockEntity>> COLLIDER_POWER_PORT =
            BLOCK_ENTITIES.register("collider_power_port_be", () -> new BlockEntityType<>(
                    ColliderPowerPortBlockEntity::new, ModBlocks.COLLIDER_POWER_PORT.get()));



    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
