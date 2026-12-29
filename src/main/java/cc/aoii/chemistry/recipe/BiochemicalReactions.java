// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

public final class BiochemicalReactions {
    private BiochemicalReactions() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.BIOCHEMICAL_REACTIONS);
    }
}
