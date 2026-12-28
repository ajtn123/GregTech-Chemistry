// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris.mixin;

import cc.aoii.chemistry.Chemistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "org.exodusstudio.stellaris.common.registries.FeaturesRegistry", remap = false)
abstract class FeaturesRegistryMixin {
    // The crater supplier in 2.0.12 casts its block to ArchitecturyLiquidBlock.
    @Inject(method = "lambda$static$3()Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("HEAD"), cancellable = true)
    private static void chemistry$lunarLiquid(CallbackInfoReturnable<BlockState> result) {
        result.setReturnValue(BuiltInRegistries.BLOCK.getOptional(Chemistry.id("blue_liquid"))
                .orElseThrow().defaultBlockState());
    }
}
