// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;


import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.DEHYDRATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.RULE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Carrier grades, charged catalyst items and retained promoters in the industrial resin supply chain. */
final class ResinFeedstocks {
    private static final Species GEL = Species.stream("gregtech_chemistry:silica_gel_base", LIQUID);
    private static final Species OLEFLEX = Species.stream("gregtech_chemistry:oleflex_catalyst", CATALYST);
    private static final Species TS1 = Species.stream("gregtech_chemistry:titanium_silicalite_1", CATALYST);
    private static final Species ISOBUTYLENE = Species.of("gregtech_chemistry:isobutylene", GAS, 1000, "C4H8");

    private ResinFeedstocks() {}

    static void register(Builder catalog) {
        supports(catalog);
        glycols(catalog);
        flotation(catalog);
        urethane(catalog);
    }

    private static void supports(Builder catalog) {
        catalog.formulate("support/silica_base", new Formulation("One cleanroom charge supplies either gel or TS-1.",
                        amounts(dust("silicon_dioxide", 3, "SiO2").amount(3), SODIUM_HYDROXIDE.amount(3),
                                DISTILLED_WATER.amount(1000)), Map.of(GEL, 1000)),
                MIXING.run(MIXER, "silica_gel_base", 80, 120).inCleanroom());
        catalog.recover("support/dry_silica", Recovery.of("Dry the gel and recover the salt fraction separately.",
                        Map.of(GEL, 1000), amounts(Species.stream("gregtech_chemistry:silica_gel", DUST).amount(3),
                                SALT.amount(2))),
                DEHYDRATION.run(DEHYDRATOR, "silica_gel_dust", 130, 480).inCleanroom());
        catalog.formulate("support/ts1", new Formulation("The titanium loading of the substrate varies.",
                        amounts(TITANIUM_TETRACHLORIDE.amount(500), GEL.amount(1000)),
                        amounts(Species.stream(TS1.id(), DUST).amount(12), SALT.amount(2))),
                ROASTING.heated(REACTION_FURNACE, "titanium_silicalite_1_dust", 600, 30720, 5600));
        catalog.formulate("support/oleflex", new Formulation("Platinum and tin are dispersed in seven dusts of alumina.",
                        amounts(dust("platinum", 1, "Pt").amount(1), dust("tin", 1, "Sn").amount(1),
                                Species.of("gregtech_chemistry:alumina", DUST, 5, "Al2O3").amount(7)),
                        Map.of(Species.stream(OLEFLEX.id(), DUST), 9)),
                MIXING.run(MIXER, "oleflex_catalyst_dust", 200, 1920).inCleanroom());
        catalog.formulate("support/isobutylene", new Formulation("Both prepared catalyst items are spent in this split.",
                        amounts(Species.stream("gregtech_chemistry:znfealcl", CATALYST).amount(1),
                                OLEFLEX.amount(1), BUTANE.amount(1000)),
                        amounts(ISOBUTYLENE.amount(250), BUTENE.amount(750))),
                ROASTING.heated(REACTION_FURNACE, "isobutylene", 200, 480, 4500));
    }

    private static void glycols(Builder catalog) {
        var oxide = solution("propylene_oxide", "C3H6O");
        var glycol = solution("propylene_glycol", "C3H8O2");
        catalog.supported("propylene/oxide", balance(of(PROPENE, HYDROGEN_PEROXIDE), of(oxide, WATER)), TS1.amount(1),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "propylene_oxide", 200, 7680).using(METHANOL.amount(1000)));
        catalog.add("propylene/glycol", RULE, balance(of(oxide, WATER), of(glycol)),
                CHEMICAL_REACTIONS.run(REACTOR, "propylene_glycol", 120, 1920));
        // One glycol starts a seven-unit chain. The registered grade measures that charge as 7,200 mB.
        var polyol = Species.of("gregtech_chemistry:polypropylene_glycol_425", LIQUID, 7200, "C21H44O8");
        catalog.add("propylene/polyol", RULE, balance(of(glycol, oxide), of(polyol)),
                POLYMERIZATION.run(POLYMERIZER, "polypropylene_glycol_425", 400, 7680)
                        .using(POTASSIUM_HYDROXIDE.amount(1)));
    }

    private static void flotation(Builder catalog) {
        var phosphine = Species.of("gregtech_chemistry:phosphine", GAS, 1000, "PH3");
        var salt = Species.of("gregtech_chemistry:sodium_hypophosphite", DUST, 6, "NaH2PO2");
        catalog.add("flotation/phosphine", RULE,
                balance(of(dust("phosphorus", 1, "P"), SODIUM_HYDROXIDE, WATER), of(salt, phosphine)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "phosphine", 300, 7680).using(ETHANOL.amount(1000)));
        var crude = Species.stream("gregtech_chemistry:crude_diisobutylphosphine", LIQUID);
        var purified = solution("diisobutylphosphine", "C8H19P");
        catalog.formulate("flotation/crude", new Formulation("The registered crude grade is measured by volume.",
                        amounts(ISOBUTYLENE.amount(2000), phosphine.amount(1000)), Map.of(crude, 3000)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, crude.path(), 300, 122880));
        catalog.recover("flotation/purify", Recovery.of("The tower recovers four fifths as the named pure grade.",
                        Map.of(crude, 1250), Map.of(purified, 1000)),
                Group.DISTILLATION.run(DISTILLATION, purified.path(), 200, 30720));
        // One solute and thirteen waters make up the 18,000 mB collector charge.
        var collector = Species.of("gregtech_chemistry:sodium_diisobutyl_dithiophosphinate_solution",
                LIQUID, 18000, "C8H44PS2NaO13");
        catalog.add("flotation/collector", RULE, balance(of(SULFUR, SODIUM_HYDROXIDE, purified, WATER), of(collector)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, collector.path(), 240, 30720));
    }

    private static void urethane(Builder catalog) {
        // Keep the one acid unit from the first liquor through to the five-unit return at the tower.
        var first = solution("diaminodiphenylmethanmixture", "C13H15ClN2");
        var second = solution("diphenylmethanediisocyanatemixture", "C15H15Cl5N2O2");
        var mdi = Species.of("gregtech_chemistry:diphenylmethane_diisocyanate", DUST, 29, "C15H10N2O2");
        catalog.add("urethane/diamine", RULE, balance(of(FORMALDEHYDE, solution("aniline", "C6H7N"),
                        HYDROCHLORIC_ACID), of(first, WATER)).discard(WATER, 1000),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, first.path(), 320, 7680).inCleanroom());
        catalog.add("urethane/precursor", RULE, balance(of(first, solution("phosgene", "COCl2")), of(second)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, second.path(), 600, 7680));
        catalog.add("urethane/isocyanate", RULE, balance(of(second), of(mdi, HYDROCHLORIC_ACID)),
                Group.DISTILLATION.run(DISTILLATION, "diphenylmethane_diisocyanate_dust", 700, 1920));

        var resin = solution("polyurethane", "C17H16N2O4");
        var glycol = solution("ethyleneglycol", "C2H6O2");
        var blend = Species.solution("gregtech_chemistry:viscoelastic_polyurethane", 2000, CALCITE, resin, glycol);
        catalog.add("urethane/blend", RULE, balance(of(CALCITE, resin, glycol), of(blend)),
                MIXING.run(MIXER, blend.path(), 110, 120));
        catalog.formulate("urethane/foam", new Formulation("Air expands the prepared resin to twice the liquid volume.",
                        amounts(blend.amount(1000), feed("air", GAS).amount(1000)),
                        Map.of(Species.stream("gregtech_chemistry:viscoelastic_polyurethane_foam", LIQUID), 2000)),
                MIXING.run(MIXER, "viscoelastic_polyurethane_foam", 150, 120));
    }

    private static Species solution(String id, String formula) {
        return Species.of("gregtech_chemistry:" + id, LIQUID, 1000, formula);
    }
}
