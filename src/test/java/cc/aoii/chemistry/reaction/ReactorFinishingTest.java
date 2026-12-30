// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Plan;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.BIPHENYL;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class ReactorFinishingTest {
    private static List<Plan> finishing(ReactionCatalog catalog) {
        return catalog.plans().stream().filter(p -> p.reaction().startsWith("finishing/") ||
                p.reaction().startsWith("workpiece/")).toList();
    }

    private static int quantity(Map<Species, Integer> side, String name) {
        return side.entrySet().stream().filter(e -> e.getKey().path().equals(name))
                .mapToInt(Map.Entry::getValue).findFirst().orElseThrow();
    }

    @Test
    void theFifteenPackChargesNeedRegisteredWorkpiecesAndPrefixes() {
        var standalone = Reactions.standalone();
        var pack = finishing(PackFixture.CATALOG);
        assertEquals(117, pack.size());
        assertEquals(38, pack.stream().filter(p -> p.route().equipment() == REACTOR).count());
        assertEquals(79, pack.stream().filter(p -> p.route().equipment() == LARGE_REACTOR).count());
        assertEquals(73, pack.stream().filter(p -> p.batch() instanceof Equation).count());
        assertEquals(11, pack.stream().filter(p -> p.reaction().startsWith("finishing/")
                && p.batch() instanceof Formulation).count());
        assertEquals(102, finishing(standalone).size());
        for (var p : pack) {
            assertEquals(CHEMICAL_REACTIONS, p.route().group());
            var shared = standalone.find(p.route().equipment(), p.route().path());
            if (shared != null) {
                assertEquals(p, shared);
            } else {
                assertTrue(java.util.stream.Stream.concat(p.requirements().stream(),
                                p.batch().outputs().keySet().stream())
                        .anyMatch(s -> s.id().startsWith("example:") || s.form() == NANITES), p.route().path());
            }
        }
    }

    @Test
    void payForEverySaltAndAcidReturn() {
        var catalog = Reactions.CATALOG;
        assertEquals(3, catalog.find(REACTOR, "acetylene").batch().outputs().get(CALCIUM_HYDROXIDE));
        var gold = catalog.find(REACTOR, "chloroauric_acid").batch();
        assertEquals(6000, gold.inputs().get(AQUA_REGIA));
        assertEquals(4000, quantity(gold.outputs(), "chloroauric_acid"));
        assertEquals(2000, gold.outputs().get(NITROGEN_DIOXIDE));
        assertEquals(2000, gold.losses().get(WATER));
        assertFalse(catalog.find(LARGE_REACTOR, "dibromoacrolein").batch().outputs().containsKey(SODIUM_HYDROXIDE));
        var acid = catalog.find(LARGE_REACTOR, "phenylpentanoic_acid").batch();
        assertEquals(6, quantity(acid.inputs(), "lithium_aluminium_hydride"));
        assertEquals(2000, acid.inputs().get(DISTILLED_WATER));
        assertFalse(acid.inputs().containsKey(WATER));
        assertEquals(4, quantity(acid.outputs(), "aluminium_hydride"));
        assertEquals(2, quantity(acid.outputs(), "lithium_iodide"));
        var leach = catalog.find(DISSOLUTION, "rare_earth_hydroxides").batch();
        var recovery = catalog.find(REACTOR, "rare_earth_chlorides").batch();
        assertEquals(leach.inputs().get(SODIUM_HYDROXIDE) * quantity(recovery.inputs(), "rare_earth_hydroxides"),
                recovery.outputs().get(SODIUM_HYDROXIDE) * quantity(leach.outputs(), "rare_earth_hydroxides"));
    }

    @Test
    void solidGradesScaleTimeAndSeparateTheSaleableFraction() {
        var catalog = PackFixture.CATALOG;
        var sulfide = catalog.find(REACTOR, "ethylene_sulfide");
        assertEquals(14, quantity(sulfide.batch().inputs(), "phosphorus_pentasulfide"));
        assertEquals(14, quantity(sulfide.batch().outputs(), "phosphorus_pentoxide"));
        assertEquals(10000, quantity(sulfide.batch().outputs(), "ethylene_sulfide"));
        assertEquals(420, sulfide.route().cost().ticks());
        assertEquals(2, catalog.find(LARGE_REACTOR, "diiodobiphenyl_dust").batch().inputs().get(BIPHENYL));
        var split = catalog.find(LARGE_REACTOR, "terephthaloyl_chloride_dust");
        assertEquals(112, quantity(split.batch().outputs(), "terephthaloyl_chloride"));
        assertEquals(List.of(64, 48), split.outlets().stream().filter(p -> p.species().form().solid())
                .map(Species.Portion::amount).toList());
        var nano = catalog.find(LARGE_REACTOR, "rhenium_nanoparticle_radiation_reduction");
        var rhenium = Species.of("gtceu:rhenium", NANO, 16, "Re");
        assertEquals(10, nano.batch().outputs().get(rhenium));
        assertEquals(6, nano.batch().losses().get(rhenium));
        assertEquals(PARTICLE_SOURCE, nano.catalysts().getFirst().species().form());
    }

    @Test
    void retainedAndSpentSupportsAreDifferentCharges() {
        var catalog = PackFixture.CATALOG;
        var tool = catalog.find(LARGE_REACTOR, "organic_molecule_energy_storage_cathode");
        assertEquals(List.of(Species.stream("gtceu:copper", NANITES).amount(1)), tool.catalysts());
        var supported = catalog.find(LARGE_REACTOR, "vinyl_2_bipyridine");
        assertTrue(supported.catalysts().isEmpty());
        assertEquals(1, supported.batch().inputs().get(Species.stream("gtceu:palladium", CATALYST)));
        assertEquals(2000, quantity(supported.batch().inputs(), "bipyridine"));
        assertEquals(4, catalog.find(REACTOR, "chloroethoxyethane").route().circuit());
        assertEquals(Room.STERILE, catalog.find(LARGE_REACTOR, "b27supplement").route().conditions().room());
        assertEquals(Room.LAW, catalog.find(LARGE_REACTOR, "cosmic_superconductor").route().conditions().room());
        assertEquals(Room.CLEAN, catalog.find(REACTOR, "highly_reflective_mirror").route().conditions().room());
    }
}
