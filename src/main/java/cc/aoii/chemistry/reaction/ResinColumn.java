// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Locale;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.CHLORINE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.RARE_EARTH;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** The index is part of the industrial recipe ID. It does not depend on registry or enum order. */
public enum ResinColumn {
    LANTHANUM(0, "La"), CERIUM(1, "Ce"), PRASEODYMIUM(2, "Pr"), NEODYMIUM(3, "Nd"),
    PROMETHIUM(4, "Pm"), SAMARIUM(5, "Sm"), EUROPIUM(6, "Eu"), GADOLINIUM(7, "Gd"),
    TERBIUM(8, "Tb"), DYSPROSIUM(9, "Dy"), HOLMIUM(10, "Ho"), ERBIUM(11, "Er"),
    THULIUM(12, "Tm"), YTTERBIUM(13, "Yb"), LUTETIUM(14, "Lu"), SCANDIUM(15, "Sc"), YTTRIUM(16, "Y");

    public enum Grade {
        CONCENTRATED("a", 20), ENRICHED("b", 80), DILUTED("c", 320);

        private final String code;
        private final int ticks;
        private final Species solution;

        Grade(String code, int ticks) {
            this.code = code;
            this.ticks = ticks;
            solution = Species.stream("gregtech_chemistry:" + name().toLowerCase(Locale.ROOT) +
                    "_rare_earth_chloride_solution", LIQUID);
        }

        public Species solution() {
            return solution;
        }

        public Grade next() {
            return switch (this) {
                case CONCENTRATED -> ENRICHED;
                case ENRICHED -> DILUTED;
                case DILUTED -> null;
            };
        }
    }

    public static final OperatingWindow.Cost ENGRAVING = new OperatingWindow.Cost(1200, 491520);
    static final Species EXTRACTANT = Species.of("gregtech_chemistry:p507", LIQUID, 1000, "C18H36PO3");

    private final int index;
    private final String target;
    private final Species metal;
    private final Species oxide;
    private final Species fresh;
    private final Species loaded;

    ResinColumn(int index, String symbol) {
        this.index = index;
        this.target = name().toLowerCase(Locale.ROOT);
        this.metal = Species.of("gtceu:" + target, DUST, 1, symbol);
        this.oxide = Species.of("gregtech_chemistry:" + target + "_oxide", DUST, 5, symbol + "2O3");
        this.fresh = Species.stream("gregtech_chemistry:" + target + "_extraction_nano_resin", LIQUID);
        this.loaded = Species.stream("gregtech_chemistry:" + target + "_extracted_nano_resin", LIQUID);
    }

    public Species metal() { return metal; }
    public Species oxide() { return oxide; }
    public Species fresh() { return fresh; }
    public Species loaded() { return loaded; }

    public String engravingPath() { return "make_extraction_nano_resin_" + index; }
    public String capturePath(Grade grade) { return "extraction_nano_resin_" + grade.code + "_" + index; }
    public String regenerationPath() { return "break_down_extracted_nano_resin_" + index; }

    /** The carrier, lens and engraving equipment are supplied by the installation. */
    public Map<Species, Integer> engravingFeeds() {
        return amounts(metal.grade(metal.id(), LIQUID, 144).amount(4000), EXTRACTANT.amount(4000));
    }

    void register(ReactionCatalog.Builder catalog) {
        for (var grade : Grade.values()) {
            var products = grade.next() == null ? amounts(loaded.amount(1000))
                    : amounts(grade.next().solution.amount(1000), loaded.amount(1000));
            catalog.recover("resin/" + target + "/" + grade.code, Recovery.of(
                            "A chloride fraction loads one resin. Its remaining metal concentrations are unspecified.",
                            amounts(fresh.amount(1000), grade.solution.amount(1000)), products),
                    RARE_EARTH.run(LARGE_REACTOR, capturePath(grade), grade.ticks, 491520));
        }
        catalog.recover("resin/" + target + "/strip", Recovery.of(
                        "Regenerate the same resin and recover the metal and chloride carried by its load.",
                        amounts(loaded.amount(1000)), amounts(metal.amount(1), fresh.amount(1000), CHLORINE.amount(3000))),
                RARE_EARTH.run(ELECTROLYZER, regenerationPath(), 100, 122880));
    }
}
