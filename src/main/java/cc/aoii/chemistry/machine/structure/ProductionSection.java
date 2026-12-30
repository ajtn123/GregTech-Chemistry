// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine.structure;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import java.util.function.BiFunction;

import static com.gregtechceu.gtceu.api.multiblock.Predicates.controller;

/**
 * Optional complete layouts on GT8 hosts. Keep the old controller coordinate for the paid fitting.
 * The pack places the host immediately in front, leaving the original casings and hatch positions intact.
 */
public enum ProductionSection {
    CRACKING_BANK('~', RefineryStructures::largeCracker),
    PYROLYSIS_SECTION('R', RefineryStructures::crackerHub),
    WASHING_SECTION('H', SeparationStructures::megaBathTank);

    public static final char HOST = '@';
    public final char fitting;
    private final BiFunction<MultiblockMachineDefinition, PlantParts, PlantLayout> factory;

    ProductionSection(char fitting, BiFunction<MultiblockMachineDefinition, PlantParts, PlantLayout> factory) {
        this.fitting = fitting;
        this.factory = factory;
    }

    public PlantLayout layout(MultiblockMachineDefinition host, PlantParts parts) {
        return factory.apply(host, parts).where(HOST, controller(host));
    }
}
