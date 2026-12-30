// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.recipe;

import cc.aoii.chemistry.reaction.SpecialReaction;
import cc.aoii.chemistry.reaction.Species;
import cc.aoii.chemistry.reaction.SpecialReaction.Phase;
import cc.aoii.chemistry.reaction.SpecialReaction.Port;
import cc.aoii.chemistry.reaction.SpecialReaction.Process;
import cc.aoii.chemistry.reaction.SpecialReaction.Role;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.gregtechceu.gtceu.utils.TagUtil;
import net.minecraft.core.Holder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import static cc.aoii.chemistry.reaction.SpecialReaction.CERTAIN;
import static cc.aoii.chemistry.reaction.SpecialReaction.Role.*;

/**
 * Bind special reactions to installed grades. All ports and requirements are collected first.
 * Only a validated declaration can reach the GT writer. The writer retains the order of independent
 * rolls, the exact components of stacks and GT's own material/tag resolution.
 */
public final class SpecialRecipe {
    public static final String PROCESS = "chemistry_special";

    private sealed interface Grade permits MaterialGrade, Workpiece, Alternatives, Fluid {}
    private record MaterialGrade(MaterialEntry binding) implements Grade {}
    private record Workpiece(ItemStack item) implements Grade {}
    private record Alternatives(Ingredient items) implements Grade {}
    private record Fluid(FluidStack fluid) implements Grade {}
    @FunctionalInterface private interface Requirement { void apply(GTRecipeBuilder target); }

    private final Process process;
    private final GTRecipeTypeEntry machine;
    private final Identifier id;
    private final int ticks;
    private final long eu;
    private final List<Port<Grade>> ports = new ArrayList<>();
    private final List<Requirement> requirements = new ArrayList<>();
    private int circuit;

    private SpecialRecipe(Process process, GTRecipeTypeEntry machine, Identifier id, int ticks, long eu) {
        this.process = Objects.requireNonNull(process);
        this.machine = Objects.requireNonNull(machine);
        this.id = Objects.requireNonNull(id);
        this.ticks = ticks;
        this.eu = eu;
    }

    public static SpecialRecipe special(Process process, GTRecipeTypeEntry machine, Identifier id, int ticks, long eu) {
        return new SpecialRecipe(process, machine, id, ticks, eu);
    }

    public static SpecialRecipe special(Process process, GTRecipeTypeEntry machine, String id, int ticks, long eu) {
        return special(process, machine, GTCEu.id(id), ticks, eu);
    }

    private SpecialRecipe solid(Role role, Grade grade, int count, int chance) {
        ports.add(new Port<>(grade, Phase.SOLID, role, count, chance));
        return this;
    }

    private SpecialRecipe solid(Role role, ItemStack stack, int chance) {
        if (stack.isEmpty()) throw new IllegalArgumentException("Empty workpiece for " + id);
        return solid(role, new Workpiece(stack.copyWithCount(1)), stack.getCount(), chance);
    }

    private SpecialRecipe grade(Role role, Holder<TagPrefix> form, Holder<Material> substance, int count) {
        return solid(role, new MaterialGrade(new MaterialEntry(form, substance)), count, role == TOOL ? 0 : CERTAIN);
    }

    private SpecialRecipe fluid(Role role, FluidStack stack, int chance) {
        if (stack.isEmpty()) throw new IllegalArgumentException("Empty fluid for " + id);
        ports.add(new Port<>(new Fluid(stack.copyWithAmount(1)), Phase.FLUID, role, stack.getAmount(), chance));
        return this;
    }

    public SpecialRecipe feed(Holder<TagPrefix> form, Holder<Material> substance, int count) {
        return grade(FEED, form, substance, count);
    }

    public SpecialRecipe feed(Holder<TagPrefix> form, Holder<Material> substance) { return feed(form, substance, 1); }
    public SpecialRecipe feed(Holder<TagPrefix> form, Material substance, int count) {
        return solid(FEED, new MaterialGrade(new MaterialEntry(form, substance)), count, CERTAIN);
    }
    public SpecialRecipe feed(Holder<TagPrefix> form, Material substance) { return feed(form, substance, 1); }
    public SpecialRecipe feed(ItemStack item) { return solid(FEED, item, CERTAIN); }
    public SpecialRecipe feed(ItemLike item, int count) { return feed(new ItemStack(item, count)); }
    public SpecialRecipe feed(ItemLike item) { return feed(item, 1); }
    public SpecialRecipe feed(Ingredient items, int count) { return solid(FEED, new Alternatives(items), count, CERTAIN); }
    public SpecialRecipe feed(Ingredient items) { return feed(items, 1); }
    public SpecialRecipe feed(TagKey<Item> tag, int count) { return feed(TagUtil.ingredient(tag), count); }
    public SpecialRecipe feed(TagKey<Item> tag) { return feed(tag, 1); }
    public SpecialRecipe feed(FluidStack stack) { return fluid(FEED, stack, CERTAIN); }
    public SpecialRecipe feedFluid(Holder<Material> fluid, int amount) { return feed(fluid.value().getFluid(amount)); }
    public SpecialRecipe consumeChance(ItemStack item, int chance) { return solid(FEED, item, chance); }
    public SpecialRecipe consumeChance(FluidStack stack, int chance) { return fluid(FEED, stack, chance); }

    public SpecialRecipe using(Holder<TagPrefix> form, Holder<Material> substance, int count) {
        return grade(TOOL, form, substance, count);
    }

    public SpecialRecipe using(Holder<TagPrefix> form, Holder<Material> substance) { return using(form, substance, 1); }
    public SpecialRecipe using(Ingredient items) { return solid(TOOL, new Alternatives(items), 1, 0); }
    public SpecialRecipe using(ItemStack item) { return solid(TOOL, item, 0); }
    public SpecialRecipe using(ItemLike item) { return using(new ItemStack(item)); }
    public SpecialRecipe using(FluidStack stack) { return fluid(TOOL, stack, 0); }

    public SpecialRecipe yieldItem(Holder<TagPrefix> form, Holder<Material> substance, int count) {
        return grade(PRODUCT, form, substance, count);
    }

    public SpecialRecipe yieldItem(Holder<TagPrefix> form, Holder<Material> substance) { return yieldItem(form, substance, 1); }
    public SpecialRecipe yieldItem(Holder<TagPrefix> form, Material substance) {
        return solid(PRODUCT, new MaterialGrade(new MaterialEntry(form, substance)), 1, CERTAIN);
    }
    public SpecialRecipe yieldItem(ItemStack item) { return solid(PRODUCT, item, CERTAIN); }
    public SpecialRecipe yieldItem(ItemLike item, int count) { return yieldItem(new ItemStack(item, count)); }
    public SpecialRecipe yieldItem(ItemLike item) { return yieldItem(item, 1); }
    public SpecialRecipe yieldFluid(FluidStack stack) { return fluid(PRODUCT, stack, CERTAIN); }
    public SpecialRecipe recover(Holder<TagPrefix> form, Holder<Material> material, int count, int chance) {
        return recover(ChemicalHelper.get(form, material, count), chance);
    }
    public SpecialRecipe recover(Holder<TagPrefix> form, Holder<Material> material, int chance) {
        return recover(form, material, 1, chance);
    }
    public SpecialRecipe recover(ItemStack stack, int chance) { return solid(PRODUCT, stack, chance); }
    public SpecialRecipe recover(FluidStack stack, int chance) { return fluid(PRODUCT, stack, chance); }

    /** Use catalog grades as-is for previews with a separate controller program. */
    public SpecialRecipe feeds(Map<Species, Integer> grades) {
        grades.forEach((grade, amount) -> port(grade, amount, FEED));
        return this;
    }

    public SpecialRecipe products(Map<Species, Integer> grades) {
        grades.forEach((grade, amount) -> port(grade, amount, PRODUCT));
        return this;
    }

    private void port(Species grade, int amount, Role role) {
        if (grade.form() == Species.Form.ITEM) solid(role, ReactionRecipes.item(grade, amount), CERTAIN);
        else if (grade.form().solid()) {
            var entry = new MaterialEntry(ReactionRecipes.itemPrefix(grade.form()), ReactionRecipes.material(grade));
            solid(role, new MaterialGrade(entry), amount, CERTAIN);
        } else fluid(role, ReactionRecipes.fluid(ReactionRecipes.material(grade), grade, amount), CERTAIN);
    }

    public SpecialRecipe circuit(int selector) {
        if (selector <= 0 || circuit != 0) throw new IllegalArgumentException("Invalid circuit for " + id);
        circuit = selector;
        return this;
    }

    private SpecialRecipe require(Requirement condition) {
        requirements.add(condition);
        return this;
    }

    public SpecialRecipe room(CleanroomType type) { return require(recipe -> recipe.cleanroom(type)); }
    public SpecialRecipe kelvin(int heat) {
        if (heat <= 0) throw new IllegalArgumentException("Invalid coil temperature for " + id);
        return require(recipe -> recipe.blastFurnaceTemp(heat));
    }
    public SpecialRecipe condition(RecipeCondition<?> condition) { return require(recipe -> recipe.addCondition(condition)); }
    public SpecialRecipe dimension(ResourceKey<Level> dimension) { return require(recipe -> recipe.dimension(dimension)); }
    public SpecialRecipe mana(long perTick) { return require(recipe -> recipe.MANAt(perTick)); }
    public SpecialRecipe parameter(String key, int value) { return require(recipe -> recipe.addData(key, value)); }
    public SpecialRecipe parameter(String key, long value) { return require(recipe -> recipe.addData(key, value)); }
    public SpecialRecipe parameter(String key, boolean value) { return require(recipe -> recipe.addData(key, value)); }
    public SpecialRecipe parameter(String key, String value) { return require(recipe -> recipe.addData(key, value)); }
    public SpecialRecipe parameter(String key, CompoundTag value) {
        var snapshot = value.copy();
        return require(recipe -> recipe.addData(key, snapshot));
    }
    public SpecialRecipe materialInfo() { return require(recipe -> recipe.addMaterialInfo(true)); }

    /** Use the original registration pass, including pack-specific research and machine requirements. */
    public void register(RecipeBook book) {
        write(book.recipe(machine, id.getPath()), book.output());
    }

    public void register(RecipeOutput output) {
        write(machine.recipeBuilder(id), output);
    }

    private void write(GTRecipeBuilder target, RecipeOutput output) {
        var reaction = new SpecialReaction<>(machine.get().id.getPath(), id.getPath(), process, ports, circuit, ticks,
                eu, requirements);
        var items = ItemRecipeCapability.CAP;
        var fluids = FluidRecipeCapability.CAP;
        reaction.checkCapacity(machine.getMaxInputs(items), machine.getMaxOutputs(items),
                machine.getMaxInputs(fluids), machine.getMaxOutputs(fluids));
        target.addData("chemistry_reaction", reaction.key()).addData("chemistry_direction", "forward")
                .addData(PROCESS, reaction.process().name().toLowerCase(Locale.ROOT));
        if (reaction.circuit() > 0) target.circuitMeta(reaction.circuit());
        for (var port : reaction.ports()) bind(target, port);
        for (var requirement : reaction.requirements()) requirement.apply(target);
        target.duration(reaction.ticks());
        if (reaction.euPerTick() != 0) target.EUt(reaction.euPerTick());
        target.save(output);
    }

    private static void bind(GTRecipeBuilder recipe, Port<Grade> port) {
        int amount = port.amount();
        switch (port.grade()) {
            case MaterialGrade material -> {
                var entry = material.binding();
                switch (port.role()) {
                    case FEED -> recipe.inputItems(entry, amount);
                    case PRODUCT -> recipe.outputItems(entry, amount);
                    case TOOL -> recipe.notConsumable(entry.tagPrefix(), entry.material(), amount);
                }
            }
            case Alternatives alternatives -> {
                if (port.role() == TOOL) recipe.notConsumable(alternatives.items());
                else recipe.inputItems(alternatives.items(), amount);
            }
            case Workpiece workpiece -> {
                var stack = workpiece.item().copyWithCount(amount);
                if (port.rolled()) {
                    if (port.output()) recipe.chancedOutput(stack, port.chance());
                    else recipe.chancedInput(stack, port.chance());
                } else switch (port.role()) {
                    case FEED -> recipe.inputItems(stack);
                    case PRODUCT -> recipe.outputItems(stack);
                    case TOOL -> recipe.notConsumable(stack);
                }
            }
            case Fluid fluid -> {
                var stack = fluid.fluid().copyWithAmount(amount);
                if (port.rolled()) {
                    if (port.output()) recipe.chancedOutput(stack, port.chance());
                    else recipe.chancedInput(stack, port.chance());
                } else switch (port.role()) {
                    case FEED -> recipe.inputFluids(stack);
                    case PRODUCT -> recipe.outputFluids(stack);
                    case TOOL -> recipe.notConsumableFluid(stack);
                }
            }
        }
    }
}
