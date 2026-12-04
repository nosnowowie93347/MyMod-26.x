package net.princesssj.firstmod.multiblock;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.princesssj.firstmod.block.entity.ModBlockEntities; // adjust to wherever yours lives

/**
 * Exposes the ports to cables and machines.
 * In your main mod class constructor add:  modEventBus.addListener(MatrixCapabilities::register);
 */
public final class MatrixCapabilities {
    private MatrixCapabilities() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Energy.BLOCK,
                ModBlockEntities.MATRIX_PORT.get(),
                (port, side) -> port.getEnergyHandler());
    }
}
