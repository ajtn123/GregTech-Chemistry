// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.material.ChemicalFlags;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import static cc.aoii.chemistry.machine.ChemicalEquipment.Component.CATALYST_BASE;
import static cc.aoii.chemistry.material.IndustrialMixtures.TitaniumNanotubePrecursor;
import static cc.aoii.chemistry.material.Polymers.TitaniumDioxideNanotubes;
import static com.gregtechceu.gtceu.api.GTValues.IV;
import static com.gregtechceu.gtceu.api.GTValues.VA;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ARC_FURNACE_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;

/** Core supplies these recipes in its parts, assembler and arc furnace passes. */
final class StandaloneCatalysts {
    private StandaloneCatalysts() {}

    static void register(RecipeBook book) {
        book.recipe(ASSEMBLER_RECIPES, "catalyst_base")
                .inputItems(plateDense, Steel)
                .inputItems(bolt, Steel, 16)
                .inputItems(foil, Steel, 8)
                .inputFluids(StainlessSteel, 576)
                .outputItems(CATALYST_BASE.entry)
                .EUt(120).duration(400).save(book.output());

        // The electrode program supplies the precursor and keeps its platinum foil.
        book.recipe(ARC_FURNACE_RECIPES, "titaniumdioxide_nanotube")
                .inputItems(dust, TitaniumNanotubePrecursor)
                .inputFluids(Oxygen, 576)
                .outputItems(dust, TitaniumDioxideNanotubes)
                .EUt(VA[IV]).duration(1440).save(book.output());

        for (var material : GTRegistries.MATERIALS) {
            if (!GTCEu.MOD_ID.equals(material.getModid()) && !Chemistry.ID.equals(material.getModid())) continue;
            if (!material.hasFlag(ChemicalFlags.GENERATE_CATALYST)
                    || !material.shouldGenerateRecipesFor(ChemicalForms.CATALYST)
                    || ChemicalHelper.get(dust, material).isEmpty()) continue;
            book.recipe(ASSEMBLER_RECIPES, material.getName() + "_catalyst")
                    .inputItems(CATALYST_BASE.entry)
                    .inputItems(dust, material, 16)
                    .outputItems(ChemicalForms.CATALYST, material)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .EUt(120).duration(4 * Math.max(1, (int) material.getMass())).save(book.output());
        }
    }
}
