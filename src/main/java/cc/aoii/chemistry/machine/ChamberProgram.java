// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow;
import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import cc.aoii.chemistry.reaction.Reactions;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Setpoints for large-reactor recipes executed inside an independently controlled chamber. */
public record ChamberProgram(OperatingWindow window) {
    private record Key(String reaction, String direction) {}
    private static final Map<Key, ChamberProgram> PROGRAMS = programs();
    public static final int MAX_KELVIN = 1600;
    public static final int MAX_KPA = 600;

    private static Map<Key, ChamberProgram> programs() {
        var map = new HashMap<Key, ChamberProgram>();
        for (var plan : Reactions.CATALOG.plans()) {
            var route = plan.route();
            var window = route.conditions().chamber();
            if (window == null) continue;
            var key = new Key(plan.reaction(), route.direction().name().toLowerCase(Locale.ROOT));
            if (map.put(key, new ChamberProgram(window)) != null) {
                throw new IllegalArgumentException("Duplicate chamber program " + key);
            }
        }
        return Map.copyOf(map);
    }

    public static ChamberProgram find(String reaction, String direction) {
        return reaction.isEmpty() ? null : PROGRAMS.get(new Key(reaction, direction));
    }

    public static Rating rating(int coilKelvin) {
        return new Rating(Math.clamp(coilKelvin, 293, MAX_KELVIN), MAX_KPA);
    }

    /** Zero selects the fastest available point on that axis. Keep explicit targets across repairs. */
    public Point select(Rating rating, int kelvin, int kpa) {
        int target = window.favorHeat() ? Math.min(rating.maxKelvin(), window.maxKelvin())
                : Math.max(293, window.minKelvin());
        int pressure = window.favorPressure() ? Math.min(rating.maxKpa(), window.maxKpa())
                : Math.max(rating.minKpa(), window.minKpa());
        return new Point(kelvin == 0 ? target : kelvin, kpa == 0 ? pressure : kpa);
    }

    public static int temperatureTarget(int kelvin) {
        return kelvin <= 0 ? 0 : Math.clamp(kelvin, 293, MAX_KELVIN);
    }

    public static int pressureTarget(int kpa) {
        return kpa <= 0 ? 0 : Math.clamp(kpa, 100, MAX_KPA);
    }
}
