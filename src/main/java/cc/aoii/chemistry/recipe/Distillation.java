// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.Brines.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.WaterTreatment.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Distillation {
    private Distillation() {}

    public static void register(RecipeBook book) {
        book.recipe(DISTILLERY_RECIPES, "kerosene")
                .inputItems(TagPrefix.dust, GTMaterials.Coke)
                .inputFluids(GTMaterials.CoalTar, 200)
                .outputItems(TagPrefix.dust, GTMaterials.DarkAsh)
                .outputFluids(Kerosene.getFluid(100))
                .EUt(120)
                .duration(30)
                .save(book.output());
        book.recipe(DISTILLERY_RECIPES, "cyclopentadiene")
                .circuitMeta(12)
                .inputFluids(GTMaterials.SeverelySteamCrackedNaphtha, 1000)
                .outputFluids(Cyclopentadiene.getFluid(150))
                .EUt(30)
                .duration(240)
                .save(book.output());
        book.recipe(DISTILLERY_RECIPES, "rp_1")
                .circuitMeta(1)
                .inputFluids(Kerosene, 50)
                .outputFluids(Rp1.getFluid(25))
                .EUt(120)
                .duration(16)
                .save(book.output());
        book.recipe(DISTILLERY_RECIPES, "fluoro_benzene")
                .inputFluids(BenzenediazoniumTetrafluoroborate, 1000)
                .outputFluids(FluoroBenzene.getFluid(1000))
                .EUt(122880)
                .duration(100)
                .save(book.output());
        book.recipe(DISTILLERY_RECIPES, "enriched_potassium_iodide_slurry")
                .inputFluids(KelpSlurry, 1000)
                .outputFluids(EnrichedPotassiumIodideSlurry.getFluid(100))
                .EUt(30)
                .duration(200)
                .save(book.output());
        book.recipe(DISTILLERY_RECIPES, "poly_aluminium_chloride")
                .outputItems(TagPrefix.dustTiny, GTMaterials.DarkAsh)
                .inputFluids(FlocculationWasteSolution, 1000)
                .outputFluids(PolyAluminiumChloride.getFluid(990))
                .EUt(120)
                .duration(400)
                .save(book.output());
    }
}
