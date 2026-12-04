package net.princesssj.firstmod.item;

import net.minecraft.world.item.ToolMaterial;
import net.princesssj.firstmod.tags.ModTags;

public class ModToolTiers {
    public static final ToolMaterial AZURITE = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_AZURITE_TOOL,
            1200, 3f, 3f, 22, ModTags.Items.AZURITE_REPAIRABLE);

    // Same as AZURITE except mining speed (10 vs netherite's 9)
    public static final ToolMaterial AZURITE_PICKAXE = new ToolMaterial(ModTags.Blocks.INCORRECT_FOR_AZURITE_TOOL,
            1200, 10f, 3f, 22, ModTags.Items.AZURITE_REPAIRABLE);
}