// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.function.Function;

/** The integration supplies registered IDs, keeping live holders out of the shared catalog. */
public enum PackReagent {
    ELECTRONIC_GRADE_SILICON,
    ULTRA_HIGH_PURITY_SILICON,
    HIGH_PURITY_SINGLE_CRYSTAL_SILICON,
    VIBRANT_ALLOY,
    ENDER_CRYSTAL,
    LEPTON_TRAP_CRYSTAL,
    ELECTRON_SOURCE,
    PERIODICALLY_POLED_LITHIUM_NIOBATE_BOULE,
    TARANIUM_BOULE,
    SIC_WIDE_BANDGAP_SEMICONDUCTOR_SINGLE_CRYSTAL,
    GERMANIUM_DOPED_SINGLE_CRYSTAL_SILICON,
    SOUL_CRYSTAL,
    SOUL_SHELF,
    ECHO_GRASS,
    GOLD_ALGAE,
    STELLAR_ENERGY_ROCKET_FUEL,
    HYPER_FUEL_1,
    CONCENTRATION_MIXING_HYPER_FUEL_1,
    CONCENTRATION_MIXING_HYPER_FUEL_2,
    DIMENSIONALLY_TRANSCENDENT_PROSAIC_CATALYST,
    STARMETAL,
    DRACONIUM,
    DUST_BLIZZ,
    DUST_CRYOTHEUM,
    ENDERIUM,
    BLAZE_CASING,
    AEROGRAPHENE,
    TITANIUM_50,
    TITANIUM_50_TETRACHLORIDE,
    EXTREME_STRENGTH_TRITANIUM_CASING,
    DRACONIUM_BLOCK_CHARGED,
    DRAGON_STRENGTH_TRITANIUM_CASING,
    FISSIONED_URANIUM_235,
    ENDER_OBSIDIAN,
    DRACONIUM_DIRT,
    DRAGONSTONE,
    INFUSED_OBSIDIAN,
    SCORCHING_COSMIC_DUST,
    REARRANGED_COSMIC_DUST,
    HYPERTHERMOPHILIC_ARCHAEON,
    ASTRIUM,
    CALORITE,
    SANGUINITE,
    SALAMANDER,
    TRINIUM_COMPOUND,
    RAW_ALUMINUM,
    METAL_COMPOUND_PARTICLES,
    RARE_EARTH_METAL,
    ZIRCON,
    ZIRCONIA_CERAMIC,
    BARIUM_TITANATE_CERAMIC,
    COBALT_OXIDE_CERAMIC,
    STRONTIUM_CARBONATE_CERAMIC,
    SILICA_CERAMIC,
    TUNGSTEN_BORON_MIXTURE,
    CUBIC_ZIRCONIA,
    TUNGSTEN_TETRABORIDE_CERAMICS,
    TELLURATE_CERAMICS,
    THULIUM_HEXABORIDE_CERAMICS,
    SILICON_NITRIDE_CERAMIC,
    LITHIUM_OXIDE_CERAMICS,
    TITANIUM_NITRIDE_CERAMIC,
    HYDROXYAPATITE_CERAMIC,
    CALCIUM_OXIDE_CERAMIC,
    BIOWARE_CIRCUIT_BOARD,
    BIOWARE_PRINTED_CIRCUIT_BOARD,
    GRAPHENE_IRON_PLATE,
    NANO_SCALE_TUNGSTEN,
    TRINIUM_COMPOUND_FRONT,
    FLUORITE,
    ADAMANTINE_COMPOUNDS,
    BEDROCK_GAS,
    BEDROCK_SMOKE,
    BEDROCK_SOOT_SOLUTION,
    CLEAN_BEDROCK_SOLUTION,
    COSMIC_DUST,
    COSMIC_DUST_DISPERSANT,
    NAQUADAH_FUEL,
    ENRICHED_NAQUADAH_FUEL,
    TARANIUM,
    AEROGEL_POROUS_PARTICLES,
    NANO_SCALE_SILICON_CARBIDE,
    INVALIDATION_CASCADE_MFPC,
    RECYCLE_BASIC_MFPC,
    UNCOMMON_RESIDUES,
    PARTIALLY_OXIDIZED_RESIDUES,
    INERT_RESIDUES,
    CLEAN_INERT_RESIDUES,
    OXIDIZED_RESIDUES,
    HEAVY_OXIDIZED_RESIDUES,
    METALLIC_RESIDUES,
    HEAVY_METALLIC_RESIDUES,
    DIAMAGNETIC_RESIDUES,
    PARAMAGNETIC_RESIDUES,
    FERROMAGNETIC_RESIDUES,
    HEAVY_DIAMAGNETIC_RESIDUES,
    HEAVY_PARAMAGNETIC_RESIDUES,
    HEAVY_FERROMAGNETIC_RESIDUES,
    EXOTIC_HEAVY_RESIDUES,
    ASTEROID_FRAGMENT,
    SATURN_RING_GRUNT,
    MICROFOCUS_X_RAY_TUBE,
    SEPARATION_ELECTROMAGNET,
    PROTONATED_FULLERENE_SIEVING_MATRIX,
    SATURATED_FULLERENE_SIEVING_MATRIX;

    static final class Keys {
        private final EnumMap<PackReagent, String> ids = new EnumMap<>(PackReagent.class);

        Keys(Function<PackReagent, String> lookup) {
            var claimed = new HashSet<String>();
            for (var key : values()) {
                var id = lookup.apply(key);
                if (id == null && (key == SOUL_SHELF || key == ECHO_GRASS)) continue;
                Objects.requireNonNull(id, key.name());
                if (!claimed.add(id)) throw new IllegalArgumentException("Duplicate pack reagent " + id);
                ids.put(key, id);
            }
        }

        boolean has(PackReagent key) {
            return ids.containsKey(key);
        }

        String id(PackReagent key) {
            return Objects.requireNonNull(ids.get(key), key.name());
        }

        Species dust(PackReagent key) {
            return Species.stream(id(key), Species.Form.DUST);
        }

        Species liquid(PackReagent key) {
            return Species.stream(id(key), Species.Form.LIQUID);
        }

        Species item(PackReagent key) {
            return Species.item(id(key));
        }
    }
}
