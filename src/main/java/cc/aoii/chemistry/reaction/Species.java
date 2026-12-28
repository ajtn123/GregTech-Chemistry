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
public record Species(String id, Form form, int units, Map<String, Integer> atoms, int charge) {
    public enum Form { DUST, LIQUID, GAS }

    private static final Pattern ELEMENT = Pattern.compile("([A-Z][a-z]?)([1-9][0-9]*)?");

    public Species {
        if (!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") || units < 1) {
            throw new IllegalArgumentException("Invalid chemical binding " + id + " x " + units);
        }
        Objects.requireNonNull(form);
        atoms = Map.copyOf(atoms);
        if (atoms.isEmpty()) throw new IllegalArgumentException("Missing composition of " + id);
        atoms.forEach((element, count) -> {
            if (!element.matches("[A-Z][a-z]?") || count < 1) {
                throw new IllegalArgumentException("Invalid composition of " + id);
            }
        });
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
            component.atoms.forEach((atom, count) -> atoms.merge(atom, count, Math::addExact));
            charge = Math.addExact(charge, component.charge);
        }
        if (atoms.isEmpty()) throw new IllegalArgumentException("Empty solution " + id);
        return new Species(id, Form.LIQUID, millibuckets, atoms, charge);
    }

    public Species grade(String material, Form state, int amount) {
        return new Species(material, state, amount, atoms, charge);
    }

    public Species ion(int charge) {
        return new Species(id, form, units, atoms, charge);
    }
}
