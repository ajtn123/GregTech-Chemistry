// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.recipe;

import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

public final class SteamCracking {
    private SteamCracking() {}

    public static void register(RecipeBook book) {
        var cracker = book.machine(ChemicalProcess.STEAM_CRACKING);
        if (cracker == null) return;
        crack(book, cracker, HeavyFuel, SeverelySteamCrackedHeavyFuel, LightlySteamCrackedHeavyFuel);
        crack(book, cracker, LightFuel, SeverelySteamCrackedLightFuel, LightlySteamCrackedLightFuel);
        crack(book, cracker, Naphtha, SeverelySteamCrackedNaphtha, LightlySteamCrackedNaphtha);
        crack(book, cracker, RefineryGas, SeverelySteamCrackedGas, LightlySteamCrackedGas);
    }

    private static void crack(RecipeBook book, GTRecipeTypeEntry type, MaterialRegistryEntry feed,
                              MaterialRegistryEntry severe, MaterialRegistryEntry light) {
        book.recipe(type, "steam_crack_" + feed.getId().getPath())
                .inputFluids(feed, 1000)
                .outputFluids(severe.getFluid(200), light.getFluid(200))
                .duration(200).EUt(VA[LV]).save(book.output());
    }
}
