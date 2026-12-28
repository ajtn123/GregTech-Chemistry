// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow;
import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import cc.aoii.chemistry.reaction.ReactionCatalog.Direction;
import cc.aoii.chemistry.reaction.Reactions;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Setpoints for large-reactor recipes executed inside an independently controlled chamber. */
public record ChamberProgram(OperatingWindow window, Direction direction) {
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
            if (map.put(key, new ChamberProgram(window, route.direction())) != null) {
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
        var best = window.fastest(rating);
        return new Point(kelvin == 0 ? best.kelvin() : kelvin, kpa == 0 ? best.kpa() : kpa);
    }

    /** One batch before the host's discounts, parallels and overclocks. A blocked setting has no cost. */
    public record Preview(ChamberProgram program, Point point, Limit limit, Cost cost) {}

    public Preview preview(Rating rating, int kelvin, int kpa, long voltage, Cost nominal) {
        var point = select(rating, kelvin, kpa);
        var limit = voltage < nominal.euPerTick() ? Limit.VOLTAGE : window.limit(rating, point);
        return new Preview(this, point, limit, limit == Limit.NONE ? window.cost(rating, point, nominal) : null);
    }

    public static int temperatureTarget(int kelvin) {
        return kelvin <= 0 ? 0 : Math.clamp(kelvin, 293, MAX_KELVIN);
    }

    public static int pressureTarget(int kpa) {
        return kpa <= 0 ? 0 : Math.clamp(kpa, 100, MAX_KPA);
    }
}
