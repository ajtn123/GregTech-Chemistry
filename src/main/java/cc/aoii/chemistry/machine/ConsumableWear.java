// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import net.minecraft.world.item.ItemStack;

final class ConsumableWear {
    private ConsumableWear() {}

    static ItemStack apply(ItemStack tool, int cost) {
        if (tool.isEmpty() || !tool.isDamageableItem()) return tool;
        int remaining = tool.getMaxDamage() - tool.getDamageValue();
        if (cost >= remaining) return ItemStack.EMPTY;
        ItemStack result = tool.copy();
        result.setDamageValue(result.getDamageValue() + cost);
        return result;
    }
}
