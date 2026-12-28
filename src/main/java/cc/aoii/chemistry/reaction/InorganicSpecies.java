// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Species.Form.*;

/** GT's elemental gases use 1,000 mB per atom. Compound gases use 1,000 mB per formula unit. */
final class InorganicSpecies {
    private InorganicSpecies() {}

    static final Species HYDROGEN = gas("hydrogen", "H");
    static final Species OXYGEN = gas("oxygen", "O");
    static final Species CHLORINE = gas("chlorine", "Cl");
    static final Species FLUORINE = gas("fluorine", "F");
    static final Species NITROGEN = gas("nitrogen", "N");
    static final Species HELIUM = gas("helium", "He");
    static final Species SULFUR = dust("sulfur", 1, "S");
    static final Species SODIUM = dust("sodium", 1, "Na");
    static final Species CALCIUM = dust("calcium", 1, "Ca");
    static final Species MAGNESIUM = dust("magnesium", 1, "Mg");
    static final Species CARBON = dust("carbon", 1, "C");

    static final Species WATER = liquid("water", "H2O");
    static final Species DISTILLED_WATER = WATER.grade("gtceu:distilled_water", LIQUID, 1000);
    static final Species STEAM = WATER.grade("gtceu:steam", GAS, 1000);
    static final Species CARBON_MONOXIDE = gas("carbon_monoxide", "CO");
    static final Species CARBON_DIOXIDE = gas("carbon_dioxide", "CO2");
    static final Species AMMONIA = gas("ammonia", "NH3");
    static final Species HYDROGEN_SULFIDE = gas("hydrogen_sulfide", "H2S");
    static final Species HYDROGEN_PEROXIDE = liquid("hydrogen_peroxide", "H2O2");
    static final Species SULFUR_DIOXIDE = gas("sulfur_dioxide", "SO2");
    static final Species SULFUR_TRIOXIDE = gas("sulfur_trioxide", "SO3");
    static final Species NITRIC_OXIDE = gas("nitric_oxide", "NO");
    static final Species NITROGEN_DIOXIDE = gas("nitrogen_dioxide", "NO2");
    static final Species DINITROGEN_TETROXIDE = gas("dinitrogen_tetroxide", "N2O4");
    static final Species MONOCHLORAMINE = gas("monochloramine", "NH2Cl");
    static final Species PHOSPHORIC_ACID = liquid("phosphoric_acid", "H3PO4");
    static final Species SILICON = dust("silicon", 1, "Si");
    static final Species GYPSUM = dust("gypsum", 8, "CaSO6H4");
    static final Species ENDER_PEARL = dust("ender_pearl", 10, "BeK4N5");
    static final Species SODIUM_SULFIDE = dust("sodium_sulfide", 3, "Na2S");
    static final Species IRON_CHLORIDE = liquid("iron_iii_chloride", "FeCl3");

    static final Species CALCITE = dust("calcite", 5, "CaCO3");
    static final Species QUICKLIME = dust("quicklime", 2, "CaO");
    static final Species MAGNESITE = dust("magnesite", 5, "MgCO3");
    static final Species MAGNESIA = dust("magnesia", 2, "MgO");
    static final Species SODA_ASH = dust("soda_ash", 6, "Na2CO3");
    static final Species TRONA = dust("trona", 16, "Na3H5C2O8");
    static final Species SODIUM_BICARBONATE = dust("sodium_bicarbonate", 6, "NaHCO3");
    static final Species SODIUM_BISULFATE = dust("sodium_bisulfate", 7, "NaHSO4");
    static final Species SODIUM_HYDROXIDE = dust("sodium_hydroxide", 3, "NaOH");
    static final Species CALCIUM_HYDROXIDE = dust("calcium_hydroxide", 3, "CaO2H2");
    static final Species POTASSIUM_HYDROXIDE = dust("potassium_hydroxide", 3, "KOH");
    static final Species SALT = dust("salt", 2, "NaCl");
    static final Species ROCK_SALT = dust("rock_salt", 2, "KCl");
    static final Species AMMONIUM_CHLORIDE = dust("ammonium_chloride", 2, "NH4Cl");
    static final Species CALCIUM_CHLORIDE = dust("calcium_chloride", 3, "CaCl2");
    static final Species MAGNESIUM_CHLORIDE = dust("magnesium_chloride", 3, "MgCl2");
    static final Species ILMENITE = dust("ilmenite", 5, "FeTiO3");
    static final Species RUTILE = dust("rutile", 3, "TiO2");
    static final Species WROUGHT_IRON = Species.of("gtceu:wrought_iron", INGOT, 1, "Fe");
    static final Species TITANIUM = dust("titanium", 1, "Ti");
    static final Species HOT_TITANIUM = TITANIUM.grade(TITANIUM.id(), HOT_INGOT, 1);
    static final Species TITANIUM_TETRACHLORIDE = liquid("titanium_tetrachloride", "TiCl4");
    static final Species TITANIUM_TETRAFLUORIDE =
            Species.of("gregtech_chemistry:titanium_tetrafluoride", LIQUID, 1000, "TiF4");
    static final Species TITANYL_SULFATE = Species.of("gregtech_chemistry:titanyl_sulfate", LIQUID, 1000, "TiOSO4");

    static final Species HYDROCHLORIC_ACID = liquid("hydrochloric_acid", "HCl");
    static final Species HYDROFLUORIC_ACID = liquid("hydrofluoric_acid", "HF");
    static final Species HYPOCHLOROUS_ACID = liquid("hypochlorous_acid", "HClO");
    static final Species SULFURIC_ACID = liquid("sulfuric_acid", "H2SO4");
    static final Species NITRIC_ACID = liquid("nitric_acid", "HNO3");
    static final Species NITRATION_MIXTURE = Species.solution("gtceu:nitration_mixture", 2000, NITRIC_ACID, SULFURIC_ACID);
    static final Species AQUA_REGIA = Species.solution("gtceu:aqua_regia", 3000, NITRIC_ACID,
            HYDROCHLORIC_ACID, HYDROCHLORIC_ACID);
    static final Species DILUTE_HF = Species.solution("gregtech_chemistry:dilute_hydrofluoric_acid", 2000,
            HYDROFLUORIC_ACID, WATER);
    static final Species SALT_WATER = Species.solution("gtceu:salt_water", 1000, SALT, WATER);
    static final Species DILUTED_HCL = Species.solution("gtceu:diluted_hydrochloric_acid", 2000,
            HYDROCHLORIC_ACID, WATER);
    static final Species DILUTED_SULFURIC = Species.solution("gtceu:diluted_sulfuric_acid", 3000,
            SULFURIC_ACID, SULFURIC_ACID, WATER);

    static Species dust(String id, int count, String formula) {
        return Species.of("gtceu:" + id, DUST, count, formula);
    }

    static Species gas(String id, String formula) {
        return Species.of("gtceu:" + id, GAS, 1000, formula);
    }

    static Species liquid(String id, String formula) {
        return Species.of("gtceu:" + id, LIQUID, 1000, formula);
    }
}
