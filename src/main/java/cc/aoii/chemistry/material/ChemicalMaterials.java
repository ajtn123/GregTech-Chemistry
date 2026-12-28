// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.block.ThermalLiquidBlock;
import com.gregtechceu.gtceu.api.fluids.FluidBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

public final class ChemicalMaterials {
    static final GTRegistrate OWNER = GTRegistrate.create(Chemistry.ID);

    public static final MaterialRegistryEntry GELID_CRYOTHEUM = liquid("gelid_cryotheum", 0x70e7ff,
            thermal(false).temperature(1).typeProperties(p -> p.temperature(0)
                    .canExtinguish(true).supportsBoating(true).canHydrate(true)));
    public static final MaterialRegistryEntry BLAZING_PYROTHEUM = liquid("blazing_pyrotheum", 0xff8b14,
            thermal(true).temperature(28000).luminosity(15));
    public static final MaterialRegistryEntry NUTRIENT_DISTILLATION = liquid("nutrient_distillation", 0x80633f,
            industrial("nutrient_distillation").density(1500).viscosity(3000));
    public static final MaterialRegistryEntry HOOTCH = liquid("hootch", 0xc39752,
            industrial("hootch").density(900));
    public static final MaterialRegistryEntry FIRE_WATER = liquid("fire_water", 0xe86112,
            industrial("fire_water").density(900).temperature(2000));
    public static final MaterialRegistryEntry CLOUD_SEED = liquid("cloud_seed", 0xb7e3ed,
            industrial("cloud_seed").density(500).viscosity(800));
    public static final MaterialRegistryEntry CLOUD_SEED_CONCENTRATED = liquid("cloud_seed_concentrated", 0x7896cb,
            industrial("cloud_seed_concentrated").density(1000).viscosity(1200));
    public static final MaterialRegistryEntry CRYO_FUEL = liquid("cryo_fuel", 0x93e9ff,
            coolant("cryo_fuel").temperature(90).density(800).viscosity(500));

    private ChemicalMaterials() {}

    public static void register() {
        ChemicalFlags.register();
        Atmospheres.register();
        Brines.register();
        Catalysts.register();
        Electrolytes.register();
        IndustrialGases.register();
        IndustrialMixtures.register();
        InorganicCompounds.register();
        OrganicCompounds.register();
        Polymers.register();
        RareEarths.register();
        Refining.register();
        Solutions.register();
        WaterTreatment.register();
        if (loaded("stellaris")) {
            lunar("blue_liquid", 0x386dff);
            lunar("astrum_liquidus", 0xbc73fc);
        }
        if (loaded("extrabotany")) {
            // The liquefier exchanges 1 mB for 1,000 mana. Industrial liquid mana has a different value.
            Mana.init();
        }
    }

    public static final class Mana {
        public static final MaterialRegistryEntry FLUIDED_MANA = liquid("fluided_mana", 0x33c9ff,
                textured("extrabotany", "block/fluid/fluidedmana_still", "block/fluid/fluidedmana_flow")
                        .block().luminosity(12).temperature(100).viscosity(1200));

        private Mana() {}
        private static void init() {}
    }

    private static MaterialRegistryEntry liquid(String name, int color, FluidBuilder fluid) {
        return OWNER.material(name, builder -> builder.liquid(fluid).color(color).flags(DISABLE_DECOMPOSITION));
    }

    private static void lunar(String name, int color) {
        String path = "block/fluids/" + name;
        liquid(name, color, textured("stellaris", path + "_still", path + "_flow").block().flow(8, 100));
    }

    private static FluidBuilder thermal(boolean hot) {
        return coolant(hot ? "blazing_pyrotheum" : "gelid_cryotheum")
                .block((fluid, props) -> new ThermalLiquidBlock(fluid, props, hot))
                .flow(3, 100).typeProperties(p -> p.fallDistanceModifier(0).motionScale(0.014));
    }

    // Core supplies its licensed artwork separately. Standalone installations use GT material sprites.
    private static FluidBuilder coolant(String name) {
        String path = "block/fluid/" + name;
        return textured("gtoceum_core", path, path + "_flow").block().flow(5, 100);
    }

    private static FluidBuilder industrial(String name) {
        String path = "block/fluid/fluid_" + name;
        return textured("gtoceum_core", path + "_still", path + "_flowing").block().flow(5, 100);
    }

    private static FluidBuilder textured(String mod, String still, String flowing) {
        var fluid = new FluidBuilder();
        if (loaded(mod)) {
            fluid.sprites(Identifier.fromNamespaceAndPath(mod, still),
                    Identifier.fromNamespaceAndPath(mod, flowing)).disableColor();
        }
        return fluid;
    }

    private static boolean loaded(String mod) {
        return ModList.get().isLoaded(mod);
    }
}
