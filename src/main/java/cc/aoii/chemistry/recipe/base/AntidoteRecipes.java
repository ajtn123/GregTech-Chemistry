// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.recipe.base;

import net.minecraft.data.recipes.RecipeOutput;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.*;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

final class AntidoteRecipes {

    public static void init(RecipeOutput provider) {
        aminophenol(provider);
        potassiumIodideProcess(provider);
        prussianBlueProcess(provider);
        dtpaProcess(provider);
    }

    private static void aminophenol(RecipeOutput provider) {
        special(REAGENT_PREPARATION, CHEMICAL_RECIPES, "aminophenol", 300, VA[LV])
                .feed(Phenol.getFluid(1000))
                .feed(NitrationMixture.getFluid(1000))
                .using(dust, Iron)
                .yieldFluid(AminoPhenol.getFluid(1000))
                .yieldFluid(DilutedSulfuricAcid.getFluid(1000))
                .register(provider);
    }

    private static void potassiumIodideProcess(RecipeOutput provider) {
        special(REAGENT_PREPARATION, CHEMICAL_RECIPES, "potassium_iodide", 100, VA[MV])
                .feed(dust, PotassiumHydroxide, 3)
                .feed(dust, Iodine, 1)
                .yieldItem(dust, PotassiumIodide, 1)
                .yieldFluid(Oxygen.getFluid(1000))
                .yieldFluid(Hydrogen.getFluid(1000))
                .register(provider);
    }

    private static void prussianBlueProcess(RecipeOutput provider) {
        special(REAGENT_PREPARATION, LARGE_CHEMICAL_RECIPES, "calcium_ferrocyanide", 300, VA[HV])
                .feed(HydrogenCyanide.getFluid(6000))
                .feed(Iron2Chloride.getFluid(1000))
                .feed(Water.getFluid(7000))
                .feed(dust, CalciumHydroxide, 10)
                .yieldItem(dust, CalciumFerrocyanide, 15)
                .yieldFluid(HydrochloricAcid.getFluid(2000))
                .register(provider);

        special(REAGENT_PREPARATION, LARGE_CHEMICAL_RECIPES, "potassium_ferrocyanide", 300, VA[HV])
                .feed(dust, CalciumFerrocyanide, 15)
                .feed(dust, RockSalt, 8)
                .yieldItem(dust, PotassiumFerrocyanide, 17)
                .yieldItem(dust, CalciumHydroxide, 10)
                .yieldFluid(HydrochloricAcid.getFluid(4000))
                .yieldFluid(Water.getFluid(4000))
                .register(provider);

        special(REAGENT_PREPARATION, CHEMICAL_RECIPES, "prussian_blue", 500, VA[HV])
                .feed(dust, PotassiumFerrocyanide, 51)
                .feed(Iron3Chloride.getFluid(4000))
                .yieldItem(dust, PrussianBlue, 1)
                .yieldItem(dust, RockSalt, 24)
                .register(provider);
    }

    public static void dtpaProcess(RecipeOutput provider) {
        special(REAGENT_PREPARATION, LARGE_CHEMICAL_RECIPES, "diethylenetriaminepentaacetic_acid", 100, VA[EV])
                .feed(dust, SodiumHydroxide, 15)
                .feed(DiethylenetriaminePentaacetonitrile.getFluid(1000))
                .feed(Oxygen.getFluid(15000))
                .yieldItem(dust, DiethylenetriaminepentaaceticAcid, 1)
                .yieldItem(dust, SodiumNitrite, 20)
                .register(provider);
    }
}
