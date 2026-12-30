// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import java.util.LinkedHashMap;
import java.util.Map;

import static cc.aoii.chemistry.reaction.PackReagent.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.ASSEMBLER;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.MEMBRANE_ASSEMBLY;
import static cc.aoii.chemistry.reaction.Species.Form.*;

/** Each membrane takes a catalyst into the laminate. It is never a reusable machine tool. */
final class MembraneAssembly {
    private static final String CHEM = "gregtech_chemistry:";
    private static final Species SPONGE = Species.item("minecraft:sponge");
    private static final Species NYLON = Species.stream("gtceu:polycaprolactam", LIQUID);
    private static final Species POLYIMIDE = IndustrialSalts.reagent("polyimide", "C22H12N2O6");

    private MembraneAssembly() {}

    static void register(ReactionCatalog.Builder catalog) {
        var alloy = Species.of(CHEM + "rhodium_rhenium_naquadah", CATALYST, 1, "RhReNq");
        var film = new Laminate(catalog, SPONGE, NYLON);
        film.coat("sdbhic_resin", alloy);
        film.coat("polypyrrole", alloy);
        film.coat("polyvinylidene_fluoride", Species.of("gtceu:silver", CATALYST, 1, "Ag"));
        film.coat("gtceu:polytetrafluoroethylene", catalyst("gtceu:nickel"));
        film.coat("gtceu:graphene", catalyst("gtceu:platinum"));
        film.coat("polous_polyolefin_sulfonate", catalyst(CHEM + "titanium_dioxide_nanotubes"));
        film.coat("perfluorosulfonic_acid_polytetrafluoroethylene_copolymer", alloy);
        film.coat("polyacrylic_acid", catalyst("gtceu:palladium"));
    }

    static void pack(ReactionCatalog.Builder catalog, PackReagent.Keys keys) {
        var film = new Laminate(catalog, SPONGE, NYLON);
        var nafion = new Laminate(catalog, keys.item(NAFION), POLYIMIDE);
        var carbon = new Laminate(catalog, keys.item(AEROGRAPHENE), POLYIMIDE);
        var hafnium = catalyst(CHEM + "bis_cyclopentadienyl_hafnium_oxide");
        var dmap = catalyst(CHEM + "dmap");
        film.coat("polyvinyl_alcohol", catalyst(keys.id(NANO_SCALE_TUNGSTEN)));
        nafion.coat("ce_ox_poly_dopamine_reinforced_polytetrafluoroethylene", catalyst("gtceu:hafnium"));
        nafion.coat("nanocrack_regulated_self_humidifying_composite_material",
                catalyst(CHEM + "rhodium_triphenylphosphine_chloride"));
        carbon.coat("sulfonated_polyether_ether_ketone", hafnium);
        carbon.coat("polyacrylamide", hafnium);
        nafion.coat("boron_oxygen_framework", catalyst(keys.id(NANO_SCALE_RHENIUM)));
        carbon.coat("polyimide", catalyst("gtceu:copper"));
        carbon.coat("gtceu:polybenzimidazole", catalyst(CHEM + "co_ac_ab"));
        nafion.coat("polysulfone", catalyst(keys.id(AMBER_GOLD_NANO_FUSILLI)));
        nafion.coat("polysulfone_polyvinylpyrrolidone_blend", dmap);
        nafion.coat("bpdc_ni_ppy_hydrogel", dmap);
        nafion.coat("metallochaperone_biomaterial", catalyst(keys.id(PROTON_PUMP_ATP_SYNTHASE)));
    }

    private static Species catalyst(String id) {
        return Species.stream(id, CATALYST);
    }

    private record Laminate(ReactionCatalog.Builder catalog, Species support, Species binder) {
        void coat(String grade, Species catalyst) {
            var id = grade.contains(":") ? grade : CHEM + grade;
            var membrane = Species.stream(id, ION_MEMBRANE);
            var inputs = new LinkedHashMap<Species, Integer>();
            boolean cast = id.equals(POLYIMIDE.id());
            if (!cast) {
                var foil = id.equals("gtceu:graphene") ? Species.of(id, FOIL, 4, "C") : Species.stream(id, FOIL);
                inputs.put(foil, 16);
            }
            inputs.put(catalyst, 1);
            inputs.put(support, 1);
            inputs.put(binder, cast ? 576 : 144);
            var note = cast ? "Cast the membrane directly from four ingots of binder."
                    : "Laminate sixteen foils and retain one catalyst in the membrane.";
            catalog.formulate("membrane/assembly/" + membrane.path(),
                    new Formulation(note, inputs, Map.of(membrane, 1)),
                    MEMBRANE_ASSEMBLY.run(ASSEMBLER, membrane.path() + "_ion_membrane", 600, 8168));
        }
    }
}
