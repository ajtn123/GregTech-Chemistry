// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.electrochemistry.ReactionController;
import cc.aoii.chemistry.recipe.ChemicalProcess;
import cc.aoii.chemistry.recipe.FlowCells;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.misc.EnergyContainerList;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.utils.GTUtil;

import java.util.function.Function;

import static cc.aoii.chemistry.recipe.ChemicalProcess.*;

/** A single-batch GT8 cell using shared hatches. Only a balanced pair or a complete discharge may start. */
public final class ElectrochemicalCell extends WorkableElectricMultiblockMachine {
    public static final String ENERGY = "converted_energy";
    private final ReactionController reactions = new ReactionController();
    private final Function<ChemicalProcess, GTRecipeTypeEntry> types;

    public ElectrochemicalCell(BlockEntityCreationInfo info, Function<ChemicalProcess, GTRecipeTypeEntry> types) {
        super(info, new CellLogic());
        this.types = types;
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        reactions.attach(this);
    }

    @Override
    public void invalidateStructure(String name) {
        reactions.detach();
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        reactions.detach();
        super.onPartUnload();
    }

    @Override
    public boolean isGenerator() {
        return getActiveRecipeType() == 2;
    }

    @Override
    public void setActiveRecipeType(int index) {
        if (index < 0 || index > 2 || getRecipeLogic().isActive()) return;
        super.setActiveRecipeType(index);
        energyContainer = null;
        if (isFormed() && !isRemote()) {
            tier = GTUtil.getFloorTierByVoltage(getMaxVoltage());
            getRecipeLogic().markLastRecipeDirty();
            getRecipeLogic().updateTickSubscription();
        }
    }

    @Override
    public EnergyContainerList getEnergyContainer() {
        var ports = getCapabilitiesFlat(isGenerator() ? IO.OUT : IO.IN, EURecipeCapability.CAP);
        return new EnergyContainerList(ports.stream().filter(IEnergyContainer.class::isInstance)
                .map(IEnergyContainer.class::cast).toList());
    }

    @Override
    public GTRecipe doModifyRecipe(GTRecipe source) {
        var hatch = reactions.hatch();
        if (hatch == null || source.recipeType != getRecipeType()) return null;
        if (isGenerator()) {
            var grade = hatch.firstAvailable();
            if (grade == null || FlowCells.dischargeLimit(getMaxVoltage(), source.getOutputEUt().getTotalEU(),
                    grade.fuelcellParallel(), hatch.remaining(grade)) < 1) return null;
        } else if (source.getInputEUt().getTotalEU() > getMaxVoltage()) return null;
        return super.doModifyRecipe(source);
    }

    private static final class CellLogic extends RecipeLogic {
        private ElectrochemicalCell cell() { return (ElectrochemicalCell) getMachine(); }

        @Override public boolean supportsRecipeLock() { return false; }

        @Override
        public void findAndHandleRecipe() {
            var machine = cell();
            if (machine.isGenerator()) {
                super.findAndHandleRecipe();
                return;
            }
            lastRecipe = lastOriginRecipe = lastUnrolledRecipe = null;
            lastFailedMatches = null;
            clearFailureReason();
            recipeDirty = false;
            boolean charging = machine.getActiveRecipeType() == 1;
            var type = machine.types.apply(charging ? FUEL_CELL_ENERGY_ABSORPTION : ELECTROPLATING);
            machine.reactions.search(type, ENERGY, charging, machine, machine.reactions.hatch(),
                    this::checkMatchedRecipeAvailable);
        }

        @Override
        protected ActionResult handleRecipeIO(GTRecipe recipe, IO io) {
            if (io != IO.IN) return super.handleRecipeIO(recipe, io);
            var machine = cell();
            var hatch = machine.reactions.hatch();
            if (machine.isGenerator()) {
                return ReactionController.discharge(recipe.getTotalRuns(), hatch, () -> super.handleRecipeIO(recipe, io));
            }
            return machine.reactions.consume(recipe, hatch, getChanceCaches(), () -> super.handleRecipeIO(recipe, io));
        }

        @Override
        public void onRecipeFinish() {
            markLastRecipeDirty();
            super.onRecipeFinish();
        }
    }
}
