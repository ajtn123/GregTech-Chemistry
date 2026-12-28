// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d. See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

public final class Electrolysis {
    private Electrolysis() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.ELECTROLYSIS);
    }
}
