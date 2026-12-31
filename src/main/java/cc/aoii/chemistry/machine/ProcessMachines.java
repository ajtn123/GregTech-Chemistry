// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.common.mui.GTSingleblockMachinePanels;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;

import static cc.aoii.chemistry.machine.ChemicalEquipment.OWNER;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;
import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

/** Single-block equipment is shared by Chemistry alone and the full pack. */
public final class ProcessMachines {
    static final RegistryEntry<RecipeConditionType<?>, RecipeConditionType<VesselCondition>> CONDITION =
            OWNER.simple("vessel_window", GTRegistries.Keys.RECIPE_CONDITION,
                    () -> new RecipeConditionType<>(VesselCondition::new, VesselCondition.CODEC));
    static final RegistryEntry<RecipeConditionType<?>, RecipeConditionType<ThermalTower.Baths>> THERMAL_BATHS =
            OWNER.simple("thermal_baths", GTRegistries.Keys.RECIPE_CONDITION,
                    () -> new RecipeConditionType<ThermalTower.Baths>(ThermalTower.Baths::new,
                            RecipeCondition.simpleCodec(ThermalTower.Baths::new)));

    public static final GTRecipeTypeEntry RETORT = OWNER.recipeType("retort", GTRecipeTypes.ELECTRIC)
            .setMaxIOSize(1, 1, 1, 2).setEUIO(IO.IN)
            .setSound(GTSoundEntries.FURNACE)
            .setIconSupplier(() -> ProcessMachines.RETORTS[LV].asStack())
            .register();
    public static final GTRecipeTypeEntry EVAPORATOR = OWNER.recipeType("evaporator", GTRecipeTypes.ELECTRIC)
            .setMaxIOSize(0, 1, 1, 2).setEUIO(IO.IN)
            .setSound(GTSoundEntries.BOILER)
            .setIconSupplier(() -> ProcessMachines.EVAPORATORS[LV].asStack())
            .register();
    public static final GTRecipeTypeEntry FILTER_PRESS = OWNER.recipeType("filter_press", GTRecipeTypes.ELECTRIC)
            .setMaxIOSize(0, 1, 1, 1).setEUIO(IO.IN)
            .setSound(GTSoundEntries.COMPRESSOR)
            .setIconSupplier(() -> ProcessMachines.FILTER_PRESSES[LV].asStack())
            .register();
    public static final GTRecipeTypeEntry COMPACT_GAS_COMPRESSOR =
            OWNER.recipeType("compact_gas_compressor", GTRecipeTypes.ELECTRIC)
                    .setMaxIOSize(0, 0, 1, 1).setEUIO(IO.IN)
                    .setSound(GTSoundEntries.COMPRESSOR)
                    .setIconSupplier(() -> ProcessMachines.COMPACT_GAS_COMPRESSORS[LV].asStack())
                    .register();

    public static final MachineEntry<MachineDefinition>[] RETORTS = machines(
            "retort", Equipment.RETORT, RETORT, "electric_furnace", LV, MV);
    public static final MachineEntry<MachineDefinition>[] EVAPORATORS = machines(
            "evaporator", Equipment.EVAPORATOR, EVAPORATOR, "distillery", LV, MV, HV);
    public static final MachineEntry<MachineDefinition>[] FILTER_PRESSES = machines(
            "filter_press", Equipment.FILTER_PRESS, FILTER_PRESS, "extractor", LV, MV);
    public static final MachineEntry<MachineDefinition>[] COMPACT_GAS_COMPRESSORS = machines(
            "compact_gas_compressor", Equipment.COMPACT_GAS_COMPRESSOR, COMPACT_GAS_COMPRESSOR, "compressor", LV, MV, HV);

    private ProcessMachines() {}

    static void register() {}

    private static MachineEntry<MachineDefinition>[] machines(String name, Equipment equipment,
                                                              GTRecipeTypeEntry recipes, String front, int... tiers) {
        return GTMachineUtils.registerTieredMachines(OWNER, name,
                (info, tier) -> equipment.controlled() ? new VesselMachine(info, tier, equipment)
                        : new SimpleTieredMachine(info, tier),
                (tier, builder) -> {
                    builder.rotationState(RotationState.NON_Y_AXIS).recipeType(recipes)
                            .regressWhenWaiting(false)
                            .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT, true)
                            .workableTieredHullModel(GTCEu.id("block/machines/" + front))
                            .tooltips(Component.translatable("gregtech_chemistry.machine." + name))
                            .tooltips(GTMachineUtils.workableTiered(tier, V[tier], V[tier] * 64, recipes,
                                    GTMachineUtils.defaultTankSizeFunction.applyAsInt(tier), true));
                    if (equipment.controlled()) {
                        var rating = rating(equipment, tier);
                        builder.ui(VesselPanel::create)
                                .tooltips(Component.translatable("gregtech_chemistry.vessel.rating",
                                        formatNumbers(rating.maxKelvin()), formatNumbers(rating.minKpa()),
                                                formatNumbers(rating.maxKpa())));
                    } else {
                        builder.ui(GTSingleblockMachinePanels.GENERAL_MACHINE);
                    }
                    return builder.register();
                }, tiers);
    }

    static Rating rating(Equipment machine, int tier) {
        return machine.controls().tiers().get(tier - LV);
    }

    public static void crafting(RecipeOutput output) {
        for (int tier : new int[] { LV, MV }) {
            VanillaRecipeHelper.addShapedRecipe(output, true, Chemistry.id(VNL[tier] + "_retort"),
                    RETORTS[tier].asStack(), " P ", "EHE", "WCW",
                    'H', HULL.get(tier), 'P', PUMP.get(tier), 'E', COIL_HEATING.get(tier),
                    'C', CIRCUIT.get(tier), 'W', CABLE.get(tier));
            VanillaRecipeHelper.addShapedRecipe(output, true, Chemistry.id(VNL[tier] + "_filter_press"),
                    FILTER_PRESSES[tier].asStack(), " P ", "MHM", "WCW",
                    'H', HULL.get(tier), 'P', PISTON.get(tier), 'M', Blocks.IRON_BARS,
                    'C', CIRCUIT.get(tier), 'W', CABLE.get(tier));
        }
        for (int tier : new int[] { LV, MV, HV }) {
            VanillaRecipeHelper.addShapedRecipe(output, true, Chemistry.id(VNL[tier] + "_compact_gas_compressor"),
                    COMPACT_GAS_COMPRESSORS[tier].asStack(), " P ", "THR", "WCW",
                    'H', HULL.get(tier), 'P', PISTON.get(tier), 'T', PIPE_NORMAL.get(tier),
                    'R', GTItems.FLUID_REGULATORS[tier].asStack(), 'C', CIRCUIT.get(tier), 'W', CABLE.get(tier));
            VanillaRecipeHelper.addShapedRecipe(output, true, Chemistry.id(VNL[tier] + "_evaporator"),
                    EVAPORATORS[tier].asStack(), "GPG", "EHT", "WCW",
                    'H', HULL.get(tier), 'P', PUMP.get(tier), 'G', GLASS.get(tier),
                    'E', COIL_HEATING.get(tier), 'T', PIPE_NORMAL.get(tier),
                    'C', CIRCUIT.get(tier), 'W', CABLE.get(tier));
        }
    }
}
