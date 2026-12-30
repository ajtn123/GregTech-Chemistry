// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.Chemistry;
import cc.aoii.chemistry.electrochemistry.IonMembrane;
import cc.aoii.chemistry.fluid.ChemicalPhases;
import cc.aoii.chemistry.item.ChemicalForms;
import cc.aoii.chemistry.machine.ProcessMachines;
import cc.aoii.chemistry.machine.VesselCondition;
import cc.aoii.chemistry.reaction.ReactionCatalog;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;
import cc.aoii.chemistry.reaction.ReactionCatalog.Group;
import cc.aoii.chemistry.reaction.ReactionCatalog.Plan;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;
import cc.aoii.chemistry.reaction.Reactions;
import cc.aoii.chemistry.reaction.Recovery;
import cc.aoii.chemistry.reaction.Species;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.common.data.GTRecipeCategories;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;

/** Bind the same validated plans to the native recipe pass and the pack's reload-scoped recipe book. */
public final class ReactionRecipes {
    private ReactionRecipes() {}

    private static Supplier<ReactionCatalog> catalog = Reactions::standalone;

    /** Select the same materials for the native and industrial passes. Resolve only after registration. */
    public static void useCatalog(Supplier<ReactionCatalog> installed) {
        catalog = java.util.Objects.requireNonNull(installed);
    }

    /** The installation's named catalog plus the grades actually registered by GT and its addons. */
    public static List<Plan> plans(ReactionCatalog named) {
        return Stream.concat(named.plans().stream(), MaterialTreatments.catalog().plans().stream()).toList();
    }

    public static void base(RecipeOutput output) {
        for (var plan : catalog.get().group(Group.BASE)) {
            var route = plan.route();
            var type = machine(route.equipment(), null);
            var recipe = route.equipment().compact() ? type.recipeBuilder(Chemistry.id(route.path()))
                    : type.recipeBuilder(route.path());
            write(plan, recipe, output, ReactionRecipes::itemPrefix);
        }
        ProcessMachines.crafting(output);
    }

    static void material(Plan plan, RecipeOutput output) {
        var route = plan.route();
        var recipe = machine(route.equipment(), null).recipeBuilder(route.path());
        if (route.equipment() == Equipment.CHEMICAL_BATH) recipe.category(GTRecipeCategories.ORE_BATHING);
        write(plan, recipe, output, ReactionRecipes::itemPrefix);
    }

    static void industrial(RecipeBook book, Group group) {
        if (group == Group.BASE) throw new IllegalArgumentException("Use the native pass for base recipes");
        for (var plan : book.catalog().group(group)) {
            var type = machine(plan.route().equipment(), book);
            if (type != null) write(plan, book.recipe(type, plan.route()), book.output(), book.prefixes());
        }
    }

    /** The group picks the namespace. GT8 automatically copies reactor routes into large reactors. */
    private static GTRecipeTypeEntry machine(Equipment equipment, RecipeBook book) {
        return switch (equipment) {
            case REACTOR -> CHEMICAL_RECIPES;
            case LARGE_REACTOR -> LARGE_CHEMICAL_RECIPES;
            case MIXER -> MIXER_RECIPES;
            case FERMENTER -> FERMENTING_RECIPES;
            case BREWER -> BREWING_RECIPES;
            case ARC_FURNACE -> ARC_FURNACE_RECIPES;
            case CENTRIFUGE -> CENTRIFUGE_RECIPES;
            case ASSEMBLER -> ASSEMBLER_RECIPES;
            case MACERATOR -> MACERATOR_RECIPES;
            case EXTRACTOR -> EXTRACTOR_RECIPES;
            case THERMAL_CENTRIFUGE -> THERMAL_CENTRIFUGE_RECIPES;
            case ELECTROMAGNETIC_SEPARATOR -> ELECTROMAGNETIC_SEPARATOR_RECIPES;
            case SIFTER -> SIFTER_RECIPES;
            case CHEMICAL_BATH -> CHEMICAL_BATH_RECIPES;
            case AUTOCLAVE -> AUTOCLAVE_RECIPES;
            case CHEMICAL_VAPOR_DEPOSITION -> book.machine(ChemicalProcess.CHEMICAL_VAPOR_DEPOSITION);
            case BIOCHEMICAL_REACTOR -> book.machine(ChemicalProcess.BIOCHEMICAL_REACTION);
            case CRACKER -> CRACKING_RECIPES;
            case DIGESTION -> book.machine(ChemicalProcess.DIGESTION_TREATMENT);
            case DISSOLUTION -> book.machine(ChemicalProcess.DISSOLUTION_TREATMENT);
            case RARE_EARTH_CENTRIFUGE -> book.machine(ChemicalProcess.RARE_EARTH_CENTRIFUGAL);
            case POLYMERIZER -> book.machine(ChemicalProcess.POLYMERIZATION_REACTOR);
            case DESULFURIZER -> book.machine(ChemicalProcess.DESULFURIZER);
            case PETROCHEMICAL_PLANT -> book.machine(ChemicalProcess.PETROCHEMICAL_PLANT);
            case STEAM_CRACKER -> book.machine(ChemicalProcess.STEAM_CRACKING);
            case SOLIDIFIER -> FLUID_SOLIDFICATION_RECIPES;
            case ELECTROLYZER -> ELECTROLYZER_RECIPES;
            case DISTILLATION -> DISTILLATION_RECIPES;
            case DISTILLERY -> DISTILLERY_RECIPES;
            case VACUUM_FREEZER -> VACUUM_RECIPES;
            case FLUID_HEATER -> FLUID_HEATER_RECIPES;
            case BLAST_FURNACE -> BLAST_RECIPES;
            case ARC_GENERATOR -> book.machine(ChemicalProcess.ARC_GENERATOR);
            case GAS_COMPRESSOR -> book.machine(ChemicalProcess.GAS_COMPRESSOR);
            case COMPACT_GAS_COMPRESSOR -> ProcessMachines.COMPACT_GAS_COMPRESSOR;
            case REACTION_FURNACE -> book.machine(ChemicalProcess.REACTION_FURNACE);
            case DEHYDRATOR -> book.machine(ChemicalProcess.DEHYDRATOR);
            case VACUUM_DRYER -> book.machine(ChemicalProcess.VACUUM_DRYING);
            case CRYSTALLIZER -> book.machine(ChemicalProcess.CRYSTALLIZATION);
            case FUEL_REFINERY -> book.machine(ChemicalProcess.FUEL_REFINING);
            case FLOTATION_CELL -> book.machine(ChemicalProcess.FLOTATING_BENEFICIATION);
            case EVAPORATION_PLANT -> book.machine(ChemicalProcess.EVAPORATION);
            case RETORT -> ProcessMachines.RETORT;
            case EVAPORATOR -> ProcessMachines.EVAPORATOR;
            case FILTER_PRESS -> ProcessMachines.FILTER_PRESS;
        };
    }

    private static void write(Plan plan, GTRecipeBuilder recipe, RecipeOutput output,
                              Function<Species.Form, TagPrefixEntry> prefixes) {
        prepare(recipe, plan.reaction(), plan.route());
        for (var charge : plan.catalysts()) {
            var catalyst = charge.species();
            if (catalyst.form() == Species.Form.ITEM) {
                recipe.notConsumable(item(catalyst, charge.amount()));
            } else if (catalyst.form().solid()) {
                recipe.notConsumable(prefixes.apply(catalyst.form()).value(), material(catalyst), charge.amount());
            } else {
                recipe.notConsumableFluid(fluid(material(catalyst), catalyst, charge.amount()));
            }
        }
        inputs(recipe, plan.batch().inputs(), plan.batch().inputChances(), prefixes);
        var batch = plan.batch();
        var outlets = plan.outlets();
        int beforeRolls = outlets.size() - batch.trailingSolids();
        for (var product : outlets) {
            if (beforeRolls-- == 0) rolls(recipe, batch.rolls(), prefixes);
            output(recipe, product.species(), product.amount(), prefixes);
        }
        if (batch.trailingSolids() == 0) rolls(recipe, batch.rolls(), prefixes);
        recipe.save(output);
    }

    private static void rolls(GTRecipeBuilder recipe, List<Recovery.Roll> rolls,
                              Function<Species.Form, TagPrefixEntry> prefixes) {
        for (var roll : rolls) {
            var product = roll.product();
            var stack = product.form() == Species.Form.ITEM ? item(product, roll.count()) :
                    ChemicalHelper.get(prefixes.apply(product.form()), material(product), roll.count());
            if (roll.maxChance() == 10_000) {
                recipe.chancedOutput(stack, roll.chance());
            } else {
                recipe.chancedOutput(stack, roll.chance() + "/" + roll.maxChance());
            }
        }
    }

    static void prepare(GTRecipeBuilder recipe, String reaction, Route route) {
        recipe.addData(GTRecipe.WAIT_FOR_OUTPUTS, true);
        recipe.addData("chemistry_reaction", reaction);
        recipe.addData("chemistry_direction", route.direction().name().toLowerCase(Locale.ROOT));
        if (route.conditions().steel()) recipe.addData("chemistry_steel", true);
        if (route.equipment().controlled()) recipe.addCondition(new VesselCondition(route));
        switch (route.conditions().room()) {
            case NONE -> {}
            case CLEAN -> recipe.cleanroom(CleanroomType.CLEANROOM);
            case STERILE -> recipe.cleanroom(CleanroomType.STERILE_CLEANROOM);
            case LAW -> recipe.cleanroom(java.util.Objects.requireNonNull(
                    CleanroomType.getByName("law_cleanroom"), "Missing Law Cleanroom"));
        }
        if (route.conditions().towerOnly()) recipe.disableDistilleryRecipes(true);
        if (route.circuit() > 0) recipe.circuitMeta(route.circuit());
        int coil = route.coil().resolve(s -> material(s).getBlastTemperature());
        if (coil > 0) recipe.blastFurnaceTemp(coil);
        recipe.duration(route.cost().ticks()).EUt(route.cost().euPerTick());
    }

    static void inputs(GTRecipeBuilder recipe, Map<Species, Integer> inputs) {
        inputs(recipe, inputs, Map.of(), ReactionRecipes::itemPrefix);
    }

    private static void inputs(GTRecipeBuilder recipe, Map<Species, Integer> inputs, Map<Species, Integer> chances,
                               Function<Species.Form, TagPrefixEntry> prefixes) {
        inputs.forEach((species, amount) -> {
            if (chances.containsKey(species)) {
                var stack = species.form() == Species.Form.ITEM ? item(species, amount) :
                        ChemicalHelper.get(prefixes.apply(species.form()), material(species), amount);
                recipe.chancedInput(stack, chances.get(species));
                return;
            }
            if (species.form() == Species.Form.ITEM) {
                recipe.inputItems(item(species, amount));
                return;
            }
            var material = material(species);
            if (species.form().solid()) recipe.inputItems(prefixes.apply(species.form()), material, amount);
            else recipe.inputFluids(fluid(material, species, amount));
        });
    }

    public static void outputs(GTRecipeBuilder recipe, Map<Species, Integer> outputs) {
        outputs.forEach((species, amount) -> output(recipe, species, amount, ReactionRecipes::itemPrefix));
    }

    private static void output(GTRecipeBuilder recipe, Species species, int amount,
                               Function<Species.Form, TagPrefixEntry> prefixes) {
        if (species.form() == Species.Form.ITEM) {
            recipe.outputItems(item(species, amount));
            return;
        }
        var material = material(species);
        if (species.form() == Species.Form.ION_MEMBRANE && IonMembrane.of(material) == null) {
            throw new IllegalStateException("No membrane durability grade for " + species.id());
        }
        if (species.form().solid()) recipe.outputItems(prefixes.apply(species.form()), material, amount);
        else recipe.outputFluids(fluid(material, species, amount));
    }

    public static TagPrefixEntry itemPrefix(Species.Form form) {
        return switch (form) {
            case DUST -> TagPrefix.dust;
            case SMALL_DUST -> TagPrefix.dustSmall;
            case TINY_DUST -> TagPrefix.dustTiny;
            case IMPURE_DUST -> TagPrefix.dustImpure;
            case PURE_DUST -> TagPrefix.dustPure;
            case ORE -> TagPrefix.ore;
            case CRUSHED_ORE -> TagPrefix.crushed;
            case PURIFIED_ORE -> TagPrefix.crushedPurified;
            case REFINED_ORE -> TagPrefix.crushedRefined;
            case ROCK -> TagPrefix.rock;
            case DYE -> TagPrefix.dye;
            case FRAME -> TagPrefix.frameGt;
            case ION_MEMBRANE -> ChemicalForms.ION_MEMBRANE;
            case CATALYST -> ChemicalForms.CATALYST;
            case ROD -> TagPrefix.rod;
            case LONG_ROD -> TagPrefix.rodLong;
            case GEM -> TagPrefix.gem;
            case CHIPPED_GEM -> TagPrefix.gemChipped;
            case FLAWED_GEM -> TagPrefix.gemFlawed;
            case FLAWLESS_GEM -> TagPrefix.gemFlawless;
            case EXQUISITE_GEM -> TagPrefix.gemExquisite;
            case INGOT -> TagPrefix.ingot;
            case NUGGET -> TagPrefix.nugget;
            case HOT_INGOT -> TagPrefix.ingotHot;
            case PLATE -> TagPrefix.plate;
            case DENSE_PLATE -> TagPrefix.plateDense;
            case BOLT -> TagPrefix.bolt;
            case FOIL -> TagPrefix.foil;
            case FLAKE, MILLED, CRYSTAL_SEED, ARTIFICIAL_GEM, NANO, NANITES, PARTICLE_SOURCE ->
                    throw new IllegalStateException("The pack must supply its prefix for " + form);
            case LIQUID, GAS, PLASMA, DISCHARGED, ITEM ->
                    throw new IllegalArgumentException("Expected a material prefix, got " + form);
        };
    }

    private static ItemStack item(Species species, int count) {
        var key = Identifier.parse(species.id());
        if (!BuiltInRegistries.ITEM.containsKey(key)) throw new IllegalStateException("Missing item " + key);
        var stack = new ItemStack(BuiltInRegistries.ITEM.getValue(key), count);
        if (stack.isEmpty() || count > stack.getMaxStackSize()) throw new IllegalArgumentException("Invalid charge " + stack);
        return stack;
    }

    private static FluidStack fluid(Material material, Species species, int amount) {
        var phase = switch (species.form()) {
            case GAS -> FluidStorageKeys.GAS;
            case LIQUID -> FluidStorageKeys.LIQUID;
            case PLASMA -> FluidStorageKeys.PLASMA;
            case DISCHARGED -> ChemicalPhases.ENERGY_RELEASE;
            default -> throw new IllegalArgumentException("Expected a fluid for " + species.id());
        };
        var fluid = material.getFluid(phase, amount);
        if (fluid.isEmpty()) throw new IllegalStateException("Missing " + species.form() + " for " + species.id());
        return fluid;
    }

    private static Material material(Species species) {
        var material = GTRegistries.MATERIALS.getValue(Identifier.parse(species.id()));
        if (material == null) throw new IllegalStateException("Unbound reaction material " + species.id());
        return material;
    }
}
