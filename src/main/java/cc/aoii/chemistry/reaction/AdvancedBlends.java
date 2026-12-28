// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.ProcessBlends.generator;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Late-game mixes with retained fields, explicit plasma feeds and separate isotope inventories. */
final class AdvancedBlends {
    private AdvancedBlends() {}

    static void register(ReactionCatalog.Builder catalog, Keys keys) {
        var helium = HELIUM.grade(HELIUM.id(), PLASMA, 1000);
        var nitrogen = NITROGEN.grade(NITROGEN.id(), PLASMA, 1000);
        var crude = keys.liquid(DIMENSIONALLY_TRANSCENDENT_CRUDE_CATALYST);
        catalog.formulate("mix/crude_catalyst", new Formulation("Spend one resonating gem in the two plasmas.",
                        amounts(keys.item(RESONATING_GEM).amount(1), nitrogen.amount(1000), helium.amount(1000)),
                        amounts(crude.amount(1000))),
                MIXING.run(MIXER, "dimensionallytranscendentcrudecatalyst", 200, 503316480));
        catalog.formulate("mix/concentrated_hyperfuel", new Formulation("The crude catalyst is spent during concentration.",
                        amounts(dust("hassium", 1, "Hs").amount(1), dust("oganesson", 1, "Og").amount(1),
                                keys.liquid(HYPER_FUEL_4).amount(1000), crude.amount(1000)),
                        amounts(keys.liquid(CONCENTRATION_MIXING_HYPER_FUEL_1).amount(1000))),
                MIXING.run(MIXER, "concentration_mixing_hyper_fuel_1", 800, 134217728));
        var sun = keys.liquid(SUNNARIUM);
        catalog.formulate("mix/sunnarium", new Formulation("Hold liquid sunshine in the UIV field.",
                        amounts(helium.amount(1000), keys.liquid(LIQUID_SUNSHINE).amount(1000)), amounts(sun.amount(1000))),
                MIXING.run(MIXER, "sunnarium", 400, 125829120).using(generator("uiv")));
        catalog.formulate("mix/phototuning", new Formulation("One charge gives sixteen buckets of phototuning agent.",
                        amounts(keys.dust(PHOTONIC_KRISTALLITE).amount(8), sun.amount(576),
                                keys.liquid(TRANSCENDING_MATTER).amount(2000)),
                        amounts(ProcessBlends.fluid("phototuning_agent").amount(16000))),
                MIXING.run(MIXER, "phototuning_agent", 1180, 16777214).circuit(3));
        catalog.formulate("mix/heavy_quarks", new Formulation("Mix three parts heavy quarks and one part light.",
                        amounts(Species.stream(keys.id(HEAVY_QUARKS), GAS).amount(750),
                                Species.stream(keys.id(LIGHT_QUARKS), GAS).amount(250)),
                        amounts(Species.stream(keys.id(HEAVY_QUARK_ENRICHED_MIXTURE), GAS).amount(1000))),
                MIXING.run(MIXER, "heavy_quark_enriched_mixture", 100, 32500000).inCleanroom());
        catalog.formulate("mix/antihydrogen", new Formulation("The UV field generator stays in its slot.",
                        amounts(keys.liquid(POSITIVE_ELECTRON).amount(200), keys.liquid(ANTIPROTON).amount(200)),
                        amounts(keys.liquid(ANTIHYDROGEN).amount(200))),
                MIXING.run(MIXER, "antihydrogen", 400, 491520).using(generator("uv")));

        var titanium = new Species(keys.id(TITANIUM_50), LIQUID, 144, Map.of("Ti-50", 1), 0);
        var scandium = Species.of("gtceu:scandium", LIQUID, 144, "Sc");
        var alloy = Species.solution(keys.id(SCANDIUM_TITANIUM_50_MIXTURE), 288, titanium, scandium);
        catalog.add("mix/scandium_titanium", RULE,
                new Equation(amounts(titanium.amount(144), scandium.amount(144)), amounts(alloy.amount(288))),
                MIXING.run(MIXER, "scandium_titanium_50_mixture", 120, 7680));
        var target = new Species(keys.id(OGANESSON_BREEDING_BASE), LIQUID, 1008, Map.of("Ti-50", 5, "Cf", 2), 0);
        catalog.add("mix/oganesson_base", HANDWRITTEN,
                new Equation(amounts(titanium.amount(1440), Species.of("gtceu:californium", LIQUID, 144, "Cf").amount(576)),
                        amounts(target.amount(2016))),
                MIXING.run(MIXER, "oganesson_breeding_base", 480, 7680));
    }
}
