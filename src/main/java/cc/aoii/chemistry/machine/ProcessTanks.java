// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public final class ProcessTanks {
    private ProcessTanks() {}

    public static int flotationLanes(boolean expanded) {
        return expanded ? 8 : 1;
    }

    public static ModifierFunction flotation(MetaMachine machine, RecipeModifier parallel) {
        return source -> {
            var batch = parallel.getModifier(machine, source).apply(source);
            return batch == null ? null : GTRecipeModifiers.OC_PERFECT_SUBTICK.getModifier(machine, batch).apply(batch);
        };
    }

    private static long volume(IRecipeCapabilityHolder tank, SizedFluidIngredient feed) {
        long total = 0;
        for (var input : tank.getCapabilitiesFlat(IO.IN, FluidRecipeCapability.CAP)) {
            for (var entry : input.getContents()) {
                if (entry instanceof FluidStack stack && feed.ingredient().test(stack)) total += stack.getAmount();
            }
        }
        return total;
    }

    /** Insufficient feed stops the tank. Excess reagent wastes a batch unless metering is installed. */
    public static GTRecipe dissolve(IRecipeCapabilityHolder tank, GTRecipe source, boolean metered) {
        if (metered) return source;
        var cap = FluidRecipeCapability.CAP;
        var feeds = source.getInputContents(cap);
        if (feeds.size() < 2) return null;
        var acid = cap.of(feeds.getFirst().content());
        var solvent = cap.of(feeds.get(1).content());
        long a = volume(tank, acid);
        long b = volume(tank, solvent);
        if (a < acid.amount() || b < solvent.amount()) return null;
        if (ProcessLimits.balanced(a, b, acid.amount(), solvent.amount())) return source;
        var waste = source.copy();
        waste.outputs.clear();
        return waste;
    }

    /** The lower two layers of the open vessel have clipped corners and a narrower opening above. */
    public static void vent(ServerLevel level, BlockPos center) {
        level.sendParticles(ParticleTypes.CLOUD, center.getX() + 0.5, center.getY() + 2, center.getZ() + 0.5,
                12, 0.8, 0.15, 0.8, 0.02);
        var lower = new AABB(center).expandTowards(0, 1, 0);
        var xArm = lower.inflate(2, 0, 1);
        var zArm = lower.inflate(1, 0, 2);
        var neck = new AABB(center.above(2)).inflate(1, 0, 1);
        for (var entity : level.getEntitiesOfClass(LivingEntity.class, lower.inflate(2, 0, 2).expandTowards(0, 1, 0))) {
            var bounds = entity.getBoundingBox();
            if (bounds.intersects(neck) || bounds.intersects(xArm) || bounds.intersects(zArm)) {
                entity.hurtServer(level, level.damageSources().hotFloor(), 2.0F);
            }
        }
    }
}
