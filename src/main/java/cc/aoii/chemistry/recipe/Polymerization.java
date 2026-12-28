// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Polymerization {
    private Polymerization() {}

    public static void register(RecipeBook book) {
        var POLYMERIZATION_REACTOR_RECIPES = book.machine(ChemicalProcess.POLYMERIZATION_REACTOR);
        if (POLYMERIZATION_REACTOR_RECIPES != null) {
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "epoxy_from_bisphenol_a")
                    .inputItems(dust, SodiumHydroxide, 3)
                    .inputFluids(Epichlorohydrin, 1000)
                    .inputFluids(BisphenolA, 1000)
                    .outputFluids(Epoxy.getFluid(1000))
                    .outputFluids(SaltWater.getFluid(1000))
                    .duration(200).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "make_p507_2")
                    .inputItems(dust, Sodium, 2)
                    .inputFluids(EthylHexanol, 2000)
                    .inputFluids(PhosphoricAcid, 2000)
                    .inputFluids(Ethanol, 2000)
                    .outputFluids(P507.getFluid(1000))
                    .duration(1200)
                    .EUt(1920)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "pre_zylon_dust")
                    .inputItems(TagPrefix.dust, Terephthalaldehyde, 16)
                    .inputFluids(Dinitrodipropanyloxybenzene, 1000)
                    .outputItems(TagPrefix.dust, PreZylon)
                    .outputFluids(GTMaterials.Oxygen.getFluid(6000))
                    .EUt(7864320)
                    .duration(50)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyetheretherketone")
                    .inputItems(TagPrefix.dust, Difluorobenzophenone, 24)
                    .inputItems(TagPrefix.dust, GTMaterials.SodaAsh, 6)
                    .inputFluids(Hydroquinone, 1000)
                    .outputItems(TagPrefix.dust, SodiumFluoride, 4)
                    .outputFluids(Polyetheretherketone.getFluid(2592))
                    .outputFluids(GTMaterials.CarbonDioxide.getFluid(1000))
                    .EUt(122880)
                    .duration(250)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyurethaneresin")
                    .inputItems(TagPrefix.dust, Pentaerythritol)
                    .inputItems(TagPrefix.dust, DiphenylmethaneDiisocyanate, 5)
                    .inputFluids(EthyleneGlycol, 4000)
                    .inputFluids(SiliconOil, 1000)
                    .outputFluids(PolyurethaneResin.getFluid(1000))
                    .EUt(7680)
                    .duration(600)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyurethane")
                    .inputFluids(GTMaterials.Oxygen, 1000)
                    .inputFluids(EthyleneGlycol, 4000)
                    .inputFluids(TolueneDiisocyanate, 1000)
                    .outputFluids(Polyurethane.getFluid(1000))
                    .outputFluids(GTMaterials.Water.getFluid(7000))
                    .EUt(480)
                    .duration(110)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "paa")
                    .inputItems(TagPrefix.dust, PyromelliticDianhydride, 18)
                    .inputFluids(Oxydianiline, 1000)
                    .outputFluids(Paa.getFluid(1000))
                    .EUt(122880)
                    .duration(400)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyphenylene_sulfide_from_oxygen")
                    .inputItems(dust, SodiumSulfide, 3)
                    .inputFluids(Dichlorobenzene, 1000)
                    .inputFluids(Oxygen, 8000)
                    .outputItems(dust, Salt, 4)
                    .outputFluids(PolyphenyleneSulfide.getFluid(1500))
                    .duration(240).EUt(360).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polybenzimidazole")
                    .EUt(VA[IV]).duration(100)
                    .inputFluids(Diaminobenzidine, 1000)
                    .inputFluids(DiphenylIsophtalate, 1000)
                    .outputFluids(Phenol.getFluid(1000))
                    .outputFluids(Polybenzimidazole.getFluid(1008))
                    .cleanroom(CleanroomType.CLEANROOM)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polycaprolactam")
                    .EUt(VA[MV]).duration(450)
                    .inputItems(dust, Caprolactam, 1)
                    .inputFluids(Nitrogen, 1000)
                    .outputItems(ingot, Polycaprolactam, 1)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyvinyl_butyral")
                    .inputFluids(Butyraldehyde, 250)
                    .inputFluids(PolyvinylAcetate.getFluid(L))
                    .outputFluids(PolyvinylButyral.getFluid(L))
                    .duration(400).EUt(VA[HV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "raw_rubber_from_oxygen")
                    .circuitMeta(1)
                    .inputFluids(Oxygen, 4000)
                    .inputFluids(Isoprene, 288)
                    .outputItems(dust, RawRubber, 9)
                    .duration(320).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "raw_rubber_from_tetrachloride_oxygen")
                    .circuitMeta(2)
                    .inputFluids(Oxygen, 7500)
                    .inputFluids(Isoprene, 1080)
                    .inputFluids(TitaniumTetrachloride, 50)
                    .outputItems(dust, RawRubber, 45)
                    .duration(480).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "raw_sbr_from_oxygen")
                    .circuitMeta(3)
                    .inputFluids(Butadiene, 3000)
                    .inputFluids(Styrene, 1000)
                    .inputFluids(Oxygen, 15000)
                    .outputItems(dust, RawStyreneButadieneRubber, 41)
                    .duration(480).EUt(240).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "pva_from_oxygen")
                    .circuitMeta(1)
                    .inputFluids(Oxygen, 1000)
                    .inputFluids(VinylAcetate.getFluid(L))
                    .outputFluids(PolyvinylAcetate.getFluid(216))
                    .duration(160).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "pva_from_tetrachloride_oxygen")
                    .circuitMeta(2)
                    .inputFluids(Oxygen, 7500)
                    .inputFluids(VinylAcetate, 2160)
                    .inputFluids(TitaniumTetrachloride, 100)
                    .outputFluids(PolyvinylAcetate.getFluid(4320))
                    .duration(800).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyethylene_from_oxygen")
                    .circuitMeta(1)
                    .inputFluids(Oxygen, 1000)
                    .inputFluids(Ethylene.getFluid(L))
                    .outputFluids(Polyethylene.getFluid(216))
                    .duration(160).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyethylene_from_tetrachloride_oxygen")
                    .circuitMeta(2)
                    .inputFluids(Oxygen, 7500)
                    .inputFluids(Ethylene, 2160)
                    .inputFluids(TitaniumTetrachloride, 100)
                    .outputFluids(Polyethylene.getFluid(4320))
                    .duration(800).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyvinyl_chloride_from_oxygen")
                    .circuitMeta(1)
                    .inputFluids(Oxygen, 1000)
                    .inputFluids(VinylChloride.getFluid(L))
                    .outputFluids(PolyvinylChloride.getFluid(216))
                    .duration(160).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyvinyl_chloride_from_tetrachloride_oxygen")
                    .circuitMeta(2)
                    .inputFluids(Oxygen, 7500)
                    .inputFluids(VinylChloride, 2160)
                    .inputFluids(TitaniumTetrachloride, 100)
                    .outputFluids(PolyvinylChloride.getFluid(4320))
                    .duration(800).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "ptfe_from_oxygen")
                    .circuitMeta(1)
                    .inputFluids(Oxygen, 1000)
                    .inputFluids(Tetrafluoroethylene.getFluid(L))
                    .outputFluids(Polytetrafluoroethylene.getFluid(216))
                    .duration(160).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "ptfe_from_tetrachloride_oxygen")
                    .circuitMeta(2)
                    .inputFluids(Oxygen, 7500)
                    .inputFluids(Tetrafluoroethylene, 2160)
                    .inputFluids(TitaniumTetrachloride, 100)
                    .outputFluids(Polytetrafluoroethylene.getFluid(4320))
                    .duration(800).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "styrene_from_oxygen")
                    .circuitMeta(1)
                    .inputFluids(Oxygen, 1000)
                    .inputFluids(Styrene.getFluid(L))
                    .outputFluids(Polystyrene.getFluid(216))
                    .duration(160).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polystyrene_from_tetrachloride_oxygen")
                    .circuitMeta(2)
                    .inputFluids(Oxygen, 7500)
                    .inputFluids(Styrene, 2160)
                    .inputFluids(TitaniumTetrachloride, 100)
                    .outputFluids(Polystyrene.getFluid(4320))
                    .duration(800).EUt(VA[LV]).save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "abs")
                    .inputFluids(Acrylonitrile, 1000)
                    .inputFluids(GTMaterials.Butadiene, 1000)
                    .inputFluids(GTMaterials.Styrene, 2000)
                    .outputFluids(Abs.getFluid(4000))
                    .EUt(480)
                    .duration(420)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polyvinylpyrrolidone")
                    .inputItems(TagPrefix.dust, GTMaterials.Sodium, 2)
                    .inputFluids(GammaButyrolactone, 1000)
                    .inputFluids(Acetaldehyde, 1000)
                    .inputFluids(GTMaterials.Ammonia, 1000)
                    .outputFluids(Polyvinylpyrrolidone.getFluid(3000))
                    .EUt(19200)
                    .duration(1220)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "polous_polyolefin_sulfonate_dust")
                    .inputItems(TagPrefix.dust, SodiumHydride)
                    .outputItems(TagPrefix.dust, PolousPolyolefinSulfonate, 8)
                    .inputFluids(SodiumAllylsulfonate, 10000)
                    .inputFluids(GTMaterials.Acetone, 1000)
                    .EUt(8000)
                    .duration(1200)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "poly_dopamine")
                    .inputItems(TagPrefix.dust, BenzoylPeroxide)
                    .inputItems(TagPrefix.dust, BromoSuccinamide)
                    .inputFluids(Dopamine, 8000)
                    .outputFluids(PolyDopamine.getFluid(6000))
                    .EUt(1200)
                    .duration(1200)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "dye_carrier_resin")
                    .inputFluids(EmulsifiedDyeCarrierResin, 5000)
                    .inputFluids(GTMaterials.Helium, 1000)
                    .outputFluids(DyeCarrierResin.getFluid(5000))
                    .EUt(510)
                    .duration(150)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "poly_vinyl_bpy_rhenium_carbonyl_hexafluorophosphate_dust")
                    .inputItems(TagPrefix.dust, RheniumPentacarbonylChloride, 14)
                    .inputItems(TagPrefix.dust, BisCyclopentadienylHafniumOxide)
                    .outputItems(TagPrefix.dust, PolyVinylBpyRheniumCarbonylHexafluorophosphate, 16)
                    .inputFluids(Vinyl2Bipyridine, 2000)
                    .inputFluids(HexafluorophosphoricAcid, 2000)
                    .outputFluids(GTMaterials.CarbonMonoxide.getFluid(7000))
                    .EUt(13330)
                    .duration(2500)
                    .save(book.output());
            book.recipe(POLYMERIZATION_REACTOR_RECIPES, "sdbhic_resin_dust")
                    .outputItems(TagPrefix.dust, SDBHICResin, 39)
                    .inputFluids(DivinylbenzeneMixture, 144)
                    .inputFluids(GTMaterials.Styrene, 5472)
                    .inputFluids(GTMaterials.TitaniumTetrachloride, 100)
                    .circuitMeta(8)
                    .EUt(496)
                    .duration(5120)
                    .save(book.output());
        }
    }
}
