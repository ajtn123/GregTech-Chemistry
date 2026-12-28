// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.Brines.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.RareEarths.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Centrifugation {
    private Centrifugation() {}

    public static void register(RecipeBook book) {
        book.recipe(CENTRIFUGE_RECIPES, "superheavyradox")
                .inputFluids(SuperHeavyRadox, 1000)
                .outputFluids(HeavyRadox.getFluid(2000))
                .EUt(1966080)
                .duration(200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "iodine_dust")
                .inputFluids(IodineContainingSlurry, 1000)
                .outputItems(dust, GTMaterials.Iodine)
                .outputItems(dust, GTMaterials.RockSalt, 2)
                .EUt(120)
                .duration(200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "actinium_radium_nitrate_solution")
                .notConsumable(dust, TrifluoroaceticPhosphateEster)
                .inputFluids(ActiniumRadiumNitrateSolution, 13000)
                .outputItems(dust, ActiniumNitrate, 26)
                .outputItems(dust, RadiumNitrate, 27)
                .chancedOutput(dust, GTMaterials.Francium, 4, 2500)
                .chancedOutput(dust, GTMaterials.Thorium, 2500)
                .chancedOutput(dust, GTMaterials.Protactinium, 2, 2500)
                .chancedOutput(dust, GTMaterials.Radium, 2500)
                .outputFluids(GTMaterials.Water.getFluid(13000))
                .EUt(480)
                .duration(160)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "uranium_sulfate_waste_solution")
                .inputFluids(UraniumSulfateWasteSolution, 1000)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Lead)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Barium)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Strontium)
                .outputItems(TagPrefix.dustTiny, GTMaterials.Radium)
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1000))
                .EUt(480)
                .duration(500)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "rare_earth_chlorides")
                .notConsumable(GTItems.ITEM_MAGNET_HV.asItem())
                .inputFluids(RareEarthChlorides, 2000)
                .outputFluids(LaNdOxidesSolution.getFluid(250))
                .outputFluids(SmGdOxidesSolution.getFluid(250))
                .outputFluids(TbHoOxidesSolution.getFluid(250))
                .outputFluids(ErLuOxidesSolution.getFluid(250))
                .outputFluids(GTMaterials.HydrochloricAcid.getFluid(1000))
                .EUt(480)
                .duration(200)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "heavily_fluorinated_trinium_solution")
                .inputFluids(HeavilyFluorinatedTriniumSolution, 8000)
                .outputItems(dust, TriniumTetrafluoride, 60)
                .outputFluids(GTMaterials.Fluorine.getFluid(16000))
                .outputFluids(Perfluorobenzene.getFluid(2000))
                .EUt(30720)
                .duration(350)
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "water_gas")
                .inputFluids(WaterGas, 1000)
                .outputFluids(GTMaterials.Hydrogen.getFluid(900))
                .outputFluids(GTMaterials.CarbonMonoxide.getFluid(800))
                .outputFluids(GTMaterials.CoalGas.getFluid(10))
                .EUt(7)
                .duration(380)
                .save(book.output());
    }
}
