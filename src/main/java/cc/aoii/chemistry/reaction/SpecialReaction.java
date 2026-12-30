// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * A one-way operation for which an atomic equation would make a false claim. A grade can be a
 * component-bearing workpiece, a tag or a phase from the current installation. The writer binds
 * these references at reload, after all optional ingredients have been checked by the installation.
 *
 * <p>Keep individual ports in order. Two rolls for the same grade are independent, and a retained
 * fixture occupies a real input even when it never wears out. No reverse or fractional route is inferred.
 */
public record SpecialReaction<T, C>(String machine, String path, Process process, List<Port<T>> ports,
                                    int circuit, int ticks, long euPerTick, List<C> requirements) {
    public static final int CERTAIN = 10_000;
    public static final int RELEASE_TICKS = 200;
    public static final int RETURNED_ELECTROLYTE = RELEASE_TICKS * 95 / 100;

    /** The physical or controller behavior that determines the yield. */
    public enum Process {
        WORKPIECE, DYEING, BREWING, PYROLYSIS, CRACKING, IRRADIATION, ISOTOPE_SEPARATION, REAGENT_PREPARATION,
        HEAT_TRANSFER, WATER_TREATMENT, WATER_DILUTION, RESIN_ENGRAVING, FLOW_CHARGE, FLOW_DISCHARGE, FUEL_OXIDATION, ELECTRODE,
        MEMBRANE_TREATMENT, DEPOSITION, FERMENTATION, CULTURE, EXTRACTION, TEMPLATE_EXTRACTION, CRYSTAL_GROWTH, ARC_TREATMENT,
        DEHYDRATION, FURNACE_TREATMENT, LIQUEFACTION, WOOD_DISTILLATION, POLYMERIZATION, RECLAMATION,
        INFUSION, CONDENSATION, LEACHING, EVAPORATION, FRACTIONATION, ELECTROLYSIS, REACTOR_TREATMENT,
        MIXING, MAGNETIC_SEPARATION, WASHING, SIFTING, COOLING;

        public String id() { return name().toLowerCase(Locale.ROOT); }

        public static Process byId(String id) {
            var process = valueOf(id.toUpperCase(Locale.ROOT));
            if (!process.id().equals(id)) throw new IllegalArgumentException("Invalid special process " + id);
            return process;
        }
    }

    public enum Phase { SOLID, FLUID }
    public enum Role { FEED, TOOL, PRODUCT }

    public record Port<T>(T grade, Phase phase, Role role, int amount, int chance) {
        public Port {
            Objects.requireNonNull(grade);
            Objects.requireNonNull(phase);
            Objects.requireNonNull(role);
            if (amount <= 0 || chance < 0 || chance > CERTAIN || (chance == 0) != (role == Role.TOOL))
                throw new IllegalArgumentException("Invalid " + role + " charge for " + grade);
        }

        public boolean output() { return role == Role.PRODUCT; }
        public boolean rolled() { return chance > 0 && chance < CERTAIN; }
    }

    public SpecialReaction {
        Objects.requireNonNull(process);
        ports = List.copyOf(ports);
        requirements = List.copyOf(requirements);
        if (machine.isBlank() || path.isBlank() || ticks <= 0 || circuit < 0 || circuit > 32)
            throw new IllegalArgumentException("Invalid special route " + machine + "/" + path);
        if (process == Process.TEMPLATE_EXTRACTION) {
            // A reusable spawn egg or sample selects the product. Only the extractor can run this cycle.
            if (!machine.equals("biochemical_extraction") || euPerTick <= 0 ||
                    ports.stream().filter(port -> !port.output()).count() != 1 ||
                    ports.stream().noneMatch(port -> port.role == Role.TOOL && port.phase == Phase.SOLID))
                throw new IllegalArgumentException("A powered extractor needs one reusable specimen for " + path);
        } else if (ports.stream().noneMatch(port -> port.role == Role.FEED)) {
            throw new IllegalArgumentException("No feed for " + path);
        }
        boolean paired = process == Process.ELECTRODE || process == Process.FUEL_OXIDATION;
        if (ports.stream().noneMatch(Port::output) && !paired)
            throw new IllegalArgumentException("No product for " + path);
        if ((paired || process == Process.FLOW_CHARGE) && (requirements.isEmpty() || euPerTick <= 0))
            throw new IllegalArgumentException("No powered half reaction for " + path);
        if ((euPerTick < 0) != (process == Process.FLOW_DISCHARGE))
            throw new IllegalArgumentException("Invalid energy direction for " + path);
        if (process == Process.FLOW_CHARGE || process == Process.FLOW_DISCHARGE) {
            boolean charge = process == Process.FLOW_CHARGE;
            if (ticks != (charge ? 20 : RELEASE_TICKS) || (charge && euPerTick != 1) || circuit != 0 ||
                    ports.size() != 2 || !fluid(ports.getFirst(), Role.FEED, charge ? 1 : RELEASE_TICKS) ||
                    !fluid(ports.getLast(), Role.PRODUCT, charge ? 1 : RETURNED_ELECTROLYTE) ||
                    ports.getFirst().grade().equals(ports.getLast().grade()))
                throw new IllegalArgumentException("Invalid electrolyte cycle for " + path);
        }
        if (euPerTick == 0 && requirements.isEmpty())
            throw new IllegalArgumentException("Non-electric work needs a controller requirement for " + path);
    }

    private static boolean fluid(Port<?> port, Role role, int amount) {
        return port.role == role && port.phase == Phase.FLUID && port.amount == amount && port.chance == CERTAIN;
    }

    public String key() { return "special/" + machine + "/" + path; }

    public void checkCapacity(int solidInputs, int solidOutputs, int fluidInputs, int fluidOutputs) {
        int si = circuit == 0 ? 0 : 1, so = 0, fi = 0, fo = 0;
        for (var port : ports) {
            if (port.phase == Phase.SOLID) {
                if (port.output()) so++;
                else si++;
            } else {
                if (port.output()) fo++;
                else fi++;
            }
        }
        if (si > solidInputs || so > solidOutputs || fi > fluidInputs || fo > fluidOutputs)
            throw new IllegalArgumentException(key() + " needs " + si + "/" + so + " item slots and " +
                    fi + "/" + fo + " fluid ports, available " + solidInputs + "/" + solidOutputs +
                    " and " + fluidInputs + "/" + fluidOutputs);
    }
}
