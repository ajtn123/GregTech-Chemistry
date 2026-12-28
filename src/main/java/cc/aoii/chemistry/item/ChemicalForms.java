// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.item;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.electrochemistry.IonMembrane;
import cc.aoii.chemistry.material.ChemicalFlags;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconType;
import com.gregtechceu.gtceu.api.item.TagPrefixItem;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

import java.util.List;
import java.util.Locale;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class ChemicalForms {
    private static final GTRegistrate OWNER = GTRegistrate.create(Chemistry.ID);
    public static final int CATALYST_USES = 10_000;
    public static final TagPrefixEntry CATALYST = OWNER.tagPrefix("catalyst")
            .idPattern("%s_catalyst").defaultTagPath("catalyst/%s").unformattedTagPath("catalyst")
            .materialAmount(GTValues.M).materialIconType(icon("catalyst", MaterialIconType.round))
            .generateItem(true).unificationEnabled(true)
            .generationCondition(material -> material.hasFlag(ChemicalFlags.GENERATE_CATALYST))
            .itemConstructor((properties, prefix, material) ->
                    new TagPrefixItem(properties.durability(CATALYST_USES), prefix, material))
            .tooltip((material, lines) -> {
                for (int i = 1; i <= 3; i++) lines.add(Component.translatable("gregtech_chemistry.catalyst." + i));
            }).register();

    public static final TagPrefixEntry ION_MEMBRANE = OWNER.tagPrefix("ion_membrane")
            .idPattern("%s_ion_membrane").defaultTagPath("ion_membranes/%s").unformattedTagPath("ion_membranes")
            .materialAmount(GTValues.M).materialIconType(icon("membrane_electrode", MaterialIconType.foil))
            .generateItem(true).unificationEnabled(true)
            .generationCondition(material -> material.hasFlag(ChemicalFlags.GENERATE_ION_MEMBRANE))
            .itemConstructor((properties, prefix, material) -> new TagPrefixItem(
                    properties.durability(IonMembrane.maxDamage(material)), prefix, material) {
                @Override
                public Component getDescription() {
                    String type = IonMembrane.of(material).type().name().toLowerCase(Locale.ROOT);
                    return Component.translatable("tag_prefix.gregtech_chemistry." + type + "_membrane",
                            material.getLocalizedName());
                }
            })
            .tooltip((material, lines) -> {
                IonMembrane membrane = IonMembrane.of(material);
                lines.add(Component.translatable("gregtech_chemistry.membrane.duration", membrane.durationMultiplier()));
                lines.add(Component.translatable("gregtech_chemistry.membrane.energy", membrane.euMultiplier()));
            }).register();

    private ChemicalForms() {}

    private static MaterialIconType icon(String path, MaterialIconType fallback) {
        return ModList.get().isLoaded("gtoceum_core") ? new MaterialIconType(path) : fallback;
    }

    public static void register() {}

    public static void extend(PostMaterialEvent event) {
        for (var material : List.of(Polytetrafluoroethylene, Graphene, Polybenzimidazole)) {
            material.value().addFlags(ChemicalFlags.GENERATE_ION_MEMBRANE);
        }
        for (var material : List.of(PhosphorusPentoxide, Iodine, Magnesium, Hafnium, Bismuth, Tin, Rhenium,
                Zinc, Nickel, Copper, OsmiumTetroxide, Ferrosilite, Silver, Platinum, Palladium, Brass)) {
            material.value().addFlags(ChemicalFlags.GENERATE_CATALYST);
        }
    }
}
