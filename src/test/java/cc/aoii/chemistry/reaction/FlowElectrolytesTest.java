// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.IODINE;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.LARGE_REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.REACTOR;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.CHEMICAL_REACTIONS;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.DISCHARGED;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static org.junit.jupiter.api.Assertions.*;

class FlowElectrolytesTest {
    @Test
    void everyLargeBatchStartsDischargedEvenTheStorageAnode() {
        record Feed(String path, String fluid, int power) {}
        var feeds = List.of(
                new Feed("iron_chromium_energy_release_cathode", "iron_chromium", 40),
                new Feed("hydrogen_vanadium_energy_release_cathode", "all_vanadium", 400),
                new Feed("all_vanadium_energy_release_anode", "all_vanadium", 400),
                new Feed("zinc_iodide_energy_release_cathode", "zinc_iodide", 800),
                new Feed("zinc_iodide_energy_release_anode", "zinc_iodide", 800),
                new Feed("organic_molecule_energy_storage_anode", "organic_molecule", 2400));
        for (var catalog : List.of(Reactions.standalone(), PackFixture.CATALOG)) {
            for (var feed : feeds) {
                var plan = catalog.find(LARGE_REACTOR, feed.path());
                assertEquals(CHEMICAL_REACTIONS.run(LARGE_REACTOR, feed.path(), 120, feed.power()), plan.route());
                assertEquals(CATALOG.find(LARGE_REACTOR, feed.path()), plan);
                assertNull(catalog.find(REACTOR, feed.path()));
                var cell = Species.stream("gregtech_chemistry:" + feed.fluid(), DISCHARGED);
                var outputs = plan.batch().outputs();
                if (feed.path().startsWith("hydrogen_")) {
                    assertEquals(List.of(HYDROGEN, cell), List.copyOf(outputs.keySet()));
                    assertEquals(Map.of(HYDROGEN, 4000, cell, 16000), outputs);
                } else {
                    assertEquals(Map.of(cell, 16000), outputs);
                }
            }
        }
    }

    @Test
    void zincElectrodesKeepTheirSeparateMetalAndIodineCharges() {
        var iodide = dust("potassium_iodide", 2, "KI");
        assertEquals(Map.of(dust("zinc", 1, "Zn"), 4, salt("ammonium_bromide", 6, "NH4Br"), 1,
                        iodide, 1, WATER, 6000, ACETIC_ACID, 1000, organic("isopropyl_alcohol", "C3H8O"), 1000,
                        liquid("mercury", "Hg"), 72, Species.of("gtceu:tritanium", LIQUID, 144, "Tr"), 72),
                CATALOG.find(LARGE_REACTOR, "zinc_iodide_energy_release_cathode").batch().inputs());
        assertEquals(Map.of(IODINE, 4, iodide, 4, liquid("bromine", "Br"), 1000, WATER, 6000,
                        Species.stream("gregtech_chemistry:polyvinylpyrrolidone", LIQUID), 1000),
                CATALOG.find(LARGE_REACTOR, "zinc_iodide_energy_release_anode").batch().inputs());
    }

    @Test
    void vanadiumAnodeHalvesTheTempoDoseAndSkipsTheSulfate() {
        var vanadium = dust("vanadium", 1, "V");
        var tempo = organic("tempo", "C9H18NO");
        assertEquals(Map.of(vanadium, 4, salt("sodium_sulfate", 7, "Na2SO4"), 4, SULFURIC_ACID, 4000,
                        PHOSPHORIC_ACID, 3000, tempo, 1000),
                CATALOG.find(LARGE_REACTOR, "hydrogen_vanadium_energy_release_cathode").batch().inputs());
        assertEquals(Map.of(vanadium, 4, SULFURIC_ACID, 4000, PHOSPHORIC_ACID, 3000, tempo, 500,
                        OXYGEN, 8000, ACETONE, 500),
                CATALOG.find(LARGE_REACTOR, "all_vanadium_energy_release_anode").batch().inputs());
    }
}
