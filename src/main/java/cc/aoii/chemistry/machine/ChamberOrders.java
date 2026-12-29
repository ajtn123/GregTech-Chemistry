// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.machine.ChamberSchedule.Demand;
import cc.aoii.chemistry.machine.ChamberSchedule.State;
import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Short-lived search state shared by sequential starts. The caller has already scoped the hatches. */
final class ChamberOrders {
    private final ChamberRecipeLogic logic;
    GTRecipe origin;
    GTRecipe modified;
    State obstruction;
    Limit limit;
    Component detail;

    // Default chambers see the same unpainted inputs. Skip repeated empty or ambiguous database
    // searches only within this admission pass, before any job can change those inventories.
    private record Miss(GTRecipeType type, List<RecipeHandlerList> inputs, State state) {}
    private Miss miss;

    void resetSearch() { miss = null; }

    ChamberOrders(ChamberRecipeLogic logic) {
        this.logic = logic;
    }

    GTRecipe resolve(String name) {
        return name.isEmpty() ? null : resolve(Identifier.tryParse(name));
    }

    GTRecipe resolve(Identifier id) {
        if (id == null) return null;
        var entry = logic.getRecipeManager().recipeMap().byKey(ResourceKey.create(Registries.RECIPE, id));
        return entry != null && entry.value() instanceof GTRecipe recipe && logic.supports(recipe) ? recipe : null;
    }

    private boolean valid(GTRecipe recipe) {
        return recipe != null && recipe.id != null && recipe.getType() == logic.getRLMachine().getRecipeType();
    }

    private ActionResult supply(GTRecipe recipe) {
        // GT's simulated match writes the selected handler color. Keep the registry template clean.
        return RecipeHelper.handleRecipe(logic.getRLMachine(), recipe.copy(), IO.IN, recipe.inputs,
                Map.of(), false, true);
    }

    /** A deliberate player action. A running order remains selectable even after its feed was consumed. */
    String nextLock(String current, GTRecipe paid) {
        if (current.isEmpty() && valid(paid)) return paid.id.toString();
        var options = new TreeSet<String>();
        if (valid(paid)) options.add(paid.id.toString());
        var matches = logic.searchRecipe();
        while (matches.hasNext()) {
            var recipe = matches.next();
            if (valid(recipe) && supply(recipe).isSuccess()) options.add(recipe.id.toString());
        }
        if (options.isEmpty()) return current;
        var next = options.higher(current);
        return next == null ? options.first() : next;
    }

    private GTRecipe select(String lock, GTRecipe requested) {
        if (requested != null) {
            if (!valid(requested) || (!lock.isEmpty() && !lock.equals(requested.id.toString()))) return null;
            return requested;
        }
        if (!lock.isEmpty()) {
            var recipe = resolve(lock);
            if (!valid(recipe)) {
                obstruction = State.UNAVAILABLE;
                return null;
            }
            return recipe;
        }
        var machine = logic.getRLMachine();
        var type = machine.getRecipeType();
        var inputs = machine.getCapabilitiesProxy().getOrDefault(IO.IN, List.of());
        if (miss != null && miss.type == type && miss.inputs.equals(inputs)) {
            obstruction = miss.state;
            return null;
        }
        GTRecipe found = null;
        var matches = logic.searchRecipe();
        while (matches.hasNext()) {
            var recipe = matches.next();
            if (!valid(recipe) || (found != null && recipe.id.equals(found.id)) || !supply(recipe).isSuccess()) continue;
            // Losing power or filling a product tank must never silently select a different reaction.
            if (found != null) {
                obstruction = State.AMBIGUOUS;
                miss = new Miss(type, inputs, obstruction);
                return null;
            }
            found = recipe;
        }
        if (found == null) miss = new Miss(type, inputs, State.IDLE);
        return found;
    }

    static ChamberProgram.Preview preview(ChamberProgram program, GTRecipe recipe, Rating rating,
                                          int kelvin, int kpa, long voltage) {
        var input = recipe.getInputEUt();
        if (input.isEmpty() || input.voltage() > Integer.MAX_VALUE || recipe.duration < 1) return null;
        return program.preview(rating, kelvin, kpa, voltage, new Cost(recipe.duration, (int) input.voltage()));
    }

    private GTRecipe configure(Rating rating, int kelvin, int kpa) {
        var program = ChamberRecipeLogic.program(origin);
        if (program == null) return origin.copy();
        var preview = preview(program, origin, rating, kelvin, kpa, logic.hostVoltage());
        if (preview == null) return null;
        limit = preview.limit();
        if (limit != Limit.NONE) return null;
        return configure(origin, preview);
    }

    /** Ordinary reactors and plant chambers quote the same batch before the host applies overclocks. */
    static GTRecipe configure(GTRecipe source, ChamberProgram.Preview preview) {
        if (preview.limit() != Limit.NONE) throw new IllegalArgumentException("Blocked reactor program");
        var point = preview.point();
        var cost = preview.cost();
        var batch = source.copy();
        batch.data = source.data.copy();
        batch.data.putInt("vessel_kelvin", point.kelvin());
        batch.data.putInt("vessel_kpa", point.kpa());
        batch.duration = cost.ticks();
        EURecipeCapability.putEUContent(batch.tickInputs, source.getInputEUt().withVoltage(cost.euPerTick()));
        return batch;
    }

    Demand prepare(String lock, GTRecipe requested, Rating rating, int kelvin, int kpa,
                   long availablePower, int availableNitrogen, int availableVacuum) {
        obstruction = State.IDLE;
        limit = Limit.NONE;
        detail = null;
        modified = null;
        origin = select(lock, requested);
        if (origin == null) return null;
        // A locked template stays available for setup and diagnostics even with an empty feed.
        if (requested != null || !lock.isEmpty()) {
            var feed = supply(origin);
            if (!feed.isSuccess()) {
                detail = feed.reason();
                return null;
            }
        }
        var host = logic.getRLMachine();
        obstruction = State.CONDITIONS;
        if (origin.getInputEUt().voltage() > logic.hostVoltage()) {
            limit = Limit.VOLTAGE;
            return null;
        }
        var configured = configure(rating, kelvin, kpa);
        if (configured == null) return null;
        int pressure = configured.data.getIntOr("vessel_kpa", 0);
        logic.limitPressure(pressure, availableNitrogen, availableVacuum);
        if (logic.parallelLimit() == 0) {
            obstruction = State.VACUUM;
            return null;
        }
        modified = host.fullModifyRecipe(configured);
        if (modified == null) return null;
        if (modified.parallels > logic.parallelLimit()) {
            obstruction = State.PARALLELS;
            if (modified.parallels > ChamberPressure.limit(pressure, availableNitrogen)) obstruction = State.NITROGEN;
            if (modified.parallels > ChamberPressure.vacuumLimit(pressure, availableVacuum)) obstruction = State.VACUUM;
            return null;
        }
        var gate = RecipeHelper.checkConditions(modified, logic);
        if (!gate.isSuccess()) {
            detail = gate.reason();
            return null;
        }
        if (!complete(origin.outputs, modified.outputs) || !complete(origin.tickOutputs, modified.tickOutputs)) {
            obstruction = State.OUTPUT;
            return null;
        }

        var match = RecipeHelper.matchContents(host, modified);
        if (!match.isSuccess()) {
            detail = match.reason();
            obstruction = match.io() == IO.OUT ? State.OUTPUT
                    : match.capability() == EURecipeCapability.CAP ? State.POWER : State.IDLE;
            return null;
        }
        long power = modified.getInputEUt().getTotalEU();
        if (power <= 0 || modified.parallels <= 0 || modified.duration <= 0) return null;
        if (power > availablePower) {
            obstruction = State.POWER;
            return null;
        }
        return Demand.atPressure(modified.parallels, power, pressure);
    }

    private static boolean complete(Map<RecipeCapability<?>, List<Content>> expected,
                                    Map<RecipeCapability<?>, List<Content>> result) {
        for (var entry : expected.entrySet()) {
            if (result.getOrDefault(entry.getKey(), List.of()).size() < entry.getValue().size()) return false;
        }
        return true;
    }
}
