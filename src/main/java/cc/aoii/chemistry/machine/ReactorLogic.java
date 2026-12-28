// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine.RecipePreparation;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.feature.IAttachConfiguratorsTrait;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;

import java.util.Locale;
import java.util.Map;

/** One regulated batch in an ordinary GT reactor. Native recipe locks always hold the unmodified source. */
public final class ReactorLogic extends RecipeLogic implements RecipePreparation, IAttachConfiguratorsTrait {
    private static final Rating RATING = ChamberProgram.rating(ChamberProgram.MAX_KELVIN);

    @SaveField private int kelvin;
    @SaveField private int kpa;
    @SaveField private boolean paidLining;
    boolean repairing;
    private Component hold;

    ReactorShell shell() {
        return getMachine() instanceof LargeReactorMachine vessel ? vessel.shell() : null;
    }

    Rating rating() {
        var fitted = shell();
        return fitted == null ? RATING : fitted.rating();
    }

    static MutableComponent needsLining() {
        return Component.translatable("gregtech_chemistry.reactor.needs_lining");
    }

    boolean requiresLining(GTRecipe recipe) {
        var fitted = shell();
        return fitted != null && !fitted.accepts(recipe.data.getBooleanOr("chemistry_steel", false));
    }

    /** Native invalidation resets work. Hold the existing, already charged job while the vessel is open. */
    @Override
    public void resetRecipeLogic() {
        if (repairing && isActive() && lastRecipe != null && !isRemote()) {
            markLastRecipeDirty();
            updateTickSubscription();
            return;
        }
        hold = null;
        super.resetRecipeLogic();
    }

    void formed(ReactorShell vessel) {
        markLastRecipeDirty();
        hold = null;
        if (lastRecipe != null && isActive() && !vessel.holds(paidLining,
                lastRecipe.data.getIntOr("vessel_kelvin", 0), lastRecipe.data.getIntOr("vessel_kpa", 0))) {
            hold = paidLining && !vessel.lined() ? needsLining() : problem(Limit.INCOMPATIBLE);
        }
        updateTickSubscription();
    }

    @Override
    public void setupRecipe(GTRecipe recipe) {
        super.setupRecipe(recipe);
        var fitted = shell();
        paidLining = fitted != null && fitted.lined() && isActive();
        hold = null;
    }

    @Override
    public void serverTick() {
        if (hold != null && isActive() && !isSuspend()) {
            if (!isWaiting() || getBestFailureReason() != hold) setWaiting(hold);
            return;
        }
        super.serverTick();
    }

    @Override
    public void onRecipeFinish() {
        // A destination may have filled while the reactor was working or been replaced during repair.
        if (lastRecipe != null && !RecipeHelper.handleRecipe(getRLMachine(), lastRecipe, IO.OUT,
                lastRecipe.outputs, Map.of(), false, true).isSuccess()) {
            if (!isWaiting()) setWaiting(Component.translatable("gtceu.recipe_logic.insufficient_out"));
            return;
        }
        super.onRecipeFinish();
    }

    public int kelvin() { return kelvin; }
    public int kpa() { return kpa; }

    public void setTargets(int temperature, int pressure) {
        if (isRemote()) return;
        int nextKelvin = ChamberProgram.temperatureTarget(temperature);
        int nextKpa = ChamberProgram.pressureTarget(pressure);
        if (kelvin == nextKelvin && kpa == nextKpa) return;
        kelvin = nextKelvin;
        kpa = nextKpa;
        markLastRecipeDirty();
        getMachine().setChanged();
        updateTickSubscription();
    }

    @Override
    public void onMachineLoad() {
        super.onMachineLoad();
        // GT persists both the active batch and the cache. Keep the former, requote the latter.
        markLastRecipeDirty();
    }

    private long voltage() {
        return getMachine() instanceof WorkableElectricMultiblockMachine large
                ? large.getMaxVoltage() : getRLMachine().getDisplayRecipeVoltage();
    }

    public ChamberProgram.Preview preview(GTRecipe source) {
        var program = ChamberRecipeLogic.program(source);
        return program == null ? null : ChamberOrders.preview(program, source, rating(), kelvin, kpa, voltage());
    }

    @Override
    public GTRecipe prepareRecipe(GTRecipe source) {
        if (requiresLining(source)) {
            recordFailureReason(source, needsLining(), Double.POSITIVE_INFINITY);
            return null;
        }
        var program = ChamberRecipeLogic.program(source);
        if (program == null) return source;
        var rating = rating();
        var quote = ChamberOrders.preview(program, source, rating, kelvin, kpa, voltage());
        if (quote == null) return null;
        if (quote.limit() != Limit.NONE) {
            var reason = problem(quote.limit()).append(" ").append(VesselCondition.range(program.window(), rating));
            recordFailureReason(source, reason, Double.POSITIVE_INFINITY);
            return null;
        }
        return ChamberOrders.configure(source, quote);
    }

    static MutableComponent problem(Limit limit) {
        return limit == Limit.VOLTAGE ? Component.translatable("gtceu.recipe_modifier.insufficient_voltage")
                : Component.translatable("gregtech_chemistry.vessel." + limit.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public void findAndHandleRecipe() {
        super.findAndHandleRecipe();
        if (lastFailedMatches == null) return;
        // A bad setpoint cannot change between two attempts in the same tick. Preserve normal retries
        // for temporary problems such as insufficient EU or a full destination.
        var rating = rating();
        lastFailedMatches.removeIf(recipe -> {
            if (requiresLining(recipe)) return true;
            var program = ChamberRecipeLogic.program(recipe);
            return program != null && program.window().limit(rating, program.select(rating, kelvin, kpa)) != Limit.NONE;
        });
        if (lastFailedMatches.isEmpty()) lastFailedMatches = null;
    }

    /** Read from the live registry while the popup is open. Never estimate a cost from an overclocked job. */
    GTRecipe nextTemplate() {
        var candidate = lockedRecipe != null ? lockedRecipe : lastOriginRecipe != null ? lastOriginRecipe : bestFailureRecipe;
        if (candidate == null || candidate.id == null) return null;
        var holder = getRecipeManager().recipeMap().byKey(ResourceKey.create(Registries.RECIPE, candidate.id));
        return holder != null && holder.value() instanceof GTRecipe recipe &&
                recipe.getType() == getRLMachine().getRecipeType() ? recipe : null;
    }

    @Override
    public void attachLeftConfigurators(Flow flow, ModularPanel<?> panel, PanelSyncManager sync) {
        flow.child(ReactorPanel.button(sync, this));
    }
}
