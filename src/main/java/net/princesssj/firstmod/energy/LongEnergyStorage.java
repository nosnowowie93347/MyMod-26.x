package net.princesssj.firstmod.energy;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jetbrains.annotations.Nullable;

/**
 * Long-backed FE storage. Capacity can go far past Integer.MAX_VALUE; individual
 * insert/extract calls are still int, because that's what EnergyHandler uses.
 *
 * maxTransfer is a PER-TICK budget for each direction (in and out counted separately),
 * not a per-call limit, so a cable can't get around it by making lots of small calls.
 * The owner must call resetTickBudget() once at the start of every tick.
 */
public class LongEnergyStorage extends SnapshotJournal<LongEnergyStorage.State> implements EnergyHandler {
    /**
     * Everything insert/extract can change has to be in the snapshot,
     * otherwise an aborted transaction would leave the tick counters wrong.
     */
    public record State(long energy, long insertedThisTick, long extractedThisTick) {}

    private long energy;
    private long capacity;
    private long maxTransfer;
    private long insertedThisTick;
    private long extractedThisTick;
    @Nullable
    private final Runnable onChanged;

    public LongEnergyStorage(long capacity, long maxTransfer, @Nullable Runnable onChanged) {
        this.capacity = Math.max(0L, capacity);
        this.maxTransfer = Math.max(0L, maxTransfer);
        this.onChanged = onChanged;
    }

    /** Clamps stored energy down if the new capacity is smaller. */
    public void setLimits(long capacity, long maxTransfer) {
        this.capacity = Math.max(0L, capacity);
        this.maxTransfer = Math.max(0L, maxTransfer);
        if (energy > this.capacity) {
            energy = this.capacity;
        }
    }

    public void resetTickBudget() {
        insertedThisTick = 0L;
        extractedThisTick = 0L;
    }

    public long getLongMaxTransfer() {
        return maxTransfer;
    }

    public void setLongEnergy(long energy) {
        this.energy = Math.clamp(energy, 0L, capacity);
    }

    // ---------------------------------------------------------------- EnergyHandler

    @Override
    public long getAmountAsLong() {
        return energy;
    }

    @Override
    public long getCapacityAsLong() {
        return capacity;
    }

    @Override
    public int getAmountAsInt() {
        return (int) Math.min(energy, Integer.MAX_VALUE);
    }

    @Override
    public int getCapacityAsInt() {
        return (int) Math.min(capacity, Integer.MAX_VALUE);
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        if (amount <= 0) return 0;
        // max(0, ...) guards against energy > capacity (e.g. right after loading),
        // which would otherwise make this return a negative number.
        long space = Math.max(0L, capacity - energy);
        long budget = Math.max(0L, maxTransfer - insertedThisTick);
        int inserted = (int) Math.min(amount, Math.min(space, budget));
        if (inserted > 0) {
            updateSnapshots(transaction);
            energy += inserted;
            insertedThisTick += inserted;
        }
        return inserted;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        if (amount <= 0) return 0;
        long budget = Math.max(0L, maxTransfer - extractedThisTick);
        int extracted = (int) Math.min(amount, Math.min(energy, budget));
        if (extracted > 0) {
            updateSnapshots(transaction);
            energy -= extracted;
            extractedThisTick += extracted;
        }
        return extracted;
    }

    // ---------------------------------------------------------------- SnapshotJournal

    @Override
    protected State createSnapshot() {
        return new State(energy, insertedThisTick, extractedThisTick);
    }

    @Override
    protected void revertToSnapshot(State snapshot) {
        energy = snapshot.energy();
        insertedThisTick = snapshot.insertedThisTick();
        extractedThisTick = snapshot.extractedThisTick();
    }

    @Override
    protected void onRootCommit(State originalState) {
        if (originalState.energy() != energy && onChanged != null) {
            onChanged.run();
        }
    }

    // ---------------------------------------------------------------- Saving

    /**
     * Only the energy is saved. Capacity and transfer rate come from the structure
     * (cells / providers) and are recomputed every time it forms.
     */
    public void serialize(ValueOutput output) {
        output.putLong("Energy", energy);
    }

    public void deserialize(ValueInput input) {
        // Deliberately not clamped: capacity is 0 until the structure validates,
        // and validation clamps it then.
        energy = Math.max(0L, input.getLongOr("Energy", 0L));
    }

    public long extractInternal(long maxAmount, TransactionContext transaction) {
        if (maxAmount <= 0 || energy <= 0) return 0L;
        long extracted = Math.min(energy, maxAmount);
        updateSnapshots(transaction);
        energy -= extracted;
        return extracted;
    }
}
