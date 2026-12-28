// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.material;

import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.DISABLE_DECOMPOSITION;

/** Transportable GT fluids. Only the separation routes can turn these slurries into solids. */
final class ProcessSlurries {
    private ProcessSlurries() {}

    static void register() {
        slurry("salt_crystal_slurry", 0xc3e6e7, "2NaCl·H₂O");
        slurry("sodium_nitrate_crystal_slurry", 0x95abda, "2NaNO₃·H₂O");
        slurry("calcium_carbonate_slurry", 0xdbd9c5, "CaCO₃·2NaCl·2H₂O");
        slurry("causticizing_slurry", 0xb2cebe, "CaCO₃·2NaOH·2H₂O");
    }

    private static void slurry(String path, int color, String formula) {
        // GT's automatic subscripts would also lower the coefficients before each component.
        OWNER.material(path, b -> b.liquid().color(color).formula(formula, false).flags(DISABLE_DECOMPOSITION));
    }
}
