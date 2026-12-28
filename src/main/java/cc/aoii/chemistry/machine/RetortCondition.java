// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.reaction.OperatingWindow;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;

import static cc.aoii.chemistry.reaction.InorganicReactions.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.RETORT;
import static com.gregtechceu.gtceu.api.GTValues.V;

/** The same program drives viewer hints, admission and the environment recorded on paid work. */
public final class RetortCondition extends RecipeCondition<RetortCondition> {
    static final MapCodec<RetortCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
            RecipeCondition.isReverse(instance)
                    .and(Codec.STRING.fieldOf("program").forGetter((RetortCondition c) -> c.route.path()))
                    .apply(instance, RetortCondition::new));

    final Route route;

    RetortCondition() {
        this(CATALOG.routes(RETORT).getFirst().route().path());
    }

    public RetortCondition(String program) {
        this(false, program);
    }

    private RetortCondition(boolean inverted, String program) {
        super(inverted);
        var plan = CATALOG.find(RETORT, program);
        if (plan == null) throw new IllegalArgumentException("Unknown retort program " + program);
        this.route = plan.route();
    }

    @Override
    public RecipeConditionType<RetortCondition> getType() {
        return Retort.CONDITION.value();
    }

    @Override
    public RetortCondition createTemplate() {
        return new RetortCondition(route.path());
    }

    @Override
    public Component getTooltips() {
        return range(route.window(), null);
    }

    static Component range(OperatingWindow window, OperatingWindow.Rating rating) {
        int maxKelvin = rating == null ? window.maxKelvin() : Math.min(window.maxKelvin(), rating.maxKelvin());
        int maxKpa = rating == null ? window.maxKpa() : Math.min(window.maxKpa(), rating.maxKpa());
        return Component.translatable("gregtech_chemistry.retort.window",
                window.minKelvin(), maxKelvin, window.minKpa(), maxKpa);
    }

    @Override
    protected boolean testCondition(GTRecipe recipe, RecipeLogic logic) {
        if (!(logic.getMachine() instanceof RetortMachine machine)) return false;
        // GT rechecks conditions during work. The two panel fields describe the *next* batch.
        int kelvin = recipe.data.getIntOr("retort_kelvin", machine.kelvin());
        int kpa = recipe.data.getIntOr("retort_kpa", machine.kpa());
        return route.limit(V[machine.getTier()], machine.rating(), new OperatingWindow.Point(kelvin, kpa))
                == OperatingWindow.Limit.NONE;
    }
}
