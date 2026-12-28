// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import static cc.aoii.chemistry.reaction.InorganicSpecies.dust;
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
    static final Species LUBRICANT = feed("lubricant", LIQUID);
    static final Species RP_1 = Species.stream("gregtech_chemistry:rp_1", LIQUID);
    static final Species BIO_DIESEL = feed("bio_diesel", LIQUID);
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
    static final Species ETHANOL = liquid("ethanol", "C2H6O");
    static final Species METHANOL = liquid("methanol", "CH4O");
    static final Species ACETONE = liquid("acetone", "C3H6O");
    static final Species ISOPRENE = liquid("isoprene", "C5H8");
    static final Species CHLOROBENZENE = liquid("chlorobenzene", "C6H5Cl");
    static final Species DICHLOROBENZENE = liquid("dichlorobenzene", "C6H4Cl2");
    static final Species ALLYL_CHLORIDE = liquid("allyl_chloride", "C3H5Cl");
    static final Species EPICHLOROHYDRIN = liquid("epichlorohydrin", "C3H5ClO");
    static final Species BISPHENOL_A = liquid("bisphenol_a", "C15H16O2");
    static final Species CUMENE = gas("cumene", "C9H12");
    static final Species PHTHALIC_ACID = liquid("phthalic_acid", "C8H6O4");
    static final Species NAPHTHALENE = liquid("naphthalene", "C10H8");
    static final Species DIMETHYLBENZENE = liquid("dimethylbenzene", "C8H10");
    static final Species GLYCEROL = liquid("glycerol", "C3H8O3");
    static final Species CHLOROFORM = liquid("chloroform", "CHCl3");
    static final Species ETHYLBENZENE = liquid("ethylbenzene", "C8H10");
    static final Species ACETIC_ACID = liquid("acetic_acid", "C2H4O2");
    static final Species METHYL_ACETATE = liquid("methyl_acetate", "C3H6O2");
    static final Species ETHENONE = liquid("ethenone", "C2H2O");
    static final Species ACETIC_ANHYDRIDE = liquid("acetic_anhydride", "C4H6O3");
    static final Species FORMALDEHYDE = liquid("formaldehyde", "CH2O");
    static final Species CHLOROMETHANE = gas("chloromethane", "CH3Cl");
    static final Species DIMETHYLDICHLOROSILANE = gas("dimethyldichlorosilane", "C2H6Cl2Si");
    static final Species TETRANITROMETHANE = liquid("tetranitromethane", "CN4O8");
    static final Species BIPHENYL = dust("biphenyl", 2, "C12H10");
    static final Species PCB = liquid("polychlorinated_biphenyl", "C12H8Cl2");
    static final Species DIMETHYLHYDRAZINE = liquid("dimethylhydrazine", "C2H8N2");
    static final Species DIMETHYLAMINE = gas("dimethylamine", "C2H7N");
    static final Species VINYL_CHLORIDE = gas("vinyl_chloride", "C2H3Cl");
    static final Species VINYL_ACETATE = liquid("vinyl_acetate", "C4H6O2");
    static final Species TETRAFLUOROETHYLENE = gas("tetrafluoroethylene", "C2F4");
    static final Species STYRENE = liquid("styrene", "C8H8");
    static final Species ACETALDEHYDE = organic("acetaldehyde", "C2H4O");
    static final Species ANILINE = organic("aniline", "C6H7N");
    static final Species ETHYLENE_GLYCOL = organic("ethyleneglycol", "C2H6O2");
    static final Species METHYLAMINE = organic("methylamine", "CH5N");
    static final Species TEREPHTHALIC_ACID = organic("terephthalicacid", "C8H6O4");

    static Species organic(String path, String formula) {
        return Species.of("gregtech_chemistry:" + path, LIQUID, 1000, formula);
    }

    static Species compoundDust(String path, int count, String formula) {
        return Species.of("gregtech_chemistry:" + path, DUST, count, formula);
    }

    static Species feed(String name, Species.Form phase) {
        return Species.stream("gtceu:" + name, phase);
    }
}
