// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.IndustrialMixtures.*;
import static cc.aoii.chemistry.material.OrganicCompounds.*;
import static cc.aoii.chemistry.material.Polymers.*;
import static cc.aoii.chemistry.material.Solutions.*;
import static cc.aoii.chemistry.material.WaterTreatment.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class VaporDeposition {
    private VaporDeposition() {}

    public static void register(RecipeBook book) {
        var CHEMICAL_VAPOR_DEPOSITION_RECIPES = book.machine(ChemicalProcess.CHEMICAL_VAPOR_DEPOSITION);
        if (CHEMICAL_VAPOR_DEPOSITION_RECIPES != null) {
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "graphene")
                    .notConsumable(TagPrefix.plate, GTMaterials.Nickel)
                    .inputItems(TagPrefix.dust, GrapheneOxide, 3)
                    .outputItems(TagPrefix.foil, GTMaterials.Graphene, 8)
                    .inputFluids(GTMaterials.Methane, 1000)
                    .outputFluids(GTMaterials.Water.getFluid(2000))
                    .EUt(7680)
                    .duration(120)
                    .save(book.output());
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "nano_cpu_wafer")
                    .inputItems(CENTRAL_PROCESSING_UNIT_WAFER)
                    .inputItems(CARBON_FIBERS, 16)
                    .inputFluids(Glowstone, 576)
                    .outputItems(NANO_CENTRAL_PROCESSING_UNIT_WAFER)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .duration(1200).EUt(VA[EV]).save(book.output());
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "qbit_cpu_wafer_quantum_eye")
                    .inputItems(NANO_CENTRAL_PROCESSING_UNIT_WAFER)
                    .inputItems(QUANTUM_EYE, 2)
                    .inputFluids(GalliumArsenide, 288)
                    .outputItems(QUBIT_CENTRAL_PROCESSING_UNIT_WAFER)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .duration(900).EUt(VA[EV]).save(book.output());
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "qbit_cpu_wafer_radon")
                    .inputItems(NANO_CENTRAL_PROCESSING_UNIT_WAFER)
                    .inputItems(dust, IndiumGalliumPhosphide)
                    .inputFluids(Radon, 50)
                    .outputItems(QUBIT_CENTRAL_PROCESSING_UNIT_WAFER)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .duration(1200).EUt(VA[EV]).save(book.output());
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "ce_ox_poly_dopamine_reinforced_polytetrafluoroethylene_foil")
                    .inputItems(TagPrefix.foil, PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer, 16)
                    .notConsumable(TagPrefix.plate, GTMaterials.Neutronium)
                    .outputItems(TagPrefix.foil, CeOxPolyDopamineReinforcedPolytetrafluoroethylene, 16)
                    .inputFluids(PolyDopamine, 1000)
                    .inputFluids(Cerium4Sulfate, 1000)
                    .inputFluids(GTMaterials.Hydrogen, 10000)
                    .outputFluids(GTMaterials.SulfurDioxide.getFluid(1000))
                    .EUt(320000)
                    .duration(1200)
                    .save(book.output());
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "nanocrack_regulated_self_humidifying_composite_material_foil")
                    .inputItems(TagPrefix.dust, SulfonatedPolyAryleneEtherSulfoneRandomCopolymer)
                    .inputItems(TagPrefix.foil, PerfluorosulfonicAcidPolytetrafluoroethyleneCopolymer, 16)
                    .outputItems(TagPrefix.foil, NanocrackRegulatedSelfHumidifyingCompositeMaterial, 16)
                    .inputFluids(NMPyrolidone, 3000)
                    .inputFluids(GTMaterials.Titanium.getFluid(FluidStorageKeys.PLASMA, 1000))
                    .inputFluids(ExtremeTemperatureWater, 1000)
                    .outputFluids(GTMaterials.Steam.getFluid(1000))
                    .EUt(320000)
                    .duration(1200)
                    .save(book.output());
        }
    }

    public interface Inputs {
        MaterialRegistryEntry extremeTemperatureInterfaceStabilizedMFPC();
        MaterialRegistryEntry highPressureStaticAdsorptionMFPC();
        MaterialRegistryEntry interfaceSupramolecularSelfAssemblyMFPC();
        MaterialRegistryEntry nanoGoldDepositedCarbonNanotubeModifiedNHSLipoicEsterQDot();
        MaterialRegistryEntry solGelQDInterfaceModifiedMFPC();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        register(book);
        var CHEMICAL_VAPOR_DEPOSITION_RECIPES = book.machine(ChemicalProcess.CHEMICAL_VAPOR_DEPOSITION);
        if (CHEMICAL_VAPOR_DEPOSITION_RECIPES != null) {
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "sol_gel_qd_interface_modified_mfpc_dust")
                    .inputItems(TagPrefix.dust, inputs.nanoGoldDepositedCarbonNanotubeModifiedNHSLipoicEsterQDot())
                    .inputItems(TagPrefix.dust, inputs.highPressureStaticAdsorptionMFPC())
                    .outputItems(TagPrefix.dust, inputs.solGelQDInterfaceModifiedMFPC())
                    .inputFluids(SilicaGelBase, 1000)
                    .cleanroom(CleanroomType.CLEANROOM)
                    .EUt(1200)
                    .duration(1200)
                    .save(book.output());
            book.recipe(CHEMICAL_VAPOR_DEPOSITION_RECIPES, "extreme_temperature_interface_stabilized_mfpc_dust")
                    .inputItems(TagPrefix.dust, inputs.interfaceSupramolecularSelfAssemblyMFPC())
                    .outputItems(TagPrefix.dust, inputs.extremeTemperatureInterfaceStabilizedMFPC())
                    .inputFluids(Hexamethyldisilazane, 1000)
                    .inputFluids(GTMaterials.Silver.getFluid(FluidStorageKeys.PLASMA, 100))
                    .inputFluids(GTMaterials.Methane, 4000)
                    .EUt(2400)
                    .duration(1200)
                    .save(book.output());
        }
    }
}
