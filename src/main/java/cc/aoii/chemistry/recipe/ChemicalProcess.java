// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.GTRecipeTypeBuilder;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.ELECTRIC;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.MULTIBLOCK;

/**
 * Process limits belong to the machine, independently of who supplies the controller, sounds or UI.
 * The external registration path also lets the pack keep its existing viewer categories.
 */
public enum ChemicalProcess {
    ARC_GENERATOR("arc_generator", ELECTRIC, IO.IN, 6, 1, 6, 1),
    BIOCHEMICAL_EXTRACTION("biochemical_extraction", MULTIBLOCK, IO.IN, 1, 6, 2, 1),
    BIOCHEMICAL_REACTION("biochemical_reaction", MULTIBLOCK, IO.IN, 3, 2, 5, 1),
    CHEMICAL_VAPOR_DEPOSITION("chemical_vapor_deposition", MULTIBLOCK, IO.IN, 3, 1, 3, 1),
    CRYSTALLIZATION("crystallization", MULTIBLOCK, IO.IN, 3, 1, 2, 0),
    DEHYDRATOR("dehydrator", ELECTRIC, IO.IN, 2, 6, 2, 2),
    DESULFURIZER("desulfurizer", MULTIBLOCK, IO.IN, 0, 1, 1, 1),
    DIGESTION_TREATMENT("digestion_treatment", MULTIBLOCK, IO.IN, 1, 1, 1, 1),
    DISSOLUTION_TREATMENT("dissolution_treatment", MULTIBLOCK, IO.IN, 2, 2, 2, 1),
    ELECTROPLATING("electrochemical_deposition", MULTIBLOCK, IO.IN, 4, 2, 3, 2),
    EVAPORATION("evaporation", ELECTRIC, IO.IN, 0, 0, 1, 1),
    FLOTATING_BENEFICIATION("flotating_beneficiation", MULTIBLOCK, IO.IN, 2, 0, 2, 1),
    FUEL_CELL_ENERGY_ABSORPTION("fuel_cell_energy_absorption", MULTIBLOCK, IO.IN, 6, 6, 6, 6),
    FUEL_CELL_ENERGY_RELEASE("fuel_cell_energy_release", MULTIBLOCK, IO.OUT, 1, 1, 2, 2),
    FUEL_REFINING("fuel_refining", MULTIBLOCK, IO.IN, 3, 0, 6, 1),
    GAS_COMPRESSOR("gas_compressor", MULTIBLOCK, IO.IN, 0, 0, 1, 1),
    HEAT_EXCHANGER("heat_exchanger", MULTIBLOCK, IO.NONE, 0, 0, 2, 3),
    LIQUEFACTION_FURNACE("liquefaction_furnace", MULTIBLOCK, IO.IN, 1, 0, 0, 1),
    PETROCHEMICAL_PLANT("petrochemical_plant", MULTIBLOCK, IO.IN, 0, 0, 2, 12),
    PHYSICAL_VAPOR_DEPOSITION("physical_vapor_deposition", MULTIBLOCK, IO.IN, 3, 1, 3, 1),
    POLYMERIZATION_REACTOR("polymerization_reactor", MULTIBLOCK, IO.IN, 2, 1, 3, 2),
    RARE_EARTH_CENTRIFUGAL("rare_earth_centrifugal", MULTIBLOCK, IO.IN, 1, 17, 1, 1),
    REACTION_FURNACE("reaction_furnace", MULTIBLOCK, IO.IN, 3, 3, 3, 3),
    STEAM_CRACKING("steam_cracker", MULTIBLOCK, IO.IN, 0, 0, 1, 2),
    VACUUM_DRYING("vacuum_drying", MULTIBLOCK, IO.IN, 0, 9, 1, 2),
    WATER_PURIFICATION_PLANT("water_purification_plant", MULTIBLOCK, IO.NONE, 0, 0, 1, 1),
    WOOD_DISTILLATION("wood_distillation", MULTIBLOCK, IO.IN, 2, 1, 1, 20);

    private final String path;
    private final String group;
    private final IO power;
    private final int inputSlots;
    private final int outputSlots;
    private final int inputTanks;
    private final int outputTanks;

    ChemicalProcess(String path, String group, IO power, int inputSlots, int outputSlots,
                    int inputTanks, int outputTanks) {
        this.path = path;
        this.group = group;
        this.power = power;
        this.inputSlots = inputSlots;
        this.outputSlots = outputSlots;
        this.inputTanks = inputTanks;
        this.outputTanks = outputTanks;
    }

    public GTRecipeTypeBuilder builder(GTRegistrate owner) {
        return builder(owner, path);
    }

    public GTRecipeTypeBuilder builder(GTRegistrate owner, String name) {
        var builder = owner.recipeType(name, group)
                .setMaxIOSize(inputSlots, outputSlots, inputTanks, outputTanks);
        if (power != IO.NONE) builder.setEUIO(power);
        // Aqueous and molten chlorine have identical feeds. The other electrode selects the medium.
        if (this == ELECTROPLATING) builder.onRegister(type -> type.db().enableInputAlternatives());
        if (this == HEAT_EXCHANGER) {
            builder.onRegister(type -> type.getUiLayout().getRecipeUIModifiers().add(HeatExchange.preview()));
        }
        return builder;
    }
}
