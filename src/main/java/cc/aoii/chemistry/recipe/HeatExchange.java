// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.RichTooltip;
import cc.aoii.chemistry.reaction.HeatRecovery;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeUIModifier;

public final class HeatExchange {
    public static final String PROGRAM = "chemistry_heat_exchange";

    private HeatExchange() {}

    public static void register(RecipeBook book) {
        var type = book.machine(ChemicalProcess.HEAT_EXCHANGER);
        if (type == null) return;
        for (var cycle : book.catalog().exchanges()) {
            var recipe = book.recipe(type, cycle.path()).duration(HeatRecovery.CYCLE_TICKS)
                    .addData("eu", HeatRecovery.HEAT).addData(PROGRAM, cycle.path());
            ReactionRecipes.inputs(recipe, cycle.inputs());
            ReactionRecipes.outputs(recipe, cycle.preview());
            recipe.save(book.output());
        }
    }

    static RecipeUIModifier preview() {
        return (recipe, widget) -> {
            if (!recipe.data.contains(PROGRAM)) return;
            var streams = RecipeHelper.getOutputFluids(recipe);
            if (streams.size() != 3) return;
            var startup = streams.get(1);
            var continuous = streams.get(2);
            var tip = new RichTooltip();
            tip.addLine(Text.lang("gregtech_chemistry.exchange.start", startup.getAmount(), startup.getHoverName()));
            tip.addLine(Text.lang("gregtech_chemistry.exchange.warm", HeatRecovery.WARMUP_TICKS / 20,
                    continuous.getAmount(), continuous.getHoverName()));
            tip.addLine(Text.lang("gregtech_chemistry.exchange.reset"));
            widget.textComponents.child(Text.lang("gregtech_chemistry.exchange.output").asWidget().tooltip(tip));
        };
    }
}
