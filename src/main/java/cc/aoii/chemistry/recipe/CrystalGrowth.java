// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class CrystalGrowth {
    private CrystalGrowth() {}


    public interface Inputs {
        TagPrefixEntry artificialGem();
        TagPrefixEntry crystalSeed();
        MaterialRegistryEntry electronicGradeSilicon();
        Item highPuritySingleCrystalSilicon();
        MaterialRegistryEntry ultraHighPuritySilicon();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        var CRYSTALLIZATION_RECIPES = book.machine(ChemicalProcess.CRYSTALLIZATION);
        if (CRYSTALLIZATION_RECIPES != null) {
            book.recipe(CRYSTALLIZATION_RECIPES, "ruby")
                    .inputItems(inputs.crystalSeed(), GTMaterials.Ruby)
                    .inputItems(TagPrefix.dust, GTMaterials.Chromium)
                    .outputItems(inputs.artificialGem(), GTMaterials.Ruby)
                    .inputFluids(GTMaterials.Aluminium, 432)
                    .inputFluids(GTMaterials.Oxygen, 4000)
                    .EUt(120)
                    .duration(2000)
                    .blastFurnaceTemp(2400)
                    .save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "sapphire")
                    .inputItems(inputs.crystalSeed(), GTMaterials.Sapphire)
                    .inputItems(TagPrefix.dustTiny, GTMaterials.Iron)
                    .outputItems(inputs.artificialGem(), GTMaterials.Sapphire)
                    .inputFluids(GTMaterials.Aluminium, 432)
                    .inputFluids(GTMaterials.Oxygen, 4000)
                    .EUt(120)
                    .duration(2000)
                    .blastFurnaceTemp(2400)
                    .save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "emerald")
                    .inputItems(inputs.crystalSeed(), GTMaterials.Emerald)
                    .inputItems(TagPrefix.dustSmall, GTMaterials.Silicon, 6)
                    .inputItems(TagPrefix.dustSmall, GTMaterials.Beryllium, 3)
                    .outputItems(inputs.artificialGem(), GTMaterials.Emerald)
                    .inputFluids(GTMaterials.Aluminium, 72)
                    .inputFluids(GTMaterials.Oxygen, 2500)
                    .EUt(120)
                    .duration(4000)
                    .blastFurnaceTemp(3400)
                    .save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "diamond")
                    .inputItems(inputs.crystalSeed(), GTMaterials.Diamond)
                    .inputItems(TagPrefix.gemExquisite, GTMaterials.Diamond)
                    .outputItems(inputs.artificialGem(), GTMaterials.Diamond)
                    .inputFluids(GTMaterials.Carbon, 576)
                    .inputFluids(GTMaterials.Helium, 1000)
                    .EUt(480)
                    .duration(6000)
                    .blastFurnaceTemp(5200)
                    .save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "silicon_boule")
                    .inputItems(inputs.crystalSeed(), GTMaterials.Silicon)
                    .inputItems(dustSmall, GalliumArsenide)
                    .circuitMeta(1)
                    .inputFluids(inputs.electronicGradeSilicon(), 4608)
                    .outputItems(GTItems.SILICON_BOULE)
                    .blastFurnaceTemp(1784)
                    .duration(3000).EUt(VA[MV]).save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "phosphorus_boule")
                    .inputItems(inputs.crystalSeed(), GTMaterials.Silicon)
                    .inputItems(dust, Phosphorus, 8)
                    .inputItems(dustSmall, GalliumArsenide, 2)
                    .inputFluids(inputs.electronicGradeSilicon(), 9216)
                    .inputFluids(Nitrogen, 8000)
                    .outputItems(GTItems.PHOSPHORUS_BOULE)
                    .blastFurnaceTemp(2484)
                    .duration(4000).EUt(VA[HV]).save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "naquadah_boule")
                    .inputItems(inputs.crystalSeed(), inputs.electronicGradeSilicon())
                    .inputItems(ingot, Naquadah)
                    .inputItems(dust, GalliumArsenide)
                    .inputFluids(inputs.electronicGradeSilicon(), 20736)
                    .inputFluids(Argon, 8000)
                    .outputItems(GTItems.NAQUADAH_BOULE)
                    .blastFurnaceTemp(5400)
                    .duration(15000).EUt(VA[EV]).save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "neutronium_boule")
                    .inputItems(inputs.crystalSeed(), inputs.electronicGradeSilicon())
                    .inputItems(ingot, Neutronium, 4)
                    .inputItems(dust, GalliumArsenide, 2)
                    .inputFluids(inputs.ultraHighPuritySilicon(), 41472)
                    .inputFluids(Xenon, 8000)
                    .outputItems(GTItems.NEUTRONIUM_BOULE)
                    .blastFurnaceTemp(6484)
                    .duration(18000).EUt(VA[IV]).save(book.output());
            book.recipe(CRYSTALLIZATION_RECIPES, "make_high_purity_single_crystal_silicon")
                    .inputItems(inputs.crystalSeed(), inputs.ultraHighPuritySilicon())
                    .inputItems(dust, GalliumArsenide)
                    .inputFluids(inputs.ultraHighPuritySilicon(), 20736)
                    .inputFluids(Xenon, 8000)
                    .outputItems(inputs.highPuritySingleCrystalSilicon())
                    .blastFurnaceTemp(8684)
                    .duration(21000).EUt(VA[ZPM]).save(book.output());
        }
    }
}
