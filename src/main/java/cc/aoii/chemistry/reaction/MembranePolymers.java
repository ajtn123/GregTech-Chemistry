// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MembraneFeedstocks.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Fixed polymer grades and support materials. Membrane assembly and durability remain separate. */
final class MembranePolymers {
    private static final Species ALCOHOL = stream("polyvinyl_alcohol", DUST);
    private static final Species POLYPYRROLE = stream("polypyrrole", DUST);
    private static final Species POLYSULFONE = stream("polysulfone", DUST);
    private static final Species CHLOROSULFONIC = reagent("chlorosulfonic_acid", "HSO3Cl");

    private MembranePolymers() {}

    static void register(Builder catalog) {
        catalog.formulate("membrane/polyvinyl_alcohol", new Formulation(
                        "One acetate charge gives two polymer dusts and a bucket of acetic acid.",
                        amounts(PolymerReactions.PVAC.amount(1000)),
                        amounts(ALCOHOL.amount(2), ACETIC_ACID.amount(1000))),
                ROASTING.heated(REACTION_FURNACE, "polyvinyl_alcohol_dust", 200, 1830, 2000)
                        .using(SolutionReactions.CAUSTIC.amount(1000)));
        catalog.formulate("membrane/polyacrylamide", blend("The blacklight cures one bucket into one polymer dust.",
                        stream("polyacrylamide", DUST).amount(1), MONOMER.amount(1000)),
                POLYMERIZATION.run(POLYMERIZER, "polyacrylamide", 300, 1920).using(Species.item("gtceu:blacklight").amount(1)));
        catalog.formulate("membrane/polyacrylic_acid", new Formulation(
                        "The four-bucket ester charge spends the titanium additive and returns methyl acetate.",
                        amounts(METHYL_ACRYLATE.amount(4000), ACETIC_ACID.amount(4000), TITANIUM_TETRACHLORIDE.amount(100)),
                        amounts(stream("polyacrylic_acid", DUST).amount(16), METHYL_ACETATE.amount(4000))),
                POLYMERIZATION.run(POLYMERIZER, "polyacrylic_acid_dust", 200, 300));
        hydrogel(catalog);
        sulfone(catalog);
        fluoropolymers(catalog);
    }

    private static void hydrogel(Builder catalog) {
        catalog.formulate("membrane/polypyrrole", new Formulation(
                        "The oxidizing bath returns water and acetic acid in separate tanks.",
                        amounts(compoundDust("pyrrole", 1, "C4H5N").amount(2), PEROXYACETIC.amount(1000)),
                        amounts(POLYPYRROLE.amount(2), WATER.amount(1000), ACETIC_ACID.amount(1000))),
                POLYMERIZATION.run(POLYMERIZER, "polypyrrole", 400, 7680));
        catalog.formulate("membrane/hydrogel", new Formulation(
                        "Four dusts of hydrogel are collected. The full dioxane charge leaves through a tank.",
                        amounts(compoundDust("dicarboxy_biphenyl", 1, "C14H10O4").amount(1), dust("nickel", 1, "Ni").amount(1),
                                POLYPYRROLE.amount(1), WATER.amount(1000), DIOXANE.amount(1000)),
                        amounts(stream("bpdc_ni_ppy_hydrogel", DUST).amount(4), DIOXANE.amount(1000))),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "bpdc_ni_ppy_hydrogel", 600, 7680));
    }

    private static void sulfone(Builder catalog) {
        catalog.formulate("membrane/polysulfone", new Formulation(
                        "A bucket of hydroquinone gives four polymer dusts and a separate acid cut.",
                        amounts(HYDROQUINONE.amount(1000), CHLOROSULFONIC.amount(1000)),
                        amounts(POLYSULFONE.amount(4), HYDROCHLORIC_ACID.amount(1000))),
                POLYMERIZATION.run(POLYMERIZER, "polysulfone_dust", 400, 7680));
        var carrier = stream("polysulfone_polyvinylpyrrolidone_blend", DUST);
        catalog.formulate("membrane/polysulfone_blend", blend(
                        "One ingot of polyvinylpyrrolidone binds two polysulfone dusts.", carrier.amount(3),
                        POLYSULFONE.amount(2), stream("polyvinylpyrrolidone", LIQUID).amount(144)),
                MIXING.run(MIXER, carrier.path(), 240, 491520));
        catalog.formulate("membrane/sulfonated_peek", new Formulation(
                        "The polymer cut leaves one dust of sodium fluoride and one bucket of carbon dioxide.",
                        amounts(compoundDust("difluorobenzophenone", 24, "C13H8F2O").amount(24),
                                SODA_ASH.amount(6), SULFONATED.amount(1000)),
                        amounts(salt("sodium_fluoride", 2, "NaF").amount(1),
                                stream("sulfonated_polyether_ether_ketone", LIQUID).amount(2592), CARBON_DIOXIDE.amount(1000))),
                POLYMERIZATION.run(POLYMERIZER, "sodium_fluoride_dust", 250, 122880).inCleanroom());
    }

    private static void fluoropolymers(Builder catalog) {
        catalog.formulate("membrane/polyvinylidene_fluoride", blend(
                        "Each 192 mB gas dose produces two dusts of polymer.",
                        stream("polyvinylidene_fluoride", DUST).amount(2), OXYGEN.amount(1000), DIFLUOROETHYLENE.amount(192)),
                POLYMERIZATION.run(POLYMERIZER, "polyvinylidene_fluoride_dust", 160, 30).circuit(1));
        var acid = stream("perfluorooctanesulfonic_acid", LIQUID);
        catalog.formulate("membrane/perfluorooctanesulfonic_acid", new Formulation(
                        "The furnace fixes the three acid volumes independently of the fluorine assay.",
                        amounts(OCTANE.amount(1000), FLUORINE.amount(36000), CHLOROSULFONIC.amount(1000)),
                        amounts(HYDROFLUORIC_ACID.amount(72000), acid.amount(1000), HYDROCHLORIC_ACID.amount(1000))),
                ROASTING.heated(REACTION_FURNACE, "hydrofluoric_acidperfluorooctanesulfonic_acid", 1200, 3600, 6000));
        var polymer = stream("perfluorosulfonic_acid_polytetrafluoroethylene_copolymer", DUST);
        catalog.formulate("membrane/fluorinated_copolymer", blend(
                        "Two initiator dusts are spent for ten dusts of copolymer.", polymer.amount(10),
                        compoundDust("benzoyl_peroxide", 28, "C14H10O4").amount(1),
                        compoundDust("bromo_succinimide", 12, "C4H4BrNO2").amount(1),
                        TETRAFLUOROETHYLENE.amount(6000), acid.amount(4000)),
                POLYMERIZATION.run(POLYMERIZER, polymer.path() + "_dust", 1200, 72000));
    }

    static void pack(Builder catalog, Keys keys) {
        var support = stream("metallochaperone_biomaterial", DUST);
        catalog.formulate("membrane/metallochaperone", blend(
                        "The six-dust blend consumes both proteins and one nanonet layer.", support.amount(6),
                        keys.dust(METALLOCHAPERONE_PROTEIN).amount(2), keys.dust(OSMOTIC_PUMP_PROTEIN).amount(1),
                        keys.dust(TRITIUM_NANONET_LAYER).amount(1), ALCOHOL.amount(2)),
                MIXING.run(MIXER, support.path(), 600, 30720));
    }
}
