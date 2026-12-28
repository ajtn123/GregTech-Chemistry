// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.IndustrialSalts.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** One dust per fired ceramic unit. Gem-grade cubic zirconia keeps its three-dust GT convention. */
final class CeramicReactions {
    private static final Species BORON = dust("boron", 1, "B");

    private CeramicReactions() {}

    static void pack(Builder catalog, Keys keys) {
        oxides(catalog, keys);
        borides(catalog, keys);
        nitrides(catalog, keys);
        catalog.add("ceramic/hydroxyapatite", RULE,
                balance(of(CeramicFeedstocks.WET_APATITE), of(ceramic(keys, HYDROXYAPATITE_CERAMIC, "Ca5P3O13H"), WATER)),
                DEHYDRATION.run(DEHYDRATOR, "hydroxyapatite_ceramic_dust", 10, 120));

        var sulfate = salt("strontium_sulfate", 6, "SrSO4");
        var carbonate = ceramic(keys, STRONTIUM_CARBONATE_CERAMIC, "SrCO3");
        // A single diluted-acid charge contains two formula units. Spend one support per ceramic.
        catalog.supported("ceramic/strontium", balance(of(sulfate, CARBON_DIOXIDE, WATER), of(carbonate, DILUTED_SULFURIC)),
                Species.stream("gtceu:hafnium", CATALYST).amount(2),
                CHEMICAL_REACTIONS.run(REACTOR, "strontium_carbonate_ceramic_dust", 520, 120));
    }

    private static void oxides(Builder catalog, Keys keys) {
        var hydroxide = salt("barium_hydroxide", 5, "BaO2H2");
        catalog.add("ceramic/titanate", RULE, balance(of(CeramicFeedstocks.TITANIA, hydroxide),
                        of(ceramic(keys, BARIUM_TITANATE_CERAMIC, "BaTiO3"), WATER)),
                CHEMICAL_REACTIONS.run(LARGE_REACTOR, "barium_titanate_ceramic_dust", 100, 240).circuit(5));
        catalog.add("ceramic/cobalt", RULE,
                balance(of(dust("cobalt", 1, "Co"), OXYGEN), of(ceramic(keys, COBALT_OXIDE_CERAMIC, "CoO"))),
                CHEMICAL_REACTIONS.run(REACTOR, "cobalt_oxide_ceramic_dust", 100, 480).circuit(5));
        catalog.add("ceramic/lime", RULE, balance(of(QUICKLIME), of(ceramic(keys, CALCIUM_OXIDE_CERAMIC, "CaO"))),
                DEHYDRATION.run(DEHYDRATOR, "calcium_oxide_ceramic_dust", 200, 1920));

        // Core's "silica" grade is NqO. The extra peroxide decomposes and the enriched seed is spent.
        var enriched = NaquadahReactions.Grade.ENRICHED.hot;
        var seed = enriched.grade(enriched.id(), TINY_DUST, 9);
        var oxide = ceramic(keys, SILICA_CERAMIC, "NqO");
        var oxidation = balance(of(dust("naquadah", 1, "Nq"), HYDROGEN_PEROXIDE), of(oxide, WATER));
        var decomposition = balance(of(HYDROGEN_PEROXIDE), of(WATER, OXYGEN));
        catalog.add("ceramic/naquadah", RULE, Equation.combine(oxidation, decomposition).consumeAid(seed.amount(1)),
                CHEMICAL_REACTIONS.run(REACTOR, "silica_ceramic_dust", 260, 120));

        catalog.add("ceramic/cubic_zirconia", RULE,
                balance(of(dust("zirconium", 1, "Zr"), OXYGEN), of(Species.of(keys.id(CUBIC_ZIRCONIA), DUST, 3, "ZrO2"))),
                ROASTING.heated(REACTION_FURNACE, "cubic_zirconia_dust", 360, 480, 2600));
        catalog.add("ceramic/tellurate", RULE,
                balance(of(dust("tellurium", 1, "Te"), OXYGEN), of(ceramic(keys, TELLURATE_CERAMICS, "TeO3"))),
                ROASTING.heated(REACTION_FURNACE, "tellurate_ceramics_dust", 5, 480, 8600).circuit(3));
        catalog.add("ceramic/lithium", RULE,
                balance(of(dust("lithium", 1, "Li"), OXYGEN), of(ceramic(keys, LITHIUM_OXIDE_CERAMICS, "Li2O"))),
                ROASTING.heated(REACTION_FURNACE, "lithium_oxide_ceramics_dust", 5, 240, 2500).circuit(5).times(2));
    }

    private static void borides(Builder catalog, Keys keys) {
        var mix = ceramic(keys, TUNGSTEN_BORON_MIXTURE, "WB4");
        catalog.add("ceramic/tungsten_mix", RULE, balance(of(dust("tungsten", 1, "W"), BORON), of(mix)),
                MIXING.run(MIXER, "tungsten_boron_mixture_dust", 100, 480).circuit(2));
        catalog.add("ceramic/tungsten", RULE, balance(of(mix), of(ceramic(keys, TUNGSTEN_TETRABORIDE_CERAMICS, "WB4"))),
                ROASTING.heated(REACTION_FURNACE, "tungsten_tetraboride_ceramics_dust", 100, 480, 3475));
        var boride = ceramic(keys, THULIUM_HEXABORIDE_CERAMICS, "TmB6");
        catalog.add("ceramic/thulium", RULE,
                balance(of(dust("thulium", 1, "Tm"), BORON), of(boride)).consumeAid(gas("argon", "Ar").amount(1000)),
                ROASTING.heated(REACTION_FURNACE, "thulium_hexaboride_ceramics_dust", 5, 960, 2775));
    }

    private static void nitrides(Builder catalog, Keys keys) {
        catalog.add("ceramic/silicon", RULE,
                balance(of(SILICON, NITROGEN), of(ceramic(keys, SILICON_NITRIDE_CERAMIC, "Si3N4"))),
                ROASTING.heated(REACTION_FURNACE, "silicon_nitride_ceramic_dust", 5, 240, 4500).circuit(5));
        catalog.add("ceramic/titanium", RULE,
                balance(of(TITANIUM, NITROGEN), of(ceramic(keys, TITANIUM_NITRIDE_CERAMIC, "TiN"))),
                ROASTING.heated(REACTION_FURNACE, "titanium_nitride_ceramic_dust", 5, 480, 3400).times(2));
    }

    private static Species ceramic(Keys keys, PackReagent material, String formula) {
        return Species.of(keys.id(material), DUST, 1, formula);
    }
}
