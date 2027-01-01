// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris;

import cc.aoii.chemistry.Chemistry;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Only identifiers here. Stellaris can construct its suppliers before the GT registries are populated. */
public final class StellarisMaterials {
    public static final Map<String, Identifier> SOURCES = Map.of(
            "oil", gt("oil"), "diesel", gt("diesel"), "fuel", gt("rocket_fuel"),
            "oxygen", gt("oxygen"), "hydrogen", gt("hydrogen"),
            "blue_liquid", Chemistry.id("blue_liquid"), "astrum_liquidus", Chemistry.id("astrum_liquidus"));

    public static final Map<String, Identifier> FLUIDS;
    public static final Map<String, Identifier> ITEMS;
    public static final Map<String, Identifier> BLOCKS;

    static {
        var fluids = new HashMap<String, Identifier>();
        var items = new HashMap<String, Identifier>();
        var blocks = new HashMap<String, Identifier>();
        SOURCES.forEach((name, target) -> {
            fluids.put(name, target);
            fluids.put("flowing_" + name, target.withPrefix("flowing_"));
            if (!name.equals("oxygen")) items.put(name + "_bucket", target.withSuffix("_bucket"));
            if (!name.equals("oxygen") && !name.equals("hydrogen")) {
                blocks.put(name.equals("fuel") ? "fuel_block" : name, target);
            }
        });

        // Mineralogy supplies GT's raw titanium forms in the pack. Storage blocks also have block items.
        if (ModList.get().isLoaded("gtoceum_core")) {
            items.put("silicon", gt("silicon_ingot"));
            items.put("titanium_ingot", gt("titanium_ingot"));
            items.put("titanium_nugget", gt("titanium_nugget"));
            items.put("raw_titanium", gt("raw_titanium"));
            for (String name : List.of("titanium_block", "raw_titanium_block")) {
                blocks.put(name, gt(name));
                items.put(name, gt(name));
            }
        }
        FLUIDS = Map.copyOf(fluids);
        ITEMS = Map.copyOf(items);
        BLOCKS = Map.copyOf(blocks);
    }

    private StellarisMaterials() {}

    private static Identifier gt(String name) {
        return Identifier.fromNamespaceAndPath("gtceu", name);
    }

    public static Identifier fluid(String path) {
        var target = FLUIDS.get(path);
        if (target == null) throw new IllegalArgumentException("Unknown Stellaris fluid " + path);
        return target;
    }

    public static Identifier block(String path) {
        // Discarded gas attributes still ask for suppliers. There is no corresponding placeable block.
        return switch (path) {
            case "hydrogen_block", "oxygen_block" -> Identifier.withDefaultNamespace("air");
            default -> BLOCKS.get(path);
        };
    }
}
