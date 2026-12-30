// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.electrochemistry.CellProducts;
import cc.aoii.chemistry.electrochemistry.MembraneType;
import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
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
        REACTOR, LARGE_REACTOR, MIXER, FERMENTER, BREWER, CENTRIFUGE, MACERATOR, ASSEMBLER, EXTRACTOR, ELECTROLYZER, DISTILLATION, BLAST_FURNACE,
        ARC_FURNACE, REACTION_FURNACE, GAS_COMPRESSOR, COMPACT_GAS_COMPRESSOR, FILTER_PRESS, VACUUM_FREEZER, DISTILLERY,
        FLUID_HEATER, DEHYDRATOR, VACUUM_DRYER, CRYSTALLIZER, FLOTATION_CELL, EVAPORATION_PLANT,
        SIFTER, CHEMICAL_BATH, AUTOCLAVE, THERMAL_CENTRIFUGE, CHEMICAL_VAPOR_DEPOSITION, BIOCHEMICAL_REACTOR,
        ELECTROMAGNETIC_SEPARATOR, CRACKER, DIGESTION, DISSOLUTION, RARE_EARTH_CENTRIFUGE, POLYMERIZER, SOLIDIFIER,
        DESULFURIZER, PETROCHEMICAL_PLANT, FUEL_REFINERY, STEAM_CRACKER, ARC_GENERATOR,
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
                case REACTION_FURNACE, GAS_COMPRESSOR, DEHYDRATOR, VACUUM_DRYER, CRYSTALLIZER, EVAPORATION_PLANT, ARC_GENERATOR,
                     DIGESTION, DISSOLUTION, RARE_EARTH_CENTRIFUGE, FLOTATION_CELL, POLYMERIZER,
                     DESULFURIZER, PETROCHEMICAL_PLANT, FUEL_REFINERY, STEAM_CRACKER,
                     CHEMICAL_VAPOR_DEPOSITION, BIOCHEMICAL_REACTOR -> true;
                default -> false;
            };
        }

        private boolean needsHeat() {
            return this == BLAST_FURNACE || this == REACTION_FURNACE || this == DIGESTION ||
                    this == VACUUM_DRYER || this == CRYSTALLIZER || this == FUEL_REFINERY;
        }
    }

    /** The recipe pass owns the namespace and pack gates, independently of the machine that runs the route. */
    public enum Group {
        BASE, GAS_COMPRESSION, ROASTING, BRINE, MINERAL_SEPARATION, DEHYDRATION, VACUUM_DRYING, CRYSTALLIZATION,
        FLOTATION, MIXING, HEATING, COOLING, CHEMICAL_REACTIONS, CENTRIFUGATION, DISTILLATION, FERMENTATION,
        ELECTROLYSIS, NAQUADAH, RARE_EARTH, POLYMERIZATION, PLATINUM_GROUP,
        DESULFURIZATION, PETROCHEMISTRY, FUEL_REFINING, STEAM_CRACKING, CRACKING,
        DIGESTION_TREATMENT, DISSOLUTION_TREATMENT, CHEMICAL_BATHS, AUTOCLAVING, VAPOR_DEPOSITION,
        BIOCHEMICAL_REACTIONS, MEMBRANE_ASSEMBLY;

        public Route run(Equipment machine, String path, int ticks, int euPerTick) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    Coil.NONE, null, this, Scale.ONE, Conditions.NONE);
        }

        public Route heated(Equipment machine, String path, int ticks, int euPerTick, int kelvin) {
            if (kelvin <= 0) throw new IllegalArgumentException("A heated route requires a positive temperature");
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    new Coil(kelvin, null), null, this, Scale.ONE, Conditions.NONE);
        }

        public Route blast(Equipment machine, String path, int ticks, int euPerTick, Species product, int marginKelvin) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    new Coil(marginKelvin, Objects.requireNonNull(product)), null, this, Scale.ONE, Conditions.NONE);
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

    public enum Room { NONE, CLEAN, STERILE, LAW }

    /** A direction can require its own tool, thermal contact, cleanroom and Chemical Plant operating range. */
    public record Conditions(int contactKelvin, Room room, List<Species.Portion> catalysts,
                             OperatingWindow chamber, boolean towerOnly, boolean steel, boolean zeroGravity) {
        public static final Conditions NONE = new Conditions(0, Room.NONE, List.of(), null, false, false, false);

        public Conditions {
            Objects.requireNonNull(room);
            catalysts = List.copyOf(catalysts);
            if (contactKelvin < 0 || chamber != null && chamber.minKelvin() < contactKelvin) {
                throw new IllegalArgumentException("Invalid contact temperature for this chamber");
            }
        }

        public boolean cleanroom() {
            return room != Room.NONE;
        }
    }

    /** A route can divide an equation or repeat a whole charge. Both costs are per resulting batch. */
    public record Scale(int copies, int divisor) {
        private static final Scale ONE = new Scale(1, 1);

        public Scale {
            if (copies < 1 || divisor < 1 || copies > 1 && divisor > 1) {
                throw new IllegalArgumentException("Choose a positive batch multiple or divisor");
            }
        }
    }

    /** One approved use of a batch. The direction is a property of this program, never inferred at runtime. */
    public record Route(Equipment equipment, String path, Direction direction, Cost cost, int circuit,
                        Coil coil, OperatingWindow window, Group group, Scale scale, Conditions conditions,
                        int outputStackLimit) {
        public Route(Equipment equipment, String path, Direction direction, Cost cost, int circuit,
                     Coil coil, OperatingWindow window, Group group, Scale scale, Conditions conditions) {
            this(equipment, path, direction, cost, circuit, coil, window, group, scale, conditions, Integer.MAX_VALUE);
        }

        public Route {
            Objects.requireNonNull(equipment);
            Objects.requireNonNull(direction);
            Objects.requireNonNull(cost);
            Objects.requireNonNull(group);
            Objects.requireNonNull(coil);
            Objects.requireNonNull(conditions);
            Objects.requireNonNull(scale);
            if (!path.matches("[a-z0-9_./-]+") || circuit < 0 || circuit > 32 ||
                    outputStackLimit < 1 || outputStackLimit != Integer.MAX_VALUE && equipment == Equipment.DISTILLATION ||
                    (group == Group.BASE && (conditions.contactKelvin > 0 || conditions.zeroGravity)) ||
                    (conditions.towerOnly && equipment != Equipment.DISTILLATION) ||
                    (conditions.steel && (equipment != Equipment.REACTOR || cost.euPerTick() > 128)) ||
                    (conditions.chamber != null && equipment != Equipment.REACTOR && equipment != Equipment.LARGE_REACTOR) ||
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
            return Group.BASE.blast(Equipment.BLAST_FURNACE, path, ticks, euPerTick, product, marginKelvin);
        }

        public static Route retort(String path, int ticks, int euPerTick, OperatingWindow conditions) {
            return controlled(Equipment.RETORT, path, ticks, euPerTick, conditions);
        }

        public static Route controlled(Equipment machine, String path, int ticks, int euPerTick, OperatingWindow window) {
            return new Route(machine, path, Direction.FORWARD, new Cost(ticks, euPerTick), 0,
                    Coil.NONE, window, Group.BASE, Scale.ONE, Conditions.NONE);
        }

        /** Split a guaranteed solid yield across output slots without changing its assay or its total. */
        public Route stackOutputs(int limit) {
            return new Route(equipment, path, direction, cost, circuit, coil, window, group, scale, conditions, limit);
        }

        public Route reversed() {
            return new Route(equipment, path, Direction.REVERSE, cost, circuit, coil, window, group, scale, conditions,
                    outputStackLimit);
        }

        public Route circuit(int number) {
            return new Route(equipment, path, direction, cost, number, coil, window, group, scale, conditions,
                    outputStackLimit);
        }

        /** Scale the feed and products. The route already quotes time and power per smaller batch. */
        public Route portion(int divisor) {
            return scaled(new Scale(1, divisor));
        }

        public Route times(int copies) {
            return scaled(new Scale(copies, 1));
        }

        private Route scaled(Scale size) {
            if (!scale.equals(Scale.ONE)) throw new IllegalArgumentException("Batch already scaled for " + path);
            return new Route(equipment, path, direction, cost, circuit, coil, window, group, size, conditions,
                    outputStackLimit);
        }

        public Route contact(int kelvin) {
            if (kelvin <= 0) throw new IllegalArgumentException("A heat contact needs a positive temperature");
            return with(new Conditions(kelvin, conditions.room, conditions.catalysts, conditions.chamber,
                    conditions.towerOnly, conditions.steel, conditions.zeroGravity));
        }

        public Route inZeroGravity() {
            return with(new Conditions(conditions.contactKelvin, conditions.room, conditions.catalysts,
                    conditions.chamber, conditions.towerOnly, conditions.steel, true));
        }

        public Route inCleanroom() {
            return inRoom(Room.CLEAN);
        }

        public Route inRoom(Room room) {
            if (conditions.cleanroom() && room != conditions.room) {
                throw new IllegalArgumentException("Conflicting cleanroom requirements for " + path);
            }
            return with(new Conditions(conditions.contactKelvin, room, conditions.catalysts, conditions.chamber,
                    conditions.towerOnly, conditions.steel, conditions.zeroGravity));
        }

        public Route using(Species.Portion... catalysts) {
            if (!conditions.catalysts.isEmpty() || catalysts.length == 0) {
                throw new IllegalArgumentException("Specify all reusable charges once for " + path);
            }
            return with(new Conditions(conditions.contactKelvin, conditions.room, List.of(catalysts),
                    conditions.chamber, conditions.towerOnly, conditions.steel, conditions.zeroGravity));
        }

        /** Ordinary reactors and the plant use the same standard window before overclocking. */
        public Route inChamber(OperatingWindow range) {
            return with(new Conditions(conditions.contactKelvin, conditions.room, conditions.catalysts,
                    Objects.requireNonNull(range), conditions.towerOnly, conditions.steel, conditions.zeroGravity));
        }

        /** Opt the ordinary recipe's large copy into a steel vessel. Dedicated large routes need PTFE. */
        public Route inSteel() {
            return with(new Conditions(conditions.contactKelvin, conditions.room, conditions.catalysts,
                    conditions.chamber, conditions.towerOnly, true, conditions.zeroGravity));
        }

        /** Some feeds require the complete tower and must never create a small still alternative. */
        public Route towerOnly() {
            return with(new Conditions(conditions.contactKelvin, conditions.room, conditions.catalysts,
                    conditions.chamber, true, conditions.steel, conditions.zeroGravity));
        }

        private Route with(Conditions replacement) {
            return new Route(equipment, path, direction, cost, circuit, coil, window, group, scale, replacement,
                    outputStackLimit);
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
    public record Plan(String reaction, Method method, Batch batch, Route route) {
        public Plan {
            var catalysts = route.conditions.catalysts;
            for (var catalyst : catalysts) {
                var tool = catalyst.species();
                if (catalyst.amount() < 1 || route.equipment == Equipment.DISTILLATION || route.equipment.compact()
                        || catalysts.stream().filter(c -> c.species().equals(tool)).count() > 1
                        || batch.inputs().containsKey(tool) || batch.outputs().containsKey(tool)
                        || batch.losses().containsKey(tool) || batch.rolls().stream().anyMatch(r -> r.product().equals(tool))) {
                    throw new IllegalArgumentException("Invalid reusable catalyst for " + reaction);
                }
            }
            switch (route.equipment) {
                case REACTOR -> validateSlots(batch, route, 2, 2, 3, 2);
                case MIXER -> {
                    validateSlots(batch, route, 6, 1, 2, 1);
                    for (var side : List.of(batch.inputs(), batch.outputs())) {
                        side.forEach((material, count) -> {
                            if (material.form().solid() && count > 64) {
                                throw new IllegalArgumentException("Oversized Mixer stack in " + route.path);
                            }
                        });
                    }
                }
                case ELECTROLYZER -> validateSlots(batch, route, 2, 6, 1, 6);
                case CHEMICAL_BATH -> validateSlots(batch, route, 1, 6, 2, 1);
                case AUTOCLAVE -> validateSlots(batch, route, 2, 2, 1, 1);
                case CHEMICAL_VAPOR_DEPOSITION -> validateSlots(batch, route, 3, 1, 3, 1);
                case BIOCHEMICAL_REACTOR -> validateSlots(batch, route, 3, 2, 5, 1);
                // Both the standalone setup and Core add the wet sifter inlet.
                case SIFTER -> validateSlots(batch, route, 1, 6, 1, 0);
                case CENTRIFUGE -> validateSlots(batch, route, 2, 6, 2, 6);
                case THERMAL_CENTRIFUGE -> validateSlots(batch, route, 1, 3, 0, 0);
                case ELECTROMAGNETIC_SEPARATOR -> validateSlots(batch, route, 1, 3, 0, 0);
                case ASSEMBLER -> validateSlots(batch, route, 9, 1, 1, 0);
                case MACERATOR -> validateSlots(batch, route, 1, 4, 0, 0);
                case EXTRACTOR -> validateSlots(batch, route, 1, 1, 0, 1);
                case SOLIDIFIER -> validateSlots(batch, route, 1, 1, 1, 0);
                case RARE_EARTH_CENTRIFUGE -> validateSlots(batch, route, 1, 17, 1, 1);
                case BLAST_FURNACE -> validateSlots(batch, route, 3, 3, 1, 1);
                case ARC_FURNACE -> validateSlots(batch, route, 1, 9, 1, 1);
                case REACTION_FURNACE -> validateSlots(batch, route, 3, 3, 3, 3);
                case DIGESTION -> validateSlots(batch, route, 1, 1, 1, 1);
                case DISSOLUTION -> validateSlots(batch, route, 2, 2, 2, 1);
                case DEHYDRATOR -> validateSlots(batch, route, 2, 6, 2, 2);
                case RETORT -> validateSlots(batch, route, 1, 1, 1, 2);
                case FILTER_PRESS -> validateSlots(batch, route, 0, 1, 1, 1);
                case EVAPORATOR -> validateSlots(batch, route, 0, 1, 1, 2);
                case EVAPORATION_PLANT, GAS_COMPRESSOR, COMPACT_GAS_COMPRESSOR ->
                        validateSlots(batch, route, 0, 0, 1, 1);
                case VACUUM_FREEZER -> validateSlots(batch, route, 1, 1, 2, 1);
                case VACUUM_DRYER -> validateSlots(batch, route, 0, 9, 1, 2);
                case CRYSTALLIZER -> validateSlots(batch, route, 3, 1, 2, 0);
                case FUEL_REFINERY -> validateSlots(batch, route, 3, 0, 6, 1);
                case FLUID_HEATER -> validateSlots(batch, route, 1, 0, 1, 1);
                case FLOTATION_CELL -> validateSlots(batch, route, 2, 0, 2, 1);
                case ARC_GENERATOR -> validateSlots(batch, route, 6, 1, 6, 1);
                case CRACKER -> validateSlots(batch, route, 1, 0, 2, 2);
                case DESULFURIZER -> validateSlots(batch, route, 0, 1, 1, 1);
                case PETROCHEMICAL_PLANT -> validateSlots(batch, route, 0, 0, 2, 12);
                case STEAM_CRACKER -> validateSlots(batch, route, 0, 0, 1, 2);
                case DISTILLATION -> validateTower(batch, route);
                case DISTILLERY -> validateSlots(batch, route, 1, 1, 1, 1);
                case FERMENTER -> validateSlots(batch, route, 1, 1, 1, 1);
                case BREWER -> validateSlots(batch, route, 1, 0, 1, 1);
                case LARGE_REACTOR -> validateSlots(batch, route, 3, 3, 5, 4);
                case POLYMERIZER -> validateSlots(batch, route, 2, 1, 3, 2);
            }
        }

        /** Machines can reserve several slots for one solid product. A fluid always uses one tank. */
        public List<Species.Portion> outlets() {
            var slots = new ArrayList<Species.Portion>();
            batch.outputs().forEach((product, total) -> {
                int limit = product.form().solid() ? route.outputStackLimit : total;
                for (int left = total; left > 0; left -= limit) slots.add(product.amount(Math.min(left, limit)));
            });
            return List.copyOf(slots);
        }

        private static void validateSlots(Batch batch, Route route, int itemsIn, int itemsOut, int tanksIn, int tanksOut) {
            int in = route.circuit > 0 ? 1 : 0;
            int out = batch.rolls().size();
            int feeds = 0;
            int products = 0;
            for (var charge : route.conditions.catalysts) {
                if (charge.species().form().solid()) in++;
                else feeds++;
            }
            for (var feed : batch.inputs().keySet()) {
                if (feed.form().solid()) in++;
                else feeds++;
            }
            for (var product : batch.outputs().entrySet()) {
                if (product.getKey().form().solid()) {
                    out = Math.addExact(out, Math.ceilDiv(product.getValue(), route.outputStackLimit));
                } else products++;
            }
            if (in > itemsIn || out > itemsOut || feeds > tanksIn || products > tanksOut) {
                throw new IllegalArgumentException("Too many slots on " + route.equipment + " for " + route.path);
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
            // An assayed inlet can only lose a measured trace if the balance is the same carrier.
            if (!batch.assayNote().isEmpty() && (!(batch instanceof Recovery recovery)
                    || !inlet.unassayed() && !recovery.returnsCarrier())) {
                throw new IllegalArgumentException("Expected a mixed feed or a carrier return for " + route.path);
            }
        }

        public List<Species.Portion> catalysts() {
            return route.conditions.catalysts;
        }

        /** All material requirements for lookup, including the reusable charge outside the equation. */
        public Set<Species> requirements() {
            if (catalysts().isEmpty()) return batch.inputs().keySet();
            var feeds = new LinkedHashSet<>(batch.inputs().keySet());
            for (var catalyst : catalysts()) feeds.add(catalyst.species());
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
            if (route.equipment != Equipment.DISTILLATION || route.conditions.towerOnly) return List.of();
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
                    case IsotopeSelection ignored -> throw new IllegalStateException("Cannot distill an isotope selection");
                };
                cuts.add(new DistilleryCut(cuts.size() + 1, selected, cut));
            }
            return List.copyOf(cuts);
        }
    }

    public static final class Builder {
        private final Map<String, List<Plan>> definitions = new LinkedHashMap<>();
        private final Map<String, ElectrodeProgram> electrodes = new LinkedHashMap<>();
        private final Map<String, HeatRecovery> exchanges = new LinkedHashMap<>();
        private final List<ResinColumn> resins = new ArrayList<>();

        public Builder() {}

        /** Share the immutable batches and rebuild the indexes with the supplied workpieces. */
        public Builder(ReactionCatalog common) {
            for (var plan : common.plans) {
                definitions.computeIfAbsent(plan.reaction, ignored -> new ArrayList<>()).add(plan);
            }
            for (var electrode : common.electrodes) electrode(electrode);
            for (var cycle : common.exchanges) exchange(cycle);
            resins.addAll(common.resins);
        }

        public void resin(ResinColumn column) {
            column.register(this);
            resins.add(column);
        }

        public void exchange(HeatRecovery cycle) {
            if (exchanges.putIfAbsent(cycle.path(), cycle) != null) {
                throw new IllegalArgumentException("Duplicate heat exchanger " + cycle.path());
            }
        }

        public void electrode(ElectrodeProgram program) {
            if (electrodes.putIfAbsent(program.path(), program) != null) {
                throw new IllegalArgumentException("Duplicate electrode " + program.path());
            }
        }

        public void recover(String id, Recovery batch, Route... routes) {
            register(id, Method.RECOVERY, batch, null, routes);
        }

        void select(IsotopeSelection selection, int ticks, int power) {
            String feed = selection.inputs().keySet().iterator().next().path();
            register("isotopes/" + feed, Method.HANDWRITTEN, selection, null,
                    Group.BASE.run(Equipment.CENTRIFUGE, feed + "_separation", ticks, power));
        }

        public void formulate(String id, Formulation batch, Route... routes) {
            register(id, Method.FORMULATION, batch, null, routes);
        }

        public void add(String id, Method method, Equation forward, Route... routes) {
            register(id, method, forward, null, routes);
        }

        /** Check and orient the closed equation first. Each machine run spends a fresh support. */
        public void supported(String id, Equation forward, Species.Portion support, Route... routes) {
            register(id, Method.RULE, forward, Objects.requireNonNull(support), routes);
        }

        private void register(String id, Method method, Batch forward, Species.Portion support, Route... routes) {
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
                    var directed = route.direction == Direction.FORWARD ? equation : equation.reverse();
                    oriented = route.scale.copies == 1 ? directed.portion(route.scale.divisor) : directed.times(route.scale.copies);
                } else if (forward instanceof Formulation blend && route.direction == Direction.FORWARD && route.scale.divisor == 1) {
                    oriented = blend.times(route.scale.copies);
                } else if (route.direction != Direction.FORWARD || !route.scale.equals(Scale.ONE)) {
                    throw new IllegalArgumentException("Expected a single explicit forward batch for " + id);
                }
                if (route.coil.above != null && !oriented.outputs().containsKey(route.coil.above)) {
                    throw new IllegalArgumentException("Coil reference must be a product of " + route.path);
                }
                if (support != null) {
                    oriented = Formulation.supported((Equation) oriented, support);
                }
                plans.add(new Plan(id, support == null ? method : Method.FORMULATION, oriented, route));
            }
            definitions.put(id, List.copyOf(plans));
        }

        public ReactionCatalog build() {
            return new ReactionCatalog(definitions, electrodes, resins, List.copyOf(exchanges.values()));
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

    private final Map<Binding, Species> bindings;
    private final Map<Binding, List<Plan>> byInput = new HashMap<>();
    private final List<Plan> plans;
    private final List<ElectrodeProgram> electrodes;
    private final Map<String, ElectrodeProgram> byElectrode;
    private final List<ResinColumn> resins;
    private final List<HeatRecovery> exchanges;

    private ReactionCatalog(Map<String, List<Plan>> definitions, Map<String, ElectrodeProgram> electrodeDefinitions,
                            List<ResinColumn> columns, List<HeatRecovery> exchanges) {
        plans = definitions.values().stream().flatMap(List::stream).toList();
        this.exchanges = exchanges;
        resins = List.copyOf(columns);
        electrodes = List.copyOf(electrodeDefinitions.values());
        byElectrode = Map.copyOf(electrodeDefinitions);
        var species = new HashMap<Binding, Species>();
        for (var plan : plans) {
            var route = plan.route;
            byGroup.computeIfAbsent(route.group, ignored -> new ArrayList<>()).add(plan);
            var machine = routes.computeIfAbsent(route.equipment, ignored -> new LinkedHashMap<>());
            if (machine.putIfAbsent(route.path, plan) != null) {
                throw new IllegalArgumentException("Duplicate route " + route.equipment + "/" + route.path);
            }
            checkBindings(species, List.of(plan.batch.inputs(), plan.batch.outputs(), plan.batch.losses()));
            for (var roll : plan.batch.rolls()) checkBinding(species, roll.product());
            for (var catalyst : plan.catalysts()) checkBinding(species, catalyst.species());
            for (var material : plan.requirements()) {
                byInput.computeIfAbsent(new Binding(material), ignored -> new ArrayList<>()).add(plan);
            }
        }
        for (var program : electrodes) {
            checkBindings(species, List.of(program.inputs(), program.outputs(), program.losses()));
        }
        for (var column : resins) checkBindings(species, List.of(column.engravingFeeds()));
        for (var cycle : exchanges) checkBindings(species, List.of(cycle.inputs(), cycle.preview()));
        bindings = Map.copyOf(species);
        validateCells();
        routes.forEach((machine, entries) -> byEquipment.put(machine, List.copyOf(entries.values())));
        validateDistilleries();
        for (var plan : routes(Equipment.REACTOR)) {
            // GT8's built-in reactor callback also emits the large reactor recipe.
            if (find(Equipment.LARGE_REACTOR, plan.route.path) != null) {
                throw new IllegalArgumentException("Conflicting large reactor copy " + plan.route.path);
            }
        }
        byInput.replaceAll((key, values) -> List.copyOf(values));
        byGroup.replaceAll((key, values) -> List.copyOf(values));
    }

    private void validateDistilleries() {
        // The still has one item slot. Equally selectable charges compete even at different volumes.
        record Charge(Set<Species> feeds, int circuit) {}
        var selected = new HashMap<Charge, String>();
        for (var tower : routes(Equipment.DISTILLATION)) {
            if (tower.route.conditions.towerOnly) continue;
            int circuit = 0;
            for (var product : tower.batch.outputs().keySet()) {
                if (product.form().solid()) continue;
                var previous = selected.putIfAbsent(new Charge(tower.requirements(), ++circuit), tower.route.path);
                if (previous != null) {
                    throw new IllegalArgumentException("Conflicting still feeds for " + previous + " and " + tower.route.path);
                }
            }
        }
        for (var still : routes(Equipment.DISTILLERY)) {
            var charge = new Charge(still.requirements(), still.route.circuit);
            var previous = selected.putIfAbsent(charge, still.route.path);
            if (previous != null) {
                throw new IllegalArgumentException("Conflicting still circuit " + charge.circuit()
                        + " for " + previous + " and " + still.route.path);
            }
        }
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

    public List<HeatRecovery> exchanges() {
        return exchanges;
    }

    public List<ResinColumn> resins() {
        return resins;
    }

    public List<ElectrodeProgram> electrodes() {
        return electrodes;
    }

    public ElectrodeProgram electrode(String path) {
        return Objects.requireNonNull(byElectrode.get(path), "Unknown electrode " + path);
    }

    /** Keep the installed assay for a measured workpiece, using an open grade only for a new binding. */
    public Species grade(String id, Species.Form form) {
        var known = bindings.get(new Binding(id, form));
        return known != null ? known : Species.stream(id, form);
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
