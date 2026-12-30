// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Group;

/** Pack-specific inputs are resolved once, when the installation builds its reaction catalog. */
public final class ChemicalReactions {
    private ChemicalReactions() {}

    public static void register(RecipeBook book) {
        ReactionRecipes.industrial(book, Group.CHEMICAL_REACTIONS);
    }
}
