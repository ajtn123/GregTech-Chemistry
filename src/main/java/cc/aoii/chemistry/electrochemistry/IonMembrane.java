// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.material.Polymers;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.item.TagPrefixItem;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.ItemStack;

import java.util.IdentityHashMap;
import java.util.Map;

public record IonMembrane(Material material, int durability, double efficiency, double expertEfficiency,
                          double durationMultiplier, double euMultiplier, int fuelcellParallel, MembraneType type) {
    /** Wait for the material registry before resolving any of the holders. */
    private static final class Grades {
        private static final Map<Material, IonMembrane> BY_MATERIAL = new IdentityHashMap<>();

        static {
            add(GTMaterials.Polytetrafluoroethylene,
                    4096, 1.05, 1.01, 1.0, 1.0, 40, MembraneType.CATION);
            add(GTMaterials.Graphene,
                    4096, 1.05, 1.01, 1.2, 0.9, 50, MembraneType.ANION);
            add(Polymers.PolousPolyolefinSulfonate,
                    4096, 1.05, 1.01, 1.0, 1.0, 50, MembraneType.PROTON);
            add(Polymers.PolyvinylideneFluoride,
                    1024, 1.35, 1.25, 1.1, 1.1, 60, MembraneType.CATION);
            add(Polymers.PolyacrylicAcid,
                    1024, 1.25, 1.15, 1.0, 0.9, 50, MembraneType.PROTON);
            add(Polymers.PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer,
                    6144, 1.35, 1.25, 1.0, 1.0, 90, MembraneType.CATION);
            add(Polymers.SDBHICResin,
                    12288, 1.25, 1.15, 0.8, 0.9, 60, MembraneType.PROTON);
            add(Polymers.Polypyrrole,
                    10240, 1.25, 1.15, 0.9, 0.9, 75, MembraneType.ANION);
            add(Polymers.PolyvinylAlcohol,
                    10240, 1.35, 1.25, 1.0, 0.6, 50, MembraneType.PROTON);
            add(Polymers.SulfonatedPolyetherEtherKetone,
                    20480, 1.95, 1.75, 0.7, 0.7, 65, MembraneType.PROTON);
            add(Polymers.Polyacrylamide,
                    15760, 1.75, 1.55, 0.9, 0.8, 105, MembraneType.CATION);
            add(Polymers.NanocrackRegulatedSelfHumidifyingCompositeMaterial,
                    72000, 1.75, 1.55, 0.8, 0.6, 105, MembraneType.ANION);
            add(Polymers.CeOxPolyDopamineReinforcedPolytetrafluoroethylene,
                    102400, 2.25, 1.96, 0.6, 0.5, 105, MembraneType.PROTON);
            add(Polymers.Polysulfone,
                    6144, 1.75, 1.55, 0.5, 1.2, 105, MembraneType.CATION);
            add(Polymers.BPDCNiPPYHydrogel,
                    102400, 2.75, 2.25, 0.8, 0.8, 75, MembraneType.CATION);
            add(Polymers.PolysulfonePolyvinylpyrrolidoneBlend,
                    6144, 3.43, 2.56, 0.25, 0.5, 384, MembraneType.PROTON);
            add(Polymers.BoronOxygenFramework,
                    10240000, 0.75, 0.65, 1.3, 1.1, 50, MembraneType.ANION);
            add(Polymers.MetallochaperoneBiomaterial,
                    10240, 0.75, 0.65, 0.25, 2.4, 75, MembraneType.CATION);
            add(Polymers.Polyimide,
                    307200, 1.25, 1.15, 1.0, 1.0, 50, MembraneType.CATION);
            add(GTMaterials.Polybenzimidazole,
                    409600, 1.05, 0.95, 1.0, 1.0, 50, MembraneType.PROTON);
        }

        private static void add(MaterialRegistryEntry entry, int durability, double efficiency, double expert,
                                double duration, double energy, int parallel, MembraneType type) {
            Material material = entry.value();
            var grade = new IonMembrane(material, durability, efficiency, expert, duration, energy, parallel, type);
            if (BY_MATERIAL.put(material, grade) != null) throw new IllegalStateException("Duplicate membrane " + entry);
        }
    }

    public static IonMembrane of(Material material) {
        return Grades.BY_MATERIAL.get(material);
    }

    public static int maxDamage(Material material) {
        return of(material).durability();
    }

    public static IonMembrane of(ItemStack stack) {
        if (stack.getItem() instanceof TagPrefixItem item && item.tagPrefix == ChemicalForms.ION_MEMBRANE.value()) {
            return of(item.material);
        }
        return null;
    }
}
