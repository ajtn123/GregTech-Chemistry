// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Small organic intermediates. Direction, catalysts and chamber setpoints belong to the individual route. */
final class OrganicReactions {
    private OrganicReactions() {}

    static void register(Builder catalog) {
        synthesisGas(catalog);
        acetates(catalog);
        oxidation(catalog);
        peroxide(catalog);
        dimerization(catalog);
        amines(catalog);
        nitrateEsters(catalog);
    }

    private static void synthesisGas(Builder catalog) {
        catalog.add("methane/elements", RULE, balance(of(CARBON, HYDROGEN), of(METHANE)),
                run(REACTOR, "methane_from_elements", 3500, 30).circuit(1));
        catalog.add("methane/synthesis_gas", RULE, balance(of(HYDROGEN, CARBON_MONOXIDE), of(METHANE, WATER)),
                run(LARGE_REACTOR, "methane_shortcut", 160, 30).circuit(24)
                        .inChamber(new OperatingWindow(480, 760, 300, 600, true)),
                run(LARGE_REACTOR, "steam_reforming", 180, 480).circuit(23).reversed()
                        .inChamber(new OperatingWindow(900, 1250, 100, 200, false)));
        catalog.add("carbon/shifted_methane", RULE, balance(of(WATER, METHANE), of(HYDROGEN, CARBON_DIOXIDE)),
                run(REACTOR, "carbon_dioxide_from_methane", 150, 480).circuit(1));
        catalog.add("carbon/reduction", RULE, balance(of(CARBON, CARBON_DIOXIDE), of(CARBON_MONOXIDE)),
                run(REACTOR, "carbon_monoxide_from_dioxide", 800, 7).inSteel());
        catalog.add("nitrogen/methane", RULE, balance(of(METHANE, NITROGEN, OXYGEN), of(AMMONIA, CARBON_MONOXIDE)),
                run(LARGE_REACTOR, "ammonia_shortcut", 320, 480).circuit(24));

        var synthesis = new OperatingWindow(480, 620, 300, 600, true);
        catalog.add("methanol/dioxide", RULE, balance(of(HYDROGEN, CARBON_DIOXIDE), of(WATER, METHANOL)),
                run(REACTOR, "methanol_from_dioxide", 120, 96).circuit(2).inChamber(synthesis).inSteel());
        catalog.add("methanol/monoxide", RULE, balance(of(HYDROGEN, CARBON_MONOXIDE), of(METHANOL)),
                run(REACTOR, "methanol_from_monoxide", 360, 30).circuit(1).inChamber(synthesis).inSteel());
        catalog.add("methanol/elements", RULE, balance(of(CARBON, HYDROGEN, OXYGEN), of(METHANOL)),
                run(REACTOR, "methanol_from_carbon", 320, 96).circuit(3).inChamber(synthesis).inSteel());
        var ether = Species.of("gregtech_chemistry:dimethylether", LIQUID, 1000, "C2H6O");
        catalog.add("methanol/ether", RULE, balance(of(METHANOL), of(ether, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "dimethylether", 160, 8000)
                        .using(dust("silicon_dioxide", 3, "SiO2").amount(1)));
    }

    private static void acetates(Builder catalog) {
        catalog.add("acetate/ethylene", RULE, balance(of(OXYGEN, ETHYLENE), of(ACETIC_ACID)),
                run(REACTOR, "acetic_acid_from_ethylene", 100, 30).circuit(2));
        var carbonylation = balance(of(CARBON_MONOXIDE, METHANOL), of(ACETIC_ACID));
        // Without a selector, a starved oxalic acid line can divert its methanol and carbon monoxide here.
        catalog.add("acetate/carbonylation", RULE, carbonylation,
                run(REACTOR, "acetic_acid_from_methanol", 300, 30).circuit(3));
        catalog.add("acetate/monoxide", RULE, balance(of(HYDROGEN, CARBON_MONOXIDE), of(ACETIC_ACID)),
                run(REACTOR, "acetic_acid_from_monoxide", 320, 30).circuit(2));
        catalog.add("acetate/elements", RULE, balance(of(CARBON, OXYGEN, HYDROGEN), of(ACETIC_ACID)),
                run(REACTOR, "acetic_acid_from_elements", 480, 30).circuit(4));

        // Hydrolysis returns both feeds in the esterification inlet order. The base stays in the machine.
        catalog.add("acetate/methyl", RULE, balance(of(METHANOL, ACETIC_ACID), of(METHYL_ACETATE, WATER)),
                run(REACTOR, "methyl_acetate", 240, 30).circuit(1)
                        .inChamber(new OperatingWindow(360, 520, 100, 350, false)),
                run(REACTOR, "acetic_acid_from_methyl_acetate", 264, 60).circuit(2).reversed()
                        .using(SODIUM_HYDROXIDE.amount(1)).inChamber(new OperatingWindow(320, 420, 200, 500, true)));
        catalog.add("acetate/ketene", RULE, balance(of(SULFURIC_ACID, ACETIC_ACID), of(ETHENONE, DILUTED_SULFURIC)),
                run(REACTOR, "ethenone", 160, 120));
        catalog.add("acetate/anhydride", RULE, balance(of(ETHENONE, ACETIC_ACID), of(ACETIC_ANHYDRIDE)),
                run(REACTOR, "acetic_anhydride", 200, 16));
        catalog.add("acetate/acetone", RULE, balance(of(ACETIC_ACID), of(ACETONE, OXYGEN)).discard(OXYGEN, 3000),
                run(LARGE_REACTOR, "acetone_shortcut", 400, 480).circuit(24).using(QUICKLIME.amount(1)));
    }

    private static void oxidation(Builder catalog) {
        var silver = dust("silver", 1, "Ag");
        var catalyst = silver.grade(silver.id(), CATALYST, 1);
        var oxidize = balance(of(METHANOL, OXYGEN), of(FORMALDEHYDE, WATER)).discard(WATER, 1000);
        catalog.add("aldehyde/silver_catalyst", RULE, oxidize.consumeAid(catalyst.amount(1)),
                CHEMICAL_REACTIONS.run(REACTOR, "formaldehyde", 200, 120));
        catalog.add("aldehyde/silver_dust", RULE, oxidize.discard(FORMALDEHYDE, 500),
                CHEMICAL_REACTIONS.run(REACTOR, "formaldehyde_a", 300, 30).using(silver.amount(1)));

        var osmium = Species.of("gtceu:osmium_tetroxide", CATALYST, 1, "OsO4");
        var cleavage = new Equation(amounts(ACETONE.amount(1000), OXYGEN.amount(1000)),
                amounts(FORMALDEHYDE.amount(1000), ACETALDEHYDE.amount(1000)));
        catalog.add("aldehyde/acetone", HANDWRITTEN, cleavage.consumeAid(osmium.amount(1)),
                CHEMICAL_REACTIONS.run(REACTOR, "acetaldehyde", 320, 480));

        catalog.add("aromatics/terephthalic", RULE, balance(of(PHTHALIC_ACID), of(TEREPHTHALIC_ACID)),
                CHEMICAL_REACTIONS.run(REACTOR, "terephthalicacid", 800, 480)
                        .using(dust("cadmium", 1, "Cd").amount(1), SODIUM_BISULFATE.amount(1), SULFURIC_ACID.amount(1000)));
    }

    private static void peroxide(Builder catalog) {
        var anhydride = Species.of("gregtech_chemistry:phthalic_anhydride", DUST, 15, "C8H4O3");
        var quinone = Species.of("gregtech_chemistry:ethylanthraquinone", LIQUID, 1000, "C16H12O2");
        var reduced = Species.of("gregtech_chemistry:ethylanthrahydroquinone", LIQUID, 1000, "C16H14O2");
        var anthracene = Species.of("gregtech_chemistry:anthracene", LIQUID, 1000, "C14H10");
        catalog.formulate("peroxide/bath", Blending.blend(
                        "Coke gives a measured aromatic cut. Ten charges fill the reusable bath.",
                        anthracene.amount(100), Species.stream("gtceu:coke", GEM).amount(1), OXYGEN.amount(400)),
                CHEMICAL_REACTIONS.run(ARC_FURNACE, "anthracene", 400, 120));
        catalog.add("peroxide/carrier", RULE, balance(of(anhydride, ETHYLBENZENE), of(quinone, WATER)),
                CHEMICAL_REACTIONS.run(REACTOR, "ethylanthraquinone", 800, 480));
        catalog.add("peroxide/hydrogenation", RULE, balance(of(quinone, HYDROGEN), of(reduced)),
                CHEMICAL_REACTIONS.run(REACTOR, "ethylanthrahydroquinone", 200, 30)
                        .inChamber(new OperatingWindow(330, 410, 300, 600, true)));
        catalog.add("peroxide/oxidation", RULE, balance(of(reduced, OXYGEN), of(HYDROGEN_PEROXIDE, quinone)),
                CHEMICAL_REACTIONS.run(REACTOR, "hydrogen_peroxide", 600, 480).using(anthracene.amount(1000))
                        .inChamber(new OperatingWindow(300, 370, 100, 350, true)));
    }

    private static void amines(Builder catalog) {
        var mono = balance(of(AMMONIA, METHANOL), of(METHYLAMINE, WATER));
        var dimethyl = balance(of(AMMONIA, METHANOL), of(WATER, DIMETHYLAMINE));
        var chloramine = balance(of(HYPOCHLOROUS_ACID, AMMONIA), of(WATER, MONOCHLORAMINE));
        catalog.add("amine/methyl", RULE, mono, CHEMICAL_REACTIONS.run(REACTOR, "methylamine", 80, 1920).circuit(1));
        catalog.add("amine/dimethyl", RULE, dimethyl, run(REACTOR, "dimethylamine", 240, 120).circuit(2));
        catalog.add("amine/chlorination", RULE, chloramine, run(REACTOR, "monochloramine", 160, 30).circuit(1));
        var alkylate = balance(of(DIMETHYLAMINE, MONOCHLORAMINE), of(DIMETHYLHYDRAZINE, HYDROCHLORIC_ACID));
        catalog.add("amine/hydrazine", RULE, alkylate, run(REACTOR, "dimethylhydrazine_from_dimethylamine", 960, 480));
        var wash = balance(of(HYDROCHLORIC_ACID, WATER), of(DILUTED_HCL));
        catalog.add("amine/integrated", PARAMETERIZED, Equation.combine(dimethyl, chloramine, alkylate, wash)
                        .inputOrder(METHANOL, AMMONIA, HYPOCHLOROUS_ACID).discard(WATER, 2000),
                run(REACTOR, "dimethylhydrazine_from_methanol", 1040, 480));
        catalog.add("aldehyde/butyraldehyde", RULE,
                balance(of(PROPENE, HYDROGEN, CARBON_MONOXIDE), of(liquid("butyraldehyde", "C4H8O"))),
                run(REACTOR, "butraldehyde", 200, 480));
    }

    private static void nitrateEsters(Builder catalog) {
        var trinitrate = liquid("glyceryl_trinitrate", "C3H5N3O9");
        catalog.add("nitration/glycerol", RULE, balance(of(NITRATION_MIXTURE, GLYCEROL),
                        of(trinitrate, DILUTED_SULFURIC, WATER)).portion(2).discard(WATER, 1500),
                run(REACTOR, "glyceryl_trinitrate", 180, 30));
        catalog.add("nitration/acetate", RULE,
                balance(of(METHYL_ACETATE, NITRIC_ACID), of(CARBON, TETRANITROMETHANE, WATER)),
                run(REACTOR, "tetranitromethane_from_methyl_acetate", 480, 120));
        catalog.add("nitration/ketene", RULE,
                balance(of(NITRIC_ACID, ETHENONE), of(TETRANITROMETHANE, WATER, OXYGEN)).discard(OXYGEN, 4000),
                run(REACTOR, "tetranitromethane_from_ethenone", 480, 120));
    }

    private static void dimerization(Builder catalog) {
        var dimer = balance(of(NITROGEN_DIOXIDE), of(DINITROGEN_TETROXIDE));
        catalog.add("nitrogen/dimerization", RULE, dimer,
                run(REACTOR, "dinitrogen_tetroxide_from_dioxide", 640, 30).circuit(2)
                        .inChamber(new OperatingWindow(293, 340, 250, 600, true, false)),
                run(REACTOR, "nitrogen_dioxide_from_tetroxide", 120, 30).circuit(22).reversed()
                        .inChamber(new OperatingWindow(360, 510, 100, 200, false)));
        var oxidation = balance(of(OXYGEN, AMMONIA), of(DINITROGEN_TETROXIDE, WATER));
        catalog.add("nitrogen/oxidize_ammonia", RULE, oxidation,
                run(REACTOR, "dinitrogen_tetroxide_from_ammonia", 480, 30).circuit(3));
        var ammonia = balance(of(HYDROGEN, NITROGEN), of(AMMONIA));
        catalog.add("nitrogen/integrated_dimer", PARAMETERIZED, Equation.combine(ammonia.times(2), oxidation)
                        .inputOrder(OXYGEN, NITROGEN, HYDROGEN),
                run(LARGE_REACTOR, "dinitrogen_tetroxide_shortcut", 1100, 480).circuit(5));
    }
}
