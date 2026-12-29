# Notices

[GregTech Chemistry](https://github.com/ajtn123/GregTech-Chemistry) is by ajtn123 and contributors.
Its code, artwork and data use [LGPL-3.0-only](LICENSE), which adds permissions to [GPL-3.0](LICENSES/GPL-3.0.txt).
The source for each build is the corresponding commit in this repository.

## GregTech Odyssey

Copyright GregTech Odyssey (https://github.com/GregTech-Odyssey)

The adaptations listed here use public Java source from
[GTOCore-Main at 4c4e354d](https://github.com/GregTech-Odyssey/GTOCore-Main/tree/4c4e354d2287be04f1f9ebe92234f104ac60ba3c/src/main/java/com/gtocore)
under the [LGPL at that revision](https://github.com/GregTech-Odyssey/GTOCore-Main/blob/4c4e354d2287be04f1f9ebe92234f104ac60ba3c/LICENSE).
The source paths below are relative to `com.gtocore`. The new packages are under
[`cc.aoii.chemistry`](src/main/java/cc/aoii/chemistry).

| In Chemistry | Original code | Changes |
| --- | --- | --- |
| `material/`, `fluid/`, `block/` | `common/data/material/`, `GTOFluids`, `GTOFluidStorageKey` and `api/data/GTOMaterialFlags` | Split chemical declarations by family. Use deferred GT8 materials, phase bindings and material liquid blocks. |
| `item/` and `machine/ChemicalEquipment` | `api/data/GTOTagPrefix`, `common/data/GTOBlocks` and `GTOItems` | Register chemical forms, casings, glass and parts in Chemistry's GT8 registry. |
| `electrochemistry/` and `machine/` | `api/electrochemistry/`, `common/machine/` hatches, electrochemical workstation, fuel cells, steam cracking and purification units | Separate reaction matching, durability, yields, dosing and water quality from the pack's controllers. |
| `machine/structure/` | `common/data/machines/` | Adapt Java layouts and process choices to shared plant definitions. Fit the leaching and drying upgrades in the base vessels. The pack supplies its own structure files and flotation extension. |
| `recipe/` | `common/data/GTORecipeTypes`, `data/recipe/classified/`, `processing/` and `generated/PetrochemRecipes` | Port the chemical processes to GT8's recipe builder, inject the machine types and reload output, and resolve ingredients through GT materials. |
| `reaction/InorganicReactions` | `data/recipe/MiscRecipe`, `data/recipe/processing/PlatGroupMetals`, `data/recipe/classified/GasCompressor` and `data/recipe/classified/ReactionFurnace` | Retain gas compression, magnesite roasting and the formate route to formic acid, including their circuit selections and costs. |
| `reaction/PhaseChanges` and `recipe/Heating` | `data/recipe/classified/Vacuum` and `FluidHeater` | Express cooling and heating as explicit phase, pressure and purity grades. Preserve both cleanroom requirements and the rhenium charge. Bind the industrial casts, hot ingots, casings and coolant cells only in the pack. |
| `reaction/HighTemperatureReactions`, `reaction/TriniumReactions` and `reaction/PackFurnace` | `data/recipe/classified/` loaders `ReactionFurnace` and `ChemicaRreactor` | Preserve coil and power requirements for heated workpieces. Reconcile trinium, actinium and borocarbide charges with the materials. Keep isotope and plasma grades distinct. |
| `reaction/HeatRecovery` and `recipe/HeatExchange` | `data/recipe/classified/HeatExchanger` | Separate the returned coolant from the two alternative steam grades. Preserve charge size, heat and cycle time. |
| `reaction/SolutionBlends`, `reaction/ProcessBlends`, `reaction/PowderBlends`, `reaction/SpecialtyAlloys`, `reaction/AdvancedBlends` and `reaction/PackBlends` | `data/recipe/classified/Mixer` | Separate measured mixtures from balanced powders and solutions. Account for acid dilution, cerium sulfate, quarter dusts, gravity, fluid grades and moss consumption. |
| `reaction/FuelBlends` and `recipe/FuelRefining` | `data/recipe/classified/FuelRefining` and `Mixer` | Keep the twelve heated refinery charges and cryogenic fuel mixer. Use Blue Ice in the pack. |
| `reaction/BrineReactions` | `data/recipe/processing/BrineRecipes` and `data/recipe/classified/` loaders `Distillery`, `ChemicaRreactor` and `Centrifuge` | Preserve brine and iodide yields and identify the streams with unspecified composition. |
| `reaction/IndustrialCentrifuges` | `data/recipe/classified/Centrifuge` | Keep the gas, solution and dust separations. Match the Jupiter ammonia output to its registered 16 parts. Account for discarded plasma in the pack's sterile separation. |
| `reaction/Leaching` | `data/recipe/classified/DissolutionTreatment` | Move all five batches into the catalog. Resolve the cosmic dust and bedrock feeds through pack keys. |
| `reaction/RefineryFinishing` and `reaction/ResinFeedstocks` | `data/recipe/classified/` loaders `DigestionTeatment`, `Cracking`, `Mixer`, `Dehydrator` and `ChemicaRreactor` | Split the mixed loader by machine. Retain the plasma phase, cut order, cleanrooms, consumed supports and reusable feeds across Radox, fuel, flotation and urethane processing. |
| `reaction/SeparationReactions` and `reaction/SolutionReactions` | `data/recipe/processing/StoneDustProcess`, `data/recipe/classified/Mixer` and `Dehydrator` | Retain the mineral, dissolution and drying quantities and add filtration and solvent recovery alternatives. |
| `reaction/MetallurgyReactions` | `data/recipe/processing/StoneDustProcess` and `data/recipe/classified/ChemicaRreactor` | Express red slurry, sulfate exchange and titanium halides as catalog routes with an explicit water loss. |
| `reaction/ElectrolysisReactions` and `recipe/Electrolysis` | `data/recipe/classified/Electrolyzer` and `data/recipe/processing/` loaders `NaquadahProcess`, `StoneDustProcess` and `Lanthanidetreatment` | Express separations in GT8 formula units, balance the trinium and aluminum charges and bind the pack workpieces by their registered keys. |
| `reaction/NaquadahReactions` and `recipe/NaquadahProcessing` | `data/recipe/processing/NaquadahProcess`, `data/recipe/classified/ChemicalBath` and `data/recipe/classified/ChemicaRreactor` | Share isotope-specific furnace charges, separate measured trace yields and balance the halide reagents. |
| `reaction/PlatinumReactions` | `data/recipe/processing/PlatGroupMetals` and `data/recipe/classified/ReactionFurnace` | Unify the sludge routes, model the industrial separation yields and reconcile the palladium, rhodium, osmium and ruthenium batches. |
| `reaction/OrganicSpecies`, `reaction/PetroleumReactions` and `reaction/PetroleumFractions` | `data/recipe/classified/ChemicaRreactor`, `Desulfurizer`, `PetrochemicalPlant` and `data/recipe/generated/PetrochemRecipes` | Share industrial sulfur recovery rates, cracking grades, direct refining and ordered fuel fractions. |
| `reaction/IndustrialSalts`, `reaction/FurnaceCompounds` and `reaction/OreRoasting` | `data/recipe/classified/ChemicaRreactor` and `ReactionFurnace` | Balance reagent and water quantities, align ammonium chloride with GT8 and distinguish ore, gem and dust yields. |
| `reaction/CeramicFeedstocks`, `reaction/CeramicReactions` and `reaction/BoardReactions` | `data/recipe/classified/` loaders `ChemicaRreactor`, `Mixer`, `ReactionFurnace` and `Dehydrator` | Balance ceramic and reagent charges, account for spent supports and generate both circuit board etchants at the required cleanroom grade. |
| `reaction/MineralProcessing`, `reaction/ResidueSeparation` and `reaction/PackMinerals` | `data/recipe/processing/StoneDustProcess`, `Lanthanidetreatment` and `data/recipe/classified/` loaders `Centrifuge`, `DigestionTeatment`, `Dehydrator`, `ReactionFurnace`, `ChemicalBath` and `ChemicaRreactor` | Parameterize ore grades, magnetic fractions and oxide yields. Check both gas directions before adding their spent catalyst. Resolve pack minerals and workpieces through registered keys. |
| `reaction/CrystalReactions` and `recipe/CrystalGrowth` | `data/recipe/classified/Crystallization` | Preserve the sixteen growth charges as measured yields. Resolve two optional items and the Law Cleanroom through the pack. |
| `reaction/FlotationFeed` and `recipe/Flotation` | `data/recipe/classified/FlotatingBeneficiation` | Keep the thirteen original turpentine charges. Integrations can supply extra treatments when building a catalog. The later glycol and liquid collector recipes remain in Core. |
| `reaction/DryingReactions`, `recipe/Dehydration` and `recipe/VacuumDrying` | `data/recipe/classified/Dehydrator` and `VacuumDrying` | Group solid fractions per charge, retain independent residue chances and recover water from polyimide and ether production. |
| `reaction/PowderBlends` | `data/recipe/classified/Mixer` | Use exact powder ratios, retain specialist catalyst yields and apply the industrial heated tin route in the pack. |
| `reaction/Fractionation` and `reaction/Blending` | `data/recipe/MiscRecipe` and `data/recipe/classified/` loaders `Fermenting`, `Distillery` and `Mixer` | Keep the fermentation selector, specialist still cuts, prepared coolant and industrial fuel grades. |
| `reaction/PolymerReactions`, `reaction/ResinReactions`, `reaction/EngineeringPolymers` and `reaction/SpecialtyPolymers` | `data/recipe/MiscRecipe` and `data/recipe/classified/PolymerizationReactor` | Share polymerization charges and early heat, rod and selector choices. Keep specialist cleanrooms and add an air option for polystyrene. |
| `reaction/OrganicReactions`, `reaction/ReactorFeeds`, `reaction/Chlorosilanes`, `reaction/AromaticReactions` and `reaction/ResinReactions` | `data/recipe/MiscRecipe`, `data/recipe/processing/NewResearchSystem` and `data/recipe/classified/ChemicaRreactor` | Keep the industrial carrier cycle, catalyst charges, circuits and costs. Define shared chlorine, aromatic and silicone balances. |
| `reaction/OrganicReactions` | `data/recipe/classified/ArcFurnace` | Make the coke charge for the reusable peroxide bath available in both installations. |
| `recipe/StandaloneCatalysts` | `data/recipe/generated/GTOPartsRecipeHandler`, `data/recipe/classified/Assembler` and `data/recipe/classified/ArcFurnace` | Supply catalyst bases, supported dusts and the nanotube precursor conversion when Core is absent. |
| `reaction/SolventReactions` and `reaction/OrganicIntermediates` | `data/recipe/classified/ChemicaRreactor` | Balance the oxide, amine, terpene and imide families. Correct the hydride, terephthalate and sulfonate formulas. Add two ester recovery directions and a third methanol selector. |
| `reaction/HalogenIntermediates` | `data/recipe/classified/ChemicaRreactor` | Share the halide and tetrafluoroborate reactions. Preserve spent supports, catalysts, selectors and the cleanroom gate. |
| `reaction/FlowElectrolytes`, `reaction/SoapReactions` and `reaction/HydrideReactions` | `data/recipe/classified/ChemicaRreactor` | Preserve the discharged electrolyte grades, soap and glycerol recovery, and the hydride and borane charges. |
| `reaction/AromaticFeedstocks`, `reaction/DieneReactions`, `reaction/HydroxylamineSalts` and `reaction/CyanideReactions` | `data/recipe/classified/ChemicaRreactor` | Preserve charges, returns, selectors and reactor sizes for hydrocarbon feeds and nitrogen salts. |
| `reaction/IndustrialBaths` | `data/recipe/classified/ChemicalBath` | Preserve rock, dye, frame and wafer forms, workpiece costs, cleanroom gates and liquid returns. |
| `reaction/MembraneFeedstocks` and `reaction/MembranePolymers` | `data/recipe/processing/MembraneMaterialRecipes` | Keep membrane feedstocks, grades, polymerization settings, circuits, cleanroom and coil requirements. Bind the gold and silver premix to the pack's bath, account for dilution and disable automatic decomposition. |
| `reaction/AutoclaveReactions` | `data/recipe/classified/Autoclave` | Retain the original product rolls, workpiece grades, selectors and costs. |
| `reaction/DepositionReactions` | `data/recipe/classified/ChemicalVaporDepositio` | Preserve foil and plate forms, substrate requirements and plasma grades. |
| `reaction/BiochemicalBatches` | `data/recipe/classified/BiochemicaReaction` and `data/recipe/processing/MembraneMaterialRecipes` | Keep the industrial item and fluid charges, reusable tools and machine gates. |
| `reaction/MetalFeedstocks`, `reaction/OxidationReactions`, `reaction/OrganicCondensations` and `reaction/TetraceneReactions` | `data/recipe/classified/ChemicaRreactor` | Keep the metal and polymer feedstock grades, reagent returns and large reactor requirements. |
| `reaction/RareEarthReactions`, `reaction/RareEarthLeaching`, `reaction/RareEarthReagents` and `reaction/ResinColumn` | `data/recipe/processing/Lanthanidetreatment` and `data/recipe/classified/` loaders `ReactionFurnace` and `PolymerizationReactor` | Preserve metal selection, resin cycles, engraving gates, chloride separation and ordered chance outputs. Balance oxalic acid production, cerium oxalate and oxide reduction. |
| `reaction/ElectrodeReactions`, `recipe/Electroplating` and `electrochemistry/` | `data/recipe/classified/ElectroPlating` and `api/electrochemistry/` | Separate ion transfers from GT8 data, normalize gas and dust quantities, validate membrane transport and add a molten-salt chlorine electrode. |
| `assets/gregtech_chemistry/lang/` | Material name literals in the above Java declarations | English and Simplified Chinese names under the new material and form keys, with additional labels by Chemistry contributors. |

## GregTech CEu and integrations

The GregTech CEu team and contributors provide the [GT8 material recipe handlers](https://github.com/ajtn123/GregTech-Modern/tree/f013911b33680b6b3c1fe3462c74bfc2d659634d/src/main/java/com/gregtechceu/gtceu/data/recipe/generated)
under LGPL-3.0-only. `recipe/MaterialTreatments` binds the material properties and grades
at each reload. `reaction/MaterialDecomposition` adapts `DecompositionRecipeHandler`
with exact dust reduction and bounded costs. `reaction/MaterialPhases` adapts the
crystallization and cooling rules in `MaterialRecipeHandler` and records water and helium
losses. `reaction/MaterialSeparation` adapts `OreRecipeHandler` with distinct feed grades,
ordered slots and independent byproduct rolls.

The remaining base processing groups and common recipes in [recipe/base](src/main/java/cc/aoii/chemistry/recipe/base)
adapt the [native chemical recipes](https://github.com/ajtn123/GregTech-Modern/tree/f013911b33680b6b3c1fe3462c74bfc2d659634d/src/main/java/com/gregtechceu/gtceu/data/recipe/serialized/chemistry)
by the GregTech CEu team and contributors under LGPL-3.0-only. Chemistry maintains its own entry point and
implementations. The original sources remain the standalone fallback in GT8. The material units
and native route parameters in [the reaction catalog](src/main/java/cc/aoii/chemistry/reaction)
also draw on these recipes. Chemistry derives the amounts from balanced equations and adds
explicit equipment options for heating, cooling and separation. The electrolyzer programs also
adapt `SeparationRecipes`, `NuclearRecipes` and `PlatGroupMetalsRecipes` from that revision,
including the vanilla feed items and probabilistic gallium output. The furnace and chloride steps
in [MetallurgyReactions](src/main/java/cc/aoii/chemistry/reaction/MetallurgyReactions.java)
adapt `TitaniumRecipes` from that revision, correcting the off-gas and rutile amount.
[BauxiteReactions](src/main/java/cc/aoii/chemistry/reaction/BauxiteReactions.java) adapts its
two slurry grades, cracker, digestion, slag and sludge recoveries, including the separate gallium rolls.
[BathReactions](src/main/java/cc/aoii/chemistry/reaction/BathReactions.java) adapts the fixed
paper, concrete, tungsten and quench recipes from `ChemicalBathRecipes`, with explicit water losses.
[GasolineReactions](src/main/java/cc/aoii/chemistry/reaction/GasolineReactions.java) and
[AntidoteIntermediates](src/main/java/cc/aoii/chemistry/reaction/AntidoteIntermediates.java)
adapt the fuel and antidote charges from `FuelRecipeChains` and `AntidoteRecipes` at the same revision.
[GrowthMediumReactions](src/main/java/cc/aoii/chemistry/reaction/GrowthMediumReactions.java)
preserves the game ingredients, sterile rooms and machine settings of `GrowthMediumRecipes`.
[BreweryReactions](src/main/java/cc/aoii/chemistry/reaction/BreweryReactions.java) adapts
the fixed brewery charges from `BrewingRecipes` and `GrowthMediumRecipes` at that revision.
[ReactorItems](src/main/java/cc/aoii/chemistry/reaction/ReactorItems.java) and the carbon
oxide pair adapt `ReactorRecipes`. Both installations with Chemistry use the formate sequence
from GregTech Odyssey in place of the direct formic acid recipe from `AntidoteRecipes`.
The four sludge treatment and separation routes in
[RareEarthReactions](src/main/java/cc/aoii/chemistry/reaction/RareEarthReactions.java)
adapt `RareEarthRecipes` from the same GregTech CEu revision.
[NaquadahReactions](src/main/java/cc/aoii/chemistry/reaction/NaquadahReactions.java)
adapts `NaquadahRecipes` from that revision. The direct split and two centrifuge shortcuts
are available in the standalone catalog. Both installations share four blast furnace routes.
[PlatinumReactions](src/main/java/cc/aoii/chemistry/reaction/PlatinumReactions.java)
also adapts `PlatGroupMetalsRecipes` from that revision. It keeps the six complementary
native paths and uses the industrial parameters where the two sources overlap.
[PetroleumReactions](src/main/java/cc/aoii/chemistry/reaction/PetroleumReactions.java) and
[PetroleumFractions](src/main/java/cc/aoii/chemistry/reaction/PetroleumFractions.java)
also adapt the GregTech CEu `PetrochemRecipes` loader from that revision. Chemistry retains
the cracking ratios and cut order, including exact carbon fractions, and consolidates four
overlapping sulfur treatments with the industrial versions.
[PolymerReactions](src/main/java/cc/aoii/chemistry/reaction/PolymerReactions.java),
[ResinReactions](src/main/java/cc/aoii/chemistry/reaction/ResinReactions.java) and
[EngineeringPolymers](src/main/java/cc/aoii/chemistry/reaction/EngineeringPolymers.java)
adapt the GregTech CEu `PolymerRecipes` and `ReactorRecipes` loaders. They group the
small and bulk charges, account for spent additives and adjust acid, oxygen, hydrogen
and water quantities for the registered formulas.
[OrganicReactions](src/main/java/cc/aoii/chemistry/reaction/OrganicReactions.java),
[ReactorFeeds](src/main/java/cc/aoii/chemistry/reaction/ReactorFeeds.java),
[AromaticReactions](src/main/java/cc/aoii/chemistry/reaction/AromaticReactions.java),
[Chlorosilanes](src/main/java/cc/aoii/chemistry/reaction/Chlorosilanes.java) and
[MetallurgyReactions](src/main/java/cc/aoii/chemistry/reaction/MetallurgyReactions.java)
adapt `AcidRecipes`, `ReactorRecipes`, `AntidoteRecipes` and `LCRCombined` from GregTech CEu.
They derive combined routes from the individual stages, retain the fuel ash fractions and
indium grades, and add selectable reverse reactions and chamber settings.
[Fractionation](src/main/java/cc/aoii/chemistry/reaction/Fractionation.java) and
[Blending](src/main/java/cc/aoii/chemistry/reaction/Blending.java) adapt the GregTech CEu
`DistillationRecipes`, `ChemistryRecipes`, `MixerRecipes` and `LCRCombined` loaders.
They retain tower-only air separation, align shared routes with the pack and express bulk
diesel charges as multiples of the Mixer formulas.
[PowderBlends](src/main/java/cc/aoii/chemistry/reaction/PowderBlends.java) adapts the remaining
machine recipes from `MixerRecipes`. The brass and bronze hand crafts remain in the original loader.
[GemSlurries](src/main/java/cc/aoii/chemistry/reaction/GemSlurries.java) shares the three mineral
and two crushed grade choices from GregTech CEu's `GemSlurryRecipes` with their original trace yields.
The remaining centrifuge and extractor recipes from `SeparationRecipes` are in
[BulkSeparation](src/main/java/cc/aoii/chemistry/reaction/BulkSeparation.java),
[Extraction](src/main/java/cc/aoii/chemistry/reaction/Extraction.java),
[IsotopeSelection](src/main/java/cc/aoii/chemistry/reaction/IsotopeSelection.java),
`PowderBlends` and `Blending`. They retain the item grades, exact fractional chances and costs.

[ReactorCrafts](src/main/java/cc/aoii/chemistry/recipe/ReactorCrafts.java) uses the GregTech CEu
team's tiered component assignments from [MetaTileEntityLoader and GTCraftingComponents](https://github.com/ajtn123/GregTech-Modern/tree/f013911b33680b6b3c1fe3462c74bfc2d659634d/src/main/java/com/gregtechceu/gtceu/data/recipe)
under LGPL-3.0-only. Chemistry changes the hand pattern and adds a four-machine Assembler batch.
Its MV large controller and [LargeReactorMachine](src/main/java/cc/aoii/chemistry/machine/LargeReactorMachine.java)
adapt the large craft and [GTMultiMachines reactor pattern](https://github.com/ajtn123/GregTech-Modern/blob/f013911b33680b6b3c1fe3462c74bfc2d659634d/src/main/java/com/gregtechceu/gtceu/common/data/machines/GTMultiMachines.java)
from that revision. The steel variant adds a restricted recipe set, shared wall count, a
four-batch modifier and an in-place PTFE upgrade.

The [GTOCEuM fork of GregTech CEu](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto)
by the GregTech CEu team and contributors supplies the material API and the multiblock, hatch and
model templates used by the equipment under LGPL-3.0-only. The Retort, Compact Evaporator,
Filter Press and Compact Gas Compressor reference GT8 electric furnace, distillery, extractor
and compressor model parts at runtime.

Chemistry contributors wrote the optional Stellaris and Extra Botany Revived integrations and
associated data. The addon includes no GregTech Odyssey textures, external structure files or GTOLib sources.

## GTOCEuM artwork

Copyright (c) 2026 aoi

The author supplies the original equipment and fluid sprites, hatch overlays, animations and companion
maps under LGPL-3.0-only. They were rendered from the
[GTOCEuM drawing code](https://github.com/ajtn123/GTOCEuM/tree/df2c5355fa4b7f30d19d5db9c53b9db7c2a32f8f/core/src/artwork/java/dev/gtoceum/artwork).
Other models can refer to installed GT8 and Minecraft assets by identifier.

## Build tools

The Gradle wrapper scripts and JAR are by the Gradle authors and distributed under the
[Apache License 2.0](gradle/wrapper/LICENSE). They stay out of the mod JAR.
