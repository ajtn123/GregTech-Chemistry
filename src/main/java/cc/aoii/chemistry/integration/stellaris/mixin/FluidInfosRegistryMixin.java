// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris.mixin;

import cc.aoii.chemistry.integration.stellaris.StellarisMaterials;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "org.exodusstudio.stellaris.client.registry.FluidInfosRegistry", remap = false)
abstract class FluidInfosRegistryMixin {
    // Keep Stellaris GUI overlays, but use the material name in tank text and tooltips.
    @Inject(method = "getFluidComponent", at = @At("HEAD"), cancellable = true)
    private static void chemistry$displayName(Fluid fluid, CallbackInfoReturnable<Component> result) {
        if (fluid instanceof FlowingFluid flowing &&
                StellarisMaterials.SOURCES.containsValue(BuiltInRegistries.FLUID.getKey(flowing.getSource()))) {
            result.setReturnValue(fluid.getFluidType().getDescription());
        }
    }
}
