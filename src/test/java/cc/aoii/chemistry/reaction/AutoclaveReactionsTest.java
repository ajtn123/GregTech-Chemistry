// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Plan;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static cc.aoii.chemistry.reaction.IndustrialSalts.reagent;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.PackFixture.CATALOG;
import static cc.aoii.chemistry.reaction.PackFixture.id;
import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.AUTOCLAVING;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Room.STERILE;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static org.junit.jupiter.api.Assertions.*;

class AutoclaveReactionsTest {
    private static Species powder(PackReagent key) {
        return Species.stream(id(key), DUST);
    }

    private static Plan pack(ReactionCatalog.Route route) {
        var plan = CATALOG.find(AUTOCLAVE, route.path());
        assertEquals(route, plan.route());
        assertNull(Reactions.standalone().find(AUTOCLAVE, route.path()));
        return plan;
    }

    @Test
    void theSharedGelRouteSpendsAcetoneAndFeedsThePackFurnace() {
        var route = AUTOCLAVING.run(AUTOCLAVE, "dry_graphene_gel_dust", 260, 480);
        var gel = Reactions.standalone().find(AUTOCLAVE, route.path());
        assertEquals(route, gel.route());
        assertEquals(gel, CATALOG.find(AUTOCLAVE, route.path()));
        var suspension = ProcessBlends.powder("graphene_gel_suspension");
        assertEquals(Map.of(suspension, 1), CATALOG.find(MIXER, "graphene_gel_suspension_dust").batch().outputs());
        assertEquals(Map.of(suspension, 1, ACETONE, 1000), gel.batch().inputs());
        assertEquals(Map.of(ACETONE, 1000), gel.batch().losses());
        var dry = IndustrialSalts.salt("dry_graphene_gel", 1, "C");
        assertEquals(Map.of(dry, 1), gel.batch().outputs());
        assertEquals(1, CATALOG.find(REACTION_FURNACE, "aerographene").batch().inputs().get(dry));
    }

    @Test
    void aWashedDishNeedsSterileProcessingAndAlcohol() {
        var wash = CATALOG.find(CHEMICAL_BATH, "petri_dish");
        var sterilize = pack(AUTOCLAVING.run(AUTOCLAVE, "sterilized_petri_dish", 25, 7680).inRoom(STERILE));
        var alcohol = reagent("absolute_ethanol", "C2H6O");
        assertEquals(1000, CATALOG.find(MIXER, "absolute_ethanol").batch().outputs().get(alcohol));
        var line = new ProductionLine().charge(wash.batch(), wash.route().cost())
                .charge(sterilize.batch(), sterilize.route().cost());
        assertFalse(line.startup.containsKey(Species.item("gtceu:petri_dish")));
        assertFalse(line.net.containsKey(Species.item("gtceu:petri_dish")));
        assertEquals(-1, line.net.get(Species.item(id(CONTAMINATED_PETRI_DISH))));
        assertEquals(1, line.net.get(Species.item(id(STERILIZED_PETRI_DISH))));
        assertEquals(-100, line.net.get(alcohol));
        assertEquals(100, line.losses.get(alcohol));
    }

    @Test
    void reclamationSuppliesTheFasterImpregnationChargeWithIdenticalNitrogenRecovery() {
        var fresh = pack(AUTOCLAVING.run(AUTOCLAVE, "impregnated_alkane_filled_mfpc_dust", 1600, 9000));
        var second = pack(AUTOCLAVING.run(AUTOCLAVE, "impregnated_alkane_filled_recycled_mfpc_dust", 160, 9000));
        var reclaimed = CATALOG.find(CENTRIFUGE, "recycle_basic_mfpc_dust");
        assertEquals(Map.of(powder(RECYCLE_BASIC_MFPC), 1), reclaimed.batch().outputs());
        var nitrogen = NITROGEN.grade("gregtech_chemistry:liquid_nitrogen", LIQUID, 1000);
        assertEquals(Map.of(nitrogen, 1000), CATALOG.find(VACUUM_FREEZER, "liquid_nitrogen").batch().outputs());
        var cetane = CETANE.grade(CETANE.id(), SMALL_DUST, 4);
        assertEquals(Map.of(powder(BASIC_MFPC), 1, cetane, 1, nitrogen, 2000), fresh.batch().inputs());
        assertEquals(Map.of(powder(RECYCLE_BASIC_MFPC), 1, cetane, 1, nitrogen, 2000), second.batch().inputs());
        assertEquals(Map.of(powder(IMPREGNATED_ALKANE_FILLED_MFPC), 1, NITROGEN, 2000), fresh.batch().outputs());
        assertEquals(fresh.batch().outputs(), second.batch().outputs());
        assertThrows(IllegalArgumentException.class, () -> new Plan(fresh.reaction(), fresh.method(), fresh.batch(),
                fresh.route().circuit(1)));
    }

    @Test
    void cleanroomWorkpiecesKeepTheirTinyDustInputsAndDifferentCosts() {
        var seed = pack(AUTOCLAVING.run(AUTOCLAVE, "hassium_seed_crystal", 200, 31457280).inCleanroom());
        assertEquals(Map.of(Species.of("gtceu:hassium", TINY_DUST, 9, "Hs"), 1, NITROGEN, 10000), seed.batch().inputs());
        assertEquals(Map.of(Species.item(id(HASSIUM_SEED_CRYSTAL)), 1), seed.batch().outputs());
        var etch = pack(AUTOCLAVING.run(AUTOCLAVE, "etched_carbon_nanotube_dust", 1222, 1222).inCleanroom());
        var salt = ROCK_SALT.grade(ROCK_SALT.id(), TINY_DUST, 18);
        assertEquals(Map.of(ProcessBlends.powder("carbon_nanotubes"), 1, salt, 1, SolutionReactions.CAUSTIC, 1000),
                etch.batch().inputs());
        assertEquals(Map.of(powder(ETCHED_CARBON_NANOTUBE), 1), etch.batch().outputs());
        assertEquals(Map.of(salt, 1, SolutionReactions.CAUSTIC, 1000), etch.batch().losses());
    }
}
