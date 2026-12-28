// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow;
import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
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
            if (route.equipment() != Equipment.REACTOR && route.equipment() != Equipment.LARGE_REACTOR) continue;
            var retort = Reactions.CATALOG.find(Equipment.RETORT, route.path());
            // An ordinary reactor must already admit this exact reaction and direction. No access
            // to a specialist recipe book is conferred by matching a temperature or a path.
            OperatingWindow window;
            if (retort != null && retort.reaction().equals(plan.reaction()) &&
                    retort.route().direction() == route.direction()) {
                window = retort.route().window();
            } else if (plan.reaction().startsWith("sulfur/hydrogen/")) {
                window = new OperatingWindow(480, 680, 300, 600, true);
            } else if (plan.reaction().startsWith("addition/")) {
                boolean bulk = route.equipment() == Equipment.LARGE_REACTOR;
                int minimum = Math.max(bulk ? 650 : 500, route.environment().contactKelvin());
                window = new OperatingWindow(minimum, minimum + 200, bulk ? 300 : 100, 600, true);
            } else {
                window = switch (plan.reaction()) {
                    case "solvay/bicarbonate" -> new OperatingWindow(293, 350, 200, 600, true);
                    case "solvay/ammonia_recovery" -> new OperatingWindow(373, 480, 100, 200, false);
                    default -> null;
                };
            }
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
        int hot = Math.min(rating.maxKelvin(), window.maxKelvin());
        int pressure = window.favorPressure() ? Math.min(rating.maxKpa(), window.maxKpa())
                : Math.max(rating.minKpa(), window.minKpa());
        return new Point(kelvin == 0 ? hot : kelvin, kpa == 0 ? pressure : kpa);
    }

    public static int temperatureTarget(int kelvin) {
        return kelvin <= 0 ? 0 : Math.clamp(kelvin, 293, MAX_KELVIN);
    }

    public static int pressureTarget(int kpa) {
        return kpa <= 0 ? 0 : Math.clamp(kpa, 100, MAX_KPA);
    }
}
