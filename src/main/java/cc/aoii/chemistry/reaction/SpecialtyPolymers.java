// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.POLYMERIZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.DUST;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Grades exclusive to the industrial polymerization line. Specialty blends retain their individual recipes. */
final class SpecialtyPolymers {
    private SpecialtyPolymers() {}

    static void register(Builder catalog) {
        var glycol = solution("ethyleneglycol", "C2H6O2");
        var aldehyde = powder("terephthalaldehyde", 16, "C8H6O2");
        var dinitro = solution("dinitrodipropanyloxybenzene", "C12H16N2O6");
        var precursor = powder("pre_zylon", 1, "C20H22N2O2");
        catalog.add("polymer/pre_zylon", RULE, balance(of(aldehyde, dinitro), of(precursor, OXYGEN)),
                reactor("pre_zylon_dust", 50, 7864320).inCleanroom());

        var dianhydride = powder("pyromellitic_dianhydride", 18, "C10H2O6");
        var diamine = solution("oxydianiline", "C12H12N2O");
        catalog.add("polymer/paa", RULE, balance(of(dianhydride, diamine), of(solution("paa", "C22H14N2O7"))),
                reactor("paa", 400, 122880).inCleanroom());

        var diisocyanate = solution("toluene_diisocyanate", "C9H6N2O2");
        var polyurethane = solution("polyurethane", "C17H16N2O4");
        catalog.add("polymer/polyurethane", RULE,
                balance(of(OXYGEN, glycol, diisocyanate), of(polyurethane, WATER)),
                reactor("polyurethane", 110, 480));
        var acrylonitrile = solution("acrylonitrile", "C3H3N");
        var abs = Species.of("gregtech_chemistry:abs", LIQUID, 4000, "C23H25N");
        catalog.add("polymer/abs", HANDWRITTEN,
                new Equation(amounts(acrylonitrile.amount(1000), BUTADIENE.amount(1000), STYRENE.amount(2000)),
                        amounts(abs.amount(4000))), reactor("abs", 420, 480));

        // One charge of PEEK corresponds to eighteen ingot volumes in the pack.
        var peek = Species.of("gregtech_chemistry:polyetheretherketone", LIQUID, 2592, "C19H12O3");
        catalog.add("polymer/peek", HANDWRITTEN, new Equation(
                        amounts(powder("difluorobenzophenone", 24, "C13H8F2O").amount(24), SODA_ASH.amount(6),
                                solution("hydroquinone", "C6H6O2").amount(1000)),
                        amounts(powder("sodium_fluoride", 2, "NaF").amount(4), peek.amount(2592),
                                CARBON_DIOXIDE.amount(1000)), amounts(WATER.amount(1000)), ""),
                reactor("polyetheretherketone", 250, 122880).inCleanroom());
        catalog.formulate("polymer/polyurethane_resin", new Formulation("Silicone oil remains in this formulated resin.",
                        amounts(powder("pentaerythritol", 21, "C5H12O4").amount(1),
                                powder("diphenylmethane_diisocyanate", 29, "C15H10N2O2").amount(5),
                                glycol.amount(4000), blend("siliconoil").amount(1000)),
                        amounts(blend("polyurethaneresin").amount(1000))),
                reactor("polyurethaneresin", 600, 7680).inCleanroom());
        catalog.formulate("polymer/pvp", new Formulation("The product volume covers the full pyrrolidone formulation.",
                        amounts(SODIUM.amount(2), solution("gammabutyrolactone", "C4H6O2").amount(1000),
                                solution("acetaldehyde", "C2H4O").amount(1000), AMMONIA.amount(1000)),
                        amounts(blend("polyvinylpyrrolidone").amount(3000))),
                reactor("polyvinylpyrrolidone", 1220, 19200));
        catalog.formulate("polymer/sulfonate", new Formulation("The recovered porous grade is weighed after drying.",
                        amounts(powder("sodium_hydride", 2, "NaH").amount(1),
                                solution("sodium_allylsulfonate", "C3H5SO3Na").amount(10000), ACETONE.amount(1000)),
                        amounts(product("polous_polyolefin_sulfonate").amount(8))),
                reactor("polous_polyolefin_sulfonate_dust", 1200, 8000));
        catalog.formulate("polymer/dopamine", new Formulation("The initiators are expended in the coating batch.",
                        amounts(powder("benzoyl_peroxide", 28, "C14H10O4").amount(1),
                                powder("bromo_succinimide", 12, "C4H4BrNO2").amount(1),
                                solution("dopamine", "C8H11NO2").amount(8000)),
                        amounts(blend("poly_dopamine").amount(6000))),
                reactor("poly_dopamine", 1200, 1200));
        catalog.formulate("polymer/dye_carrier", new Formulation("The helium blanket is spent during emulsion treatment.",
                        amounts(blend("emulsified_dye_carrier_resin").amount(5000), HELIUM.amount(1000)),
                        amounts(blend("dye_carrier_resin").amount(5000))), reactor("dye_carrier_resin", 150, 510));

        String complex = "poly_vinyl_bpy_rhenium_carbonyl_hexafluorophosphate";
        catalog.formulate("polymer/rhenium", new Formulation("The supported complex has a fixed gas recovery and loading.",
                        amounts(powder("rhenium_pentacarbonyl_chloride", 12, "ReC5O5Cl").amount(14),
                                product("bis_cyclopentadienyl_hafnium_oxide").amount(1),
                                solution("vinyl_2_bipyridine", "C12H10N2").amount(2000),
                                solution("hexafluorophosphoric_acid", "HPF6").amount(2000)),
                        amounts(product(complex).amount(16), CARBON_MONOXIDE.amount(7000))),
                reactor(complex + "_dust", 2500, 13330));
        catalog.formulate("polymer/sdbhic", new Formulation("Crosslinking consumes both the mixture and promoter.",
                        amounts(blend("divinylbenzene_mixture").amount(144), STYRENE.amount(5472),
                                TITANIUM_TETRACHLORIDE.amount(100)), amounts(product("sdbhic_resin").amount(39))),
                reactor("sdbhic_resin_dust", 5120, 496).circuit(8));
    }

    private static Route reactor(String path, int ticks, int power) {
        return POLYMERIZATION.run(POLYMERIZER, path, ticks, power);
    }

    private static Species solution(String name, String formula) {
        return Species.of("gregtech_chemistry:" + name, LIQUID, 1000, formula);
    }

    private static Species powder(String name, int units, String formula) {
        return Species.of("gregtech_chemistry:" + name, DUST, units, formula);
    }

    private static Species blend(String name) {
        return Species.stream("gregtech_chemistry:" + name, LIQUID);
    }

    private static Species product(String name) {
        return Species.stream("gregtech_chemistry:" + name, DUST);
    }
}
