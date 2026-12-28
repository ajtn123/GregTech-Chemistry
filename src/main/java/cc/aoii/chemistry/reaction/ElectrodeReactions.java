// SPDX-License-Identifier: LGPL-3.0-only
// Electroplating workpieces, tools and costs adapted from GTOCore 4c4e354d. See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.electrochemistry.IonTransfer;
import cc.aoii.chemistry.electrochemistry.Ions;
import cc.aoii.chemistry.reaction.ElectrodeProgram.Tool;
import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;

import java.util.Map;

import static cc.aoii.chemistry.electrochemistry.ElectrolyteType.*;
import static cc.aoii.chemistry.electrochemistry.IonTransfer.demand;
import static cc.aoii.chemistry.electrochemistry.IonTransfer.supply;
import static cc.aoii.chemistry.electrochemistry.Ions.*;
import static cc.aoii.chemistry.reaction.ElectrodeProgram.Tool.*;
import static cc.aoii.chemistry.reaction.InorganicSpecies.CHLORINE;
import static cc.aoii.chemistry.reaction.InorganicSpecies.HYDROGEN;
import static cc.aoii.chemistry.reaction.InorganicSpecies.OXYGEN;
import static cc.aoii.chemistry.reaction.InorganicSpecies.SALT_WATER;
import static cc.aoii.chemistry.reaction.InorganicSpecies.gas;
import static cc.aoii.chemistry.reaction.InorganicSpecies.liquid;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** Electrodes describe one side of a bath. Only compatible, charge-balanced pairs can run. */
final class ElectrodeReactions {
    private ElectrodeReactions() {}

    static void register(Builder catalog) {
        var water = InorganicSpecies.WATER;
        // GT gases count atoms per bucket. The corresponding molecular coefficients would double the yield.
        add(catalog, "hydrogen_oxidation", 200, 30, supply(WATER, PROTON, 1), NONE,
                amounts(HYDROGEN.amount(1000)), Map.of(), 0);
        add(catalog, "oxygen_reduction_acidic", 200, 30, demand(WATER, PROTON, 2), NONE,
                amounts(OXYGEN.amount(1000)), amounts(water.amount(1000)), 0);
        add(catalog, "oxygen_reduction", 200, 30, supply(WATER, HYDROXIDE, 2), NONE,
                amounts(OXYGEN.amount(1000), water.amount(1000)), Map.of(), 0);
        add(catalog, "chlorine", 10, 40, supply(WATER, SODIUM, 1), PLATINUM_PLATE,
                amounts(SALT_WATER.amount(1000)), amounts(CHLORINE.amount(1000), water.amount(1000)), 0);
        add(catalog, "chlorine_reduction", 200, 30, supply(WATER, CHLORIDE, 1), NONE,
                amounts(CHLORINE.amount(1000)), Map.of(), 0);
        add(catalog, "sodium_oxidation", 200, 30, supply(MOLTEN_SALT, SODIUM, 1), NONE,
                amounts(InorganicSpecies.SODIUM.amount(1)), Map.of(), 0);
        add(catalog, "molten_chlorine_reduction", 200, 30, demand(MOLTEN_SALT, SODIUM, 1), NONE,
                amounts(CHLORINE.amount(1000)), amounts(InorganicSpecies.SALT.amount(2)), 0);
        organic(catalog);
        workpieces(catalog);
    }

    private static void organic(Builder catalog) {
        var acetaldehyde = solution("acetaldehyde", "C2H4O");
        var aniline = solution("aniline", "C6H7N");
        var pyridine = solution("pyridine", "C5H5N");
        var bipyridine = Species.of("gregtech_chemistry:bipyridine", Species.Form.LIQUID, 2000, "C10H8N2");
        var quinone = solution("para_benzoquinone", "C6H4O2");
        var hydroquinone = solution("hydroquinone", "C6H6O2");
        var acetylene = solution("acetylene", "C2H2");
        var thf = solution("tetrahydrofuran", "C4H8O");

        add(catalog, "acetaldehyde", 10, 40, supply(ORGANIC, PROTON, 2), PLATINUM_PLATE,
                amounts(liquid("ethanol", "C2H6O").amount(1000)), amounts(acetaldehyde.amount(1000)), 0);
        add(catalog, "bipyridine", 150, 400, supply(ORGANIC, PROTON, 2), GRAPHENE_FOILS,
                amounts(pyridine.amount(2000)), amounts(bipyridine.amount(2000)), 0);
        add(catalog, "aniline", 10, 40, demand(ORGANIC, PROTON, 6), CARBON_FIBER_PLATE,
                amounts(gas("nitrobenzene", "C6H5NO2").amount(1000)), amounts(aniline.amount(1000)), 2000);
        add(catalog, "hydroquinone", 4000, 120, demand(ORGANIC, PROTON, 2), CARBON_FIBER_PLATE,
                amounts(quinone.amount(1000)), amounts(hydroquinone.amount(1000)), 0);
        add(catalog, "tetrahydrofuran", 120, 480, demand(ORGANIC, PROTON, 4), CARBON_FIBER_PLATE,
                amounts(acetylene.amount(1000), liquid("formaldehyde", "CH2O").amount(2000)), amounts(thf.amount(1000)), 1000);
    }

    private static Species solution(String path, String formula) {
        return Species.of("gregtech_chemistry:" + path, Species.Form.LIQUID, 1000, formula);
    }

    private static void add(Builder catalog, String path, int ticks, int power, IonTransfer transfer, Tool tool,
                            Map<Species, Integer> inputs, Map<Species, Integer> outputs, int lostWater) {
        var losses = lostWater > 0 ? Map.of(InorganicSpecies.WATER, lostWater) : Map.<Species, Integer>of();
        catalog.electrode(new ElectrodeProgram(path, new Cost(ticks, power), transfer, tool, inputs, outputs, losses, ""));
    }

    private static void workpieces(Builder catalog) {
        workpiece(catalog, PACK_WORKPIECE, "supercritical_carbon_dioxide", 100, 400,
                demand(SUPERCRITICAL_FLUID, SUPERCRITICAL_OXYGEN, 2),
                "The pack supplies oxygen through its carbon-fiber treatment electrodes.");
        custom(catalog, "titanium_nanotube_precursor", 5400, 60, supply(ORGANIC, PROTON, 2),
                "Titanium and platinum foils, partial glycol return and fluoride recovery.");
        custom(catalog, "eutron_reflector", 20, 7500, demand(MOLTEN_SALT, BERYLLIUM, 4),
                "Composite plates and a neutron reflector workpiece.");
        custom(catalog, "beryllium_plating", 4000, 120, supply(MOLTEN_SALT, BERYLLIUM, 2),
                "Separate metal plate and molten metal streams.");
        custom(catalog, "prussian_blue_copper_i_nanotubes_dust", 150, 400, supply(WATER, HYDROXIDE, 1),
                "Retained distilled water and a composite nanotube product.");
        custom(catalog, "rhodium_plated_palladium_ingot", 2400, 7680, demand(WATER, RHODIUM, 2),
                "Plate workpieces with a retained bath.");
        custom(catalog, "rhodium_plating", 200, 7680, supply(WATER, RHODIUM, 1),
                "Rhodium plate and probabilistic catalyst consumption.");
        workpiece(catalog, PACK_WORKPIECE, "emerald_plating", 4000, 120, supply(MOLTEN_SALT, BERYLLIUM, 3),
                "Emerald workpiece with a pack-specific cryolite output.");
        workpiece(catalog, PACK_WORKPIECE, "nano_gold_deposited_carbon_nanotube_dust", 1296, 129600,
                new IonTransfer(WATER, false, Map.of(), Map.of(Ions.PROTON, 1L, Ions.CHLORIDE, 4L)),
                "The pack supplies both grades of carbon nanotubes.");
    }

    private static void custom(Builder catalog, String path, int ticks, int power, IonTransfer transfer, String reason) {
        workpiece(catalog, WORKPIECE, path, ticks, power, transfer, reason);
    }

    private static void workpiece(Builder catalog, Tool tool, String path, int ticks, int power,
                                  IonTransfer transfer, String reason) {
        catalog.electrode(new ElectrodeProgram(path, new Cost(ticks, power), transfer, tool,
                Map.of(), Map.of(), Map.of(), reason));
    }
}
