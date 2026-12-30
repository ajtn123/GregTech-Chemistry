// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.electrochemistry.ElectrolyteType;
import cc.aoii.chemistry.electrochemistry.IonTransfer;
import cc.aoii.chemistry.electrochemistry.Ions;
import cc.aoii.chemistry.fluid.ChemicalPhases;
import cc.aoii.chemistry.machine.ProcessLimits;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import java.util.LinkedHashMap;
import java.util.Map;

import static cc.aoii.chemistry.reaction.SpecialReaction.RELEASE_TICKS;
import static cc.aoii.chemistry.reaction.SpecialReaction.RETURNED_ELECTROLYTE;
import static cc.aoii.chemistry.reaction.SpecialReaction.Process.FLOW_CHARGE;
import static cc.aoii.chemistry.reaction.SpecialReaction.Process.FLOW_DISCHARGE;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static cc.aoii.chemistry.material.Electrolytes.*;
import static com.gregtechceu.gtceu.api.GTValues.*;

/** Charge uses a one-millibucket template scaled by the counter-reaction. Discharge recovers 95% of the fluid. */
public final class FlowCells {
    private FlowCells() {}

    /** EU per millibucket. Packs may append their own late-game electrolytes. */
    public static Map<MaterialRegistryEntry, Long> electrolytes() {
        var values = new LinkedHashMap<MaterialRegistryEntry, Long>();
        values.put(IronChromiumRedoxFlowBatteryElectrolyte, V[UEV] / 50);
        values.put(VanadiumRedoxFlowBatteryElectrolyte, V[UIV] * 3 / 50);
        values.put(ZincIodideFlowBatteryElectrolyte, V[UXV] * 9 / 50);
        values.put(OrganicMoleculeRedoxFlowBatteryElectrolyte, V[OpV] * 20 / 50);
        values.put(SuperconductingIonRedoxFlowBatteryElectrolyte, V[MAX] * 80 / 50);
        return values;
    }

    public static void register(RecipeBook book, String energyKey, Map<MaterialRegistryEntry, Long> densities) {
        var absorb = book.machine(ChemicalProcess.FUEL_CELL_ENERGY_ABSORPTION);
        var release = book.machine(ChemicalProcess.FUEL_CELL_ENERGY_RELEASE);
        if (absorb == null || release == null) return;
        densities.forEach((fluid, density) -> {
            if (density <= 0) throw new IllegalArgumentException("Invalid energy density for " + fluid.getId());
            String id = fluid.getId().getPath();
            special(FLOW_CHARGE, absorb, id + "_charge", 20, 1)
                    .half(IonTransfer.supply(ElectrolyteType.WATER, Ions.HYDROXIDE, 1))
                    .feed(fluid.getFluid(ChemicalPhases.ENERGY_RELEASE, 1))
                    .yieldFluid(fluid.getFluid(ChemicalPhases.ENERGY_STORAGE, 1))
                    .energy(energyKey, density)
                    .register(book);
            special(FLOW_DISCHARGE, release, id + "_release", RELEASE_TICKS, -density)
                    .parameter(GTRecipe.WAIT_FOR_OUTPUTS, true)
                    .feed(fluid.getFluid(ChemicalPhases.ENERGY_STORAGE, RELEASE_TICKS))
                    .yieldFluid(fluid.getFluid(ChemicalPhases.ENERGY_RELEASE, RETURNED_ELECTROLYTE))
                    .register(book);
        });
    }

    public static long dischargeLimit(long voltage, long rate, int membraneLimit, int uses) {
        return ProcessLimits.discharge(voltage, rate, membraneLimit, uses);
    }
}
