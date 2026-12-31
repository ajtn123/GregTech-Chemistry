// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris;

import cc.aoii.chemistry.Chemistry;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public final class StellarisIntegration {
    private StellarisIntegration() {}

    public static void register(IEventBus bus) {
        bus.addListener(StellarisIntegration::bindDataReferences);
        bus.addListener(StellarisIntegration::addResources);
        bus.addListener((PostMaterialEvent event) -> {
            // These two GT liquids normally have only a bucket. Keep the Stellaris placement behavior.
            Objects.requireNonNull(GTMaterials.Diesel.value().getFluidBuilder()).block().flow(8, 100);
            Objects.requireNonNull(GTMaterials.RocketFuel.value().getFluidBuilder()).block().flow(8, 100);
        });
    }

    private static Identifier nativeId(String path) {
        return Identifier.fromNamespaceAndPath("stellaris", path);
    }

    /**
     * The native tags, pumpjack config and four Moon Sphere loot entries are decoded by registry ID.
     * Aliases resolve that data to the GT holders without registering another fluid, block or item.
     */
    private static void bindDataReferences(RegisterEvent event) {
        var registry = event.getRegistry();
        var key = event.getRegistryKey();
        if (key.equals(Registries.FLUID)) {
            StellarisFluids.SOURCES.forEach((name, id) -> {
                registry.addAlias(nativeId(name), id);
                registry.addAlias(nativeId("flowing_" + name), id.withPrefix("flowing_"));
            });
        } else if (key.equals(Registries.ITEM)) {
            StellarisFluids.SOURCES.forEach((name, id) -> {
                if (!name.equals("oxygen")) registry.addAlias(nativeId(name + "_bucket"), id.withSuffix("_bucket"));
            });
        } else if (key.equals(Registries.BLOCK)) {
            for (String name : List.of("oil", "diesel", "fuel_block", "blue_liquid", "astrum_liquidus")) {
                registry.addAlias(nativeId(name), Objects.requireNonNull(StellarisFluids.block(name)));
            }
        }
    }

    private static void addResources(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            event.addPackFinders(Chemistry.id("stellaris"), PackType.SERVER_DATA,
                    Component.translatable("pack.gregtech_chemistry.stellaris"), PackSource.BUILT_IN, true,
                    Pack.Position.TOP);
        }
    }

    public static void removeRecipes(Consumer<Identifier> remove) {
        for (String name : List.of("electrolyze", "electrolyzer", "fuel_refining", "fuel_refinery", "pumpjack",
                "oil_finder", "space_suit_oil_finder_module_tier_1", "space_suit_oil_finder_module_tier_2",
                "space_suit_oil_finder_module_tier_3")) {
            remove.accept(nativeId(name));
        }
    }
}
