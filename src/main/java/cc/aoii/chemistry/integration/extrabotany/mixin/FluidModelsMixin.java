// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.extrabotany.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "velrondevs.extrabotany.client.ExtraBotanyClient", remap = false)
abstract class FluidModelsMixin {
    @Inject(method = "registerFluidModels", at = @At("HEAD"), cancellable = true)
    private static void chemistry$useMaterialModels(CallbackInfo callback) {
        callback.cancel();
    }
}
