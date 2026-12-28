// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.integration.extrabotany.mixin;

import cc.aoii.chemistry.material.ChemicalMaterials;
import net.minecraft.world.level.material.FlowingFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "velrondevs.extrabotany.common.block.block_entity.ManaLiquefactionBlockEntity", remap = false)
abstract class ManaLiquefactionMixin {
    @Redirect(method = {"drainTank", "fillTank"},
            at = @At(value = "FIELD", target = "Lvelrondevs/extrabotany/registry/ExtraBotanyFluids;MANA:Lnet/minecraft/world/level/material/FlowingFluid;"),
            require = 2, expect = 2, allow = 2)
    private FlowingFluid chemistry$liquefiedMana() {
        return (FlowingFluid) ChemicalMaterials.Mana.FLUIDED_MANA.getFluid();
    }
}
