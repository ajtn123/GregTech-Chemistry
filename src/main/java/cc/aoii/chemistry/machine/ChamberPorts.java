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
    private static final DyeColor[] COLORS = {DyeColor.BLUE, DyeColor.ORANGE, DyeColor.LIME, DyeColor.PURPLE,
            DyeColor.RED, DyeColor.YELLOW, DyeColor.GREEN, DyeColor.MAGENTA};

    DyeColor color(int slot) {
        return COLORS[layout.colorIndex(slot)];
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
        @Override public int orderedRuns(GTRecipe recipe) { return original.orderedRuns(recipe); }
        @Override public Map<RecipeCapability<?>, List<Object>> handleRecipe(IO io, GTRecipe recipe,
                Map<RecipeCapability<?>, List<Object>> contents, boolean simulate) {
            return io == IO.IN ? original.handleOrderedInput(recipe, contents, simulate)
                    : original.handleRecipe(io, recipe, contents, simulate);
        }
    }

    private static final class Port {
        final MultiblockPartMachine part;
        final RecipeHandlerList source;
        final boolean material;
        final int depth;
        final ChamberBuffer<?> buffer;
        int address = -1;
        int paint;

        Port(WorkableMultiblockMachine machine, MultiblockPartMachine part, RecipeHandlerList source, boolean complex) {
            this.part = part;
            this.source = source;
            material = source.hasCapability(ItemRecipeCapability.CAP) || source.hasCapability(FluidRecipeCapability.CAP);
            buffer = complex && material ? ChamberBuffer.from(machine, part, source) : null;
            if (complex && part != null && material) {
                var delta = part.getBlockPos().subtract(machine.getBlockPos());
                var front = machine.getFrontFacing();
                depth = Math.abs(delta.getX() * front.getStepX() + delta.getY() * front.getStepY()
                        + delta.getZ() * front.getStepZ());
            } else {
                depth = 0;
            }
        }

        int colorNow() {
            return part == null ? source.getColor() : part.getPaintingColor();
        }
    }

    private final List<Port> ports = new ArrayList<>();
    private final List<FluidHatchPartMachine> tanks = new ArrayList<>();
    private final ChamberLayout layout;
    private final View[] views;

    ChamberPorts(ChamberLayout layout) {
        this.layout = layout;
        views = new View[layout.size];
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
            for (var list : lists) ports.add(new Port(machine, owners.get(list), list, layout == ChamberLayout.COMPLEX));
        }
    }

    /** Cyan is reserved for pressure. Read each real tank once for the whole server pass. */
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

    boolean hasBuffer(int source) {
        for (int i = 0; i < ports.size(); i++) {
            var port = ports.get(i);
            if (port.address == source && port.buffer != null && port.buffer.available()) return true;
        }
        return false;
    }

    private int address(Port port, int paint) {
        for (int color = 0; color < COLORS.length; color++) {
            if (paint == COLORS[color].getMapColor().col) return layout.address(color, port.depth);
        }
        return -1;
    }

    /** Read live routing even if the controller is stopped and has not rebuilt its views yet. */
    int inputs(MultiblockPartMachine part, int sharedInputs) {
        for (var port : ports) {
            if (port.part != part || !port.material || !port.source.getHandlerIO().support(IO.IN)) continue;
            int paint = port.colorNow();
            if (paint == IPaintable.UNPAINTED_COLOR) return sharedInputs;
            int slot = address(port, paint);
            return slot < 0 ? 0 : 1 << slot;
        }
        return 0;
    }

    /** Read the current paint without rebuilding live scheduler views while a panel is open. */
    List<MultiblockPartMachine> previewInputs(int slot, int sharedInputs, int sharedOutputs, int source) {
        var result = new ArrayList<MultiblockPartMachine>();
        boolean linked = source == 0;
        for (var port : ports) {
            if (!port.material) continue;
            int paint = port.colorNow();
            if (paint == IPaintable.UNPAINTED_COLOR) {
                if (!shared(port, slot, sharedInputs, sharedOutputs)) continue;
            } else {
                int address = address(port, paint);
                if (source > 0 && address == source - 1 && port.buffer != null && port.buffer.available()) {
                    linked = true;
                    if (!result.contains(port.part)) result.add(port.part);
                }
                if (address != slot) continue;
            }
            if (!port.source.getHandlerIO().support(IO.IN)) continue;
            // Separate distinct groups and virtual supplies cannot be pooled into an exact count.
            if (port.part == null || port.part.isRemoved() || port.source.isDistinct()) return null;
            if (!result.contains(port.part)) result.add(port.part);
        }
        return linked ? List.copyOf(result) : null;
    }

    private static boolean shared(Port port, int slot, int inputs, int outputs) {
        var io = port.source.getHandlerIO();
        return (!io.support(IO.IN) || (inputs & (1 << slot)) != 0)
                && (!io.support(IO.OUT) || (outputs & (1 << slot)) != 0);
    }

    void rebuild(int sharedInputs, int sharedOutputs, int[] sources) {
        for (var view : views) view.reset();
        // Prefer an explicit intermediate feed over dedicated inputs and shared stock.
        for (var port : ports) {
            port.paint = port.colorNow();
            port.address = -1;
            if (!port.material || port.paint == IPaintable.UNPAINTED_COLOR) continue;
            port.address = address(port, port.paint);
            if (port.address < 0 || port.buffer == null) continue;
            for (int slot = 0; slot < views.length; slot++) {
                if (sources[slot] == port.address + 1 && layout.acceptsSource(slot, sources[slot])) {
                    views[slot].addHandlerList(RecipeHandlerList.of(IO.IN, port.buffer));
                }
            }
        }
        // GT sorts outputs by priority, so keep the dedicated-first policy there as well.
        for (var port : ports) {
            if (port.address >= 0) views[port.address].addHandlerList(new LocalList(port.source, true));
        }
        for (var port : ports) {
            if (port.material && port.paint != IPaintable.UNPAINTED_COLOR) continue;
            var list = new LocalList(port.source, false);
            for (int i = 0; i < views.length; i++) {
                if (port.material && !shared(port, i, sharedInputs, sharedOutputs)) continue;
                views[i].addHandlerList(list);
            }
        }
    }

    IRecipeCapabilityHolder view(int slot) { return views[slot]; }
}
