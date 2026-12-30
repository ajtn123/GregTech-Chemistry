// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.material;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static cc.aoii.chemistry.material.ChemicalFlags.*;
import static cc.aoii.chemistry.material.ChemicalMaterials.OWNER;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class Catalysts {
    private Catalysts() {}
    static void register() {}

    public static final MaterialRegistryEntry CoAcAbCatalyst = OWNER.material("co_ac_ab", b -> b
            .dust()
            .color(0x544422)
            .iconSet(DULL)
            .flags(GENERATE_CATALYST));

    public static final MaterialRegistryEntry ZnFeAlClCatalyst = OWNER.material("znfealcl", b -> b
            .dust()
            .color(0xcf51aa)
            .iconSet(DULL)
            .flags(GENERATE_CATALYST));

    public static final MaterialRegistryEntry MolybdenumTrioxide = OWNER.material("molybdenum_trioxide", b -> b
            .dust()
            .components(Molybdenum, 1, Oxygen, 3)
            .flags(GENERATE_CATALYST)
            .color(0x757587)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RhodiumTriphenylphosphineChloride = OWNER.material("rhodium_triphenylphosphine_chloride", b -> b
            .dust()
            .color(0x776715)
            .components(Rhodium, 1, Chlorine, 1, Carbon, 54, Hydrogen, 45, Phosphorus, 3)
            .flags(DISABLE_DECOMPOSITION, GENERATE_CATALYST)
            .iconSet(DULL));

    public static final MaterialRegistryEntry DMAP = OWNER.material("dmap", b -> b
            .dust()
            .color(0x758a61)
            .components(Carbon, 7, Hydrogen, 10, Nitrogen, 2)
            .flags(GENERATE_CATALYST)
            .flags(DISABLE_DECOMPOSITION)
            .iconSet(DULL));

    public static final MaterialRegistryEntry TiAlChloride = OWNER.material("ti_al_chloride", b -> b
            .dust()
            .color(0x6e1050)
            .flags(GENERATE_CATALYST)
            .iconSet(DULL));

    public static final MaterialRegistryEntry RhodiumRheniumNaquadahCatalyst = OWNER.material("rhodium_rhenium_naquadah", b -> b
            .dust()
            .color(0x944648)
            .components(Rhodium, 1, Rhenium, 1, Naquadah, 1)
            .flags(GENERATE_CATALYST)
            .iconSet(DULL));

    public static final MaterialRegistryEntry PlatinumSDBResin = OWNER.material("platinum_sdb_resin", b -> b
            .dust()
            .color(0x1f6f9f)
            .iconSet(DULL)
            .flags(GENERATE_CATALYST)
            .formula("Pt(C8H8)m(C10H10)n"));

    public static final MaterialRegistryEntry IronSulfate = OWNER.material("iron_sulfate", b -> b
            .dust()
            .color(0x8EB64F)
            .flags(GENERATE_CATALYST)
            .iconSet(DULL)
            .formula("FeSO4"));

    public static final MaterialRegistryEntry TS1 = OWNER.material("titanium_silicalite_1",
            b -> b.dust().color(0xc489de).flags(GENERATE_CATALYST)
            .formula("(Si1−xTix)O2"));

    public static final MaterialRegistryEntry OleflexCatalyst = OWNER.material("oleflex_catalyst",
            b -> b.dust().color(0xb69657).flags(GENERATE_CATALYST)
            .formula("Pt–Sn/Al2O3"));
}
