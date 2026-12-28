// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import cc.aoii.chemistry.electrochemistry.PairedReaction.Electrode;
import cc.aoii.chemistry.machine.SemipermeableMembraneHatch;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiPredicate;

/** Query GT's live recipe index. Candidate lists must not survive a reload or an inventory change. */
public final class ReactionSearch {
    private ReactionSearch() {}

    public static boolean matches(IRecipeCapabilityHolder bank, GTRecipe recipe) {
        return RecipeHelper.handleRecipe(bank, recipe, IO.IN, recipe.inputs, Map.of(), false, true).isSuccess();
    }

    private static List<Electrode> electrodes(GTRecipeTypeEntry type, IRecipeCapabilityHolder bank) {
        var candidates = type.value().searchRecipe(bank,
                recipe -> recipe.data.contains(HalfReaction.KEY) && matches(bank, recipe));
        // Repeated tanks can reach the same leaf. Keep distinct recipes with equal feeds exactly once.
        var result = new TreeMap<Identifier, Electrode>();
        candidates.forEachRemaining(recipe -> {
            if (recipe == null || result.containsKey(recipe.id)) return;
            recipe.data.getCompound(HalfReaction.KEY)
                    .ifPresent(tag -> result.put(recipe.id, new Electrode(recipe, HalfReaction.decode(tag))));
        });
        return List.copyOf(result.values());
    }

    public static boolean find(GTRecipeTypeEntry type, String energyKey, boolean charging,
                               IRecipeCapabilityHolder left, IRecipeCapabilityHolder right,
                               SemipermeableMembraneHatch hatch, BiPredicate<PairedReaction, IonMembrane> accept) {
        boolean shared = left == right;
        var rightOptions = electrodes(type, right);
        if (rightOptions.isEmpty()) return false;
        var leftOptions = shared ? rightOptions : electrodes(type, left);
        var available = new ArrayList<IonMembrane>();
        for (var kind : MembraneType.values()) {
            var grade = hatch.membrane(kind);
            if (grade != null) available.add(grade);
        }
        for (int i = 0; i < leftOptions.size(); i++) {
            var a = leftOptions.get(i);
            for (int j = shared ? i + 1 : 0; j < rightOptions.size(); j++) {
                var b = rightOptions.get(j);
                if (charging && a.reaction().fuel() == b.reaction().fuel()) continue;
                for (var membrane : available) {
                    if (!a.reaction().permits(b.reaction(), membrane.type())) continue;
                    var batch = PairedReaction.pair(a, b, membrane, type, energyKey, charging, shared);
                    if (batch != null && (shared || matches(left, batch.left()) && matches(right, batch.right()))
                            && accept.test(batch, membrane)) return true;
                    break; // Preserve the machine's first compatible membrane priority.
                }
            }
        }
        return false;
    }
}
