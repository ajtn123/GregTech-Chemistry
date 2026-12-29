// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.IODINE;
import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.Species.Form.CATALYST;
import static org.junit.jupiter.api.Assertions.*;

class TetraceneReactionsTest {
    private static final Species BROMIDE = compoundDust("bromo_succinimide", 12, "C4H4BrNO2");
    private static final Species IMIDE = compoundDust("succinimide", 12, "C4H5NO2");
    private static final Species IODIDE = organic("dihydroiodotetracene", "C18H13I");

    @Test
    void iodinationReturnsTheSilaneAndSpendsOneCatalyst() {
        var acetylation = CATALOG.find(LARGE_REACTOR, "acetylating_reagent").equation();
        var silane = organic("trimethylchlorosilane", "C3H9SiCl");
        var reagent = organic("acetylating_reagent", "C9H12Mg2Br2Si");
        assertEquals(Map.of(MAGNESIUM_CHLORIDE, 6, liquid("bromine", "Br"), 2000, silane, 1000,
                organic("acetylene", "C2H2"), 3000), acetylation.inputs());
        assertEquals(Map.of(HYDROCHLORIC_ACID, 3000, CHLORINE, 2000, reagent, 1000), acetylation.outputs());
        var step = CATALOG.find(LARGE_REACTOR, "dihydroiodotetracene").equation();
        var support = Species.of("gregtech_chemistry:rhodium_rhenium_naquadah", CATALYST, 1, "RhReNq");
        assertEquals(Map.of(support, 1, BROMIDE, 12, organic("iodine_monochloride", "ICl"), 1000, reagent, 1000,
                organic("dimethylnaphthalene", "C12H12"), 1000, CHLORINE, 2000), step.inputs());
        assertEquals(Map.of(salt("magnesium_chloride_bromide", 3, "MgClBr"), 6, IMIDE, 12, IODIDE, 1000, silane, 1000,
                organic("hydrobromic_acid", "HBr"), 1000), step.outputs());
        assertEquals(Map.of(support, 1), step.losses());
        assertThrows(IllegalArgumentException.class, step::reverse);
    }

    @Test
    void twoPeroxideChargesRecoverTheQuinoneAndKeepTheWaterOutletFirst() {
        var finish = CATALOG.find(LARGE_REACTOR, "tetracene_dust").equation();
        var recycle = CATALOG.find(REACTOR, "dichlorodicyanobenzoquinone_1").equation();
        var quinone = organic("dichlorodicyanobenzoquinone", "C8Cl2N2O2");
        var reduced = organic("dichlorodicyanohydroquinone", "C8H2Cl2N2O2");
        var tetracene = compoundDust("tetracene", 30, "C18H12");
        assertEquals(List.of(tetracene, IODINE, reduced, ACETONE), List.copyOf(finish.outputs().keySet()));
        assertEquals(List.of(WATER, quinone), List.copyOf(recycle.outputs().keySet()));
        var net = Equation.combine(finish, recycle.times(2));
        assertEquals(Map.of(organic("isopropyl_alcohol", "C3H8O"), 1000, IODIDE, 2000, HYDROGEN_PEROXIDE, 2000),
                net.inputs());
        assertEquals(Map.of(tetracene, 60, IODINE, 2, ACETONE, 1000, WATER, 4000), net.outputs());
        var mixer = CATALOG.find(MIXER, "polycyclic_aromatic_mixture_dust").batch();
        assertEquals(30 * mixer.inputs().get(tetracene), net.outputs().get(tetracene));
    }

    @Test
    void eitherAromaticBranchReturnsAWholeSuccinimideBatch() {
        var bromination = CATALOG.find(REACTOR, "bromo_succinimide_dust").equation();
        var nitrile = CATALOG.find(LARGE_REACTOR, "benzophenanthrenylacetonitrile_dust").equation();
        var iodination = CATALOG.find(LARGE_REACTOR, "dihydroiodotetracene").equation();
        for (var branch : List.of(nitrile, iodination)) {
            assertEquals(bromination.outputs().get(BROMIDE), branch.inputs().get(BROMIDE));
            assertEquals(bromination.inputs().get(IMIDE), branch.outputs().get(IMIDE));
        }
        var net = Equation.combine(bromination, nitrile);
        assertEquals(Map.of(compoundDust("methylbenzophenanthrene", 33, "C19H14"), 33,
                dust("potassium_cyanide", 3, "KCN"), 3, liquid("bromine", "Br"), 2000), net.inputs());
        assertEquals(Map.of(compoundDust("benzophenanthrenylacetonitrile", 34, "C20H13N"), 34,
                salt("potassium_bromide", 2, "KBr"), 2, organic("hydrobromic_acid", "HBr"), 1000), net.outputs());
    }
}
