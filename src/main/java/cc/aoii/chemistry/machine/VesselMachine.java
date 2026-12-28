// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Point;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import net.minecraft.network.chat.Component;

import java.util.Locale;

import static com.gregtechceu.gtceu.api.GTValues.V;

public final class VesselMachine extends SimpleTieredMachine {
    private final Equipment equipment;
    @SaveField private int kelvin;
    @SaveField private int kpa = 100;

    VesselMachine(BlockEntityCreationInfo info, int tier, Equipment equipment) {
        super(info, tier, new VesselLogic(), GTMachineUtils.defaultTankSizeFunction);
        this.equipment = equipment;
        kelvin = equipment.controls().defaultKelvin();
    }

    Equipment equipment() {
        return equipment;
    }

    Rating rating() {
        return ProcessMachines.rating(equipment, tier);
    }

    public int kelvin() {
        return kelvin;
    }

    public int kpa() {
        return kpa;
    }

    public void setKelvin(int value) {
        configure(Math.clamp(value, 293, rating().maxKelvin()), kpa);
    }

    public void setKpa(int value) {
        configure(kelvin, Math.clamp(value, rating().minKpa(), rating().maxKpa()));
    }

    private void configure(int temperature, int pressure) {
        if (isRemote() || (kelvin == temperature && kpa == pressure)) return;
        kelvin = temperature;
        kpa = pressure;
        setChanged();
        recipeLogic.markLastRecipeDirty();
        recipeLogic.updateTickSubscription();
    }

    /** Returns the reason the next batch cannot run, independent of feed, output space and stored EU. */
    static Component obstruction(Route route, int tier, Point point) {
        var rating = ProcessMachines.rating(route.equipment(), tier);
        var limit = route.limit(V[tier], rating, point);
        if (limit == Limit.VOLTAGE) {
            return Component.translatable("gtceu.recipe_modifier.insufficient_voltage");
        }
        if (limit == Limit.NONE) return null;
        return Component.translatable("gregtech_chemistry.vessel." + limit.name().toLowerCase(Locale.ROOT))
                .append(" ").append(VesselCondition.range(route.window(), limit == Limit.INCOMPATIBLE ? null : rating));
    }

    @Override
    public GTRecipe doModifyRecipe(GTRecipe source) {
        for (var condition : source.conditions) {
            if (!(condition instanceof VesselCondition program)) continue;
            var route = program.route;
            if (route.equipment() != equipment) return null;
            var point = new Point(kelvin, kpa);
            var reason = obstruction(route, tier, point);
            if (reason != null) {
                RecipeLogic.putFailureReason(this, source, reason);
                return null;
            }
            var rated = new Cost(source.duration, Math.toIntExact(source.getInputEUt().voltage()));
            var cost = route.window().cost(rating(), point, rated);
            var batch = source.copy();
            // GTRecipe.copy shares recipe data. Never write a vessel's settings into the global template.
            batch.data = source.data.copy();
            batch.data.putInt("vessel_kelvin", kelvin);
            batch.data.putInt("vessel_kpa", kpa);
            batch.duration = cost.ticks();
            EURecipeCapability.putEUContent(batch.tickInputs, new EnergyStack(cost.euPerTick()));
            return super.doModifyRecipe(batch);
        }
        return null;
    }

    private static final class VesselLogic extends RecipeLogic {
        @Override
        public void onMachineLoad() {
            super.onMachineLoad();
            // GT saves the cached recipe but not the dirty flag. Recheck before the next admission.
            markLastRecipeDirty();
        }

        @Override
        public void findAndHandleRecipe() {
            super.findAndHandleRecipe();
            if (lastFailedMatches == null) return;
            var machine = (VesselMachine) getMachine();
            var point = new Point(machine.kelvin, machine.kpa);
            // A pressure or tier failure cannot clear on the next tick. Keep the diagnosis, but sleep
            // until a panel edit, recipe lock or inventory change wakes GT's normal subscription.
            lastFailedMatches.removeIf(recipe -> {
                for (var condition : recipe.conditions) {
                    if (condition instanceof VesselCondition c) {
                        return c.route.equipment() != machine.equipment ||
                                c.route.limit(V[machine.getTier()], machine.rating(), point) != Limit.NONE;
                    }
                }
                return true;
            });
            if (lastFailedMatches.isEmpty()) lastFailedMatches = null;
        }
    }
}
