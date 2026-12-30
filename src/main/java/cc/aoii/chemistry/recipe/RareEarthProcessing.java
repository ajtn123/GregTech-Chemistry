// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import cc.aoii.chemistry.reaction.ResinColumn;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import java.util.Map;

import static cc.aoii.chemistry.reaction.SpecialReaction.Process.RESIN_ENGRAVING;
import static cc.aoii.chemistry.recipe.SpecialRecipe.special;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class RareEarthProcessing {
    private RareEarthProcessing() {}

    public static void register(RecipeBook book) {
        register(book, null);
    }

    private static void engraving(RecipeBook book, Inputs inputs) {
        for (var column : book.catalog().resins()) {
            if (inputs == null) {
                engraving(LARGE_CHEMICAL_RECIPES, dust, column).register(book);
            } else {
                engraving(LASER_ENGRAVER_RECIPES, inputs.nanites(), column).parameter("special", true).register(book);
                engraving(inputs.engravingArray(), inputs.nanites(), column).register(book);
            }
        }
    }

    private static SpecialRecipe engraving(GTRecipeTypeEntry type, TagPrefixEntry carrier, ResinColumn column) {
        return special(RESIN_ENGRAVING, type, column.engravingPath(),
                        ResinColumn.ENGRAVING.ticks(), ResinColumn.ENGRAVING.euPerTick())
                .feed(carrier, Carbon).using(lens, NetherStar)
                .feeds(column.engravingFeeds())
                .products(Map.of(column.fresh(), 1000));
    }

    public interface Inputs {
        GTRecipeTypeEntry engravingArray();
        TagPrefixEntry nanites();
    }

    public static void register(RecipeBook book, Inputs inputs) {
        ReactionRecipes.industrial(book, Group.RARE_EARTH);
        engraving(book, inputs);
    }
}
