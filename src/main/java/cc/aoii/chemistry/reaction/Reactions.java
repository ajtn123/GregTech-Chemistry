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
        ElectrolysisReactions.register(catalog);
        MetallurgyReactions.register(catalog);
        RareEarthReactions.register(catalog);
        PlatinumReactions.register(catalog);
        PetroleumReactions.register(catalog);
        PolymerReactions.register(catalog);
        OrganicReactions.register(catalog);
        ReactorFeeds.register(catalog);
        Chlorosilanes.register(catalog);
        AromaticReactions.register(catalog);
        new Fractionation(catalog).register();
        Blending.register(catalog);
        for (var program : SpecialProgram.values()) catalog.special(program);
        ElectrodeReactions.register(catalog);
        return catalog.build();
    }
}
