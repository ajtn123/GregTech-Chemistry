// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/** The fitted hardware sets the batch limit. Neither froth volume nor collected vapor changes the vacuum. */
public record DryingChamber(int trays, boolean vibrationUnit, boolean advancedPorts) {
    public static final int MAX_TRAYS = 3;
    public static final DryingChamber BARE = new DryingChamber(0, false, false);

    public enum Mode { VACUUM, DEHYDRATION }
    public enum Missing { NONE, TRAYS, VIBRATION, HEAT, PUMP }

    public DryingChamber {
        if (trays < 0 || trays > MAX_TRAYS) throw new IllegalArgumentException("Invalid number of tray banks");
    }

    /** A job keeps its admission requirements through a change of mode, repair, or reload. */
    public record Charge(Mode mode, int trays, boolean vibrationUnit, int kelvin) {
        public Charge {
            if (mode == null || trays < 0 || trays > MAX_TRAYS || kelvin < 0 ||
                    (mode == Mode.VACUUM ? vibrationUnit : trays != 0)) {
                throw new IllegalArgumentException("Invalid dryer charge");
            }
        }

        public int vacuum() {
            return mode == Mode.VACUUM ? 1 + trays : vibrationUnit ? 2 : 0;
        }
    }

    public Charge charge(Mode mode, int kelvin) {
        return new Charge(mode, mode == Mode.VACUUM ? trays : 0, mode == Mode.DEHYDRATION && vibrationUnit, kelvin);
    }

    public boolean expanded(Mode mode) {
        return mode == Mode.VACUUM ? trays > 0 : vibrationUnit;
    }

    public Missing missing(Charge job, int heat, int vacuum) {
        if (advancedPorts && !expanded(job.mode)) {
            return job.mode == Mode.VACUUM ? Missing.TRAYS : Missing.VIBRATION;
        }
        if (trays < job.trays) return Missing.TRAYS;
        if (job.vibrationUnit && !vibrationUnit) return Missing.VIBRATION;
        if (heat < job.kelvin) return Missing.HEAT;
        return vacuum < job.vacuum() ? Missing.PUMP : Missing.NONE;
    }

    public long parallels(Mode mode, long coilLimit) {
        if (mode == Mode.VACUUM && trays == 0) return 1;
        int multiplier = mode == Mode.VACUUM ? trays : vibrationUnit ? 2 : 1;
        return coilLimit > Long.MAX_VALUE / multiplier ? Long.MAX_VALUE : multiplier * Math.max(1L, coilLimit);
    }

    public int threads(Mode mode, int installed) {
        return expanded(mode) ? Math.max(1, installed) : 1;
    }
}
