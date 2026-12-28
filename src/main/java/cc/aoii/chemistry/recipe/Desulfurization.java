// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

/** Entry point shared by Core's recipe pass and the standalone process book. */
public final class Desulfurization {
    private Desulfurization() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.DESULFURIZATION);
    }
}
