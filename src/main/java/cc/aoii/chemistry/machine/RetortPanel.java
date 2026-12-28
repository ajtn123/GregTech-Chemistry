// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import cc.aoii.chemistry.reaction.OperatingWindow;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import cc.aoii.chemistry.reaction.Species;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeMachineWidget;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import net.minecraft.network.chat.Component;

import static cc.aoii.chemistry.reaction.InorganicReactions.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.RETORT;

/** Keep GT's normal recipe slots, diagnostics, inventory, covers, power and recipe lock. */
final class RetortPanel {
    private RetortPanel() {}

    static ModularPanel<?> create(PosGuiData data, PanelSyncManager sync, UISettings settings, MetaMachine machine) {
        var retort = (RetortMachine) machine;
        var kelvin = new IntSyncValue(retort::kelvin, retort::setKelvin).allowC2S();
        var kpa = new IntSyncValue(retort::kpa, retort::setKpa).allowC2S();
        var selected = new IntSyncValue(() -> program(retort));
        sync.syncValue("retort_program", selected);
        return MachineUIPanelBuilder.panelBuilder(machine).mainContents(parent -> {
            parent.child(new ParentWidget<>().size(169, 65).left(0).top(0)
                    .child(new GTRecipeTypeMachineWidget(retort.getRecipeType(), sync, machine,
                            retort.recipeLogic::getProgressPercent)));
            parent.child(field(kelvin, 293, retort.rating().maxKelvin(), "temperature").left(13));
            parent.child(new TextWidget<>("K").size(16, 16).left(64).top(67));
            parent.child(field(kpa, 100, retort.rating().maxKpa(), "pressure").left(88));
            parent.child(new TextWidget<>("kPa").size(26, 16).left(139).top(67));
            parent.child(new TextWidget<>(() -> preview(retort, selected.getIntValue(),
                    new OperatingWindow.Point(kelvin.getIntValue(), kpa.getIntValue())))
                    .textAlign(Alignment.Center).scale(0.85f).size(169, 14).left(0).top(85));
        }).build(data, sync, settings).excludeAreaInRecipeViewer();
    }

    private static TextFieldWidget field(IntSyncValue value, int low, int high, String key) {
        return new TextFieldWidget().size(48, 16).top(67).background(GTGuiTextures.DISPLAY)
                .setTextAlignment(Alignment.Center).setTextColor(0xFFFFFFFF).setNumbers(low, high).value(value)
                .tooltip(t -> t.addLine(Component.translatable("gregtech_chemistry.retort." + key, low, high)));
    }

    /** This index is only used while the panel is open. Saved jobs and locks always use stable recipe IDs. */
    private static int program(RetortMachine retort) {
        var routes = CATALOG.routes(RETORT);
        var lock = retort.recipeLogic.getLockedRecipe();
        if (lock != null) {
            for (var condition : lock.conditions) {
                if (condition instanceof RetortCondition c) return routes.indexOf(CATALOG.find(RETORT, c.route.path()));
            }
            return -1;
        }
        var stack = retort.importItems.getStackInSlot(0);
        if (stack.isEmpty()) return -1;
        var entry = ChemicalHelper.getMaterialEntry(stack.getItem());
        if (entry == null || entry.tagPrefix() != TagPrefix.dust.value()) return -1;
        for (var plan : CATALOG.candidates(entry.material().getResourceLocation().toString(), Species.Form.DUST)) {
            if (plan.route().equipment() == RETORT) return routes.indexOf(plan);
        }
        return -1;
    }

    private static Component preview(RetortMachine retort, int index, OperatingWindow.Point point) {
        var routes = CATALOG.routes(RETORT);
        if (index < 0 || index >= routes.size()) return Component.translatable("gregtech_chemistry.retort.hint");
        Route route = routes.get(index).route();
        var reason = RetortMachine.obstruction(route, retort.getTier(), point);
        if (reason != null) return reason;
        var cost = route.window().cost(retort.rating(), point, route.cost());
        return Component.translatable("gregtech_chemistry.retort.preview", cost.ticks(), cost.euPerTick());
    }
}
