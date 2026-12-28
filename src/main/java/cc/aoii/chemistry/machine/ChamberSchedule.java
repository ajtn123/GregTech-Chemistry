// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import java.util.Arrays;
import java.util.Objects;

/**
 * Persistent chamber identities serviced on the owner's server tick. The owner holds every paid
 * batch, including its rolled outputs and progress. A pass only decides what may run, in what order.
 */
public final class ChamberSchedule {
    public static final int BASE = ChamberLayout.PLANT.base;
    public static final int SIZE = ChamberLayout.PLANT.size;

    public enum State {
        MISSING, PAUSED, IDLE, AMBIGUOUS, UNAVAILABLE, SOURCE, CONDITIONS, POWER, PARALLELS, NITROGEN, VACUUM, OUTPUT, RUNNING
    }

    public record Capacity(int chambers, int parallels, long power, int nitrogen, int vacuum) {
        public Capacity(int chambers, int parallels, long power) {
            this(chambers, parallels, power, 0);
        }

        public Capacity(int chambers, int parallels, long power, int nitrogen) {
            this(chambers, parallels, power, nitrogen, 0);
        }

        public Capacity {
            if (chambers < 0 || chambers > ChamberLayout.COMPLEX.size || parallels < 0 || power < 0 || nitrogen < 0 || vacuum < 0) {
                throw new IllegalArgumentException("Invalid plant capacity");
            }
        }

        private boolean supports(Demand demand) {
            return demand.parallels <= parallels && demand.power <= power && demand.nitrogen <= nitrogen
                    && demand.vacuum <= vacuum;
        }
    }

    public record Demand(int parallels, long power, int nitrogen, int vacuum) {
        public Demand(int parallels, long power) {
            this(parallels, power, 0, 0);
        }

        public static Demand atPressure(int parallels, long power, int kpa) {
            return new Demand(parallels, power, ChamberPressure.required(kpa, parallels),
                    ChamberPressure.vacuumRequired(kpa, parallels));
        }

        public Demand {
            if (parallels < 1 || power < 1 || nitrogen < 0 || vacuum < 0 || nitrogen > 0 && vacuum > 0) {
                throw new IllegalArgumentException("Invalid batch demand");
            }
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

        /** Simulate with the remaining lanes, EU/t, nitrogen (mB) and pump capacity (kPa). */
        Demand prepare(int slot, int availableParallels, long availablePower, int availableNitrogen, int availableVacuum);
        State obstruction(int slot);

        /** The prepared order is still the only candidate. Commit its inputs and store its rolled batch. */
        boolean commit(int slot);
    }

    private final State[] states;
    private int firstPaid;
    private int firstWaiting;
    private int freeParallels;
    private long freePower;
    private int nitrogen;
    private int freeNitrogen;
    private int vacuum;
    private int freeVacuum;
    private long drawn;

    public ChamberSchedule() {
        this(ChamberLayout.PLANT);
    }

    public ChamberSchedule(ChamberLayout layout) {
        states = new State[layout.size];
        Arrays.fill(states, State.IDLE);
    }

    public State state(int slot) { return states[slot]; }
    public long drawn() { return drawn; }
    public int nitrogen() { return nitrogen; }
    public int reservedNitrogen() { return nitrogen - freeNitrogen; }
    public int vacuum() { return vacuum; }
    public int reservedVacuum() { return vacuum - freeVacuum; }
    public int firstWaiting() { return firstWaiting; }

    public int firstPaid() { return firstPaid; }

    public void restore(int waiting, int paid) {
        firstWaiting = Math.floorMod(waiting, states.length);
        firstPaid = Math.floorMod(paid, states.length);
        Arrays.fill(states, State.IDLE);
        drawn = 0;
        nitrogen = freeNitrogen = 0;
        vacuum = freeVacuum = 0;
    }

    /**
     * An explicit lookup (tick=false) never advances, rerolls or exports a paid job. The caller can
     * skip new searches on an unchanged inventory. Completed work is delivered before a new search.
     */
    public void visit(Jobs jobs, Capacity capacity, int enabled, boolean tick, boolean search) {
        if (capacity.chambers > states.length) throw new IllegalArgumentException("Too many chambers for this layout");
        freeParallels = capacity.parallels;
        freePower = capacity.power;
        nitrogen = freeNitrogen = capacity.nitrogen;
        vacuum = freeVacuum = capacity.vacuum;
        if (tick) drawn = 0;
        boolean released = false;
        int nextPaid = -1;
        int deferred = -1;
        for (int offset = 0; offset < states.length; offset++) {
            int slot = (firstPaid + offset) % states.length;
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
                if (!reserve(slot, demand)) {
                    // Prioritize a job that lost a shared resource to another slot. A job that
                    // cannot fit even by itself must not pin the rotation after a downgrade.
                    if (tick && deferred < 0 && capacity.supports(demand)) deferred = slot;
                    continue;
                }
                if (!tick) continue;
                states[slot] = Objects.requireNonNull(jobs.advance(slot));
                if (states[slot] != State.RUNNING) {
                    release(demand);
                    if (states[slot] == State.POWER && nextPaid >= 0 && deferred < 0) deferred = slot;
                    continue;
                }
                if (nextPaid < 0) nextPaid = (slot + 1) % states.length;
                drawn += demand.power;
                if (!jobs.finished(slot)) continue;
                // Finished products need no pressure support, even if the output is blocked.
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
        if (deferred >= 0) firstPaid = deferred;
        else if (nextPaid >= 0) firstPaid = nextPaid;
        if (!search && !released) return;

        // Completed batches can free capacity for a new admission. No new job can draw EU in this pass.
        if (released) {
            freeParallels = capacity.parallels;
            freePower = capacity.power;
            freeNitrogen = nitrogen;
            freeVacuum = vacuum;
            for (int slot = 0; slot < capacity.chambers; slot++) {
                var paid = jobs.current(slot);
                if (paid == null || states[slot] != State.RUNNING || jobs.finished(slot)) continue;
                freeParallels = Math.max(0, freeParallels - paid.parallels);
                freePower = Math.max(0, freePower - paid.power);
                freeNitrogen = Math.max(0, freeNitrogen - paid.nitrogen);
                freeVacuum = Math.max(0, freeVacuum - paid.vacuum);
            }
        }
        int start = firstWaiting;
        for (int offset = 0; offset < states.length; offset++) {
            int slot = (start + offset) % states.length;
            if (slot >= capacity.chambers || (enabled & (1 << slot)) == 0 || jobs.current(slot) != null) continue;
            if (freeParallels == 0 || freePower == 0) {
                states[slot] = freeParallels == 0 ? State.PARALLELS : State.POWER;
                continue;
            }
            var offer = jobs.prepare(slot, freeParallels, freePower, freeNitrogen, freeVacuum);
            if (offer == null) {
                states[slot] = Objects.requireNonNull(jobs.obstruction(slot));
                continue;
            }
            if (!reserve(slot, offer)) continue;
            if (!jobs.commit(slot)) {
                release(offer);
                states[slot] = Objects.requireNonNull(jobs.obstruction(slot));
                continue;
            }
            states[slot] = State.RUNNING;
            firstWaiting = (slot + 1) % states.length;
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
        if (demand.nitrogen > freeNitrogen) {
            states[slot] = State.NITROGEN;
            return false;
        }
        if (demand.vacuum > freeVacuum) {
            states[slot] = State.VACUUM;
            return false;
        }
        freeVacuum -= demand.vacuum;
        freeNitrogen -= demand.nitrogen;
        freePower -= demand.power;
        freeParallels -= demand.parallels;
        return true;
    }

    private void release(Demand demand) {
        freePower += demand.power;
        freeParallels += demand.parallels;
        freeNitrogen += demand.nitrogen;
        freeVacuum += demand.vacuum;
    }
}
