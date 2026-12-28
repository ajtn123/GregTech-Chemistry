// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.DESULFURIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.STEAM_CRACKING;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Feed grades and equipment choices. The distribution of the resulting cuts lives in PetroleumFractions. */
final class PetroleumReactions {
    private PetroleumReactions() {}

    private record Cracking(String prefix, Species reagent, int circuit, int reagentVolume,
                            int ticks, int euPerTick, int reactorTicks) {
        Species product(Species feedstock) {
            String suffix = feedstock == REFINERY_GAS ? "gas" : feedstock.path();
            return feed(prefix + "_cracked_" + suffix, feedstock.form());
        }

        void register(ReactionCatalog.Builder catalog, Species feedstock) {
            var product = product(feedstock);
            String id = prefix + "_crack_" + feedstock.path();
            catalog.recover("cracking/" + id, Recovery.of("The cracker retains the full mixed stream.",
                            amounts(feedstock.amount(1000), reagent.amount(reagentVolume)), Map.of(product, 1000)),
                    BASE.run(CRACKER, id, ticks, euPerTick).circuit(circuit));
            int volume = reagent == HYDROGEN ? 500 : 1000;
            int recovered = volume / 2;
            catalog.recover("cracking/reactor/" + id, new Recovery(
                            amounts(feedstock.amount(volume), reagent.amount(reagentVolume * volume / 1000)),
                            Map.of(product, recovered), List.of(), "The basic reactor recovers half the cracked stream.",
                            Map.of(product, volume - recovered)),
                    BASE.run(REACTOR, id, reactorTicks, 30).circuit(circuit).inSteel());
        }
    }

    static void register(ReactionCatalog.Builder catalog) {
        treatment(catalog, SOUR_HEAVY, HEAVY_FUEL, 4000, 12000, "heavy_fuel");
        treatment(catalog, SOUR_LIGHT, LIGHT_FUEL, 6000, 12000, "light_fuel");
        treatment(catalog, SOUR_NAPHTHA, NAPHTHA, 6000, 12000, "naphtha");
        treatment(catalog, SOUR_GAS, REFINERY_GAS, 8000, 16000, "gas");
        treatment(catalog, NATURAL_GAS, REFINERY_GAS, 16000, 16000, "natural_gas");

        var hydro = new Cracking("hydro", HYDROGEN, 2, 4000, 120, 180, 60);
        var steam = new Cracking("steam", STEAM, 2, 1000, 120, 360, 240);
        for (var feed : List.of(ETHANE, ETHYLENE, PROPENE, PROPANE, BUTANE, BUTENE, BUTADIENE)) {
            hydro.register(catalog, feed);
            steam.register(catalog, feed);
        }
        var lightHydro = new Cracking("lightly_hydro", HYDROGEN, 1, 2000, 80, 120, 80);
        var heavyHydro = new Cracking("severely_hydro", HYDROGEN, 2, 6000, 160, 240, 160);
        var lightSteam = new Cracking("lightly_steam", STEAM, 1, 1000, 80, 240, 160);
        var heavySteam = new Cracking("severely_steam", STEAM, 3, 1000, 160, 480, 240);
        for (var feed : List.of(HEAVY_FUEL, LIGHT_FUEL, NAPHTHA, REFINERY_GAS)) {
            lightHydro.register(catalog, feed);
            heavyHydro.register(catalog, feed);
            lightSteam.register(catalog, feed);
            heavySteam.register(catalog, feed);
            // Core and standalone Chemistry both adjust these two outlets as the cracker warms up.
            catalog.recover("cracking/plant/" + feed.path(), Recovery.of(
                            "Cold start. Temperature and completed batches determine the two actual outlet volumes.",
                            Map.of(feed, 1000), amounts(heavySteam.product(feed).amount(200), lightSteam.product(feed).amount(200))),
                    STEAM_CRACKING.run(STEAM_CRACKER, "steam_crack_" + feed.path(), 200, 30));
        }
        new PetroleumFractions(catalog).register();
    }

    private static void treatment(ReactionCatalog.Builder catalog, Species source, Species product,
                                  int feedVolume, int plantVolume, String path) {
        boolean natural = source == NATURAL_GAS;
        String id = "desulfurize_" + (natural ? path : product.path());
        var route = natural ? BASE.run(REACTOR, id, 160, 30) : CHEMICAL_REACTIONS.run(REACTOR, id, 400, 7);
        int hydrogen = natural ? 2000 : 1000;
        int lost = natural ? 0 : 20;
        catalog.recover("sulfur/hydrogen/" + path,
                new Recovery(amounts(source.amount(feedVolume), HYDROGEN.amount(hydrogen)),
                        amounts(HYDROGEN_SULFIDE.amount(hydrogen / 2 - lost), product.amount(feedVolume)),
                        List.of(), natural ? "Natural gas treatment recovers the entire sulfide fraction."
                                : "The low-voltage scrubber captures 96% of the sulfide fraction.",
                        natural ? Map.of() : Map.of(HYDROGEN_SULFIDE, lost)),
                route.inChamber(new OperatingWindow(480, 680, 300, 600, true)).inSteel());
        catalog.recover("sulfur/direct/" + path,
                Recovery.of("The dedicated plant separates elemental sulfur without a hydrogen stream.",
                        Map.of(source, plantVolume), amounts(SULFUR.amount(1), product.amount(plantVolume))),
                DESULFURIZATION.run(DESULFURIZER, path, 120, 30));
    }
}
