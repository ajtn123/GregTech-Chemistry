// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialGases.*;
import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class PlatinumGroup {
    private PlatinumGroup() {}

    public static void register(RecipeBook book) {
        reactions(book);
        book.recipe(CHEMICAL_RECIPES, "pgs_from_chalcocite")
                .duration(110).EUt(VA[LV])
                .inputItems(crushedPurified, Chalcocite)
                .inputFluids(NitricAcid, 1000)
                .outputItems(dust, PlatinumGroupSludge, 4)
                .outputFluids(SulfuricCopperSolution.getFluid(1000))
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "pgs_from_bornite")
                .duration(110).EUt(VA[LV])
                .inputItems(crushedPurified, Bornite)
                .inputFluids(NitricAcid, 1000)
                .outputItems(dust, PlatinumGroupSludge, 4)
                .outputFluids(SulfuricCopperSolution.getFluid(1000))
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "pgs_from_tetrahedrite")
                .duration(110).EUt(VA[LV])
                .inputItems(crushedPurified, Tetrahedrite)
                .inputFluids(NitricAcid, 1000)
                .outputItems(dust, PlatinumGroupSludge, 4)
                .outputFluids(SulfuricCopperSolution.getFluid(1000))
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "pgs_from_cooperite")
                .duration(150).EUt(VA[LV])
                .inputItems(crushedPurified, Cooperite)
                .inputFluids(NitricAcid, 1000)
                .outputItems(dust, PlatinumGroupSludge, 8)
                .outputFluids(SulfuricNickelSolution.getFluid(1000))
                .save(book.output());
        book.recipe(MIXER_RECIPES, "aqua_regia")
                .duration(130).EUt(VA[LV])
                .inputFluids(NitricAcid, 1000)
                .inputFluids(HydrochloricAcid, 2000)
                .outputFluids(AquaRegia.getFluid(3000))
                .save(book.output());
        book.recipe(CENTRIFUGE_RECIPES, "pgs_separation")
                .duration(150).EUt(VA[HV])
                .inputItems(dust, PlatinumGroupSludge, 6)
                .inputFluids(AquaRegia, 1200)
                .chancedOutput(dust, PlatinumSlag, 6, 7500)
                .chancedOutput(dust, PalladiumRaw, 3, 8000)
                .chancedOutput(dust, PlatinumRaw, 2, 8000)
                .chancedOutput(dust, PlatinumSludgeResidue, 2, 8500)
                .chancedOutput(dustTiny, InertMetalMixture, 4, 9000)
                .chancedOutput(dustTiny, RarestMetalMixture, 1, 9000)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "sodium_formate")
                .inputItems(dust, SodiumHydroxide, 3)
                .inputFluids(CarbonMonoxide, 1000)
                .outputFluids(SodiumFormate.getFluid(1000))
                .duration(115).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "raw_platinum_separation")
                .inputItems(dust, PlatinumRaw, 3)
                .inputItems(dust, Calcium, 1)
                .outputItems(dust, Platinum, 1)
                .outputItems(dust, CalciumChloride, 3)
                .duration(130).EUt(VA[LV]).save(book.output());
        book.recipe(LARGE_CHEMICAL_RECIPES, "raw_palladium_separation")
                .inputItems(dust, PalladiumRaw, 5)
                .inputFluids(FormicAcid, 1000)
                .outputItems(dust, Palladium, 1)
                .outputFluids(Ammonia.getFluid(1000))
                .outputFluids(CarbonMonoxide.getFluid(1000))
                .outputFluids(Water.getFluid(1000))
                .duration(140).EUt(VA[LV]).save(book.output());
        book.recipe(CRACKING_RECIPES, "hot_ruthenium_tetroxide")
                .inputFluids(RutheniumTetroxide, 1000)
                .inputFluids(Steam, 1000)
                .circuitMeta(1)
                .outputFluids(RutheniumTetroxideHot.getFluid(1000))
                .duration(50).EUt(VA[HV]).save(book.output());
        book.recipe(DISTILLATION_RECIPES, "hot_ruthenium_tetroxide_distill")
                .inputFluids(RutheniumTetroxideHot, 3000)
                .outputItems(dust, Salt, 2)
                .outputFluids(Water.getFluid(1000))
                .outputFluids(RutheniumTetroxideLQ.getFluid(900))
                .duration(80).EUt(VA[HV]).save(book.output());
        book.recipe(FLUID_SOLIDFICATION_RECIPES, "ruthenium_tetroxide_dust")
                .inputFluids(RutheniumTetroxideLQ, 1000)
                .outputItems(dust, RutheniumTetroxide, 5)
                .duration(120).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "ruthenium_tetroxide_separation")
                .inputItems(dust, RutheniumTetroxide, 5)
                .inputFluids(HydrochloricAcid, 6000)
                .outputItems(dust, Ruthenium, 1)
                .outputFluids(Water.getFluid(2000))
                .outputFluids(Chlorine.getFluid(6000))
                .duration(100).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "rhodium_sulfate_to_solution")
                .inputFluids(Water, 1000)
                .inputFluids(RhodiumSulfateGas, 1000)
                .outputFluids(RhodiumSulfate.getFluid(1000))
                .duration(120).EUt(VA[LV]).save(book.output());
        book.recipe(MIXER_RECIPES, "rhodium_salt_solution")
                .inputItems(dust, RhodiumSalt, 4)
                .inputFluids(Water, 1000)
                .outputFluids(RhodiumSaltSolution.getFluid(1000))
                .duration(160).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "sodium_nitrate")
                .inputItems(dust, Sodium)
                .inputFluids(NitricAcid, 1000)
                .outputFluids(Hydrogen.getFluid(1000))
                .outputItems(dust, SodiumNitrate, 5)
                .duration(160).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "rhodium_nitrate")
                .inputItems(dust, SodiumNitrate, 5)
                .inputFluids(Oxygen, 2000)
                .inputFluids(NitrogenDioxide, 2000)
                .inputFluids(RhodiumSaltSolution, 1000)
                .outputItems(dust, RhodiumNitrate, 13)
                .outputItems(dust, Salt, 4)
                .duration(160).EUt(VA[LV]).save(book.output());
        book.recipe(SIFTER_RECIPES, "rhodium_filter_cake")
                .inputItems(dust, RhodiumNitrate, 13)
                .chancedOutput(dust, RhodiumFilterCake, 8000)
                .chancedOutput(dust, RhodiumFilterCake, 8000)
                .chancedOutput(dust, RhodiumFilterCake, 6000)
                .chancedOutput(dust, RhodiumFilterCake, 6000)
                .chancedOutput(dust, RhodiumFilterCake, 4000)
                .chancedOutput(dust, RhodiumFilterCake, 4000)
                .duration(150).EUt(VA[LV]).save(book.output());
        book.recipe(MIXER_RECIPES, "rhodium_filter_cake_solution")
                .inputItems(dust, RhodiumFilterCake, 6)
                .inputFluids(Water, 1000)
                .outputFluids(RhodiumFilterCakeSolution.getFluid(1000))
                .duration(140).EUt(VA[LV]).save(book.output());
        book.recipe(DISTILLERY_RECIPES, "reprecipitated_rhodium")
                .inputFluids(RhodiumFilterCakeSolution, 1000)
                .circuitMeta(1)
                .outputFluids(Water.getFluid(500))
                .outputItems(dust, ReprecipitatedRhodium, 6)
                .duration(150).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "rhodium_dust")
                .inputItems(dust, ReprecipitatedRhodium, 7)
                .inputFluids(HydrochloricAcid, 1000)
                .outputItems(dust, Rhodium, 1)
                .outputItems(dust, AmmoniumChloride, 6)
                .outputFluids(Hydrogen.getFluid(1000))
                .duration(170).EUt(VA[LV]).save(book.output());
        book.recipe(DISTILLATION_RECIPES, "acidic_osmium_solution_separation")
                .duration(180).EUt(VA[LV])
                .inputFluids(AcidicOsmiumSolution, 2000)
                .outputItems(dust, OsmiumOxideMetal, 5)
                .outputFluids(Water.getFluid(1000))
                .outputFluids(HydrochloricAcid.getFluid(1000))
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "iridium_dioxide_dissolving")
                .inputItems(dust, IridiumDioxide, 3)
                .inputFluids(HydrochloricAcid, 1000)
                .outputFluids(AcidicIridium.getFluid(1000))
                .duration(190).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "iridium_chloride")
                .inputItems(dust, AmmoniumChloride, 18)
                .inputFluids(AcidicIridium, 1000)
                .outputItems(dust, IridiumChloride, 4)
                .outputFluids(Ammonia.getFluid(3000))
                .duration(140).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_RECIPES, "osmium_tetroxide_separation")
                .duration(110).EUt(VA[MV])
                .inputItems(dust, OsmiumTetroxide, 5)
                .inputFluids(Hydrogen, 4000)
                .outputItems(dust, Osmium)
                .outputFluids(Water.getFluid(4000))
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "iridium_chloride_separation")
                .duration(100).EUt(VA[MV])
                .inputItems(dust, IridiumChloride, 4)
                .inputFluids(Hydrogen, 3000)
                .outputItems(dust, Iridium)
                .outputFluids(HydrochloricAcid.getFluid(3000))
                .save(book.output());
        var REACTION_FURNACE_RECIPES = book.machine(ChemicalProcess.REACTION_FURNACE);
        if (REACTION_FURNACE_RECIPES != null) {
            book.recipe(REACTION_FURNACE_RECIPES, "leach_residue")
                    .inputItems(dust, PlatinumSlag, 6)
                    .inputItems(dust, PotassiumPyrosulfate, 11)
                    .inputFluids(Oxygen, 1000)
                    .outputFluids(RhodiumSulfateGas.getFluid(500))
                    .outputItems(dust, LeachResidue, 5)
                    .outputItems(dust, PotassiumSulfate, 7)
                    .blastFurnaceTemp(775)
                    .duration(120).EUt(VA[MV]).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "rarest_metal_mixture")
                    .inputItems(dust, LeachResidue, 40)
                    .inputItems(dust, SodaAsh, 18)
                    .inputFluids(Oxygen, 3000)
                    .outputFluids(CarbonMonoxide.getFluid(3000))
                    .outputItems(dust, RarestMetalMixture, 20)
                    .outputItems(dust, SodiumRutheniate, 21)
                    .blastFurnaceTemp(775)
                    .duration(220).EUt(VA[MV]).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "leach_residue_one")
                    .inputItems(dust, InertMetalMixture, 6)
                    .inputItems(dust, SodiumNitrate, 10)
                    .inputFluids(SulfuricAcid, 1000)
                    .outputFluids(RhodiumSulfateGas.getFluid(600))
                    .outputItems(dust, SodiumRutheniate, 6)
                    .blastFurnaceTemp(775)
                    .duration(70).EUt(VA[MV]).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "rhodium_salt_ebf")
                    .inputItems(dust, RoughlyRhodiumMetal, 1)
                    .inputItems(dust, Salt, 2)
                    .inputFluids(Chlorine, 1000)
                    .outputItems(dust, RhodiumSalt, 3)
                    .blastFurnaceTemp(600)
                    .duration(90).EUt(VA[MV]).save(book.output());
            book.recipe(REACTION_FURNACE_RECIPES, "rarest_metal_residue")
                    .inputItems(dust, RarestMetalMixture, 7)
                    .inputFluids(HydrochloricAcid, 4000)
                    .outputItems(dust, IridiumMetalResidue, 5)
                    .outputFluids(AcidicOsmiumSolution.getFluid(1600))
                    .blastFurnaceTemp(775)
                    .duration(90).EUt(VA[MV]).save(book.output());
        }
        var DEHYDRATOR_RECIPES = book.machine(ChemicalProcess.DEHYDRATOR);
        if (DEHYDRATOR_RECIPES != null) {
            book.recipe(DEHYDRATOR_RECIPES, "crude_rhodium_metallic_powder")
                    .inputItems(dust, Zinc, 1)
                    .inputFluids(RhodiumSulfate, 1000)
                    .outputItems(dust, ZincSulfate, 6)
                    .outputItems(dust, RoughlyRhodiumMetal, 1)
                    .duration(140).EUt(VA[LV]).save(book.output());
        }
    }

    private static void reactions(RecipeBook book) {
        book.recipe(CHEMICAL_RECIPES, "ruthenium_tetroxide")
                .inputItems(dust, SodiumRutheniate, 7)
                .inputFluids(Chlorine, 2000)
                .outputFluids(RutheniumTetroxide.getFluid(3000))
                .outputItems(dust, Salt, 2)
                .duration(110).EUt(VA[LV]).save(book.output());
        book.recipe(CHEMICAL_BATH_RECIPES, "osmium_tetroxide")
                .inputItems(TagPrefix.dust, OsmiumOxideMetal, 7)
                .outputItems(TagPrefix.dust, GTMaterials.OsmiumTetroxide, 4)
                .inputFluids(GTMaterials.SulfuricAcid, 1000)
                .outputFluids(GTMaterials.DilutedSulfuricAcid.getFluid(1500))
                .EUt(30)
                .duration(140)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "platinum_raw")
                .inputItems(TagPrefix.dust, PlatinumMetal)
                .outputItems(TagPrefix.dust, GTMaterials.PlatinumRaw, 3)
                .inputFluids(GTMaterials.HydrochloricAcid, 2000)
                .inputFluids(GTMaterials.HydrogenPeroxide, 1000)
                .outputFluids(GTMaterials.Water.getFluid(2000))
                .EUt(120)
                .duration(80)
                .save(book.output());
        book.recipe(CHEMICAL_RECIPES, "palladium_raw")
                .inputItems(TagPrefix.dust, PalladiumMetal)
                .inputItems(TagPrefix.dust, GTMaterials.AmmoniumChloride, 6)
                .outputItems(TagPrefix.dust, GTMaterials.PalladiumRaw, 5)
                .inputFluids(GTMaterials.Water, 1000)
                .outputFluids(GTMaterials.DilutedHydrochloricAcid.getFluid(2000))
                .EUt(120)
                .duration(120)
                .save(book.output());
    }
}
