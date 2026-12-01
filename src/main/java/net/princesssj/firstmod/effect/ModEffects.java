package net.princesssj.firstmod.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.princesssj.firstmod.FirstMod;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, FirstMod.MOD_ID);

    public static final Holder<MobEffect> STINKY_EFFECT = MOB_EFFECTS.register("stinky",
            () -> new StinkyEffect(MobEffectCategory.NEUTRAL, 0xd95218));


    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}