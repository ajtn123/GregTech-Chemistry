// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import cc.aoii.chemistry.machine.SemipermeableMembraneHatch;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.recipe.ActionResult;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** One controller per bath, workstation or cell. Candidate reactions exist only during synchronous setup. */
public final class ReactionController {
    private final Bank positive = new Bank();
    private final Bank negative = new Bank();
    private SemipermeableMembraneHatch membraneHatch;
    private IonMembrane membrane;
    private PairedReaction pair;
    private boolean shared;
    private int available;

    public void detach() {
        positive.reset();
        negative.reset();
        membraneHatch = null;
        clearCandidate();
    }

    public SemipermeableMembraneHatch hatch() {
        return membraneHatch;
    }

    public void attach(MultiblockControllerMachine controller) {
        detach();
        if (!controller.isFormed() || controller.isRemote()) return;
        var axis = RelativeDirection.LEFT.getRelativeFacing(controller.getFrontFacing(),
                controller.getUpwardsFacing(), controller.isFlipped());
        for (var part : controller.getParts()) {
            if (part instanceof SemipermeableMembraneHatch hatch) {
                membraneHatch = hatch;
                continue;
            }
            var delta = part.getBlockPos().subtract(controller.getBlockPos());
            int side = delta.getX() * axis.getStepX() + delta.getY() * axis.getStepY() + delta.getZ() * axis.getStepZ();
            if (side == 0) continue;
            Bank target = side > 0 ? positive : negative;
            for (var handlers : part.getRecipeHandlers()) {
                if (handlers.getHandlerIO() == IO.IN) target.addHandlerList(handlers);
            }
        }
    }

    public boolean search(GTRecipeTypeEntry type, String energyKey, boolean charging,
                          IRecipeCapabilityHolder sharedStorage, SemipermeableMembraneHatch hatch,
                          Predicate<GTRecipe> start) {
        if (hatch == null) return false;
        boolean combined = sharedStorage != null;
        return ReactionSearch.find(type, energyKey, charging, combined ? sharedStorage : positive,
                combined ? sharedStorage : negative, hatch, (candidate, grade) -> {
                    pair = candidate;
                    membrane = grade;
                    shared = combined;
                    try {
                        available = countCharges(hatch);
                        return available > 0 && start.test(candidate.combined());
                    } finally {
                        clearCandidate();
                    }
                });
    }

    private void clearCandidate() {
        pair = null;
        membrane = null;
        shared = false;
        available = 0;
    }

    public long parallelLimit(SemipermeableMembraneHatch hatch, long maximum) {
        if (membrane == null || hatch == null) return maximum;
        return Math.min(maximum, available);
    }

    /** One snapshot for this synchronous attempt. GT counts shared feeds and outlet space itself. */
    private int countCharges(SemipermeableMembraneHatch hatch) {
        int cap = Math.min(pair.stackLimit(), hatch.parallelLimit(hatch.remaining(membrane)));
        if (cap <= 1 || shared) return cap;
        var excluded = List.<RecipeCapability<?>>of(EURecipeCapability.CAP);
        int left = ParallelLogic.getMaxByInput(positive, pair.left(), cap, excluded);
        return left < 2 ? left : ParallelLogic.getMaxByInput(negative, pair.right(), left, excluded);
    }

    /** Each later modifier multiplies a job which may already contain parallel or subtick charges. */
    public int isolatedRuns(GTRecipe recipe) {
        if (pair == null || !pair.combined().equals(recipe)) return -1;
        int runs = checkedRuns(recipe);
        return runs == 0 ? 0 : available / runs;
    }

    private static int checkedRuns(GTRecipe recipe) {
        if (recipe.parallels < 1 || recipe.subtickParallels < 1 || recipe.batchParallels < 1 ||
                (long) recipe.parallels * recipe.subtickParallels > Integer.MAX_VALUE / recipe.batchParallels) return 0;
        return recipe.getTotalRuns();
    }

    /** Preflight both banks. A failed start must not spend membrane durability. */
    public ActionResult consume(GTRecipe recipe, SemipermeableMembraneHatch hatch,
                                Map<RecipeCapability<?>, Object2IntMap<?>> chances,
                                Supplier<ActionResult> consumeCombined) {
        int runs = checkedRuns(recipe);
        if (hatch == null || membrane == null || pair == null || runs < 1 || runs > available ||
                hatch.remaining(membrane) < hatch.wear(runs)) return ActionResult.FAIL_NO_REASON;
        ActionResult result;
        if (shared) {
            result = consumeCombined.get();
        } else {
            var a = scale(pair.left(), runs);
            var b = scale(pair.right(), runs);
            if (!ReactionSearch.matches(positive, a) || !ReactionSearch.matches(negative, b)) {
                return ActionResult.FAIL_NO_REASON;
            }
            result = RecipeHelper.handleRecipeIO(positive, a, IO.IN, chances);
            if (result.isSuccess()) result = RecipeHelper.handleRecipeIO(negative, b, IO.IN, chances);
        }
        if (result.isSuccess()) hatch.consumeUses(membrane, runs);
        return result;
    }

    public static ActionResult discharge(int runs, SemipermeableMembraneHatch hatch, Supplier<ActionResult> consume) {
        var grade = hatch == null ? null : hatch.firstAvailable();
        if (grade == null || runs < 1 || runs > hatch.remaining(grade)) return ActionResult.FAIL_NO_REASON;
        var result = consume.get();
        if (result.isSuccess()) hatch.spend(grade, runs);
        return result;
    }

    private static GTRecipe scale(GTRecipe recipe, int runs) {
        return runs == 1 ? recipe : recipe.copy(ContentModifier.multiplier(runs), false);
    }

    private static final class Bank implements IRecipeCapabilityHolder {
        private final Map<IO, List<RecipeHandlerList>> handlers = new EnumMap<>(IO.class);
        private final Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> flat = new EnumMap<>(IO.class);

        @Override public Map<IO, List<RecipeHandlerList>> getCapabilitiesProxy() {
            return handlers;
        }

        @Override public Map<IO, Map<RecipeCapability<?>, List<IRecipeHandler<?>>>> getCapabilitiesFlat() {
            return flat;
        }

        private void reset() {
            handlers.clear();
            flat.clear();
        }
    }
}
