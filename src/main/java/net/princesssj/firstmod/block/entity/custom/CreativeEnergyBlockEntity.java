package net.princesssj.firstmod.block.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.princesssj.firstmod.block.entity.ModBlockEntities;

public class CreativeEnergyBlockEntity extends BlockEntity {
    public final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(100000, 0, 10000);

    public CreativeEnergyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CREATIVE_ENERGY_BE.get(), pos, state);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide()) {
            return;
        }

        // Keep internal buffer full (infinite power)
        energyStorage.set(100000);

        // Push FE to any adjacent block that has an Energy capability
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, neighborPos, direction.getOpposite());

            if (target != null) {
                try (Transaction transaction = Transaction.openRoot()) {
                    target.insert(500, transaction);
                    transaction.commit();
                }
            }
        }
    }
}
