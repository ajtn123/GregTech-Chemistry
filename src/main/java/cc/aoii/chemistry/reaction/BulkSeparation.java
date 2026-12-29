// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CENTRIFUGE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Recovery.fraction;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Low-cost bulk recovery. Each solid roll is independent, including the exact ninths in stone. */
final class BulkSeparation {
    static final Species PLANT_BALL = Species.item("gtceu:plant_ball");
    static final Species QUARTZITE = dust("quartzite", 1, "SiO2");
    private static final Species SAND = minecraft("sand");
    private static final Species ASH = feed("ash", DUST);
    private static final Species IRON_OXIDE = dust("hematite", 5, "Fe2O3");
    private static final Species GOLD = dust("gold", 1, "Au");

    private final ReactionCatalog.Builder catalog;

    BulkSeparation(ReactionCatalog.Builder catalog) {
        this.catalog = catalog;
    }

    void register() {
        gases();
        soils();
        rock();
        recycling();
        catalog.select(IsotopeSelection.LIGHT_HYDROGEN, 160, 20);
        catalog.select(IsotopeSelection.HEAVY_HYDROGEN, 160, 80);
        catalog.select(IsotopeSelection.LIGHT_HELIUM, 160, 80);
        catalog.select(IsotopeSelection.URANIUM, 800, 320);
        catalog.select(IsotopeSelection.PLUTONIUM, 1600, 320);
    }

    private void recover(String path, int ticks, int power, String note, Species.Portion charge,
                         Map<Species, Integer> products, Recovery.Roll... rolls) {
        catalog.recover("bulk/" + path, Recovery.of(note, amounts(charge), products, rolls),
                run(CENTRIFUGE, path, ticks, power));
    }

    private void gases() {
        var lpg = feed("lpg", LIQUID);
        recover("refinery_gas_separation", 200, 5, "Split the refinery stream into methane and LPG.",
                REFINERY_GAS.amount(8000), amounts(METHANE.amount(4000), lpg.amount(4000)));
        recover("butane_separation", 20, 5, "The LPG grade has a measured yield from butane.",
                BUTANE.amount(320), amounts(lpg.amount(370)));
        recover("propane_separation", 20, 5, "The LPG grade has a measured yield from propane.",
                PROPANE.amount(320), amounts(lpg.amount(290)));
        atmosphere("air", 7, NITROGEN, OXYGEN);
        atmosphere("nether_air", 120, CARBON_MONOXIDE, SULFUR_DIOXIDE);
        atmosphere("ender_air", 480, NITROGEN_DIOXIDE, Fractionation.isotope("deuterium", "H-2"));
    }

    private void atmosphere(String name, int power, Species major, Species minor) {
        recover(name + "_separation", 1600, power, "Bulk air recovery leaves trace gases to the cryogenic tower.",
                feed(name, GAS).amount(10000), amounts(major.amount(3900), minor.amount(1000)));
    }

    private void soils() {
        var clay = roll(feed("clay", DUST), 1, 550);
        var note = "Separate organic matter, sand and clay from a block of soil.";
        recover("dirt_separation", 250, 30, note, minecraft("dirt").amount(1), Map.of(),
                roll(PLANT_BALL, 1, 1400), roll(SAND, 1, 6000), clay);
        recover("grass_block_separation", 250, 30, note, minecraft("grass_block").amount(1), Map.of(),
                roll(PLANT_BALL, 1, 3500), roll(SAND, 1, 5500), clay);
        recover("mycelium_separation", 650, 30, note, minecraft("mycelium").amount(1), Map.of(),
                roll(minecraft("red_mushroom"), 1, 2800), roll(minecraft("brown_mushroom"), 1, 2800),
                roll(SAND, 1, 6200), clay);
        recover("red_sand_separation", 50, 30, "Recover sand and its mineral inclusions.",
                minecraft("red_sand").amount(1), Map.of(), roll(dust("iron", 1, "Fe"), 1, 5000),
                roll(dust("diamond", 1, "C64"), 1, 35), roll(SAND, 1, 8500));
        recover("soul_sand_separation", 200, 80, "Separate the oil and solid fractions in soul sand.",
                minecraft("soul_sand").amount(1), amounts(OIL.amount(80)), roll(SAND, 1, 9250),
                roll(dust("saltpeter", 5, "KNO3"), 1, 2250), roll(feed("coal", DUST), 1, 225));
        for (var grade : List.of(ORE, DUST)) {
            String path = grade == ORE ? "oilsands_ore_separation" : "oilsands_dust_separation";
            recover(path, 200, 30, "Oil sands retain the same oil per ore or dust.",
                    feed("oilsands", grade).amount(1), amounts(HEAVY_OIL.amount(2000)), roll(SAND, 1, 7500));
        }
        recover("muddy_mangrove_roots", 20, 1, "Wash the mud from one root block.",
                minecraft("muddy_mangrove_roots").amount(1), amounts(minecraft("mangrove_roots").amount(1),
                        minecraft("mud").amount(1)));
    }

    private void rock() {
        var mixture = feed("metal_mixture", DUST);
        recover("stone_dust_separation", 480, 120, "Stone contains six independently recoverable fractions.",
                feed("stone", DUST).amount(1), Map.of(), roll(QUARTZITE, 1, 2500),
                roll(feed("potassium_feldspar", DUST), 1, 2500), fraction(feed("marble", DUST), 1, 2, 9),
                fraction(feed("biotite", DUST), 1, 1, 9), roll(mixture, 1, 925), roll(feed("sodalite", DUST), 1, 650));
        recover("metal_mixture_separation", 1000, 900, "The metal concentrate contains several mineral grades.",
                mixture.amount(1), Map.of(), roll(IRON_OXIDE, 1, 2500), roll(feed("bauxite", DUST), 1, 2500),
                fraction(dust("pyrolusite", 3, "MnO2"), 1, 2, 9), fraction(dust("barite", 6, "BaSO4"), 1, 1, 9),
                roll(dust("chromite", 7, "FeCr2O4"), 1, 855), roll(ILMENITE, 1, 575));
        recover("quartz_sand_separation", 60, 30, "A quartz sand batch may include Certus quartz.",
                feed("quartz_sand", DUST).amount(2), amounts(QUARTZITE.amount(1)),
                roll(dust("certus_quartz", 1, "SiO2"), 1, 2500));
        recover("endstone_separation", 320, 20, "Helium and heavy traces occur in crushed end stone.",
                feed("endstone", DUST).amount(1), amounts(HELIUM.amount(120)), roll(SAND, 1, 9000),
                roll(BathReactions.TUNGSTATE, 1, 445), roll(dust("platinum", 1, "Pt"), 1, 80));
        recover("netherrack_separation", 160, 20, "Netherrack has several mineral inclusions.",
                feed("netherrack", DUST).amount(1), Map.of(), roll(feed("redstone", DUST), 1, 700),
                roll(GOLD, 1, 75), roll(SULFUR, 1, 2500), roll(feed("coal", DUST), 1, 700));
        recover("lava_separation", 80, 80, "Recover the solid inclusions in a sample of lava.",
                feed("lava", LIQUID).amount(100), Map.of(), roll(dust("silicon_dioxide", 3, "SiO2"), 1, 1250),
                roll(MAGNESIA, 1, 250), roll(QUICKLIME, 1, 250), roll(GOLD.grade(GOLD.id(), NUGGET, 9), 1, 250),
                roll(feed("sapphire", DUST), 1, 315), roll(feed("tantalite", DUST), 1, 125));
    }

    private void recycling() {
        var resin = Species.item("gtceu:sticky_resin");
        recover("sticky_resin_separation", 400, 5, "Separate raw rubber and glue from sticky resin.",
                resin.amount(1), amounts(feed("raw_rubber", DUST).amount(3), feed("glue", LIQUID).amount(100)),
                roll(PLANT_BALL, 1, 1500));
        recover("rubber_log_separation", 200, 5, "Recover the resin, biomass and gas stored in rubber logs.",
                Species.item("gtceu:rubber_log").amount(1), amounts(METHANE.amount(60)), roll(resin, 1, 6400),
                roll(PLANT_BALL, 1, 4000), roll(CARBON, 1, 3000), roll(feed("wood", DUST), 1, 3000));
        for (String crop : List.of("nether_wart", "brown_mushroom", "red_mushroom")) {
            recover(crop + "_separation", 144, 5, "Recover a small amount of gas from one crop.",
                    minecraft(crop).amount(1), amounts(METHANE.amount(18)));
        }
        recover("reinforced_epoxy_resin_separation", 24, 5, "Only the epoxy is recovered from the composite.",
                feed("reinforced_epoxy_resin", DUST).amount(1), amounts(feed("epoxy", DUST).amount(1)));
        recover("magma_cream_separation", 500, 5, "Recover the two crafting ingredients.",
                minecraft("magma_cream").amount(1), amounts(minecraft("blaze_powder").amount(1),
                        minecraft("slime_ball").amount(1)));
        recover("glowstone_separation", 976, 80, "Glowstone contains redstone and gold.",
                feed("glowstone", DUST).amount(2), amounts(feed("redstone", DUST).amount(1), GOLD.amount(1)));
        recover("coal_separation", 36, 30, "Coal grade determines carbon yield.",
                feed("coal", DUST).amount(1), amounts(CARBON.amount(2)));
        recover("dark_ash_separation", 250, 6, "Recover carbon with its mixed ash residue.",
                dust("dark_ash", 1, "C").amount(1), amounts(ASH.amount(1), CARBON.amount(1)));
        recover("ash_separation", 240, 30, "Residue may carry several independent oxide and salt fractions.",
                ASH.amount(1), Map.of(), roll(QUICKLIME, 1, 4950), roll(dust("potash", 3, "K2O"), 1, 1600),
                roll(MAGNESIA, 1, 1500), roll(dust("phosphorus_pentoxide", 14, "P4O10"), 1, 60),
                roll(SODA_ASH, 1, 600), roll(IRON_OXIDE, 1, 275));
    }

    static Species minecraft(String path) {
        return Species.item("minecraft:" + path);
    }
}
