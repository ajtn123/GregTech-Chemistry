// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris.mixin;

import cc.aoii.chemistry.integration.stellaris.StellarisMaterials;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "org.exodusstudio.stellaris.common.config.CommonConfig$OilConfig", remap = false)
abstract class OilConfigMixin {
    // Set the native default at construction. A configured custom fluid is still read normally.
    @Redirect(method = "<init>", at = @At(value = "INVOKE",
            target = "Lorg/exodusstudio/stellaris/common/utils/IdentifierUtils;id(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;"),
            require = 1, expect = 1, allow = 1)
    private Identifier chemistry$oil(String name) {
        return StellarisMaterials.fluid(name);
    }
}
