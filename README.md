# GregTech Chemistry

GregTech Chemistry adds chemical materials, processes and equipment to Minecraft 26.1.2 on NeoForge.
It requires the [GTOCEuM branch of GregTech Modern 8](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto)
with the [chemistry and generator hooks](https://github.com/ajtn123/GregTech-Modern/blob/26.1.2-gto/src/main/java/com/gregtechceu/gtceu/api/addon/ChemistryProvider.java).
Install the same build on the client and server. The mod ID is `gregtech_chemistry`.

## What runs where

- **GT8 alone** runs its built-in chemical recipes and generator fuels. Removing Chemistry
  restores that recipe pass automatically. Existing worlds have no migration path.
- **GT8 with Chemistry** loads the reaction catalog, 19 base recipe groups and common processes.
  A process plant, heated reactor and electrochemical cell provide 19 processing modes.
  Chemistry registers the casings, glass, components and four catalyst and membrane hatches.
- **With [GTOCEuM Core](https://github.com/ajtn123/GTOCEuM)**, the pack selects specialized controllers
  in place of those three machines. Chemistry defines the layouts, process choices and port rules for
  50 plants. Core supplies its machine IDs, external structure files, UI, research, ingredients and
  progression conditions. Both setups use the same equipment and reaction code.
- **[Mineralogy](https://github.com/ajtn123/GregTech-Mineralogy)** selects natural deposits,
  reservoirs, lakes and atmospheric collection sites independently of Chemistry. GT8 supplies its
  default deposits and three gas collection recipes when Mineralogy is absent.

## Using a Retort

The LV and MV Retorts work with or without Core. Each craft uses a hull, a pump, two heating coils,
two cables and a circuit of the matching tier. The heater and regulator run on EU. The machines
currently share GT8's electric furnace artwork.

Start with **5 calcite dust at 1,300 K and 100 kPa**. Save the two quicklime dust and 1,000 mB of CO₂.
Set the Retort to **500 K and 250 kPa** and feed both products back to recover five calcite dust.
Clear the GT recipe lock before switching directions. Once a line runs, lock the recipe to keep
the same direction even if another feed arrives. Each direction consumes power.

| Feed | Output | Temperature | Absolute pressure | First tier |
| --- | --- | --- | --- | --- |
| 5 calcite dust | 2 quicklime dust + 1,000 mB CO₂ | 1,050–1,600 K | 100–200 kPa | LV |
| 5 magnesite dust | 2 magnesia dust + 1,000 mB CO₂ | 1,255–1,600 K | 100–200 kPa | LV |
| 2 quicklime dust + 1,000 mB CO₂ | 5 calcite dust | 350–650 K | 200–600 kPa | LV |
| 2 magnesia dust + 1,000 mB CO₂ | 5 magnesite dust | 350–650 K | 200–600 kPa | LV |
| 12 sodium bicarbonate dust | 6 soda ash dust + 1,000 mB each of CO₂ and water | 400–700 K | 100–200 kPa | MV |

LV reaches 1,350 K and 300 kPa. MV reaches 1,600 K and 600 kPa. Enter the two settings in the
machine panel. It shows the next batch's base ticks and EU/t before GT modifiers or explains
which limit prevents it. Higher temperature speeds up work and raises power use. Lower pressure
favors decomposition. Higher pressure favors carbonation. The product quantities stay fixed.

Changes apply to the next batch. Adding cold feed or accumulating gas in an output tank leaves
the settings alone. There is no equilibrium simulation. The original reactor and electrolyzer
options remain available while the new routes are being tested.

## Working on Chemistry

| Change | Source |
| --- | --- |
| Compounds, exposure rules, phase extensions and material flags | [material](src/main/java/cc/aoii/chemistry/material) |
| High-pressure gases and energy storage and release phases | [ChemicalPhases](src/main/java/cc/aoii/chemistry/fluid/ChemicalPhases.java) |
| Catalysts and membranes | [ChemicalForms](src/main/java/cc/aoii/chemistry/item/ChemicalForms.java) and [electrochemistry](src/main/java/cc/aoii/chemistry/electrochemistry) |
| GT8 base chemistry | [recipe/base](src/main/java/cc/aoii/chemistry/recipe/base) |
| Formula units, named solutions, balances, equipment options and operating ranges | [reaction](src/main/java/cc/aoii/chemistry/reaction) |
| GT recipe output for the catalog | [ReactionRecipes](src/main/java/cc/aoii/chemistry/recipe/ReactionRecipes.java) |
| Retort registration, controls and batch admission | [Retort](src/main/java/cc/aoii/chemistry/machine/Retort.java), [RetortPanel](src/main/java/cc/aoii/chemistry/machine/RetortPanel.java) and [RetortMachine](src/main/java/cc/aoii/chemistry/machine/RetortMachine.java) |
| Processing limits, shared reactions, fuels and machine selection | [recipe](src/main/java/cc/aoii/chemistry/recipe) |
| Casings, glass, parts, water treatment, wear and cracking | [machine](src/main/java/cc/aoii/chemistry/machine) |
| Multiblock layouts, extensions and port rules | [machine/structure](src/main/java/cc/aoii/chemistry/machine/structure) |
| English and Simplified Chinese names | [lang](src/main/resources/assets/gregtech_chemistry/lang) |

Use existing GT8 materials when they already define a substance. Add new substances through the
material registry so GT8 supplies fluid storage, tags, buckets and models. A recipe group receives
a reload-scoped `RecipeBook`. It can use standard GT8 machines directly or request a `ChemicalProcess`
and skip operations whose controller is unavailable. Groups that need additional ingredients take a
typed `Inputs` interface. Keep pack research, special cleanrooms, heat and vacuum conditions in Core.
The generator pass supplies current fuel values for oxidation recipes on each reload.

### Adding a reaction

1. Define a binding in [InorganicSpecies](src/main/java/cc/aoii/chemistry/reaction/InorganicSpecies.java).
   Give its GT material ID, form, quantity per formula unit and flat composition. GT8 uses 1,000 mB
   per atom for elemental gases. Ammonia takes 3,000 mB of hydrogen and 1,000 mB of nitrogen per
   1,000 mB of product. Formula equality alone never makes grades interchangeable.
2. Declare the allowed feeds and products in [InorganicReactions](src/main/java/cc/aoii/chemistry/reaction/InorganicReactions.java).
   Use `Equation.balance` for a unique positive ratio. Write the split explicitly for a special yield
   such as trona. Both paths validate every atom and charge. `Equation.combine` cancels identical
   intermediates in an explicitly selected chain such as the integrated Solvay furnace route.
3. Assign the permitted equipment, direction, costs, selector and heat or control requirements.
   A reverse route needs its own approval and settings. GT8 copies reactor recipes to large reactors
   and creates distillery cuts from tower recipes. Give competing feeds distinct circuit settings.
4. Run the [reaction tests](src/test/java/cc/aoii/chemistry/reaction). In the pack, update the
   converter's ownership list when replacing a Core builder. The `chemistry_reactions` GameTest
   checks the resulting recipe IDs, the carbonate cycle and the MV gate.

The first catalog covers carbonates, brine, alkalis, acids, the Solvay process, water, nitrogen
chemistry and gas compression. Reactor circuit 3 neutralizes sodium or potassium hydroxide with
hydrochloric acid. Mixer circuit 7 dilutes hydrochloric or sulfuric acid with water. The tower
recovers the acid and solvent. Other recipe groups still use their existing builders.

## Optional integrations

Stellaris uses the GT8 sources for oxygen, hydrogen, oil, diesel and rocket fuel. Chemistry supplies
Blue Liquid and Astrum Liquidus. Registry delegates and aliases keep its tanks, oxygen modules, tags
and lunar chest loot on those same fluids. The pack uses the GT industry routes for fuel and oxygen.
Extra Botany Revived's liquefier uses a dedicated GT material at 1,000 mana per mB. It remains
separate from the industrial liquid mana used in pack recipes.

The mixins are scoped to their respective mods. Check their targets when updating either dependency.
The bytecode tests read the pinned downloads in a pack checkout. In a separate checkout, pass the
JAR paths with `-Dchemistry.stellaris=...` and `-Dchemistry.extra-botany-revived=...` to run those tests.

## Building

Use JDK 25. In a recursive [GTOCEuM](https://github.com/ajtn123/GTOCEuM) checkout,
`.\dev.ps1 build-runtime` builds ModularUI, GregTech and its addons in dependency order.
For an independent build, publish the matching GT8 fork and ModularUI to a local Maven
directory, then run the following command here.

```sh
./gradlew test jar -PworkspaceMaven=/absolute/path/to/local/maven
```

The default repository is `../../local/maven`. The mod JAR is in `build/libs/`.
The tests run without Minecraft. A pack run is still needed to check live registries and machines.

See [NOTICE.md](NOTICE.md) for sources and attribution and [LICENSE](LICENSE) for LGPL-3.0-only.
