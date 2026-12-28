// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Charge and membrane constraints of one electrode, independent of GT recipe tags. */
public record IonTransfer(ElectrolyteType electrolyte, boolean fuel, Map<Ions, Long> required, Map<Ions, Long> produced) {
    public IonTransfer {
        Objects.requireNonNull(electrolyte);
        required = Map.copyOf(required);
        produced = Map.copyOf(produced);
        if (Math.subtractExact(total(produced), total(required)) == 0) {
            throw new IllegalArgumentException("An electrode must transfer charge");
        }
    }

    public static IonTransfer supply(ElectrolyteType medium, Ions ion, long count) {
        return new IonTransfer(medium, false, Map.of(), Map.of(ion, count));
    }

    public static IonTransfer demand(ElectrolyteType medium, Ions ion, long count) {
        return new IonTransfer(medium, false, Map.of(ion, count), Map.of());
    }

    private static long total(Map<Ions, Long> amounts) {
        long result = 0;
        for (var ion : amounts.entrySet()) {
            if (ion.getValue() <= 0) throw new IllegalArgumentException("Invalid ion count for " + ion.getKey());
            result = Math.addExact(result, Math.multiplyExact(ion.getValue(), ion.getKey().charge()));
        }
        return result;
    }

    public long charge() {
        return Math.subtractExact(total(produced), total(required));
    }

    public boolean canSupply(long batches, IonTransfer receiver, long demand) {
        if (electrolyte != receiver.electrolyte || batches < 1 || demand < 1) return false;
        for (var need : receiver.required.entrySet()) {
            long have = produced.getOrDefault(need.getKey(), 0L);
            if (Math.multiplyExact(have, batches) < Math.multiplyExact(need.getValue(), demand)) return false;
        }
        // Matching the total charge alone could dissolve a plating electrode into an unrelated bath.
        for (var metal : produced.entrySet()) {
            if (!metal.getKey().requiresDeposition()) continue;
            long used = receiver.required.getOrDefault(metal.getKey(), 0L);
            if (Math.multiplyExact(metal.getValue(), batches) != Math.multiplyExact(used, demand)) return false;
        }
        return true;
    }

    public boolean permits(IonTransfer other, MembraneType membrane) {
        if (electrolyte != other.electrolyte) return false;
        for (var ion : required.keySet()) if (!membrane.permits(ion)) return false;
        for (var ion : other.required.keySet()) if (!membrane.permits(ion)) return false;
        return carries(membrane) || other.carries(membrane);
    }

    // A mixed electrode can also release counterions that stay on its own side. For example,
    // H+ and four Cl- carry three negative charges. The one proton cannot carry that current.
    private boolean carries(MembraneType membrane) {
        if (produced.isEmpty()) return false;
        if (required.isEmpty() && produced.size() == 1) return membrane.permits(produced.keySet().iterator().next());
        long available = 0;
        for (var ion : produced.entrySet()) {
            if (membrane.permits(ion.getKey())) {
                available = Math.addExact(available, Math.multiplyExact(ion.getValue(), ion.getKey().charge()));
            }
        }
        long net = charge();
        return net > 0 ? available >= net : available <= net;
    }

    /** Ordinary paired electrolysis. Energy storage has its own efficiency and volume rules. */
    public ReactionBalance pair(IonTransfer other, MembraneType membrane) {
        if (fuel || other.fuel || !permits(other, membrane)) return null;
        var ratio = ReactionBalance.cross(charge(), other.charge());
        if (ratio == null || !canSupply(ratio.firstMultiplier(), other, ratio.secondMultiplier()) ||
                !other.canSupply(ratio.secondMultiplier(), this, ratio.firstMultiplier())) return null;
        return ratio;
    }

    void contribute(EnumMap<Ions, Long> totals, long multiplier) {
        for (var ion : produced.entrySet()) {
            totals.merge(ion.getKey(), Math.multiplyExact(ion.getValue(), multiplier), Math::addExact);
        }
        for (var ion : required.entrySet()) {
            totals.merge(ion.getKey(), Math.multiplyExact(-ion.getValue(), multiplier), Math::addExact);
        }
    }
}
