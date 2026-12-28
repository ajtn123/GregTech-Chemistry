// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.Locale;

final class PackFixture {
    static final ReactionCatalog CATALOG = Reactions.withPackMaterials(PackFixture::id);

    private PackFixture() {}

    static String id(PackReagent key) {
        return "example:" + key.name().toLowerCase(Locale.ROOT);
    }

    static ReactionCatalog withWorkpieces(String oreId, String metalId) {
        return Reactions.withPackMaterials(key -> switch (key) {
            case TRINIUM_COMPOUND -> oreId;
            case RAW_ALUMINUM -> metalId;
            default -> id(key);
        });
    }
}
