// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine.water;

import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.common.data.GTItems;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

import static cc.aoii.chemistry.machine.ChemicalEquipment.Component.*;
import static cc.aoii.chemistry.material.WaterTreatment.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class TreatmentSupplies {
    private static final List<DyeColor> SPECTRUM = List.of(DyeColor.RED, DyeColor.ORANGE, DyeColor.BROWN,
            DyeColor.YELLOW, DyeColor.GREEN, DyeColor.CYAN, DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA,
            DyeColor.PINK);

    private TreatmentSupplies() {}

    public static Fluid grade(int number) {
        return (switch (number) {
            case 1 -> FilteredSater;
            case 2 -> OzoneWater;
            case 3 -> FlocculentWater;
            case 4 -> PHNeutralWater;
            case 5 -> ExtremeTemperatureWater;
            case 6 -> ElectricEquilibriumWater;
            case 7 -> DegassedWater;
            case 8 -> BaryonicPerfectionWater;
            default -> throw new IllegalArgumentException("Unknown water grade " + number);
        }).getFluid();
    }

    public static List<Item> catalysts() {
        return List.of(UP_QUARK_RELEASING_CATALYST.entry.get(), DOWN_QUARK_RELEASING_CATALYST.entry.get(),
                STRANGE_QUARK_RELEASING_CATALYST.entry.get(), CHARM_QUARK_RELEASING_CATALYST.entry.get(),
                BOTTOM_QUARK_RELEASING_CATALYST.entry.get(), TOP_QUARK_RELEASING_CATALYST.entry.get());
    }

    public static Item spentCatalyst() {
        return UNALIGNED_QUARK_RELEASING_CATALYST.entry.get();
    }

    public static int nextLens(int current) {
        return (current + 1) % SPECTRUM.size();
    }

    public static Item lens(int index) {
        return GTItems.GLASS_LENSES.get(SPECTRUM.get(index)).get();
    }

    public static FluidStack degassingFluid(int signal) {
        return switch (signal) {
            case 0 -> Helium.getFluid(FluidStorageKeys.LIQUID, 10_000);
            case 1 -> Helium.getFluid(10_000);
            case 2 -> SamariumIronArsenicOxide.getFluid(1_000);
            case 3 -> Neon.getFluid(8_000);
            case 4 -> IndiumTinBariumTitaniumCuprate.getFluid(1_000);
            case 5 -> Argon.getFluid(6_000);
            case 6 -> UraniumRhodiumDinaquadide.getFluid(1_000);
            case 7 -> Krypton.getFluid(4_000);
            case 8 -> EnrichedNaquadahTriniumEuropiumDuranide.getFluid(1_000);
            case 9 -> Xenon.getFluid(2_000);
            case 10 -> RutheniumTriniumAmericiumNeutronate.getFluid(1_000);
            case 12, 14 -> FluidStack.EMPTY;
            default -> Neutronium.getFluid(2_000);
        };
    }
}
