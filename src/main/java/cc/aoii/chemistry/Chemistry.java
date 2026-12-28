// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry;

import cc.aoii.chemistry.fluid.ChemicalPhases;
import cc.aoii.chemistry.integration.stellaris.StellarisIntegration;
import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.machine.ChemicalEquipment;
import cc.aoii.chemistry.material.ChemicalExtensions;
import cc.aoii.chemistry.material.ChemicalMaterials;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@Mod(Chemistry.ID)
public final class Chemistry {
    public static final String ID = "gregtech_chemistry";

    public Chemistry(IEventBus bus) {
        ChemicalMaterials.register();
        ChemicalForms.register();
        ChemicalEquipment.register(!ModList.get().isLoaded("gtoceum_core"));
        bus.addListener(ChemicalExtensions::apply);
        bus.addListener(ChemicalPhases::attach);
        bus.addListener(ChemicalForms::extend);
        if (ModList.get().isLoaded("stellaris")) StellarisIntegration.register(bus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }
}
