// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;

public final class GasCompression {
    private GasCompression() {}

    public static void register(RecipeBook book) {
        var compressor = book.machine(ChemicalProcess.GAS_COMPRESSOR);
        if (compressor != null) ReactionRecipes.industrial(book, Equipment.GAS_COMPRESSOR, compressor);
    }
}
