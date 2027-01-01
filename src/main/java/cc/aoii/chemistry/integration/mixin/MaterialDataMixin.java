// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.mixin;

import cc.aoii.chemistry.integration.MaterialData;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Pack.class)
abstract class MaterialDataMixin {
    @ModifyReturnValue(method = "open", at = @At("RETURN"), require = 1, expect = 1, allow = 1)
    private PackResources chemistry$materialData(PackResources pack) {
        return MaterialData.apply(pack);
    }
}
