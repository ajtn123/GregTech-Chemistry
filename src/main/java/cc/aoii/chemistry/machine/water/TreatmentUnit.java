// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.

package cc.aoii.chemistry.machine.water;

import cc.aoii.chemistry.material.IndustrialGases;
import cc.aoii.chemistry.material.WaterTreatment;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import com.gregtechceu.gtceu.utils.GTUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static cc.aoii.chemistry.machine.water.TreatmentSupplies.grade;

/** A satellite of a treatment plant. A plant owns the clock and pays the power cost of every selected unit. */
public abstract class TreatmentUnit extends WorkableMultiblockMachine {
    public static final int MB_PER_PARALLEL = Purification.BATCH_MB;
    public static final int MAX_UNIT_PARALLEL = Integer.MAX_VALUE / MB_PER_PARALLEL;
    public final long multiple;
    private final Purification.Stage stage;
    @SaveField private int unitParallel = MAX_UNIT_PARALLEL;
    @SaveField private long eut;
    @SaveField protected long inputCount;
    @SaveField protected int chance;
    private GTRecipe prepared;

    protected TreatmentUnit(BlockEntityCreationInfo info, Purification.Stage stage) {
        super(info, new UnitLogic());
        this.stage = stage;
        multiple = stage.powerFactor();
    }

    public final boolean isRunning() {
        return isFormed() && (getRecipeLogic().isWorking() || getRecipeLogic().isWaiting());
    }

    public final long powerUsage() { return eut; }
    public final int getUnitParallel() { return unitParallel; }
    public final @Nullable GTRecipe getPreparedRecipe() { return prepared; }
    public double getSuccessChance() { return chance; }

    public final void setUnitParallel(int limit) {
        unitParallel = Math.clamp(limit, 1, MAX_UNIT_PARALLEL);
        setChanged();
    }

    protected boolean ready() { return true; }
    protected void onCycleTick() {}
    protected void onLogicReset() {}

    /** Reserve the feed and optional boosters together. Setup performs the actual drain. */
    public final long prepare(long availableEU) {
        prepared = null;
        eut = 0;
        inputCount = 0;
        if (!ready()) return 0;
        int previous = stage.ordinal();
        Fluid feed = previous == 0 ? Fluids.WATER : grade(previous);
        inputCount = Math.min(fluidAmount(feed), Purification.throughput(availableEU, multiple, unitParallel));
        long ozone = 0;
        if (stage == Purification.Stage.OZONATION) {
            var gas = IndustrialGases.Ozone.getFluid();
            ozone = fluidAmount(gas);
            if (ozone > Purification.OZONE_LIMIT) {
                inputFluid(gas, ozone);
                var level = getLevel();
                if (level != null) {
                    var pos = getBlockPos();
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    GTUtil.doExplosion(level, pos, 10);
                }
                return 0;
            }
            inputCount = Math.min(inputCount, ozone * 10_000);
        }
        if (inputCount <= 0) return 0;
        var inputs = new ArrayList<>(List.of(stack(feed, inputCount)));
        var cycle = GTRecipeBuilder.ofRaw().duration(Purification.CYCLE_TICKS);
        if (previous < 2) {
            long output = Purification.output(inputCount);
            if (output == 0) return 0;
            if (previous == 1 && inputCount >= 10_000) {
                inputs.add(stack(IndustrialGases.Ozone.getFluid(), inputCount / 10_000));
            }
            Purification.Booster boost = (number, amount) -> {
                if (amount <= 0) return false;
                inputs.add(stack(grade(number), amount));
                if (matches(GTRecipeBuilder.ofRaw().inputFluids(inputs.toArray(FluidStack[]::new)).build())) return true;
                inputs.removeLast();
                return false;
            };
            chance = previous == 0 ? Purification.clarification(output / 10, boost) :
                    Purification.ozonation(output / 10, ozone, boost);
            cycle.outputFluids(stack(GTValues.RNG.nextInt(100) < chance ? grade(previous + 1) : feed, output));
        }
        var job = cycle.inputFluids(inputs.toArray(FluidStack[]::new)).build();
        if (!matches(job)) return 0;
        eut = Purification.power(inputCount, multiple);
        if (eut > 0) prepared = job;
        return eut;
    }

    protected final boolean backwash(int clog, Item scrap) {
        var wash = Purification.Backwash.forClog(clog, GTValues.RNG::nextInt);
        var clean = GTRecipeBuilder.ofRaw()
                .inputFluids(stack(GTMaterials.Air.getFluid(), wash.air()), stack(Fluids.WATER, wash.water()))
                .outputItems(new ItemStack(scrap, wash.scrap())).build();
        return matches(clean) && transfer(clean, IO.IN) && transfer(clean, IO.OUT);
    }

    protected final long takeChloride() {
        var reagent = WaterTreatment.PolyAluminiumChloride.getFluid();
        long dose = Math.min(Integer.MAX_VALUE, fluidAmount(reagent));
        return inputFluid(reagent, dose) ? dose : 0;
    }

    protected final void flocculate(long chloride) {
        outputFluid(WaterTreatment.FlocculationWasteSolution.getFluid(), chloride);
        outputFluid(grade(GTValues.RNG.nextDouble() * 100 < Purification.flocculation(chloride) ? 3 : 2),
                Purification.output(inputCount));
    }

    protected final float neutralize(float ph) {
        var base = ChemicalHelper.get(TagPrefix.dust, GTMaterials.SodiumHydroxide).getItem();
        var acid = GTMaterials.HydrochloricAcid.getFluid();
        long count = 0;
        for (var bus : getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP)) {
            for (var value : bus.getContents()) {
                if (value instanceof ItemStack stack && stack.is(base)) count += stack.getCount();
            }
        }
        int hydroxide = (int) Math.min(count, Integer.MAX_VALUE);
        int hcl = (int) Math.min(fluidAmount(acid), Integer.MAX_VALUE);
        if (hydroxide > 0 && !handle(GTRecipeBuilder.ofRaw().inputItems(new ItemStack(base, hydroxide)).build(), IO.IN)) {
            hydroxide = 0;
        }
        return Purification.addReagents(ph, hydroxide, inputFluid(acid, hcl) ? hcl : 0);
    }

    protected final Purification.ThermalCycle exchangeHeat(Purification.ThermalCycle state) {
        var liquid = GTMaterials.Helium.getFluid(FluidStorageKeys.LIQUID);
        var plasma = GTMaterials.Helium.getFluid(FluidStorageKeys.PLASMA);
        var exhaust = GTMaterials.Helium.getFluid();
        int cold = (int) Math.min(Purification.HELIUM_LIQUID_LIMIT, fluidAmount(liquid));
        int hot = (int) Math.min(Purification.HELIUM_PLASMA_LIMIT, fluidAmount(plasma));
        if (inputFluid(liquid, cold)) {
            state = state.cool(cold, GTValues.RNG.nextDouble());
            outputFluid(exhaust, cold);
        }
        if (inputFluid(plasma, hot)) {
            state = state.heat(hot, GTValues.RNG.nextDouble());
            outputFluid(exhaust, hot);
        }
        if (state.overheated()) {
            outputFluid(IndustrialGases.SupercriticalSteam.getFluid(), 9 * inputCount);
            inputCount = 0;
        }
        return state.finishTick();
    }

    protected final Purification.GasCheck checkGas(FluidStack requested) {
        var reagents = new HashMap<Fluid, Long>();
        var feed = grade(6);
        for (var hatch : getCapabilitiesFlat(IO.IN, FluidRecipeCapability.CAP)) {
            for (var value : hatch.getContents()) {
                if (value instanceof FluidStack fluid && !fluid.isEmpty() && fluid.getFluid() != feed) {
                    reagents.merge(fluid.getFluid(), (long) fluid.getAmount(), Long::sum);
                }
            }
        }
        long amount = requested.isEmpty() ? 0 : reagents.getOrDefault(requested.getFluid(), 0L);
        reagents.forEach(this::inputFluid);
        return Purification.degas(requested.getAmount(), amount, reagents.size());
    }

    private static FluidStack stack(Fluid fluid, long amount) {
        return new FluidStack(fluid, (int) Math.min(Integer.MAX_VALUE, amount));
    }

    private long fluidAmount(Fluid fluid) {
        long total = 0;
        for (var hatch : getCapabilitiesFlat(IO.IN, FluidRecipeCapability.CAP)) {
            for (var value : hatch.getContents()) {
                if (value instanceof FluidStack held && held.getFluid() == fluid) total += held.getAmount();
            }
        }
        return total;
    }

    private boolean matches(GTRecipe job) {
        return RecipeHelper.matchContents(this, job).isSuccess();
    }

    private boolean transfer(GTRecipe job, IO io) {
        return RecipeHelper.handleRecipeIO(this, job, io, getRecipeLogic().getChanceCaches()).isSuccess();
    }

    private boolean handle(GTRecipe job, IO io) {
        return matches(job) && transfer(job, io);
    }

    protected final boolean inputFluid(Fluid fluid, long amount) {
        return amount > 0 && handle(GTRecipeBuilder.ofRaw().inputFluids(stack(fluid, amount)).build(), IO.IN);
    }

    protected final boolean outputFluid(Fluid fluid, long amount) {
        return amount <= 0 || handle(GTRecipeBuilder.ofRaw().outputFluids(stack(fluid, amount)).build(), IO.OUT);
    }

    protected final boolean outputItem(Item item, int count) {
        return count <= 0 || handle(GTRecipeBuilder.ofRaw().outputItems(new ItemStack(item, count)).build(), IO.OUT);
    }

    /** Satellites are driven by the plant, including pause, abort and single-cycle mode. */
    private static final class UnitLogic extends RecipeLogic {
        @Override public void serverTick() {}
        @Override public void findAndHandleRecipe() {}

        @Override
        public void resetRecipeLogic() {
            super.resetRecipeLogic();
            if (getMachine() instanceof TreatmentUnit unit) unit.onLogicReset();
        }

        @Override
        public void onRecipeFinish() {
            getRLMachine().afterWorking();
            if (lastRecipe != null) handleRecipeIO(lastRecipe, IO.OUT);
            lastRecipe = null;
            setStatus(suspendAfterFinish ? Status.SUSPEND : Status.IDLE);
            suspendAfterFinish = false;
            progress = duration = 0;
            isActive = false;
        }
    }
}
