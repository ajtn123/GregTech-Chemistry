// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTION_FURNACE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** High-temperature compound reactions use the same assays as their wet processing steps. */
final class FurnaceCompounds {
    private final ReactionCatalog.Builder catalog;

    FurnaceCompounds(ReactionCatalog.Builder catalog) {
        this.catalog = catalog;
    }

    void register() {
        var cadmiumSulfide = salt("cadmium_sulfide", 2, "CdS");
        heat("cadmium_sulfide_dust", 400, 30, 1200,
                balance(of(dust("cadmium", 1, "Cd"), SULFUR), of(cadmiumSulfide)));
        heat("cadmium_tungstate_dust", 320, 120, 2800, balance(of(TUNGSTEN_OXIDE, cadmiumSulfide, OXYGEN),
                of(salt("cadmium_tungstate", 6, "CdWO4"), SULFUR_DIOXIDE)));
        heat("phosphorus_pentasulfide_dust", 190, 480, 900,
                balance(of(SULFUR, PHOSPHORUS), of(salt("phosphorus_pentasulfide", 14, "P4S10"))));
        heat("sodium_thiosulfate_dust", 210, 120, 4500,
                balance(of(SODIUM_HYDROXIDE, SULFUR), of(salt("sodium_thiosulfate", 7, "Na2S2O3"), SODIUM_SULFIDE, STEAM)));
        heat("boron_carbide_dust", 550, 120, 4000,
                balance(of(CARBON, dust("boron", 1, "B")), of(salt("boron_carbide", 7, "B4C3"))));
        heat("calcium_carbide_dust", 100, 120, 800,
                balance(of(CARBON, QUICKLIME), of(salt("calcium_carbide", 3, "CaC2"), CARBON_MONOXIDE)));
        heat("silver_iodide_dust", 210, 125, 1100,
                balance(of(salt("silver_iodide", 2, "AgI"), OXYGEN), of(SILVER_OXIDE, IODINE)));
        heat("germanium_dust", 200, 120, 680,
                balance(of(GERMANIA, HYDROGEN), of(GERMANIUM, WATER)).discard(WATER, 2000));
        heat("hafnium_dust", 300, 120, 3400,
                balance(of(HAFNIUM_CHLORIDE, MAGNESIUM), of(dust("hafnium", 1, "Hf"), MAGNESIUM_CHLORIDE)));
        heat("rhenium_chloride_dust", 930, 120, 12500,
                balance(of(RHENIUM, CHLORINE), of(salt("rhenium_chloride", 6, "ReCl5"))));
        heat("hassium_chloride_dust", 930, 120, 12000,
                balance(of(dust("hassium", 1, "Hs"), CHLORINE), of(salt("hassium_chloride", 5, "HsCl4"))));

        catalog.add("roast/tellurium", RULE,
                balance(of(dust("tellurium", 1, "Te"), OXYGEN), of(salt("tellurium_oxide", 3, "TeO2"))),
                ROASTING.heated(REACTION_FURNACE, "tellurium_oxide_dust", 100, 128, 1760).circuit(2));
        var hydroxide = salt("aluminium_hydroxide", 7, "AlO3H3");
        catalog.add("roast/alumina", RULE, balance(of(hydroxide), of(salt("alumina", 5, "Al2O3"), STEAM)),
                ROASTING.heated(REACTION_FURNACE, "alumina_ceramic_dust", 100, 120, 2600).circuit(2));
        catalog.formulate("roast/poly_aluminium_chloride",
                new Formulation("A measured charge of the coagulant used by the distillery.",
                        amounts(ALUMINIUM_CHLORIDE.amount(4), hydroxide.amount(7)),
                        amounts(Species.stream("gregtech_chemistry:poly_aluminium_chloride", LIQUID).amount(1000))),
                ROASTING.heated(REACTION_FURNACE, "poly_aluminium_chloride", 360, 480, 2145).circuit(1));
        // Two acid equivalents react. The other twenty are spent process liquor.
        catalog.add("roast/chromic_acid", HANDWRITTEN,
                new Equation(amounts(EngineeringPolymers.DICHROMATE.amount(22),
                                dust("chromium_trioxide", 4, "CrO3").amount(8),
                                SULFURIC_ACID.amount(22000), WATER.amount(1000)),
                        amounts(POTASSIUM_SULFATE.amount(14), reagent("chromic_acid", "H2Cr2O7").amount(3000)),
                        amounts(SULFURIC_ACID.amount(20000)), ""),
                ROASTING.heated(REACTION_FURNACE, "chromic_acid_from_potassium_dichromate", 120, 480, 800));
    }

    private void heat(String path, int ticks, int power, int kelvin, Equation equation) {
        catalog.add("roast/" + path, RULE, equation, ROASTING.heated(REACTION_FURNACE, path, ticks, power, kelvin));
    }
}
