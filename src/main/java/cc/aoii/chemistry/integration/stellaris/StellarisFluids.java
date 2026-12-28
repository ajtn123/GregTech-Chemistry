// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris;

import cc.aoii.chemistry.Chemistry;
import net.minecraft.resources.Identifier;

import java.util.Map;

/** Pure identifiers only. Stellaris may initialize its registries before GT registers any fluid. */
public final class StellarisFluids {
    public static final Map<String, Identifier> SOURCES = Map.of(
            "oil", gt("oil"), "diesel", gt("diesel"), "fuel", gt("rocket_fuel"),
            "oxygen", gt("oxygen"), "hydrogen", gt("hydrogen"),
            "blue_liquid", Chemistry.id("blue_liquid"), "astrum_liquidus", Chemistry.id("astrum_liquidus"));

    private StellarisFluids() {}

    private static Identifier gt(String name) {
        return Identifier.fromNamespaceAndPath("gtceu", name);
    }

    public static Identifier fluid(String path) {
        boolean flowing = path.startsWith("flowing_");
        Identifier source = SOURCES.get(flowing ? path.substring(8) : path);
        if (source == null) throw new IllegalArgumentException("Unknown Stellaris fluid " + path);
        return flowing ? source.withPrefix("flowing_") : source;
    }

    public static Identifier bucket(String path) {
        if (!path.endsWith("_bucket")) return null;
        Identifier fluid = SOURCES.get(path.substring(0, path.length() - 7));
        return fluid == null ? null : fluid.withSuffix("_bucket");
    }

    public static Identifier block(String path) {
        // Gas blocks are never placed. Their native suppliers are used only by discarded fluid attributes.
        return switch (path) {
            case "hydrogen_block", "oxygen_block" -> Identifier.withDefaultNamespace("air");
            case "fuel_block" -> SOURCES.get("fuel");
            case "oil", "diesel", "blue_liquid", "astrum_liquidus" -> SOURCES.get(path);
            default -> null;
        };
    }
}
