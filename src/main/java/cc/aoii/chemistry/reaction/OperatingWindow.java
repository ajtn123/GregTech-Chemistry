// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

/**
 * Numeric setpoints of an electrically heated, pressure-regulated vessel. Temperature is in K and
 * pressure is absolute kPa. Only the two controls affect performance. No inventory is consulted.
 */
public record OperatingWindow(int minKelvin, int maxKelvin, int minKpa, int maxKpa, boolean favorPressure) {
    public record Point(int kelvin, int kpa) {}

    public record Rating(int maxKelvin, int minKpa, int maxKpa) {
        public Rating(int maxKelvin, int maxKpa) {
            this(maxKelvin, 100, maxKpa);
        }

        public Rating {
            if (maxKelvin < 293 || minKpa <= 0 || minKpa > 100 || maxKpa < 100) {
                throw new IllegalArgumentException("Invalid vessel rating");
            }
        }

        public boolean accepts(Point point) {
            return point.kelvin >= 293 && point.kelvin <= maxKelvin && point.kpa >= minKpa && point.kpa <= maxKpa;
        }
    }

    public enum Limit { NONE, VOLTAGE, INCOMPATIBLE, COLD, HOT, LOW_PRESSURE, HIGH_PRESSURE }

    public OperatingWindow {
        if (minKelvin <= 0 || minKelvin >= maxKelvin || minKpa <= 0 || minKpa >= maxKpa) {
            throw new IllegalArgumentException("Invalid operating window");
        }
    }

    public Limit limit(Rating vessel, Point point) {
        if (!vessel.accepts(point) || minKelvin > vessel.maxKelvin || maxKelvin < 293 ||
                minKpa > vessel.maxKpa || maxKpa < vessel.minKpa) return Limit.INCOMPATIBLE;
        if (point.kelvin < minKelvin) return Limit.COLD;
        if (point.kelvin > maxKelvin) return Limit.HOT;
        if (point.kpa < minKpa) return Limit.LOW_PRESSURE;
        if (point.kpa > maxKpa) return Limit.HIGH_PRESSURE;
        return Limit.NONE;
    }

    /** Hotter, faster runs draw more EU/t. Decomposition and evaporation favor lower pressure. */
    public Cost cost(Rating vessel, Point point, Cost rated) {
        var reason = limit(vessel, point);
        if (reason != Limit.NONE) throw new IllegalArgumentException(reason.name());
        double heat = (double) (point.kelvin - minKelvin) / (maxKelvin - minKelvin);
        double pressure = (double) (point.kpa - minKpa) / (maxKpa - minKpa);
        double speed = (heat + (favorPressure ? pressure : 1 - pressure)) * 0.5;
        return new Cost(Math.toIntExact((long) Math.ceil(rated.ticks * (1.5 - 0.5 * speed))),
                (int) Math.ceil(rated.euPerTick * (0.5 + 0.5 * speed)));
    }

    public record Cost(int ticks, int euPerTick) {
        public Cost {
            if (ticks <= 0 || euPerTick <= 0) throw new IllegalArgumentException("Non-positive process cost");
        }
    }
}
