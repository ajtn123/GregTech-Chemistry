// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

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

    /** A fitted digester vents through the single block above its lid. */
    public static void vent(ServerLevel level, BlockPos outlet) {
        level.sendParticles(ParticleTypes.CLOUD, outlet.getX() + 0.5, outlet.getY() + 0.5, outlet.getZ() + 0.5,
                8, 0.25, 0.15, 0.25, 0.02);
        for (var entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(outlet))) {
            entity.hurtServer(level, level.damageSources().hotFloor(), 2.0F);
        }
    }
}
