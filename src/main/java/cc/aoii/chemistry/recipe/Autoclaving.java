// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import static cc.aoii.chemistry.material.Polymers.*;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

public final class Autoclaving {
    private Autoclaving() {}

    public static void register(RecipeBook book) {
        book.recipe(AUTOCLAVE_RECIPES, "dry_graphene_gel_dust")
                .inputItems(TagPrefix.dust, GrapheneGelSuspension)
                .inputFluids(GTMaterials.Acetone, 1000)
                .outputItems(TagPrefix.dust, DryGrapheneGel)
                .EUt(480)
                .duration(260)
                .save(book.output());
    }
}
