// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.RichTooltip;
import cc.aoii.chemistry.reaction.OperatingWindow;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeUIModifier;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;

import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.RETORT;
import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.V;
import static com.gregtechceu.gtceu.api.GTValues.VNF;
import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

/** The same program drives viewer hints, admission and the environment recorded on paid work. */
public final class VesselCondition extends RecipeCondition<VesselCondition> {
    static final MapCodec<VesselCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
            RecipeCondition.isReverse(instance)
                    .and(Codec.STRING.fieldOf("equipment").forGetter((VesselCondition c) -> c.route.equipment().name()))
                    .and(Codec.STRING.fieldOf("program").forGetter((VesselCondition c) -> c.route.path()))
                    .apply(instance, VesselCondition::new));

    final Route route;

    VesselCondition() {
        this(CATALOG.routes(RETORT).getFirst().route());
    }

    public VesselCondition(Route route) {
        super(false);
        if (!route.equipment().controlled()) throw new IllegalArgumentException("Expected a controlled route");
        this.route = route;
    }

    private VesselCondition(boolean inverted, String equipment, String program) {
        super(inverted);
        var machine = Equipment.valueOf(equipment);
        var plan = CATALOG.find(machine, program);
        if (!machine.controlled() || plan == null) {
            throw new IllegalArgumentException("Unknown vessel program " + equipment + "/" + program);
        }
        this.route = plan.route();
    }

    @Override
    public RecipeConditionType<VesselCondition> getType() {
        return ProcessMachines.CONDITION.value();
    }

    @Override
    public VesselCondition createTemplate() {
        return new VesselCondition(route);
    }

    @Override
    public Component getTooltips() {
        return range(route.window(), null);
    }

    @Override
    public RecipeUIModifier modifyUI() {
        return (recipe, widget) -> {
            var tip = new RichTooltip();
            var ratings = route.equipment().controls().tiers();
            for (int i = 0; i < ratings.size(); i++) {
                var rating = ratings.get(i);
                var point = route.window().fastest(rating);
                if (route.limit(V[LV + i], rating, point) != OperatingWindow.Limit.NONE) continue;
                tip.addLine(Text.lang("gregtech_chemistry.vessel.fastest", VNF[LV + i], formatNumbers(point.kelvin()),
                        formatNumbers(point.kpa())));
            }
            widget.textComponents.child(Text.of(getTooltips()).asWidget().tooltip(tip));
        };
    }

    public static Component range(OperatingWindow window, OperatingWindow.Rating rating) {
        int maxKelvin = rating == null ? window.maxKelvin() : Math.min(window.maxKelvin(), rating.maxKelvin());
        int minKpa = rating == null ? window.minKpa() : Math.max(window.minKpa(), rating.minKpa());
        int maxKpa = rating == null ? window.maxKpa() : Math.min(window.maxKpa(), rating.maxKpa());
        return Component.translatable("gregtech_chemistry.vessel.window",
                formatNumbers(window.minKelvin()), formatNumbers(maxKelvin), formatNumbers(minKpa),
                        formatNumbers(maxKpa));
    }

    @Override
    protected boolean testCondition(GTRecipe recipe, RecipeLogic logic) {
        if (!(logic.getMachine() instanceof VesselMachine machine) || machine.equipment() != route.equipment()) return false;
        // GT rechecks conditions during work. The two panel fields describe the *next* batch.
        int kelvin = recipe.data.getIntOr("vessel_kelvin", machine.kelvin());
        int kpa = recipe.data.getIntOr("vessel_kpa", machine.kpa());
        return route.limit(V[machine.getTier()], machine.rating(), new OperatingWindow.Point(kelvin, kpa))
                == OperatingWindow.Limit.NONE;
    }
}
