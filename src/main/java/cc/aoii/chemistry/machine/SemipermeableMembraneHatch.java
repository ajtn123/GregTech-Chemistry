// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import cc.aoii.chemistry.electrochemistry.IonMembrane;
import cc.aoii.chemistry.electrochemistry.MembraneType;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IMuiMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Dedicated, non-shared storage. Membranes never enter ordinary item input lists. */
public class SemipermeableMembraneHatch extends MultiblockPartMachine implements IMuiMachine {
    private final MembraneWear policy;
    @SaveField
    private final NotifiableItemStackHandler inventory;

    public SemipermeableMembraneHatch(BlockEntityCreationInfo info) {
        this(info, MembraneWear.STANDARD);
    }

    protected SemipermeableMembraneHatch(BlockEntityCreationInfo info, MembraneWear policy) {
        super(info);
        this.policy = policy;
        inventory = attachTrait(new NotifiableItemStackHandler(policy == MembraneWear.ADVANCED ? 9 : 1,
                IO.IN, IO.BOTH).setFilter(stack -> IonMembrane.of(stack) != null));
        inventory.addChangedListener(() -> getControllers().forEach(controller -> {
            if (controller instanceof IRecipeLogicMachine machine) {
                var logic = machine.getRecipeLogic();
                logic.markLastRecipeDirty();
                logic.updateTickSubscription();
            }
        }));
    }

    public NotifiableItemStackHandler getInventory() {
        return inventory;
    }

    @Override
    public List<RecipeHandlerList> getRecipeHandlers() {
        return List.of();
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String name) {
        return false;
    }

    @Override
    public void buildMainUI(ParentWidget<?> main, PosGuiData data, PanelSyncManager sync, UISettings settings) {
        var slots = Flow.column().coverChildren().center();
        int width = inventory.getSlots() == 1 ? 1 : 3;
        for (int y = 0; y < width; ++y) {
            var row = Flow.row().coverChildren();
            for (int x = 0; x < width; ++x) {
                row.child(new ItemSlot().slot(new ModularSlot(inventory.storage, y * width + x)));
            }
            slots.child(row);
        }
        main.child(slots);
    }

    private record Selection(IonMembrane grade, int index, int remaining) {}

    private @Nullable Selection find(@Nullable MembraneType requested) {
        for (int slot = 0; slot < inventory.getSlots(); ++slot) {
            var stack = inventory.getStackInSlot(slot);
            var grade = IonMembrane.of(stack);
            if (grade == null || (requested != null && grade.type() != requested)) continue;
            int life = stack.getMaxDamage() - stack.getDamageValue();
            if (life > 0) return new Selection(grade, slot, life);
        }
        return null;
    }

    public @Nullable IonMembrane membrane(@Nullable MembraneType type) {
        var match = find(type);
        return match == null ? null : match.grade();
    }

    public @Nullable IonMembrane firstAvailable() {
        return membrane(null);
    }

    public int remaining(IonMembrane grade) {
        var match = find(grade.type());
        return match != null && match.grade() == grade ? match.remaining() : 0;
    }

    public int parallelLimit(int remaining) {
        return policy.limit(remaining);
    }

    public int wear(int runs) {
        return policy.cost(runs);
    }

    public void consumeUse(IonMembrane grade) {
        spend(grade, 1);
    }

    public void consumeUses(IonMembrane grade, int runs) {
        spend(grade, wear(runs));
    }

    public void spend(IonMembrane grade, int damage) {
        var selected = find(grade.type());
        if (damage < 1 || selected == null || selected.grade() != grade || damage > selected.remaining()) {
            throw new IllegalArgumentException("Insufficient durability for selected membrane");
        }
        int slot = selected.index();
        inventory.setStackInSlot(slot, ConsumableWear.apply(inventory.getStackInSlot(slot), damage));
    }
}
