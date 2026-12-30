// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Each binding maps one formula unit to GT quantities. NaCl and NH4Cl each use two dust per unit,
 * while CO2 uses 1,000 mB. The material ID and form keep grades and crystal structures separate.
 */
public record Species(String id, Form form, int units, Map<String, Integer> atoms, int charge, Assay assay) {
    /** A homogeneous powder may be weighed one dust at a time, even when its assay covers many dusts. */
    public enum Assay { FORMULA, POWDER, UNKNOWN }

    public enum Form {
        DUST, SMALL_DUST, TINY_DUST, IMPURE_DUST, PURE_DUST, ORE, CRUSHED_ORE, PURIFIED_ORE, REFINED_ORE,
        ROCK, GEM, CHIPPED_GEM, FLAWED_GEM, FLAWLESS_GEM, EXQUISITE_GEM,
        CRYSTAL_SEED, ARTIFICIAL_GEM, CATALYST, ION_MEMBRANE, ROD, NUGGET, INGOT, HOT_INGOT, LONG_ROD,
        FRAME, PLATE, DENSE_PLATE, BOLT, FOIL, FLAKE, MILLED, DYE, NANO, NANITES, PARTICLE_SOURCE, ITEM,
        LIQUID, GAS, PLASMA, DISCHARGED;

        public boolean solid() {
            return switch (this) {
                case DUST, SMALL_DUST, TINY_DUST, IMPURE_DUST, PURE_DUST, ORE, CRUSHED_ORE, PURIFIED_ORE, REFINED_ORE,
                     ROCK, GEM, CHIPPED_GEM, FLAWED_GEM, FLAWLESS_GEM, EXQUISITE_GEM,
                     CRYSTAL_SEED, ARTIFICIAL_GEM, CATALYST, ION_MEMBRANE, ROD, NUGGET, INGOT, HOT_INGOT,
                     LONG_ROD, FRAME, PLATE, DENSE_PLATE, BOLT, FOIL, FLAKE, MILLED, DYE, NANO, NANITES, PARTICLE_SOURCE, ITEM -> true;
                case LIQUID, GAS, PLASMA, DISCHARGED -> false;
            };
        }
    }

    private static final Pattern ELEMENT = Pattern.compile("([A-Z][a-z]?)([1-9][0-9]*)?");

    public Species(String id, Form form, int units, Map<String, Integer> atoms, int charge) {
        this(id, form, units, atoms, charge, Assay.FORMULA);
    }

    public Species {
        if (!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") || units < 1) {
            throw new IllegalArgumentException("Invalid chemical binding " + id + " x " + units);
        }
        Objects.requireNonNull(form);
        Objects.requireNonNull(assay);
        if (assay == Assay.POWDER && (form != Form.DUST && form != Form.SMALL_DUST || charge != 0)) {
            throw new IllegalArgumentException("A powder blend must be a neutral dust");
        }
        if (form == Form.ITEM && units != 1) {
            throw new IllegalArgumentException("An item assay describes one whole workpiece");
        }
        atoms = Map.copyOf(atoms);
        if (assay == Assay.UNKNOWN ? !atoms.isEmpty() || charge != 0 || units != 1 : atoms.isEmpty()) {
            throw new IllegalArgumentException("Invalid assay for " + id);
        }
        atoms.forEach((element, count) -> {
            if (!element.matches("[A-Z][a-z]?(?:-[1-9][0-9]*)?") || count < 1) {
                throw new IllegalArgumentException("Invalid composition of " + id);
            }
        });
    }

    public boolean unassayed() {
        return assay == Assay.UNKNOWN;
    }

    public String path() {
        return id.substring(id.indexOf(':') + 1);
    }

    /** Ore residues and industrial streams with an unspecified assay need a declared, one-way split. */
    public static Species stream(String id, Form form) {
        return new Species(id, form, 1, Map.of(), 0, Assay.UNKNOWN);
    }

    /** A registered item with no GT material prefix, such as fertilizer. Resolved only at recipe reload. */
    public static Species item(String id) {
        return stream(id, Form.ITEM);
    }

    /** The pack may specify an exact composition for one workpiece, e.g. a raw metal smelted one-to-one. */
    public static Species item(String id, String formula) {
        return of(id, Form.ITEM, 1, formula);
    }

    /** Flat formulas only. Combine repeated atoms in expressions such as NaHCO3 and CH3COOH. */
    public static Species of(String id, Form form, int units, String formula) {
        var atoms = new LinkedHashMap<String, Integer>();
        var tokens = ELEMENT.matcher(formula);
        int end = 0;
        while (tokens.find() && tokens.start() == end) {
            int count = tokens.group(2) == null ? 1 : Integer.parseInt(tokens.group(2));
            atoms.merge(tokens.group(1), count, Math::addExact);
            end = tokens.end();
        }
        if (end != formula.length() || atoms.isEmpty()) {
            throw new IllegalArgumentException("Invalid flat formula for " + id + ": " + formula);
        }
        return new Species(id, form, units, atoms, 0);
    }

    /** One fixed, named solution. The solvent and solutes are expressed in formula units. */
    public static Species solution(String id, int millibuckets, Species... components) {
        var atoms = new LinkedHashMap<String, Integer>();
        int charge = 0;
        for (var component : components) {
            if (component.unassayed()) throw new IllegalArgumentException("Unknown solute " + component.id);
            component.atoms.forEach((atom, count) -> atoms.merge(atom, count, Math::addExact));
            charge = Math.addExact(charge, component.charge);
        }
        if (atoms.isEmpty()) throw new IllegalArgumentException("Empty solution " + id);
        return new Species(id, Form.LIQUID, millibuckets, atoms, charge);
    }

    public Species grade(String material, Form state, int amount) {
        if (unassayed()) throw new IllegalArgumentException("No formula for " + id);
        return new Species(material, state, amount, atoms, charge, state == Form.DUST ? assay : Assay.FORMULA);
    }

    public Species ion(int charge) {
        return new Species(id, form, units, atoms, charge);
    }

    public Portion amount(int amount) {
        return new Portion(this, amount);
    }

    public record Portion(Species species, int amount) {}

    /** Keep GT slot order stable, including the numbered cuts of a distillation tower. */
    public static Map<Species, Integer> amounts(Portion... portions) {
        var amounts = new LinkedHashMap<Species, Integer>();
        for (var portion : portions) {
            if (amounts.putIfAbsent(portion.species, portion.amount) != null) {
                throw new IllegalArgumentException("Duplicate stream " + portion.species.id);
            }
        }
        return amounts;
    }
}
