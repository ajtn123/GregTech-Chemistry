// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.BASE;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.NAQUADAH;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class NaquadahReactionsTest {
    @Test
    void onlyStandaloneChemistryProvidesTheDirectSeparation() {
        var pack = PackFixture.CATALOG;
        var standalone = Reactions.standalone();
        assertSame(standalone, Reactions.standalone());
        var split = standalone.find(LARGE_REACTOR, "naquadah_separation");
        assertEquals(NAQUADAH, split.route().group());
        assertNull(pack.find(LARGE_REACTOR, "naquadah_separation"));
        for (var name : List.of("enriched_naquadah", "naquadria")) {
            var feed = Species.stream("gtceu:impure_" + name + "_solution", LIQUID);
            assertEquals(2000, split.batch().outputs().get(feed));
            assertFalse(pack.plans().stream().anyMatch(p -> p.batch().outputs().containsKey(feed)));
            var path = feed.path() + "_separation";
            assertNull(pack.find(CENTRIFUGE, path));
            var separation = standalone.find(CENTRIFUGE, path);
            assertEquals(Map.of(feed, 2000), separation.batch().inputs());
            assertEquals(1000, separation.batch().outputs().get(Species.stream("gtceu:" + name + "_solution", LIQUID)));
            var fluorination = pack.find(REACTOR, "hexafluoride_" + name + "_solution");
            assertEquals(List.of(fluorination), pack.candidates(feed.id(), LIQUID));
            assertEquals(Map.of(feed, 1000, FLUORINE, 6000), fluorination.batch().inputs());
        }
        assertEquals(4200, pack.find(REACTION_FURNACE, "low_purity_naquadah_emulsion").route().coil().kelvin());
        assertEquals(4, pack.find(MIXER, "low_purity_naquadah_solution").batch().outputs().get(dust("naquadah", 1, "Nq")));
    }

    @Test
    void nativeAndIndustrialFurnacesUseTheSameChargesAndTemperatures() {
        for (var entry : Map.of("enriched_naquadah_sulfate", 7000, "naquadria_sulfate", 9000,
                "trinium_sulfide", 8345, "titanium_trifluoride", 1941).entrySet()) {
            String path = entry.getKey() + "_separation";
            var blast = CATALOG.find(BLAST_FURNACE, path);
            var industrial = CATALOG.find(REACTION_FURNACE, path);
            assertEquals(BASE, blast.route().group());
            assertEquals(NAQUADAH, industrial.route().group());
            assertEquals(blast.reaction(), industrial.reaction());
            assertEquals(blast.equation(), industrial.equation());
            assertEquals(blast.route().cost(), industrial.route().cost());
            assertEquals(blast.route().coil(), industrial.route().coil());
            int target = blast.route().coil().resolve(product -> {
                assertEquals("gtceu:trinium", product.id());
                assertEquals(HOT_INGOT, product.form());
                return 8345;
            });
            assertEquals(entry.getValue(), target);
        }
        for (var grade : Map.of("enriched_naquadah", "Nq-1", "naquadria", "Nq-2").entrySet()) {
            var batch = CATALOG.find(BLAST_FURNACE, grade.getKey() + "_sulfate_separation").batch();
            var hot = new Species("gtceu:" + grade.getKey(), HOT_INGOT, 1, Map.of(grade.getValue(), 1), 0);
            assertEquals(Map.of(hot, 1, SULFURIC_ACID, 1000), batch.outputs());
            assertEquals(2000, batch.inputs().get(HYDROGEN));
        }
    }

    @Test
    void traceLiquorCannotSubstituteForThePrimaryBathAtFullYield() {
        var trace = CATALOG.find(CENTRIFUGE, "acidic_naquadria_solution_separation").batch();
        var primary = CATALOG.find(CHEMICAL_BATH, "naquadria_sulfate_dust").batch();
        var sulfate = primary.outputs().keySet().iterator().next();
        assertEquals("gtceu:naquadria_sulfate", sulfate.id());
        assertEquals(DUST, sulfate.form());
        assertEquals(6, primary.outputs().get(sulfate));
        assertEquals(List.of(Recovery.roll(dust("caesium", 1, "Cs"), 1, 8000)), primary.rolls());
        var tiny = sulfate.grade(sulfate.id(), TINY_DUST, 54);
        assertFalse(trace.outputs().containsKey(sulfate));
        assertEquals(2, trace.outputs().get(tiny));
        assertEquals(List.of(Recovery.roll(tiny, 1, 6000), Recovery.roll(tiny, 1, 4000)), trace.rolls());
    }

    @Test
    void galliumRecoverySpendsFourTowerChargesWithoutReturningTheLiquor() {
        for (var catalog : List.of(PackFixture.CATALOG, Reactions.standalone())) {
            var tower = catalog.find(DISTILLATION, "naquadria_waste_separation");
            var recovery = catalog.find(CENTRIFUGE, "gallium_sulfide_from_naquadria_waste");
            var feed = Species.stream("gtceu:naquadria_waste", LIQUID);
            assertEquals(Map.of(feed, 4 * tower.batch().inputs().get(feed)), recovery.batch().inputs());
            assertEquals(Map.of(dust("gallium_sulfide", 2, "GaS"), 2), recovery.batch().outputs());
            assertEquals(List.of(), recovery.batch().rolls());
            assertEquals(tower.route().cost().euPerTick(), recovery.route().cost().euPerTick());
            assertEquals(4 * tower.route().cost().ticks(), recovery.route().cost().ticks());
        }
    }

    @Test
    void wasteTowersRetainTheOriginalOrderedCutsAndIndependentSolids() {
        var enriched = CATALOG.find(DISTILLATION, "enriched_naquadah_waste_separation");
        var trace = CATALOG.find(DISTILLATION, "naquadria_waste_separation");
        assertEquals(List.of("sulfuric_acid", "enriched_naquadah_solution", "naquadria_solution"),
                enriched.distilleryCuts().stream().map(cut -> cut.fluid().path()).toList());
        assertEquals(List.of("naquadria_solution", "enriched_naquadah_solution"),
                trace.distilleryCuts().stream().map(cut -> cut.fluid().path()).toList());
        assertEquals(List.of(250, 100), List.copyOf(trace.batch().outputs().values()));
        assertEquals(List.of(Recovery.roll(dust("trinium_sulfide", 2, "KeS"), 1, 8000)), trace.batch().rolls());
    }
}
