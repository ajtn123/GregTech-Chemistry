// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Cracking {
    private Cracking() {}

    public static void register(RecipeBook book) {
        book.recipe(CRACKING_RECIPES, "radon_cracked_enriched_aquadah")
                .circuitMeta(1)
                .inputFluids(GTMaterials.EnrichedNaquadahSolution, 1000)
                .inputFluids(GTMaterials.Radon, 1000)
                .outputFluids(RadonCrackedEnrichedAquadah.getFluid(1000))
                .EUt(1966080)
                .duration(160)
                .save(book.output());
        book.recipe(CRACKING_RECIPES, "steam_cracked_turpentine")
                .circuitMeta(1)
                .inputFluids(LeachedTurpentine, 1000)
                .inputFluids(GTMaterials.Steam, 1000)
                .outputFluids(SteamCrackedTurpentine.getFluid(1000))
                .EUt(480)
                .duration(200)
                .save(book.output());
        book.recipe(CRACKING_RECIPES, "crackedradox")
                .circuitMeta(1)
                .inputFluids(SuperLightRadox, 100)
                .inputFluids(GTMaterials.Silver.getFluid(FluidStorageKeys.PLASMA, 10))
                .outputFluids(CrackedRadox.getFluid(100))
                .EUt(491520)
                .duration(300)
                .save(book.output());
        book.recipe(CRACKING_RECIPES, "lightradox")
                .circuitMeta(1)
                .inputFluids(HeavyRadox, 100)
                .inputFluids(GTMaterials.Silver.getFluid(FluidStorageKeys.PLASMA, 10))
                .outputFluids(LightRadox.getFluid(20))
                .EUt(491520)
                .duration(200)
                .save(book.output());
        book.recipe(CRACKING_RECIPES, "superlightradox")
                .circuitMeta(1)
                .inputFluids(LightRadox, 100)
                .inputFluids(GTMaterials.Silver.getFluid(FluidStorageKeys.PLASMA, 10))
                .outputFluids(SuperLightRadox.getFluid(50))
                .EUt(491520)
                .duration(300)
                .save(book.output());
        book.recipe(CRACKING_RECIPES, "fluorine_cracked_aquadah")
                .circuitMeta(1)
                .inputFluids(NaquadahSolution, 1000)
                .inputFluids(GTMaterials.Fluorine, 1000)
                .outputFluids(FluorineCrackedAquadah.getFluid(1000))
                .EUt(491520)
                .duration(120)
                .save(book.output());
    }
}
