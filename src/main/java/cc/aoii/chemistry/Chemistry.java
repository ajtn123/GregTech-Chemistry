// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry;

import brachy.modularui.api.drawable.Text;
import cc.aoii.chemistry.fluid.ChemicalPhases;
import cc.aoii.chemistry.integration.stellaris.StellarisIntegration;
import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.machine.ChemicalEquipment;
import cc.aoii.chemistry.machine.LargeReactorMachine;
import cc.aoii.chemistry.material.ChemicalExtensions;
import cc.aoii.chemistry.material.ChemicalMaterials;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

@Mod(Chemistry.ID)
public final class Chemistry {
    public static final String ID = "gregtech_chemistry";

    public Chemistry(IEventBus bus) {
        ChemicalMaterials.register();
        ChemicalForms.register();
        boolean standalone = !ModList.get().isLoaded("gtoceum_core");
        ChemicalEquipment.register(standalone);
        if (standalone) {
            // GT8 resolves every machine model against the registry, even for blocks absent from the world.
            bus.addListener((AddPackFindersEvent event) -> event.addPackFinders(id("standalone"),
                    PackType.CLIENT_RESOURCES, Component.translatable("pack.gregtech_chemistry.standalone"),
                    PackSource.BUILT_IN, true, Pack.Position.BOTTOM));
            // Core supplies the wet Sifter inlet and combines the lining hint with the plant guide.
            bus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(() -> {
                GTRecipeTypes.SIFTER_RECIPES.get().maxInputs.mergeInt(FluidRecipeCapability.CAP, 1, Math::max);
                GTRecipeTypes.LARGE_CHEMICAL_RECIPES.get().getUiLayout().getRecipeUIModifiers()
                        .add((recipe, widget) -> widget.textComponents.child(
                                Text.of(LargeReactorMachine.liningHint(recipe)).asWidget()));
            }));
        }
        bus.addListener(ChemicalExtensions::apply);
        bus.addListener(ChemicalPhases::attach);
        bus.addListener(ChemicalForms::extend);
        if (ModList.get().isLoaded("stellaris")) StellarisIntegration.register(bus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    public static GTRegistrate registrate() {
        return Registration.OWNER;
    }

    private static final class Registration {
        // The equipment tab already feeds search. Disable Registrate's second insertion before
        // creating any item builders, even when Chemistry loads before GT8 calls getRegistrate().
        static final GTRegistrate OWNER = GTRegistrate.create(ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);
    }
}
