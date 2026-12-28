// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.machine.CatalystHatchPartMachine;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import net.minecraft.data.recipes.RecipeOutput;

import java.util.EnumMap;

import static cc.aoii.chemistry.recipe.ChemicalProcess.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.BATCH_MODE;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_NON_PERFECT_SUBTICK;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;
import static com.gregtechceu.gtceu.common.data.models.GTMachineModels.OVERLAY_ITEM_HATCH_INPUT;

/**
 * Small GT-only alternatives to the pack's controller set. No machines or categories from this class are
 * registered with Core. A water unit or half-reaction must never run as an ordinary input/output recipe.
 */
public final class StandaloneProcessing {
    private static final GTRegistrate OWNER = GTRegistrate.create(Chemistry.ID);
    private static final EnumMap<ChemicalProcess, GTRecipeTypeEntry> TYPES = new EnumMap<>(ChemicalProcess.class);

    private static final MachineEntry<MachineDefinition> CATALYST = OWNER
            .machine("catalyst_hatch", info -> new CatalystHatchPartMachine(info, MV))
            .tier(MV).rotationState(RotationState.ALL).modelProperty(IS_FORMED, false)
            .colorOverlayTieredHullModel(OVERLAY_ITEM_HATCH_INPUT, "overlay_pipe", "overlay_pipe_in_emissive")
            .allowCoverOnFront(true).register();

    private static final MachineEntry<MultiblockMachineDefinition> PLANT = OWNER
            .multiblock("process_plant", WorkableElectricMultiblockMachine::new)
            .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
            .recipeTypes(types(EVAPORATION, DEHYDRATOR, DISSOLUTION_TREATMENT, POLYMERIZATION_REACTOR,
                    PETROCHEMICAL_PLANT, GAS_COMPRESSOR, STEAM_CRACKING, RARE_EARTH_CENTRIFUGAL,
                    ARC_GENERATOR, CHEMICAL_VAPOR_DEPOSITION))
            .recipeModifiers(OC_NON_PERFECT_SUBTICK, BATCH_MODE)
            .appearanceBlock(CASING_PTFE_INERT)
            .pattern(def -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("XXX", "XXX", "XXX")
                    .slice("XXX", "XPX", "XXX")
                    .slice("XXX", "XSX", "XXX")
                    .where('X', ports(def, blocks(CASING_PTFE_INERT.get()).setMinGlobalLimited(10)))
                    .where('P', blocks(CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                    .where('S', controller(blocks(def.getBlock())))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
                    GTCEu.id("block/multiblock/large_chemical_reactor"))
            .register();

    private static final MachineEntry<MultiblockMachineDefinition> FURNACE = OWNER
            .multiblock("heated_reactor", CoilWorkableElectricMultiblockMachine::new)
            .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
            .recipeTypes(types(REACTION_FURNACE, DIGESTION_TREATMENT, FUEL_REFINING))
            .recipeModifiers((machine, recipe) -> recipe.data.contains("ebf_temp")
                    ? GTRecipeModifiers.ebfOverclock(machine, recipe)
                    : OC_NON_PERFECT_SUBTICK.getModifier(machine, recipe), BATCH_MODE)
            .appearanceBlock(CASING_INVAR_HEATPROOF)
            .pattern(def -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("XXX", "CCC", "XXX")
                    .slice("XXX", "C#C", "XXX")
                    .slice("XSX", "CCC", "XXX")
                    .where('X', ports(def, blocks(CASING_INVAR_HEATPROOF.get()).setMinGlobalLimited(6)))
                    .where('C', heatingCoils())
                    .where('#', air())
                    .where('S', controller(blocks(def.getBlock())))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_heatproof"),
                    GTCEu.id("block/multiblock/electric_blast_furnace"))
            .register();

    private StandaloneProcessing() {}

    private static MultiPredicate ports(MultiblockMachineDefinition def, MultiPredicate casing) {
        return casing.and(autoAbilities(def.getRecipeTypes())).and(autoAbilities(true, false, false))
                .and(blocks(CATALYST.getBlock()).setMaxGlobalLimited(1));
    }

    private static GTRecipeTypeEntry[] types(ChemicalProcess... processes) {
        GTRecipeTypeEntry[] result = new GTRecipeTypeEntry[processes.length];
        for (int i = 0; i < processes.length; i++) {
            result[i] = TYPES.computeIfAbsent(processes[i],
                    p -> p.builder(OWNER).setSound(GTSoundEntries.CHEMICAL).register());
        }
        return result;
    }

    public static void register() {}

    public static void recipes(RecipeOutput output) {
        var book = new RecipeBook(output, Chemistry.ID, TYPES::get);
        book.recipe(ASSEMBLER_RECIPES, "catalyst_hatch")
                .inputItems(GTMachines.ITEM_IMPORT_BUS[MV].get()).inputItems(CASING_PTFE_INERT.get())
                .outputItems(CATALYST.get().asStack()).EUt(VA[MV]).duration(100).save(output);
        book.recipe(ASSEMBLER_RECIPES, "process_plant")
                .inputItems(GTMultiMachines.LARGE_CHEMICAL_REACTOR.get()).inputItems(GTMachines.DISTILLERY[HV].get())
                .outputItems(PLANT.get().asStack()).EUt(VA[HV]).duration(200).save(output);
        book.recipe(ASSEMBLER_RECIPES, "heated_reactor")
                .inputItems(GTMultiMachines.ELECTRIC_BLAST_FURNACE.get())
                .inputItems(GTMachines.CHEMICAL_REACTOR[HV].get())
                .outputItems(FURNACE.get().asStack()).EUt(VA[HV]).duration(200).save(output);
        RecipeBook.standalone(book);
    }
}
