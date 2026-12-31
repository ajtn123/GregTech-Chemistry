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
import cc.aoii.chemistry.recipe.ReactionRecipes;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeMachineWidget;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import net.minecraft.network.chat.Component;

import static cc.aoii.chemistry.reaction.Reactions.CATALOG;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.RETORT;
import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

/** Keep GT's normal recipe slots, diagnostics, inventory, covers, power and recipe lock. */
final class VesselPanel {
    private VesselPanel() {}

    static ModularPanel<?> create(PosGuiData data, PanelSyncManager sync, UISettings settings, MetaMachine machine) {
        var vessel = (VesselMachine) machine;
        var kelvin = new IntSyncValue(vessel::kelvin, vessel::setKelvin).allowC2S();
        var kpa = new IntSyncValue(vessel::kpa, vessel::setKpa).allowC2S();
        var selected = new IntSyncValue(() -> program(vessel));
        sync.syncValue("vessel_program", selected);
        return MachineUIPanelBuilder.panelBuilder(machine).mainContents(parent -> {
            parent.child(new ParentWidget<>().size(169, 65).left(0).top(0)
                    .child(new GTRecipeTypeMachineWidget(vessel.getRecipeType(), sync, machine,
                            vessel.recipeLogic::getProgressPercent)));
            parent.child(field(kelvin, 293, vessel.rating().maxKelvin(), "temperature").left(13));
            parent.child(new TextWidget<>("K").size(16, 16).left(64).top(67));
            parent.child(field(kpa, vessel.rating().minKpa(), vessel.rating().maxKpa(),
                    vessel.equipment() == RETORT ? "pressure" : "vacuum").left(88));
            parent.child(new TextWidget<>("kPa").size(26, 16).left(139).top(67));
            parent.child(new TextWidget<>(() -> preview(vessel, selected.getIntValue(),
                    new OperatingWindow.Point(kelvin.getIntValue(), kpa.getIntValue())))
                    .textAlign(Alignment.Center).scale(0.85f).size(169, 14).left(0).top(85));
        }).build(data, sync, settings).excludeAreaInRecipeViewer();
    }

    private static TextFieldWidget field(IntSyncValue value, int low, int high, String key) {
        return new TextFieldWidget().size(48, 16).top(67).background(GTGuiTextures.DISPLAY)
                .setTextAlignment(Alignment.Center).setTextColor(0xFFFFFFFF).setNumbers(low, high).value(value)
                .tooltip(t -> t.addLine(Component.translatable("gregtech_chemistry.vessel." + key, formatNumbers(low),
                        formatNumbers(high))));
    }

    /** This index is only used while the panel is open. Saved jobs and locks always use stable recipe IDs. */
    private static int program(VesselMachine vessel) {
        var routes = CATALOG.routes(vessel.equipment());
        var lock = vessel.recipeLogic.getLockedRecipe();
        if (lock != null) {
            for (var condition : lock.conditions) {
                if (condition instanceof VesselCondition c) {
                    return routes.indexOf(CATALOG.find(vessel.equipment(), c.route.path()));
                }
            }
            return -1;
        }
        String material;
        var form = vessel.equipment().controls().inlet();
        if (form.solid()) {
            var stack = vessel.importItems.getStackInSlot(0);
            if (stack.isEmpty()) return -1;
            var entry = ChemicalHelper.getMaterialEntry(stack.getItem());
            if (entry == null || entry.tagPrefix() != ReactionRecipes.itemPrefix(form).value()) return -1;
            material = entry.material().getResourceLocation().toString();
        } else {
            var stack = vessel.importFluids.getFluidInTank(0);
            if (stack.isEmpty()) return -1;
            var fluid = ChemicalHelper.getMaterial(stack.getFluid());
            if (fluid == null) return -1;
            material = fluid.getResourceLocation().toString();
        }
        for (var plan : CATALOG.candidates(material, form)) {
            if (plan.route().equipment() == vessel.equipment()) return routes.indexOf(plan);
        }
        return -1;
    }

    private static Component preview(VesselMachine vessel, int index, OperatingWindow.Point point) {
        var routes = CATALOG.routes(vessel.equipment());
        if (index < 0 || index >= routes.size()) {
            return Component.translatable(vessel.equipment() == RETORT ? "gregtech_chemistry.vessel.hint"
                    : "gregtech_chemistry.vessel.liquid_hint");
        }
        Route route = routes.get(index).route();
        var reason = VesselMachine.obstruction(route, vessel.getTier(), point);
        if (reason != null) return reason;
        var cost = route.window().cost(vessel.rating(), point, route.cost());
        return Component.translatable("gregtech_chemistry.vessel.preview", formatNumbers(cost.ticks()),
                formatNumbers(cost.euPerTick()));
    }
}
