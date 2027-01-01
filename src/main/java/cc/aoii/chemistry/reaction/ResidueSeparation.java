// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MineralProcessing.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.RareEarthReactions.solution;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;
import static cc.aoii.chemistry.reaction.Recovery.roll;
import static cc.aoii.chemistry.reaction.SolutionReactions.CAUSTIC;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Keep the two residue weights separate through drying, reduction and three magnetic fractions. */
final class ResidueSeparation {
    private final ReactionCatalog.Builder catalog;
    private final PackReagent.Keys keys;
    private final Species.Portion magnet;

    ResidueSeparation(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        this.catalog = catalog;
        this.keys = keys;
        magnet = keys.item(SEPARATION_ELECTROMAGNET).amount(1);
    }

    void register() {
        var oxidizer = reagent("dioxygen_difluoride", "O2F2");
        var uncommon = keys.dust(UNCOMMON_RESIDUES);
        catalog.recover("residue/wash", Recovery.of("Most of the alkaline wash returns as mother liquor.",
                        amounts(CAUSTIC.amount(1000), residue("stone_dust_residue").amount(24)),
                        amounts(uncommon.amount(1), dust("magnetite", 7, "Fe3O4").amount(1),
                                CAUSTIC.amount(925), RED_MUD.amount(75))),
                MINERAL_SEPARATION.run(REACTOR, "uncommon_residues_output", 40, 120));
        catalog.add("residue/oxidizer", ReactionCatalog.Method.RULE, Equation.balance(of(OXYGEN, FLUORINE), of(oxidizer)),
                MINERAL_SEPARATION.run(REACTOR, "dioxygen_difluoride_output", 80, 200)
                        .using(keys.item(MICROFOCUS_X_RAY_TUBE).amount(1)));
        catalog.recover("residue/oxidation", Recovery.of("Only part of the mineral fraction reacts in this pass.",
                        amounts(uncommon.amount(1), oxidizer.amount(1000)),
                        amounts(keys.dust(PARTIALLY_OXIDIZED_RESIDUES).amount(1))),
                MINERAL_SEPARATION.run(REACTOR, "partially_oxidized_residues_output", 80, 120));
        var bedrockGas = Species.stream(keys.id(BEDROCK_GAS), Species.Form.GAS);
        catalog.recover("residue/metal_bath", Recovery.of("A bedrock gas bath leaves the metal-bearing grade.",
                        amounts(keys.dust(PARTIALLY_OXIDIZED_RESIDUES).amount(1), bedrockGas.amount(100)),
                        amounts(residue("metal_residue").amount(1))),
                CHEMICAL_BATHS.run(CHEMICAL_BATH, "metal_residue_dust", 200, 122880));
        var liquor = solution("oxidized_residual_solution");
        catalog.recover("residue/inert", Recovery.of("The magnetic wash leaves the inert residue as a solid.",
                        amounts(residue("metal_residue").amount(10), DISTILLED_WATER.amount(10000)),
                        amounts(keys.dust(INERT_RESIDUES).amount(1), liquor.amount(10000))),
                CENTRIFUGATION.run(CENTRIFUGE, "inert_residues_dust", 200, 491520).using(magnet));
        catalog.recover("residue/dry", Recovery.of("Both oxide grades precipitate from the residual solution.",
                        amounts(liquor.amount(2000)),
                        amounts(keys.dust(OXIDIZED_RESIDUES).amount(1), keys.dust(HEAVY_OXIDIZED_RESIDUES).amount(1))),
                MINERAL_SEPARATION.run(DEHYDRATOR, "oxidized_residues_output", 80, 3000));
        separate("metallic_residues", OXIDIZED_RESIDUES, METALLIC_RESIDUES, DIAMAGNETIC_RESIDUES,
                PARAMAGNETIC_RESIDUES, FERROMAGNETIC_RESIDUES, UNCOMMON_RESIDUES);
        separate("heavy_metallic_residues", HEAVY_OXIDIZED_RESIDUES, HEAVY_METALLIC_RESIDUES, HEAVY_DIAMAGNETIC_RESIDUES,
                HEAVY_PARAMAGNETIC_RESIDUES, HEAVY_FERROMAGNETIC_RESIDUES, EXOTIC_HEAVY_RESIDUES);
        metals();
        finish();
    }

    private void separate(String name, PackReagent oxide, PackReagent metal, PackReagent diamagnetic,
                          PackReagent paramagnetic, PackReagent ferromagnetic, PackReagent remainder) {
        var product = keys.dust(metal);
        catalog.recover("residue/reduce/" + name, Recovery.of("The furnace returns dilute acid from fluoride residues.",
                        amounts(keys.dust(oxide).amount(10), HYDROGEN.amount(60000)),
                        amounts(product.amount(1), DILUTE_HF.amount(40000))),
                MINERAL_SEPARATION.heated(REACTION_FURNACE, name + "_output", 1600, 1920, 3500));
        catalog.recover("residue/split/" + name, Recovery.of("Three magnetic fractions and one residual dust.",
                        amounts(product.amount(10)), amounts(keys.dust(diamagnetic).amount(3), keys.dust(paramagnetic).amount(3),
                                keys.dust(ferromagnetic).amount(3), keys.dust(remainder).amount(1))),
                MINERAL_SEPARATION.run(CENTRIFUGE, name + "_input", 80, 7680).using(magnet));
    }

    private void metals() {
        fraction(DIAMAGNETIC_RESIDUES, 100, CALCIUM, dust("zinc", 1, "Zn"), dust("copper", 1, "Cu"),
                dust("gallium", 1, "Ga"), dust("beryllium", 1, "Be"), dust("tin", 1, "Sn"));
        fraction(PARAMAGNETIC_RESIDUES, 100, SODIUM, dust("potassium", 1, "K"), MAGNESIUM, TITANIUM,
                dust("vanadium", 1, "V"), dust("manganese", 1, "Mn"));
        fraction(FERROMAGNETIC_RESIDUES, 100, dust("iron", 1, "Fe"), dust("nickel", 1, "Ni"), dust("cobalt", 1, "Co"));
        fraction(HEAVY_DIAMAGNETIC_RESIDUES, 120, dust("lead", 1, "Pb"), dust("cadmium", 1, "Cd"),
                dust("indium", 1, "In"), dust("gold", 1, "Au"), dust("bismuth", 1, "Bi"));
        var uranium = new Species("gtceu:uranium_235", Species.Form.DUST, 1, Map.of("U-235", 1), 0);
        fraction(HEAVY_PARAMAGNETIC_RESIDUES, 120, dust("thorium", 1, "Th"), uranium, dust("tungsten", 1, "W"),
                dust("hafnium", 1, "Hf"), dust("tantalum", 1, "Ta"), dust("thallium", 1, "Tl"));
        fraction(HEAVY_FERROMAGNETIC_RESIDUES, 120, ResinColumn.DYSPROSIUM.metal());
    }

    private void fraction(PackReagent key, int ticks, Species... trace) {
        var path = key.name().toLowerCase(java.util.Locale.ROOT);
        var rolls = new Recovery.Roll[trace.length];
        for (int i = 0; i < trace.length; i++) rolls[i] = roll(trace[i], 1, 2500);
        Map<Species, Integer> fluids = key == HEAVY_DIAMAGNETIC_RESIDUES
                ? amounts(liquid("mercury", "Hg").amount(36)) : Map.of();
        catalog.recover("residue/trace/" + path, Recovery.of("Each metal has an independent abundance in this grade.",
                        amounts(keys.dust(key).amount(6)), fluids, rolls),
                MINERAL_SEPARATION.run(CENTRIFUGE, path + "_input", ticks, 3000));
    }

    private void finish() {
        catalog.recover("residue/acid", Recovery.of("The inert fraction carries the ultra-acidic liquid.",
                        amounts(HELIUM_HYDRIDE.amount(1000), keys.dust(CLEAN_INERT_RESIDUES).amount(1)),
                        amounts(ULTRAACIDIC.amount(1000))),
                MINERAL_SEPARATION.run(MIXER, "ultraacidic_residue_solution_output", 160, 1920));
        catalog.recover("residue/matrix", Recovery.of("The full matrix is a product. The caustic solution recirculates.",
                        amounts(keys.dust(EXOTIC_HEAVY_RESIDUES).amount(16), SODIUM_HYDROXIDE.amount(3),
                                keys.item(PROTONATED_FULLERENE_SIEVING_MATRIX).amount(1), WATER.amount(2000)),
                        amounts(keys.item(SATURATED_FULLERENE_SIEVING_MATRIX).amount(1), CAUSTIC.amount(1000))),
                MINERAL_SEPARATION.run(MIXER, "exotic_heavy_residues_input", 40, 1966080));
        if (keys.has(SATURN_RING_GRUNT)) {
            catalog.recover("residue/asteroid", Recovery.of("Acid washing exposes a fragment from Saturn's rings.",
                            amounts(keys.item(SATURN_RING_GRUNT).amount(1), SULFURIC_ACID.amount(100)),
                            amounts(keys.dust(ASTEROID_FRAGMENT).amount(1), TITANYL_SULFATE.amount(100))),
                    MINERAL_SEPARATION.run(CHEMICAL_BATH, "asteroid_fragment_dust", 400, 1920));
        }
        catalog.recover("residue/uelibrium", Recovery.of("The dispersant separates a dense fraction from Saturn ring dust.",
                        amounts(keys.dust(ASTEROID_FRAGMENT).amount(16), keys.liquid(COSMIC_DUST_DISPERSANT).amount(1000)),
                        amounts(keys.dust(UELIBRIUM).amount(1), Species.stream("gtceu:stone", Species.Form.DUST).amount(15))),
                MINERAL_SEPARATION.run(CENTRIFUGE, "uelibrium_dust", 600, 122880));
    }
}
