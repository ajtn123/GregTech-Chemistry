// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.CRYSTALLIZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CRYSTALLIZATION;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Seeded charges track melt and seed grades separately. The two seedless growth methods use cleanrooms. */
final class CrystalReactions {
    private static final Species ALUMINIUM = Species.of("gtceu:aluminium", LIQUID, 144, "Al");
    private static final Species GA_AS = Equation.powder("gtceu:gallium_arsenide", 2,
            amounts(dust("gallium", 1, "Ga").amount(1), dust("arsenic", 1, "As").amount(1)));
    private static final Species SMALL_GA_AS = GA_AS.grade(GA_AS.id(), SMALL_DUST, 8);

    private CrystalReactions() {}

    static void pack(Builder catalog, Keys keys) {
        gem(catalog, "ruby", 2000, 120, 2400, dust("chromium", 1, "Cr").amount(1),
                ALUMINIUM.amount(432), OXYGEN.amount(4000));
        gem(catalog, "sapphire", 2000, 120, 2400, Species.of("gtceu:iron", TINY_DUST, 9, "Fe").amount(1),
                ALUMINIUM.amount(432), OXYGEN.amount(4000));
        gem(catalog, "emerald", 4000, 120, 3400,
                SILICON.grade(SILICON.id(), SMALL_DUST, 4).amount(6),
                Species.of("gtceu:beryllium", SMALL_DUST, 4, "Be").amount(3),
                ALUMINIUM.amount(72), OXYGEN.amount(2500));
        gem(catalog, "diamond", 6000, 480, 5200, Species.stream("gtceu:diamond", EXQUISITE_GEM).amount(1),
                Species.of("gtceu:carbon", LIQUID, 144, "C").amount(576), HELIUM.amount(1000));

        var electronic = SILICON.grade(keys.id(ELECTRONIC_GRADE_SILICON), LIQUID, 144);
        var ultra = SILICON.grade(keys.id(ULTRA_HIGH_PURITY_SILICON), LIQUID, 144);
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, "silicon_boule", 3000, 120, 1784).circuit(1),
                SILICON.id(), Species.item("gtceu:silicon_boule"), SMALL_GA_AS.amount(1), electronic.amount(4608));
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, "phosphorus_boule", 4000, 480, 2484),
                SILICON.id(), Species.item("gtceu:phosphorus_boule"), dust("phosphorus", 1, "P").amount(8),
                SMALL_GA_AS.amount(2), electronic.amount(9216), NITROGEN.amount(8000));
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, "naquadah_boule", 15000, 1920, 5400),
                electronic.id(), Species.item("gtceu:naquadah_boule"), Species.of("gtceu:naquadah", INGOT, 1, "Nq").amount(1),
                GA_AS.amount(1), electronic.amount(20736), gas("argon", "Ar").amount(8000));
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, "neutronium_boule", 18000, 7680, 6484),
                electronic.id(), Species.item("gtceu:neutronium_boule"), Species.of("gtceu:neutronium", INGOT, 1, "Nt").amount(4),
                GA_AS.amount(2), ultra.amount(41472), gas("xenon", "Xe").amount(8000));
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, "make_high_purity_single_crystal_silicon", 21000, 122880, 8684),
                ultra.id(), keys.item(HIGH_PURITY_SINGLE_CRYSTAL_SILICON), GA_AS.amount(1),
                ultra.amount(20736), gas("xenon", "Xe").amount(8000));
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, "taranium_boulea", 24000, 122880, 10500),
                ultra.id(), keys.item(TARANIUM_BOULE), Species.stream(keys.id(TARANIUM), INGOT).amount(8),
                GA_AS.amount(4), ultra.amount(82944), gas("radon", "Rn").amount(16000));
        doped(catalog, "sic_wide_bandgap_semiconductor_single_crystal",
                electronic, keys.item(SIC_WIDE_BANDGAP_SEMICONDUCTOR_SINGLE_CRYSTAL),
                Species.of(keys.id(NANO_SCALE_SILICON_CARBIDE), INGOT, 2, "SiC"));
        doped(catalog, "germanium_doped_single_crystal_silicon",
                electronic, keys.item(GERMANIUM_DOPED_SINGLE_CRYSTAL_SILICON),
                Species.of("gtceu:germanium", INGOT, 1, "Ge"));
        specialty(catalog, keys, ultra);
    }

    private static void doped(Builder catalog, String id, Species melt, Species crystal, Species dopant) {
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, id, 15000, 131000, 8800),
                melt.id(), crystal, dopant.amount(1), GA_AS.amount(1), melt.amount(20736), gas("argon", "Ar").amount(8000));
    }

    private static void specialty(Builder catalog, Keys keys, Species ultra) {
        var pearl = Species.of("gtceu:ender_pearl", LIQUID, 1440, "BeK4N5");
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, "end_crystal", 20000, 120, 5600),
                pearl.id(), keys.item(ENDER_CRYSTAL), keys.dust(VIBRANT_ALLOY).amount(1),
                pearl.amount(4320000), OXYGEN.amount(4000));
        catalog.formulate("growth/lepton_trap", new Formulation(
                "Three trace metals are trapped in one alloy crystal.",
                amounts(dust("meitnerium", 1, "Mt").amount(1), dust("molybdenum", 1, "Mo").amount(1),
                        dust("rhenium", 1, "Re").amount(1),
                        Species.of("gtceu:naquadah_alloy", LIQUID, 2304, "Nq8Ke4Ir3Os").amount(288)),
                amounts(keys.item(LEPTON_TRAP_CRYSTAL).amount(1))),
                CRYSTALLIZATION.heated(CRYSTALLIZER, "lepton_trap_crystal", 340, 3450000, 10900).inCleanroom());
        var niobate = Species.of("gregtech_chemistry:lithium_niobate_nanoparticles", DUST, 6, "Li2NbO3");
        catalog.formulate("growth/poled_niobate", new Formulation(
                "An electron source poles one boule per nanoparticle charge in xenon.",
                amounts(niobate.amount(6), gas("xenon", "Xe").amount(1000)),
                amounts(keys.item(PERIODICALLY_POLED_LITHIUM_NIOBATE_BOULE).amount(1))),
                CRYSTALLIZATION.heated(CRYSTALLIZER, "periodically_poled_lithium_niobate_boule", 600, 1966080, 9900)
                        .inCleanroom().using(keys.item(ELECTRON_SOURCE).amount(1)));

        if (!keys.has(SOUL_SHELF) || !keys.has(ECHO_GRASS)) return;
        catalog.formulate("growth/soul", new Formulation(
                "One ultra-pure silicon seed and Echo Grass yield four Soul Crystals on the reusable shelf.",
                amounts(Species.stream(ultra.id(), CRYSTAL_SEED).amount(1), keys.item(ECHO_GRASS).amount(1),
                        Species.stream("gtceu:echo_shard", LIQUID).amount(20000), HELIUM.amount(1000)),
                amounts(Species.stream(keys.id(SOUL_CRYSTAL), GEM).amount(4))),
                CRYSTALLIZATION.heated(CRYSTALLIZER, "soul_crystal", 600, 1048576, 11112)
                        .inRoom(ReactionCatalog.Room.LAW).using(keys.item(SOUL_SHELF).amount(1)));
    }

    private static void gem(Builder catalog, String name, int ticks, int power, int kelvin, Species.Portion... feed) {
        String id = "gtceu:" + name;
        grow(catalog, CRYSTALLIZATION.heated(CRYSTALLIZER, name, ticks, power, kelvin),
                id, Species.stream(id, ARTIFICIAL_GEM), feed);
    }

    private static void grow(Builder catalog, Route route, String seed, Species crystal, Species.Portion... feed) {
        var charge = amounts(Species.stream(seed, CRYSTAL_SEED).amount(1));
        charge.putAll(amounts(feed));
        catalog.formulate("growth/" + route.path(), new Formulation(
                "One seed and its doped charge grow a single workpiece of unspecified final assay.",
                charge, amounts(crystal.amount(1))), route);
    }
}
