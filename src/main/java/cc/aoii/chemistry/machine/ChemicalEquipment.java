// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.recipe.StandaloneProcessing;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.common.data.GTCreativeModeTabs;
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

/** The same entries supply standalone plants and pack structures. */
public final class ChemicalEquipment {
    static final GTRegistrate OWNER = Chemistry.registrate();

    private ChemicalEquipment() {}

    public static void register(boolean standalone) {
        var tab = OWNER.defaultCreativeTab("equipment", builder -> builder
                .title(net.minecraft.network.chat.Component.translatable("itemGroup.gregtech_chemistry.equipment"))
                .icon(() -> Component.CATALYST_BASE.entry.asStack())
                .displayItems(new GTCreativeModeTabs.RegistrateDisplayItemsGenerator("equipment", OWNER)))
                .register();
        // Keep this tab selected. GT8 creates the hatch and controller items later, in the machine registry event.
        OWNER.creativeModeTab(tab);
        Casing.values();
        Glass.values();
        Component.values();
        ChemicalHatches.register();
        ProcessMachines.register();
        if (standalone) StandaloneProcessing.register();
    }

    public enum Casing {
        CALCIUM_OXIDE_CERAMIC_ANTI_METAL_CORROSION_MECHANICAL_BLOCK,
        CHEMICAL_CORROSION_RESISTANT_PIPE_CASING,
        COMPRESSOR_PIPE_CASING,
        FLOCCULATION_CASING,
        FLOTATION_CELL,
        HIGH_ENERGY_ULTRAVIOLET_EMITTER_CASING,
        HIGH_PRESSURE_GAS_STORAGE_TANKS_CASING,
        HIGH_PRESSURE_PIPE_CASING,
        HIGH_PRESSURE_RESISTANT_CASING,
        INERT_NEUTRALIZATION_WATER_PLANT_CASING,
        MC_NYLON_TENSILE_MECHANICAL_SHELL,
        NAQUADAH_REINFORCED_PLANT_CASING,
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

        public final BlockEntry<Block> entry;

        Casing() {
            entry = OWNER.block(name().toLowerCase(Locale.ROOT), Block::new)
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

        public final int tier;
        public final BlockEntry<TransparentBlock> entry;

        Glass(int tier) {
            this.tier = tier;
            entry = OWNER.block(name().toLowerCase(Locale.ROOT), TransparentBlock::new)
                    .initialProperties(() -> Blocks.GLASS)
                    .properties(p -> p.isValidSpawn((s, level, pos, entity) -> false))
                    .item(BlockItem::new).build().register();
        }

        public BlockEntry<TransparentBlock> bind(Int2ObjectMap<Supplier<?>> tiers) {
            if (tier >= 0) tiers.put(tier, entry);
            return entry;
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

        public final ItemEntry<Item> entry;

        Component() {
            entry = OWNER.item(name().toLowerCase(Locale.ROOT), Item::new).register();
        }
    }
}
