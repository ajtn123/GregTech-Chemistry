// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.RareEarthReactions.*;
import static cc.aoii.chemistry.reaction.RareEarthReagents.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.RARE_EARTH;
import static cc.aoii.chemistry.reaction.Recovery.*;
import static cc.aoii.chemistry.reaction.ResinColumn.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Industrial concentrates and interlocking monazite, bastnasite and samarium recovery paths. */
final class RareEarthLeaching {
    static final Species BASTNASITE = dust("bastnasite", 6, "CeCFO3");
    static final Species CERIUM_MIX = powder("cerium_rich_mixture");
    static final Species DOUBLE_CHLORIDE = compound("samarium_chloride_sodium_chloride_mixture", 6, "SmNaCl4");

    private static final Species MONAZITE = Species.stream("gtceu:monazite", DUST);
    private static final Species SILICA = dust("silicon_dioxide", 3, "SiO2");
    private static final Species SALTPETER = dust("saltpeter", 5, "KNO3");
    private static final Species ACETONE = liquid("acetone", "C3H6O");
    private static final Species HF = liquid("hydrofluoric_acid", "HF");
    private static final Species THORITE = compound("thorite", 6, "ThSiO4");
    private static final Species RED_ZIRCON = compound("red_zircon", 6, "ZrSiO4");
    private static final Species THORIUM_PHOSPHATE = powder("thorium_phosphate_refined");
    private static final Species SM_REFINED = powder("samarium_refined");
    private static final Species SM_PRECIPITATE = powder("samarium_precipitate");
    private static final Species ND_CONCENTRATE = powder("neodymium_rare_earth_concentrate");
    private static final Species LA_CHLORIDE = compound("lanthanum_chloride", 4, "LaCl3");

    private RareEarthLeaching() {}

    static void register(ReactionCatalog.Builder catalog) {
        monazite(catalog);
        bastnasite(catalog);
        samarium(catalog);
        concentrate(catalog, "cerium", "concentrated_cerium_chloride_solution26", CERIUM_MIX, CERIUM_SOLUTION);
        concentrate(catalog, "samarium", "monazite_rare_earth_turbid_liquid_output44", SM_REFINED, SAMARIUM_SOLUTION);
        catalog.recover("rare_earth/cerium_chloride", of("The fluoride wash leaves monazite in the residue.",
                        amounts(CERIUM_MIX.amount(15), HF.amount(750), HYDROCHLORIC_ACID.amount(750)),
                        amounts(CERIUM_CHLORIDE.amount(1), MONAZITE.amount(1), WATER.amount(750))),
                RARE_EARTH.run(REACTOR, "cerium_chloride_powder19", 300, 480));
        // The copper catalyst item here is a spent charge per batch, unlike reusable vanadia.
        var copper = Species.stream("gtceu:copper", CATALYST);
        var oil = Species.stream("gtceu:seed_oil", LIQUID);
        catalog.recover("rare_earth/p507_feed", of("Hydrogenate a variable grade of seed oil on a copper charge.",
                        amounts(copper.amount(1), oil.amount(3000), HYDROGEN.amount(8000)),
                        amounts(ETHYL_HEXANOL.amount(1000))),
                RARE_EARTH.run(LARGE_REACTOR, "make_p507_1", 400, 480));
    }

    private static void digest(ReactionCatalog.Builder catalog, String path, Species ore, Species liquor) {
        catalog.recover("rare_earth/digest/" + ore.path(),
                of("Acid digestion separates silica from mixed rare earth minerals.",
                        amounts(ore.amount(2), NITRIC_ACID.amount(400)), amounts(SILICA.amount(1), liquor.amount(400))),
                RARE_EARTH.heated(DIGESTION, path, 200, 1920, 1440));
    }

    private static void concentrate(ReactionCatalog.Builder catalog, String target, String path, Species feed, Species liquor) {
        catalog.recover("rare_earth/chlorinate/" + target,
                of("High-temperature chlorination concentrates the selected metal and the remaining rare earths.",
                        amounts(feed.amount(1), CHLORINE.amount(10000)), amounts(SILICA.amount(1), liquor.amount(1000))),
                RARE_EARTH.heated(DIGESTION, path, 40, 122880, 3820));
    }

    private static void sift(ReactionCatalog.Builder catalog, String path, Species liquor, int ticks, int power,
                             Recovery.Roll... yields) {
        catalog.recover("rare_earth/sift/" + liquor.path(),
                of("Each solid fraction of the leachate is recovered independently.",
                        amounts(liquor.amount(1000)), Map.of(), yields),
                RARE_EARTH.run(SIFTER, path, ticks, power));
    }

    private static void monazite(ReactionCatalog.Builder catalog) {
        var liquor = solution("monazite_rare_earth_turbid_liquid");
        var slurry = solution("diluted_monazite_slurry");
        var acidic = powder("acidic_monazite");
        var hydroxide = powder("concentrated_monazite_rare_earth_hydroxide");
        var residue = powder("uranium_filter_residue");
        var uranium = new Species("gtceu:uranium_235", DUST, 1, Map.of("U-235", 1), 0);
        var leachate = solution("nitric_leachate_from_monazite");
        var precipitate = powder("monazite_rare_earth_precipitate");
        var saturated = powder("saturated_monazite_rare_earth");

        digest(catalog, "monazite_rare_earth_turbid_liquid1", MONAZITE, liquor);
        catalog.recover("monazite/dilute", of("Thorite is the insoluble fraction of this leachate.",
                        amounts(SALTPETER.amount(90), liquor.amount(90000), WATER.amount(100000)),
                        amounts(THORITE.amount(90), slurry.amount(100000))),
                RARE_EARTH.run(DISSOLUTION, "diluted_monazite_slurry2", 1600, 480));
        sift(catalog, "diluted_monazite_slurry3", slurry, 400, 120, roll(acidic, 1, 9000),
                roll(SILICA, 1, 7500), roll(RUTILE, 1, 2000), roll(RED_ZIRCON, 1, 500), roll(ILMENITE, 1, 2000));
        catalog.recover("monazite/classify", of("Two independent fractions may each yield a uranium residue.",
                        amounts(acidic.amount(1)), Map.of(), roll(hydroxide, 1, 8000), roll(THORIUM_PHOSPHATE, 1, 7000),
                        roll(residue, 1, 4000), roll(residue, 1, 2000)),
                RARE_EARTH.run(SIFTER, "acidic_monazite_powder7", 300, 256));
        catalog.recover("monazite/phosphate", of("The phosphate concentrate can still contain monazite.",
                        amounts(THORIUM_PHOSPHATE.amount(1)), amounts(dust("phosphate", 5, "PO4").amount(1)),
                        roll(MONAZITE, 1, 3000)),
                RARE_EARTH.run(THERMAL_CENTRIFUGE, "thorium_phosphate_refined_powder9", 200, 240));
        catalog.recover("monazite/filter_residue", of("Trace isotope yields vary independently in the residue.",
                        amounts(residue.amount(1), HF.amount(100)), Map.of(), roll(uranium, 1, 4000),
                        roll(uranium, 1, 3000), roll(uranium, 1, 2000), roll(uranium, 1, 1000)),
                RARE_EARTH.run(CHEMICAL_BATH, "uranium_filter_residue_powder12", 180, 120));

        catalog.recover("monazite/leach", of("Leach the hydroxide fraction without additional concentrate.",
                        amounts(hydroxide.amount(2), NITRIC_ACID.amount(1000)), amounts(leachate.amount(1000))),
                RARE_EARTH.run(MIXER, "concentrated_nitride_monazite_rare_earth_solution17", 200, 120).circuit(1));
        catalog.recover("monazite/leach_with_cerium", of("Add the cerium-rich fraction to the hydroxide leach.",
                        amounts(hydroxide.amount(2), CERIUM_MIX.amount(3), NITRIC_ACID.amount(1000)),
                        amounts(leachate.amount(2000))),
                RARE_EARTH.run(MIXER, "concentrated_nitride_monazite_rare_earth_solution16", 240, 120).circuit(2));
        sift(catalog, "concentrated_nitric_leachate_from_monazite27", leachate, 200, 240,
                roll(precipitate, 1, 9000), roll(CERIUM.oxide(), 1, 1000), roll(EUROPIUM.oxide(), 1, 500));
        saturate(catalog, precipitate, saturated, "saturated_monazite_rare_earth_powder30", SM_REFINED, 2);
        saturate(catalog, precipitate, saturated, "saturated_monazite_rare_earth_powder32", SALT, 1);
        catalog.recover("monazite/samarium", of("Extract a samarium-rich precipitate and mixed rare earths.",
                        amounts(saturated.amount(4)), amounts(RARE_DUST.amount(5), SM_PRECIPITATE.amount(3),
                                gas("chloromethane", "CH3Cl").amount(400))),
                RARE_EARTH.run(CENTRIFUGE, "samarium_precipitate_powder33", 160, 1920));
        catalog.recover("monazite/gadolinium", of("Gadolinium is present only in some precipitates.",
                        amounts(SM_PRECIPITATE.amount(3)), amounts(SAMARIUM.metal().amount(2)),
                        roll(GADOLINIUM.metal(), 1, 2000)),
                RARE_EARTH.run(SIFTER, "samarium_precipitate_powder34", 160, 1920));
    }

    private static void saturate(ReactionCatalog.Builder catalog, Species precipitate, Species saturated,
                                 String path, Species additive, int count) {
        catalog.recover("monazite/saturate/" + additive.path(),
                of("The additive and mixed precipitate are collected together after acetone treatment.",
                        amounts(precipitate.amount(1), additive.amount(count), ACETONE.amount(1000)),
                        amounts(saturated.amount(1 + count))),
                RARE_EARTH.run(MIXER, path, 200, 240));
    }

    private static void bastnasite(ReactionCatalog.Builder catalog) {
        var liquor = solution("fluoro_carbon_lanthanide_cerium_solution");
        var cracked = solution("steam_cracked_fluoro_carbon_lanthanide_slurry");
        var modulated = solution("modulated_fluoro_carbon_lanthanide_slurry");
        var diluted = solution("diluted_fluoro_carbon_lanthanide_slurry");
        var oxide = powder("fluoro_carbon_lanthanide_cerium_oxide");
        var suspension = solution("fluoro_carbon_lanthanide_cerium_rare_earth_suspension");
        var concentrate = powder("samarium_rare_earth_concentrate");
        var fluorinated = powder("fluorinated_samarium_concentrate");
        var terbium = powder("samarium_terbium_mixture");
        var nitrided = powder("nitrided_samarium_terbium_mixture");

        digest(catalog, "fluoro_carbon_lanthanide_cerium_solution47", BASTNASITE, liquor);
        catalog.recover("bastnasite/crack", of("Steam opens the mixed fluorocarbon slurry.",
                        amounts(liquor.amount(1000), STEAM.amount(1000)), amounts(cracked.amount(2000))),
                RARE_EARTH.run(CRACKER, "steam_cracked_fluoro_carbon_lanthanide_slurry48", 300, 480));
        catalog.recover("bastnasite/condition", of("Acid conditions a slurry with a variable solids content.",
                        amounts(cracked.amount(1000), NITRIC_ACID.amount(400)), amounts(modulated.amount(1320))),
                RARE_EARTH.run(MIXER, "fluoro_carbon_lanthanide_cerium_solution49", 200, 120));
        catalog.recover("bastnasite/dilute", of("Dilution removes the stone fraction before wet sifting.",
                        amounts(SALTPETER.amount(10), modulated.amount(10000), WATER.amount(10000)),
                        amounts(Species.stream("gtceu:stone", DUST).amount(10), diluted.amount(20000))),
                RARE_EARTH.run(DISSOLUTION, "diluted_fluoro_carbon_lanthanide_slurry51", 800, 1920));
        sift(catalog, "filtered_fluoro_carbon_lanthanide_slurry52", diluted, 200, 240, roll(SILICA, 1, 9000),
                roll(RUTILE, 1, 7500), roll(oxide, 1, 5000), roll(RED_ZIRCON, 1, 1000), roll(ILMENITE, 1, 500));
        catalog.recover("bastnasite/suspend", of("Suspend the mixed oxides for subsequent centrifugation.",
                        amounts(oxide.amount(1), HYDROCHLORIC_ACID.amount(500), ACETONE.amount(1000)),
                        amounts(suspension.amount(1000))),
                RARE_EARTH.heated(REACTION_FURNACE, "calcined_rare_earth_oxide_powder55", 240, 120, 1200));
        catalog.recover("bastnasite/recover", of("Recover some acetone regardless of the two concentrate yields.",
                        amounts(suspension.amount(1000)), amounts(ACETONE.amount(450)), roll(ND_CONCENTRATE, 1, 8000),
                        roll(concentrate, 1, 5000)),
                RARE_EARTH.run(CENTRIFUGE, "samarium_rare_earth_concentrate_powder61", 450, 120));
        catalog.recover("bastnasite/fluorinate", of("Remove mixed rare earths from the samarium concentrate.",
                        amounts(concentrate.amount(1), HF.amount(2000)),
                        amounts(RARE_DUST.amount(4), fluorinated.amount(1))),
                RARE_EARTH.run(REACTOR, "fluorinated_samarium_concentrate_powder62", 300, 480));
        // Core's fluorite workpiece pass converts the fluorinated concentrate to the Sm/Tb mixture.
        catalog.recover("bastnasite/nitride", of("Treat the mixed samarium and terbium fraction with ammonium chloride.",
                        amounts(terbium.amount(1), AMMONIUM_CHLORIDE.amount(9)), amounts(nitrided.amount(1))),
                RARE_EARTH.run(MIXER, "nitrided_samarium_terbium_mixture_powder64", 300, 480));
        // Use the existing five-dust GT material grade shared with Core's nanite process.
        var nitrate = compound("terbium_nitrate", 5, "TbNO3");
        catalog.recover("bastnasite/terbium", of("Separate the mixed nitrided concentrate on copper.",
                        amounts(nitrided.amount(4), dust("copper", 1, "Cu").amount(1)),
                        amounts(nitrate.amount(2), SM_PRECIPITATE.amount(2))),
                RARE_EARTH.run(REACTOR, "terbium_nitrate_powder65", 320, 1920));
    }

    private static void samarium(ReactionCatalog.Builder catalog) {
        var liquor = solution("samarium_rare_earth_turbid_liquid");
        var slurry = solution("samarium_rare_earth_slurry");
        var dilute = solution("samarium_rare_earth_diluted_solution");
        var oxalate = powder("samarium_oxalate_with_impurities");
        var concentrate = powder("phosphorus_free_samarium_concentrate");
        var chloride = powder("samarium_chloride_with_impurities");
        var lanthanum = powder("lanthanum_chloride_with_impurities");
        var molten = SAMARIUM.metal().grade(SAMARIUM.metal().id(), LIQUID, 144);

        catalog.recover("samarium/digest", of("Separate phosphate from the refined samarium concentrate.",
                        amounts(SM_REFINED.amount(16), NITRIC_ACID.amount(200)),
                        amounts(THORIUM_PHOSPHATE.amount(1), liquor.amount(800))),
                RARE_EARTH.heated(DIGESTION, "samarium_rare_earth_turbid_liquid35", 200, 1920, 2680));
        catalog.recover("samarium/dissolve", of("The cerium admixtures precipitate independently.",
                        amounts(liquor.amount(10000), NITRIC_ACID.amount(10000)), amounts(slurry.amount(20000)),
                        roll(CERIUM_MIX, 10, 6000), roll(CERIUM.oxide(), 10, 8000)),
                RARE_EARTH.run(DISSOLUTION, "samarium_rare_earth_turbid_liquid36", 800, 1920));
        catalog.recover("samarium/dilute", of("Dilution can recover two separate neodymium fractions.",
                        amounts(slurry.amount(10000), WATER.amount(10000)), amounts(dilute.amount(10000)),
                        roll(ND_CONCENTRATE, 10, 9000), roll(ND_CONCENTRATE, 10, 6000)),
                RARE_EARTH.run(DISSOLUTION, "samarium_rare_earth_slurry37", 1200, 1920));
        catalog.recover("samarium/neodymium", of("The neodymium concentrate also contains lanthanum.",
                        amounts(ND_CONCENTRATE.amount(1), HYDROCHLORIC_ACID.amount(2000)),
                        amounts(LA_CHLORIDE.amount(1), NEODYMIUM.oxide().amount(1))),
                RARE_EARTH.run(LARGE_REACTOR, "lanthanum_chloride38", 450, 120));
        catalog.recover("samarium/precipitate", of("An impure oxalate, recycled liquor and occasional concentrate.",
                        amounts(dilute.amount(2000), OXALIC_ACID.amount(3000)),
                        amounts(oxalate.amount(5), liquor.amount(50)), roll(concentrate, 3, 1000)),
                RARE_EARTH.run(LARGE_REACTOR, "samarium_oxalate_with_impurities39", 280, 480));
        catalog.recover("samarium/centrifuge", of("The phosphate-free fraction may still contain thorite.",
                        amounts(concentrate.amount(1)), Map.of(), roll(SAMARIUM.metal(), 1, 9000),
                        roll(THORITE, 2, 8000)),
                RARE_EARTH.run(CENTRIFUGE, "samarium40", 100, 1920));
        catalog.recover("samarium/chloride", of("Convert the impure oxalate to crude samarium chloride.",
                        amounts(oxalate.amount(5), HYDROCHLORIC_ACID.amount(6000)),
                        amounts(chloride.amount(8), CARBON_MONOXIDE.amount(6000))),
                RARE_EARTH.run(LARGE_REACTOR, "samarium_chloride_concentrate_solution41", 100, 960));
        catalog.recover("samarium/salt", of("Prepare the double salt from the impure chloride for electrolysis.",
                        amounts(SALT.amount(1), chloride.amount(2)), amounts(DOUBLE_CHLORIDE.amount(3))),
                RARE_EARTH.run(MIXER, "samarium_chloride_sodium_chloride_mixture_powder42", 80, 30));
        catalog.recover("samarium/exchange", of("Exchange lanthanum against a crude molten chloride stream.",
                        amounts(LANTHANUM.metal().amount(9), solution(chloride.path()).amount(5184)),
                        amounts(lanthanum.amount(36), molten.amount(2304))),
                RARE_EARTH.run(DISTILLERY, "lanthanum_chloride_with_impurities45", 100, 122880));
        catalog.recover("samarium/purify", of("Remove trace impurities from the recovered lanthanum salt.",
                        amounts(lanthanum.amount(36)), amounts(LA_CHLORIDE.amount(36))),
                RARE_EARTH.run(CENTRIFUGE, "lanthanum_chloride_with_impurities46", 100, 1920));
    }

    private static Species powder(String path) {
        return Species.stream("gregtech_chemistry:" + path, DUST);
    }

    private static Species compound(String path, int units, String formula) {
        return Species.of("gregtech_chemistry:" + path, DUST, units, formula);
    }
}
