package net.princesssj.firstmod.worldgen.tree;

import net.minecraft.world.level.block.grower.TreeGrower;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.worldgen.ModConfiguredFeatures;

import java.util.Optional;

public class ModTreeGrowers {
    public static final TreeGrower DRIFTWOOD = new TreeGrower(FirstMod.MOD_ID + ":driftwood",
            Optional.empty(), Optional.of(ModConfiguredFeatures.DRIFTWOOD_KEY), Optional.empty());
}