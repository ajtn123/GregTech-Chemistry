// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlag;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import net.minecraft.core.Holder;

/** Shared flags must be singletons because GT compares them by identity. */
public final class ChemicalFlags {
    public static final Holder<MaterialIconSet> LIMPID =
            ChemicalMaterials.OWNER.materialIconSet("limpid", MaterialIconSet.DULL);

    public static final MaterialFlag GENERATE_CATALYST = flag("generate_catalyst");
    public static final MaterialFlag GENERATE_ION_MEMBRANE = flag("generate_ion_membrane");
    public static final MaterialFlag GENERATE_TINY_DUST = flag("generate_tiny_dust");
    public static final MaterialFlag GENERATE_SMALL_DUST = flag("generate_small_dust");
    public static final MaterialFlag GENERATE_FIBER = flag("generate_carbon_fiber");
    public static final MaterialFlag HAS_NANOSCALE_FORM = flag("has_nanoscale_form");
    public static final MaterialFlag FLUID_TIER_EXCLUSIVE = flag("expert_exclusive");

    private ChemicalFlags() {}
    static void register() {}

    private static MaterialFlag flag(String id) {
        return new MaterialFlag.Builder(id).build();
    }
}
