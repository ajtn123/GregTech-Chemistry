// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.DynamicLinkedSyncHandler;
import brachy.modularui.value.sync.GenericListSyncHandler;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.ReactionCatalog.Direction;
import com.gregtechceu.gtceu.common.mui.GTByteBufAdapters;
import com.gregtechceu.gtceu.common.mui.widgets.PopupPanel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

/** The normal GT single-block and multiblock panels keep their slots, circuit, lock and diagnostics. */
final class ReactorPanel {
    private static final String KEY = "gregtech_chemistry.reactor.";

    private ReactorPanel() {}

    static IWidget button(PanelSyncManager sync, ReactorLogic logic) {
        var settings = sync.syncedPanel("reactor_settings", true, (manager, handler) -> settings(manager, logic));
        return new ButtonWidget<>().size(18).overlay(Text.of(Component.literal("K")))
                .addTooltipLine(Text.lang(KEY + "title"))
                .onMousePressed((context, button) -> {
                    if (settings.isPanelOpen()) settings.closePanel();
                    else settings.openPanel();
                    return true;
                });
    }

    private static ModularPanel<?> settings(PanelSyncManager sync, ReactorLogic logic) {
        var list = new ListWidget<>().size(192, 173).collapseDisabledChildren();
        list.child(Text.lang(KEY + "title").asWidget());
        list.child(number("temperature", ChamberProgram.MAX_KELVIN, new IntSyncValue(logic::kelvin,
                value -> logic.setTargets(value, logic.kpa()))));
        list.child(number("pressure", ChamberProgram.MAX_KPA, new IntSyncValue(logic::kpa,
                value -> logic.setTargets(logic.kelvin(), value))));
        sync.registerSyncedAction("defaults", false, true, buf -> logic.setTargets(0, 0));
        list.child(new ButtonWidget<>().size(184, 16).overlay(Text.lang(KEY + "defaults"))
                .onMousePressed((context, button) -> {
                    sync.callSyncedAction("defaults", buf -> {});
                    return true;
                }));
        list.child(Text.lang(KEY + "hint").asWidget().width(184));
        list.child(preview(sync, logic));
        return PopupPanel.createPopupPanel("reactor_settings", 204, 185).child(list.margin(6));
    }

    private static IWidget number(String label, int high, IntSyncValue target) {
        return Flow.row().size(184, 17).childPadding(4)
                .child(new TextFieldWidget().size(54, 16).setNumbers(0, high).value(target.allowC2S()))
                .child(Text.lang(KEY + label).asWidget());
    }

    @SuppressWarnings("unchecked")
    private static IWidget preview(PanelSyncManager sync, ReactorLogic logic) {
        GenericListSyncHandler<FriendlyByteBuf, Component> lines = sync.getOrCreateSyncHandler(
                "reactor_preview", GenericListSyncHandler.class,
                () -> GenericListSyncHandler.<FriendlyByteBuf, Component>builder()
                        .getter(() -> describe(logic)).adapter(GTByteBufAdapters.COMPONENT).build());
        var text = new DynamicLinkedSyncHandler<>(lines).widgetProvider((manager, values) -> {
            var column = Flow.col().coverChildrenHeight().widthRel(1).childPadding(2)
                    .crossAxisAlignment(Alignment.CrossAxis.START);
            for (var line : values.getValue()) column.child(Text.of(line).asWidget().widthRel(1));
            return column;
        });
        return new DynamicWidget<>().width(184).coverChildrenHeight().syncHandler(text);
    }

    static List<Component> describe(ReactorLogic logic) {
        var rows = new ArrayList<Component>(6);
        var shell = logic.shell();
        if (shell != null) {
            var rating = shell.rating();
            rows.add(Component.translatable(KEY + (shell.lined() ? "lined" : "steel"),
                    formatNumbers(rating.maxKelvin()), formatNumbers(rating.maxKpa())));
            if (!shell.lined()) {
                rows.add(Component.translatable(KEY + "walls", formatNumbers(shell.steelWalls())));
                if (shell.steelPipe()) rows.add(Component.translatable(KEY + "pipe"));
            }
        }
        var running = logic.getLastRecipe();
        if (running != null && !logic.isIdle() && running.data.getIntOr("vessel_kelvin", 0) != 0) {
            rows.add(Component.translatable(KEY + "current", formatNumbers(running.data.getIntOr("vessel_kelvin", 0)),
                    formatNumbers(running.data.getIntOr("vessel_kpa", 0))));
        }
        var source = logic.nextTemplate();
        if (source == null) {
            rows.add(Component.translatable(KEY + "empty"));
            return rows;
        }
        if (logic.requiresLining(source)) {
            rows.add(ReactorLogic.needsLining());
            return rows;
        }
        var next = logic.preview(source);
        if (next == null) {
            rows.add(Component.translatable(KEY + "fixed"));
            return rows;
        }
        var range = next.program().window();
        var rating = logic.rating();
        var best = range.fastest(rating);
        var direction = next.program().direction() == Direction.REVERSE ? "reverse" : "forward";
        rows.add(Component.translatable(KEY + direction, formatNumbers(next.point().kelvin()),
                formatNumbers(next.point().kpa())));
        rows.add(VesselCondition.range(range, rating));
        if (next.limit() == Limit.NONE) {
            rows.add(Component.translatable("gregtech_chemistry.vessel.preview", formatNumbers(next.cost().ticks()),
                    formatNumbers(next.cost().euPerTick())));
        } else {
            rows.add(ReactorLogic.problem(next.limit()));
        }
        if (!best.equals(next.point())) rows.add(Component.translatable(KEY + "fastest", formatNumbers(best.kelvin()),
                formatNumbers(best.kpa())));
        return rows;
    }
}
