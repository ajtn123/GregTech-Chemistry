// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.extrabotany.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "velrondevs.extrabotany.ExtraBotany", remap = false)
abstract class ExtraBotanyMixin {
    // These four callbacks exclusively register the mana type, two fluids, block and bucket.
    @Inject(method = {"lambda$registryInit$0", "lambda$registryInit$1", "lambda$registryInit$2", "lambda$registryInit$3"},
            at = @At("HEAD"), cancellable = true, require = 4, expect = 4, allow = 4)
    private static void chemistry$omitManaRegistrations(CallbackInfo callback) {
        callback.cancel();
    }
}
