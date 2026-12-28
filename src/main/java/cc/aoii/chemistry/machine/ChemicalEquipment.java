// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Components for the process-specific multiblocks. Use the controller owner's registry for names, tabs and
 * artwork. GT-only installations build the smaller plants out of standard GT parts.
 */
public final class ChemicalEquipment {
    private ChemicalEquipment() {}

    public enum Casing {
        CALCIUM_OXIDE_CERAMIC_ANTI_METAL_CORROSION_MECHANICAL_BLOCK,
        CHEMICAL_CORROSION_RESISTANT_PIPE_CASING,
        COMPRESSOR_PIPE_CASING,
        FLOCCULATION_CASING,
        HIGH_ENERGY_ULTRAVIOLET_EMITTER_CASING,
        HIGH_PRESSURE_GAS_STORAGE_TANKS_CASING,
        HIGH_PRESSURE_PIPE_CASING,
        HIGH_PRESSURE_RESISTANT_CASING,
        INERT_NEUTRALIZATION_WATER_PLANT_CASING,
        MC_NYLON_TENSILE_MECHANICAL_SHELL,
        OIL_GAS_TRANSPORTATION_PIPE_CASING,
        OZONE_CASING,
        PBI_RADIATION_RESISTANT_MECHANICAL_ENCLOSURE,
        PEEK_WEAR_RESISTANT_MECHANICAL_HOUSING,
        PI_HIGH_TEMPERATURE_INSULATION_MECHANICAL_HOUSING,
        PLASMA_HEATER_CASING,
        PPS_CORROSION_RESISTANT_MECHANICAL_HOUSING,
        PVC_PLASTIC_MECHANICAL_HOUSING,
        QUARK_PIPE,
        REINFORCED_EPOXY_RESIN_MECHANICAL_HOUSING,
        REINFORCED_STERILE_WATER_PLANT_CASING,
        STABILIZED_NAQUADAH_WATER_PLANT_CASING,
        STAINLESS_EVAPORATION_CASING,
        STERILE_WATER_PLANT_CASING;

        public BlockEntry<Block> register(GTRegistrate owner) {
            return owner.block(name().toLowerCase(Locale.ROOT), Block::new)
                    .initialProperties(() -> Blocks.IRON_BLOCK)
                    .properties(p -> p.isValidSpawn((s, level, pos, entity) -> false))
                    .item(BlockItem::new).build().register();
        }
    }

    public enum Glass {
        BOROSILICATE_GLASS(GTValues.HV),
        TITANIUM_BOROSILICATE_GLASS(GTValues.EV),
        TUNGSTEN_BOROSILICATE_GLASS(GTValues.IV),
        HSSS_BOROSILICATE_GLASS(GTValues.LuV),
        NAQUADAH_BOROSILICATE_GLASS(GTValues.ZPM),
        TRITANIUM_BOROSILICATE_GLASS(GTValues.UV),
        AMPROSIUM_BOROSILICATE_GLASS(GTValues.UHV),
        ENDERIUM_BOROSILICATE_GLASS(GTValues.UEV),
        TARANIUM_BOROSILICATE_GLASS(GTValues.UIV),
        QUARKS_BOROSILICATE_GLASS(GTValues.UXV),
        DRACONIUM_BOROSILICATE_GLASS(GTValues.OpV),
        COSMIC_NEUTRONIUM_BOROSILICATE_GLASS(GTValues.MAX),
        CHEMICAL_GRADE_GLASS(-1);

        private final int tier;

        Glass(int tier) {
            this.tier = tier;
        }

        public BlockEntry<TransparentBlock> register(GTRegistrate owner, Int2ObjectMap<Supplier<?>> tiers) {
            var pane = owner.block(name().toLowerCase(Locale.ROOT), TransparentBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.isValidSpawn((s, level, pos, entity) -> false))
                    .item(BlockItem::new).build().register();
            if (tier >= 0) tiers.put(tier, pane);
            return pane;
        }
    }

    public enum Component {
        ACTIVATED_CARBON_FILTER_MESH,
        BOTTOM_QUARK_RELEASING_CATALYST,
        CATALYST_BASE,
        CHARM_QUARK_RELEASING_CATALYST,
        DOWN_QUARK_RELEASING_CATALYST,
        EMPTY_QUARK_RELEASE_CATALYST_HOUSING,
        FULLERENE_POLYMER_MATRIX_FINE_TUBING,
        FULLERENE_POLYMER_MATRIX_SOFT_TUBING,
        HIGHLY_DENSE_POLYMER_PLATE,
        NON_LINEAR_OPTICAL_LENS,
        STRANGE_QUARK_RELEASING_CATALYST,
        TOP_QUARK_RELEASING_CATALYST,
        UNALIGNED_QUARK_RELEASING_CATALYST,
        UP_QUARK_RELEASING_CATALYST;

        public ItemEntry<Item> register(GTRegistrate owner) {
            return owner.item(name().toLowerCase(Locale.ROOT), Item::new).register();
        }
    }
}
