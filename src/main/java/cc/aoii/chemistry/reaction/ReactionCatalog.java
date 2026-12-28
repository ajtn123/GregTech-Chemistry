// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.OperatingWindow.Cost;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Immutable, registry-independent definitions. Rebind to the current GT materials and recipe output on reload. */
public final class ReactionCatalog {
    public enum Equipment {
        REACTOR, LARGE_REACTOR, MIXER, CENTRIFUGE, ELECTROLYZER, DISTILLATION, BLAST_FURNACE,
        REACTION_FURNACE, GAS_COMPRESSOR, RETORT
    }

    public enum Direction { FORWARD, REVERSE }
    public enum Method { RULE, PARAMETERIZED, HANDWRITTEN }

    /** One approved use of an equation. The direction is a property of this program, never inferred at runtime. */
    public record Route(Equipment equipment, String path, Direction direction, Cost cost, int circuit,
                        int coilKelvin, OperatingWindow window) {
        public Route {
            Objects.requireNonNull(equipment);
            Objects.requireNonNull(direction);
            Objects.requireNonNull(cost);
            if (!path.matches("[a-z0-9_./-]+") || circuit < 0 || circuit > 32 || coilKelvin < 0 ||
                    (equipment == Equipment.RETORT) != (window != null) ||
                    (equipment == Equipment.BLAST_FURNACE || equipment == Equipment.REACTION_FURNACE) != (coilKelvin > 0)) {
                throw new IllegalArgumentException("Invalid equipment or operating requirements for " + path);
            }
        }

        public static Route run(Equipment machine, String path, int ticks, int euPerTick) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0, 0, null);
        }

        public static Route heated(Equipment machine, String path, int ticks, int euPerTick, int kelvin) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0, kelvin, null);
        }

        public static Route retort(String path, int ticks, int euPerTick, OperatingWindow conditions) {
            return new Route(Equipment.RETORT, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0, 0, conditions);
        }

        public Route reversed() {
            return new Route(equipment, path, Direction.REVERSE, cost, circuit, coilKelvin, window);
        }

        public Route circuit(int number) {
            return new Route(equipment, path, direction, cost, number, coilKelvin, window);
        }

        /** A slower setting lowers the power bill but cannot unlock a higher-tier program. */
        public OperatingWindow.Limit limit(long voltage, OperatingWindow.Rating vessel, OperatingWindow.Point point) {
            if (cost.euPerTick() > voltage) return OperatingWindow.Limit.VOLTAGE;
            return window == null ? OperatingWindow.Limit.NONE : window.limit(vessel, point);
        }
    }

    /** The equation is already oriented for this route. Applying the reverse flag twice would duplicate work. */
    public record Plan(String reaction, Method method, Equation equation, Route route) {}

    public static final class Builder {
        private final Map<String, List<Plan>> definitions = new LinkedHashMap<>();

        public void add(String id, Method method, Equation forward, Route... routes) {
            if (routes.length == 0 || definitions.containsKey(id) || !id.matches("[a-z0-9_./-]+")) {
                throw new IllegalArgumentException("Duplicate or invalid reaction " + id);
            }
            Objects.requireNonNull(method);
            Objects.requireNonNull(forward);
            List<Plan> plans = new ArrayList<>();
            for (Route route : routes) {
                Equation oriented = route.direction == Direction.FORWARD ? forward : forward.reverse();
                plans.add(new Plan(id, method, oriented, route));
            }
            definitions.put(id, List.copyOf(plans));
        }

        public ReactionCatalog build() {
            return new ReactionCatalog(definitions);
        }
    }

    private final Map<Equipment, Map<String, Plan>> routes = new EnumMap<>(Equipment.class);
    private final Map<Equipment, List<Plan>> byEquipment = new EnumMap<>(Equipment.class);
    private record Binding(String materialId, Species.Form form) {
        Binding(Species species) {
            this(species.id(), species.form());
        }
    }

    private final Map<Binding, List<Plan>> byInput = new HashMap<>();
    private final List<Plan> plans;

    private ReactionCatalog(Map<String, List<Plan>> definitions) {
        plans = definitions.values().stream().flatMap(List::stream).toList();
        Map<Binding, Species> species = new HashMap<>();
        for (var plan : plans) {
            var route = plan.route;
            var machine = routes.computeIfAbsent(route.equipment, ignored -> new LinkedHashMap<>());
            if (machine.putIfAbsent(route.path, plan) != null) {
                throw new IllegalArgumentException("Duplicate route " + route.equipment + "/" + route.path);
            }
            for (var side : List.of(plan.equation.inputs(), plan.equation.outputs())) {
                for (var material : side.keySet()) {
                    var key = new Binding(material);
                    if (!species.computeIfAbsent(key, ignored -> material).equals(material)) {
                        throw new IllegalArgumentException("Conflicting definitions for " + key);
                    }
                }
            }
            for (var material : plan.equation.inputs().keySet()) {
                byInput.computeIfAbsent(new Binding(material), ignored -> new ArrayList<>()).add(plan);
            }
        }
        routes.forEach((machine, entries) -> byEquipment.put(machine, List.copyOf(entries.values())));
        for (var plan : routes(Equipment.REACTOR)) {
            // GT8's built-in reactor callback also emits the large reactor recipe.
            if (find(Equipment.LARGE_REACTOR, plan.route.path) != null) {
                throw new IllegalArgumentException("Conflicting large reactor copy " + plan.route.path);
            }
        }
        byInput.replaceAll((key, values) -> List.copyOf(values));
    }

    public List<Plan> plans() {
        return plans;
    }

    public List<Plan> routes(Equipment machine) {
        return byEquipment.getOrDefault(machine, List.of());
    }

    public Plan find(Equipment machine, String path) {
        return routes.getOrDefault(machine, Map.of()).get(path);
    }

    /** Look up a single ingredient for previews. GT checks complete inputs before starting a batch. */
    public List<Plan> candidates(String materialId, Species.Form form) {
        return byInput.getOrDefault(new Binding(materialId, form), List.of());
    }
}
