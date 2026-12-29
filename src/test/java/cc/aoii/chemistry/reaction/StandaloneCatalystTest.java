// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.electrochemistry.MembraneType;
import cc.aoii.chemistry.electrochemistry.ReactionBalance;
import org.junit.jupiter.api.Test;

import static cc.aoii.chemistry.reaction.IndustrialSalts.RHENIUM;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.MembraneFeedstocks.stream;
import static cc.aoii.chemistry.reaction.OrganicSpecies.FORMALDEHYDE;
import static cc.aoii.chemistry.reaction.OrganicSpecies.organic;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

/** The two composite catalyst dusts must be reachable before their membrane recipes can run. */
class StandaloneCatalystTest {
    private static final ReactionCatalog CATALOG = Reactions.standalone();

    @Test
    void twoAlloyCatalystsUseRecoveredRheniumAndReturnTheAmmoniaCharge() {
        var line = new ProductionLine(CATALOG).run(1, REACTOR, "sodium_cyanide");
        for (int i = 0; i < 20; i++) {
            line.run(1, REACTOR, "gold_depleted_molybdenite_dust")
                    .run(1, REACTOR, "gold_cyanide")
                    .run(1, REACTOR, "molybdenum_concentrate_dust")
                    .run(1, REACTION_FURNACE, "molybdenum_flue");
        }
        line.run(2, DISSOLUTION, "rhenium_sulfuric_solution");
        for (int i = 0; i < 32; i++) {
            line.run(1, REACTOR, "ammonium_perrhenate").run(1, REACTOR, "rhenium_dust");
        }
        line.run(32, MIXER, "rhodium_rhenium_naquadah_dust");
        assertEquals(1000, line.startup.get(AMMONIA));
        assertFalse(line.net.containsKey(AMMONIA));
        assertFalse(line.startup.containsKey(RHENIUM));
        assertFalse(line.net.containsKey(RHENIUM));
        assertEquals(28000, line.net.get(stream("rhenium_sulfuric_solution", LIQUID)));
        var rhodium = dust("rhodium", 1, "Rh");
        var naquadah = dust("naquadah", 1, "Nq");
        var alloy = Equation.powder("gregtech_chemistry:rhodium_rhenium_naquadah", 1,
                Species.amounts(RHENIUM.amount(1), rhodium.amount(1), naquadah.amount(1)));
        assertEquals(32, line.startup.get(rhodium));
        assertEquals(32, line.startup.get(naquadah));
        assertEquals(32, line.net.get(alloy));
    }

    @Test
    void aPalladiumBackedProtonMembraneCanStartTheNanotubeCell() {
        // Polyacrylic acid uses the palladium catalyst. The sulfonate membrane needs nanotubes itself.
        var first = new ProductionLine(CATALOG).run(4, REACTOR, "acrylic_acid")
                .run(4, REACTOR, "ethyl_acrylate2").run(1, POLYMERIZER, "polyacrylic_acid_dust");
        assertEquals(16, first.net.get(stream("polyacrylic_acid", DUST)));
        assertTrue(first.startup.keySet().stream().noneMatch(s -> s.form() == CATALYST));

        var precursor = CATALOG.electrode("titanium_nanotube_precursor");
        var receiver = CATALOG.electrode("tetrahydrofuran");
        assertEquals(ElectrodeProgram.Tool.WORKPIECE, precursor.tool());
        assertEquals(new OperatingWindow.Cost(5400, 60), precursor.cost());
        assertEquals(ElectrodeProgram.Tool.CARBON_FIBER_PLATE, receiver.tool());
        var pair = precursor.transfer().pair(receiver.transfer(), MembraneType.PROTON);
        assertEquals(new ReactionBalance(2, 1), pair);
        assertNull(precursor.transfer().pair(receiver.transfer(), MembraneType.CATION));
        assertEquals(0, pair.firstMultiplier() * precursor.transfer().charge()
                + pair.secondMultiplier() * receiver.transfer().charge());
        // Each precursor makes one nanotube dust. A full catalyst needs sixteen dusts.
        long receiverRuns = 16 / pair.firstMultiplier() * pair.secondMultiplier();
        assertEquals(8000, receiverRuns * receiver.inputs().get(organic("acetylene", "C2H2")));
        assertEquals(16000, receiverRuns * receiver.inputs().get(FORMALDEHYDE));
    }
}
