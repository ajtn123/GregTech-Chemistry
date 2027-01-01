// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris;

import cc.aoii.chemistry.integration.MaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class StellarisIntegration {
    private StellarisIntegration() {}

    public static void register(IEventBus bus) {
        var targets = new HashMap<>(StellarisMaterials.FLUIDS);
        targets.putAll(StellarisMaterials.BLOCKS);
        targets.putAll(StellarisMaterials.ITEMS);
        var excluded = new HashSet<Identifier>();
        // The native contribution to minecraft:water consists solely of the seven industrial fluids.
        excluded.add(Identifier.withDefaultNamespace("tags/fluid/water.json"));
        var structures = new HashSet<Identifier>();
        if (targets.containsKey("titanium_block")) {
            excluded.add(nativeId("loot_table/blocks/raw_titanium_block.json"));
            excluded.add(nativeId("loot_table/blocks/titanium_block.json"));
            structures.add(nativeId("structure/moon_destroyed_spaceship.nbt"));
            structures.add(nativeId("structure/moon_sphere.nbt"));
        }
        MaterialData.register("stellaris", targets, excluded, structures);
        bus.addListener((PostMaterialEvent event) -> {
            // These two GT liquids normally have only a bucket. Keep the Stellaris placement behavior.
            Objects.requireNonNull(GTMaterials.Diesel.value().getFluidBuilder()).block().flow(8, 100);
            Objects.requireNonNull(GTMaterials.RocketFuel.value().getFluidBuilder()).block().flow(8, 100);
        });
    }

    private static Identifier nativeId(String path) {
        return Identifier.fromNamespaceAndPath("stellaris", path);
    }

    public static void removeRecipes(Consumer<Identifier> remove) {
        for (String name : List.of("electrolyze", "electrolyzer", "fuel_refining", "fuel_refinery", "pumpjack",
                "oil_finder", "space_suit_oil_finder_module_tier_1", "space_suit_oil_finder_module_tier_2",
                "space_suit_oil_finder_module_tier_3")) {
            remove.accept(nativeId(name));
        }
    }
}
