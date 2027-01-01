// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris.mixin;

import cc.aoii.chemistry.integration.stellaris.StellarisMaterials;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Supplier;

@Mixin(targets = "org.exodusstudio.stellaris.common.registries.BlocksRegistry", remap = false)
abstract class BlocksRegistryMixin {
    @Redirect(method = "block(Ljava/lang/String;Lnet/minecraft/world/level/block/state/BlockBehaviour$Properties;Ljava/util/function/Function;)Ldev/architectury/registry/registries/RegistrySupplier;",
            at = @At(value = "INVOKE", target = "Ldev/architectury/registry/registries/DeferredRegister;register(Lnet/minecraft/resources/Identifier;Ljava/util/function/Supplier;)Ldev/architectury/registry/registries/RegistrySupplier;"),
            require = 1, expect = 1, allow = 1)
    private static RegistrySupplier<Block> chemistry$block(DeferredRegister<Block> register,
            Identifier id, Supplier<Block> factory) {
        Identifier target = StellarisMaterials.block(id.getPath());
        return target == null ? register.register(id, factory) : register.getRegistrar().delegate(target);
    }
}
