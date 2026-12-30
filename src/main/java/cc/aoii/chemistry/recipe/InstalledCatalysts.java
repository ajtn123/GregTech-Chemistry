// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.material.ChemicalFlags;
import cc.aoii.chemistry.reaction.CatalystAssembly;
import cc.aoii.chemistry.reaction.ReactionCatalog;
import cc.aoii.chemistry.reaction.Reactions;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import java.util.LinkedHashMap;

/** Bind material masses once after registration. Recipe writers still obtain fresh stacks on every reload. */
public final class InstalledCatalysts {
    private InstalledCatalysts() {}

    private static final class Standalone {
        static final ReactionCatalog CATALOG = load(Reactions.standalone(), false);
    }

    static ReactionCatalog standalone() {
        return Standalone.CATALOG;
    }

    public static ReactionCatalog pack(ReactionCatalog named) {
        return load(named, true);
    }

    private static ReactionCatalog load(ReactionCatalog named, boolean pack) {
        var masses = new LinkedHashMap<String, Integer>();
        for (var material : GTRegistries.MATERIALS) {
            if (!pack && !GTCEu.MOD_ID.equals(material.getModid()) && !Chemistry.ID.equals(material.getModid())) continue;
            if (!material.hasFlag(ChemicalFlags.GENERATE_CATALYST)
                    || !material.shouldGenerateRecipesFor(ChemicalForms.CATALYST)
                    || ChemicalHelper.get(ChemicalForms.CATALYST, material).isEmpty()
                    || ChemicalHelper.get(TagPrefix.dust, material).isEmpty()) continue;
            masses.put(material.getResourceLocation().toString(), Math.max(1, (int) material.getMass()));
        }
        return CatalystAssembly.load(named, masses);
    }
}
