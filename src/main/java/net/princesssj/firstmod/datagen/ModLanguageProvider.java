package net.princesssj.firstmod.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.item.ModItems;

public class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput output) {
        super(output, FirstMod.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        /* ITEMS */
        add(ModItems.AZURITE.get(), "Azurite");
        add(ModItems.RAW_AZURITE.get(), "Raw Azurite");
        add(ModItems.ONION.get(), "Onion");
        add(ModItems.END_FIRE_STARTER.get(), "End Fire Starter");
        add(ModItems.METAL_DETECTOR.get(), "Metal Detector");
        add("item.firstmod.metal_detector.no_valuables", "No Valuables Found!");

        add(ModItems.AZURITE_SWORD.get(), "Azurite Sword");
        add(ModItems.AZURITE_PICKAXE.get(), "Azurite Pickaxe");
        add(ModItems.AZURITE_SHOVEL.get(), "Azurite Shovel");
        add(ModItems.AZURITE_AXE.get(), "Azurite Axe");
        add(ModItems.AZURITE_HOE.get(), "Azurite Hoe");
        add(ModItems.AZURITE_SPEAR.get(), "Azurite Spear");

        add(ModItems.AZURITE_HELMET.get(), "Azurite Helmet");
        add(ModItems.AZURITE_CHESTPLATE.get(), "Azurite Chestplate");
        add(ModItems.AZURITE_LEGGINGS.get(), "Azurite Leggings");
        add(ModItems.AZURITE_BOOTS.get(), "Azurite Boots");

        add(ModItems.AZURITE_HORSE_ARMOR.get(), "Azurite Horse Armor");
        add(ModItems.DATA_TABLET.get(), "Data Tablet");
        add(ModItems.AZURITE_BOW.get(), "Azurite Bow");
        add(ModItems.ONION_SEEDS.get(), "Onion Seeds");
        add(ModItems.BAR_BRAWL_MUSIC_DISC.get(), "Bar Brawl Music Disc");

        add("item.minecraft.potion.effect.stinky_potion", "Stinky Potion");
        add("item.minecraft.splash_potion.effect.stinky_potion", "Stinky Splash Potion");
        add("item.minecraft.lingering_potion.effect.stinky_potion", "Stinky Lingering Potion");

        add(ModItems.DODO_SPAWN_EGG.get(), "Dodo Spawn Egg");
        add(ModItems.WARTURTLE_SPAWN_EGG.get(), "Warturtle Spawn Egg");

        /* BLOCKS */
        add(ModBlocks.AZURITE_BLOCK.get(), "Block of Azurite");
        add(ModBlocks.RAW_AZURITE_BLOCK.get(), "Block of Raw Azurite");
        add(ModBlocks.AZURITE_ORE.get(), "Azurite Ore");
        add(ModBlocks.AZURITE_DEEPSLATE_ORE.get(), "Azurite Deepslate Ore");
        add(ModBlocks.AZURITE_NETHER_ORE.get(), "Azurite Nether Ore");
        add(ModBlocks.AZURITE_END_ORE.get(), "Azurite End Ore");
        add(ModBlocks.MAGIC_BLOCK.get(), "Magic Block");
        add(ModBlocks.AZURITE_STAIRS.get(), "Azurite Stairs");
        add(ModBlocks.AZURITE_SLAB.get(), "Azurite Slab");
        add(ModBlocks.AZURITE_BUTTON.get(), "Azurite Button");
        add(ModBlocks.AZURITE_PRESSURE_PLATE.get(), "Azurite Pressure Plate");
        add(ModBlocks.AZURITE_FENCE.get(), "Azurite Fence");
        add(ModBlocks.AZURITE_FENCE_GATE.get(), "Azurite Fence Gate");
        add(ModBlocks.AZURITE_WALL.get(), "Azurite Wall");
        add(ModBlocks.AZURITE_DOOR.get(), "Azurite Door");
        add(ModBlocks.AZURITE_TRAPDOOR.get(), "Azurite Trapdoor");

        add(ModBlocks.AZURITE_LAMP.get(), "Azurite Lamp");
        add(ModBlocks.CRYSTALLIZER.get(), "Crystallizer");
        add(ModBlocks.CREATIVE_ENERGY_SOURCE.get(), "Creative Energy Block");
        add(ModBlocks.COAL_GENERATOR.get(), "Coal Generator");
        add(ModBlocks.ENERGY_CABLE.get(), "Energy Cable");

        add(ModBlocks.ONION_CROP.get(), "Onion Crop");

        add(ModBlocks.DRIFTWOOD_LOG.get(), "Driftwood Log");
        add(ModBlocks.DRIFTWOOD_PLANKS.get(), "Driftwood Planks");
        add(ModBlocks.DRIFTWOOD_WOOD.get(), "Driftwood Wood");
        add(ModBlocks.STRIPPED_DRIFTWOOD_LOG.get(), "Stripped Driftwood Log");
        add(ModBlocks.STRIPPED_DRIFTWOOD_WOOD.get(), "Stripped Driftwood Wood");
        add(ModBlocks.DRIFTWOOD_LEAVES.get(), "Driftwood Leaves");

        add(ModBlocks.DRIFTWOOD_SAPLING.get(), "Driftwood Sapling");
        add(ModBlocks.POTTED_DRIFTWOOD_SAPLING.get(), "Potted Driftwood Sapling");

        add(ModBlocks.KAUPEN_PORTAL.get(), "Kaupen Portal");

        add(ModBlocks.MATRIX_CASING.get(), "Energy Matrix Casing");
        add(ModBlocks.MATRIX_GLASS.get(), "Energy Matrix Glass");
        add(ModBlocks.MATRIX_CONTROLLER.get(), "Energy Matrix Controller");
        add(ModBlocks.MATRIX_PORT.get(), "Energy Matrix Port");
        add(ModBlocks.MATRIX_ENERGY_CELL.get(), "Energy Matrix Cell");
        add(ModBlocks.MATRIX_ENERGY_PROVIDER.get(), "Energy Matrix Provider");



        /* PAINTINGS & JUKEBOX */
        add("painting.firstmod.shrimp.title", "Shrimp");
        add("painting.firstmod.shrimp.author", "NanoAttack");
        add("painting.firstmod.saw_them.title", "Saw Them");
        add("painting.firstmod.saw_them.author", "NanoAttack");
        add("painting.firstmod.world.title", "World");
        add("painting.firstmod.world.author", "NanoAttack");

        add("jukebox_song.firstmod.bar_brawl", "Bryan Tech - Bar Brawl (CC0)");

        add("config.jade.plugin_firstmod.crystallizer_data", "Crystallizer Info");
        add("config.jade.plugin_firstmod.energy_cable_data", "Energy Cable Info");
        add("config.jade.plugin_firstmod.coal_generator_data", "Coal Generator Info");

        /* STATS, EFFECTS, DEATH MESSAGES & SOUNDS */
        add("stat.firstmod.valuables_found", "Valuables Found");

        add("effect.firstmod.stinky", "Stinky");
        add("effect.firstmod.stinky.description", "Causes entities around you to take damage");

        add("death.attack.stinky", "%s was stinkied to death!");
        add("death.attack.stinky.player", "%s was stinkied to death trying to outrun %s");

        add("sounds.firstmod.valuables_found", "Found Valuables");
        add("sounds.firstmod.valuables_not_found", "Did not find Valuables");
        add("sounds.firstmod.bar_brawl", "Playing Bar Brawl Music Disc");

        /* TOOLTIPS */
        add("tooltip.firstmod.onion.tooltip", "Tastes like an Onion...");
        add("tooltip.firstmod.magic_block.tooltip", "It's quite §9MAGICAL§r");
        add("tooltip.firstmod.metal_detector.shift_down", "Discover valuables by clicking on Blocks");
        add("tooltip.firstmod.metal_detector", "Press §eShift§r for more Information");

        /* ENTITIES */
        add("entity.firstmod.dodo", "Dodo");
        add("entity.firstmod.warturtle", "Warturtle");

        /* ADVANCEMENTS */
        add("advancements.firstmod.root.title", "Modded Advancements");
        add("advancements.firstmod.root.description", "These Advancements Are Pretty Cool!");
        add("advancements.firstmod.plant_custom.title", "Plant a Custom Plant");
        add("advancements.firstmod.plant_custom.description", "Planting these custom plants is pretty neat!");
        add("advancements.firstmod.metal_detector.title", "Detected Valuables");
        add("advancements.firstmod.metal_detector.description", "Try finding valuables with the Metal Detector");
    }
}
