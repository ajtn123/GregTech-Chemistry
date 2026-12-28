// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class Brines {
    private Brines() {}
    static void register() {}

    public static final MaterialRegistryEntry EnrichedPotassiumIodideSlurry = OWNER.material("enriched_potassium_iodide_slurry", b -> b
            .fluid()
            .color(0x00ffcc)
            .components(Potassium, 1, Iodine, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry IodineContainingSlurry = OWNER.material("iodine_containing_slurry", b -> b
            .fluid()
            .color(0x666633)
            .components(Iodine, 1, RockSalt, 1)
            .iconSet(DULL)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AshLeachingSolution = OWNER.material("ash_leaching_solution", b -> b
            .fluid()
            .color(0x666699)
            .iconSet(DULL)
            .formula("?", false));

    public static final MaterialRegistryEntry AcidicBromineSolution = OWNER.material("acidic_bromine_solution", b -> b
            .liquid()
            .color(0xc49b52)
            .components(Chlorine, 1, Bromine, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry ConcentratedBromineSolution = OWNER.material("concentrated_bromine_solution", b -> b
            .liquid()
            .color(0x91481e)
            .components(Bromine, 2, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HydrogenIodide = OWNER.material("hydrogen_iodide", b -> b
            .gas()
            .color(0x8187a6)
            .components(Hydrogen, 1, Iodine, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HotBrine = OWNER.material("hot_brine", b -> b
            .liquid(320)
            .color(0xbe6026));

    public static final MaterialRegistryEntry HotChlorinatedBrominatedBrine = OWNER.material("hot_chlorinated_brominated_brine", b -> b
            .liquid(320)
            .color(0xab765d)
            .components(Brines.HotBrine, 1, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry HotDebrominatedBrine = OWNER.material("hot_debrominated_brine", b -> b
            .liquid(320)
            .color(0xab896d));

    public static final MaterialRegistryEntry HotAlkalineDebrominatedBrine = OWNER.material("hot_alkaline_debrominated_brine", b -> b
            .liquid(320)
            .color(0xbe8938)
            .components(Brines.HotDebrominatedBrine, 2, Chlorine, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry RawBrine = OWNER.material("raw_brine", b -> b
            .liquid()
            .color(0x9f6b26));

    public static final MaterialRegistryEntry DebrominatedBrine = OWNER.material("debrominated_brine", b -> b
            .liquid()
            .color(0xab8c6d));

    public static final MaterialRegistryEntry BrominatedChlorineVapor = OWNER.material("brominated_chlorine_vapor", b -> b
            .gas()
            .color(0xbb9b72)
            .components(Chlorine, 1, Bromine, 1, Steam, 1)
            .flags(DISABLE_DECOMPOSITION));

    public static final MaterialRegistryEntry AcidicBromineExhaust = OWNER.material("acidic_bromine_exhaust", b -> b
            .gas()
            .color(0x8f681e)
            .components(Steam, 3, Chlorine, 1));
}
