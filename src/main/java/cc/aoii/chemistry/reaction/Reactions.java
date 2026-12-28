// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

/** Integrated, registry-independent reaction definitions for both supported installations. */
public final class Reactions {
    public static final ReactionCatalog CATALOG = create();

    private Reactions() {}

    /** Installations without an ore preparation line or neutron activator retain direct naquadah separation. */
    public static ReactionCatalog standalone() {
        return Standalone.CATALOG;
    }

    private static final class Standalone {
        private static final ReactionCatalog CATALOG = createStandalone();

        private static ReactionCatalog createStandalone() {
            var catalog = new ReactionCatalog.Builder(Reactions.CATALOG);
            NaquadahReactions.standalone(catalog);
            new PowderBlends(catalog).standalone();
            return catalog.build();
        }
    }

    /** Called once by an integration after its extra material and item holders have been registered. */
    public static ReactionCatalog withPackMaterials(String triniumCompoundId, String rawAluminumId) {
        var catalog = new ReactionCatalog.Builder(CATALOG);
        ElectrolysisReactions.workpieces(catalog, triniumCompoundId, rawAluminumId);
        return catalog.build();
    }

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
        NaquadahReactions.register(catalog);
        PetroleumReactions.register(catalog);
        PolymerReactions.register(catalog);
        OrganicReactions.register(catalog);
        ReactorFeeds.register(catalog);
        Chlorosilanes.register(catalog);
        AromaticReactions.register(catalog);
        new Fractionation(catalog).register();
        Blending.register(catalog);
        new PowderBlends(catalog).register();
        new IndustrialSalts(catalog).register();
        new FurnaceCompounds(catalog).register();
        OreRoasting.register(catalog);
        ElectrodeReactions.register(catalog);
        return catalog.build();
    }
}
