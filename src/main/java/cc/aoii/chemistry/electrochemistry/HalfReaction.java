// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Recipe data for one electrode. Consumption and production remain separate for membrane checks. */
public final class HalfReaction {
    public static final String KEY = "gregtech_chemistry:half_reaction";
    private final ElectrolyteType electrolyte;
    private final boolean fuel;
    private final Map<Ions, Long> required;
    private final Map<Ions, Long> produced;
    private final long charge;

    private HalfReaction(Builder source) {
        electrolyte = source.medium;
        fuel = source.fuel;
        required = Map.copyOf(source.input);
        produced = Map.copyOf(source.output);
        charge = Math.subtractExact(total(produced), total(required));
        if (charge == 0) throw new IllegalArgumentException("An electrode must transfer charge");
    }

    private static long total(Map<Ions, Long> amounts) {
        long result = 0;
        for (var ion : amounts.entrySet()) {
            result = Math.addExact(result, Math.multiplyExact(ion.getValue(), ion.getKey().charge()));
        }
        return result;
    }

    public ElectrolyteType electrolyte() { return electrolyte; }
    public boolean fuel() { return fuel; }
    public long charge() { return charge; }
    public Map<Ions, Long> required() { return required; }
    public Map<Ions, Long> produced() { return produced; }

    public boolean canSupply(long batches, HalfReaction receiver, long demand) {
        if (electrolyte != receiver.electrolyte || batches < 1 || demand < 1) return false;
        for (var need : receiver.required.entrySet()) {
            long have = produced.getOrDefault(need.getKey(), 0L);
            if (Math.multiplyExact(have, batches) < Math.multiplyExact(need.getValue(), demand)) return false;
        }
        return true;
    }

    public boolean permits(HalfReaction other, MembraneType membrane) {
        if (electrolyte != other.electrolyte) return false;
        if (!required.keySet().stream().allMatch(membrane::permits) ||
                !other.required.keySet().stream().allMatch(membrane::permits)) return false;
        return produced.keySet().stream().anyMatch(membrane::permits) ||
                other.produced.keySet().stream().anyMatch(membrane::permits);
    }

    public void contribute(Map<Ions, Long> totals, long multiplier) {
        for (var ion : produced.entrySet()) {
            totals.merge(ion.getKey(), Math.multiplyExact(ion.getValue(), multiplier), Math::addExact);
        }
        for (var ion : required.entrySet()) {
            totals.merge(ion.getKey(), Math.multiplyExact(-ion.getValue(), multiplier), Math::addExact);
        }
    }

    public static CompoundTag encode(ElectrolyteType medium, IonAmount... amounts) {
        return encode(medium, false, amounts);
    }

    public static CompoundTag encode(ElectrolyteType medium, boolean fuel, IonAmount... amounts) {
        return encode(builder(medium).fuel(fuel).ions(amounts).build());
    }

    public static CompoundTag encode(HalfReaction reaction) {
        var data = new CompoundTag();
        data.putString("electrolyte", reaction.electrolyte.name());
        if (reaction.fuel) data.putBoolean("fuel", true);
        reaction.required.forEach((ion, n) -> data.putLong("in_" + ion.name(), n));
        reaction.produced.forEach((ion, n) -> data.putLong("out_" + ion.name(), n));
        return data;
    }

    public static HalfReaction decode(CompoundTag data) {
        var result = builder(ElectrolyteType.valueOf(data.getStringOr("electrolyte", "")))
                .fuel(data.getBooleanOr("fuel", false));
        for (String key : data.keySet()) {
            int split = key.indexOf('_');
            if (split < 0) continue;
            String id = key.substring(split + 1);
            if (key.startsWith("in_")) result.requiredIons(new IonAmount(Ions.valueOf(id), data.getLongOr(key, 0)));
            if (key.startsWith("out_")) result.ions(new IonAmount(Ions.valueOf(id), data.getLongOr(key, 0)));
        }
        return result.build();
    }

    public List<Component> displayLines() {
        var description = new ArrayList<Component>();
        description.add(Component.translatable("gregtech_chemistry.ions.electrolyte",
                Component.translatable("gregtech_chemistry.ions." + electrolyte.name())));
        for (Ions ion : Ions.values()) {
            Component name = Component.translatable("gregtech_chemistry.ions." + ion.name());
            if (required.containsKey(ion)) description.add(Component.translatable(
                    "gregtech_chemistry.ions.required", required.get(ion), name));
            if (produced.containsKey(ion)) description.add(Component.translatable(
                    "gregtech_chemistry.ions.produced", produced.get(ion), name));
        }
        return List.copyOf(description);
    }

    public static Builder builder(ElectrolyteType medium) {
        return new Builder(medium);
    }

    public static final class Builder {
        private final ElectrolyteType medium;
        private boolean fuel;
        private final EnumMap<Ions, Long> input = new EnumMap<>(Ions.class);
        private final EnumMap<Ions, Long> output = new EnumMap<>(Ions.class);

        private Builder(ElectrolyteType medium) {
            this.medium = Objects.requireNonNull(medium);
        }

        public Builder fuel(boolean enabled) {
            fuel = enabled;
            return this;
        }

        public Builder ions(IonAmount... ions) {
            return add(output, ions);
        }

        public Builder requiredIons(IonAmount... ions) {
            return add(input, ions);
        }

        private Builder add(EnumMap<Ions, Long> side, IonAmount[] ions) {
            for (IonAmount ion : ions) side.merge(ion.ion(), ion.amount(), Math::addExact);
            return this;
        }

        public HalfReaction build() {
            return new HalfReaction(this);
        }
    }
}
