# GregTech Chemistry

GregTech Chemistry adds chemical materials, processes and equipment to Minecraft 26.1.2 on NeoForge.
It requires the [GTOCEuM branch of GregTech Modern 8](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto)
with the [material fluid and recipe hooks](https://github.com/ajtn123/GregTech-Modern/commit/f013911b33680b6b3c1fe3462c74bfc2d659634d).
Install the same build on the client and server. The mod ID is `gregtech_chemistry`.

## What runs where

- **With GT8 alone**, Chemistry adds its materials, catalysts, membranes and recipe groups. A process
  plant, heated reactor and catalyst hatch support 13 industrial processes. Each controller uses
  GT8 hatches, casing and power. GT8 supplies the native chemistry chains and world generation.
- **With [GTOCEuM Core](https://github.com/ajtn123/GTOCEuM)**, the pack supplies its specialized
  controllers, research, progression and recipe output. Its machines use Chemistry's process limits,
  components, reaction matching, flow cells and eight water treatment stages. The standalone
  controllers stay disabled. Pack-specific processing and equipment keep their Core IDs.
- **[Mineralogy](https://github.com/ajtn123/GregTech-Mineralogy)** selects natural resources,
  reservoirs, lakes and atmospheric collection sites. Both addons can run independently.

## Working on Chemistry

| Change | Source |
| --- | --- |
| Chemical families, mixtures, gases and material flags | [material](src/main/java/cc/aoii/chemistry/material) |
| High-pressure gases and energy storage and release phases | [ChemicalPhases](src/main/java/cc/aoii/chemistry/fluid/ChemicalPhases.java) |
| Catalysts and membranes | [ChemicalForms](src/main/java/cc/aoii/chemistry/item/ChemicalForms.java) and [electrochemistry](src/main/java/cc/aoii/chemistry/electrochemistry) |
| Processing limits, shared recipes and machine selection | [recipe](src/main/java/cc/aoii/chemistry/recipe) |
| Casings, glass, parts, water treatment, wear and cracking | [machine](src/main/java/cc/aoii/chemistry/machine) |
| English and Simplified Chinese names | [lang](src/main/resources/assets/gregtech_chemistry/lang) |

Use existing GT8 materials when they already define a substance. Add new substances through the
material registry so GT8 supplies fluid storage, tags, buckets and models. A recipe group receives
a reload-scoped `RecipeBook`. It can use standard GT8 machines directly or request a `ChemicalProcess`
and skip operations whose controller is unavailable.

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
