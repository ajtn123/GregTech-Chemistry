// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.function.Function;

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
            DepositionReactions.reinforcedFoil(catalog, Species.of("gtceu:neutronium", Species.Form.PLATE, 1, "Nt"));
            new PowderBlends(catalog).standalone();
            return catalog.build();
        }
    }

    /** Called once by an integration after its extra material and item holders have been registered. */
    public static ReactionCatalog withPackMaterials(Function<PackReagent, String> lookup,
                                                     FlotationFeed.Treatment... treatments) {
        var keys = new PackReagent.Keys(lookup);
        var catalog = new ReactionCatalog.Builder(CATALOG);
        ElectrolysisReactions.workpieces(catalog, keys.id(PackReagent.TRINIUM_COMPOUND), keys.id(PackReagent.RAW_ALUMINUM));
        new ResidueSeparation(catalog, keys).register();
        MineralProcessing.mixedMetal(catalog, keys);
        new PackMinerals(catalog, keys).register();
        CeramicReactions.pack(catalog, keys);
        BoardReactions.pack(catalog, keys);
        CrystalReactions.pack(catalog, keys);
        FuelBlends.pack(catalog, keys);
        PhaseChanges.pack(catalog, keys);
        IndustrialBaths.pack(catalog, keys);
        AutoclaveReactions.pack(catalog, keys);
        DepositionReactions.pack(catalog, keys);
        BiochemicalBatches.pack(catalog, keys);
        MembraneFeedstocks.pack(catalog, keys);
        MembraneAssembly.pack(catalog, keys);
        MembranePolymers.pack(catalog, keys);
        new PowderBlends(catalog).pack(keys);
        AdvancedBlends.register(catalog, keys);
        PackBlends.register(catalog, keys);
        TriniumReactions.pack(catalog, keys);
        PackFurnace.register(catalog, keys);
        FlotationFeed.pack(catalog, keys, treatments);
        DryingReactions.pack(catalog, keys);
        IndustrialCentrifuges.pack(catalog, keys);
        new Fractionation(catalog).pack(keys);
        Leaching.pack(catalog, keys);
        ReactorFinishing.pack(catalog, keys);
        ReactorFormulations.pack(catalog, keys);
        RefineryFinishing.pack(catalog, keys);
        return catalog.build();
    }

    static ReactionCatalog create() {
        var catalog = new ReactionCatalog.Builder();
        InorganicReactions.register(catalog);
        PhaseChanges.register(catalog);
        BathReactions.register(catalog);
        IndustrialBaths.register(catalog);
        AutoclaveReactions.register(catalog);
        DepositionReactions.register(catalog);
        BiochemicalBatches.register(catalog);
        HeatRecovery.register(catalog);
        SeparationReactions.register(catalog);
        new BulkSeparation(catalog).register();
        new Extraction(catalog).register();
        IndustrialCentrifuges.register(catalog);
        Leaching.register(catalog);
        MineralProcessing.register(catalog);
        GemSlurries.register(catalog);
        BrineReactions.register(catalog);
        ElectrolysisReactions.register(catalog);
        MetallurgyReactions.register(catalog);
        BauxiteReactions.register(catalog);
        RareEarthReactions.register(catalog);
        PlatinumReactions.register(catalog);
        NaquadahReactions.register(catalog);
        PetroleumReactions.register(catalog);
        ReactorFinishing.register(catalog);
        ReactorFormulations.register(catalog);
        RefineryFinishing.register(catalog);
        ResinFeedstocks.register(catalog);
        PolymerReactions.register(catalog);
        MembraneFeedstocks.register(catalog);
        CatalystAssembly.register(catalog);
        MembraneAssembly.register(catalog);
        MembranePolymers.register(catalog);
        OrganicReactions.register(catalog);
        SolventReactions.register(catalog);
        OrganicIntermediates.register(catalog);
        HalogenIntermediates.register(catalog);
        HydrideReactions.register(catalog);
        SoapReactions.register(catalog);
        FlowElectrolytes.register(catalog);
        DieneReactions.register(catalog);
        CyanideReactions.register(catalog);
        HydroxylamineSalts.register(catalog);
        AromaticFeedstocks.register(catalog);
        MetalFeedstocks.register(catalog);
        OxidationReactions.register(catalog);
        OrganicCondensations.register(catalog);
        TetraceneReactions.register(catalog);
        GasolineReactions.register(catalog);
        AntidoteIntermediates.register(catalog);
        GrowthMediumReactions.register(catalog);
        BreweryReactions.register(catalog);
        ReactorItems.register(catalog);
        ReactorFeeds.register(catalog);
        Chlorosilanes.register(catalog);
        AromaticReactions.register(catalog);
        new Fractionation(catalog).register();
        Blending.register(catalog);
        SolutionBlends.register(catalog);
        ProcessBlends.register(catalog);
        FuelBlends.register(catalog);
        new PowderBlends(catalog).register();
        new IndustrialSalts(catalog).register();
        new FurnaceCompounds(catalog).register();
        HighTemperatureReactions.register(catalog);
        TriniumReactions.register(catalog);
        CeramicFeedstocks.register(catalog);
        BoardReactions.register(catalog);
        DryingReactions.register(catalog);
        OreRoasting.register(catalog);
        ElectrodeReactions.register(catalog);
        return catalog.build();
    }
}
