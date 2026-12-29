// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.*;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.DeferredMaterialStack;
import com.gregtechceu.gtceu.api.fluids.FluidBuilder;
import com.gregtechceu.gtceu.api.fluids.FluidState;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMedicalConditions;

import java.util.List;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_MATERIAL_RECIPES;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.GENERATE_FOIL;
import static com.gregtechceu.gtceu.api.data.chemical.material.properties.HazardProperty.HazardTrigger.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

/** Apply after GT has declared the elements and before form generation and fluid registration. */
public final class ChemicalExtensions {
    private ChemicalExtensions() {}

    public static void apply(PostMaterialEvent event) {
        phases();
        forms();
        composition();
        hazards();
    }

    private static void phases() {
        for (var material : List.of(Strontium, Barium, Cadmium, RutheniumTetroxide, Actinium, Sodium, Seaborgium,
                Dubnium, Calcium, Praseodymium, Gadolinium, Terbium, Dysprosium, Holmium, Erbium, Thulium, Ytterbium,
                Scandium, Promethium, Polonium, Hafnium, EnderEye, EnderPearl, Protactinium, Neptunium, Curium,
                Berkelium, Einsteinium, Californium, Fermium, Mendelevium, Oganesson, Flerovium, Nobelium, Lawrencium,
                Hassium, Rubidium, Radium, Tellurium, Astatine, Bohrium, Thallium, Meitnerium, Roentgenium,
                Copernicium, Nihonium, Moscovium, Livermorium, Tennessine, Phosphorus, EchoShard, Boron, Sulfur)) {
            // Never replace a GT8 primary fluid or its physical properties.
            if (!material.hasProperty(FLUID)) {
                material.setProperty(FLUID, new FluidProperty(FluidStorageKeys.LIQUID, new FluidBuilder()));
            }
        }
        for (var material : List.of(Titanium, Boron, Sulfur, Calcium, Zinc, Niobium, Lead, Silver, Thorium, Xenon, Neon)) {
            var phases = material.getPropertyOrThrow(FLUID);
            var key = FluidStorageKeys.PLASMA;
            if (phases.getQueuedBuilder(key) == null && phases.getStorage().getEntry(key) == null) {
                phases.enqueueRegistration(key, new FluidBuilder().state(FluidState.PLASMA));
            }
        }
    }

    private static void forms() {
        // The nanotube electrode needs foil even without Core's titanium fine wire.
        Titanium.value().addFlags(GENERATE_FOIL);
        for (var material : List.of(Actinium, Selenium, Praseodymium, Gadolinium, Terbium, Dysprosium, Holmium,
                Erbium, Thulium, Ytterbium, Scandium, Promethium, Protactinium, Neptunium, Rubidium, Francium,
                Strontium, Zirconium, Radium, Tellurium, Rutherfordium, Thallium, Meitnerium)) {
            if (!material.hasProperty(DUST)) material.setProperty(DUST, new DustProperty());
        }
        for (var material : List.of(Carbon, Germanium, Seaborgium, Dubnium, Rhenium, Calcium, Polonium, Hafnium,
                Curium, Berkelium, Einsteinium, Californium, Fermium, Mendelevium, Oganesson, Flerovium, Nobelium,
                Lawrencium, Hassium, Technetium, Astatine, Bohrium, Roentgenium, Copernicium, Nihonium, Moscovium,
                Livermorium, Tennessine, Graphite, Lutetium)) {
            if (!material.hasProperty(INGOT)) material.setProperty(INGOT, new IngotProperty());
        }
        for (var material : List.of(Clay, Brick, RareEarth, Ash, Stone, TricalciumPhosphate, Tungstate)) {
            material.value().addFlags(GENERATE_SMALL_DUST);
        }
        for (var material : List.of(SodiumHydroxide, PotassiumDichromate, AntimonyTrioxide, Ash, DarkAsh, Bone,
                NaquadriaSulfate, InertMetalMixture, RarestMetalMixture, Meat, Obsidian, TricalciumPhosphate, Tungstate)) {
            material.value().addFlags(GENERATE_TINY_DUST);
        }
        for (var material : List.of(Carbon, Quartzite, TitaniumCarbide, Titanium, TungstenCarbide, Tantalum, Copper,
                Tungsten, Aluminium, BorosilicateGlass)) {
            material.value().addFlags(GENERATE_FIBER);
        }
        for (var material : List.of(Rhenium, Molybdenum, Tungsten, Niobium, Zirconium, Aluminium)) {
            material.value().addFlags(HAS_NANOSCALE_FORM);
        }
    }

    private static void composition() {
        Cooperite.getMaterialInfo().setComponents(List.of(part(Refining.PlatinumMetal, 3), part(Nickel, 1),
                part(Sulfur, 1), part(Refining.PalladiumMetal, 1)));
        PotassiumSulfate.getMaterialInfo().setComponents(List.of(part(Potassium, 2), part(Sulfur, 1), part(Oxygen, 4)));
        AmmoniumChloride.getMaterialInfo().setComponents(List.of(part(Nitrogen, 1), part(Hydrogen, 4), part(Chlorine, 1)));
        Monazite.value().addFlags(DISABLE_DECOMPOSITION);
        Bastnasite.value().addFlags(DISABLE_DECOMPOSITION);
        RadAway.value().addFlags(DISABLE_DECOMPOSITION);
        RutheniumTetroxide.value().addFlags(DISABLE_MATERIAL_RECIPES);
    }

    private static DeferredMaterialStack part(MaterialRegistryEntry material, int amount) {
        return new DeferredMaterialStack(material::value, amount);
    }

    private static void hazards() {
        carcinogens(ANY, 1, Americium, Naquadah, Dubnium, Praseodymium, Promethium, Protactinium,
                Neptunium, Curium, Berkelium, Einsteinium, Californium, Fermium, Mendelevium, Rubidium);
        carcinogens(ANY, 2, NaquadahEnriched, Seaborgium, Oganesson, Flerovium, Nobelium, Lawrencium,
                Hassium, Meitnerium, Roentgenium, Copernicium, Nihonium, Moscovium, Livermorium, Tennessine);
        carcinogens(ANY, 4, Polonium);
        carcinogens(INHALATION, 2, Thallium);
    }

    private static void carcinogens(HazardProperty.HazardTrigger trigger, int severity, MaterialRegistryEntry... group) {
        for (var material : group) {
            if (material.hasProperty(HAZARD)) material.removeProperty(HAZARD);
            material.setProperty(HAZARD, new HazardProperty(trigger, GTMedicalConditions.CARCINOGEN, severity, true));
        }
    }
}
