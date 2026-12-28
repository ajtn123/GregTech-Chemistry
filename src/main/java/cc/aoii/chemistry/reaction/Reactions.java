// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

/** Integrated, registry-independent reaction definitions for both supported installations. */
public final class Reactions {
    public static final ReactionCatalog CATALOG = create();

    private Reactions() {}

    static ReactionCatalog create() {
        var catalog = new ReactionCatalog.Builder();
        InorganicReactions.register(catalog);
        PhaseChanges.register(catalog);
        SeparationReactions.register(catalog);
        BrineReactions.register(catalog);
        return catalog.build();
    }
}
