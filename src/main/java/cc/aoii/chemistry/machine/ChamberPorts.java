// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.material.IndustrialGases;
import com.gregtechceu.gtceu.api.blockentity.IPaintable;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupColor;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import net.minecraft.world.item.DyeColor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Narrow both GT lookup and GT I/O to the same inventory. Never repaint or subscribe a second time. */
final class ChamberPorts {
    private static final DyeColor[] COLORS = {DyeColor.BLUE, DyeColor.ORANGE, DyeColor.LIME, DyeColor.PURPLE};

    static DyeColor color(int slot) {
        return COLORS[slot];
    }

    private static final class View implements IRecipeCapabilityHolder {
        private final Map<IO, List<RecipeHandlerList>> proxy = new EnumMap<>(IO.class);
        private final Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> flat = new EnumMap<>(IO.class);

        @Override public Map<IO, List<RecipeHandlerList>> getCapabilitiesProxy() { return proxy; }
        @Override public Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> getCapabilitiesFlat() { return flat; }

        void reset() {
            proxy.clear();
            flat.clear();
        }
    }

    /** A chamber color assigns a port. Within its chamber it may combine with unpainted supplies. */
    private static final class LocalList extends RecipeHandlerList {
        private final RecipeHandlerList original;
        private final boolean dedicated;

        LocalList(RecipeHandlerList original, boolean dedicated) {
            super(original.getHandlerIO());
            this.original = original;
            this.dedicated = dedicated;
            original.getHandlerMap().values().forEach(this::addHandlers);
        }

        @Override public boolean isDistinct() { return original.isDistinct(); }
        @Override public RecipeHandlerGroup getGroup() {
            return original.getGroup() instanceof RecipeHandlerGroupColor
                    ? RecipeHandlerGroupColor.UNDYED : original.getGroup();
        }
        @Override public long getPriority() { return dedicated ? Long.MAX_VALUE : original.getPriority(); }
        @Override public Map<RecipeCapability<?>, List<Object>> handleRecipe(IO io, GTRecipe recipe,
                Map<RecipeCapability<?>, List<Object>> contents, boolean simulate) {
            return original.handleRecipe(io, recipe, contents, simulate);
        }
    }

    private static final class Port {
        final MultiblockPartMachine part;
        final RecipeHandlerList source;
        final boolean material;
        int paint;

        Port(MultiblockPartMachine part, RecipeHandlerList source) {
            this.part = part;
            this.source = source;
            material = source.hasCapability(ItemRecipeCapability.CAP) || source.hasCapability(FluidRecipeCapability.CAP);
        }

        int colorNow() {
            return part == null ? source.getColor() : part.getPaintingColor();
        }
    }

    private final List<Port> ports = new ArrayList<>();
    private final List<FluidHatchPartMachine> tanks = new ArrayList<>();
    private final View[] views = new View[ChamberSchedule.SIZE];

    ChamberPorts() {
        for (int i = 0; i < views.length; i++) views[i] = new View();
    }

    void clear() {
        ports.clear();
        tanks.clear();
        for (var view : views) view.reset();
    }

    void attach(WorkableMultiblockMachine machine) {
        clear();
        var owners = new IdentityHashMap<RecipeHandlerList, MultiblockPartMachine>();
        for (var part : machine.getParts()) {
            // Only physical GT tanks can hold a working charge. Network and infinite hatches may
            // display a virtual fluid stack or expose the same supply at multiple positions.
            if (part.getClass() == FluidHatchPartMachine.class) {
                var hatch = (FluidHatchPartMachine) part;
                if (hatch.tank.getHandlerIO() == IO.IN && !tanks.contains(hatch)) tanks.add(hatch);
            }
            for (var list : part.getRecipeHandlers()) owners.put(list, part);
        }
        for (var lists : machine.getCapabilitiesProxy().values()) {
            for (var list : lists) ports.add(new Port(owners.get(list), list));
        }
    }

    /** Cyan is outside the four material colors. Read each real tank once for the whole server pass. */
    int nitrogen(WorkableMultiblockMachine machine) {
        long volume = 0;
        for (int i = 0; i < tanks.size(); i++) {
            var hatch = tanks.get(i);
            if (hatch.isRemoved() || hatch.getPaintingColor() != DyeColor.CYAN.getMapColor().col
                    || !hatch.isExclusiveTo(machine)) continue;
            var tank = hatch.tank;
            for (int slot = 0; slot < tank.getTanks(); slot++) {
                var fluid = tank.getFluidInTank(slot);
                if (!fluid.isEmpty() && fluid.is(IndustrialGases.HighPressureNitrogen.getFluid())) {
                    volume += fluid.getAmount();
                }
            }
        }
        return (int) Math.min(Integer.MAX_VALUE, volume);
    }

    boolean changed() {
        for (int i = 0; i < ports.size(); i++) {
            var port = ports.get(i);
            if (port.paint != port.colorNow()) return true;
        }
        return false;
    }

    void rebuild(int sharedInputs, int sharedOutputs) {
        for (var view : views) view.reset();
        // Inputs keep list order. Outputs are sorted by GT on each attempt, so also set their priority.
        for (var port : ports) {
            port.paint = port.colorNow();
            if (!port.material || port.paint == IPaintable.UNPAINTED_COLOR) continue;
            for (int i = 0; i < views.length; i++) {
                if (port.paint == color(i).getMapColor().col) views[i].addHandlerList(new LocalList(port.source, true));
            }
        }
        for (var port : ports) {
            if (port.material && port.paint != IPaintable.UNPAINTED_COLOR) continue;
            var list = new LocalList(port.source, false);
            for (int i = 0; i < views.length; i++) {
                if (port.material) {
                    if (list.getHandlerIO().support(IO.IN) && (sharedInputs & (1 << i)) == 0) continue;
                    if (list.getHandlerIO().support(IO.OUT) && (sharedOutputs & (1 << i)) == 0) continue;
                }
                views[i].addHandlerList(list);
            }
        }
    }

    IRecipeCapabilityHolder view(int slot) { return views[slot]; }
}
