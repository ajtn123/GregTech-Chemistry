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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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
        FLUID_HEATER, DEHYDRATOR, EVAPORATION_PLANT, SIFTER, CHEMICAL_BATH, THERMAL_CENTRIFUGE,
        ELECTROMAGNETIC_SEPARATOR, CRACKER, DIGESTION, DISSOLUTION, RARE_EARTH_CENTRIFUGE, POLYMERIZER, SOLIDIFIER,
        DESULFURIZER, PETROCHEMICAL_PLANT, STEAM_CRACKER,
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
            return switch (this) {
                case REACTION_FURNACE, GAS_COMPRESSOR, DEHYDRATOR, EVAPORATION_PLANT,
                     DIGESTION, DISSOLUTION, RARE_EARTH_CENTRIFUGE, POLYMERIZER,
                     DESULFURIZER, PETROCHEMICAL_PLANT, STEAM_CRACKER -> true;
                default -> false;
            };
        }

        private boolean needsHeat() {
            return this == BLAST_FURNACE || this == REACTION_FURNACE || this == DIGESTION;
        }
    }

    /** The recipe pass owns the namespace and pack gates, independently of the machine that runs the route. */
    public enum Group {
        BASE, GAS_COMPRESSION, ROASTING, BRINE, MINERAL_SEPARATION, DEHYDRATION, MIXING,
        HEATING, COOLING, CHEMICAL_REACTIONS, CENTRIFUGATION, DISTILLATION,
        ELECTROLYSIS, NAQUADAH, RARE_EARTH, POLYMERIZATION, PLATINUM_GROUP,
        DESULFURIZATION, PETROCHEMISTRY, STEAM_CRACKING;

        public Route run(Equipment machine, String path, int ticks, int euPerTick) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0, Coil.NONE, null, this, 1, Environment.NONE);
        }

        public Route heated(Equipment machine, String path, int ticks, int euPerTick, int kelvin) {
            if (kelvin <= 0) throw new IllegalArgumentException("A heated route requires a positive temperature");
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    new Coil(kelvin, null), null, this, 1, Environment.NONE);
        }
    }

    public enum Direction { FORWARD, REVERSE }
    public enum Method { RULE, PARAMETERIZED, FORMULATION, HANDWRITTEN, RECOVERY }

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

    /** Heat supplied by the pack's thermal contacts and GT cleanroom service are independent of a blast coil. */
    public record Environment(int contactKelvin, boolean cleanroom) {
        private static final Environment NONE = new Environment(0, false);

        public Environment {
            if (contactKelvin < 0) throw new IllegalArgumentException("Negative contact temperature");
        }
    }

    /** One approved use of an equation. The direction is a property of this program, never inferred at runtime. */
    public record Route(Equipment equipment, String path, Direction direction, Cost cost, int circuit,
                        Coil coil, OperatingWindow window, Group group, int batchDivisor, Environment environment) {
        public Route {
            Objects.requireNonNull(equipment);
            Objects.requireNonNull(direction);
            Objects.requireNonNull(cost);
            Objects.requireNonNull(group);
            Objects.requireNonNull(coil);
            Objects.requireNonNull(environment);
            if (!path.matches("[a-z0-9_./-]+") || circuit < 0 || circuit > 32 || batchDivisor < 1 ||
                    (group == Group.BASE && environment.contactKelvin > 0) ||
                    equipment.controlled() != (window != null) ||
                    (equipment.compact() && group != Group.BASE) ||
                    (equipment.requiresBook() && group == Group.BASE) ||
                    equipment.needsHeat() != coil.required()) {
                throw new IllegalArgumentException("Invalid equipment or operating requirements for " + path);
            }
        }

        public static Route run(Equipment machine, String path, int ticks, int euPerTick) {
            return Group.BASE.run(machine, path, ticks, euPerTick);
        }

        public static Route heated(Equipment machine, String path, int ticks, int euPerTick, int kelvin) {
            var group = machine == Equipment.REACTION_FURNACE ? Group.ROASTING : Group.BASE;
            return group.heated(machine, path, ticks, euPerTick, kelvin);
        }

        public static Route blast(String path, int ticks, int euPerTick, Species product, int marginKelvin) {
            return new Route(Equipment.BLAST_FURNACE, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    new Coil(marginKelvin, Objects.requireNonNull(product)), null, Group.BASE, 1, Environment.NONE);
        }

        public static Route retort(String path, int ticks, int euPerTick, OperatingWindow conditions) {
            return controlled(Equipment.RETORT, path, ticks, euPerTick, conditions);
        }

        public static Route controlled(Equipment machine, String path, int ticks, int euPerTick, OperatingWindow window) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    Coil.NONE, window, Group.BASE, 1, Environment.NONE);
        }

        public Route reversed() {
            return new Route(equipment, path, Direction.REVERSE, cost, circuit, coil, window, group, batchDivisor, environment);
        }

        public Route circuit(int number) {
            return new Route(equipment, path, direction, cost, number, coil, window, group, batchDivisor, environment);
        }

        /** Scale the feed and products. The route already quotes time and power per smaller batch. */
        public Route portion(int divisor) {
            return new Route(equipment, path, direction, cost, circuit, coil, window, group, divisor, environment);
        }

        public Route contact(int kelvin) {
            if (kelvin <= 0) throw new IllegalArgumentException("A heat contact needs a positive temperature");
            return new Route(equipment, path, direction, cost, circuit, coil, window, group, batchDivisor,
                    new Environment(kelvin, environment.cleanroom));
        }

        public Route inCleanroom() {
            return new Route(equipment, path, direction, cost, circuit, coil, window, group, batchDivisor,
                    new Environment(environment.contactKelvin, true));
        }

        /** A slower setting lowers the power bill but cannot unlock a higher-tier program. */
        public OperatingWindow.Limit limit(long voltage, OperatingWindow.Rating vessel, OperatingWindow.Point point) {
            if (cost.euPerTick() > voltage) return OperatingWindow.Limit.VOLTAGE;
            return window == null ? OperatingWindow.Limit.NONE : window.limit(vessel, point);
        }
    }

    /** One native single-block cut normalized to the feed volume of its parent tower. */
    public record DistilleryCut(int circuit, Species fluid, Batch batch) {}

    /** The batch is already oriented for this route. Never apply the reverse flag a second time. */
    public record Plan(String reaction, Method method, Batch batch, Route route, Species.Portion catalyst) {
        public Plan {
            if (route.equipment == Equipment.DISTILLATION) validateTower(batch, route);
            if (catalyst != null) {
                var tool = catalyst.species();
                if (catalyst.amount() < 1 || !tool.form().solid() || route.equipment == Equipment.DISTILLATION
                        || batch.inputs().containsKey(tool) || batch.outputs().containsKey(tool)
                        || batch.losses().containsKey(tool) || batch.rolls().stream().anyMatch(r -> r.product().equals(tool))) {
                    throw new IllegalArgumentException("Invalid reusable catalyst for " + reaction);
                }
            }
        }

        private static void validateTower(Batch batch, Route route) {
            // GT8 copies the first fluid inlet, first solid and each fluid outlet into separate stills.
            long solids = batch.outputs().keySet().stream().filter(s -> s.form().solid()).count();
            var inlet = batch.inputs().keySet().iterator().next();
            long fluids = batch.outputs().size() - solids;
            if (batch.inputs().size() != 1 || inlet.form().solid() || solids + batch.rolls().size() > 1
                    || fluids < 1 || fluids > 12 || route.circuit != 0) {
                throw new IllegalArgumentException("Unsupported GT8 distillation slots for " + route.path);
            }
            // Every cut of a variable-grade tower must retain its unassayed feed.
            if (!batch.assayNote().isEmpty() && (!(batch instanceof Recovery) || !inlet.unassayed())) {
                throw new IllegalArgumentException("Use a recovery with a mixed feed for " + route.path);
            }
        }

        /** All material requirements for lookup, including the reusable charge outside the equation. */
        public Set<Species> requirements() {
            if (catalyst == null) return batch.inputs().keySet();
            var feeds = new LinkedHashSet<>(batch.inputs().keySet());
            feeds.add(catalyst.species());
            return Set.copyOf(feeds);
        }

        /** Only callers doing equation algebra need the stronger type. Machine lookups use batch(). */
        public Equation equation() {
            if (batch instanceof Equation equation) return equation;
            throw new IllegalStateException("No inferred equation for " + reaction);
        }

        /**
         * GT8 assigns circuit numbers in fluid output order, keeps the solid, and scales the batch down.
         * Account for every other fraction here without registering a second set of distillery recipes.
         */
        public List<DistilleryCut> distilleryCuts() {
            if (route.equipment != Equipment.DISTILLATION) return List.of();
            var fluids = batch.outputs().keySet().stream().filter(s -> !s.form().solid()).toList();
            var cuts = new ArrayList<DistilleryCut>(fluids.size());
            for (var selected : fluids) {
                var kept = new LinkedHashMap<Species, Integer>();
                var lost = new LinkedHashMap<>(batch.losses());
                batch.outputs().forEach((product, count) -> {
                    if (product.form().solid() || product.equals(selected)) kept.put(product, count);
                    else lost.merge(product, count, Math::addExact);
                });
                Batch cut = switch (batch) {
                    case Equation eq -> new Equation(eq.inputs(), kept, lost, "");
                    case Recovery recovery -> new Recovery(recovery.inputs(), kept, recovery.rolls(),
                            recovery.assayNote(), lost);
                    case Formulation ignored -> throw new IllegalStateException("Cannot distill a formulation");
                };
                cuts.add(new DistilleryCut(cuts.size() + 1, selected, cut));
            }
            return List.copyOf(cuts);
        }
    }

    public static final class Builder {
        private final Map<String, List<Plan>> definitions = new LinkedHashMap<>();
        private final Map<String, ElectrodeProgram> electrodes = new LinkedHashMap<>();
        private final List<SpecialProgram> specials = new ArrayList<>();
        private final List<ResinColumn> resins = new ArrayList<>();

        public void resin(ResinColumn column) {
            column.register(this);
            resins.add(column);
        }

        public void special(SpecialProgram program) {
            specials.add(program);
        }

        public void electrode(ElectrodeProgram program) {
            if (electrodes.putIfAbsent(program.path(), program) != null) {
                throw new IllegalArgumentException("Duplicate electrode " + program.path());
            }
        }

        public void recover(String id, Recovery batch, Route... routes) {
            register(id, Method.RECOVERY, batch, null, routes);
        }

        public void formulate(String id, Formulation batch, Route... routes) {
            register(id, Method.FORMULATION, batch, null, routes);
        }

        public void formulate(String id, Formulation batch, Species.Portion catalyst, Route... routes) {
            register(id, Method.FORMULATION, batch, Objects.requireNonNull(catalyst), routes);
        }

        public void add(String id, Method method, Equation forward, Route... routes) {
            register(id, method, forward, null, routes);
        }

        public void catalyzed(String id, Method method, Equation forward, Species.Portion catalyst, Route... routes) {
            register(id, method, forward, Objects.requireNonNull(catalyst), routes);
        }

        private void register(String id, Method method, Batch forward, Species.Portion catalyst, Route... routes) {
            if (routes.length == 0 || definitions.containsKey(id) || !id.matches("[a-z0-9_./-]+")) {
                throw new IllegalArgumentException("Duplicate or invalid reaction " + id);
            }
            Objects.requireNonNull(method);
            Objects.requireNonNull(forward);
            if ((method == Method.RECOVERY) != (forward instanceof Recovery)) {
                throw new IllegalArgumentException("Use recover for a separation");
            }
            if ((method == Method.FORMULATION) != (forward instanceof Formulation)) {
                throw new IllegalArgumentException("Use formulate for a measured charge");
            }
            if (forward instanceof Equation && method != Method.HANDWRITTEN && !forward.assayNote().isEmpty()) {
                throw new IllegalArgumentException("Unassayed process must be handwritten " + id);
            }
            List<Plan> plans = new ArrayList<>();
            for (Route route : routes) {
                Batch oriented = forward;
                if (forward instanceof Equation equation) {
                    oriented = (route.direction == Direction.FORWARD ? equation : equation.reverse()).portion(route.batchDivisor);
                } else if (route.direction != Direction.FORWARD || route.batchDivisor != 1) {
                    throw new IllegalArgumentException("Expected a single explicit forward batch for " + id);
                }
                if (route.coil.above != null && !oriented.outputs().containsKey(route.coil.above)) {
                    throw new IllegalArgumentException("Coil reference must be a product of " + route.path);
                }
                plans.add(new Plan(id, method, oriented, route, catalyst));
            }
            definitions.put(id, List.copyOf(plans));
        }

        public ReactionCatalog build() {
            return new ReactionCatalog(definitions, electrodes, specials, resins);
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
    private final List<ResinColumn> resins;

    private ReactionCatalog(Map<String, List<Plan>> definitions, Map<String, ElectrodeProgram> electrodeDefinitions,
                            List<SpecialProgram> custom, List<ResinColumn> columns) {
        plans = definitions.values().stream().flatMap(List::stream).toList();
        resins = List.copyOf(columns);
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
            checkBindings(species, List.of(plan.batch.inputs(), plan.batch.outputs(), plan.batch.losses()));
            for (var roll : plan.batch.rolls()) checkBinding(species, roll.product());
            if (plan.catalyst != null) checkBinding(species, plan.catalyst.species());
            for (var material : plan.requirements()) {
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
        for (var column : resins) checkBindings(species, List.of(column.engravingFeeds()));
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
            for (var material : side.keySet()) checkBinding(species, material);
        }
    }

    private static void checkBinding(Map<Binding, Species> species, Species material) {
        var key = new Binding(material);
        if (!species.computeIfAbsent(key, ignored -> material).equals(material)) {
            throw new IllegalArgumentException("Conflicting definitions for " + key);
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

    public List<ResinColumn> resins() {
        return resins;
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
