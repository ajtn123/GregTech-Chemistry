// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.machine.CrackerController;
import cc.aoii.chemistry.machine.ElectrochemicalCell;
import cc.aoii.chemistry.machine.HeatExchangeLogic;
import cc.aoii.chemistry.machine.PaidProcessLogic;
import cc.aoii.chemistry.machine.Refinery;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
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
import java.util.function.Consumer;

import static cc.aoii.chemistry.machine.ChemicalHatches.*;
import static cc.aoii.chemistry.recipe.ChemicalProcess.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.BATCH_MODE;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.OC_NON_PERFECT_SUBTICK;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ASSEMBLER_RECIPES;

/**
 * Small GT-only alternatives to the pack's controller set. No machines or categories from this class are
 * registered with Core. A water unit or half-reaction must never run as an ordinary input/output recipe.
 */
public final class StandaloneProcessing {
    private static final GTRegistrate OWNER = GTRegistrate.create(Chemistry.ID);
    private static final EnumMap<ChemicalProcess, GTRecipeTypeEntry> TYPES = new EnumMap<>(ChemicalProcess.class);

    private static final MachineEntry<MultiblockMachineDefinition> PLANT = OWNER
            .multiblock("process_plant", info -> new WorkableElectricMultiblockMachine(info, new HeatExchangeLogic()))
            .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
            .recipeTypes(types(EVAPORATION, DEHYDRATOR, DISSOLUTION_TREATMENT, POLYMERIZATION_REACTOR,
                    PETROCHEMICAL_PLANT, GAS_COMPRESSOR, DESULFURIZER, RARE_EARTH_CENTRIFUGAL,
                    ARC_GENERATOR, CHEMICAL_VAPOR_DEPOSITION, BIOCHEMICAL_REACTION, HEAT_EXCHANGER))
            .recipeModifiers(true, (machine, recipe) -> {
                if (recipe.recipeType == TYPES.get(HEAT_EXCHANGER).get()) {
                    var logic = ((WorkableElectricMultiblockMachine) machine).getRecipeLogic();
                    return source -> Refinery.exchange(source, logic.getTotalContinuousRunningTime());
                }
                return OC_NON_PERFECT_SUBTICK.getModifier(machine, recipe);
            }, (machine, recipe) -> recipe.recipeType == TYPES.get(HEAT_EXCHANGER).get()
                    ? ModifierFunction.IDENTITY : BATCH_MODE.getModifier(machine, recipe))
            .appearanceBlock(CASING_PTFE_INERT)
            .pattern(def -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("XXX", "XXX", "XXX")
                    .slice("XXX", "XPX", "XXX")
                    .slice("XXX", "XSX", "XXX")
                    .where('X', ports(def, blocks(CASING_PTFE_INERT.get()).setMinGlobalLimited(10)))
                    .where('P', blocks(CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                    .where('S', controller(def))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
                    GTCEu.id("block/multiblock/large_chemical_reactor"))
            .register();

    private static final MachineEntry<MultiblockMachineDefinition> FURNACE = OWNER
            .multiblock("heated_reactor", HeatedReactor::new)
            .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
            .recipeTypes(types(REACTION_FURNACE, DIGESTION_TREATMENT, FUEL_REFINING, STEAM_CRACKING))
            .recipeModifiers(true, (machine, recipe) -> recipe.data.contains("ebf_temp")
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
                    .where('S', controller(def))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_heatproof"),
                    GTCEu.id("block/multiblock/electric_blast_furnace"))
            .register();

    private static final MachineEntry<MultiblockMachineDefinition> CELL = OWNER
            .multiblock("electrochemical_cell", info -> new ElectrochemicalCell(info, TYPES::get))
            .rotationState(RotationState.NON_Y_AXIS).allowExtendedFacing(false)
            .regressWhenWaiting(false) // A full dynamo cannot undo the EU already released.
            .recipeTypes(types(ELECTROPLATING, FUEL_CELL_ENERGY_ABSORPTION, FUEL_CELL_ENERGY_RELEASE))
            .recipeModifier((machine, recipe) -> ModifierFunction.IDENTITY, false)
            .appearanceBlock(CASING_PTFE_INERT)
            .pattern(def -> MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                    .slice("XXX", "XMX", "XXX")
                    .slice("XXX", "XPX", "XXX")
                    .slice("XXX", "XSX", "XXX")
                    .where('X', ports(def, blocks(CASING_PTFE_INERT.get()).setMinGlobalLimited(8)))
                    .where('P', blocks(CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                    .where('M', blocks(SEMIPERMEABLE_MEMBRANE_HATCH.getBlock(),
                            ADVANCED_SEMIPERMEABLE_MEMBRANE_HATCH.getBlock()))
                    .where('S', controller(def))
                    .build())
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_inert_ptfe"),
                    GTCEu.id("block/machines/electrolyzer"))
            .register();

    private StandaloneProcessing() {}

    private static final class HeatedReactor extends CoilWorkableElectricMultiblockMachine {
        private final CrackerController cracker = new CrackerController();

        HeatedReactor(BlockEntityCreationInfo info) { super(info, new PaidProcessLogic()); }

        @Override
        public GTRecipe doModifyRecipe(GTRecipe recipe) {
            if (recipe.recipeType == TYPES.get(STEAM_CRACKING).get()) {
                recipe = cracker.prepare(recipe, getCoilType().getCoilTemperature(),
                        getRecipeLogic().getTotalContinuousRunningTime());
                if (recipe == null) return null;
            }
            return super.doModifyRecipe(recipe);
        }

        @Override
        public void afterWorking() {
            super.afterWorking();
            if (getRecipeType() == TYPES.get(STEAM_CRACKING).get()) cracker.finish(getRecipeLogic());
            else cracker.reset();
        }

        @Override
        public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
            super.recipeLogicStatusChanged(oldStatus, newStatus);
            if (oldStatus == RecipeLogic.Status.WORKING && getRecipeType() == TYPES.get(STEAM_CRACKING).get()) {
                cracker.stop(getRecipeLogic());
            }
        }

        @Override
        public void invalidateStructure(String name) {
            cracker.reset();
            super.invalidateStructure(name);
        }
    }

    private static MultiPredicate ports(MultiblockMachineDefinition def, MultiPredicate casing) {
        return casing.and(autoAbilities(def.getRecipeTypes())).and(autoAbilities(true, false, false))
                .and(abilities(CATALYST).setMaxGlobalLimited(1));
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

    public static void generatorFuels(RecipeOutput output, Consumer<RecipeOutput> nativeFuels) {
        var book = new RecipeBook(output, Chemistry.ID, TYPES::get);
        FuelOxidation.standalone(book, ElectrochemicalCell.ENERGY, nativeFuels);
    }

    public static void recipes(RecipeOutput output) {
        var book = new RecipeBook(output, Chemistry.ID, TYPES::get);
        book.recipe(ASSEMBLER_RECIPES, "catalyst_hatch")
                .inputItems(GTMachines.ITEM_IMPORT_BUS[MV].get()).inputItems(CASING_PTFE_INERT.get())
                .outputItems(CATALYST_HATCH.get().asStack()).EUt(VA[MV]).duration(100).save(output);
        book.recipe(ASSEMBLER_RECIPES, "process_plant")
                .inputItems(GTMultiMachines.LARGE_CHEMICAL_REACTOR.get()).inputItems(GTMachines.DISTILLERY[HV].get())
                .outputItems(PLANT.get().asStack()).EUt(VA[HV]).duration(200).save(output);
        book.recipe(ASSEMBLER_RECIPES, "heated_reactor")
                .inputItems(GTMultiMachines.ELECTRIC_BLAST_FURNACE.get())
                .inputItems(GTMachines.CHEMICAL_REACTOR[HV].get())
                .outputItems(FURNACE.get().asStack()).EUt(VA[HV]).duration(200).save(output);
        book.recipe(ASSEMBLER_RECIPES, "advanced_catalyst_hatch")
                .inputItems(CATALYST_HATCH.get().asStack()).inputItems(GTMachines.ITEM_IMPORT_BUS[IV].get())
                .outputItems(ADVANCED_CATALYST_HATCH.get().asStack()).EUt(VA[IV]).duration(200).save(output);
        book.recipe(ASSEMBLER_RECIPES, "semipermeable_membrane_hatch")
                .inputItems(GTMachines.ITEM_IMPORT_BUS[IV].get()).inputItems(CASING_PTFE_INERT.get())
                .outputItems(SEMIPERMEABLE_MEMBRANE_HATCH.get().asStack()).EUt(VA[IV]).duration(100).save(output);
        book.recipe(ASSEMBLER_RECIPES, "advanced_semipermeable_membrane_hatch")
                .inputItems(SEMIPERMEABLE_MEMBRANE_HATCH.get().asStack())
                .inputItems(GTMachines.ITEM_IMPORT_BUS[UV].get())
                .outputItems(ADVANCED_SEMIPERMEABLE_MEMBRANE_HATCH.get().asStack()).EUt(VA[UV]).duration(200).save(output);
        book.recipe(ASSEMBLER_RECIPES, "electrochemical_cell")
                .inputItems(GTMachines.ELECTROLYZER[IV].get()).inputItems(GTMachines.CHEMICAL_BATH[IV].get())
                .inputItems(CASING_PTFE_INERT.get())
                .outputItems(CELL.get().asStack()).EUt(VA[IV]).duration(200).save(output);
        StandaloneCatalysts.register(book);
        RecipeBook.standalone(book);
        FlowCells.register(book, ElectrochemicalCell.ENERGY, FlowCells.electrolytes());
    }
}
