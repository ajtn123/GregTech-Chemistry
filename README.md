# GregTech Chemistry

GregTech Chemistry adds chemical materials, processes and equipment to Minecraft 26.1.2 on NeoForge.
It requires the [GTOCEuM branch of GregTech Modern 8](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto)
with the [chemistry and generator hooks](https://github.com/ajtn123/GregTech-Modern/blob/26.1.2-gto/src/main/java/com/gregtechceu/gtceu/api/addon/ChemistryProvider.java).
Install the same build on the client and server. The mod ID is `gregtech_chemistry`.

## What runs where

- **GT8 alone** runs its built-in chemical recipes and generator fuels. Removing Chemistry
  restores that recipe pass automatically. Existing worlds have no migration path.
- **GT8 with Chemistry** runs the addon's 19 base recipe groups and common processes in GT8's
  usual order. A process plant, heated reactor and electrochemical cell provide 19 processing modes.
  Chemistry registers the casings, glass, components and four catalyst and membrane hatches.
- **With [GTOCEuM Core](https://github.com/ajtn123/GTOCEuM)**, the pack selects specialized controllers
  in place of those three machines. Chemistry defines the layouts, process choices and port rules for
  50 plants. Core supplies its machine IDs, external structure files, UI, research, ingredients and
  progression conditions. Both setups use the same equipment and reaction code.
- **[Mineralogy](https://github.com/ajtn123/GregTech-Mineralogy)** selects natural deposits,
  reservoirs, lakes and atmospheric collection sites independently of Chemistry. GT8 supplies its
  default deposits and three gas collection recipes when Mineralogy is absent.

## Working on Chemistry

| Change | Source |
| --- | --- |
| Compounds, exposure rules, phase extensions and material flags | [material](src/main/java/cc/aoii/chemistry/material) |
| High-pressure gases and energy storage and release phases | [ChemicalPhases](src/main/java/cc/aoii/chemistry/fluid/ChemicalPhases.java) |
| Catalysts and membranes | [ChemicalForms](src/main/java/cc/aoii/chemistry/item/ChemicalForms.java) and [electrochemistry](src/main/java/cc/aoii/chemistry/electrochemistry) |
| GT8 base chemistry | [recipe/base](src/main/java/cc/aoii/chemistry/recipe/base) |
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
