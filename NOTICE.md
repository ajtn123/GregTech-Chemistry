# Notices

[GregTech Chemistry](https://github.com/ajtn123/GregTech-Chemistry) is by ajtn123 and contributors.
Its code and data use [LGPL-3.0-only](LICENSE), which adds permissions to [GPL-3.0](LICENSES/GPL-3.0.txt).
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
| `item/` and `machine/ChemicalEquipment` | `api/data/GTOTagPrefix`, `common/data/GTOBlocks` and `GTOItems` | Register chemical forms and shared components through the caller's GT8 registry. |
| `electrochemistry/` and `machine/` | `api/electrochemistry/`, `common/machine/` hatches, electrochemical workstation, fuel cells, steam cracking and purification units | Separate reaction matching, durability, yields, dosing and water quality from the pack's controllers. |
| `recipe/` | `common/data/GTORecipeTypes`, `data/recipe/classified/`, `processing/` and `generated/PetrochemRecipes` | Port the chemical processes to GT8's recipe builder, inject the machine types and reload output, and resolve ingredients through GT materials. |
| `assets/gregtech_chemistry/lang/` | Material name literals in the above Java declarations | English and Simplified Chinese names under the new material and form keys, with additional labels by Chemistry contributors. |

## GregTech CEu and integrations

The [GTOCEuM fork of GregTech CEu](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto)
by the GregTech CEu team and contributors supplies GT8's processing groups, material API, and the
multiblock, hatch and model patterns used by the standalone machines under LGPL-3.0-only.

Chemistry contributors wrote the optional Stellaris and Extra Botany Revived integrations and
associated data. The models and block states refer to installed assets by identifier. The addon
includes no third-party texture sheets, pack-specific artwork or GTOLib sources.

## Build tools

The Gradle wrapper scripts and JAR are by the Gradle authors and distributed under the
[Apache License 2.0](gradle/wrapper/LICENSE). They stay out of the mod JAR.
