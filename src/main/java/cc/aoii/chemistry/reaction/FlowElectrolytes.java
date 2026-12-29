// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.IndustrialSalts.IODINE;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Species.Form.DISCHARGED;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** The large reactor prepares discharged fluid. Only the flow cell can charge it. */
final class FlowElectrolytes {
    private static final Species SULFATE = salt("sodium_sulfate", 7, "Na2SO4");
    private static final Species ALCOHOL = organic("isopropyl_alcohol", "C3H8O");

    private FlowElectrolytes() {}

    static void register(Builder catalog) {
        catalog.formulate("electrolyte/iron_chromium", blend("Dose the chromium liquor with isopropyl alcohol.",
                        discharged("iron_chromium"), SULFATE.amount(1), reagent("chromium_sulfate", "Cr2S3O12").amount(4000),
                        ALCOHOL.amount(100)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "iron_chromium_energy_release_cathode", 120, 40));
        vanadium(catalog);
        zinc(catalog);
        // The organic cathode and superconducting ion charges require pack workpieces.
        var lithium = salt("lithium_bis_trifluoromethanesulfonylimide", 16, "LiNS2C2F6O4");
        catalog.formulate("electrolyte/organic_anode", blend("One dust of each salt treats the two organic feeds.",
                        discharged("organic_molecule"), lithium.amount(1), salt("sodium_tetrafluoroborate", 6, "NaBF4").amount(1),
                        organic("dimethoxyethane", "C4H10O2").amount(4000),
                        organic("n_methylphthalimide", "C9H7NO2").amount(1000)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "organic_molecule_energy_storage_anode", 120, 2400));
    }

    private static void vanadium(Builder catalog) {
        var metal = dust("vanadium", 1, "V");
        var tempo = organic("tempo", "C9H18NO");
        var electrolyte = discharged("all_vanadium");
        catalog.formulate("electrolyte/vanadium_cathode", new Formulation(
                        "The sulfate route releases hydrogen before the vanadium electrolyte.",
                        amounts(metal.amount(4), SULFATE.amount(4), SULFURIC_ACID.amount(4000),
                                PHOSPHORIC_ACID.amount(3000), tempo.amount(1000)),
                        amounts(HYDROGEN.amount(4000), electrolyte)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "hydrogen_vanadium_energy_release_cathode", 120, 400));
        catalog.formulate("electrolyte/vanadium_anode", blend("The oxygen route takes half the TEMPO charge.",
                        electrolyte, metal.amount(4), SULFURIC_ACID.amount(4000), PHOSPHORIC_ACID.amount(3000),
                        tempo.amount(500), OXYGEN.amount(8000), ACETONE.amount(500)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "all_vanadium_energy_release_anode", 120, 400));
    }

    private static void zinc(Builder catalog) {
        var iodide = dust("potassium_iodide", 2, "KI");
        var electrolyte = discharged("zinc_iodide");
        catalog.formulate("electrolyte/zinc_cathode", blend("The zinc feed consumes both 72 mB metal charges.",
                        electrolyte, dust("zinc", 1, "Zn").amount(4), salt("ammonium_bromide", 6, "NH4Br").amount(1),
                        iodide.amount(1), WATER.amount(6000), ACETIC_ACID.amount(1000), ALCOHOL.amount(1000),
                        liquid("mercury", "Hg").amount(72), Species.of("gtceu:tritanium", LIQUID, 144, "Tr").amount(72)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "zinc_iodide_energy_release_cathode", 120, 800));
        catalog.formulate("electrolyte/zinc_anode", blend("The iodine feed uses a polymer solution.",
                        electrolyte, IODINE.amount(4), iodide.amount(4), liquid("bromine", "Br").amount(1000),
                        WATER.amount(6000), Species.stream("gregtech_chemistry:polyvinylpyrrolidone", LIQUID).amount(1000)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "zinc_iodide_energy_release_anode", 120, 800));
    }

    private static Species.Portion discharged(String id) {
        return Species.stream("gregtech_chemistry:" + id, DISCHARGED).amount(16000);
    }
}
