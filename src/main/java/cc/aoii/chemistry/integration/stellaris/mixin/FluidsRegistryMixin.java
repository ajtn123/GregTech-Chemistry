// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris.mixin;

import cc.aoii.chemistry.integration.stellaris.StellarisMaterials;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Supplier;

@Mixin(targets = "org.exodusstudio.stellaris.common.registries.FluidsRegistry", remap = false)
abstract class FluidsRegistryMixin {
    @Redirect(method = "<clinit>",
            at = @At(value = "INVOKE", target = "Ldev/architectury/registry/registries/DeferredRegister;register(Ljava/lang/String;Ljava/util/function/Supplier;)Ldev/architectury/registry/registries/RegistrySupplier;"),
            require = 14, expect = 14, allow = 14)
    private static RegistrySupplier<Fluid> chemistry$fluid(DeferredRegister<Fluid> register,
            String name, Supplier<Fluid> factory) {
        return register.getRegistrar().delegate(StellarisMaterials.fluid(name));
    }
}
