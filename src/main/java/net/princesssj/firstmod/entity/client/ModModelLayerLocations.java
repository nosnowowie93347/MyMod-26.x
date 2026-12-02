package net.princesssj.firstmod.entity.client;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import net.princesssj.firstmod.FirstMod;

public class ModModelLayerLocations {
    public static final ModelLayerLocation DODO =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "dodo"), "main");
}