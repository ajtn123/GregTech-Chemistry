// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Blending.blend;
import static cc.aoii.chemistry.reaction.IndustrialSalts.PHOSPHORUS;
import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ProcessBlends.fluid;
import static cc.aoii.chemistry.reaction.ProcessBlends.powder;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.BIOCHEMICAL_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BIOCHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Fixed GT machine charges. The item counts and fluid yields belong to the game's progression. */
final class BiochemicalBatches {
    private static final Species SUGAR = dust("sugar", 3, "CH2O");
    private static final Species GLUTAMINE = compoundDust("glutamine", 20, "C5H10N2O3");
    private static final Species BIOMASS = feed("biomass", LIQUID);
    private static final Species MEDIUM = feed("raw_growth_medium", LIQUID);

    private BiochemicalBatches() {}

    private static Route run(String path, int ticks, int eu) {
        return BIOCHEMICAL_REACTIONS.run(BIOCHEMICAL_REACTOR, path, ticks, eu);
    }

    static void register(Builder catalog) {
        catalog.formulate("biochemical/bulk", blend("The bulk recipe fills a 100-bucket output tank.",
                        MEDIUM.amount(100000), GLUTAMINE.amount(20), fluid("biomediumraw").amount(1000),
                        feed("mutagen", LIQUID).amount(1000), BIOMASS.amount(100000)),
                run("rawgrowthmedium", 20, 8388608));
    }

    static void pack(Builder catalog, Keys keys) {
        intermediates(catalog, keys);
        media(catalog, keys);
        membranes(catalog, keys);
    }

    private static void intermediates(Builder catalog, Keys keys) {
        catalog.formulate("biochemical/succinate", blend("The dust item here is spent on each charge.",
                        compoundDust("succinic_acid", 14, "C4H6O4").amount(14), SUGAR.amount(24),
                        keys.dust(ESCHERICIA_COLI).amount(1)),
                run("succinic_acid_dust", 200, 480));
        catalog.formulate("biochemical/anhydride", new Formulation(
                        "One imide charge yields eleven anhydride dusts and a bucket of ammonia.",
                        amounts(compoundDust("succinimide", 12, "C4H5NO2").amount(12),
                                keys.dust(BREVIBACTERIUM_FLAVIUM).amount(1)),
                        amounts(compoundDust("succinic_anhydride", 11, "C4H4O3").amount(11), AMMONIA.amount(1000))),
                run("succinic_anhydride", 50, 7680));
        catalog.formulate("biochemical/linoleic_acid", blend("Six dust items are consumed per bucket.",
                        fluid("linoleic_acid").amount(1000), keys.dust(YEAST).amount(6), BIOMASS.amount(1000)),
                run("linoleic_acid", 200, 480));
        catalog.formulate("biochemical/chitosan", blend("Eight dust items upgrade one bucket of polymer.",
                        fluid("chitosan").amount(1000), keys.dust(BIFIDOBACTERIUM_BREVE).amount(8),
                        fluid("chitin").amount(1000)),
                run("chitosan", 100, 1920));
        catalog.formulate("biochemical/biotin", blend("One tank of each gas yields one bucket of product.",
                        fluid("biotin").amount(1000), keys.dust(CUPRIAVIDUS_NECATOR).amount(2),
                        SUGAR.amount(2), HYDROGEN.amount(1000), NITROGEN.amount(1000)),
                run("biotin", 40, 7680));
        catalog.formulate("biochemical/lipoic_acid", blend("The sterile route spends both dust stacks.",
                        fluid("lipoic_acid").amount(1000), keys.dust(BREVIBACTERIUM_FLAVIUM).amount(8),
                        SULFUR.amount(4), BIOMASS.amount(1000)),
                run("alpha_lipoic_acid", 200, 1920).inRoom(STERILE));
    }

    private static void media(Builder catalog, Keys keys) {
        var clear = Species.solution("gregtech_chemistry:clear_ammonia_solution", 1000, AMMONIA, DISTILLED_WATER);
        catalog.formulate("biochemical/glutamine", blend("A bucket of mixer solution yields forty dusts.",
                        GLUTAMINE.amount(40), keys.dust(BREVIBACTERIUM_FLAVIUM).amount(4), SUGAR.amount(4),
                        clear.amount(1000)),
                run("clear_ammonia_solution", 500, 7680));
        // The two legacy paths differ by underscores and intentionally share the same output grade.
        catalog.formulate("biochemical/medium", blend("Four separate tanks supply the lower-power recipe.",
                        MEDIUM.amount(4000), GLUTAMINE.amount(20), keys.liquid(BASIC_FIBROBLAST_GROWTH_FACTOR).amount(1000),
                        reagent("ammonium_nitrate_solution", "N2H4O3").amount(1000),
                        keys.liquid(B27_SUPPLEMENT).amount(1000), keys.liquid(EPIDERMAL_GROWTH_FACTOR).amount(1000)),
                run("raw_growth_medium", 500, 480));
        catalog.formulate("biochemical/agar", blend("Three stacks of sixteen items give eight buckets.",
                        fluid("unknownnutrientagar").amount(8000), SALT.amount(16), feed("meat", DUST).amount(16),
                        feed("agar", DUST).amount(16), keys.liquid(UNKNOWN_WATER).amount(4000), PHTHALIC_ACID.amount(4000)),
                run("unknownnutrientagar", 400, 1920));
    }

    private static void membranes(Builder catalog, Keys keys) {
        var atp = powder("adenosine_triphosphate_disodium_salt");
        catalog.formulate("biochemical/atp", new Formulation(
                        "The twelve-dust charge returns one bucket of water.",
                        amounts(SUGAR.amount(2), SODIUM.amount(2), PHOSPHORUS.amount(3),
                                AMMONIA.amount(5000), keys.liquid(BACTERIAL_GROWTH_MEDIUM).amount(1000)),
                        amounts(atp.amount(12), WATER.amount(1000))),
                run(atp.path(), 600, 7680).inRoom(STERILE));
        var cells = keys.liquid(ANIMAL_CELLS);
        catalog.formulate("biochemical/metallochaperone", blend("Three dusts feed the membrane mixer.",
                        keys.dust(METALLOCHAPERONE_PROTEIN).amount(3), GLUTAMINE.amount(1),
                        dust("copper", 1, "Cu").amount(1), cells.amount(1000)),
                run("metallochaperone_protein", 600, 7680).inRoom(STERILE));
        var pump = keys.dust(OSMOTIC_PUMP_PROTEIN);
        catalog.formulate("biochemical/osmotic_pump", blend("The mixer and the catalyst recipe share this grade.",
                        pump.amount(3), GLUTAMINE.amount(1), atp.amount(1), cells.amount(1000)),
                run("osmotic_pump_protein", 600, 7680).inRoom(STERILE));
        catalog.formulate("biochemical/proton_pump", blend("Two pump dusts plus one salt dust give three dusts.",
                        keys.dust(PROTON_PUMP_ATP_SYNTHASE).amount(3), pump.amount(2), atp.amount(1)),
                run("proton_pump_atp_synthase", 800, 30720).inRoom(STERILE));
    }
}
