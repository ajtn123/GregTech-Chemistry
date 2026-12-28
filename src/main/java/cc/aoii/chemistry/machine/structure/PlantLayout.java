// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine.structure;

import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A fresh set of predicates for each definition. GT's build step mutates predicate limits. */
public final class PlantLayout {
    public enum Module {
        EVAPORATION, PETROCHEMICAL_PLANT, FLOTATION, CROSS_RECIPE, DESULFURIZER, LIQUEFACTION_FURNACE,
        REACTION_FURNACE, DISSOLVING_TANK, CRYSTALLIZATION_CHAMBER
    }

    public record Extension(Module module, char anchor, Section section) {}
    public record Tower(Section layer, Section top, int min, int max) {}

    /** An inline piece or a named piece from the consuming pack's structure library. */
    public static final class Section {
        public final String template;
        public final RelativeDirection columns;
        public final RelativeDirection rows;
        public final RelativeDirection depth;
        public final List<String[]> aisles = new ArrayList<>();
        public String from = "";
        public String to = "";
        public char behind;

        private Section(String template, RelativeDirection columns, RelativeDirection rows, RelativeDirection depth) {
            this.template = template;
            this.columns = columns;
            this.rows = rows;
            this.depth = depth;
        }

        public Section aisle(String... rows) {
            if (template != null || rows.length == 0) throw new IllegalArgumentException("Expected inline rows");
            aisles.add(rows);
            return this;
        }

        public Section remap(char behind, String from, String to) {
            if (from.length() != to.length()) throw new IllegalArgumentException("Unequal symbol alphabets");
            this.behind = behind;
            this.from = from;
            this.to = to;
            return this;
        }
    }

    public static Section template(String name) {
        return new Section(name, null, null, null);
    }

    public static Section start(RelativeDirection columns, RelativeDirection rows, RelativeDirection depth) {
        return new Section(null, columns, rows, depth);
    }

    public final Section base;
    public final Map<Character, MultiPredicate> symbols = new LinkedHashMap<>();
    public Extension extension;
    public Tower tower;

    public PlantLayout(Section base) {
        this.base = base;
    }

    public PlantLayout where(char symbol, MultiPredicate predicate) {
        if (symbols.putIfAbsent(symbol, predicate) != null) {
            throw new IllegalArgumentException("Repeated structure symbol " + symbol);
        }
        return this;
    }

    public PlantLayout extend(Module module, char anchor, Section section) {
        extension = new Extension(module, anchor, section);
        return this;
    }

    public PlantLayout tower(Section layer, Section top, int min, int max) {
        tower = new Tower(layer, top, min, max);
        return this;
    }
}
