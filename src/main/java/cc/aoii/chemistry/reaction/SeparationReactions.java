// SPDX-License-Identifier: LGPL-3.0-only
// Recipe quantities and costs adapted from GregTech CEu f013911b and GTOCore 4c4e354d.
// See NOTICE.md for the GregTech CEu and GregTech Odyssey contributors.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

final class SeparationReactions {
    private SeparationReactions() {}

    static void register(Builder catalog) {
        water(catalog);
        acetates(catalog);
        SolutionReactions.register(catalog);
        fluorides(catalog);
    }

    private static void water(Builder catalog) {
        var large = new Equation(amounts(WATER.amount(576)), amounts(DISTILLED_WATER.amount(576)));
        catalog.add("distillation/water", PARAMETERIZED, large.discard(DISTILLED_WATER, 56),
                run(DISTILLATION, "distill_water_large", 160, 120));
        var small = new Equation(amounts(WATER.amount(5)), amounts(DISTILLED_WATER.amount(5)));
        catalog.add("distillation/water_small", PARAMETERIZED, small,
                run(DISTILLERY, "distill_water_small", 16, 10).circuit(5));
    }

    private static void acetates(Builder catalog) {
        var acid = liquid("acetic_acid", "C2H4O2");
        var acetate = liquid("dissolved_calcium_acetate", "CaC4H8O5");
        var acetone = liquid("acetone", "C3H6O");
        var ketene = liquid("ethenone", "C2H2O");
        var methane = gas("methane", "CH4");
        catalog.add("acetate/calcite", RULE, balance(of(CALCITE, acid), of(acetate, CARBON_DIOXIDE)),
                run(REACTOR, "dissolved_calcium_acetate_from_calcite", 200, 120));
        catalog.add("acetate/quicklime", RULE, balance(of(QUICKLIME, acid), of(acetate)),
                run(REACTOR, "dissolved_calcium_acetate_from_quicklime", 400, 380).circuit(1));
        catalog.add("acetate/calcium", RULE, balance(of(CALCIUM, acid, OXYGEN), of(acetate)),
                run(REACTOR, "dissolved_calcium_acetate_from_calcium", 400, 380));
        catalog.add("acetate/recovery", RULE, balance(of(acetate), of(QUICKLIME, acetone, CARBON_DIOXIDE, WATER)),
                run(DISTILLATION, "distill_dissolved_calcium_acetate", 80, 120));
        catalog.add("acetone/cracking", RULE, balance(of(acetone), of(ketene, methane)),
                run(DISTILLATION, "distill_acetone", 80, 640));
        var sample = new Equation(amounts(acetone.amount(100)), amounts(ketene.amount(100), methane.amount(100)));
        catalog.add("acetone/heating", PARAMETERIZED, sample.discard(methane, 100),
                run(FLUID_HEATER, "ethenone", 16, 30).circuit(1));
    }

    private static void fluorides(Builder catalog) {
        var stone = Species.stream("gtceu:stone", Species.Form.DUST);
        var tailings = Species.stream("gregtech_chemistry:stone_dust_residue", Species.Form.DUST);
        var dirty = Species.stream("gregtech_chemistry:dirty_hexafluorosilicic_acid", Species.Form.LIQUID);
        var acid = Species.of("gregtech_chemistry:fluorosilicic_acid", Species.Form.LIQUID, 1000, "H2SiF6");
        var dilute = Species.solution("gregtech_chemistry:dilute_hexafluorosilicic_acid", 3000, acid, WATER, WATER);
        var hf = liquid("hydrofluoric_acid", "HF");
        var diluteHf = Species.solution("gregtech_chemistry:dilute_hydrofluoric_acid", 2000, hf, WATER);
        var silica = dust("silicon_dioxide", 3, "SiO2");
        var fluoride = Species.of("gregtech_chemistry:ammonium_fluoride", Species.Form.LIQUID, 1000, "NH4F");
        var bifluoride = Species.of("gregtech_chemistry:ammonium_bifluoride", Species.Form.DUST, 8, "NH5F2");
        var solution = Species.solution("gregtech_chemistry:ammonium_bifluoride_solution", 2000, WATER, bifluoride);
        var group = Group.MINERAL_SEPARATION;

        catalog.add("fluoride/leach", HANDWRITTEN, Equation.declared("Stone grade varies with the source.",
                        amounts(stone.amount(24), hf.amount(6000)), amounts(dirty.amount(3000))),
                group.run(MIXER, "dirty_hexafluorosilicic_acid_output", 40, 30));
        catalog.add("fluoride/filter", HANDWRITTEN, Equation.declared("Keep the original insoluble residue yield.",
                        amounts(dirty.amount(3000)), amounts(dilute.amount(3000), tailings.amount(12))),
                group.run(CENTRIFUGE, "stone_dust_residue_output", 40, 30),
                run(FILTER_PRESS, "stone_residue", 32, 16));
        catalog.add("fluoride/concentrate", RULE, balance(of(dilute), of(WATER, acid)),
                group.run(DISTILLATION, "dilute_hexafluorosilicic_acid", 160, 120));
        catalog.add("fluoride/silica", RULE, balance(of(WATER, AMMONIA, acid), of(silica, fluoride)),
                group.run(REACTOR, "ammonium_fluoride_output", 320, 480));
        catalog.add("fluoride/bifluoride", RULE, balance(of(fluoride), of(bifluoride, AMMONIA)),
                group.run(CENTRIFUGE, "ammonium_bifluoride_output", 340, 120));
        catalog.add("fluoride/dissolve", RULE, balance(of(WATER, bifluoride), of(solution)),
                group.run(MIXER, "ammonium_bifluoride_soluition_output", 140, 30));
        catalog.add("fluoride/regenerate", RULE, balance(of(solution), of(AMMONIA, hf, WATER)),
                group.run(CENTRIFUGE, "ammonium_bifluoride_solution", 260, 120));
        catalog.add("fluoride/recrystallize", RULE, balance(of(solution), of(bifluoride, DISTILLED_WATER)),
                SolutionReactions.evaporate("ammonium_bifluoride", 200, 120, 340, 410, 40, 100));
        catalog.add("fluoride/recover_acid", RULE, balance(of(diluteHf), of(WATER, hf)),
                group.run(DISTILLATION, "hydrofluoric_acid_output", 80, 200),
                run(MIXER, "dilute_hydrofluoric_acid", 80, 120).circuit(7).reversed());
    }
}
