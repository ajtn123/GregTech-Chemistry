// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b, generated material handlers. See NOTICE.md for attribution.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.MaterialDecomposition;
import cc.aoii.chemistry.reaction.MaterialPhases;
import cc.aoii.chemistry.reaction.MaterialSeparation;
import cc.aoii.chemistry.reaction.ReactionCatalog;
import cc.aoii.chemistry.reaction.Species;
import com.gregtechceu.gtceu.api.addon.MaterialChemistry;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.OreProperty;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import net.minecraft.data.recipes.RecipeOutput;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;

import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.stream;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;

/** Resolve property-driven grades once per reload. Only registry-independent plans survive the pass. */
public final class MaterialTreatments implements MaterialChemistry {
    private static volatile ReactionCatalog installed = new ReactionCatalog.Builder().build();
    private final ReactionCatalog.Builder builder = new ReactionCatalog.Builder();
    private final RecipeOutput output;

    public MaterialTreatments(RecipeOutput output) {
        this.output = output;
    }

    public static ReactionCatalog catalog() {
        return installed;
    }

    @Override
    public void finish() {
        var catalog = builder.build();
        for (var plan : catalog.plans()) ReactionRecipes.material(plan, output);
        installed = catalog;
    }

    private static String id(Material material) {
        return material.getResourceLocation().toString();
    }

    /** Some addons use a custom primary phase. Leave those jobs with the original handler. */
    private static @Nullable Species fluid(Material material) {
        if (!material.hasProperty(PropertyKey.FLUID)) return null;
        var primary = material.getFluid();
        if (primary == null) return null;
        if (primary == material.getFluid(FluidStorageKeys.LIQUID)) return stream(id(material), LIQUID);
        if (primary == material.getFluid(FluidStorageKeys.GAS)) return stream(id(material), GAS);
        if (primary == material.getFluid(FluidStorageKeys.PLASMA)) return stream(id(material), PLASMA);
        return null;
    }

    private static @Nullable Species component(Material material) {
        return material.hasProperty(PropertyKey.DUST) ? stream(id(material), DUST) : fluid(material);
    }

    @Override
    public boolean decompose(Material material) {
        var feed = component(material);
        if (feed == null) return false;
        var components = new LinkedHashMap<Species, Integer>();
        int solids = 0;
        for (var stack : material.getMaterialComponents()) {
            var grade = component(stack.material());
            if (grade == null || stack.amount() <= 0 || stack.amount() > Integer.MAX_VALUE
                    || components.putIfAbsent(grade, (int) stack.amount()) != null) return false;
            if (grade.form().solid()) solids++;
        }
        // Items and fluids occupy separate banks. Do not truncate an oversized charge.
        if (solids > 6 || components.size() - solids > 6) return false;
        MaterialDecomposition.add(builder, feed, FormattingUtil.toLowerCaseUnderscore(material.getName()), components,
                material.hasFlag(DECOMPOSITION_BY_ELECTROLYZING), material.getProtons(), material.getMass());
        return true;
    }

    @Override
    public boolean crystallize(Material material) {
        MaterialPhases.crystallize(builder, id(material));
        return true;
    }

    @Override
    public boolean coolIngot(Material material, int blastKelvin, int ticks, int euPerTick) {
        MaterialPhases.cool(builder, id(material), blastKelvin, ticks, euPerTick);
        return true;
    }

    private static boolean available(Material material, TagPrefixEntry prefix) {
        return !ChemicalHelper.get(prefix, material).isEmpty();
    }

    @Override
    public boolean refineOre(Material material, OreProperty ore, TagPrefixEntry grade) {
        String id = id(material);
        if (grade == TagPrefix.dustImpure) {
            var residue = component(ore.getOreByProduct(0, material));
            if (residue == null) return false;
            MaterialSeparation.spin(builder, stream(id, IMPURE_DUST), residue);
            return true;
        }
        var byproduct = stream(id(ore.getOreByProduct(1, material)), DUST);
        if (grade == TagPrefix.dustPure) {
            if (ore.getSeparatedInto() != null && ore.getSeparatedInto().size() != 0) {
                var fractions = ore.getSeparatedInto().stream().toList();
                var last = fractions.getLast().value();
                boolean nuggets = last.getBlastTemperature() == 0 && last.hasProperty(PropertyKey.INGOT);
                MaterialSeparation.magnetic(builder, id, stream(id(fractions.getFirst().value()), DUST),
                        stream(id(last), nuggets ? NUGGET : DUST));
            }
            MaterialSeparation.spin(builder, stream(id, PURE_DUST), byproduct);
            return true;
        }
        if (grade == TagPrefix.crushed) {
            var wash = ore.getWashedIn();
            var reagent = wash.first() == null ? null : fluid(wash.first());
            if (wash.first() != null && reagent == null) return false;
            var refined = available(material, TagPrefix.crushedRefined) ? REFINED_ORE : DUST;
            MaterialSeparation.thermal(builder, stream(id, CRUSHED_ORE), stream(id, refined), byproduct,
                    ore.getByProductMultiplier());
            if (reagent != null) {
                var washed = available(material, TagPrefix.crushedPurified) ? PURIFIED_ORE : DUST;
                MaterialSeparation.bathe(builder, stream(id, washed), reagent.amount(wash.secondInt()),
                        stream(id(ore.getOreByProduct(3, material)), DUST), ore.getByProductMultiplier());
            }
            return true;
        }
        if (grade != TagPrefix.crushedPurified) return false;
        if (available(material, TagPrefix.crushedRefined)) {
            MaterialSeparation.thermal(builder, stream(id, PURIFIED_ORE), stream(id, REFINED_ORE), byproduct, 1);
        }
        if (material.hasProperty(PropertyKey.GEM)) {
            MaterialSeparation.sift(builder, id, material.hasFlag(HIGH_SIFTER_OUTPUT),
                    available(material, TagPrefix.gemFlawed), available(material, TagPrefix.gemChipped));
        }
        return true;
    }
}
