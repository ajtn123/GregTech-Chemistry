// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CENTRIFUGE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.MIXER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MIXING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Powder recipes name the charge. Its elemental composition follows the actual grade of every input. */
final class PowderBlends {
    private static final Species ALUMINIUM = dust("aluminium", 1, "Al");
    private static final Species ANTIMONY = dust("antimony", 1, "Sb");
    private static final Species ARSENIC = dust("arsenic", 1, "As");
    private static final Species BARIUM = dust("barium", 1, "Ba");
    private static final Species BORON = dust("boron", 1, "B");
    private static final Species CHROMIUM = dust("chromium", 1, "Cr");
    private static final Species COBALT = dust("cobalt", 1, "Co");
    private static final Species COPPER = dust("copper", 1, "Cu");
    private static final Species GALLIUM = dust("gallium", 1, "Ga");
    private static final Species GOLD = dust("gold", 1, "Au");
    private static final Species INDIUM = dust("indium", 1, "In");
    private static final Species IRIDIUM = dust("iridium", 1, "Ir");
    private static final Species IRON = dust("iron", 1, "Fe");
    private static final Species LEAD = dust("lead", 1, "Pb");
    private static final Species MANGANESE = dust("manganese", 1, "Mn");
    private static final Species MOLYBDENUM = dust("molybdenum", 1, "Mo");
    private static final Species NAQUADAH = dust("naquadah", 1, "Nq");
    private static final Species NICKEL = dust("nickel", 1, "Ni");
    private static final Species OSMIUM = dust("osmium", 1, "Os");
    private static final Species PHOSPHORUS = dust("phosphorus", 1, "P");
    private static final Species RHODIUM = dust("rhodium", 1, "Rh");
    private static final Species RUTHENIUM = dust("ruthenium", 1, "Ru");
    private static final Species SILVER = dust("silver", 1, "Ag");
    private static final Species STEEL = dust("steel", 1, "Fe");
    private static final Species TIN = dust("tin", 1, "Sn");
    private static final Species TRINIUM = dust("trinium", 1, "Ke");
    private static final Species TUNGSTEN = dust("tungsten", 1, "W");
    private static final Species URANIUM = new Species("gtceu:uranium_238", DUST, 1, Map.of("U-238", 1), 0);
    private static final Species VANADIUM = dust("vanadium", 1, "V");
    private static final Species ZINC = dust("zinc", 1, "Zn");

    private final ReactionCatalog.Builder catalog;

    PowderBlends(ReactionCatalog.Builder catalog) {
        this.catalog = catalog;
    }

    void register() {
        commonMetals();
        refractoryMetals();
        electronics();
        superconductors();
        compounds();
        industrial();
    }

    /** Dry mixers retain the combined dust count. Wet or compacted charges specify a yield separately. */
    private Species alloy(String path, int ticks, int power, int circuit, Species.Portion... feeds) {
        int dusts = 0;
        for (var feed : feeds) {
            if (feed.species().form() != DUST) throw new IllegalArgumentException("Wet alloy charge " + path);
            dusts = Math.addExact(dusts, feed.amount());
        }
        return blend("gtceu:" + path, dusts, BASE.run(MIXER, path, ticks, power).circuit(circuit), feeds);
    }

    private Species blend(String id, int dusts, ReactionCatalog.Route route, Species.Portion... charge) {
        var feeds = amounts(charge);
        var product = Equation.powder(id, dusts, feeds);
        catalog.add("powder/" + route.path(), PARAMETERIZED, new Equation(feeds, amounts(product.amount(dusts))), route);
        return product;
    }

    /** Reuse the actual upstream powder assay, including the fractions in a single dust. */
    static Species basePowder(String path) {
        var outputs = Reactions.CATALOG.find(MIXER, path).batch().outputs();
        var powder = outputs.keySet().iterator().next();
        if (outputs.size() != 1 || powder.assay() != Species.Assay.POWDER || !powder.path().equals(path)) {
            throw new IllegalArgumentException("Expected a single base alloy " + path);
        }
        return powder;
    }

    private static Species smallMetal(Species metal) {
        return new Species(metal.id(), SMALL_DUST, 4 * metal.units(), metal.atoms(), 0, Species.Assay.POWDER);
    }

    void pack(PackReagent.Keys keys) {
        neutronate(keys.amprosium(DUST));
        var titanium = dust("titanium", 1, "Ti");
        var copper = blend(keys.id(COPPER_ALLOY), 2, MIXING.run(MIXER, "copper_alloy_ingot_dust", 120, 30).circuit(2),
                COPPER.amount(1), SILICON.amount(1));
        blend(keys.id(HASTELLOY_N), 25, MIXING.run(MIXER, "hastelloy_n_dust", 1000, 1920).circuit(5),
                IRIDIUM.amount(2), MOLYBDENUM.amount(4), CHROMIUM.amount(2), titanium.amount(2), NICKEL.amount(15));
        blend(keys.id(ALUMINIUM_BRONZE), 7, MIXING.run(MIXER, "aluminium_bronze_dust", 400, 30).circuit(1),
                ALUMINIUM.amount(1), basePowder("bronze").amount(6));
        blend(keys.id(EGLIN_STEEL), 13, MIXING.run(MIXER, "eglin_steel_dust", 600, 120),
                IRON.amount(4), basePowder("kanthal").amount(1), basePowder("invar").amount(5),
                SULFUR.amount(1), SILICON.amount(1), CARBON.amount(1));
        blend(keys.id(NITINOL_A), 5, MIXING.run(MIXER, "nitinol_a_dust", 500, 120).circuit(10),
                NICKEL.amount(2), titanium.amount(3));
        // One output slot. Half of the original 85:10:2:3 charge is exactly five stacks and a circuit.
        blend(keys.id(TITANIUM_TB6), 50, MIXING.run(MIXER, "titanium_tb6_dust", 3250, 480).circuit(14),
                titanium.amount(42), smallMetal(titanium).amount(2), VANADIUM.amount(5),
                STEEL.amount(1), smallMetal(ALUMINIUM).amount(6));
        SpecialtyAlloys.register(catalog, keys, copper);
    }

    private void commonMetals() {
        var electrum = alloy("electrum", 200, 7, 1, GOLD.amount(1), SILVER.amount(1));
        var silver = alloy("sterling_silver", 500, 120, 1, COPPER.amount(1), SILVER.amount(4));
        var rose = alloy("rose_gold", 500, 120, 3, COPPER.amount(1), GOLD.amount(4));
        var brass = alloy("brass", 400, 7, 1, COPPER.amount(3), ZINC.amount(1));
        alloy("bronze", 400, 7, 1, COPPER.amount(3), TIN.amount(1));
        alloy("cobalt_brass", 900, 7, 1, brass.amount(7), ALUMINIUM.amount(1), COBALT.amount(1));
        var bismuth = alloy("bismuth_bronze", 500, 7, 1, dust("bismuth", 1, "Bi").amount(1), brass.amount(4));
        var bronze = alloy("black_bronze", 500, 7, 1, COPPER.amount(3), electrum.amount(2));
        var black = alloy("black_steel", 500, 7, 1, bronze.amount(1), NICKEL.amount(1), STEEL.amount(3));
        alloy("red_steel", 800, 7, 1, rose.amount(1), brass.amount(1), black.amount(4), STEEL.amount(2));
        alloy("blue_steel", 800, 7, 1, silver.amount(1), bismuth.amount(1), black.amount(4), STEEL.amount(2));
        blend("gtceu:potin", 9, MIXING.run(MIXER, "potin", 400, 7).circuit(3),
                COPPER.amount(6), TIN.amount(2), LEAD.amount(1));
        alloy("battery_alloy", 100, 7, 1, LEAD.amount(4), ANTIMONY.amount(1));
        alloy("soldering_alloy", 200, 7, 3, TIN.amount(6), LEAD.amount(3), ANTIMONY.amount(1));
        alloy("cupronickel", 200, 24, 1, COPPER.amount(1), NICKEL.amount(1));
        alloy("magnalium", 100, 7, 1, ALUMINIUM.amount(2), MAGNESIUM.amount(1));

        var invar = alloy("invar", 300, 7, 1, IRON.amount(2), NICKEL.amount(1));
        var stainless = blend("gtceu:stainless_steel", 9, BASE.run(MIXER, "stainless_steel_from_elements", 600, 120)
                        .circuit(3), IRON.amount(6), NICKEL.amount(1), MANGANESE.amount(1), CHROMIUM.amount(1));
        // Both selectors must produce exactly the same alloy from either grade of iron feed.
        catalog.add("powder/stainless_steel_from_invar", PARAMETERIZED,
                new Equation(amounts(IRON.amount(4), invar.amount(3), MANGANESE.amount(1), CHROMIUM.amount(1)),
                        amounts(stainless.amount(9))), BASE.run(MIXER, "stainless_steel_from_invar", 600, 120).circuit(1));
        var tin = TIN.grade(TIN.id(), LIQUID, 144);
        var molten = Species.of("gtceu:tin_alloy", LIQUID, 288, "FeSn");
        catalog.add("powder/tin_alloy", RULE, Equation.balance(of(IRON, tin), of(molten)),
                MIXING.run(MIXER, "tin_alloy", 200, 30).contact(800));
        redstone(electrum);
    }

    /** The pack replaces the ordinary dust mix with a nearby heat requirement and liquid tin. */
    void standalone() {
        neutronate(dust("neutronium", 1, "Nt"));
        blend("gtceu:tin_alloy", 2, MIXING.run(MIXER, "tin_alloy_from_dust", 100, 7).circuit(1),
                TIN.amount(1), IRON.amount(1));
    }

    private void refractoryMetals() {
        alloy("kanthal", 300, 120, 1, IRON.amount(1), ALUMINIUM.amount(1), CHROMIUM.amount(1));
        alloy("nichrome", 500, 120, 2, NICKEL.amount(4), CHROMIUM.amount(1));
        alloy("vanadium_steel", 400, 120, 1, STEEL.amount(7), VANADIUM.amount(1), CHROMIUM.amount(1));
        alloy("ultimet", 900, 480, 1, COBALT.amount(5), CHROMIUM.amount(2), NICKEL.amount(1), MOLYBDENUM.amount(1));
        catalog.add("powder/tungsten_carbide", RULE,
                Equation.balance(of(TUNGSTEN, CARBON), of(dust("tungsten_carbide", 2, "WC"))),
                BASE.run(MIXER, "tungsten_carbide", 200, 1920).circuit(2));
        var tungstenSteel = alloy("tungsten_steel", 200, 1920, 1, TUNGSTEN.amount(1), STEEL.amount(1));
        var hssg = alloy("hssg", 400, 1920, 1, tungstenSteel.amount(5), CHROMIUM.amount(1),
                MOLYBDENUM.amount(2), VANADIUM.amount(1));
        alloy("hsse", 450, 4046, 1, hssg.amount(6), COBALT.amount(1), MANGANESE.amount(1), SILICON.amount(1));
        alloy("hsss", 500, 7680, 2, hssg.amount(6), IRIDIUM.amount(2), OSMIUM.amount(1));
        alloy("niobium_titanium", 200, 7680, 1, dust("niobium", 1, "Nb").amount(1), TITANIUM.amount(1));
        alloy("vanadium_gallium", 400, 1920, 1, VANADIUM.amount(3), GALLIUM.amount(1));
        var osmiridium = alloy("osmiridium", 300, 30720, 1, OSMIUM.amount(1), IRIDIUM.amount(3));
        alloy("naquadah_alloy", 400, 7680, 2, NAQUADAH.amount(2), osmiridium.amount(1), TRINIUM.amount(1));
        alloy("rhodium_plated_palladium", 400, 7680, 1, dust("palladium", 1, "Pd").amount(3), RHODIUM.amount(1));
        alloy("ruridit", 350, 4096, 1, RUTHENIUM.amount(2), IRIDIUM.amount(1));
        alloy("rtm_alloy", 300, 1920, 1, RUTHENIUM.amount(4), TUNGSTEN.amount(2), MOLYBDENUM.amount(1));
    }

    private void electronics() {
        alloy("gallium_arsenide", 200, 7, 1, GALLIUM.amount(1), ARSENIC.amount(1));
        alloy("indium_gallium_phosphide", 200, 7, 1, INDIUM.amount(1), GALLIUM.amount(1), PHOSPHORUS.amount(1));
        alloy("ferrite_mixture", 200, 120, 2, NICKEL.amount(1), ZINC.amount(1), IRON.amount(4));
        blend("gtceu:borosilicate_glass", 8, BASE.run(MIXER, "borosilicate_dust", 200, 7).circuit(1),
                BORON.amount(1), dust("glass", 1, "SiO2").amount(7));
        // The packed graphite grade yields four carbon equivalents at electrolysis.
        catalog.add("powder/graphene", HANDWRITTEN, new Equation(
                        amounts(dust("graphite", 1, "C4").amount(1), SILICON.amount(1), CARBON.amount(4)),
                        amounts(dust("graphene", 1, "C").amount(1)), amounts(SILICON.amount(1), CARBON.amount(7)), ""),
                BASE.run(MIXER, "graphene", 100, 480).circuit(1));
    }

    private void superconductors() {
        alloy("manganese_phosphide", 400, 24, 4, MANGANESE.amount(1), PHOSPHORUS.amount(1));
        alloy("magnesium_diboride", 600, 120, 4, MAGNESIUM.amount(1), BORON.amount(2));
        blend("gtceu:yttrium_barium_cuprate", 13, BASE.run(MIXER, "yttrium_barium_cuprate", 600, 1920).circuit(2),
                dust("yttrium", 1, "Y").amount(1), BARIUM.amount(2), COPPER.amount(3), OXYGEN.amount(7000));
        superconductor("mercury_barium_calcium_cuprate", 16, 400, 120, BARIUM.amount(2), CALCIUM.amount(2),
                COPPER.amount(3), liquid("mercury", "Hg").amount(1000), OXYGEN.amount(8000));
        alloy("uranium_triplatinum", 200, 1920, 4, URANIUM.amount(1), dust("platinum", 1, "Pt").amount(3));
        superconductor("samarium_iron_arsenic_oxide", 4, 100, 7680, dust("samarium", 1, "Sm").amount(1),
                IRON.amount(1), ARSENIC.amount(1), OXYGEN.amount(1000));
        superconductor("indium_tin_barium_titanium_cuprate", 16, 600, 30720, INDIUM.amount(4),
                TIN.amount(2), BARIUM.amount(2), TITANIUM.amount(1), COPPER.amount(7), OXYGEN.amount(14000));
        alloy("uranium_rhodium_dinaquadide", 150, 122880, 4, URANIUM.amount(1), RHODIUM.amount(1), NAQUADAH.amount(2));
        var enriched = new Species("gtceu:enriched_naquadah", DUST, 1, Map.of("Nq-1", 1), 0);
        alloy("enriched_naquadah_trinium_europium_duranide", 175, 491520, 4, enriched.amount(4), TRINIUM.amount(3),
                dust("europium", 1, "Eu").amount(2), dust("duranium", 1, "Dr").amount(1));
    }

    private void neutronate(Species metal) {
        superconductor("ruthenium_trinium_americium_neutronate", 14, 400, 491520, RUTHENIUM.amount(1),
                TRINIUM.amount(2), dust("americium", 1, "Am").amount(1), metal.amount(2),
                OXYGEN.amount(8000));
    }

    private void superconductor(String path, int dusts, int ticks, int power, Species.Portion... charge) {
        blend("gtceu:" + path, dusts, BASE.run(MIXER, path, ticks, power).circuit(4), charge);
    }

    private void redstone(Species electrum) {
        var redstone = Species.stream("gtceu:redstone", DUST);
        var electrotine = Species.stream("gtceu:electrotine", DUST);
        catalog.formulate("powder/electrotine", new Formulation("Electrotine is a prepared grade of redstone.",
                        amounts(redstone.amount(1), electrum.amount(1)), amounts(electrotine.amount(1))),
                BASE.run(MIXER, "electrotine", 200, 7).circuit(1));
        catalog.recover("powder/recover_electrotine", Recovery.of("Only one in eight doses is recovered.",
                        amounts(electrotine.amount(8)), amounts(redstone.amount(1), electrum.amount(1))),
                BASE.run(CENTRIFUGE, "electrotine_separation", 800, 30));
        signalAlloy("red_alloy", COPPER, redstone, 900);
        signalAlloy("blue_alloy", SILVER, electrotine, 1200);
    }

    private void signalAlloy(String name, Species metal, Species additive, int recoveryTicks) {
        var alloy = Species.stream("gtceu:" + name, DUST);
        catalog.formulate("powder/" + name, new Formulation("Four parts of signal dust treat one part of metal.",
                        amounts(metal.amount(1), additive.amount(4)), amounts(alloy.amount(1))),
                BASE.run(MIXER, name, 100, 7).circuit(2));
        catalog.recover("powder/recover_" + name, Recovery.of("Recover the metal and its unassayed signal dust.",
                        amounts(alloy.amount(1)), amounts(additive.amount(4), metal.amount(1))),
                BASE.run(CENTRIFUGE, name + "_separation", recoveryTicks, 30));
    }

    private void compounds() {
        var saltpeter = dust("saltpeter", 5, "KNO3");
        var gunpowder = Species.stream("gtceu:gunpowder", DUST);
        for (var solid : of(Species.stream("gtceu:coal", DUST), Species.stream("gtceu:charcoal", DUST), CARBON)) {
            String path = "gunpowder_from_" + solid.path();
            catalog.formulate("powder/" + path, new Formulation("Bulk powder charge varies with the carbon grade.",
                            amounts(saltpeter.amount(2), SULFUR.amount(1), solid.amount(3)), amounts(gunpowder.amount(6))),
                    BASE.run(MIXER, path, solid == CARBON ? 400 : 600, 7).circuit(1));
        }
        catalog.formulate("powder/rad_away", new Formulation("Prepared RadAway portions use the original GT dose yield.",
                        amounts(dust("potassium_iodide", 2, "KI").amount(5), dust("prussian_blue", 43, "Fe7C18N18").amount(3),
                                dust("diethylenetriaminepentaacetic_acid", 50, "C14H23N3O10").amount(10)),
                        amounts(Species.stream("gtceu:rad_away", DUST).amount(48))),
                BASE.run(MIXER, "rad_away", 60, 480));
    }

    private void industrial() {
        blend("gregtech_chemistry:znfealcl", 4, MIXING.run(MIXER, "znfealcl_dust", 250, 15360),
                ZINC.amount(1), IRON.amount(1), ALUMINIUM.amount(1), CHLORINE.amount(1000));
        blend("gregtech_chemistry:rhodium_rhenium_naquadah", 1,
                MIXING.run(MIXER, "rhodium_rhenium_naquadah_dust", 260, 84500),
                dust("rhenium", 1, "Re").amount(1), RHODIUM.amount(1), NAQUADAH.amount(1));
        blend("gtceu:perlite", 3, MIXING.run(MIXER, "perlite_dust", 300, 480),
                dust("obsidian", 1, "MgFeSi2O4").amount(2), WATER.amount(1000));
        catalog.formulate("powder/actinoids", new Formulation("Two separately prepared actinoid grades.",
                        amounts(mixture("actinoids_mix_1").amount(1), mixture("actinoids_mix_2").amount(1)),
                        amounts(mixture("actinoids_mix").amount(2))),
                MIXING.run(MIXER, "actinoids_dust", 400, 31457280));
        catalog.formulate("powder/silica_alumina_gel", new Formulation("Hydrated silica gel has a variable water content.",
                        amounts(Species.of("gregtech_chemistry:alumina", DUST, 5, "Al2O3").amount(5),
                                mixture("silica_gel").amount(3)), amounts(mixture("silica_alumina_gel").amount(1))),
                MIXING.run(MIXER, "silica_alumina_gel_dust", 60, 120));
        catalog.formulate("powder/lanthanum_fullerene", new Formulation("The carrier is weighed as a prepared powder.",
                        amounts(dust("lanthanum", 1, "La").amount(1), mixture("unfolded_fullerene").amount(1)),
                        amounts(mixture("lanthanum_fullerene_mix").amount(2))),
                MIXING.run(MIXER, "lanthanum_fullerene_mix_dust", 200, 30720).inCleanroom());
    }

    private static Species mixture(String path) {
        return Species.stream("gregtech_chemistry:" + path, DUST);
    }
}
