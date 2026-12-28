// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu (GregTech-Modern f013911b). See NOTICE.md.
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.error.BlockMatchingError;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

import java.util.Comparator;
import java.util.List;

import static com.gregtechceu.gtceu.api.multiblock.Predicates.blocks;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.*;

/** The same controller serves a steel batch vessel and a fully lined GT large reactor. */
public final class LargeReactorMachine extends CoilWorkableElectricMultiblockMachine implements RecipeModifier {
    private ReactorShell shell;

    public LargeReactorMachine(BlockEntityCreationInfo info) {
        super(info, new ReactorLogic());
    }

    /** Count all material variants against a single shared minimum or maximum. */
    private static MultiPredicate choices(String name, List<Block> materials) {
        var choice = Predicates.builder(name)
                .predicate(context -> materials.contains(context.state().getBlock()))
                .errorFunction(context -> new BlockMatchingError(context.pos(), materials))
                .blocks(materials).build();
        return MultiPredicate.and(List.of(choice));
    }

    public static IBlockPattern pattern(MultiblockMachineDefinition definition) {
        var wall = choices("ReactorWall", List.of(CASING_STEEL_SOLID.get(), CASING_PTFE_INERT.get()))
                .setMinGlobalLimited(10);
        var coil = choices("ReactorCoil", GTCEuAPI.HEATING_COILS.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> e.getKey().getTier()))
                .map(e -> (Block) e.getValue().get()).toList()).setExactLimit(1);
        var ports = Predicates.autoAbilities(definition.getRecipeTypes())
                .and(Predicates.autoAbilities(true, false, false));
        return MultiblockPatternBuilder.start(FRONT, UP, RIGHT)
                .slice("XXX", "XCX", "XXX")
                .slice("XCX", "CPC", "XCX")
                .slice("XXX", "XSX", "XXX")
                .where('S', Predicates.controller(definition))
                .where('X', wall.and(ports))
                .where('P', blocks(CASING_STEEL_PIPE.get(), CASING_POLYTETRAFLUOROETHYLENE_PIPE.get()))
                .where('C', coil.and(ports).and(wall))
                .build();
    }

    public ReactorShell shell() { return shell; }

    public static Component liningHint(GTRecipe recipe) {
        return Component.translatable(recipe.data.getBooleanOr("chemistry_steel", false) ?
                "gregtech_chemistry.reactor.either" : "gregtech_chemistry.reactor.ptfe");
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        if (!isFormed() || isRemote()) return;
        int steel = 0;
        boolean steelPipe = false;
        for (var block : patternStates.get(name).getCache().values()) {
            var state = block.getBlockState();
            if (state.is(CASING_STEEL_SOLID.get())) steel++;
            if (state.is(CASING_STEEL_PIPE.get())) steelPipe = true;
        }
        shell = new ReactorShell(steel, steelPipe, getCoilType().getCoilTemperature());
        ((ReactorLogic) getRecipeLogic()).formed(shell);
    }

    @Override
    public void invalidateStructure(String name) {
        var logic = (ReactorLogic) getRecipeLogic();
        shell = null;
        logic.repairing = true;
        try {
            super.invalidateStructure(name);
        } finally {
            logic.repairing = false;
        }
    }

    /** GT still applies batch mode, port modifiers and machine upgrades after this step. */
    @Override
    public ModifierFunction getModifier(MetaMachine machine, GTRecipe recipe) {
        if (shell == null || !shell.accepts(recipe.data.getBooleanOr("chemistry_steel", false))) {
            return ModifierFunction.cancel(ReactorLogic.needsLining());
        }
        if (shell.lined()) return GTRecipeModifiers.OC_PERFECT_SUBTICK.getModifier(machine, recipe);
        int capacity = ReactorShell.steelCapacity(getMaxVoltage(), recipe.getInputEUt().getTotalEU());
        if (capacity == 0) {
            return ModifierFunction.cancel(Component.translatable("gtceu.recipe_modifier.insufficient_voltage"));
        }
        int count = ParallelLogic.getParallelAmount(this, recipe, capacity);
        if (count <= 1) return ModifierFunction.IDENTITY;
        return ModifierFunction.builder()
                .modifyAllContents(ContentModifier.multiplier(count))
                .eutMultiplier(count)
                .parallels(count)
                .build();
    }
}
