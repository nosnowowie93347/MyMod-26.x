package net.princesssj.firstmod.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.custom.*;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ConditionalItemModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.conditional.HasComponent;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.data.PackOutput;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.data.ModDataComponents;
import net.princesssj.firstmod.item.ModArmorMaterials;
import net.princesssj.firstmod.item.ModItems;

import java.util.Optional;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output, FirstMod.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(ModItems.AZURITE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.RAW_AZURITE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SINGULARITY.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.METAL_DETECTOR.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ONION.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.END_FIRE_STARTER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.WRENCH.get(), ModelTemplates.FLAT_HANDHELD_ITEM);

        itemModels.generateFlatItem(ModItems.AZURITE_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.AZURITE_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.AZURITE_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.AZURITE_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.AZURITE_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateSpear(ModItems.AZURITE_SPEAR.get());

        itemModels.generateTrimmableItem(ModItems.AZURITE_HELMET.get(), ModArmorMaterials.AZURITE_KEY, ItemModelGenerators.TRIM_PREFIX_HELMET, false);
        itemModels.generateTrimmableItem(ModItems.AZURITE_CHESTPLATE.get(), ModArmorMaterials.AZURITE_KEY, ItemModelGenerators.TRIM_PREFIX_CHESTPLATE, false);
        itemModels.generateTrimmableItem(ModItems.AZURITE_LEGGINGS.get(), ModArmorMaterials.AZURITE_KEY, ItemModelGenerators.TRIM_PREFIX_LEGGINGS, false);
        itemModels.generateTrimmableItem(ModItems.AZURITE_BOOTS.get(), ModArmorMaterials.AZURITE_KEY, ItemModelGenerators.TRIM_PREFIX_BOOTS, false);

        itemModels.generateFlatItem(ModItems.AZURITE_HORSE_ARMOR.get(), ModelTemplates.FLAT_ITEM);

        ItemModel.Unbaked unbakedDataTablet = ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModItems.DATA_TABLET.get(), ModelTemplates.FLAT_ITEM));
        ItemModel.Unbaked unbakedDataTabletOn = ItemModelUtils.plainModel(itemModels.createFlatItemModel(ModItems.DATA_TABLET.get(), "_on", ModelTemplates.FLAT_ITEM));
        itemModels.itemModelOutput.register(ModItems.DATA_TABLET.get(),
                new ClientItem(new ConditionalItemModel.Unbaked(Optional.empty(), new HasComponent(ModDataComponents.COORDINATES.get(), false),
                        unbakedDataTabletOn, unbakedDataTablet), new ClientItem.Properties(false, false, 1f)));

        itemModels.createFlatItemModel(ModItems.AZURITE_BOW.get(), ModelTemplates.BOW);
        itemModels.generateBow(ModItems.AZURITE_BOW.get());

        itemModels.generateFlatItem(ModItems.BAR_BRAWL_MUSIC_DISC.get(), ModelTemplates.FLAT_ITEM);

        itemModels.generateFlatItem(ModItems.DODO_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.WARTURTLE_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);


        /* BLOCKS */
        blockModels.createTrivialCube(ModBlocks.RAW_AZURITE_BLOCK.get());
        blockModels.createTrivialCube(ModBlocks.AZURITE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.AZURITE_DEEPSLATE_ORE.get());
        blockModels.createTrivialCube(ModBlocks.AZURITE_NETHER_ORE.get());
        blockModels.createTrivialCube(ModBlocks.AZURITE_END_ORE.get());
        blockModels.createTrivialCube(ModBlocks.MAGIC_BLOCK.get());

        blockModels.family(ModBlocks.AZURITE_BLOCK.get())
                .stairs(ModBlocks.AZURITE_STAIRS.get())
                .slab(ModBlocks.AZURITE_SLAB.get())
                .pressurePlate(ModBlocks.AZURITE_PRESSURE_PLATE.get())
                .button(ModBlocks.AZURITE_BUTTON.get())
                .fence(ModBlocks.AZURITE_FENCE.get())
                .fenceGate(ModBlocks.AZURITE_FENCE_GATE.get())
                .wall(ModBlocks.AZURITE_WALL.get())
                .door(ModBlocks.AZURITE_DOOR.get())
                .trapdoor(ModBlocks.AZURITE_TRAPDOOR.get());

        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.AZURITE_LAMP.get()).with(BlockModelGenerators.createBooleanModelDispatch(AzuriteLampBlock.CLICKED,
                        BlockModelGenerators.plainVariant(blockModels.createSuffixedVariant(ModBlocks.AZURITE_LAMP.get(), "_on", ModelTemplates.CUBE_ALL, TextureMapping::cube)),
                        BlockModelGenerators.plainVariant(TexturedModel.CUBE.create(ModBlocks.AZURITE_LAMP.get(), blockModels.modelOutput)))));

        blockModels.createCropBlock(ModBlocks.ONION_CROP.get(), OnionCropBlock.AGE, 0, 1, 2, 3);

        blockModels.createFurnace(ModBlocks.CRYSTALLIZER.get(), TexturedModel.ORIENTABLE);
        blockModels.createTrivialCube(ModBlocks.CREATIVE_ENERGY_SOURCE.get());
        createCoalGenerator(blockModels, ModBlocks.COAL_GENERATOR.get());
        createEnergyCable(blockModels, ModBlocks.ENERGY_CABLE.get());

        blockModels.woodProvider(ModBlocks.DRIFTWOOD_LOG.get()).logWithHorizontal(ModBlocks.DRIFTWOOD_LOG.get()).wood(ModBlocks.DRIFTWOOD_WOOD.get());
        blockModels.woodProvider(ModBlocks.STRIPPED_DRIFTWOOD_LOG.get()).logWithHorizontal(ModBlocks.STRIPPED_DRIFTWOOD_LOG.get()).wood(ModBlocks.STRIPPED_DRIFTWOOD_WOOD.get());

        blockModels.createTrivialCube(ModBlocks.DRIFTWOOD_PLANKS.get());
        blockModels.createTintedLeaves(ModBlocks.DRIFTWOOD_LEAVES.get(), TexturedModel.LEAVES, -12012265);

        blockModels.createPlantWithDefaultItem(ModBlocks.DRIFTWOOD_SAPLING.get(), ModBlocks.POTTED_DRIFTWOOD_SAPLING.get(), BlockModelGenerators.PlantType.NOT_TINTED);

        blockModels.createTrivialCube(ModBlocks.KAUPEN_PORTAL.get());

        /* ENERGY MATRIX */
        // Plain cube_all models; each uses textures/block/<block name>.png.
        // The glass needs no render type: its see-through pixels make it render as cutout.
        blockModels.createTrivialCube(ModBlocks.MATRIX_CASING.get());
        blockModels.createTrivialCube(ModBlocks.MATRIX_GLASS.get());
        blockModels.createTrivialCube(ModBlocks.MATRIX_CONTROLLER.get());
        blockModels.createTrivialCube(ModBlocks.MATRIX_PORT.get());
        blockModels.createTrivialCube(ModBlocks.MATRIX_ENERGY_CELL.get());
        blockModels.createTrivialCube(ModBlocks.MATRIX_ENERGY_PROVIDER.get());

        blockModels.createTrivialCube(ModBlocks.COLLIDER_CASING.get());
        blockModels.createTrivialCube(ModBlocks.COLLIDER_GLASS.get());
        blockModels.createTrivialCube(ModBlocks.MAGNETIC_COIL.get());
        blockModels.createTrivialCube(ModBlocks.SINGULARITY_CORE.get());
        blockModels.createTrivialCube(ModBlocks.COLLIDER_POWER_PORT.get());
        blockModels.createTrivialCube(ModBlocks.COLLIDER_ITEM_PORT.get());

// Horizontally rotated controller (expects collider_controller_front.png, _side.png, _top.png)
        blockModels.createHorizontallyRotatedBlock(
                ModBlocks.COLLIDER_CONTROLLER.get(),
                TexturedModel.ORIENTABLE_ONLY_TOP
        );
    }

    private void createCoalGenerator(BlockModelGenerators blockModels, Block block) {
        Material top = new Material(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/coal_generator_top"));
        Material side = new Material(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/coal_generator_side"));
        Material frontOff = new Material(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/coal_generator_front"));
        Material frontOn = new Material(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/coal_generator_front_on"));

        // 1. Unlit orientable model (firstmod:block/coal_generator)
        TextureMapping unlitMapping = new TextureMapping()
                .put(TextureSlot.TOP, top)
                .put(TextureSlot.SIDE, side)
                .put(TextureSlot.FRONT, frontOff);
        Identifier unlitModel = ModelTemplates.CUBE_ORIENTABLE.create(block, unlitMapping, blockModels.modelOutput);

        // 2. Lit orientable model (firstmod:block/coal_generator_on)
        TextureMapping litMapping = new TextureMapping()
                .put(TextureSlot.TOP, top)
                .put(TextureSlot.SIDE, side)
                .put(TextureSlot.FRONT, frontOn);
        Identifier litModel = ModelTemplates.CUBE_ORIENTABLE.createWithSuffix(block, "_on", litMapping, blockModels.modelOutput);

        // 3. Blockstate with LIT (unlit/lit) and FACING (N/E/S/W) rotations
        blockModels.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(block)
                        .with(PropertyDispatch.initial(CoalGeneratorBlock.LIT)
                                .select(false, BlockModelGenerators.plainVariant(unlitModel))
                                .select(true, BlockModelGenerators.plainVariant(litModel)))
                        .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING)
        );

        // 4. Client item model pointing to the unlit block model
        blockModels.registerSimpleItemModel(block, ModelLocationUtils.getModelLocation(block));
    }

    private void createEnergyCable(BlockModelGenerators blockModels, Block block) {
        Identifier coreModel = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/energy_cable_core");
        Identifier armNormal = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/energy_cable_arm");
        Identifier armExtract = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/energy_cable_arm_extract");
        Identifier armInsert = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "block/energy_cable_arm_insert");

        MultiVariant coreVariant = BlockModelGenerators.plainVariant(coreModel);
        MultiVariant normalVariant = BlockModelGenerators.plainVariant(armNormal);
        MultiVariant extractVariant = BlockModelGenerators.plainVariant(armExtract);
        MultiVariant insertVariant = BlockModelGenerators.plainVariant(armInsert);

        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(coreVariant);

        addCableDirection(generator, EnergyCableBlock.NORTH, normalVariant, extractVariant, insertVariant);
        addCableDirection(generator, EnergyCableBlock.EAST,
                normalVariant.with(BlockModelGenerators.Y_ROT_90),
                extractVariant.with(BlockModelGenerators.Y_ROT_90),
                insertVariant.with(BlockModelGenerators.Y_ROT_90));
        addCableDirection(generator, EnergyCableBlock.SOUTH,
                normalVariant.with(BlockModelGenerators.Y_ROT_180),
                extractVariant.with(BlockModelGenerators.Y_ROT_180),
                insertVariant.with(BlockModelGenerators.Y_ROT_180));
        addCableDirection(generator, EnergyCableBlock.WEST,
                normalVariant.with(BlockModelGenerators.Y_ROT_270),
                extractVariant.with(BlockModelGenerators.Y_ROT_270),
                insertVariant.with(BlockModelGenerators.Y_ROT_270));
        addCableDirection(generator, EnergyCableBlock.UP,
                normalVariant.with(BlockModelGenerators.X_ROT_270),
                extractVariant.with(BlockModelGenerators.X_ROT_270),
                insertVariant.with(BlockModelGenerators.X_ROT_270));
        addCableDirection(generator, EnergyCableBlock.DOWN,
                normalVariant.with(BlockModelGenerators.X_ROT_90),
                extractVariant.with(BlockModelGenerators.X_ROT_90),
                insertVariant.with(BlockModelGenerators.X_ROT_90));

        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, coreModel);
    }

    private static void addCableDirection(MultiPartGenerator generator,
                                          EnumProperty<ConnectionMode> property,
                                          MultiVariant normal,
                                          MultiVariant extract,
                                          MultiVariant insert) {
        generator.with(BlockModelGenerators.condition().term(property, ConnectionMode.NORMAL), normal);
        generator.with(BlockModelGenerators.condition().term(property, ConnectionMode.EXTRACT), extract);
        generator.with(BlockModelGenerators.condition().term(property, ConnectionMode.INSERT), insert);
    }

}