// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

public final class Cooling {
    private Cooling() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.COOLING);
    }
}
