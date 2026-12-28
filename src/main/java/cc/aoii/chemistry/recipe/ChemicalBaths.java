// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.level.block.Blocks;

import static cc.aoii.chemistry.material.Brines.*;
import static cc.aoii.chemistry.material.Catalysts.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Refining.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class ChemicalBaths {
    private ChemicalBaths() {}

    public static void register(RecipeBook book) {
        book.recipe(CHEMICAL_BATH_RECIPES, "naquadria_sulfate_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Sodium, 6)
                .inputFluids(AcidicNaquadriaCaesiumfluoride, 3000)
                .outputItems(TagPrefix.dust, GTMaterials.NaquadriaSulfate, 6)
                .outputItems(TagPrefix.dust, GTMaterials.TriniumSulfide, 2)
                .outputItems(TagPrefix.dust, SodiumFluoride, 8)
                .outputItems(TagPrefix.dust, SodiumSulfate, 7)
                .chancedOutput(TagPrefix.dust, GTMaterials.Caesium, 8000)
                .EUt(120)
                .duration(200)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "caesium_hydroxide_dust")
                .inputItems(TagPrefix.dust, GTMaterials.Caesium, 2)
                .inputFluids(GTMaterials.HydrogenPeroxide, 1000)
                .outputItems(TagPrefix.dust, CaesiumHydroxide, 6)
                .EUt(120)
                .duration(180)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "glucose")
                .inputItems(TagPrefix.gem, GTMaterials.Sugar, 2)
                .inputFluids(GTMaterials.Water, 1000)
                .outputItems(TagPrefix.dust, Glucose, 24)
                .EUt(480)
                .duration(300)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "end_stone")
                .inputItems(Blocks.ANDESITE.asItem())
                .inputFluids(GTMaterials.LiquidEnderAir, 1000)
                .outputItems(TagPrefix.rock, GTMaterials.Endstone)
                .EUt(480)
                .duration(800)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "leached_turpentine")
                .inputItems(Blocks.DARK_OAK_LOG.asItem(), 16)
                .inputFluids(GTMaterials.Naphtha, 1000)
                .outputFluids(LeachedTurpentine.getFluid(1000))
                .EUt(480)
                .duration(80)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "sculk_vein")
                .inputItems(Blocks.VINE.asItem())
                .inputFluids(GTMaterials.EchoShard, 10)
                .outputItems(Blocks.SCULK_VEIN.asItem())
                .EUt(120)
                .duration(200)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "netherrack")
                .inputItems(Blocks.GRANITE.asItem())
                .inputFluids(GTMaterials.LiquidNetherAir, 1000)
                .outputItems(TagPrefix.rock, GTMaterials.Netherrack)
                .EUt(120)
                .duration(800)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "black_candle")
                .inputItems(Blocks.TRIPWIRE.asItem())
                .inputFluids(GTMaterials.Oil, 100)
                .outputItems(Blocks.BLACK_CANDLE.asItem())
                .EUt(120)
                .duration(200)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "ash_leaching_solution")
                .inputItems(TagPrefix.dust, GTMaterials.Ash, 12)
                .inputFluids(GTMaterials.SulfuricAcid, 1000)
                .outputFluids(AshLeachingSolution.getFluid(1000))
                .EUt(120)
                .duration(400)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "fullerene_polymer_matrix_pulp_dust")
                .inputItems(TagPrefix.dust, PalladiumFullereneMatrix)
                .inputFluids(PCBs, 1000)
                .outputItems(TagPrefix.dust, FullerenePolymerMatrixPulp, 2)
                .EUt(8000000)
                .duration(40)
                .cleanroom(CleanroomType.CLEANROOM)
                .save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "platinum_sdb_resin_dust")
                .inputItems(TagPrefix.dust, SDBHICResin)
                .outputItems(TagPrefix.dust, PlatinumSDBResin)
                .inputFluids(ChloroplatinicAcid, 1000)
                .inputFluids(com.gregtechceu.gtceu.common.data.GTMaterials.Hydrogen.getFluid(2000))
                .outputFluids(GTMaterials.HydrochloricAcid.getFluid(6000))
                .EUt(488)
                .duration(1024)
                .save(book.output());
    }
}
