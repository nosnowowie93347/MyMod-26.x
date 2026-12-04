package net.princesssj.firstmod.energy;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * The handler a Matrix Port exposes to cables. It looks the matrix storage up on
 * every call instead of holding a fixed reference, because the structure can
 * form, break and re-form while the port stays put.
 */
public class PortEnergyHandler implements EnergyHandler {
    /** Returns the formed matrix's storage, or null when the port isn't part of a formed matrix. */
    private final Supplier<LongEnergyStorage> storage;
    private final BooleanSupplier outputMode;

    public PortEnergyHandler(Supplier<LongEnergyStorage> storage, BooleanSupplier outputMode) {
        this.storage = storage;
        this.outputMode = outputMode;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        LongEnergyStorage s = storage.get();
        return s == null || outputMode.getAsBoolean() ? 0 : s.insert(amount, transaction);
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        LongEnergyStorage s = storage.get();
        return s == null || !outputMode.getAsBoolean() ? 0 : s.extract(amount, transaction);
    }

    @Override
    public long getAmountAsLong() {
        LongEnergyStorage s = storage.get();
        return s == null ? 0L : s.getAmountAsLong();
    }

    @Override
    public long getCapacityAsLong() {
        LongEnergyStorage s = storage.get();
        return s == null ? 0L : s.getCapacityAsLong();
    }

    @Override
    public int getAmountAsInt() {
        return (int) Math.min(getAmountAsLong(), Integer.MAX_VALUE);
    }

    @Override
    public int getCapacityAsInt() {
        return (int) Math.min(getCapacityAsLong(), Integer.MAX_VALUE);
    }
}
