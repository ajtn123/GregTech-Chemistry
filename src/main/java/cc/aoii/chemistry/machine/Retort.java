// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.network.chat.Component;

import static cc.aoii.chemistry.machine.ChemicalEquipment.OWNER;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;

/** A sealed single-block solids bed. The heater and gas regulator are built into the craft. */
public final class Retort {
    private static final Rating LOW = new Rating(1350, 300);
    private static final Rating MEDIUM = new Rating(1600, 600);

    static final RegistryEntry<RecipeConditionType<?>, RecipeConditionType<RetortCondition>> CONDITION =
            OWNER.simple("retort_window", GTRegistries.Keys.RECIPE_CONDITION,
                    () -> new RecipeConditionType<>(RetortCondition::new, RetortCondition.CODEC));

    public static final GTRecipeTypeEntry RECIPES = OWNER.recipeType("retort", GTRecipeTypes.ELECTRIC)
            .setMaxIOSize(1, 1, 1, 2).setEUIO(IO.IN)
            .setSound(GTSoundEntries.FURNACE)
            .setIconSupplier(() -> Retort.MACHINES[LV].asStack())
            .register();

    public static final MachineEntry<MachineDefinition>[] MACHINES = GTMachineUtils.registerTieredMachines(
            OWNER, "retort", RetortMachine::new,
            (tier, builder) -> builder.rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(RECIPES)
                    .regressWhenWaiting(false)
                    .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT, true)
                    .ui(RetortPanel::create)
                    .workableTieredHullModel(GTCEu.id("block/machines/electric_furnace"))
                    .tooltips(GTMachineUtils.workableTiered(tier, V[tier], V[tier] * 64, RECIPES,
                            GTMachineUtils.defaultTankSizeFunction.applyAsInt(tier), true))
                    .tooltips(Component.translatable("gregtech_chemistry.retort.rating",
                            rating(tier).maxKelvin(), rating(tier).maxKpa()))
                    .register(), LV, MV);

    private Retort() {}

    static void register() {}

    static Rating rating(int tier) {
        return switch (tier) {
            case LV -> LOW;
            case MV -> MEDIUM;
            default -> throw new IllegalArgumentException("Unsupported retort tier " + tier);
        };
    }

    public static void crafting(RecipeOutput output) {
        for (int tier : new int[] { LV, MV }) {
            VanillaRecipeHelper.addShapedRecipe(output, true, Chemistry.id(VNL[tier] + "_retort"),
                    MACHINES[tier].asStack(), " P ", "EHE", "WCW",
                    'H', HULL.get(tier), 'P', PUMP.get(tier), 'E', COIL_HEATING.get(tier),
                    'C', CIRCUIT.get(tier), 'W', CABLE.get(tier));
        }
    }
}
