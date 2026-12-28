// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GregTech CEu f013911b and GTOCore 4c4e354d. See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ELECTROLYZER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.*;

/** Programs with custom ingredients or chance rolls. Their route, costs and gates are still catalog data. */
public enum SpecialProgram {
    SPHALERITE(BASE.run(ELECTROLYZER, "sphalerite_electrolysis", 200, 30), "Trace gallium is a separate chance roll."),
    BONE_MEAL(BASE.run(ELECTROLYZER, "bone_meal_electrolysis", 96, 26), "Requires the vanilla bone meal item."),
    SAND(BASE.run(ELECTROLYZER, "sand_electrolysis", 500, 25), "Requires the vanilla sand block."),
    TRINIUM_COMPOUND(ELECTROLYSIS.run(ELECTROLYZER, "trinium_compound_dust", 560, 31457280),
            "The pack supplies the trinium compound grade."),
    RAW_ALUMINUM(ELECTROLYSIS.run(ELECTROLYZER, "sodium_hexafluoroaluminate", 160, 120),
            "The primary product is Core's raw aluminum item.");

    private final Route route;
    private final String reason;

    SpecialProgram(Route route, String reason) {
        this.route = route;
        this.reason = reason;
    }

    public Route route() {
        return route;
    }

    public String reaction() {
        return "special/" + route.path();
    }

    public String reason() {
        return reason;
    }
}
