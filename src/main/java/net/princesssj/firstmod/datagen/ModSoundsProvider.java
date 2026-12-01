package net.princesssj.firstmod.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.sound.ModSounds;

public class ModSoundsProvider extends SoundDefinitionsProvider {
    public ModSoundsProvider(PackOutput output) {
        super(output, FirstMod.MOD_ID);
    }

    @Override
    public void registerSounds() {
        add(ModSounds.VALUABLES_FOUND.get(), definition().subtitle("sounds.firstmod.valuables_found")
                .with(sound(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "valuables_found"))));
        add(ModSounds.VALUABLES_NOT_FOUND.get(), definition().subtitle("sounds.firstmod.valuables_not_found")
                .with(sound(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "valuables_not_found"))));

        add(ModSounds.BAR_BRAWL.get(), definition().subtitle("sounds.firstmod.bar_brawl")
                .with(sound(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "bar_brawl")).stream()));
    }
}