// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.stellaris.mixin;

import cc.aoii.chemistry.integration.stellaris.StellarisMaterials;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Supplier;

@Mixin(targets = "org.exodusstudio.stellaris.common.registries.ItemsRegistry", remap = false)
abstract class ItemsRegistryMixin {
    @Redirect(method = {
            "item(Ljava/lang/String;Lnet/minecraft/world/item/Item$Properties;)Ldev/architectury/registry/registries/RegistrySupplier;",
            "item(Ljava/lang/String;Lnet/minecraft/world/item/Item$Properties;Ljava/util/function/Function;)Ldev/architectury/registry/registries/RegistrySupplier;"},
            at = @At(value = "INVOKE", target = "Ldev/architectury/registry/registries/DeferredRegister;register(Lnet/minecraft/resources/Identifier;Ljava/util/function/Supplier;)Ldev/architectury/registry/registries/RegistrySupplier;"),
            require = 2, expect = 2, allow = 2)
    private static RegistrySupplier<Item> chemistry$item(DeferredRegister<Item> register,
            Identifier id, Supplier<Item> factory) {
        Identifier target = StellarisMaterials.ITEMS.get(id.getPath());
        return target == null ? register.register(id, factory) : register.getRegistrar().delegate(target);
    }
}
