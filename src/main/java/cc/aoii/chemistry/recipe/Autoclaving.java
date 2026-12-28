// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Autoclaving {
    private Autoclaving() {}

    public static void register(RecipeBook book) {
        book.recipe(AUTOCLAVE_RECIPES, "dry_graphene_gel_dust")
                .inputItems(TagPrefix.dust, GrapheneGelSuspension)
                .inputFluids(GTMaterials.Acetone, 1000)
                .outputItems(TagPrefix.dust, DryGrapheneGel)
                .EUt(480)
                .duration(260)
                .save(book.output());
    }

    public interface Inputs {
        MaterialRegistryEntry basicMFPC();
        MaterialRegistryEntry etchedCarbonNanotube();
        Item hassiumSeedCrystal();
        MaterialRegistryEntry impregnatedAlkaneFilledMFPC();
        MaterialRegistryEntry recycleBasicMFPC();
        Item sterilizedPetriDish();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(AUTOCLAVE_RECIPES, "sterilized_petri_dish")
                .inputItems(GTItems.PETRI_DISH)
                .inputFluids(AbsoluteEthanol, 100)
                .outputItems(inputs.sterilizedPetriDish())
                .cleanroom(CleanroomType.STERILE_CLEANROOM)
                .duration(25).EUt(7680).save(book.output());
        book.recipe(AUTOCLAVE_RECIPES, "hassium_seed_crystal")
                .inputItems(TagPrefix.dustTiny, GTMaterials.Hassium)
                .inputFluids(GTMaterials.Nitrogen, 10000)
                .outputItems(inputs.hassiumSeedCrystal())
                .EUt(31457280)
                .duration(200)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(AUTOCLAVE_RECIPES, "impregnated_alkane_filled_mfpc_dust")
                .inputItems(TagPrefix.dust, inputs.basicMFPC())
                .inputItems(TagPrefix.dustSmall, Cetane)
                .outputItems(TagPrefix.dust, inputs.impregnatedAlkaneFilledMFPC())
                .inputFluids(LiquidNitrogen, 2000)
                .outputFluids(GTMaterials.Nitrogen.getFluid(2000))
                .EUt(9000)
                .duration(1600)
                .save(book.output());
        book.recipe(AUTOCLAVE_RECIPES, "impregnated_alkane_filled_recycled_mfpc_dust")
                .inputItems(TagPrefix.dust, inputs.recycleBasicMFPC())
                .inputItems(TagPrefix.dustSmall, Cetane)
                .outputItems(TagPrefix.dust, inputs.impregnatedAlkaneFilledMFPC())
                .inputFluids(LiquidNitrogen, 2000)
                .outputFluids(GTMaterials.Nitrogen.getFluid(2000))
                .EUt(9000)
                .duration(160)
                .save(book.output());
        book.recipe(AUTOCLAVE_RECIPES, "etched_carbon_nanotube_dust")
                .inputItems(TagPrefix.dust, CarbonNanotubes)
                .inputItems(TagPrefix.dustTiny, GTMaterials.RockSalt)
                .outputItems(TagPrefix.dust, inputs.etchedCarbonNanotube())
                .inputFluids(SodiumHydroxideSolution, 1000)
                .EUt(1222)
                .duration(1222)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
    }
}
