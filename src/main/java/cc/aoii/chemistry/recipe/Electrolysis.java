// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;

import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Electrolysis {
    private Electrolysis() {}

    public static void register(RecipeBook book) {
        book.recipe(ELECTROLYZER_RECIPES, "radium_nitrate_dust")
                .inputItems(TagPrefix.dust, RadiumNitrate, 9)
                .outputItems(TagPrefix.dust, GTMaterials.Radium)
                .outputFluids(GTMaterials.Nitrogen.getFluid(2000))
                .outputFluids(GTMaterials.Oxygen.getFluid(6000))
                .EUt(500)
                .duration(160)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "trinium_tetrafluoride_dust")
                .inputItems(TagPrefix.dust, TriniumTetrafluoride, 5)
                .inputFluids(MoltenCalciumSalts, 1000)
                .outputItems(TagPrefix.dust, GTMaterials.Trinium)
                .outputItems(TagPrefix.dust, GTMaterials.Calcium, 2)
                .outputFluids(GTMaterials.Fluorine.getFluid(6000))
                .EUt(1920)
                .duration(200)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "sodium_chlorate_dust")
                .inputItems(TagPrefix.dust, SodiumHypochlorite, 9)
                .outputItems(TagPrefix.dust, SodiumChlorate, 5)
                .outputItems(TagPrefix.dust, GTMaterials.Salt, 4)
                .EUt(120)
                .duration(210)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "actinium_nitrate_dust")
                .inputItems(TagPrefix.dust, ActiniumNitrate, 13)
                .outputItems(TagPrefix.dust, GTMaterials.Actinium)
                .outputFluids(GTMaterials.Nitrogen.getFluid(3000))
                .outputFluids(GTMaterials.Oxygen.getFluid(9000))
                .EUt(500)
                .duration(210)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "purified_xenoxene")
                .inputItems(TagPrefix.dust, XenoxeneCrystal, 4)
                .inputFluids(GTMaterials.Oil, 1000)
                .outputFluids(PurifiedXenoxene.getFluid(1000))
                .outputFluids(GTMaterials.Water.getFluid(1000))
                .EUt(30720)
                .duration(900)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "caesium_nitrate_dust")
                .inputItems(TagPrefix.dust, CaesiumNitrate, 5)
                .outputItems(TagPrefix.dust, GTMaterials.Caesium)
                .outputFluids(GTMaterials.Nitrogen.getFluid(1000))
                .outputFluids(GTMaterials.Oxygen.getFluid(3000))
                .EUt(30)
                .duration(170)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "lithium_aluminium_fluoride_dust")
                .inputItems(TagPrefix.dust, LithiumAluminiumFluoride, 6)
                .outputItems(TagPrefix.dust, AluminiumTrifluoride, 4)
                .outputItems(TagPrefix.dust, LithiumFluoride, 2)
                .EUt(120)
                .duration(250)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "trimethylamine")
                .inputFluids(Trimethylamine, 13000)
                .outputItems(TagPrefix.dust, GTMaterials.Carbon, 3)
                .outputFluids(GTMaterials.Hydrogen.getFluid(9000))
                .outputFluids(GTMaterials.Nitrogen.getFluid(1000))
                .EUt(125)
                .duration(140)
                .save(book.output());
    }

    public interface Inputs {
        Item rawAluminum();
        MaterialRegistryEntry triniumCompound();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        book.recipe(ELECTROLYZER_RECIPES, "trinium_compound_dust")
                .inputItems(TagPrefix.dust, inputs.triniumCompound(), 14)
                .outputItems(TagPrefix.dust, GTMaterials.Trinium, 3)
                .outputItems(TagPrefix.dust, GTMaterials.Actinium, 3)
                .outputItems(TagPrefix.dust, GTMaterials.Selenium, 4)
                .outputItems(TagPrefix.dust, GTMaterials.Astatine, 4)
                .EUt(31457280)
                .duration(560)
                .save(book.output());
        book.recipe(ELECTROLYZER_RECIPES, "sodium_hexafluoroaluminate")
                .inputItems(TagPrefix.dust, Alumina, 10)
                .inputFluids(SodiumHexafluoroaluminate, 1000)
                .outputItems(inputs.rawAluminum(), 4)
                .outputItems(TagPrefix.dust, SodiumFluoride, 6)
                .outputItems(TagPrefix.dust, AluminiumTrifluoride, 4)
                .outputFluids(GTMaterials.Oxygen.getFluid(6000))
                .EUt(120)
                .duration(160)
                .save(book.output());
    }
}
