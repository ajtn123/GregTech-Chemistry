// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.block;

import cc.aoii.chemistry.Chemistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** The hot and cold liquids have different damage sources and slowness strengths. */
public final class ThermalLiquidBlock extends LiquidBlock {
    private static final ResourceKey<DamageType> BLAZING = ResourceKey.create(
            Registries.DAMAGE_TYPE, Chemistry.id("blazing_pyrotheum"));
    private final boolean hot;

    public ThermalLiquidBlock(FlowingFluid fluid, Properties properties, boolean hot) {
        super(fluid, properties.mapColor(hot ? MapColor.COLOR_ORANGE : MapColor.ICE).strength(100)
                .noCollision().noLootTable().liquid().pushReaction(PushReaction.DESTROY)
                .sound(SoundType.EMPTY).replaceable());
        this.hot = hot;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity,
                                InsideBlockEffectApplier effects, boolean precise) {
        super.entityInside(state, level, pos, entity, effects, precise);
        if (!(level instanceof ServerLevel server && entity instanceof LivingEntity living)) return;
        living.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 5, hot ? 15 : 1));
        var damage = hot ? new DamageSource(server.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(BLAZING), entity) : server.damageSources().freeze();
        living.hurtServer(server, damage, hot ? 15 : 5);
    }
}
