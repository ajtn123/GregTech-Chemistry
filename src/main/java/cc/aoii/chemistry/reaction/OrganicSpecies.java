// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.InorganicSpecies.gas;
import static cc.aoii.chemistry.reaction.InorganicSpecies.liquid;
import static cc.aoii.chemistry.reaction.Species.Form.*;

/** Distinct grades of mixed feedstock and known molecules use the same registered fluids as GT. */
final class OrganicSpecies {
    private OrganicSpecies() {}

    static final Species OIL = feed("oil", LIQUID);
    static final Species HEAVY_OIL = feed("heavy_oil", LIQUID);
    static final Species LIGHT_OIL = feed("light_oil", LIQUID);
    static final Species RAW_OIL = feed("raw_oil", LIQUID);
    static final Species HEAVY_FUEL = feed("heavy_fuel", LIQUID);
    static final Species LIGHT_FUEL = feed("light_fuel", LIQUID);
    static final Species NAPHTHA = feed("naphtha", LIQUID);
    static final Species REFINERY_GAS = feed("refinery_gas", GAS);
    static final Species NATURAL_GAS = feed("natural_gas", GAS);
    static final Species SOUR_HEAVY = feed("sulfuric_heavy_fuel", LIQUID);
    static final Species SOUR_LIGHT = feed("sulfuric_light_fuel", LIQUID);
    static final Species SOUR_NAPHTHA = feed("sulfuric_naphtha", LIQUID);
    static final Species SOUR_GAS = feed("sulfuric_gas", GAS);

    static final Species METHANE = gas("methane", "CH4");
    static final Species ETHANE = gas("ethane", "C2H6");
    static final Species ETHYLENE = gas("ethylene", "C2H4");
    static final Species PROPANE = gas("propane", "C3H8");
    static final Species PROPENE = gas("propene", "C3H6");
    static final Species BUTANE = gas("butane", "C4H10");
    static final Species BUTENE = gas("butene", "C4H8");
    static final Species BUTADIENE = gas("butadiene", "C4H6");
    static final Species BENZENE = liquid("benzene", "C6H6");
    static final Species TOLUENE = liquid("toluene", "C7H8");
    static final Species PHENOL = liquid("phenol", "C6H6O");
    static final Species CYCLOHEXANE = liquid("cyclohexane", "C6H12");
    static final Species OCTANE = liquid("octane", "C8H18");
    static final Species CETANE = Species.of("gregtech_chemistry:cetane", LIQUID, 1000, "C16H34");

    static Species feed(String name, Species.Form phase) {
        return Species.stream("gtceu:" + name, phase);
    }
}
