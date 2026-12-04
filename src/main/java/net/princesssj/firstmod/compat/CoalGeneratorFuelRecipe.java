package net.princesssj.firstmod.compat;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public record CoalGeneratorFuelRecipe(
        List<ItemStack> fuels,
        int burnTime,
        int totalEnergy
) {
    public static final int FE_PER_TICK = 40;

    public CoalGeneratorFuelRecipe(List<ItemStack> fuels, int burnTime) {
        this(fuels, burnTime, burnTime * FE_PER_TICK);
    }
}
