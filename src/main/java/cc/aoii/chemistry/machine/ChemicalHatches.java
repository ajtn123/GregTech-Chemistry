// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.Chemistry;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import net.minecraft.network.chat.Component;

import static cc.aoii.chemistry.machine.ChemicalEquipment.OWNER;
import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;

/** Both the standalone plants and a host pack use exactly the same hatch definitions. */
public final class ChemicalHatches {
    public static final PartAbility CATALYST = new PartAbility("catalyst_hatch");
    public static final MachineEntry<MachineDefinition> CATALYST_HATCH = catalyst("catalyst_hatch", MV);
    public static final MachineEntry<MachineDefinition> ADVANCED_CATALYST_HATCH = catalyst("advanced_catalyst_hatch", IV);
    public static final MachineEntry<MachineDefinition> SEMIPERMEABLE_MEMBRANE_HATCH =
            membrane("semipermeable_membrane_hatch", IV);
    public static final MachineEntry<MachineDefinition> ADVANCED_SEMIPERMEABLE_MEMBRANE_HATCH =
            membrane("advanced_semipermeable_membrane_hatch", UHV);

    private ChemicalHatches() {}
    static void register() {}

    private static MachineEntry<MachineDefinition> catalyst(String id, int tier) {
        return OWNER.machine(id, info -> new CatalystHatchPartMachine(info, tier))
                .tier(tier).rotationState(RotationState.ALL).modelProperty(IS_FORMED, false)
                .overlayTieredHullModel(Chemistry.id("block/parts/" + id))
                .tooltips(Component.translatable("gregtech_chemistry.hatch.catalyst"))
                .abilities(CATALYST).allowCoverOnFront(true).register();
    }

    private static MachineEntry<MachineDefinition> membrane(String id, int tier) {
        return OWNER.machine(id, info -> tier == IV ? new SemipermeableMembraneHatch(info) :
                        new AdvancedSemipermeableMembraneHatch(info))
                .tier(tier).rotationState(RotationState.ALL).modelProperty(IS_FORMED, false)
                .overlayTieredHullModel(Chemistry.id("block/parts/" + id))
                .tooltips(Component.translatable("gregtech_chemistry.hatch." + id),
                        Component.translatable("gregtech_chemistry.hatch.dedicated"))
                .register();
    }
}
