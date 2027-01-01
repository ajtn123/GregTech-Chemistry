# GregTech Chemistry

GregTech Chemistry adds chemical materials, processes and equipment to Minecraft 26.1.2 on NeoForge.
It requires the [GTOCEuM branch of GregTech Modern 8](https://github.com/ajtn123/GregTech-Modern/tree/26.1.2-gto)
with the [chemistry and generator hooks](https://github.com/ajtn123/GregTech-Modern/blob/26.1.2-gto/src/main/java/com/gregtechceu/gtceu/api/addon/ChemistryProvider.java)
including `ChemistryProvider.addReactorCrafts`, `GTRecipe.WAIT_FOR_OUTPUTS`, `RecipeDB.enableInputAlternatives()` and
`MultiblockPartMachine.isExclusiveTo`.
Build the pinned GT8 revision before compiling Chemistry.
Install the same build on the client and server. The mod ID is `gregtech_chemistry`.

## What runs where

- **GT8 alone** runs its built-in chemical recipes and generator fuels. Removing Chemistry
  restores that recipe pass automatically. Existing worlds have no migration path.
- **GT8 with Chemistry** loads the reaction catalog, eight base recipe groups and common processes.
  A process plant, heated reactor and electrochemical cell provide 19 processing modes.
  Chemistry also registers Retorts, Compact Evaporators, Filter Presses, Compact Gas Compressors,
  casings, glass, components and four catalyst and membrane hatches.
- **With [GTOCEuM Core](https://github.com/ajtn123/GTOCEuM)**, the pack selects specialized controllers
  in place of those three machines. Chemistry defines the layouts, process choices and port rules for
  40 dedicated plants and [three production sections](src/main/java/cc/aoii/chemistry/machine/structure/ProductionSection.java).
  The GT8 Cracking Unit can take a large cracking bank or a cracking and pyrolysis hub.
  The Large Chemical Bath can take a high-capacity washing section.
  Core supplies its machine IDs, external structure files, UI, research, ingredients and
  progression conditions. Both setups use the same equipment and reaction code.
- **[Mineralogy](https://github.com/ajtn123/GregTech-Mineralogy)** selects natural deposits,
  reservoirs, lakes and atmospheric collection sites independently of Chemistry. GT8 supplies its
  default deposits and three gas collection recipes when Mineralogy is absent.

## Building Chemical Reactors

Each enabled single-block Chemical Reactor takes one of each of six parts. Use the reactor
tier's materials in a two-column crafting grid. Core supplies the ULV reactor and motor.

| Left | Right |
| --- | --- |
| Glass or fluid pipe | Rotor |
| Single cable | Electric motor |
| Circuit | Machine hull |

Use a glass block at ULV, LV and MV. ULV requires plain glass. From HV onward use the tier's
reactor pipe. For a production line, the Assembler makes **four reactors with two circuits**
and four of each remaining part. It takes 400 ticks at the reactor tier's recipe voltage
before overclocking. Four hand crafts take four circuits.

GT8 values the single reactor's hardware for recycling. Core derives a dismantling recipe
from the Assembler batch, so four reactors together refund two universal circuits. GT8 alone
keeps its original nine-slot hand craft and HV large controller.

## Building a Large Chemical Reactor

At MV, craft the controller with two MV circuits, an MV hull and motor, a steel rotor and two
normal steel fluid pipes. Put the rotor between the circuits, the motor between the pipes and
the hull below the motor. The 3×3×3 reactor can stay in place as you upgrade it.

1. Start with a Steel Pipe Casing at the center and one heating coil touching the pipe.
   Use at least ten Solid Machine Casings around them. Install the controller, energy, ports
   for the recipe and a maintenance hatch when required.
2. Look for **Steel or PTFE** on large reactor recipes. Steel supports 59 ordinary recipes
   for carbonates, Solvay processing, carbon oxides, cracking, fuel cleanup, methanol and
   polyethylene. Sixteen accept setpoints up to 1,400 K and 300 kPa within the recipe's range.
   The installed coil supplies thermal contact for heated recipes.
3. Steel runs up to four copies together at the selected batch's power per copy. For example,
   20 magnesite dust, an MV energy hatch and enough output space allow one run to make eight
   magnesia dust and 4,000 mB of carbon dioxide. GT batch mode can group successive runs.
4. For all large recipes and perfect overclocking, replace the center pipe with a PTFE Pipe
   Casing and every steel wall block with a Chemically Inert PTFE Machine Casing. Keep the ports and coil.
   The **K** panel counts remaining steel and identifies an exposed center pipe. The lined
   limit is 1,600 K and 600 kPa. A lower-rated coil still limits temperature.

A running job remembers its paid conditions. Removing a required lining holds it until you
complete the repair. A blocked outlet holds all products together. New settings apply to
the next batch. Making PTFE in a single-block reactor remains available before relining.

## Setting a reactor

Open **K** on the left of a Chemical Reactor or Large Chemical Reactor. The fields set the next
batch's temperature in kelvin and absolute pressure in kPa. Leave either value at **0** to select
the fastest supported point on that axis. The listed time and power apply at the full operating
point. A steel vessel can have a slower automatic setting. Fixed recipes ignore both fields.

The single-block tiers share 37 adjustable programs. The lined controller runs all 37 and ten more.
The normal voltage requirement, catalyst, circuit and recipe lock still apply. For a reversible
reaction, choose the desired feeds and circuit, then lock the recipe. Changing the controls cannot
reverse the reaction. When a setting falls outside the window, the controller leaves the feed in place.

For example, put five calcite dusts and circuit 1 in an LV reactor. At 1,050 K and 200 kPa,
one charge takes 300 ticks at 15 EU/t. Automatic control chooses 1,600 K and 100 kPa for 200 ticks
at 30 EU/t. Both settings yield two quicklime dusts and 1,000 mB of carbon dioxide. The preview
quotes the base cost before overclocking. A change made while the first batch runs applies to the
next one, even after a save and reload.

## Running independent chambers

In GTOCEuM the Chemical Plant runs Large Chemical Reactor recipes. Its LuV controller still needs
chemical plant environment control research. The 12 inner pipes can all be PTFE. Replace one or
two with a High-Pressure Pipe Casing to add chambers. The Parallel Hatch changes how many batches
can run together. It never unlocks another chamber.

| Chamber button | Paint for dedicated material ports | High-pressure pipes required |
| --- | --- | ---: |
| A | Blue | 0 |
| B | Orange | 0 |
| C | Lime | 1 |
| D | Purple | 2 |

Select a letter to pause, enable or configure that chamber. It takes ingredients from its own
color first and uses unpainted ports for the remainder. Each chamber has separate switches for
shared inputs and shared outputs. Cyan marks a pressure reservoir. Other colors are disconnected. Use one color on both the item
bus and fluid hatch of an isolated line. Power remains common. Feed recycled products back with pipes.

An unlocked chamber starts only when its inputs identify one recipe. To choose between several,
pause the chamber, supply its ingredients and press **Lock / next** until you see the right recipe.
The first press during production locks the current batch. **Auto** clears the lock. Each direction
is a separate recipe. A missing lock target waits until the recipe returns or you clear it.

In the pack, hover **Reactor settings** on either reactor recipe in JEI to see its operating range
and automatic settings with full coils. In a chamber, check the **Next** lines for the direction,
actual targets, guaranteed output and cost of one batch before discounts, overclocking and parallel
work. The preview uses the installed coils. A locked program keeps its preview even when paused
or empty. **Auto temperature and pressure** resets both targets while keeping the lock.

The default limit is one batch per chamber. The Chemical Plant's total allowance is the larger of the installed
chamber count and the Parallel Hatch setting. For example, a four-chamber plant with a hatch set
to 15 can request 4, 1, 8 and 2 batches if its hatches, pressure supply and power can sustain them.
GT applies the coil discount and overclocks before each job reserves its final EU/t.

| Adjustable reaction | Temperature | Absolute pressure | Faster at |
| --- | ---: | ---: | --- |
| Calcite to quicklime | 1,050–1,600 K | 100–200 kPa | Low pressure |
| Magnesite to magnesia | 1,255–1,600 K | 100–200 kPa | Low pressure |
| Either reverse carbonation | 350–650 K | 200–600 kPa | High pressure |
| Sodium bicarbonate from salt | 293–350 K | 200–600 kPa | High pressure |
| Ammonia recovery from ammonium chloride | 373–480 K | 100–200 kPa | Low pressure |
| Five hydrogen treatments for sulfur removal | 480–680 K | 300–600 kPa | High pressure |
| Polyethylene with air or oxygen | 600–800 K | 100–600 kPa | High pressure |
| PVC with oxygen | 700–900 K | 100–600 kPa | High pressure |
| PVC with air, PTFE and polyvinyl acetate | 500–700 K | 100–600 kPa | High pressure |
| Bulk addition with titanium tetrachloride | 650–850 K | 300–600 kPa | High pressure |
| Methane from synthesis gas | 480–760 K | 300–600 kPa | High pressure |
| Steam reforming | 900–1,250 K | 100–200 kPa | Low pressure |
| Methanol from either carbon oxide or elemental feeds | 480–620 K | 300–600 kPa | High pressure |
| Methyl acetate, ethyl acrylate and dimethyl terephthalate | 360–520 K | 100–350 kPa | Low pressure |
| Hydrolysis of those three esters | 320–420 K | 200–500 kPa | High pressure |
| Ethylene oxide | 440–570 K | 200–500 kPa | High pressure |
| Ethylene glycol and isopropyl alcohol | 340–480 K | 200–500 kPa | High pressure |
| Diethylene glycol | 420–560 K | 100–300 kPa | Low pressure |
| Ethanolamine | 350–510 K | 300–600 kPa | High pressure |
| Peroxide carrier hydrogenation | 330–410 K | 300–600 kPa | High pressure |
| Peroxide and carrier recovery | 300–370 K | 100–350 kPa | High pressure |
| Dinitrogen tetroxide from nitrogen dioxide | 293–340 K | 250–600 kPa | **Low temperature** and high pressure |
| Nitrogen dioxide from dinitrogen tetroxide | 360–510 K | 100–200 kPa | Low pressure |

Enter **0** on either control for its fastest setting without a vacuum pump. The installed coils
limit temperature. Dinitrogen tetroxide forms fastest at 293 K. All other adjustable programs
favor the warm end of their range. Faster batches draw more EU per tick. Other recipes
use their own fixed conditions. Changes apply at the next start. Feeding cold material or filling a
product tank never changes a running batch's temperature, pressure or direction.

A full outlet holds the finished batch, including every rolled product, without drawing more power.
The chamber tries again when its destination has space. Pausing, unloading or removing a pipe upgrade
preserves the job in the same slot. Restore the pipe to resume. Keep the controller in place.

### Linking chambers in the Chemical Complex

The Complex starts with **A–H**. A UV Thread Hatch adds I–L. A UHV or higher Thread Hatch
opens the entire rear bank through P. Removing the hatch holds the affected jobs at their
current progress. The total parallel allowance is the larger of the installed chamber count
and the coil allowance, which doubles every 900 K.

Measure depth straight back from the controller face. Use the same paint on all dedicated
ports for a chamber. Unpainted ports are shared when enabled. Cyan still supplies pressure.

| Depth | Blue | Orange | Lime | Purple | Red | Yellow | Green | Magenta |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 0–5 | A | B | C | D | E | F | G | H |
| 6–12 | I | J | K | L | M | N | O | P |

**Cycle mode** follows the controller or pins Large Chemical Reactor or Polymerization
Reactor recipes to one chamber. A conflicting lock waits for the old mode or a new selection.
Changing modes leaves a paid job intact.

For a two-step line, put a blue output bus and tank near the controller. Pause I and use
**Next source** to select A. I can now draw ingredients from those blue outputs first,
then its own rear blue inputs and any enabled shared inputs. Cycle past the last letter
to disconnect. Each chamber can draw from one other chamber. Use only ordinary GT output
buses and fluid hatches attached exclusively to this Complex. Network hatches, infinite
sources and unpainted exports cannot serve as links.

The products stay in their actual bus or tank until a recipe or external pipe takes them.
A missing source stalls new orders. The link never makes extra inventory space. To reserve
an intermediate for the next step, keep its outlet disconnected from external extraction.

### Supplying pressure

One batch per chamber runs on the built-in regulator at 100 kPa or higher. To run more
at once, paint a standard GT fluid input hatch **cyan** and fill it with high-pressure nitrogen
from a [compressor](#compressing-gases). A hatch with multiple tanks works. The hatch must
belong only to this plant. A network hatch, an infinite source or ordinary nitrogen gives no
pressure capacity. A cyan hatch never supplies reaction ingredients.

The plant reserves 2 mB per kPa above 100 for **each additional parallel** in a chamber.
For example, four batches at 600 kPa need 3,000 mB. Two batches at 350 kPa in a second
chamber need another 500 mB. The gas stays in the tanks. Recipes at 100 kPa and those
without a pressure control need none. Overclocking and sequential batch mode use the same
working volume.

The controller shows the amount reserved and the total supply. When a new batch starts, the
plant reduces parallel count to fit the available gas and keeps the selected pressure. Draining
the reservoir can pause a paid job. Restore the gas to resume with its original settings.
A paused or finished job releases its reservation, including while waiting for output space.

### Using a vacuum pump

Place a working steam or electric vacuum pump horizontally adjacent to the Chemical Plant or Complex
controller. Enter **20–99 kPa** on a supported chamber. Auto stays at 100 kPa for these
directions, so the pump is optional. Ordinary reactors keep the pressure ranges in the table.

Vacuum speeds up five reactions that release gas and favor low pressure. The two carbonates
release carbon dioxide. The other three recover ammonia, reform methane with steam or split
dinitrogen tetroxide. JEI marks these directions under **Reactor settings**.

Each tier of the strongest connected pump supplies a 20 kPa pressure drop. Each simultaneous
batch, including the first, reserves the difference between 100 kPa and its target. A tier 2
pump supports one batch at 60 kPa, two at 80 kPa or four at 90 kPa across the whole plant.
Multiple pumps provide redundancy. Their tiers do not add together.

At 80 kPa a batch takes 5% less time than at 100 kPa, rounded up to whole ticks. The maximum
saving is 20% at 20 kPa. The reactor draws the same EU/t and the pump uses its own supply.
When capacity runs low, a new order can start fewer batches. A paid order waits for its
original pressure, even across a reload. Finished and paused orders free the pump.

## Selecting a reaction direction

Select the circuit and supply the listed feeds. In the Chemical Plant you can also lock the
direction in one chamber and pipe its output to another. The plant and ordinary reactors use
the same settings before their own discounts and overclocks. Check the lining on a large reactor.

| Reactor | Forward recipe | Reverse recipe |
| --- | --- | --- |
| Chemical or Large Chemical | Circuit 1 combines methanol and acetic acid into methyl acetate and water | Circuit 2 uses the ester and water to return methanol and acetic acid. Keep one sodium hydroxide dust in the input. |
| Chemical or Large Chemical | Acrylic acid and ethanol make ethyl acrylate and 1,000 mB of water | Circuit 2 uses both products to recover both feeds. |
| Chemical or Large Chemical | Terephthalic acid and two buckets of methanol make dimethyl terephthalate and 2,000 mB of water | Circuit 2 uses both products to return the acid and both buckets of methanol. |
| Chemical or Large Chemical | Circuit 2 converts 2,000 mB nitrogen dioxide to 1,000 mB dinitrogen tetroxide | Circuit 22 restores the 2,000 mB of nitrogen dioxide. |
| Large Chemical | Circuit 24 converts carbon monoxide and hydrogen to methane and water | Circuit 23 reforms the methane and water into the original gases. |

For acetic acid from methanol and carbon monoxide alone, set circuit 3. That keeps a partially
supplied oxalic acid line from switching products. For hydrogen peroxide, run the two carrier
steps in separate chambers. Return ethylanthraquinone to hydrogenation, keep 1,000 mB of
anthracene in the oxidation inlet and replenish the hydrogen and oxygen feeds.

## Making solvents

For ethyl acrylate and dimethyl terephthalate, leave the circuit out for synthesis. Hold
1,000 or 2,000 mB of sulfuric acid respectively in the third inlet. The reverse direction
requires one reusable sodium hydroxide dust. It consumes exactly the water the forward
recipe released. Either direction can run alone for as long as its inputs and power last.

For methanol and ammonia, circuits 1, 2 and 3 select methylamine, dimethylamine and
trimethylamine. Each takes one bucket of ammonia. The circuit number gives the number
of methanol buckets needed and the number of water buckets returned. Check voltage
separately. Circuit 2 is available at MV. Circuits 1 and 3 need EV. The LV chloromethane
alternative now yields one bucket of trimethylamine, six salt dusts and 18 bicarbonate dusts.

For [ethylene oxide](src/main/java/cc/aoii/chemistry/reaction/SolventReactions.java), choose
circuit 6. Water and circuit 1 turn it into glycol. Ammonia and circuit 2 turn it into
ethanolamine. Two glycol batches on circuit 2 supply the diethylene glycol used in plating.
The [cleanroom imide batch](src/main/java/cc/aoii/chemistry/reaction/OrganicIntermediates.java)
fits 11 succinic anhydride dusts and one sodium dust in the two item slots. Keep 6,000 mB of
methanol and 1,000 mB of toluene in the two solvent inlets. The third tank takes the reagent.

## Using a Retort

In JEI, hover the temperature and pressure line for a Retort or Compact Evaporator recipe.
The tooltip gives the fastest settings for each tier that can run that batch.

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
| 5 calcium carbonate dust | 2 quicklime dust + 1,000 mB CO₂ | 1,050–1,600 K | 100–200 kPa | LV |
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

## Making formic acid

The pack and standalone Chemistry use the same low-voltage route. To make 2,000 mB of formic acid,
run the first two steps twice and the third step once.

| Chemical Reactor feed per batch | Circuit | Products | Power and time |
| --- | --- | --- | --- |
| 1 carbon dust and 1,000 mB oxygen | 1 | 1,000 mB CO | 7 EU/t for 40 ticks |
| 3 sodium hydroxide dust and 1,000 mB CO | None | 1,000 mB sodium formate | 30 EU/t for 115 ticks |
| 2,000 mB sodium formate and 1,000 mB sulfuric acid | 1 | 2,000 mB formic acid and 7 sodium sulfate dust | 30 EU/t for 15 ticks |

Circuit 2 with carbon dust takes 2,000 mB of oxygen for 1,000 mB of CO₂. Both gases can also come
from other processes. An unlocked Solvay reactor with only CO₂ and water left now waits for salt and
ammonia. Only GT8 without Chemistry retains the direct CO₂ and water recipe for formic acid.

## Recovering water and crystals

Build an **LV Compact Evaporator** and an **LV Filter Press**. Leave room for two separate
fluid outputs on the Evaporator. Its starting settings of **390 K and 100 kPa** work for salt.

1. Feed the Evaporator 2,000 mB of salt water. Collect 1,000 mB of distilled water and pipe
   the other 1,000 mB, the salt crystal slurry, into the press.
2. Take two salt dust from the press. Pipe its 1,000 mB of salt water back to the Evaporator.
3. Supply 1,000 mB of fresh salt water for each subsequent batch. The returned liquid already
   contains the rest of the salt and water needed to start again.

Sodium nitrate works the same way with an MV Evaporator and an LV press. Each cycle gives five
sodium nitrate dust. The other Evaporator programs deliver dry solids and distilled water directly.
The existing Dehydrator can dry salt water, caustic solution, boric acid and phthalic acid faster
at the cost of losing the water.

| Evaporator feed in mB | First tier | Temperature | Absolute pressure | Product | Distilled water |
| --- | --- | --- | --- | --- | ---: |
| 2,000 salt water | LV | 365–450 K | 60–140 kPa | 1,000 mB salt crystal slurry | 1,000 mB |
| 1,000 sodium hydroxide solution | LV | 385–475 K | 60–140 kPa | 3 sodium hydroxide dust | 1,000 mB |
| 2,000 sodium nitrate solution | MV | 360–430 K | 60–140 kPa | 1,000 mB sodium nitrate crystal slurry | 1,000 mB |
| 2,000 ammonium bifluoride solution | MV | 340–410 K | 40–100 kPa | 8 ammonium bifluoride dust | 1,000 mB |
| 2,000 boric acid | HV | 570–730 K | 30–100 kPa | 5 boron trioxide dust | 3,000 mB |
| 1,000 phthalic acid | HV | 480–650 K | 30–100 kPa | 15 phthalic anhydride dust | 1,000 mB |

Higher temperatures and lower pressures speed up evaporation and increase EU/t. Each temperature
dial goes down to 293 K. LV reaches 480 K at 60–140 kPa, MV reaches 620 K at
40–160 kPa and HV reaches 750 K at 30–180 kPa. The condenser is built in. Changing a setting
affects the next batch. If a tank fills after the feed has been spent, the machine holds all
products together at full progress. Empty the obstructed tank to collect the batch, even if
power has since run out.

Compare the three salt routes per 1,000 mB of **fresh** salt water. Each delivers two salt dust.
The [line tests](src/test/java/cc/aoii/chemistry/reaction/ProductionLineTest.java) add the work
of all stages before overclocking. Independent machines can overlap successive charges.

| Equipment | First charge | Water collected | Ticks of work | EU |
| --- | ---: | --- | ---: | ---: |
| Centrifuge | 1,000 mB | 1,000 mB ordinary water | 51 | 1,530 |
| Dehydrator | 1,000 mB | None | 160 | 4,800 |
| Evaporator at 390 K and 100 kPa, then Filter Press | 2,000 mB | 1,000 mB distilled water and the salt water for reuse | 183 + 40 | 4,483 |

Use a hull, two cables and a circuit of the matching tier for either machine. Add a pump,
heating coil, normal pipe and two glass blocks for the Evaporator. The press uses a piston
and two iron bars. LV and MV presses share the same recipes. The Evaporator uses GT8's
distillery artwork and the press uses the extractor artwork.

## Precipitation and filtration

Set a Mixer to **circuit 8**. Combine six soda ash dust and 2,000 mB of water with one
of the calcium sources below. Feed the resulting 2,000 mB of slurry to a Filter Press.

| Calcium source | Mixer tier | Solid | Returned liquid |
| --- | --- | --- | --- |
| 3 calcium chloride dust | LV | 5 calcium carbonate dust | 2,000 mB salt water |
| 3 calcium hydroxide dust | MV | 5 calcium carbonate dust | 2,000 mB sodium hydroxide solution |

The solid is ordinary industrial calcium carbonate. Heat it in the Retort to recover quicklime
and CO₂. Hydrate the quicklime in a Chemical Reactor to recycle the calcium in the second line.
The press can also separate 3,000 mB of dirty hexafluorosilicic acid into 12 stone residue dust
and 3,000 mB of dilute acid. The centrifuge remains available for the same separation.

## Compressing gases

The **Compact Gas Compressor** supplies one small line. Use a hull, piston, normal fluid pipe,
fluid regulator, circuit and two cables of the machine's tier. The regulator uses an electric
pump and two circuits in an Assembler set to circuit 1.

| First tier | Gas | Feed and output | Nominal ticks | EU/t |
| --- | --- | ---: | ---: | ---: |
| LV | Nitrogen | 250 mB | 300 | 30 |
| MV | Oxygen | 250 mB | 200 | 120 |
| HV | Hydrogen | 250 mB | 200 | 480 |
| HV | Helium, neon, argon or krypton | 250 mB | 300 | 222 |

Each batch gives the corresponding high-pressure gas. Collect four batches to fill a 1,000 mB
order. For a continuous supply, use the Process Plant's gas compressor mode with Chemistry alone
or the pack's Gas Compressor with Core. At the same nominal voltage those machines process a full
bucket in half the time and for half the energy. The plant also compresses 120,000 mB of steam
into 30,000 mB of high-pressure steam.

## Cooling and distillation

Compress hydrogen, nitrogen and oxygen before liquefying them in a Vacuum Freezer.
Helium still takes the ordinary gas. Each of these routes returns 1,000 mB of liquid for 1,000 mB
of feed. Ammonia takes 8,000 mB of gas per 1,000 mB of liquid.

For the pack's 144 mB casts, feed liquid stainless steel or manganese phosphide directly
to the Vacuum Freezer. Both draw 120 EU/t for 120 or 80 ticks respectively. A 1,000 mB
charge of fuming nitric acid gives five crystalline nitric acid dust. Cooling a hot draconium
ingot takes 1,000 mB of liquid helium and returns 500 mB of helium gas. Leave the gas outlet open.

The Distillation Tower collects all listed fractions. A Distillery's circuit picks one fluid
in the tower's output order and keeps eligible solids. The other fractions are lost. For example,
the calcium acetate tower recovers quicklime, acetone, CO₂ and water. Circuits 1, 2 and 3 on the
Distillery recover acetone, CO₂ or water respectively alongside a proportional share of quicklime.

For **2,880 mB of water**, circuit 5 on the small still runs 576 times for 2,880 mB of
distilled water, 9,216 ticks and 92,160 EU. Five tower runs take 800 ticks and 96,000 EU.
They recover 2,600 mB and lose 280 mB. Choose the tower for speed or the small batch for
full recovery. These figures use the original machine settings before overclocking.

The [air, coal and biomass recipes](src/main/java/cc/aoii/chemistry/reaction/Fractionation.java)
keep the order shown in JEI. Liquid air from the Overworld, Nether and End needs a full tower.
The three batches take 50, 100 and 200 buckets respectively. The trace outputs are ice dust
(90%), ash (22.5%) and ender pearl dust (10%). A single still cannot separate these gases.

Ferment biomass on circuit 1. Distill the result to collect fertilizer alongside acetic acid,
water, ethanol, methanol, ammonia, carbon dioxide and methane. A small still on circuits 1–7
keeps the fertilizer with the selected fraction. Severely steam-cracked naphtha has eleven
tower cuts and an extra still recipe for cyclopentadiene on circuit 12.

## Recovering heat

Run a [heat recovery cycle](src/main/java/cc/aoii/chemistry/reaction/HeatRecovery.java) in the
Heat Exchanger or the standalone Process Plant. Each ten-second cycle cools 1 mB of alloy,
returns 1 mB of sodium-potassium and turns 160 mB of water into **one** of the two steam
outputs in JEI. The hot alloy provides the heat. The recipe draws no EU.

| Alloy | Water | First four cycles | From cycle five |
| --- | --- | --- | --- |
| Hot sodium-potassium | Water | 25,600 mB steam | 6,400 mB high-pressure steam |
| Supercritical sodium-potassium | Distilled water | 6,400 mB high-pressure steam | 1,600 mB supercritical steam |

Leave room for the coolant and both grades across the changeover. The grade depends on the
previous 40 seconds of uninterrupted operation. Parallel batches warm up together. A stop
resets warm-up for future charges. A cycle already paid for keeps its selected grade.

## Mixing alloys

Hand mixing three copper dusts with one zinc or tin dust gives three brass or bronze dusts.
The Mixer retains all four. Dry alloys keep the weight of their inputs. Each whole dust from
a blend carries its share of the previous charge. For example, a batch of five black bronze
dusts contains three parts copper, one gold and one silver. Using one of those dusts in black
steel carries one fifth of each amount into the new alloy.

| Product | Circuit | Mixer charge | Yield |
| --- | ---: | --- | --- |
| Invar | 1 | Two iron and one nickel | 3 dusts |
| Stainless steel | 1 | Four iron, three invar, one manganese and one chromium | 9 dusts |
| Stainless steel | 3 | Six iron, one nickel, one manganese and one chromium | 9 dusts |
| Potin | 3 | Six copper, two tin and one lead | 9 dusts |
| Tin alloy | None | One iron dust and 144 mB liquid tin | 288 mB |
| Titanium TB6 (Core) | 14 | 42 titanium dust, two small titanium dust, five vanadium dust, one steel dust and six small aluminium dust | 50 dusts |

Core requires an 800 K heat source for tin alloy. Without Core, Chemistry also offers a
circuit 1 mix of one tin dust and one iron dust. Both installations keep hand mixing, the
two stainless steel selectors and the cleanroom for lanthanum fullerene. Oxygenated
superconductors use explicit yields, including 16 dusts for the indium and tin cuprate.

## Mixing process materials

The pack has 189 Mixer routes. The last 59 cover chemical solutions, alloy powders,
cell cultures and special materials. Standalone Chemistry includes 22 of these.

* For TB6, use all five powder slots and circuit 14 in an HV Mixer. The small dusts
  each count as a quarter. A 3,250-tick batch keeps the 85/10/2/3 ratio and fits in
  one output stack.
* For mixed astatide salts, add one dust each of holmium, thulium, copernicium and
  flerovium to 3,000 mB of astatide solution and 1,500 mB of distilled water. The tower
  can recover all 3,000 mB of sulfuric acid from the resulting 4,500 mB of dilute
  acid. To make cerium sulfate, mix one cerium dust with 2,000 mB each of sulfuric
  acid and oxygen.
* Keep moss carpet in the Mixer for rooted dirt. Each charge has a 10% chance of
  consuming it. Field generators for hydrazine, sunnarium and antihydrogen stay
  in their slots.
* Send the discharged iron-chromium electrolyte to the flow cell. The plasma inputs
  for the crude catalyst require the plasma grade of both helium and nitrogen.
* Prepare both photoresists in a cleanroom, the four cell and medium batches in
  a sterile cleanroom and turbid dragon blood in a Law Cleanroom. Magneto Resonatic
  dust requires zero gravity.

## Mixing fuels and coolant

The [fuel recipes](src/main/java/cc/aoii/chemistry/reaction/Blending.java) use the same proportions
at both scales. A Large Chemical Reactor on circuit 24 makes four Mixer batches of diesel
or ten batches of cetane-boosted diesel. The biodiesel variant still gives 750 mB per small
charge. Standard rocket fuel takes gaseous oxygen and dimethylhydrazine. Dinitrogen tetroxide
with the same fuel produces the advanced grade. RP-1 needs liquid oxygen.

Mix two lazurite dusts with one bucket of distilled water for coolant. Combine 250 mB of that
coolant with 750 mB of polychlorinated biphenyl to make a bucket of PCB coolant. Both Chemistry
installations use this preparation. For iodine, use brine or start the slurry line with eight
dried kelp and a bucket of water.

## Refining fuel

The [Fuel Refining Complex](src/main/java/cc/aoii/chemistry/reaction/FuelBlends.java) takes
up to six different fluid inputs. One bank of 42 Electrolytic Cells can run every grade
that the coils and voltage support. Fill unused cell positions with Clean Stainless Steel
Casings. Each additional complete bank doubles capacity. All 168 cells restore full coil
parallelism. The optional extension accepts a Thread Hatch to run different recipes together.
If a repair reduces heat or parallel capacity below what a paid batch needs, the batch waits.

| Grade | Circuit | Minimum K | Output per charge |
| --- | ---: | ---: | ---: |
| Cetane-boosted diesel from biodiesel | — | 3,600 | 14,000 mB |
| Cetane-boosted diesel from refinery cuts | — | 4,800 | 18,000 mB |
| Standard rocket fuel | 1 | 5,200 | 36,000 mB |
| RP-1 rocket fuel with Coal Gas | 2 | 6,300 | 4,000 mB |
| High-octane gasoline | — | 6,800 | 50,000 mB |
| Dense hydrazine fuel mixture | 3 | 7,400 | 8,000 mB |
| CN3H7O3 rocket fuel | 4 | 8,200 | 4,000 mB |
| H8N4C2O4 rocket fuel with chlorine | 2 | 9,000 | 12,000 mB |
| Cryogenic fuel | — | 11,800 | 8,000 mB |
| Hyper Fuel I | — | 12,400 | 3,000 mB |
| Stellar Energy Rocket Fuel | — | 14,400 | 40,000 mB |
| Concentrated Mixed Hyper Fuel II | — | 18,800 | 1,000 mB |

The first eight grades also run in the standalone Heated Reactor. The last four belong to
the pack. The Mixer can make 1,000 mB of cryogenic fuel from 16 Blue Ice, 1,000 mB of boosted
diesel and 1,000 mB of Explosive Hydrazine. The refinery uses eight Blue Ice, carbon,
hydrogen, oxygen, nitrogen and two refinery cuts for eight times the output.

For [fluid heating](src/main/java/cc/aoii/chemistry/reaction/PhaseChanges.java), leave 36 tiny
Rhenium dusts in the heater for azafullerene. Its 100 mB charge needs a cleanroom.
Sterilizing growth medium requires a sterile cleanroom. The Fire Water process consumes
one tiny Blaze dust per bucket of Hootch. In the pack, four Gold Algae turn a bucket of
coolant into Cloud Seed. Heating 1,000 mB of clean bedrock solution supplies ten 100 mB baths.

## Refining oil

Distill one of four crude oils to collect sour heavy fuel, sour light fuel, sour naphtha and
sulfuric gas, in that order. The circuit on a Distillery selects one of those cuts and discards
the others. A tower collects them all. The Petrochemical Plant can also refine each oil directly
with steam or hydrogen, giving eight product distributions.

| Feed | Reactor batch | Hydrogen | Hydrogen sulfide | Feed per sulfur dust in a Desulfurizer |
| --- | ---: | ---: | ---: | ---: |
| Sulfuric heavy fuel | 4,000 | 1,000 | 480 | 12,000 |
| Sulfuric light fuel | 6,000 | 1,000 | 480 | 12,000 |
| Sulfuric naphtha | 6,000 | 1,000 | 480 | 12,000 |
| Sulfuric gas | 8,000 | 1,000 | 480 | 16,000 |
| Natural gas | 16,000 | 2,000 | 1,000 | 16,000 |

All amounts in the table are mB. Both treatments return the same volume of cleaned fuel or
refinery gas as the input. The first four reactor routes use 7 EU/t for 400 ticks. Each loses
20 mB of sulfide equivalent. Natural gas uses 30 EU/t for 160 ticks with full recovery.
The dedicated Desulfurizer uses 30 EU/t for 120 ticks without hydrogen.

Crack any of seven light hydrocarbons with hydrogen or steam on circuit 2. Heavy fuel,
light fuel, naphtha and refinery gas each offer mild treatment on circuit 1, severe hydrogen
treatment on circuit 2 and severe steam treatment on circuit 3. The basic reactor recovers
half the cracked feed. The Cracker recovers the full volume.

For the Steam Cracker, fit two fluid outlets. At 450 K the entire return is mild.
At 1,200 K or above it is severe. Between these limits each fraction needs its own
outlet. At 835 K a cold batch of 1,000 mB yields 205 mB severe and 195 mB mild.
Keep the feed and utilities flowing. The next batch returns 410 mB in total,
and after 40 uninterrupted batches the yield holds at 950 mB per bucket. Stopping
resets the warmup. A paid batch keeps its original split. Standalone Chemistry
uses the Heated Reactor's coils for the same program.

For ethylene, try severely steam-cracked naphtha. The tower returns 500 mB ethylene from
1,000 mB of this feed. Distillery circuit 10 isolates the ethylene. Both machines have a
one-in-three chance of recovering carbon dust. The 35 petroleum tower recipes generate
170 single-fluid options. Check [the ordered products](src/main/java/cc/aoii/chemistry/reaction/PetroleumFractions.java)
before connecting outlets.

## Finishing refinery streams

Feed the tower 5,000 mB of raw Radox for five ash dusts and eleven fluid cuts. The last
five outlets give 100 mB each of superheavy Radox, heavy Radox, diluted xenoxene, light
Radox and superlight Radox, in that order. Reserve 10 mB of **silver plasma** per 100 mB
of feed for each [cracking step](src/main/java/cc/aoii/chemistry/reaction/RefineryFinishing.java).
Heavy to light gives 20 mB, light to superlight gives 50 mB and superlight to cracked
gives 100 mB. The gas tower recovers 200 mB of light Radox with each 100 mB of gas.

With Core installed, the fluorine and radon lines each produce 800 mB of fuel per bucket
of cracked feed. Keep the enriched naquadah waste from the first tower and the naquadria
waste from the second. Core also supplies the Taranium dust for xenoxene enrichment.

For [resin feedstocks](src/main/java/cc/aoii/chemistry/reaction/ResinFeedstocks.java),
prepare silica gel base in a cleanroom. Send it to the Reaction Furnace for titanium
silicalite-1. Each propylene oxide batch consumes one catalyst dust. Keep 1,000 mB of
methanol in the reactor as a reusable fluid. The polymerizer also retains the potassium
hydroxide used for polypropylene glycol. The urethane line returns its acid at the tower.

## Making plastics

Use ethylene for polyethylene, vinyl chloride for PVC, tetrafluoroethylene for PTFE,
vinyl acetate for polyvinyl acetate and styrene for polystyrene. Each small batch takes
144 mB of monomer and 1,000 mB of air or oxygen. A ruby rod stays in the machine.

| Chemical Reactor | Air | Oxygen |
| --- | --- | --- |
| Polyethylene | Ruby rod, 600 K, 126 mB in 300 ticks at 7 EU/t | Circuit 4, 600 K, 144 mB in 160 ticks at 30 EU/t |
| PVC | Circuit 1, 144 mB in 160 ticks at 30 EU/t | Ruby rod, 700 K, 144 mB in 180 ticks at 30 EU/t |
| PTFE or polyvinyl acetate | Circuit 1, 144 mB in 160 ticks at 30 EU/t | Circuit 1, 216 mB in 160 ticks at 30 EU/t |

Core supplies the three heat checks in this table. The [Chemical Plant](#running-independent-chambers)
has independent temperature and pressure controls. The Polymerization Reactor uses circuit 1
with oxygen for 216 mB of any of the five plastics. Only that machine accepts styrene for
polystyrene. It can also use air on circuit 1 for 144 mB.

For a bulk charge, feed 2,160 mB of monomer, 7,500 mB of gas and **100 mB of titanium
tetrachloride**. The machine consumes all three. The Large Chemical Reactor gives 3,240 mB
with air or 4,320 mB with oxygen for the four conventional plastics. Use circuit 3 for
polyethylene and circuit 2 for the others. The Polymerization Reactor runs all five oxygen
charges on circuit 2. Each bulk run costs 30 EU/t for 800 ticks before overclocking.

### Supplying the line

- **Ethylene.** Crack [naphtha](#refining-oil), or use circuit 1 with 1,000 mB ethanol and
  2,000 mB sulfuric acid. The latter gives 1,000 mB ethylene and 3,000 mB dilute acid.
  Distill that stream to get back all the acid and 1,000 mB of water.
- **Epoxy.** Circuit 23 in the large reactor makes epichlorohydrin with water. Circuit 24
  uses hypochlorous acid. Bisphenol A synthesis and the combined epoxy route each return
  2,000 mB dilute hydrochloric acid for the 1,000 mB of acid supplied.
- **Rubber.** Two buckets of propene on circuit 3 give one bucket each of methane and
  isoprene. Circuit 1 with 144 mB isoprene and 2,000 mB gas gives one raw rubber dust with
  air or three with oxygen. Cure nine dusts with one sulfur dust for 1,296 mB of rubber.
- **Nylon 6.** Add 500 mB water and 1,000 mB sulfuric acid per 19 oxime dusts. Collect
  19 caprolactam dusts and 1,500 mB dilute acid. One dust and 1,000 mB nitrogen give one
  ingot in 150 ticks at 533 K in the blast furnace or 450 ticks in the Polymerization Reactor.
- **Polybenzimidazole.** The nitrochlorobenzene wash returns 1,500 mB dilute acid. Supply
  10,000 mB hydrogen for the next reduction. Phthalic acid from dimethylbenzene takes
  6,000 mB oxygen, or use 6,500 mB oxygen for the naphthalene route. Each of these three
  operations spends one tiny dust per batch or one full dust for nine batches. Esterification
  uses 4,000 mB sulfuric acid and returns 6,000 mB dilute acid. Keep the zinc dust for
  amination. The specialist polymerization route requires a cleanroom.

## Making ceramic circuit boards

In the pack, use a Large Chemical Reactor with a PTFE lining. Load one matching blank,
the ceramic flakes, the foil and **one** etchant. Both baths produce one printed board.
Use the chloride column for iron(III) chloride and the persulfate column for sodium persulfate.

| Board | Flakes | Foil | Chloride (mB) | Persulfate (mB) | Room |
| --- | --- | --- | ---: | ---: | --- |
| Advanced | 3 barium titanate | 8 electrum | 500 | 1,000 | Any |
| Extreme | 4 tungsten tetraboride | 12 annealed copper | 1,000 | 2,000 | Clean |
| Elite | 4 naquadah oxide (`silica_ceramic`) | 8 platinum | 2,000 | 4,000 | Clean |
| Wetware | 4 hydroxyapatite | 32 niobium titanium | 5,000 | 10,000 | Clean |
| Bioware | 4 tellurate | 32 vanadium gallium | 10,000 | 20,000 | Sterile |

For advanced boards, hydrolyze titanium tetrachloride on circuit 5. Mix three titanium
dioxide dust and five barium hydroxide dust in the large reactor, also on circuit 5.
For extreme boards, mix one tungsten and four boron dust on circuit 2, then fire the
mixture at 3,475 K. The elite ceramic uses naquadah, one tiny enriched naquadah dust
and 2,000 mB peroxide. Leave space for both water and oxygen.

For wetware, use large reactor circuit 2 with three potash, two quicklime, 2,000 mB
ethanol and 1,000 mB carbon dioxide. The 18 potassium ethylate dust supply two
flotation reagent batches. Keep the five high-purity calcium carbonate dust for
circuit 5 with 18 apatite dust and 3,000 mB steam. Collect calcium chloride, carbon
dioxide and two wet cakes. Dry each cake to recover a ceramic and 1,000 mB water.
Bioware requires tellurate fired at 8,600 K on circuit 3.

## Pairing electrodes

An Electrolyzer takes a complete recipe and needs no membrane. In deposition mode an Electrochemical
Cell combines **two** electrode recipes in the same medium. The pack's Electroplating Bath takes
their inputs on opposite sides. The Giant Electrochemical Workstation pools them. Supply enough
material for the smallest whole pair and leave space for every product.

In standalone Chemistry, assemble a catalyst base from one dense steel plate, 16 steel
bolts, eight steel foils and 576 mB stainless steel. In a cleanroom, combine the base
with 16 palladium dusts. Use this catalyst, 16 polyacrylic acid foils, a sponge and
144 mB polycaprolactam for your first proton membrane. This lets the cell supply
nanotube precursors before you have a nanotube catalyst. The electrode consumes
16 titanium foils and keeps the 16 platinum foils. Run each precursor dust with
576 mB oxygen in the Arc Furnace to make titanium dioxide nanotube dust.

With Core, mix 1,000 mB each of silver nitrate solution and chloroauric acid to supply
two amber gold bath charges. Each bucket of silver solution contains one silver equivalent.
One gold ingot supplies 4,000 mB of acid, enough for four mixer runs. The resulting
8,000 mB of premix stays together until the bath consumes it. Automatic decomposition is disabled.

| First feed | Second feed | Membrane | Products |
| --- | --- | --- | --- |
| 2,000 mB hydrogen | 1,000 mB oxygen | Proton | 1,000 mB water |
| 2,000 mB hydrogen | 1,000 mB oxygen and 1,000 mB water | Anion | 2,000 mB water |
| 1,000 mB hydrogen | 1,000 mB chlorine | Proton or anion | 1,000 mB hydrochloric acid |
| 1 sodium dust | 1,000 mB chlorine | Cation | 2 salt dust |
| 2,000 mB salt water and a reusable platinum plate | 1,000 mB oxygen and 1,000 mB water | Cation or anion | 6 sodium hydroxide dust, 2,000 mB chlorine and 2,000 mB water |

Both water routes recover one bucket of water per two buckets of hydrogen. The second also
returns the water used to run it. Keep the oxygen feed dry to select the first route.
The same chlorine tank can serve either an aqueous or a molten-salt reaction. The other
electrode and membrane determine which can run. A proton membrane and a cation membrane
pass different ions. Rhodium and beryllium feeds require a workpiece that receives that metal.

For an organic example, ethanol releases two protons per batch and nitrobenzene needs six.
Use a proton membrane with 3,000 mB ethanol and 1,000 mB nitrobenzene. The pair returns
3,000 mB acetaldehyde and 1,000 mB aniline. Supply the reusable platinum and carbon fiber
plates shown in the electrode recipes. The reaction loses its water.

Chemistry supplies 18 electrodes on its own. Core enables emerald plating, gold deposition
on carbon nanotubes and supercritical carbon dioxide production. The last one uses two
batches of a Core carbon fiber treatment per batch of activated carbon.

## Processing salts and mineral feeds

GT counts **two ammonium chloride dusts per formula unit**. One bucket each of ammonia and
hydrochloric acid makes two dusts. Two batches supply the quicklime step, which returns both
buckets of ammonia. Citric acid and benzylamine each return six dusts. The zirconia wash
uses twelve and returns six buckets of ammonia. Its three hafnium oxide dusts still have an
80% chance.

Set circuit **1** for epichlorohydrin from glycerol and **4** for citric acid. Both recipes
use glycerol and hydrochloric acid. This keeps the large reactor on the selected product
when another tank runs dry. For silver oxide leave one sodium hydroxide dust in place and
supply two buckets of water. The sodium nitrite recipe consumes its supported catalyst.

The Reaction Furnace takes one ruby, green sapphire or sapphire as a gem or dust at
1,200 K. Both forms give three aluminium nuggets. The gem takes 16 seconds and dust takes
20 seconds before overclocking. Only ruby and green sapphire leave occasional ash. For
sodium aluminate, mix five sapphire or green sapphire dusts with six sodium hydroxide
dusts in a reactor with 650 K contact heat. Bauxite uses the 700 K furnace route.

## Extracting and centrifuging

* Centrifuge either an oil sands ore block or one oil sands dust for 2,000 mB of heavy oil.
  Both have a 75% chance to return sand. Stone dust and its metal concentrate each use six
  independent rolls. Keep space for all six products.
* The Mixer combines 1,000 mB each of nitric and sulfuric acid. A Centrifuge recovers both
  acids from 2,000 mB of nitration mixture in 192 ticks at 30 EU/t.
* Use gaseous Jupiter air in the Centrifuge. Each 10,000 mB batch gives 5,000 mB of hydrogen,
  3,400 mB of methane, 1,600 mB of ammonia and 100 mB each of helium, water and carbon dioxide.
  Glacio air also needs a free solid output for the ice.
* The Extractor gives 10 mB of seed oil per wheat or beetroot seed, 8 for torchflower, 6 for
  pumpkin and 3 for melon. One quartzite dust gives 72 mB of molten glass.

## Fitting the Leaching Tank

With Core, start with the five-by-five tank in JEI. Leave the eight outer floor blocks
of the three-by-three basin as Invar for ordinary dissolution. Feed each of the two fluids
through separate tanks. For example, the rhenium recipe draws 30,000 mB of molybdenum flue
gas and 2,500 mB of water. If you supply 2,501 mB of water, you get 30,000 mB of solution
and keep 1 mB of water. The same rule applies to the standalone Process Plant.

| Upgrade | Where to put it | What it does |
| --- | --- | --- |
| Digestion Lid | Center of the roof | Select digestion mode after adding the lining and coils. The block above the vent gets hot during digestion. |
| Pressure lining | Replace the four stainless corner posts in the lower row of windows with robust tungstensteel casings | Seals the lower vessel for digestion. |
| Heating coils | Replace the eight Invar blocks around the center of the floor with matching coils | Sets the digestion temperature. Leave the central Invar block in place. |
| Leaching Manifold | Two blocks above the controller, replacing the upper middle window | Supports programmable input groups and the advanced ports. With all eight coils it adds 100 K per voltage tier above MV and enables coil parallels. |
| Advanced ports | Three upper windows on the back wall | Fit up to one thread hatch, two laser inputs and one overclock hatch within the three available slots. They require the manifold. |
| Extension | Optional structure behind the tank | Doubles the parallel limit for either mode. |

The controller reports the fitted coils and lining, lid status, available digestion heat and
parallel capacity. With a manifold it also shows the number of independent jobs.

The manifold uses the original laser reaction adjuster research and plasma requirements.
A thread hatch lets separate input groups run distinct recipes with shared outputs. With a
heated manifold, the greater of hatch parallels and coil parallels applies. The latter doubles
for every 900 K. Removing required equipment pauses paid work. Restore the parts and heat
to resume without another charge.

## Floating milled ores

The Industrial Flotation Cell takes **64 milled ores** at a time. The mixed-metal recipe
uses 64 metal compound particle dust instead. Each feed has three reagent options.
All three make the same froth at the same power and duration. For pyrope, use one row
of this table per 64 milled ore.

| Collector | Frothing agent | Pyrope froth |
| --- | --- | ---: |
| 32 sodium ethylxanthate dust | 8,000 mB turpentine | 1,000 mB |
| 32 sodium ethylxanthate dust | 4,800 mB polypropylene glycol 425 | 1,000 mB |
| 1,000 mB sodium diisobutyl dithiophosphinate solution | 4,800 mB polypropylene glycol 425 | 1,750 mB |

For the third option, supply two separate fluid inputs and leave out the xanthate.
Keep the froth in a tank. Sixteen batches yield 28,000 mB, exactly seven dryer charges.
Other feeds can change which xanthate you need, the dosage and the required power.

The five Hastelloy N 75 casings at the top of the tower form a cross.
Replace up to four with extra Flotation Cells, each adding one simultaneous job.
Fit a High-Capacity Aerator in a free roof position to double the Parallel Hatch limit
per job and get two jobs per extra cell. The optional side extension raises the base
from one to eight jobs and provides the laser and acceleration ports. All upgrades
together allow sixteen jobs. Power and available feed still limit actual throughput.
Use a screwdriver on the controller to allow or prevent repeated jobs for the same recipe.
If you remove a fitting mid-run, reinstall the required equipment to finish the paid work.

## Growing crystals

The pack's [sixteen growth recipes](src/main/java/cc/aoii/chemistry/reaction/CrystalReactions.java)
share one Crystallization Chamber. The coils must reach the indicated minimum even if the
machine has higher voltage. Each seeded charge spends one seed. Check JEI for dopants.

| Product | Seed | Main feed per charge | Minimum K |
| --- | --- | --- | ---: |
| Silicon boule, circuit 1 | Silicon | 4,608 mB electronic grade silicon | 1,784 |
| Ruby or Sapphire | Matching gem | 432 mB aluminium, 4,000 mB oxygen | 2,400 |
| Phosphorus boule | Silicon | 9,216 mB electronic grade silicon | 2,484 |
| Emerald | Emerald | 72 mB aluminium, 2,500 mB oxygen | 3,400 |
| Diamond | Diamond | Exquisite Diamond, 576 mB carbon, 1,000 mB helium | 5,200 |
| Naquadah boule | Electronic grade silicon | 20,736 mB electronic grade silicon | 5,400 |
| End Crystal | Ender Pearl | 4,320,000 mB Ender Pearl, 4,000 mB oxygen | 5,600 |
| Neutronium boule | Electronic grade silicon | 41,472 mB ultra-high purity silicon | 6,484 |
| High purity single crystal silicon | Ultra-high purity silicon | 20,736 mB ultra-high purity silicon | 8,684 |
| Silicon carbide or germanium-doped crystal | Electronic grade silicon | 20,736 mB electronic grade silicon | 8,800 |
| Periodically poled lithium niobate boule | None | Six nanoparticle dusts, xenon and a reusable Electron Source | 9,900 |
| Taranium boule | Ultra-high purity silicon | 82,944 mB ultra-high purity silicon | 10,500 |
| Lepton Trap Crystal | None | Meitnerium, molybdenum, rhenium and Naquadah Alloy | 10,900 |
| Four Soul Crystals | Ultra-high purity silicon | Echo Grass, molten Echo Shard, helium and a reusable Soul-Touched Sculkshelf | 11,112 |

The two seedless recipes need a cleanroom. Soul Crystals need the Law Cleanroom and appear
only if both external items are registered. End Crystals need enough connected fluid storage
to supply the complete charge at once.

The basic chamber runs one charge at a time. A Precision Cooling Section in the center of the
roof permits four charges or the limit set by a Parallel Hatch. The controller checks the
heat and capacity of a paid batch again after a repair. Return the required parts to resume it.

## Drying froths and solutions

In GTOCEuM, assemble one Vacuum Drying Furnace and use the controller to select vacuum
drying or dehydration. Leave at least two of the sixteen red steel casings in place.
Fit the upgrades in the remaining casing positions. All 24 coils must match.

| Mode | Fitting | Vacuum tier | Maximum simultaneous batches per job |
| --- | --- | ---: | --- |
| Vacuum drying | None | 1 | 1 |
| Vacuum drying | 1, 2 or 3 Drying Tray Banks | 2, 3 or 4 | One set of coil parallels per bank |
| Dehydration | None | 0 | One set of coil parallels |
| Dehydration | Molecular Vibration Unit | 2 | Two sets of coil parallels |

At 3,600 K the coils allow 16 parallels per set. Each full 900 K doubles this limit.
Power, feed and free output space can limit a run further. A Thread Hatch allows different
jobs to run side by side. Using thread, laser or overclock hatches requires the fitting for
the selected mode. You can install both fittings.

Place a working pump next to the controller or a Vacuum Interface at the same height.
The strongest supply counts. A Vacuum Maintenance Hatch supplies tier 4. The gauge shows
the supply and requirement. If the pump stops or a required fitting or coil is removed,
restore it to resume the paid batch. Adding trays affects the next batch.

For a first run, feed 4,000 mB of pyrope froth at 3,500 K or above. Reserve space for
128 magnesium, 64 aluminium, 64 manganese, 64 boron and 48 silicon dust, 200 mB of red
mud and 2,000 mB of water. The mixed metal particle feed needs room for ten stacks at
64 items per stack. The trinium compound feed requires a researched tray bank and 14,900 K.
Each 1,000 mB charge leaves 200 mB of residual solution. Dehydrate ten charges of that
solution together for two independent rolls, 48% for two naquadria dust and 52% for one
enriched naquadah dust.

Give the Dehydrator a second fluid outlet for the water from making polyimide or diethyl
ether. The polyimide batch returns 144 mB and the ether batch returns 1,000 mB. The
ether route keeps its sulfuric acid. Chemistry without Core shares these two recipes.

## Separating mineral fractions

Mix two crushed or washed ruby, sapphire or green sapphire ores with 3,000 mB of aqua regia.
Centrifuge the slurry to recover two aluminium dusts and 2,000 mB of dilute hydrochloric acid.
Ruby also gives chromium. Each slurry rolls separately for titanium, iron and vanadium at 2%
each. Green sapphire has a fourth roll for beryllium.

Red mud feeds two rare-earth routes. Mix it with hydrochloric acid and centrifuge the resulting
liquor twice to isolate the rare-earth chlorides. Keep both the red slurry and the iron chloride.

| Route | Charge | Result |
| --- | --- | --- |
| Magnetic separation | 2,000 mB chlorides and a reusable HV item magnet | Four 250 mB fractions and 1,000 mB hydrochloric acid |
| Drying | 4,000 mB of one fraction | Four independent 43% rolls for five dusts of the corresponding oxides |
| Mixed oxide | 1,000 mB chlorides and three sodium oxide dusts at 2,580 K | One mixed oxide dust and 1,000 mB salt water |
| Mixed metal in GTOCEuM | One mixed oxide dust and 1,000 mB hydrogen at 1,760 K | One rare-earth metal dust and 500 mB water |

Only the mixed-metal centrifuge gives one small dust of all 17 metals in a single pass.
Promethium is absent from the four drying fractions. For an individual metal use
[selective resin recovery](#recovering-rare-earths).

The pack also separates ordinary and heavy metallic residues. Keep a separation electromagnet
in the centrifuge. Ten dusts yield three of each magnetic fraction and one remaining dust.
Combine two batches to run each fraction. Every metal in that fraction has its own 25% roll.
The heavy diamagnetic fraction also returns 36 mB of mercury.

Both directions of the tritium hydride reaction spend one platinum SDB resin catalyst. The
Reaction Furnace needs 2,100 K to split the hydride. To recover the helium-bearing fraction,
the tower takes 10,000 mB, gives 100 mB of that fraction and returns 9,900 mB of the original
hydride. Use the tower to keep both products. A Distillery keeps just the chosen cut.

## Running the Reaction Furnace

The furnace accepts 101 [catalog programs](src/main/java/cc/aoii/chemistry/reaction/Reactions.java)
in the full pack. A recipe can require hotter coils than its electrical tier suggests. Check
both numbers in JEI. Keep space in the output hatches for the off-gas.

| Product | Minimum heat | What to supply or collect |
| --- | ---: | --- |
| Molybdenum trioxide | 2,400 K | Four concentrate dust and 7,250 mB oxygen give four oxide dust and 3,000 mB flue gas. |
| Hydrogen and deuterium | 2,100 K | Supply platinum SDB resin catalyst and 1,000 mB HD. Collect 1,000 mB of each isotope. |
| Hot titanium-50 | 2,142 K | Reduce the isotope chloride with two magnesium dust. Recover six magnesium chloride dust. |
| Zylon | 10,000 K | One pre-Zylon dust gives one Zylon dust and 2,000 mB propane. |
| Borocarbide | 11,300 K | Combine fifteen boron francium carbide dust with fourteen mixed astatide salts. All 29 dust go into the gamma-ray photoresist charge. |

For trinium in the pack, the Electrolyzer separates fourteen mineral dust directly at
31,457,280 EU/t. The [wet line](src/main/java/cc/aoii/chemistry/reaction/TriniumReactions.java)
starts with 28 dust at 9,400 K and 122,880 EU/t. Feed the furnace 40 crystalline nitric acid
dust, six sodium perchlorate dust and 8,000 mB sulfur dioxide. It returns eight astatine dust,
24 selenium oxide dust and 4,000 mB nitrated liquor. Run two 2,000 mB reactor charges with
36 sodium hydroxide dust each. Together they supply the 58 hydroxide dust for one sieving
matrix treatment. Collect the sodium sulfide and residual liquor separately.

For actinium hydride, react one actinium dust with 2,000 mB oxalic acid and collect the
4,000 mB hydrogen. At 10,700 K the 13 oxalate dust take six sodium hydride dust, one sodium
dust, 1,000 mB carbon tetrachloride and 2,000 mB oxygen. Each charge yields four hydride dust,
eight salt dust and 5,000 mB carbon dioxide.

## Recovering aluminium from bauxite

Use the [bauxite line](src/main/java/cc/aoii/chemistry/reaction/BauxiteReactions.java) to
recover salt and calcite for the next soda ash batch. The starting stock for a full cracker
is **128 crushed or washed bauxite, 40 calcite dust, 32 salt dust, 4,000 mB water,
4,000 mB sulfuric acid and 1,000 mB steam**. The separate Solvay stages also need 2,000 mB
ammonia and 1,000 mB CO₂ up front. Reuse the water returned by those stages in the Mixer.

| Equipment | Runs | Feed per run | Guaranteed products per run |
| --- | ---: | --- | --- |
| Solvay line or 1,500 K blast furnace | 8 | 5 calcite, 4 salt | 6 soda ash, 3 calcium chloride |
| Mixer | 4 | 32 bauxite of one grade, 12 soda ash, 6 calcium chloride, 1,000 mB water | 4,000 mB slurry |
| Cracker, circuit 1 | 1 | 16,000 mB slurry, 1,000 mB steam | 16,000 mB cracked slurry |
| Large Chemical Reactor | 4 | 4,000 mB cracked slurry, 1,000 mB sulfuric acid | 24 aluminium, 8 slag, 2,500 mB sludge, 1,000 mB sulfur trioxide |
| Electromagnetic Separator | 32 | 1 slag | 1 salt |
| Distillery, circuit 1 | 20 | 500 mB sludge | 2 calcite, 500 mB decalcified sludge |
| Centrifuge | 40 | 250 mB decalcified sludge | 2 rutile, 250 mB water |
| Chemical Reactor | 4 | 1,000 mB sulfur trioxide, 1,000 mB water | 1,000 mB sulfuric acid |

All solids other than the prepared ore are dusts. Each Centrifuge charge rolls for gallium
three times at 50%, 30% and 10%. Even if every trace roll misses, the line nets **96 aluminium,
80 rutile and 2,000 mB water** for 128 ore and 1,000 mB steam. The
[full-charge test](src/test/java/cc/aoii/chemistry/reaction/BauxiteReactionsTest.java) counts
22,500 machine ticks and 4,175,680 EU with the two Retort steps or 13,700 ticks and
3,191,680 EU with the blast shortcut. These totals exclude ore preparation, steam production,
heating infrastructure, transport, overclocking and machine discounts.

## Processing titanium

One ilmenite batch now supplies the rutile for **one hot titanium ingot**. Keep the
carbon monoxide outlet free at both the furnace and the reactor.

| Step | Inputs | Outputs | Requirements |
| --- | --- | --- | --- |
| Reduce ilmenite | 5 ilmenite dust, 1 carbon dust | 1 wrought iron ingot, 3 rutile dust, 1,000 mB CO | Electric Blast Furnace, 1,700 K, 480 EU/t for 1,600 ticks |
| Chlorinate rutile | 3 rutile dust, 2 carbon dust, 4,000 mB chlorine | 1,000 mB titanium tetrachloride, 2,000 mB CO | Chemical Reactor, 480 EU/t for 400 ticks |
| Reduce the chloride | 1,000 mB titanium tetrachloride, 2 magnesium dust | 1 hot titanium ingot, 6 magnesium chloride dust | Electric Blast Furnace, 480 EU/t for 800 ticks |

The final step needs 200 K above the material's registered blast temperature, normally 2,141 K
in total. A hot ingot still needs cooling. GT8 alone retains its original CO₂ outlet and
one-dust chlorination cost.

To recover both reagents, start with four sodium dust and 4,000 mB of water in addition to
the inputs above. React the six magnesium chloride dust with the sodium in two batches to
recover the two magnesium dust and eight salt dust. Mix the salt with water, electrolyze the
brine and then electrolyze the sodium hydroxide. This returns the chlorine and sodium and
leaves 8,000 mB of hydrogen and 4,000 mB of oxygen. The [acidic electrode pair](#pairing-electrodes)
can recover the water. Each machine still consumes power and needs its own setup.

The alternate red slurry route keeps its original yield. Its titanium content is unspecified.
The following titanyl sulfate reaction returns sulfuric acid alongside the tetrachloride.
One bucket of water per batch goes to waste.

## Processing platinum-group metals

Leach one purified ore with nitric acid for platinum-group sludge and a bucket of copper
or nickel solution. The following choices apply both with and without Core.

| Purified ore | Acid | Sludge | Solution | Ticks at 30 EU/t |
| --- | ---: | ---: | --- | ---: |
| Chalcopyrite | 100 mB | 2 | Copper | 50 |
| Pentlandite | 100 mB | 2 | Nickel | 50 |
| Bornite, chalcocite or tetrahedrite | 1,000 mB | 4 | Copper | 110 |
| Cooperite | 1,000 mB | 8 | Nickel | 150 |

Centrifuge six sludge with 1,200 mB of aqua regia for 150 ticks at 480 EU/t.
Provide six output slots. The slag, raw palladium, raw platinum, sludge residue,
inert mixture and rarest mixture each roll separately. The last two are tiny dusts.

The ordinary reactor uses calcium for platinum or hydrochloric acid for palladium.
The Large Chemical Reactor can also recover palladium with formic acid at 30 EU/t
and return ammonia, carbon monoxide and water. The hydrochloric acid path uses
120 EU/t and returns the two ammonium chloride dusts used to prepare raw palladium.

Ruthenium goes through a salt-bearing liquor, a steam cracker on circuit 1, a tower
and a Fluid Solidifier. The tower recovers 900 mB of pure condensate per 3,000 mB of
hot feed. The osmium tower gives a crude oxide that needs a Chemical Bath. The first
distillery circuit collects water and the second collects hydrochloric acid. Both
retain the solid. Reducing five oxide dusts takes 8,000 mB of hydrogen for osmium
or 8,000 mB of hydrochloric acid for ruthenium. Each produces 4,000 mB of water.

## Refining naquadah

In the pack, leach six oxide mixture dusts with 2,000 mB of fluoroantimonic acid at 4,200 K.
Mix 5,000 mB of emulsion with three sodium hydroxide dusts to recover four naquadah dusts
and 3,000 mB of low-purity solution. Two mixer batches supply one activation.

| Neutron Activator feed | Output | Next operation |
| --- | --- | --- |
| 6,000 mB low-purity solution and two naquadah dusts | 4,000 mB impure enriched solution | Fluorinate, bind xenon and recover the gold electrolyte |
| 1,000 mB fluoroantimonic acid and six enriched dusts | 4,000 mB impure naquadria solution and one indium phosphide | Fluorinate, exchange radon for xenon and prepare the caesium bath |

Use six sodium dusts in the Chemical Bath for six full naquadria sulfate dusts per batch.
The secondary liquor from the radon step and the last cut of the enriched waste tower also
supply trace naquadria. Each 3,000 mB batch of acidified liquor gives two tiny sulfate
dusts plus independent 60% and 40% chances for one more each. The average is three tiny
dusts. Keep the waste tower's two liquid cuts in order, naquadria first and enriched second.

Both the Electric Blast Furnace and the Reaction Furnace reduce six sulfate dusts with
2,000 mB of hydrogen. Each returns one hot ingot and 1,000 mB of sulfuric acid. Use
7,000 K for enriched naquadah and 9,000 K for naquadria. Both furnaces also recover
titanium at 1,941 K and trinium at its registered blast temperature.

With Chemistry installed without Core, the Large Chemical Reactor can split naquadah dust
directly into both impure solutions. Use the Centrifuge to separate each grade. The pack
omits those three routes because Core supplies the neutron activator.

## Recovering rare earths

The ordinary sludge route splits rare earth dust into light and heavy fractions. Each
Electromagnetic Separator roll is independent. For example, the light fraction can yield
cerium (28%), neodymium (32%) and lanthanum (15%) in one pass. It can also yield nothing.

The industrial line starts with monazite, bastnäsite or refined samarium. The Sifter accepts
both dry feed and wet slurries. Use Mixer circuit 1 to leach the monazite hydroxide alone.
Circuit 2 also takes three cerium-rich dusts and doubles the leachate. In the cerium branch,
eight fluoride washes consume 6,000 mB of hydrochloric acid. Precipitating the resulting
eight chloride dusts with 3,000 mB of oxalic acid returns that acid. Roast all 20 cerium
oxalate dusts with three carbon at 800 K for five oxide dusts and 9,000 mB of carbon monoxide.
All three oxalic acid recipes reuse one vanadium pentoxide dust.

For selective recovery, prepare a carrier for the desired metal. Engraving needs 4,000 mB
each of liquid metal and P507, plus a reusable Nether Star lens. Use carbon dust in a Large
Chemical Reactor in standalone Chemistry. In GTOCEuM use carbon nanites in the Laser Engraver
or Dimensional Focus Engraving Array. Making that much P507 takes four Polymerization Reactor
passes. The eight upstream ethyl hexanol batches each consume one copper catalyst item.

| Chloride feed | Time at 491,520 EU/t | Liquid remaining after one extraction |
| --- | ---: | --- |
| 1,000 mB concentrated | 20 ticks | 1,000 mB enriched |
| 1,000 mB enriched | 80 ticks | 1,000 mB diluted |
| 1,000 mB diluted | 320 ticks | None |

Each stage takes 1,000 mB of the selected resin and yields 1,000 mB of loaded resin.
Choose any of the 17 metals independently at each stage. Electrolysis at 122,880 EU/t
for 100 ticks returns the resin, one metal dust and 3,000 mB of chlorine.

For a mix of oxides, centrifuge the enriched or diluted solution. Each pass takes 20 ticks
and yields one small dust of each of the 17 oxides. Enriched feed leaves diluted solution.
Diluted feed leaves red mud. To reduce any of those oxides, feed ten full oxide dusts and
three carbon to a 2,500 K Reaction Furnace for four metal dusts and 3,000 mB of carbon dioxide.

## Expanding the Rare Earth Centrifuge

In GTOCEuM, keep the same five-by-five-by-five centrifuge through the rare earth line.
For mixed feeds allow at least seventeen free output slots per job. Use a Parallel Hatch
to run several charges together. Supply different feeds to keep independent jobs busy.

| Upgrade | Installation | Result |
| --- | --- | --- |
| Rotor bank | Replace eight of the 24 Tungstensteel Gearboxes with Amprosium Gearboxes | One more independent job per complete bank, up to four jobs total |
| Rare Earth Cascade | Replace nine outer casings with the researched module and eight tiered glass blocks | Unlock laser inputs and glass-based parallel capacity |
| Parallel Hatch with a cascade | Fit in the outer shell | Cap each job below the glass limit if desired |

Keep 72 sturdy HSSE casings. The lowest glass tier sets the limit at four to the power
of that tier. Tempered glass gives 16 parallels and borosilicate glass gives 64.
Incomplete windows stop a fitted cascade. After a repair, all active charges need their
original rotor banks and at least their original glass grade. Fitting higher grade glass
affects the next charge.

## Working on Chemistry

| Change | Source |
| --- | --- |
| Compounds, exposure rules, phase extensions and material flags | [material](src/main/java/cc/aoii/chemistry/material) |
| High-pressure gases and energy storage and release phases | [ChemicalPhases](src/main/java/cc/aoii/chemistry/fluid/ChemicalPhases.java) |
| Catalysts and membranes | [ChemicalForms](src/main/java/cc/aoii/chemistry/item/ChemicalForms.java) and [electrochemistry](src/main/java/cc/aoii/chemistry/electrochemistry) |
| GT8 base chemistry | [recipe/base](src/main/java/cc/aoii/chemistry/recipe/base) |
| Steel and PTFE controller, heat and pressure limits | [LargeReactorMachine](src/main/java/cc/aoii/chemistry/machine/LargeReactorMachine.java), [ReactorShell](src/main/java/cc/aoii/chemistry/machine/ReactorShell.java) and [ReactorLogic](src/main/java/cc/aoii/chemistry/machine/ReactorLogic.java) |
| Acids, small organic molecules and directional programs | [ReactorFeeds](src/main/java/cc/aoii/chemistry/reaction/ReactorFeeds.java) and [OrganicReactions](src/main/java/cc/aoii/chemistry/reaction/OrganicReactions.java) |
| Silicone and aromatic products | [Chlorosilanes](src/main/java/cc/aoii/chemistry/reaction/Chlorosilanes.java) and [AromaticReactions](src/main/java/cc/aoii/chemistry/reaction/AromaticReactions.java) |
| Monomers, resins, engineering plastics and specialty blends | [PolymerReactions](src/main/java/cc/aoii/chemistry/reaction/PolymerReactions.java), [ResinReactions](src/main/java/cc/aoii/chemistry/reaction/ResinReactions.java), [EngineeringPolymers](src/main/java/cc/aoii/chemistry/reaction/EngineeringPolymers.java) and [SpecialtyPolymers](src/main/java/cc/aoii/chemistry/reaction/SpecialtyPolymers.java) |
| Formula units, named solutions, balances, equipment options and operating ranges | [reaction](src/main/java/cc/aoii/chemistry/reaction) |
| Platinum-group ore yields and metal recovery | [PlatinumReactions](src/main/java/cc/aoii/chemistry/reaction/PlatinumReactions.java) |
| Leaching, reagents and selective extraction | [RareEarthLeaching](src/main/java/cc/aoii/chemistry/reaction/RareEarthLeaching.java), [RareEarthReagents](src/main/java/cc/aoii/chemistry/reaction/RareEarthReagents.java) and [ResinColumn](src/main/java/cc/aoii/chemistry/reaction/ResinColumn.java) |
| Electrolyzer routes and custom feeds | [ElectrolysisReactions](src/main/java/cc/aoii/chemistry/reaction/ElectrolysisReactions.java) |
| Electrode templates, membrane rules and workpieces | [ElectrodeReactions](src/main/java/cc/aoii/chemistry/reaction/ElectrodeReactions.java), [IonTransfer](src/main/java/cc/aoii/chemistry/electrochemistry/IonTransfer.java) and [Electroplating](src/main/java/cc/aoii/chemistry/recipe/Electroplating.java) |
| Special workpieces, controller cycles and separate chance rolls | [SpecialReaction](src/main/java/cc/aoii/chemistry/reaction/SpecialReaction.java) and [SpecialRecipe](src/main/java/cc/aoii/chemistry/recipe/SpecialRecipe.java) |
| GT recipe output for the catalog | [ReactionRecipes](src/main/java/cc/aoii/chemistry/recipe/ReactionRecipes.java) |
| Compact equipment, controls and batch admission | [ProcessMachines](src/main/java/cc/aoii/chemistry/machine/ProcessMachines.java), [VesselPanel](src/main/java/cc/aoii/chemistry/machine/VesselPanel.java) and [VesselMachine](src/main/java/cc/aoii/chemistry/machine/VesselMachine.java) |
| Slurry materials and formulas | [ProcessSlurries](src/main/java/cc/aoii/chemistry/material/ProcessSlurries.java) |
| Processing limits, shared reactions, fuels and machine selection | [recipe](src/main/java/cc/aoii/chemistry/recipe) |
| Casings, glass, parts, water treatment, wear and cracking | [machine](src/main/java/cc/aoii/chemistry/machine) |
| Multiblock layouts, extensions and port rules | [machine/structure](src/main/java/cc/aoii/chemistry/machine/structure) |
| English and Simplified Chinese names | [lang](src/main/resources/assets/gregtech_chemistry/lang). The build merges [our own texts](src/localization/gregtech_chemistry) from [GTOCEuM](https://github.com/ajtn123/GTOCEuM/tree/26.1.2/localization/mit) into them. Edit those there and run its `port-lang` |

Use existing GT8 materials when they already define a substance. Add new substances through the
material registry so GT8 supplies fluid storage, tags, buckets and models. A recipe group receives
a reload-scoped `RecipeBook`. It can use standard GT8 machines directly or request a `ChemicalProcess`
and skip operations whose controller is unavailable. Groups that need additional ingredients take a
typed `Inputs` interface. Keep pack research, special cleanrooms, heat and vacuum conditions in Core.
The generator pass supplies current fuel values for oxidation recipes on each reload.

### Adding a reaction

1. Start with the families in [Reactions](src/main/java/cc/aoii/chemistry/reaction/Reactions.java).
   Give each [species](src/main/java/cc/aoii/chemistry/reaction/Species.java) a GT material ID,
   phase, quantity per formula unit and composition. Different grades stay distinct. GT8 uses
   1,000 mB per atom for elemental gases. Ammonia takes 3,000 mB of hydrogen and 1,000 mB of
   nitrogen per 1,000 mB of gas. Dust, ingots and hot ingots have distinct bindings. A material
   can appear in several forms without making them interchangeable.
2. Use `Equation.balance` for a unique positive ratio. For a known special yield, specify the
   split explicitly. Both paths validate atoms and charge down to individual mB. Move any known
   loss to `discard` so the machine cannot export it. Put reusable solids and fluids on
   the particular route with `using`. Their charges stay fixed when the batch is divided.
   Use `consumeAid` for a spent additive. The input and loss have the same quantity.
   For a variable grade, name a `Species.stream` and explain the missing assay. Use
   `Equation.declared` for whole batches or [Recovery](src/main/java/cc/aoii/chemistry/reaction/Recovery.java)
   for a one-way separation with partial solids or independent rolls. Put guaranteed
   products first. Each roll uses its own output slot and stores a numerator and denominator.
   Use a [Formulation](src/main/java/cc/aoii/chemistry/reaction/Formulation.java) for a measured
   blend with an unassayed ingredient or product and a fixed charge. Supply a reason for the yield.
   Use `Species.item` for a literal registry item such as dried kelp. When a workpiece
   has a known composition, supply the formula per item. `Route.times` repeats a whole formulation or equation at the
   stated route cost. Only equations support `Route.portion`.
   Losses and unassayed streams cannot be reversed or cancelled through `Equation.combine`.
3. Choose a registration group independently of the equipment. Set costs, selector, heat
   requirements and operating range. Use `Route.heated` for a fixed minimum or `Route.blast`
   for a margin above a hot product's blast temperature. The latter resolves on each reload.
   A pack heat contact uses `contact`. Use `inCleanroom()` for an ordinary cleanroom
   or `inRoom(Room.STERILE)` for a sterile cleanroom. The pack also supports `inRoom(Room.LAW)`.
   Use `inChamber` for a plant setpoint range. Each reverse direction needs its own program.
   The catalog counts circuits, reusable items and retained tanks against machine capacity. GT8 copies
   reactor recipes to large reactors and derives distillery cuts from tower recipes.
   Use `Route.towerOnly()` to omit the stills. A hand-selected cut must leave the automatic
   selectors free for the same feed.
4. Run the [reaction tests](src/test/java/cc/aoii/chemistry/reaction). In the pack, update
   the converter's ownership list when replacing a Core builder. The `chemistry_reactions`
   GameTest checks the resulting recipe map, the carbonate cycle and the salt recovery line.

### Named routes and installed grades

The common catalog contains 1,460 routes. Standalone selects six more, including the
Neutronium powder and foil programs. The 29 standalone catalyst grades bring this to
1,495 named routes. Core supplies 224 material and item keys through
`Reactions.withPackMaterials`. With both optional items and Core's flotation treatments,
the pack has 1,725 named routes before loading catalysts. Core uses Amprosium for the
powder and foil. The same metal feeds cosmic dust dispersal, nanotubes, Neutronium boules
and uranium activation. Using the later metal here would lock the first high-temperature coils.

[InstalledCatalysts](src/main/java/cc/aoii/chemistry/recipe/InstalledCatalysts.java) adds
one formulation for each eligible dust and catalyst pair. Mass sets the duration. In the
tested pack, 39 pairs bring the total to 1,764 routes for 1,717 transformations. These are
743 equations, 468 formulations, 548 recoveries and five isotope selections. GT8 also
makes 480 large reactor copies and 265 separate distillery cuts.
If either optional item is absent, omit the Soul Crystal formulation. The shared entries, including
sand, bone meal and sphalerite, retain the same quantities in both catalogs. The 17 resin
carriers have separate engraving recipes for each installation. Another 21 electrode templates
combine at run time. The catalog checks their ion transfers at startup. For pairs with two
known formulas it also checks the complete equation, including any unrecovered products.
The pack's `gto_electrochemistry` GameTest checks the installed membranes and additional electrodes.
Only the deposition recipe type enables GT8's alternative input paths. This keeps both chlorine
recipes searchable and lets oxygen alone coexist with oxygen plus water. The controller checks
the opposite electrode and installed membranes after lookup and considers each candidate ID once.

The [material handler](src/main/java/cc/aoii/chemistry/recipe/MaterialTreatments.java) builds a
second set of routes from the installed grades on every reload. It handles decomposition,
ore washing and separation, gem crystallization and hot ingot cooling. Each recovery keeps
its GT8 recipe ID and records a forward `material/<machine>/<path>` reaction. The handler
returns control to GT8 if it cannot represent the operation. Alloy smelting still runs after
the cooling pass. A mod that adds ores can change these counts without adding a named route.

The [component overrides](src/main/java/cc/aoii/chemistry/material/ChemicalExtensions.java)
send monazite and bastnäsite through refining. Cooperite returns intermediate platinum and
palladium grades. Electrolyzing six ammonium chloride dusts gives 1,000 mB of nitrogen,
4,000 mB of hydrogen and 1,000 mB of chlorine. For ammonia recovery use the quicklime
route, which only needs two dusts per 1,000 mB of ammonia.

Reactor circuit 3 neutralizes sodium or potassium hydroxide with hydrochloric acid. Mixer circuit 7
dilutes hydrochloric, sulfuric or hydrofluoric acid with water. The tower recovers the acid and
solvent. Both installations prime the peroxide bath in the Arc Furnace. Each coke gem and
400 mB oxygen yields 100 mB anthracene in 400 ticks at 120 EU/t. Ten charges fill the
1,000 mB bath. The oxidation step keeps it and returns the quinone to hydrogenation.

### Declaring a special reaction

Use a special reaction for a workpiece, a tagged feed, a series of chance rolls or a
controller program that cannot be described by a chemical equation or a measured family.
Declare the process, machine, ID, ticks and EU/t with the actual charges. For example,
the sapling recipe accepts every member of the sapling tag.

```java
special(BREWING, BREWING_RECIPES, "biomass_from_sapling", 800, 3)
        .feed(ItemTags.SAPLINGS)
        .feed(Water.getFluid(100))
        .yieldFluid(Biomass.getFluid(100))
        .register(provider);
```

Use `register(book)` in industrial groups so the installation supplies its namespace
and machine requirements. Use `using` for a retained tool or fluid. A selector occupies
a real input slot. Keep each `recover` or `consumeChance` roll separate, with its chance
in parts per 10,000. A tagged ingredient, a workpiece with data components and an
ordinary material grade retain their own matching rules.

The compiler checks ports against the installed machine before writing the GT recipe.
A special reaction has the key `special/<machine>/<path>`, a forward direction and
a `chemistry_special` process. It never generates a reverse route. Only a powered
specimen extractor can use a reusable sample as its entire feed. Electrode and fuel
programs must declare their ion transfer. For those programs the opposite electrode
can supply the only material product. Charging stores the declared energy per mB.
Discharging 200 mB returns 190 mB and waits for output space. Each direction
requires two distinct electrolyte grades. The fluid and its data components
identify the grade. Changing only the amount cannot charge or discharge it.

## Optional integrations

Stellaris uses the GT8 sources for oxygen, hydrogen, oil, diesel and rocket fuel. Chemistry supplies
Blue Liquid and Astrum Liquidus. Stellaris suppliers point directly to these fluids and their
containers. Its built-in data uses the same IDs for tags, recipes and lunar chest loot. The
industrial fluids never join the water tag. The pack uses the GT industry routes for fuel and oxygen.

With GTOCEuM Core loaded, the same registration hooks use GT8 titanium and silicon. Mineralogy
supplies GT8's raw titanium forms. The two lunar structures use GT8 titanium blocks in their palettes.
The changes are scoped to the named mods' own data packs. No registry aliases or save conversion
are installed.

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
