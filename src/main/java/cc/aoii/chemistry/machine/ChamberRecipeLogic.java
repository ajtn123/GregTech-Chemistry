// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

import cc.aoii.chemistry.machine.ChamberSchedule.Capacity;
import cc.aoii.chemistry.machine.ChamberSchedule.Demand;
import cc.aoii.chemistry.machine.ChamberSchedule.State;
import cc.aoii.chemistry.reaction.OperatingWindow.Limit;
import cc.aoii.chemistry.reaction.OperatingWindow.Rating;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.machine.multiblock.CoilWorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;
import com.gregtechceu.gtceu.api.sync_system.ClassSyncData;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.google.common.math.LongMath;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * One server subscription for all chambers. The ordinary GT progress fields mirror a job for external
 * observers. Only the tagged paid batches and per-slot controls below own work across a save or repair.
 */
public final class ChamberRecipeLogic extends RecipeLogic implements ChamberSchedule.Jobs {
    public static final int MAX_PARALLELS = 65536;
    private static final String SLOT = "chemical_chamber";

    static {
        // GT copies the parent's save map for each class. Keep the client fields and the shared
        // transformers intact. The paid list already contains the exact job, including its rolls.
        ClassSyncData.getClassData(ChamberRecipeLogic.class).getServerSaveFields().keySet()
                .removeAll(List.of("lastRecipe", "lastUnrolledRecipe", "lastOriginRecipe"));
    }

    private final ChamberLayout layout;
    @SaveField private int enabled;
    @SaveField private int sharedInputs;
    @SaveField private int sharedOutputs;
    @SaveField private int[] requested;
    @SaveField private int[] kelvin;
    @SaveField private int[] kpa;
    @SaveField private int[] elapsed;
    @SaveField private int[] modes;
    @SaveField private int[] sources;
    @SaveField private int nextChamber;
    @SaveField private int nextPaid;
    @SaveField private int displayed = -1;
    @SaveField private final List<String> locks = new ArrayList<>();
    @SaveField private final List<GTRecipe> paid = new ArrayList<>();

    private final ChamberSchedule schedule;
    private final ChamberPorts ports;
    private final ChamberOrders orders = new ChamberOrders(this);
    private final GTRecipe[] jobs;
    private final GTRecipe[] originals;
    private final Identifier[] previews;
    private final Demand[] demands;
    private final Limit[] limits;
    private final Component[] details;
    private GTRecipeType selectedType;
    private long coilCapacity;
    private int installed;
    private long power;
    private Rating rating = ChamberProgram.plantRating(293);
    private IRecipeCapabilityHolder selected;
    private int parallelLimit = 1;
    private long voltageLimit = Long.MAX_VALUE;
    private boolean searchPending;
    private boolean dispatching;
    private boolean checkedParts;
    private boolean canWork;
    private GTRecipe explicit;
    private int admitted = -1;
    private Demand offer;
    private State blocked;

    private CoilWorkableElectricMultiblockMachine plant() {
        return (CoilWorkableElectricMultiblockMachine) getMachine();
    }

    public ChamberRecipeLogic() {
        this(ChamberLayout.PLANT);
    }

    public ChamberRecipeLogic(ChamberLayout layout) {
        this.layout = layout;
        schedule = new ChamberSchedule(layout);
        ports = new ChamberPorts(layout);
        int size = layout.size;
        enabled = sharedInputs = sharedOutputs = (1 << size) - 1;
        requested = new int[size];
        Arrays.fill(requested, 1);
        kelvin = new int[size];
        kpa = new int[size];
        elapsed = new int[size];
        modes = new int[size];
        sources = new int[size];
        jobs = new GTRecipe[size];
        originals = new GTRecipe[size];
        previews = new Identifier[size];
        demands = new Demand[size];
        limits = new Limit[size];
        details = new Component[size];
    }

    public ChamberLayout layout() { return layout; }

    public void form(String name, int threads, long coilParallels) {
        if (isRemote() || !plant().isFormed()) return;
        if (layout == ChamberLayout.COMPLEX) {
            installed = layout.installed(threads);
            coilCapacity = coilParallels;
        } else {
            int extensions = 0;
            var pipe = ChemicalEquipment.Casing.HIGH_PRESSURE_PIPE_CASING.entry.get();
            for (var entry : plant().getPatternState(name).getCache().values()) {
                if (entry.getBlockState().is(pipe)) extensions++;
            }
            installed = layout.installed(extensions);
        }
        rating = ChamberProgram.plantRating(plant().getCoilType().getCoilTemperature());
        var source = plant().getEnergyContainer();
        power = LongMath.saturatedMultiply(source.getInputVoltage(), source.getInputAmperage());
        ports.attach(plant());
        ports.rebuild(sharedInputs, sharedOutputs, sources);
        restore();
        markLastRecipeDirty();
        updateTickSubscription();
    }

    public void detach() {
        installed = 0;
        coilCapacity = 0;
        power = 0;
        releaseView();
        ports.clear();
        schedule.restore(nextChamber, nextPaid);
        Arrays.fill(previews, null);
    }

    private void restore() {
        Arrays.fill(jobs, null);
        Arrays.fill(demands, null);
        Arrays.fill(originals, null);
        Arrays.fill(limits, Limit.NONE);
        Arrays.fill(details, null);
        Arrays.fill(previews, null);
        int first = -1;
        for (var job : paid) {
            int slot = job.data.getIntOr(SLOT, -1);
            if (slot < 0 || slot >= layout.size || jobs[slot] != null) continue;
            if (first < 0 || slot == displayed) first = slot;
            jobs[slot] = job;
            originals[slot] = orders.resolve(job.id);
            demands[slot] = Demand.atPressure(job.parallels, job.getInputEUt().getTotalEU(),
                    job.data.getIntOr("vessel_kpa", 0));
        }
        // Suspended controllers may wait indefinitely for a falling redstone edge. Restore the
        // probe immediately without dispatching a job or changing the saved suspension state.
        if (mirror(first)) getSyncDataHolder().resyncAllFields();
        schedule.restore(nextChamber, nextPaid);
    }

    @Override public void onMachineLoad() {
        super.onMachineLoad();
        if (!isRemote() && (installed > 0 || !paid.isEmpty())) restore();
    }

    public GTRecipeType scopedType() { return selectedType; }

    /** Zero follows the controller. A pin selects one of the definition's registered recipe types. */
    public int mode(int slot) { return modes[slot]; }
    public int source(int slot) { return sources[slot]; }

    public GTRecipeType programType(int slot) {
        int choice = modes[slot];
        var types = plant().getRecipeTypes();
        int index = choice == 0 ? plant().getActiveRecipeType() : choice - 1;
        return types[index >= 0 && index < types.length ? index : 0];
    }

    /** A physical inlet can still be addressed when distinct supplies preclude a pooled preview. */
    public boolean routesInput(int slot, MultiblockPartMachine part) {
        return slot >= 0 && slot < installed && !isRemote() && part != null && !part.isRemoved()
                && (ports.inputs(part, sharedInputs) & (1 << slot)) != 0;
    }

    /** Recipe maps reachable from a physical inlet, including paused chambers that can resume. */
    public List<GTRecipeType> inputTypes(MultiblockPartMachine part) {
        int mask = ports.inputs(part, sharedInputs);
        var types = new ArrayList<GTRecipeType>();
        for (int slot = 0; slot < installed; slot++) {
            if ((mask & (1 << slot)) == 0) continue;
            var type = programType(slot);
            if (!types.contains(type)) types.add(type);
        }
        return types;
    }

    boolean supports(GTRecipe recipe) {
        for (var type : plant().getRecipeTypes()) if (recipe.getType() == type) return true;
        return false;
    }

    public void setMode(int slot, int value) {
        if (isRemote() || layout != ChamberLayout.COMPLEX || value < 0 || value > plant().getRecipeTypes().length
                || modes[slot] == value) return;
        modes[slot] = value;
        previews[slot] = null;
        changed(false);
    }

    public void setSource(int slot, int value) {
        if (isRemote() || !layout.acceptsSource(slot, value) || sources[slot] == value) return;
        sources[slot] = value;
        changed(true);
    }

    private void useView(int slot, GTRecipe charged) {
        selected = ports.view(slot);
        selectedType = charged == null ? programType(slot) : charged.recipeType;
    }

    public IRecipeCapabilityHolder scopedHandlers() { return selected; }
    public long parallelLimit() { return parallelLimit; }
    void limitPressure(int kpa, int availableNitrogen, int availableVacuum) {
        int pressureLimit = ChamberPressure.belowAtmosphere(kpa)
                ? ChamberPressure.vacuumLimit(kpa, availableVacuum) : ChamberPressure.limit(kpa, availableNitrogen);
        parallelLimit = Math.min(parallelLimit, pressureLimit);
    }
    public long voltageLimit() { return voltageLimit; }
    long hostVoltage() { return plant().getMaxVoltage(); }
    public int installed() { return installed; }
    public int totalParallels() {
        if (layout == ChamberLayout.COMPLEX) return layout.parallels(installed, coilCapacity);
        int hatch = plant().getParallelHatch().map(h -> h.getCurrentParallel()).orElse(1);
        return layout.parallels(installed, hatch);
    }
    public long ratedPower() { return power; }
    public long usedPower() { return isSuspend() ? 0 : schedule.drawn(); }
    // Suspension stops dispatch, so its last capacity sample can be stale or absent after a reload.
    // A status query can inspect the attached ports without reserving service for a paid job.
    public int nitrogen() { return installed > 0 && isSuspend() ? ports.nitrogen(plant()) : schedule.nitrogen(); }
    public int reservedNitrogen() { return isSuspend() ? 0 : schedule.reservedNitrogen(); }
    public int requiredNitrogen(int slot) {
        return demands[slot] == null || finished(slot) ? 0 : demands[slot].nitrogen();
    }
    public int vacuum() { return installed > 0 && isSuspend() ? vacuumSupply() : schedule.vacuum(); }
    public int reservedVacuum() { return isSuspend() ? 0 : schedule.reservedVacuum(); }
    public int requiredVacuum(int slot) {
        return demands[slot] == null || finished(slot) ? 0 : demands[slot].vacuum();
    }

    /** Only query adjacent pumps for an explicit vacuum order or an unfinished paid batch. */
    private int vacuumSupply() {
        for (int slot = 0; slot < installed; slot++) {
            if (!enabled(slot) || !ChamberPressure.belowAtmosphere(kpa[slot]) && requiredVacuum(slot) == 0) continue;
            if (plant() instanceof ChamberPressure.VacuumSource source) {
                return ChamberPressure.vacuumCapacity(source.vacuumTier());
            }
            break;
        }
        return 0;
    }

    public int heatLimit() { return rating.maxKelvin(); }
    public DyeColor color(int slot) { return ports.color(slot); }
    public State state(int slot) {
        if (slot >= installed) return State.MISSING;
        if (!enabled(slot) || isSuspend()) return State.PAUSED;
        return schedule.state(slot);
    }
    public Limit limit(int slot) { return limits[slot] == null ? Limit.NONE : limits[slot]; }
    public GTRecipe batch(int slot) { return jobs[slot]; }
    public int elapsed(int slot) { return elapsed[slot]; }
    public int requested(int slot) { return requested[slot]; }
    public int kelvin(int slot) { return kelvin[slot]; }
    public int kpa(int slot) { return kpa[slot]; }
    public String lock(int slot) { return locks.size() > slot ? locks.get(slot) : ""; }
    public boolean enabled(int slot) { return (enabled & (1 << slot)) != 0; }
    public boolean sharedInputs(int slot) { return (sharedInputs & (1 << slot)) != 0; }
    public boolean sharedOutputs(int slot) { return (sharedOutputs & (1 << slot)) != 0; }

    public static ChamberProgram program(GTRecipe recipe) {
        return recipe == null ? null : ChamberProgram.find(recipe.data.getStringOr("chemistry_reaction", ""),
                recipe.data.getStringOr("chemistry_direction", ""));
    }

    /** Quote only a live recipe for the selected mode. A paused chamber can change modes or
     * reload its recipe book without replacing its lock, the paid job or that job's probe. */
    public GTRecipe nextTemplate(int slot) {
        if (slot < 0 || slot >= installed || isRemote()) return null;
        var name = lock(slot);
        var id = previews[slot];
        var next = name.isEmpty() ? orders.resolve(id == null && jobs[slot] != null ? jobs[slot].id : id)
                : orders.resolve(name);
        return next != null && next.getType() == programType(slot) ? next : null;
    }

    /**
     * Physical ports routed to an open chamber preview, including a linked intermediate buffer.
     * A null result means the supplies cannot be pooled. Callers must only inspect known local storage.
     */
    public List<MultiblockPartMachine> previewInputs(int slot) {
        if (slot < 0 || slot >= installed || isRemote()) return null;
        int source = sources[slot];
        if (source != 0 && (source > installed || !layout.acceptsSource(slot, source))) return null;
        return ports.previewInputs(slot, sharedInputs, sharedOutputs, source);
    }

    public ChamberProgram.Preview preview(int slot) {
        var source = nextTemplate(slot);
        var program = program(source);
        return program == null ? null : ChamberOrders.preview(program, source, rating, kelvin[slot], kpa[slot], hostVoltage());
    }

    public Rating rating() { return rating; }

    public Component detail(int slot) {
        return switch (state(slot)) {
            case CONDITIONS, IDLE, OUTPUT -> details[slot];
            default -> null;
        };
    }

    private void changed(boolean reroute) {
        if (reroute && installed > 0) ports.rebuild(sharedInputs, sharedOutputs, sources);
        markLastRecipeDirty();
        getMachine().setChanged();
        updateTickSubscription();
    }

    public void setEnabled(int slot, boolean value) {
        if (isRemote() || enabled(slot) == value) return;
        enabled ^= 1 << slot;
        changed(false);
    }

    public void setSharedInputs(int slot, boolean value) {
        if (isRemote() || sharedInputs(slot) == value) return;
        sharedInputs ^= 1 << slot;
        changed(true);
    }

    public void setSharedOutputs(int slot, boolean value) {
        if (isRemote() || sharedOutputs(slot) == value) return;
        sharedOutputs ^= 1 << slot;
        changed(true);
    }

    public void setRequested(int slot, int value) {
        if (isRemote()) return;
        requested[slot] = Math.clamp(value, 1, MAX_PARALLELS);
        changed(false);
    }

    public void setKelvin(int slot, int value) {
        if (isRemote()) return;
        kelvin[slot] = ChamberProgram.temperatureTarget(value);
        changed(false);
    }

    public void setKpa(int slot, int value) {
        if (isRemote()) return;
        kpa[slot] = ChamberProgram.plantPressureTarget(value);
        changed(false);
    }

    /** The client can only request a cycle. All recipe IDs come from the server's plant book. */
    public void selectRecipe(int slot, boolean clear) {
        if (isRemote() || dispatching || slot < 0 || slot >= layout.size) return;
        if (!clear && slot >= installed) return;
        while (locks.size() < layout.size) locks.add("");
        if (ports.changed()) ports.rebuild(sharedInputs, sharedOutputs, sources);
        useView(slot, null);
        try {
            locks.set(slot, clear ? "" : orders.nextLock(lock(slot), jobs[slot]));
            previews[slot] = null;
            if (jobs[slot] == null) details[slot] = null;
        } finally {
            releaseView();
        }
        changed(false);
    }

    private void releaseView() {
        selected = null;
        selectedType = null;
        parallelLimit = 1;
        voltageLimit = Long.MAX_VALUE;
    }

    @Override public boolean supportsRecipeLock() { return false; }

    @Override public EnergyStack.WithIO getDisplayEUt() {
        return EnergyStack.WithIO.fromVoltage(usedPower());
    }

    @Override public void updateTickSubscription() {
        if (!dispatching) searchPending = true;
        super.updateTickSubscription();
    }

    @Override public void serverTick() {
        dispatch(true, null);
    }

    @Override public void findAndHandleRecipe() {
        dispatch(false, null);
    }

    @Override public boolean checkMatchedRecipeAvailable(GTRecipe match) {
        return match != null && dispatch(false, match);
    }

    @Override public void setupRecipe(GTRecipe recipe) {
        // External callers may pass a modified copy. Reapply this chamber's own caps to the registry recipe.
        if (isRemote() || dispatching || recipe == null || recipe.id == null) return;
        checkMatchedRecipeAvailable(orders.resolve(recipe.id));
    }

    private boolean needsTick() {
        if (schedule.drawn() != 0) return true;
        for (int slot = 0; slot < installed; slot++) {
            if (jobs[slot] != null && enabled(slot) && !finished(slot)) return true;
        }
        return false;
    }

    private boolean dispatch(boolean tick, GTRecipe request) {
        if (dispatching || installed == 0 || isRemote() || isSuspend() || !plant().isRecipeLogicAvailable()) return false;
        long now = getMachine().getOffsetTimer();
        boolean search = !tick || recipeDirty || now % 20 == 0 || (searchPending && now % 5 == 0);
        if (!search && !needsTick()) return false;
        dispatching = true;
        explicit = request;
        admitted = -1;
        checkedParts = false;
        boolean changedPorts = ports.changed();
        if (changedPorts) ports.rebuild(sharedInputs, sharedOutputs, sources);
        // Notifications are coalesced. A quiet plant only checks for unannounced changes once per second.
        search |= changedPorts;
        if (search) {
            searchPending = false;
            recipeDirty = false;
            clearFailureReason();
        }
        try {
            var capacity = new Capacity(installed, totalParallels(), power, ports.nitrogen(plant()), vacuumSupply());
            schedule.visit(this, capacity, enabled, tick, search);
            nextChamber = schedule.firstWaiting();
            nextPaid = schedule.firstPaid();
            publish(tick);
            return admitted >= 0;
        } finally {
            releaseView();
            orders.resetSearch();
            explicit = null;
            dispatching = false;
        }
    }

    /** Update the GT probe from a paid slot without advancing the scheduler. */
    private boolean mirror(int slot) {
        var shown = slot < 0 ? null : jobs[slot];
        boolean switched = shown != lastRecipe;
        displayed = slot;
        isActive = shown != null;
        lastRecipe = shown;
        lastUnrolledRecipe = shown;
        lastOriginRecipe = slot < 0 ? null : originals[slot];
        progress = slot < 0 ? 0 : elapsed[slot];
        duration = shown == null ? 0 : shown.duration;
        return switched;
    }

    /** Keep one stable representative for GT probes and the pack's machine access link. */
    private void publish(boolean tick) {
        int running = -1;
        int waiting = -1;
        for (int i = 0; i < layout.size; i++) {
            if (jobs[i] == null) continue;
            if (waiting == -1) waiting = i;
            if (running == -1 && state(i) == State.RUNNING) running = i;
        }
        int first = explicit != null && admitted >= 0 ? admitted : running >= 0 ? running : waiting;
        boolean switched = mirror(first);
        if (tick && schedule.drawn() > 0) totalContinuousRunningTime++;
        if (suspendAfterFinish && running < 0) {
            suspendAfterFinish = false;
            setStatus(Status.SUSPEND);
        } else {
            setStatus(running >= 0 ? Status.WORKING : isActive ? Status.WAITING : Status.IDLE);
        }
        if (switched) getSyncDataHolder().resyncAllFields();
        if (switched || admitted >= 0 || (tick && schedule.drawn() > 0)) getMachine().setChanged();
    }

    @Override public Demand current(int slot) { return demands[slot]; }

    @Override public boolean finished(int slot) {
        return jobs[slot] != null && elapsed[slot] >= jobs[slot].duration;
    }

    @Override public Demand prepare(int slot, int availableParallels, long availablePower, int availableNitrogen,
                                    int availableVacuum) {
        blocked = State.IDLE;
        if (suspendAfterFinish || (explicit != null && admitted >= 0)) return null;
        int link = sources[slot];
        if (link != 0 && (link > installed || !layout.acceptsSource(slot, link) || !ports.hasBuffer(link - 1))) {
            blocked = State.SOURCE;
            return null;
        }
        useView(slot, null);
        parallelLimit = Math.min(requested[slot], availableParallels);
        voltageLimit = availablePower;
        try {
            offer = orders.prepare(lock(slot), explicit, rating, kelvin[slot], kpa[slot], availablePower,
                    availableNitrogen, availableVacuum);
            if (explicit == null || orders.origin != null) previews[slot] = orders.origin == null ? null : orders.origin.id;
            limits[slot] = orders.limit;
            details[slot] = orders.detail;
            blocked = orders.obstruction;
            return offer;
        } finally {
            releaseView();
        }
    }

    @Override public State obstruction(int slot) { return blocked; }

    @Override public boolean commit(int slot) {
        orders.resetSearch();
        useView(slot, orders.modified);
        try {
            var modified = orders.modified;
            blocked = State.CONDITIONS;
            if (!plant().beforeWorking(modified)) return false;
            var job = RecipeHelper.doPrerolls(modified, chanceCaches);
            job.data = modified.data.copy();
            job.data.putInt(SLOT, slot);
            job.data.putLong("chamber_voltage", orders.origin.getInputEUt().voltage());
            startingRecipe = job;
            consumedInputs.clear();
            var payment = handleRecipeIO(job, IO.IN);
            if (!payment.isSuccess()) {
                details[slot] = payment.reason();
                plant().afterWorking();
                blocked = State.IDLE;
                return false;
            }
            freezeProducts(job);
            paid.add(job);
            jobs[slot] = job;
            originals[slot] = orders.origin;
            demands[slot] = offer;
            elapsed[slot] = 0;
            admitted = slot;
            return true;
        } finally {
            startingRecipe = null;
            releaseView();
        }
    }

    // GT's preroll collapses ranged ingredients. Resolve probability rolls too, once after payment.
    private void freezeProducts(GTRecipe job) {
        for (var entry : job.outputs.entrySet()) {
            var products = entry.getValue();
            var random = new ArrayList<Content>();
            for (var item : products) if (item.isChanced()) random.add(item);
            products.removeIf(item -> item.chance() < item.maxChance());
            if (random.isEmpty()) continue;
            var capability = entry.getKey();
            var roll = job.getChanceLogicForCapability(capability, IO.OUT, false);
            for (var won : roll.roll(capability, random, chanceCaches.get(capability), job.getTotalRuns())) {
                products.add(new Content(won.content(), won.maxChance(), won.maxChance()));
            }
        }
        job.outputs.values().removeIf(List::isEmpty);
    }

    @Override public State advance(int slot) {
        var job = jobs[slot];
        useView(slot, job);
        details[slot] = null;
        try {
            if (job.data.getLongOr("chamber_voltage", 0L) > hostVoltage()) {
                limits[slot] = Limit.VOLTAGE;
                return State.CONDITIONS;
            }
            if (job.data.getIntOr("vessel_kelvin", 0) > rating.maxKelvin()) {
                limits[slot] = Limit.INCOMPATIBLE;
                return State.CONDITIONS;
            }
            limits[slot] = Limit.NONE;
            var gate = RecipeHelper.checkConditions(job, this);
            if (!gate.isSuccess()) {
                details[slot] = gate.reason();
                return State.CONDITIONS;
            }
            var match = RecipeHelper.matchTickRecipe(plant(), job);
            if (!match.isSuccess()) {
                details[slot] = match.reason();
                return match.io() == IO.OUT ? State.OUTPUT
                        : match.capability() == EURecipeCapability.CAP ? State.POWER : State.CONDITIONS;
            }
            if (!checkedParts) {
                canWork = plant().onWorking();
                checkedParts = true;
            }
            if (!canWork) return State.CONDITIONS;
            var tick = job.tickInputs.size() == 1 && job.tickInputs.containsKey(EURecipeCapability.CAP)
                    && job.tickOutputs.isEmpty() ? job : RecipeHelper.doTickPrerolls(job, chanceCaches, job);
            if (!handleTickRecipeIO(tick, IO.IN).isSuccess()) return State.POWER;
            if (!handleTickRecipeIO(tick, IO.OUT).isSuccess()) return State.OUTPUT;
            elapsed[slot]++;
            return State.RUNNING;
        } finally {
            releaseView();
        }
    }

    @Override public boolean export(int slot) {
        var job = jobs[slot];
        useView(slot, job);
        try {
            var delivery = RecipeHelper.handleRecipe(plant(), job, IO.OUT, job.outputs, Map.of(), false, true);
            if (delivery.isSuccess()) delivery = handleRecipeIO(job, IO.OUT);
            if (!delivery.isSuccess()) {
                details[slot] = delivery.reason();
                return false;
            }
            details[slot] = null;
            plant().afterWorking();
            paid.removeIf(batch -> batch == job);
            demands[slot] = null;
            jobs[slot] = null;
            originals[slot] = null;
            elapsed[slot] = 0;
            consecutiveRecipes++;
            getMachine().setChanged();
            return true;
        } finally {
            releaseView();
        }
    }

    /** An external stop must never run the inherited one-job finish path or discard another slot. */
    @Override public void interruptRecipe() {
        setStatus(Status.SUSPEND);
    }

    @Override public void onRecipeFinish() {
        // Only the scheduler can export a fully paid batch. GT's displayed recipe is a mirror.
    }
}
