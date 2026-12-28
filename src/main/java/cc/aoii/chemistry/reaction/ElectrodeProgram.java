// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.electrochemistry.CellProducts;
import cc.aoii.chemistry.electrochemistry.IonTransfer;
import cc.aoii.chemistry.electrochemistry.MembraneType;
import cc.aoii.chemistry.reaction.OperatingWindow.Cost;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import static cc.aoii.chemistry.reaction.InorganicSpecies.*;

/** A cell needs two electrodes. Neither its items nor its ionic demands can be spent in isolation. */
public record ElectrodeProgram(String path, Cost cost, IonTransfer transfer, Tool tool,
                               Map<Species, Integer> inputs, Map<Species, Integer> outputs,
                               Map<Species, Integer> losses, String exception) {
    public enum Tool { NONE, PLATINUM_PLATE, CARBON_FIBER_PLATE, GRAPHENE_FOILS, WORKPIECE, PACK_WORKPIECE }

    public ElectrodeProgram {
        Objects.requireNonNull(cost);
        Objects.requireNonNull(tool);
        if (!path.matches("[a-z0-9_./-]+") || transfer.fuel()) throw new IllegalArgumentException(path);
        if (tool == Tool.WORKPIECE || tool == Tool.PACK_WORKPIECE) {
            if (exception.isBlank() || !inputs.isEmpty() || !outputs.isEmpty() || !losses.isEmpty()) {
                throw new IllegalArgumentException("Custom workpieces require an explicit handler for " + path);
            }
        } else {
            inputs = Equation.side(inputs);
            if (!exception.isEmpty()) throw new IllegalArgumentException("Unexpected exception for " + path);
        }
        inputs = inputs.isEmpty() ? Map.of() : inputs;
        outputs = outputs.isEmpty() ? Map.of() : Equation.side(outputs);
        losses = losses.isEmpty() ? Map.of() : Equation.side(losses);
    }

    public boolean custom() {
        return tool == Tool.WORKPIECE || requiresPack();
    }

    public boolean requiresPack() {
        return tool == Tool.PACK_WORKPIECE;
    }

    /** The runtime and the closed-cell check convert the same ionic products into actual GT units. */
    public static Map<Species, Integer> byproducts(CellProducts result) {
        var streams = new LinkedHashMap<Species, Integer>();
        add(streams, WATER, result.water());
        add(streams, HYDROCHLORIC_ACID, result.acid());
        add(streams, SALT, result.salt());
        add(streams, SODIUM_HYDROXIDE, result.base());
        return streams;
    }

    private static void add(Map<Species, Integer> streams, Species species, int count) {
        if (count > 0) streams.put(species, Math.multiplyExact(species.units(), count));
    }

    /**
     * Verify the complete equation at catalog creation. Keep the actual feeds on separate banks at runtime.
     * Custom workpiece pairs still check transferred charge, counterions, membrane compatibility and wear.
     */
    public Equation complete(ElectrodeProgram other, MembraneType membrane) {
        if (custom() || other.custom()) return null;
        var ratio = transfer.pair(other.transfer, membrane);
        if (ratio == null) return null;
        var result = CellProducts.collect(transfer, other.transfer, ratio, membrane);
        if (!result.remainder().isEmpty()) throw new IllegalArgumentException("Unaccounted ions " + result.remainder());
        long a = ratio.firstMultiplier();
        long b = ratio.secondMultiplier();
        var feeds = merge(inputs, a, other.inputs, b);
        var products = merge(outputs, a, other.outputs, b);
        byproducts(result).forEach((species, amount) -> products.merge(species, amount, Math::addExact));
        return new Equation(feeds, products, merge(losses, a, other.losses, b), "");
    }

    private static Map<Species, Integer> merge(Map<Species, Integer> first, long a, Map<Species, Integer> second, long b) {
        var result = new LinkedHashMap<Species, Integer>();
        first.forEach((s, n) -> result.put(s, Math.toIntExact(Math.multiplyExact(n, a))));
        second.forEach((s, n) -> result.merge(s, Math.toIntExact(Math.multiplyExact(n, b)), Math::addExact));
        return result;
    }
}
