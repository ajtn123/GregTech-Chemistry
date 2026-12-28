// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.electrochemistry.CellProducts;
import cc.aoii.chemistry.electrochemistry.MembraneType;
import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.ToIntFunction;

/** Immutable, registry-independent definitions. Rebind to the current GT materials and recipe output on reload. */
public final class ReactionCatalog {
    /** The panel selects by a single inlet. Ratings start at LV, in consecutive tier order. */
    public record Controls(Species.Form inlet, int defaultKelvin, List<Rating> tiers) {
        public Controls {
            Objects.requireNonNull(inlet);
            tiers = List.copyOf(tiers);
            var initial = new OperatingWindow.Point(defaultKelvin, 100);
            if (tiers.isEmpty() || tiers.stream().anyMatch(tier -> !tier.accepts(initial))) {
                throw new IllegalArgumentException("Default setting outside vessel rating");
            }
        }
    }

    public enum Equipment {
        REACTOR, LARGE_REACTOR, MIXER, CENTRIFUGE, ELECTROLYZER, DISTILLATION, BLAST_FURNACE,
        REACTION_FURNACE, GAS_COMPRESSOR, COMPACT_GAS_COMPRESSOR, FILTER_PRESS, VACUUM_FREEZER, DISTILLERY,
        FLUID_HEATER, DEHYDRATOR, EVAPORATION_PLANT,
        RETORT(new Controls(Species.Form.DUST, 1300, List.of(new Rating(1350, 300), new Rating(1600, 600)))),
        EVAPORATOR(new Controls(Species.Form.LIQUID, 390, List.of(
                new Rating(480, 60, 140), new Rating(620, 40, 160), new Rating(750, 30, 180))));

        private final Controls controls;

        Equipment() {
            this(null);
        }

        Equipment(Controls controls) {
            this.controls = controls;
        }

        public Controls controls() {
            return Objects.requireNonNull(controls, "Equipment has no adjustable controls");
        }

        public boolean controlled() {
            return controls != null;
        }

        public boolean compact() {
            return controlled() || this == FILTER_PRESS || this == COMPACT_GAS_COMPRESSOR;
        }

        private boolean requiresBook() {
            return this == REACTION_FURNACE || this == GAS_COMPRESSOR || this == DEHYDRATOR || this == EVAPORATION_PLANT;
        }
    }

    /** The recipe pass owns the namespace and pack gates, independently of the machine that runs the route. */
    public enum Group {
        BASE, GAS_COMPRESSION, ROASTING, BRINE, MINERAL_SEPARATION, DEHYDRATION, MIXING,
        HEATING, COOLING, CHEMICAL_REACTIONS, CENTRIFUGATION, DISTILLATION,
        ELECTROLYSIS, NAQUADAH, RARE_EARTH;

        public Route run(Equipment machine, String path, int ticks, int euPerTick) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0, Coil.NONE, null, this, 1);
        }
    }

    public enum Direction { FORWARD, REVERSE }
    public enum Method { RULE, PARAMETERIZED, HANDWRITTEN }

    /** A fixed minimum, or a margin above the output material's current GT blast temperature. */
    public record Coil(int kelvin, Species above) {
        private static final Coil NONE = new Coil(0, null);

        public Coil {
            if (kelvin < 0 || above != null && above.form() != Species.Form.HOT_INGOT) {
                throw new IllegalArgumentException("Expected a nonnegative margin and a hot ingot");
            }
        }

        boolean required() {
            return above != null || kelvin > 0;
        }

        public int resolve(ToIntFunction<Species> blastTemperature) {
            if (above == null) return kelvin;
            int base = blastTemperature.applyAsInt(above);
            if (base <= 0) throw new IllegalArgumentException("Missing blast temperature for " + above.id());
            return Math.addExact(base, kelvin);
        }
    }

    /** One approved use of an equation. The direction is a property of this program, never inferred at runtime. */
    public record Route(Equipment equipment, String path, Direction direction, Cost cost, int circuit,
                        Coil coil, OperatingWindow window, Group group, int batchDivisor) {
        public Route {
            Objects.requireNonNull(equipment);
            Objects.requireNonNull(direction);
            Objects.requireNonNull(cost);
            Objects.requireNonNull(group);
            Objects.requireNonNull(coil);
            if (!path.matches("[a-z0-9_./-]+") || circuit < 0 || circuit > 32 || batchDivisor < 1 ||
                    equipment.controlled() != (window != null) ||
                    (equipment.compact() && group != Group.BASE) ||
                    (equipment.requiresBook() && group == Group.BASE) ||
                    (equipment == Equipment.BLAST_FURNACE || equipment == Equipment.REACTION_FURNACE) != coil.required()) {
                throw new IllegalArgumentException("Invalid equipment or operating requirements for " + path);
            }
        }

        public static Route run(Equipment machine, String path, int ticks, int euPerTick) {
            return Group.BASE.run(machine, path, ticks, euPerTick);
        }

        public static Route heated(Equipment machine, String path, int ticks, int euPerTick, int kelvin) {
            var group = machine == Equipment.REACTION_FURNACE ? Group.ROASTING : Group.BASE;
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    new Coil(kelvin, null), null, group, 1);
        }

        public static Route blast(String path, int ticks, int euPerTick, Species product, int marginKelvin) {
            return new Route(Equipment.BLAST_FURNACE, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    new Coil(marginKelvin, Objects.requireNonNull(product)), null, Group.BASE, 1);
        }

        public static Route retort(String path, int ticks, int euPerTick, OperatingWindow conditions) {
            return controlled(Equipment.RETORT, path, ticks, euPerTick, conditions);
        }

        public static Route controlled(Equipment machine, String path, int ticks, int euPerTick, OperatingWindow window) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0, Coil.NONE, window, Group.BASE, 1);
        }

        public Route reversed() {
            return new Route(equipment, path, Direction.REVERSE, cost, circuit, coil, window, group, batchDivisor);
        }

        public Route circuit(int number) {
            return new Route(equipment, path, direction, cost, number, coil, window, group, batchDivisor);
        }

        /** Scale the feed and products. The route already quotes time and power per smaller batch. */
        public Route portion(int divisor) {
            return new Route(equipment, path, direction, cost, circuit, coil, window, group, divisor);
        }

        /** A slower setting lowers the power bill but cannot unlock a higher-tier program. */
        public OperatingWindow.Limit limit(long voltage, OperatingWindow.Rating vessel, OperatingWindow.Point point) {
            if (cost.euPerTick() > voltage) return OperatingWindow.Limit.VOLTAGE;
            return window == null ? OperatingWindow.Limit.NONE : window.limit(vessel, point);
        }
    }

    /** One native single-block cut normalized to the feed volume of its parent tower. */
    public record DistilleryCut(int circuit, Species fluid, Equation batch) {}

    /** The equation is already oriented for this route. Applying the reverse flag twice would duplicate work. */
    public record Plan(String reaction, Method method, Equation equation, Route route) {
        /**
         * GT8 assigns circuit numbers in fluid output order, keeps the solid, and scales the batch down.
         * Account for every other fraction here without registering a second set of distillery recipes.
         */
        public List<DistilleryCut> distilleryCuts() {
            if (route.equipment != Equipment.DISTILLATION) return List.of();
            var fluids = equation.outputs().keySet().stream().filter(s -> !s.form().solid()).toList();
            var cuts = new ArrayList<DistilleryCut>(fluids.size());
            for (var selected : fluids) {
                var batch = equation;
                for (var other : fluids) {
                    if (!other.equals(selected)) batch = batch.discard(other, equation.outputs().get(other));
                }
                cuts.add(new DistilleryCut(cuts.size() + 1, selected, batch));
            }
            return List.copyOf(cuts);
        }
    }

    public static final class Builder {
        private final Map<String, List<Plan>> definitions = new LinkedHashMap<>();
        private final Map<String, ElectrodeProgram> electrodes = new LinkedHashMap<>();
        private final List<SpecialProgram> specials = new ArrayList<>();

        public void special(SpecialProgram program) {
            specials.add(program);
        }

        public void electrode(ElectrodeProgram program) {
            if (electrodes.putIfAbsent(program.path(), program) != null) {
                throw new IllegalArgumentException("Duplicate electrode " + program.path());
            }
        }

        public void add(String id, Method method, Equation forward, Route... routes) {
            if (routes.length == 0 || definitions.containsKey(id) || !id.matches("[a-z0-9_./-]+")) {
                throw new IllegalArgumentException("Duplicate or invalid reaction " + id);
            }
            Objects.requireNonNull(method);
            Objects.requireNonNull(forward);
            if (method != Method.HANDWRITTEN && !forward.assayNote().isEmpty()) {
                throw new IllegalArgumentException("Unassayed process must be handwritten " + id);
            }
            List<Plan> plans = new ArrayList<>();
            for (Route route : routes) {
                Equation oriented = route.direction == Direction.FORWARD ? forward : forward.reverse();
                if (route.coil.above != null && !oriented.outputs().containsKey(route.coil.above)) {
                    throw new IllegalArgumentException("Coil reference must be a product of " + route.path);
                }
                plans.add(new Plan(id, method, oriented.portion(route.batchDivisor), route));
            }
            definitions.put(id, List.copyOf(plans));
        }

        public ReactionCatalog build() {
            return new ReactionCatalog(definitions, electrodes, specials);
        }
    }

    private final Map<Equipment, Map<String, Plan>> routes = new EnumMap<>(Equipment.class);
    private final Map<Equipment, List<Plan>> byEquipment = new EnumMap<>(Equipment.class);
    private final Map<Group, List<Plan>> byGroup = new EnumMap<>(Group.class);

    private record Binding(String materialId, Species.Form form) {
        Binding(Species species) {
            this(species.id(), species.form());
        }
    }

    private final Map<Binding, List<Plan>> byInput = new HashMap<>();
    private final List<Plan> plans;
    private final List<ElectrodeProgram> electrodes;
    private final Map<String, ElectrodeProgram> byElectrode;
    private final List<SpecialProgram> specials;

    private ReactionCatalog(Map<String, List<Plan>> definitions, Map<String, ElectrodeProgram> electrodeDefinitions,
                            List<SpecialProgram> custom) {
        plans = definitions.values().stream().flatMap(List::stream).toList();
        specials = List.copyOf(custom);
        electrodes = List.copyOf(electrodeDefinitions.values());
        byElectrode = Map.copyOf(electrodeDefinitions);
        Map<Binding, Species> species = new HashMap<>();
        for (var plan : plans) {
            var route = plan.route;
            byGroup.computeIfAbsent(route.group, ignored -> new ArrayList<>()).add(plan);
            var machine = routes.computeIfAbsent(route.equipment, ignored -> new LinkedHashMap<>());
            if (machine.putIfAbsent(route.path, plan) != null) {
                throw new IllegalArgumentException("Duplicate route " + route.equipment + "/" + route.path);
            }
            checkBindings(species, List.of(plan.equation.inputs(), plan.equation.outputs(), plan.equation.losses()));
            for (var material : plan.equation.inputs().keySet()) {
                byInput.computeIfAbsent(new Binding(material), ignored -> new ArrayList<>()).add(plan);
            }
        }
        var specialRoutes = new HashSet<String>();
        for (var program : specials) {
            var route = program.route();
            if (find(route.equipment, route.path) != null || definitions.containsKey(program.reaction()) ||
                    !specialRoutes.add(route.equipment + "/" + route.path)) {
                throw new IllegalArgumentException("Duplicate special program " + route.path);
            }
        }
        for (var program : electrodes) {
            checkBindings(species, List.of(program.inputs(), program.outputs(), program.losses()));
        }
        validateCells();
        routes.forEach((machine, entries) -> byEquipment.put(machine, List.copyOf(entries.values())));
        for (var plan : routes(Equipment.REACTOR)) {
            // GT8's built-in reactor callback also emits the large reactor recipe.
            if (find(Equipment.LARGE_REACTOR, plan.route.path) != null) {
                throw new IllegalArgumentException("Conflicting large reactor copy " + plan.route.path);
            }
        }
        byInput.replaceAll((key, values) -> List.copyOf(values));
        byGroup.replaceAll((key, values) -> List.copyOf(values));
    }

    private static void checkBindings(Map<Binding, Species> species, List<Map<Species, Integer>> sides) {
        for (var side : sides) {
            for (var material : side.keySet()) {
                var key = new Binding(material);
                if (!species.computeIfAbsent(key, ignored -> material).equals(material)) {
                    throw new IllegalArgumentException("Conflicting definitions for " + key);
                }
            }
        }
    }

    /** Check closed pairs once during catalog creation. The live search uses GT's inventory index. */
    private void validateCells() {
        boolean[] paired = new boolean[electrodes.size()];
        for (int i = 0; i < electrodes.size(); i++) {
            var first = electrodes.get(i);
            for (int j = i + 1; j < electrodes.size(); j++) {
                var second = electrodes.get(j);
                for (var membrane : MembraneType.values()) {
                    if (!first.custom() && !second.custom()) {
                        if (first.complete(second, membrane) != null) paired[i] = paired[j] = true;
                        continue;
                    }
                    // Workpieces have custom item handlers. Their mobile ions must still be accounted for.
                    var ratio = first.transfer().pair(second.transfer(), membrane);
                    if (ratio == null) continue;
                    var products = CellProducts.collect(first.transfer(), second.transfer(), ratio, membrane);
                    if (!products.remainder().isEmpty()) {
                        throw new IllegalArgumentException("Unaccounted ions in " + first.path() + " / " +
                                second.path() + ": " + products.remainder());
                    }
                    if (first.custom() && !second.requiresPack()) paired[i] = true;
                    if (second.custom() && !first.requiresPack()) paired[j] = true;
                }
            }
            // A pack-only program can rely on an electrode registered separately by Core.
            if (!paired[i] && !first.requiresPack()) {
                throw new IllegalArgumentException("No compatible counterelectrode for " + first.path());
            }
        }
    }

    public List<ElectrodeProgram> electrodes() {
        return electrodes;
    }

    public List<SpecialProgram> specials() {
        return specials;
    }

    public ElectrodeProgram electrode(String path) {
        return Objects.requireNonNull(byElectrode.get(path), "Unknown electrode " + path);
    }

    public List<Plan> plans() {
        return plans;
    }

    public List<Plan> routes(Equipment machine) {
        return byEquipment.getOrDefault(machine, List.of());
    }

    public List<Plan> group(Group group) {
        return byGroup.getOrDefault(group, List.of());
    }

    public Plan find(Equipment machine, String path) {
        return routes.getOrDefault(machine, Map.of()).get(path);
    }

    /** Look up a single ingredient for previews. GT checks complete inputs before starting a batch. */
    public List<Plan> candidates(String materialId, Species.Form form) {
        return byInput.getOrDefault(new Binding(materialId, form), List.of());
    }
}
