// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTION_FURNACE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.ROASTING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Solid-state synthesis, coated grains and other high-temperature charges shared by both installations. */
final class HighTemperatureReactions {
    static final Species MIXED_ASTATIDES = salt("mixed_astatide_salts", 7, "HoTmCnFlAt3");
    static final Species BOROCARBIDE = salt("borocarbide", 29, "Ho2Tm2Cn2Fl2At6Fr4B4C7");
    static final Species DONOR = salt("bisethylenedithiotetraselenafulvalene", 26, "C10H8S4Se4");
    static final Species PERRHENATE = salt("bisethylenedithiotetraselenafulvalene_perrhenate", 31, "C10H8S4Se4ReO4");
    static final Species SUPERCRITICAL_CO2 = reagent("supercritical_carbon_dioxide", "CO2");

    private HighTemperatureReactions() {}

    static void register(ReactionCatalog.Builder catalog) {
        catalog.add("roast/borocarbide", RULE, balance(of(salt("boron_francium_carbide", 15, "Fr4B4C7"),
                        MIXED_ASTATIDES), of(BOROCARBIDE)),
                ROASTING.heated(REACTION_FURNACE, "borocarbide_dust", 15000, 120, 11300));
        catalog.formulate("roast/doped_iodide", new Formulation("One grain accepts a small dust of each dopant.",
                        amounts(salt("caesium_iodide", 2, "CsI").amount(1),
                                Species.of("gtceu:thulium", SMALL_DUST, 4, "Tm").amount(1),
                                Species.of("gtceu:thallium", SMALL_DUST, 4, "Tl").amount(1)),
                        amounts(Species.stream("gregtech_chemistry:thallium_thulium_doped_caesium_iodide", DUST).amount(1))),
                ROASTING.heated(REACTION_FURNACE, "thallium_thulium_doped_caesium_iodide_dust", 260, 120, 2853));
        catalog.add("roast/zylon", RULE, balance(of(salt("pre_zylon", 1, "C20H22N2O2")),
                        of(salt("zylon", 1, "C14H6N2O2"), OrganicSpecies.PROPANE)),
                ROASTING.heated(REACTION_FURNACE, "zylon_dust", 16000, 120, 10000));
        catalog.recover("roast/molybdenum", Recovery.of("The gangue and sulfur leave in the collected flue gas.",
                        amounts(Species.stream("gregtech_chemistry:molybdenum_concentrate", DUST).amount(4),
                                OXYGEN.amount(7250)),
                        amounts(salt("molybdenum_trioxide", 4, "MoO3").amount(4),
                                Species.stream("gregtech_chemistry:molybdenum_flue", GAS).amount(3000))),
                ROASTING.heated(REACTION_FURNACE, "molybdenum_flue", 340, 120, 2400));

        var promoter = salt("cyclopentadienyl_titanium_trichloride", 23, "C10H10Cl2Ti");
        var thiine = salt("lithium_thiinediselenide", 14, "C4H4S2Li2Se2");
        catalog.add("roast/organic_donor", HANDWRITTEN, balance(of(thiine, OrganicSpecies.TETRAFLUOROETHYLENE),
                        of(salt("lithium_fluoride", 2, "LiF"), DONOR)).consumeAid(promoter.amount(1)),
                ROASTING.heated(REACTION_FURNACE, DONOR.path() + "_dust", 7680, 120, 4600));
        catalog.add("roast/perrhenate", RULE, balance(of(DONOR, reagent("ammonium_perrhenate", "NH4ReO4")),
                        of(PERRHENATE, AMMONIA, HYDROGEN)).discard(HYDROGEN, 1000),
                ROASTING.heated(REACTION_FURNACE, PERRHENATE.path() + "_dust", 9840, 120, 5000));
        catalog.add("roast/triple_bromide", RULE, balance(of(dust("cadmium", 1, "Cd"), dust("francium", 1, "Fr"),
                        dust("caesium", 1, "Cs"), liquid("bromine", "Br")),
                        of(salt("francium_caesium_cadmium_bromide", 10, "FrCsCd2Br6"))),
                ROASTING.heated(REACTION_FURNACE, "francium_caesium_cadmium_bromide_dust", 250, 120, 2200));
        catalog.add("roast/triflic_acid", RULE, balance(of(OrganicSpecies.CHLOROFORM, HYDROFLUORIC_ACID,
                        reagent("chlorosulfonic_acid", "HSO3Cl")),
                        of(reagent("trifluoromethanesulfonic_acid", "HCSO3F3"), HYDROCHLORIC_ACID)),
                ROASTING.heated(REACTION_FURNACE, "trifluoromethanesulfonic_acid", 1200, 1920, 800));
        catalog.formulate("roast/ionic_carrier", new Formulation("Disperse the nanotubes in the plasma charge.",
                        amounts(Species.stream("gtceu:silver", PLASMA).amount(4000),
                                Species.stream("gregtech_chemistry:fullerene_doped_nanotubes", LIQUID).amount(3000),
                                SUPERCRITICAL_CO2.amount(4000)),
                        amounts(Species.stream("gregtech_chemistry:ultra_low_viscosity_ionic_carrier", LIQUID).amount(10000))),
                ROASTING.heated(REACTION_FURNACE, "ultra_low_viscosity_ionic_carrier", 1200, 140000, 7900));

        var hd = new Species("gregtech_chemistry:hydrogen_deuterium", GAS, 1000, Map.of("H", 1, "H-2", 1), 0);
        var split = balance(of(hd), of(HYDROGEN, Fractionation.isotope("deuterium", "H-2")));
        catalog.formulate("roast/hydrogen_deuterium", Formulation.supported(split,
                        Species.stream("gregtech_chemistry:platinum_sdb_resin", CATALYST).amount(1)),
                ROASTING.heated(REACTION_FURNACE, "hydrogen_deuterium_separation", 160, 1920, 2100));
        catalog.formulate("roast/boron_oxygen_framework", new Formulation("Set one preformed polymer framework.",
                        amounts(Species.stream("gregtech_chemistry:preformed_boron_oxygen_framework", DUST).amount(1)),
                        amounts(Species.stream("gregtech_chemistry:boron_oxygen_framework", DUST).amount(1))),
                ROASTING.heated(REACTION_FURNACE, "boron_oxygen_framework_dust", 3272, 1566, 8192));
    }
}
