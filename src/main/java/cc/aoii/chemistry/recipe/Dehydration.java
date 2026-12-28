// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.world.item.Item;

import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.InorganicCompounds.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.RareEarths.*;
import static cc.aoii.chemistry.material.Refining.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Dehydration {
    private Dehydration() {}

    public static void register(RecipeBook book) {
        var DEHYDRATOR_RECIPES = book.machine(ChemicalProcess.DEHYDRATOR);
        if (DEHYDRATOR_RECIPES != null) {
            book.recipe(DEHYDRATOR_RECIPES, "sodiumhydroxidesolution")
                    .outputItems(TagPrefix.dust, GTMaterials.SodiumHydroxide, 3)
                    .inputFluids(SodiumHydroxideSolution, 1000)
                    .EUt(30)
                    .duration(140)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "er_lu_oxides_solution")
                    .inputFluids(ErLuOxidesSolution, 4000)
                    .chancedOutput(TagPrefix.dust, ErbiumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, ThuliumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, YtterbiumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, LutetiumOxide, 5, 4300)
                    .EUt(480)
                    .duration(220)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "tb_ho_oxides_solution")
                    .inputFluids(TbHoOxidesSolution, 4000)
                    .chancedOutput(TagPrefix.dust, YttriumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, TerbiumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, DysprosiumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, HolmiumOxide, 5, 4300)
                    .EUt(480)
                    .duration(220)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "silica_gel_dust")
                    .inputFluids(SilicaGelBase, 1000)
                    .outputItems(TagPrefix.dust, SilicaGel, 3)
                    .outputItems(TagPrefix.dust, GTMaterials.Salt, 2)
                    .EUt(480)
                    .duration(130)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "boron_trioxide_dust")
                    .inputFluids(BoricAcid, 2000)
                    .outputItems(TagPrefix.dust, BoronTrioxide, 5)
                    .EUt(480)
                    .duration(400)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "residual_triniite_solution")
                    .inputFluids(ResidualTriniiteSolution, 2000)
                    .outputItems(TagPrefix.dust, GTMaterials.Salt)
                    .outputItems(TagPrefix.dust, SodiumNitrate, 20)
                    .chancedOutput(TagPrefix.dust, GTMaterials.Naquadria, 2, 4800)
                    .chancedOutput(TagPrefix.dust, GTMaterials.NaquadahEnriched, 5200)
                    .EUt(7680)
                    .duration(190)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "monomethylhydrazine")
                    .inputItems(TagPrefix.dust, GTMaterials.Carbon)
                    .inputFluids(Hydrazine, 1000)
                    .inputFluids(GTMaterials.Hydrogen, 2000)
                    .outputFluids(Monomethylhydrazine.getFluid(1000))
                    .EUt(240)
                    .duration(240)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "la_nd_oxides_solution")
                    .inputFluids(LaNdOxidesSolution, 4000)
                    .chancedOutput(TagPrefix.dust, LanthanumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, CeriumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, PraseodymiumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, NeodymiumOxide, 5, 4300)
                    .EUt(480)
                    .duration(220)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "zeolite_sieving_pellets_dust")
                    .inputItems(TagPrefix.dust, WetZeoliteSievingPellets)
                    .outputItems(TagPrefix.dust, ZeoliteSievingPellets)
                    .EUt(120)
                    .duration(50)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "polyimide")
                    .inputFluids(Paa, 144)
                    .outputFluids(Polyimide.getFluid(144))
                    .EUt(30)
                    .duration(270)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "germanium_dioxide_dust")
                    .inputFluids(GermaniumTetrachlorideSolution, 1000)
                    .inputFluids(GTMaterials.Hydrogen, 4000)
                    .outputItems(TagPrefix.dust, GermaniumDioxide, 3)
                    .outputFluids(GTMaterials.HydrochloricAcid.getFluid(4000))
                    .EUt(30)
                    .duration(800)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "tungsten_trioxide_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.TungsticAcid, 7)
                    .outputItems(TagPrefix.dust, TungstenTrioxide, 4)
                    .EUt(120)
                    .duration(150)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "stearic_acid")
                    .inputFluids(DeglyceratedSoap, 1000)
                    .outputItems(TagPrefix.dust, GTMaterials.Salt)
                    .outputFluids(StearicAcid.getFluid(800))
                    .EUt(2000)
                    .duration(160)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "sm_gd_oxides_solution")
                    .inputFluids(SmGdOxidesSolution, 4000)
                    .chancedOutput(TagPrefix.dust, ScandiumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, SamariumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, EuropiumOxide, 5, 4300)
                    .chancedOutput(TagPrefix.dust, GadoliniumOxide, 5, 4300)
                    .EUt(480)
                    .duration(220)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "salt_dust")
                    .inputFluids(GTMaterials.SaltWater, 1000)
                    .outputItems(TagPrefix.dust, GTMaterials.Salt, 2)
                    .EUt(30)
                    .duration(160)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "phthalic_anhydride_dust")
                    .inputFluids(GTMaterials.PhthalicAcid, 1000)
                    .outputItems(TagPrefix.dust, PhthalicAnhydride, 15)
                    .EUt(480)
                    .duration(400)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "diethyl_ether")
                    .circuitMeta(1)
                    .notConsumableFluid(GTMaterials.SulfuricAcid.getFluid(1000))
                    .inputFluids(GTMaterials.Ethanol, 2000)
                    .outputFluids(DiethylEther.getFluid(1000))
                    .EUt(750)
                    .duration(120)
                    .save(book.output());
        }
    }

    public interface Inputs {
        MaterialRegistryEntry calciumOxideCeramic();
        Item grapheneIronPlate();
        MaterialRegistryEntry hydroxyapatiteCeramic();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        var DEHYDRATOR_RECIPES = book.machine(ChemicalProcess.DEHYDRATOR);
        if (DEHYDRATOR_RECIPES != null) {
            book.recipe(DEHYDRATOR_RECIPES, "graphene_iron_plate")
                    .notConsumable(TagPrefix.rodLong, GTMaterials.YttriumBariumCuprate)
                    .inputItems(TagPrefix.dust, GTMaterials.Sodium, 3)
                    .inputFluids(GlucoseIronSolution, 1000)
                    .outputItems(inputs.grapheneIronPlate())
                    .outputItems(TagPrefix.gem, GTMaterials.Salt, 6)
                    .EUt(120)
                    .duration(40)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "hydroxyapatite_ceramic_dust")
                    .inputItems(TagPrefix.dust, UndriedHydroxyapatite)
                    .outputItems(TagPrefix.dust, inputs.hydroxyapatiteCeramic())
                    .outputFluids(GTMaterials.Water.getFluid(1000))
                    .EUt(120)
                    .duration(10)
                    .save(book.output());
            book.recipe(DEHYDRATOR_RECIPES, "calcium_oxide_ceramic_dust")
                    .inputItems(TagPrefix.dust, GTMaterials.Quicklime, 2)
                    .outputItems(TagPrefix.dust, inputs.calciumOxideCeramic())
                    .EUt(1920)
                    .duration(200)
                    .save(book.output());
        }
    }
}
