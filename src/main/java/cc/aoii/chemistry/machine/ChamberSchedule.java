// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import java.util.Arrays;
import java.util.Objects;

/**
 * Four persistent chamber identities serviced on the owner's server tick. The owner holds every paid
 * batch, including its rolled outputs and progress. A pass only decides what may run, in what order.
 */
public final class ChamberSchedule {
    public static final int BASE = 2;
    public static final int SIZE = 4;

    public enum State {
        MISSING, PAUSED, IDLE, AMBIGUOUS, UNAVAILABLE, CONDITIONS, POWER, PARALLELS, OUTPUT, RUNNING
    }

    public record Capacity(int chambers, int parallels, long power) {
        public Capacity {
            if (chambers < 0 || chambers > SIZE || parallels < 0 || power < 0) {
                throw new IllegalArgumentException("Invalid plant capacity");
            }
        }
    }

    public record Demand(int parallels, long power) {
        public Demand {
            if (parallels < 1 || power < 1) throw new IllegalArgumentException("Invalid batch demand");
        }
    }

    public interface Jobs {
        /** Return the frozen demand, or null for an empty slot. */
        Demand current(int slot);
        boolean finished(int slot);

        /** Advance a previously paid batch by exactly one tick, or return its obstruction. */
        State advance(int slot);

        /** Export already rolled products. Clear the batch only on success. */
        boolean export(int slot);

        /** Simulate a new order. A null result must supply a reason through obstruction(). */
        Demand prepare(int slot, int availableParallels, long availablePower);
        State obstruction(int slot);

        /** The prepared order is still the only candidate. Commit its inputs and store its rolled batch. */
        boolean commit(int slot);
    }

    private final State[] states = new State[SIZE];
    private int firstPaid;
    private int firstWaiting;
    private int freeParallels;
    private long freePower;
    private long drawn;

    public ChamberSchedule() {
        Arrays.fill(states, State.IDLE);
    }

    public State state(int slot) { return states[slot]; }
    public long drawn() { return drawn; }
    public int firstWaiting() { return firstWaiting; }

    public int firstPaid() { return firstPaid; }

    public void restore(int waiting, int paid) {
        firstWaiting = Math.floorMod(waiting, SIZE);
        firstPaid = Math.floorMod(paid, SIZE);
        Arrays.fill(states, State.IDLE);
        drawn = 0;
    }

    /**
     * An explicit lookup (tick=false) never advances, rerolls or exports a paid job. The caller can
     * skip new searches on an unchanged inventory. Completed work is delivered before a new search.
     */
    public void visit(Jobs jobs, Capacity capacity, int enabled, boolean tick, boolean search) {
        freeParallels = capacity.parallels;
        freePower = capacity.power;
        if (tick) drawn = 0;
        boolean released = false;
        int nextPaid = -1;
        for (int offset = 0; offset < SIZE; offset++) {
            int slot = (firstPaid + offset) % SIZE;
            if (slot >= capacity.chambers) {
                states[slot] = State.MISSING;
                continue;
            }
            if ((enabled & (1 << slot)) == 0) {
                states[slot] = State.PAUSED;
                continue;
            }
            var demand = jobs.current(slot);
            if (demand == null) {
                if (states[slot] == State.PAUSED || states[slot] == State.MISSING) states[slot] = State.IDLE;
                continue;
            }
            if (!jobs.finished(slot)) {
                if (!reserve(slot, demand)) continue;
                if (!tick) continue;
                states[slot] = Objects.requireNonNull(jobs.advance(slot));
                if (states[slot] != State.RUNNING) {
                    freePower += demand.power;
                    freeParallels += demand.parallels;
                    continue;
                }
                if (nextPaid < 0) nextPaid = (slot + 1) % SIZE;
                drawn += demand.power;
                if (!jobs.finished(slot)) continue;
                // Even if its products must be buffered, this job no longer needs a parallel.
                released = true;
            }
            // Held products need neither power nor a free parallel. Never pay the last tick twice.
            if (tick && jobs.export(slot)) {
                states[slot] = State.IDLE;
                released = true;
            } else {
                states[slot] = State.OUTPUT;
            }
        }
        if (nextPaid != -1) firstPaid = nextPaid;
        if (!search && !released) return;

        // Completed batches can free capacity for a new admission. No new job can draw EU in this pass.
        if (released) {
            freeParallels = capacity.parallels;
            freePower = capacity.power;
            for (int slot = 0; slot < capacity.chambers; slot++) {
                var paid = jobs.current(slot);
                if (paid == null || states[slot] != State.RUNNING || jobs.finished(slot)) continue;
                freeParallels = Math.max(0, freeParallels - paid.parallels);
                freePower = Math.max(0, freePower - paid.power);
            }
        }
        int start = firstWaiting;
        for (int offset = 0; offset < SIZE; offset++) {
            int slot = (start + offset) % SIZE;
            if (slot >= capacity.chambers || (enabled & (1 << slot)) == 0 || jobs.current(slot) != null) continue;
            if (freeParallels == 0 || freePower == 0) {
                states[slot] = freeParallels == 0 ? State.PARALLELS : State.POWER;
                continue;
            }
            var offer = jobs.prepare(slot, freeParallels, freePower);
            if (offer == null) {
                states[slot] = Objects.requireNonNull(jobs.obstruction(slot));
                continue;
            }
            if (!reserve(slot, offer)) continue;
            if (!jobs.commit(slot)) {
                freePower += offer.power;
                freeParallels += offer.parallels;
                states[slot] = Objects.requireNonNull(jobs.obstruction(slot));
                continue;
            }
            states[slot] = State.RUNNING;
            firstWaiting = (slot + 1) % SIZE;
        }
    }

    private boolean reserve(int slot, Demand demand) {
        if (demand.parallels > freeParallels) {
            states[slot] = State.PARALLELS;
            return false;
        }
        if (demand.power > freePower) {
            states[slot] = State.POWER;
            return false;
        }
        freePower -= demand.power;
        freeParallels -= demand.parallels;
        return true;
    }
}
