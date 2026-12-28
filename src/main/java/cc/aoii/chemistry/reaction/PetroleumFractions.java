// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.Species.Portion;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.PETROCHEMISTRY;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Product order in each tower is also the distillery circuit order. All fluid quantities are mB. */
final class PetroleumFractions {
    private final ReactionCatalog.Builder catalog;

    PetroleumFractions(ReactionCatalog.Builder catalog) {
        this.catalog = catalog;
    }

    void register() {
        primary();
        crackedGas();
        crackedFuel();
        direct();
    }

    private void primary() {
        tower(OIL, 50, 20, 96, 0,
                SOUR_HEAVY.amount(15), SOUR_LIGHT.amount(50), SOUR_NAPHTHA.amount(20), SOUR_GAS.amount(60));
        tower(LIGHT_OIL, 150, 20, 96, 0,
                SOUR_HEAVY.amount(10), SOUR_LIGHT.amount(20), SOUR_NAPHTHA.amount(30), SOUR_GAS.amount(240));
        tower(HEAVY_OIL, 100, 20, 288, 0,
                SOUR_HEAVY.amount(250), SOUR_LIGHT.amount(45), SOUR_NAPHTHA.amount(15), SOUR_GAS.amount(60));
        tower(RAW_OIL, 100, 20, 96, 0,
                SOUR_HEAVY.amount(10), SOUR_LIGHT.amount(50), SOUR_NAPHTHA.amount(150), SOUR_GAS.amount(60));
        tower(REFINERY_GAS, 1000, 240, 120, 0,
                BUTANE.amount(60), PROPANE.amount(70), ETHANE.amount(100), METHANE.amount(750), HELIUM.amount(20));
    }

    private void crackedGas() {
        tower(feed("hydro_cracked_ethane", GAS), 1000, 120, 120, 0,
                METHANE.amount(2000), HYDROGEN.amount(2000));
        tower(feed("steam_cracked_ethane", GAS), 1000, 120, 120, 4,
                ETHYLENE.amount(250), METHANE.amount(1250));
        tower(feed("hydro_cracked_ethylene", GAS), 1000, 120, 120, 0,
                ETHANE.amount(1000));
        tower(feed("steam_cracked_ethylene", GAS), 1000, 120, 120, 1,
                METHANE.amount(1000));
        tower(feed("hydro_cracked_propene", GAS), 1000, 120, 120, 0,
                PROPANE.amount(500), ETHYLENE.amount(500), METHANE.amount(500));
        tower(feed("steam_cracked_propene", GAS), 1000, 120, 120, 2,
                ETHYLENE.amount(1000), METHANE.amount(500));
        tower(feed("hydro_cracked_propane", GAS), 1000, 120, 120, 0,
                ETHANE.amount(1000), METHANE.amount(1000));
        tower(feed("steam_cracked_propane", GAS), 1000, 120, 120, 4,
                ETHYLENE.amount(750), METHANE.amount(1250));
        tower(feed("hydro_cracked_butane", GAS), 1000, 120, 120, 0,
                PROPANE.amount(750), ETHANE.amount(750), METHANE.amount(500));
        tower(feed("steam_cracked_butane", GAS), 1000, 120, 120, 4,
                PROPANE.amount(125), ETHANE.amount(750), ETHYLENE.amount(750), METHANE.amount(500));
        tower(feed("hydro_cracked_butene", GAS), 750, 120, 120, 0,
                BUTANE.amount(500), PROPENE.amount(250), ETHANE.amount(250), ETHYLENE.amount(250),
                METHANE.amount(250));
        tower(feed("steam_cracked_butene", GAS), 1000, 120, 120, 4,
                PROPENE.amount(250), ETHYLENE.amount(1500), METHANE.amount(250));
        tower(feed("hydro_cracked_butadiene", GAS), 1000, 120, 120, 0,
                BUTENE.amount(750), ETHYLENE.amount(500));
        tower(feed("steam_cracked_butadiene", GAS), 1000, 120, 120, 2,
                PROPENE.amount(125), ETHYLENE.amount(250), METHANE.amount(1125));
    }

    private void crackedFuel() {
        tower(feed("lightly_hydro_cracked_heavy_fuel", LIQUID), 1000, 120, 120, 0,
                LIGHT_FUEL.amount(600), NAPHTHA.amount(100), BUTANE.amount(100), PROPANE.amount(100),
                ETHANE.amount(75), METHANE.amount(75));
        tower(feed("severely_hydro_cracked_heavy_fuel", LIQUID), 1000, 120, 120, 0,
                LIGHT_FUEL.amount(200), NAPHTHA.amount(250), BUTANE.amount(300), PROPANE.amount(300),
                ETHANE.amount(175), METHANE.amount(175));
        tower(feed("lightly_steam_cracked_heavy_fuel", LIQUID), 1000, 120, 120, 9,
                LIGHT_FUEL.amount(300), NAPHTHA.amount(50), TOLUENE.amount(25), BENZENE.amount(125),
                BUTENE.amount(25), BUTADIENE.amount(15), PROPANE.amount(3), PROPENE.amount(30), ETHANE.amount(5),
                ETHYLENE.amount(50), METHANE.amount(50));
        tower(feed("severely_steam_cracked_heavy_fuel", LIQUID), 1000, 120, 120, 3,
                LIGHT_FUEL.amount(100), NAPHTHA.amount(125), TOLUENE.amount(80), BENZENE.amount(400),
                BUTENE.amount(80), BUTADIENE.amount(50), PROPANE.amount(10), PROPENE.amount(100), ETHANE.amount(15),
                ETHYLENE.amount(150), METHANE.amount(150));
        tower(feed("lightly_hydro_cracked_light_fuel", LIQUID), 1000, 120, 120, 0,
                NAPHTHA.amount(800), OCTANE.amount(100), BUTANE.amount(150), PROPANE.amount(200), ETHANE.amount(125),
                METHANE.amount(125));
        tower(feed("severely_hydro_cracked_light_fuel", LIQUID), 1000, 120, 120, 0,
                NAPHTHA.amount(200), OCTANE.amount(20), BUTANE.amount(125), PROPANE.amount(125), ETHANE.amount(1500),
                METHANE.amount(1500));
        tower(feed("lightly_steam_cracked_light_fuel", LIQUID), 1000, 120, 120, 9,
                HEAVY_FUEL.amount(150), NAPHTHA.amount(400), TOLUENE.amount(40), BENZENE.amount(200),
                BUTENE.amount(75), BUTADIENE.amount(60), PROPANE.amount(20), PROPENE.amount(150), ETHANE.amount(10),
                ETHYLENE.amount(50), METHANE.amount(50));
        tower(feed("severely_steam_cracked_light_fuel", LIQUID), 1000, 120, 120, 3,
                HEAVY_FUEL.amount(50), NAPHTHA.amount(100), TOLUENE.amount(30), BENZENE.amount(150),
                BUTENE.amount(65), BUTADIENE.amount(50), PROPANE.amount(50), PROPENE.amount(250), ETHANE.amount(50),
                ETHYLENE.amount(250), METHANE.amount(250));
        tower(feed("lightly_hydro_cracked_naphtha", LIQUID), 1000, 120, 120, 0,
                BUTANE.amount(800), PROPANE.amount(300), ETHANE.amount(250), METHANE.amount(250));
        tower(feed("severely_hydro_cracked_naphtha", LIQUID), 1000, 120, 120, 0,
                BUTANE.amount(125), PROPANE.amount(125), ETHANE.amount(1500), METHANE.amount(1500));
        tower(feed("lightly_steam_cracked_naphtha", LIQUID), 1000, 120, 120, 9,
                HEAVY_FUEL.amount(75), LIGHT_FUEL.amount(150), TOLUENE.amount(40), BENZENE.amount(150),
                BUTENE.amount(80), BUTADIENE.amount(150), PROPANE.amount(15), PROPENE.amount(200), ETHANE.amount(35),
                ETHYLENE.amount(200), METHANE.amount(200));
        tower(feed("severely_steam_cracked_naphtha", LIQUID), 1000, 120, 120, 3,
                HEAVY_FUEL.amount(25), LIGHT_FUEL.amount(50), TOLUENE.amount(20), BENZENE.amount(100),
                BUTENE.amount(50), BUTADIENE.amount(50), PROPANE.amount(15), PROPENE.amount(300), ETHANE.amount(65),
                ETHYLENE.amount(500), METHANE.amount(500));
        tower(feed("lightly_hydro_cracked_gas", GAS), 1000, 120, 120, 0,
                METHANE.amount(1400), HYDROGEN.amount(1340), HELIUM.amount(20));
        tower(feed("severely_hydro_cracked_gas", GAS), 1000, 120, 120, 0,
                METHANE.amount(1400), HYDROGEN.amount(4340), HELIUM.amount(20));
        tower(feed("lightly_steam_cracked_gas", GAS), 1000, 120, 120, 9,
                PROPENE.amount(45), ETHANE.amount(8), ETHYLENE.amount(85), METHANE.amount(1026), HELIUM.amount(20));
        tower(feed("severely_steam_cracked_gas", GAS), 1000, 120, 120, 9,
                PROPENE.amount(8), ETHANE.amount(45), ETHYLENE.amount(92), METHANE.amount(1018), HELIUM.amount(20));
    }

    private void direct() {
        still(TOLUENE.amount(30), LIGHT_FUEL.amount(30), 1, 160);
        still(HEAVY_FUEL.amount(10), TOLUENE.amount(4), 1, 16);
        still(HEAVY_FUEL.amount(10), BENZENE.amount(4), 2, 16);
        still(HEAVY_FUEL.amount(20), PHENOL.amount(5), 3, 32);
        plant(3, HEAVY_OIL, STEAM,
                TOLUENE.amount(240), BENZENE.amount(1200), OCTANE.amount(20), BUTANE.amount(60), BUTENE.amount(240),
                BUTADIENE.amount(150), PROPANE.amount(30), PROPENE.amount(300), ETHANE.amount(45),
                ETHYLENE.amount(450), METHANE.amount(450), HELIUM.amount(10));
        plant(4, LIGHT_OIL, STEAM,
                TOLUENE.amount(20), BENZENE.amount(100), OCTANE.amount(20), BUTANE.amount(120), BUTENE.amount(80),
                BUTADIENE.amount(80), PROPANE.amount(140), PROPENE.amount(90), ETHANE.amount(200),
                ETHYLENE.amount(250), METHANE.amount(2000), HELIUM.amount(40));
        plant(1, OIL, STEAM,
                TOLUENE.amount(60), BENZENE.amount(180), OCTANE.amount(60), BUTANE.amount(80), BUTENE.amount(100),
                BUTADIENE.amount(90), PROPANE.amount(80), PROPENE.amount(400), ETHANE.amount(80),
                ETHYLENE.amount(400), METHANE.amount(400), HELIUM.amount(20));
        plant(2, RAW_OIL, STEAM,
                TOLUENE.amount(40), BENZENE.amount(200), OCTANE.amount(30), BUTANE.amount(70), BUTENE.amount(100),
                BUTADIENE.amount(100), PROPANE.amount(30), PROPENE.amount(600), ETHANE.amount(130),
                ETHYLENE.amount(1000), METHANE.amount(1000), HELIUM.amount(10));
        plant(1, OIL, HYDROGEN,
                METHANE.amount(250), BUTANE.amount(800), PROPANE.amount(300), ETHANE.amount(250), HELIUM.amount(20),
                CYCLOHEXANE.amount(140), BENZENE.amount(40), OCTANE.amount(60), CETANE.amount(30));
        plant(2, RAW_OIL, HYDROGEN,
                METHANE.amount(150), BUTANE.amount(850), PROPANE.amount(350), ETHANE.amount(150), HELIUM.amount(70),
                CYCLOHEXANE.amount(240), BENZENE.amount(140), OCTANE.amount(120), CETANE.amount(60));
        plant(3, HEAVY_OIL, HYDROGEN,
                METHANE.amount(180), BUTANE.amount(800), PROPANE.amount(300), ETHANE.amount(200), HELIUM.amount(50),
                CYCLOHEXANE.amount(200), BENZENE.amount(120), OCTANE.amount(90), CETANE.amount(45));
        plant(4, LIGHT_OIL, HYDROGEN,
                METHANE.amount(500), BUTANE.amount(200), PROPANE.amount(600), ETHANE.amount(400), HELIUM.amount(10),
                CYCLOHEXANE.amount(30), BENZENE.amount(6), OCTANE.amount(30), CETANE.amount(15));
    }

    /** Zero excludes carbon. A positive denominator recovers one dust with probability 1/n. */
    private void tower(Species feed, int volume, int ticks, int euPerTick, int carbonDenominator, Portion... cuts) {
        var outputs = amounts(cuts);
        if (carbonDenominator == 1) outputs.put(CARBON, 1);
        var rolls = carbonDenominator > 1 ? List.of(Recovery.fraction(CARBON, 1, 1, carbonDenominator))
                : List.<Recovery.Roll>of();
        catalog.recover("fractionation/" + feed.path(), new Recovery(Map.of(feed, volume), outputs, rolls,
                        "Each feed grade has a fixed set of ordered fractions and a carbon yield.", Map.of()),
                BASE.run(DISTILLATION, "distill_" + feed.path(), ticks, euPerTick));
    }

    private void still(Portion feed, Portion cut, int circuit, int ticks) {
        String path = feed.species().path() + "_to_" + cut.species().path();
        catalog.recover("distillery/" + path, Recovery.of("A single cut drawn directly from the feedstock.",
                        amounts(feed), amounts(cut)), BASE.run(DISTILLERY, "distill_" + path, ticks, 24).circuit(circuit));
    }

    private void plant(int grade, Species oil, Species reagent, Portion... products) {
        boolean steam = reagent == STEAM;
        String path = (steam ? "petrochemical_plant_" : "hydro") + grade;
        catalog.recover("petrochemistry/" + oil.path() + "/" + reagent.path(), Recovery.of(
                        "Direct refining has a separate product split for each oil and reagent.",
                        amounts(oil.amount(1000), reagent.amount(1000)), amounts(products)),
                PETROCHEMISTRY.run(PETROCHEMICAL_PLANT, path, steam ? 200 : 600, 1920));
    }
}
