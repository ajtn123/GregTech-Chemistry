// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import cc.aoii.chemistry.reaction.Species.Portion;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;

/** Integrated fuel charges share product grades with the mixer, but their feeds and recoveries differ. */
final class FuelBlends {
    private static final Species BOOSTED = feed("cetane_boosted_diesel", LIQUID);
    private static final Species DENSE = fuel("dense_hydrazine_fuel_mixture");
    private static final Species CN = fuel("rocket_fuel_cn3h7o3");
    private static final Species RP = fuel("rocket_fuel_rp_1");

    private FuelBlends() {}

    private static Species fuel(String path) {
        return Species.stream("gregtech_chemistry:" + path, LIQUID);
    }

    static void register(Builder catalog) {
        var gasoline = feed("high_octane_gasoline", LIQUID);
        refine(catalog, charge(gasoline, 1200, 7680, 6800), gasoline.amount(50000),
                CARBON.amount(44), OXYGEN.amount(12000), NITROGEN.amount(8000),
                NAPHTHA.amount(16000), REFINERY_GAS.amount(2000), TOLUENE.amount(4000), OCTANE.amount(3000));
        refine(catalog, charge(BOOSTED, 400, 1920, 4800), BOOSTED.amount(18000),
                CARBON.amount(16), HYDROGEN.amount(10000), OXYGEN.amount(5000), LIGHT_FUEL.amount(10000),
                HEAVY_FUEL.amount(2000), NITRATION_MIXTURE.amount(4000), CETANE.amount(400));
        refine(catalog, FUEL_REFINING.heated(FUEL_REFINERY, "cetane_boosted_diesel_b", 600, 1920, 3600),
                BOOSTED.amount(14000), CARBON.amount(12), HYDROGEN.amount(10000), OXYGEN.amount(5000),
                BIO_DIESEL.amount(16000), NITRATION_MIXTURE.amount(4000), CETANE.amount(400));

        var standard = feed("rocket_fuel", LIQUID);
        refine(catalog, charge(standard, 1600, 1920, 5200).circuit(1), standard.amount(36000),
                CARBON.amount(8), HYDROGEN.amount(32000), OXYGEN.amount(14000),
                NITROGEN.amount(12000), CHLORINE.amount(10000));
        var premium = fuel("rocket_fuel_h8n4c2o4");
        refine(catalog, charge(premium, 2000, 7680, 9000).circuit(2), premium.amount(12000),
                CARBON.amount(18), HYDROGEN.amount(30000), NITROGEN.amount(18000),
                OXYGEN.amount(24000), CHLORINE.amount(10000));
        refine(catalog, charge(RP, 1200, 1920, 6300).circuit(2), RP.amount(4000),
                CARBON.amount(64), feed("coal_gas", GAS).amount(80000), OXYGEN.amount(10000));
        refine(catalog, charge(DENSE, 800, 1920, 7400).circuit(3), DENSE.amount(8000),
                CARBON.amount(32), HYDROGEN.amount(12000), OXYGEN.amount(8000), NITROGEN.amount(10000),
                HYDROGEN_PEROXIDE.amount(4000));
        refine(catalog, charge(CN, 1200, 7680, 8200).circuit(4), CN.amount(4000),
                CARBON.amount(12), HYDROGEN.amount(14000), NITROGEN.amount(6000),
                NITRIC_ACID.amount(3000), HYDROGEN_PEROXIDE.amount(2000));
    }

    static void pack(Builder catalog, Keys keys) {
        var ice = Species.item("minecraft:blue_ice");
        var cryo = fuel("cryo_fuel");
        catalog.formulate("blending/cryo_fuel", blend("Blue Ice chills the mixer charge for the space program.",
                        cryo.amount(1000), ice.amount(16), BOOSTED.amount(1000), fuel("explosivehydrazine").amount(1000)),
                MIXING.run(MIXER, "cryo_fuel", 320, 7680));
        refine(catalog, charge(cryo, 6400, 30720, 11800), cryo.amount(8000),
                ice.amount(8), CARBON.amount(60), HYDROGEN.amount(42000), OXYGEN.amount(20000),
                NITROGEN.amount(8000), HEAVY_FUEL.amount(1000), LIGHT_FUEL.amount(4000));

        var enriched = NaquadahReactions.Grade.ENRICHED;
        refine(catalog, FUEL_REFINING.heated(FUEL_REFINERY, "stellar_energy_rocket_fuel", 7200, 7680, 14400),
                keys.liquid(STELLAR_ENERGY_ROCKET_FUEL).amount(40000), Species.item("minecraft:fire_charge").amount(64),
                Species.stream("gregtech_chemistry:hmxexplosive", DUST).amount(8),
                enriched.hot.grade(enriched.hot.id(), DUST, 1).amount(4),
                HYDROGEN_PEROXIDE.amount(8000), CN.amount(8000), DENSE.amount(12000), RP.amount(4000),
                NITRATION_MIXTURE.amount(4000), BENZENE.amount(4000));
        refine(catalog, FUEL_REFINING.heated(FUEL_REFINERY, "hyper_fuel_1", 400, 491520, 12400),
                keys.liquid(HYPER_FUEL_1).amount(3000), NaquadahReactions.Grade.NAQUADRIA.solution.amount(1000),
                keys.liquid(NAQUADAH_FUEL).amount(1000), keys.liquid(ENRICHED_NAQUADAH_FUEL).amount(1000),
                Species.of("gtceu:thorium", LIQUID, 144, "Th").amount(2304));
        refine(catalog, FUEL_REFINING.heated(FUEL_REFINERY, "concentration_mixing_hyper_fuel_2", 800, 536870912, 18800),
                keys.liquid(CONCENTRATION_MIXING_HYPER_FUEL_2).amount(1000),
                keys.dust(STARMETAL).amount(1), keys.dust(DRACONIUM).amount(1),
                keys.liquid(CONCENTRATION_MIXING_HYPER_FUEL_1).amount(1000),
                keys.liquid(DIMENSIONALLY_TRANSCENDENT_PROSAIC_CATALYST).amount(1000));
    }

    private static Route charge(Species fuel, int ticks, int power, int heat) {
        return FUEL_REFINING.heated(FUEL_REFINERY, fuel.path(), ticks, power, heat);
    }

    private static void refine(Builder catalog, Route route, Portion output, Portion... feeds) {
        catalog.formulate("fuel_refining/" + route.path(), blend(
                "Measured recovery of the finished fuel after integrated blending and separation.", output, feeds), route);
    }
}
