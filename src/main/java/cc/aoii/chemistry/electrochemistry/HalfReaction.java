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

import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

/** Recipe data for one electrode. Consumption and production remain separate for membrane checks. */
public final class HalfReaction {
    public static final String KEY = "gregtech_chemistry:half_reaction";
    private final IonTransfer transfer;
    private final long charge;

    private HalfReaction(Builder source) {
        transfer = new IonTransfer(source.medium, source.fuel, source.input, source.output);
        charge = transfer.charge();
    }

    public IonTransfer transfer() { return transfer; }
    public ElectrolyteType electrolyte() { return transfer.electrolyte(); }
    public boolean fuel() { return transfer.fuel(); }
    public long charge() { return charge; }
    public Map<Ions, Long> required() { return transfer.required(); }
    public Map<Ions, Long> produced() { return transfer.produced(); }

    public boolean canSupply(long batches, HalfReaction receiver, long demand) {
        return transfer.canSupply(batches, receiver.transfer, demand);
    }

    public boolean permits(HalfReaction other, MembraneType membrane) {
        return transfer.permits(other.transfer, membrane);
    }

    public static CompoundTag encode(ElectrolyteType medium, IonAmount... amounts) {
        return encode(medium, false, amounts);
    }

    public static CompoundTag encode(ElectrolyteType medium, boolean fuel, IonAmount... amounts) {
        return encode(builder(medium).fuel(fuel).ions(amounts).build());
    }

    public static CompoundTag encode(HalfReaction reaction) {
        return encode(reaction.transfer);
    }

    public static CompoundTag encode(IonTransfer reaction) {
        var data = new CompoundTag();
        data.putString("electrolyte", reaction.electrolyte().name());
        if (reaction.fuel()) data.putBoolean("fuel", true);
        reaction.required().forEach((ion, n) -> data.putLong("in_" + ion.name(), n));
        reaction.produced().forEach((ion, n) -> data.putLong("out_" + ion.name(), n));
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
                Component.translatable("gregtech_chemistry.ions." + electrolyte().name())));
        for (Ions ion : Ions.values()) {
            Component name = Component.translatable("gregtech_chemistry.ions." + ion.name());
            if (required().containsKey(ion)) description.add(Component.translatable(
                    "gregtech_chemistry.ions.required", formatNumbers(required().get(ion)), name));
            if (produced().containsKey(ion)) description.add(Component.translatable(
                    "gregtech_chemistry.ions.produced", formatNumbers(produced().get(ion)), name));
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
