// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MembraneFeedstocks.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.id;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class MembraneProcessingTest {
    private static Batch shared(Route route) {
        var plan = CATALOG.find(route.equipment(), route.path());
        assertEquals(route, plan.route());
        assertEquals(plan, PackFixture.CATALOG.find(route.equipment(), route.path()));
        return plan.batch();
    }

    private static Batch pack(Route route) {
        assertNull(CATALOG.find(route.equipment(), route.path()));
        var plan = PackFixture.CATALOG.find(route.equipment(), route.path());
        assertEquals(route, plan.route());
        return plan.batch();
    }

    @Test
    void hydrogelUsesBothWaterCutsAndReturnsDioxaneForTheSecondCharge() {
        var magnesium = MAGNESIUM.grade(MAGNESIUM.id(), CATALYST, 1);
        var solvent = shared(CHEMICAL_REACTIONS.run(REACTOR, "dioxane_14", 200, 480));
        assertEquals(Map.of(ETHYLENE_GLYCOL, 2000, magnesium, 1), solvent.inputs());
        assertEquals(Map.of(WATER, 1000, magnesium, 1), solvent.losses());
        shared(CHEMICAL_REACTIONS.run(REACTOR, "peroxyacetic_acid", 600, 120));
        shared(POLYMERIZATION.run(POLYMERIZER, "polypyrrole", 400, 7680));
        var hydrogel = shared(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "bpdc_ni_ppy_hydrogel", 600, 7680));
        assertEquals(1000, hydrogel.inputs().get(DIOXANE));
        assertEquals(1000, hydrogel.outputs().get(DIOXANE));

        var line = new ProductionLine().run(1, REACTOR, "dioxane_14").run(1, REACTOR, "peroxyacetic_acid")
                .run(1, POLYMERIZER, "polypyrrole").run(2, LARGE_REACTOR, "bpdc_ni_ppy_hydrogel");
        assertFalse(line.startup.containsKey(WATER));
        assertFalse(line.net.containsKey(WATER));
        assertFalse(line.startup.containsKey(DIOXANE));
        assertEquals(1000, line.net.get(DIOXANE));
        assertEquals(2000, line.net.get(ACETIC_ACID));
        assertEquals(8, line.net.get(stream("bpdc_ni_ppy_hydrogel", DUST)));
        assertEquals(1000, new ProductionLine().run(2, LARGE_REACTOR, "bpdc_ni_ppy_hydrogel").startup.get(DIOXANE));
    }

    @Test
    void hydrationFeedsTwoHeaterAndBlacklightCharges() {
        shared(CHEMICAL_REACTIONS.run(REACTOR, "acrylamide", 200, 480));
        shared(HEATING.run(FLUID_HEATER, "acrylamide_monomer", 100, 120));
        shared(POLYMERIZATION.run(POLYMERIZER, "polyacrylamide", 300, 1920)
                .using(Species.item("gtceu:blacklight").amount(1)));
        var line = new ProductionLine().run(1, REACTOR, "acrylamide").run(2, FLUID_HEATER, "acrylamide_monomer")
                .run(2, POLYMERIZER, "polyacrylamide");
        assertEquals(Map.of(organic("acrylonitrile", "C3H3N"), -1000, WATER, -1000,
                stream("polyacrylamide", DUST), 2), line.net);
        assertEquals(1000, line.ticks);
        assertEquals(1272000, line.eu);
    }

    @Test
    void thePairedCellAndTheReactorSupplyBothHydroquinoneBranches() {
        assertEquals(1000, CATALOG.electrode("hydroquinone").outputs().get(HYDROQUINONE));
        assertEquals(1000, CATALOG.find(LARGE_REACTOR, "hydroquinone").batch().outputs().get(HYDROQUINONE));
        shared(CHEMICAL_REACTIONS.run(REACTOR, "hydroquinone_diacetate", 240, 1920));
        shared(CHEMICAL_REACTIONS.run(REACTOR, "sulfonated_hydroquinone", 200, 1920));
        var peek = shared(POLYMERIZATION.run(POLYMERIZER, "sodium_fluoride_dust", 250, 122880).inCleanroom());
        assertEquals(List.of(salt("sodium_fluoride", 2, "NaF"), stream("sulfonated_polyether_ether_ketone", LIQUID),
                CARBON_DIOXIDE), List.copyOf(peek.outputs().keySet()));
        assertEquals(List.of(1, 2592, 1000), List.copyOf(peek.outputs().values()));
        assertFalse(CATALOG.find(REACTOR, "sodium_fluoride_dust").route().conditions().cleanroom());

        shared(POLYMERIZATION.run(POLYMERIZER, "polysulfone_dust", 400, 7680));
        String blend = "polysulfone_polyvinylpyrrolidone_blend";
        shared(MIXING.run(MIXER, blend, 240, 491520));
        var line = new ProductionLine().run(1, REACTOR, "hydroquinone_diacetate")
                .run(1, REACTOR, "sulfonated_hydroquinone").run(1, POLYMERIZER, "sodium_fluoride_dust")
                .run(1, POLYMERIZER, "polysulfone_dust").run(2, MIXER, blend);
        assertEquals(2000, line.startup.get(ACETIC_ACID));
        assertFalse(line.net.containsKey(ACETIC_ACID));
        assertFalse(line.net.containsKey(SULFONATED));
        assertEquals(-2000, line.net.get(HYDROQUINONE));
        assertEquals(-288, line.net.get(stream("polyvinylpyrrolidone", LIQUID)));
        assertEquals(6, line.net.get(stream(blend, DUST)));
    }

    @Test
    void methylAcrylateKeepsItsLegacyIdAndSpendsTheTitaniumAdditive() {
        shared(CHEMICAL_REACTIONS.run(REACTOR, "ethyl_acrylate2", 600, 120));
        shared(POLYMERIZATION.run(POLYMERIZER, "polyacrylic_acid_dust", 200, 300));
        var line = new ProductionLine().run(4, REACTOR, "ethyl_acrylate2").run(1, POLYMERIZER, "polyacrylic_acid_dust");
        assertFalse(line.net.containsKey(METHYL_ACRYLATE));
        assertEquals(-100, line.net.get(TITANIUM_TETRACHLORIDE));
        assertEquals(4000, line.net.get(DILUTED_SULFURIC));
        assertEquals(4000, line.net.get(METHYL_ACETATE));
        assertEquals(16, line.net.get(stream("polyacrylic_acid", DUST)));
    }

    @Test
    void fluorinatedGradesKeepTheirSelectorsPartialGasDoseAndFurnaceCuts() {
        shared(CHEMICAL_REACTIONS.run(REACTOR, "z_difluoroethylene", 200, 480).circuit(5));
        shared(POLYMERIZATION.run(POLYMERIZER, "polyvinylidene_fluoride_dust", 160, 30).circuit(1));
        var gas = new ProductionLine().run(1, REACTOR, "z_difluoroethylene")
                .run(5, POLYMERIZER, "polyvinylidene_fluoride_dust");
        assertEquals(GAS, DIFLUOROETHYLENE.form());
        assertEquals(40, gas.net.get(DIFLUOROETHYLENE));
        assertEquals(2000, gas.net.get(HYDROFLUORIC_ACID));
        assertEquals(10, gas.net.get(stream("polyvinylidene_fluoride", DUST)));

        String furnace = "hydrofluoric_acidperfluorooctanesulfonic_acid";
        String polymer = "perfluorosulfonic_acid_polytetrafluoroethylene_copolymer";
        shared(ROASTING.heated(REACTION_FURNACE, furnace, 1200, 3600, 6000));
        shared(POLYMERIZATION.run(POLYMERIZER, polymer + "_dust", 1200, 72000));
        var line = new ProductionLine().run(4, REACTION_FURNACE, furnace).run(1, POLYMERIZER, polymer + "_dust");
        assertFalse(line.net.containsKey(stream("perfluorooctanesulfonic_acid", LIQUID)));
        assertEquals(-144000, line.net.get(FLUORINE));
        assertEquals(288000, line.net.get(HYDROFLUORIC_ACID));
        assertEquals(4000, line.net.get(HYDROCHLORIC_ACID));
        assertEquals(10, line.net.get(stream(polymer, DUST)));
    }

    @Test
    void saltRoutesDeclareUnrecoveredHydrogenAndSpentWashWater() {
        var citrate = shared(CHEMICAL_REACTIONS.run(REACTOR, "sodium_citrate", 160, 480));
        assertEquals(Map.of(SODIUM, 3, reagent("citric_acid", "C6H8O7"), 1000), citrate.inputs());
        assertEquals(Map.of(salt("sodium_citrate", 3, "Na3C6H5O7"), 3, HYDROGEN, 1000), citrate.outputs());
        assertEquals(Map.of(HYDROGEN, 2000), citrate.losses());
        var phosphate = shared(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "hexadecyl_phosphate", 240, 1920));
        assertEquals(Map.of(compoundDust("hexadecyl_bromide", 1, "C16H33Br"), 1,
                PHOSPHORIC_ACID, 1000, WATER, 1000), phosphate.inputs());
        assertEquals(Map.of(compoundDust("hexadecyl_phosphate", 2, "C16H33O4P"), 2,
                reagent("hydrobromic_acid", "HBr"), 1000), phosphate.outputs());
        assertEquals(Map.of(HYDROGEN, 2000, WATER, 1000), phosphate.losses());
    }

    @Test
    void bathsAndElectrolytesKeepTheirSeparateSolventAndSaltYields() {
        var solvent = shared(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "dimethylformamide", 240, 480));
        assertEquals(Map.of(stream("dimethylformamide", LIQUID), 3000, WATER, 1000), solvent.outputs());
        String electrolyte = "tetraethylammonium_hexafluorophosphate";
        var salt = shared(CHEMICAL_REACTIONS.run(LARGE_REACTOR, electrolyte, 400, 1920));
        assertEquals(Map.of(PHOSPHORUS, 1, METHANOL, 4000, AMMONIA, 1000, FLUORINE, 6000), salt.inputs());
        assertEquals(Map.of(stream(electrolyte, DUST), 10, HYDROGEN, 2000), salt.outputs());
    }

    @Test
    void fourPackMixerChargesContainOneGoldAndFourSilverEquivalents() {
        String premix = "tetrachloroauric_acid_silver_nitrate_premix_solution";
        assertNull(Reactions.standalone().find(MIXER, premix));
        var mix = assertInstanceOf(Equation.class, pack(MIXING.run(MIXER, premix, 200, 30)));
        assertEquals(List.of("silver_nitrate_solution", "chloroauric_acid"),
                mix.inputs().keySet().stream().map(Species::path).toList());
        assertEquals(List.of(1000, 1000), List.copyOf(mix.inputs().values()));
        assertEquals(List.of(1000, 4000), mix.inputs().keySet().stream().map(Species::units).toList());
        var batch = mix.outputs().keySet().iterator().next();
        assertEquals(premix, batch.path());
        assertEquals(8000, batch.units());
        assertEquals(Map.of("Au", 1, "Ag", 4, "Cl", 4, "N", 4, "H", 9, "O", 16), batch.atoms());
        assertEquals(Map.of(batch, 8000), mix.times(4).outputs());
    }

    @Test
    void onlyThePackConsumesExternalProteinsAndSuppliesCryolite() {
        var roast = shared(ROASTING.heated(REACTION_FURNACE, "polyvinyl_alcohol_dust", 200, 1830, 2000)
                .using(SolutionReactions.CAUSTIC.amount(1000)));
        assertEquals(Map.of(PolymerReactions.PVAC, 1000), roast.inputs());
        var support = pack(MIXING.run(MIXER, "metallochaperone_biomaterial", 600, 30720));
        assertEquals(Map.of(Species.stream(id(METALLOCHAPERONE_PROTEIN), DUST), 2,
                Species.stream(id(OSMOTIC_PUMP_PROTEIN), DUST), 1,
                Species.stream(id(TRITIUM_NANONET_LAYER), DUST), 1, stream("polyvinyl_alcohol", DUST), 2), support.inputs());
        assertEquals(Map.of(stream("metallochaperone_biomaterial", DUST), 6), support.outputs());
        assertEquals(2, roast.outputs().get(stream("polyvinyl_alcohol", DUST)));

        var cryolite = pack(CHEMICAL_REACTIONS.run(LARGE_REACTOR, "cryolite", 240, 480));
        assertInstanceOf(Equation.class, cryolite);
        assertEquals(Map.of(SODIUM, 3, ALUMINIUM, 1, FLUORINE, 6000), cryolite.inputs());
        assertEquals(Map.of(Species.of(id(CRYOLITE), DUST, 10, "Na3AlF6"), 10), cryolite.outputs());
        assertTrue(CATALOG.electrode("emerald_plating").requiresPack());
    }
}
