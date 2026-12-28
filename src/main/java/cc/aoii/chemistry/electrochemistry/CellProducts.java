// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import java.util.EnumMap;
import java.util.Map;

import static cc.aoii.chemistry.electrochemistry.Ions.*;

/** Recombine the surplus ions once per paid pair. Amounts are formula units, before conversion to GT stacks. */
public record CellProducts(int water, int acid, int salt, int base, Map<Ions, Long> remainder) {
    public CellProducts {
        remainder = Map.copyOf(remainder);
    }

    public static CellProducts collect(IonTransfer first, IonTransfer second, ReactionBalance ratio,
                                       MembraneType membrane) {
        if (first.electrolyte() != second.electrolyte() || !first.permits(second, membrane)
                || ratio.firstMultiplier() < 1 || ratio.secondMultiplier() < 1) {
            throw new IllegalArgumentException("Incompatible electrodes");
        }
        var net = new EnumMap<Ions, Long>(Ions.class);
        first.contribute(net, ratio.firstMultiplier());
        second.contribute(net, ratio.secondMultiplier());
        if (net.values().stream().anyMatch(n -> n < 0)) throw new IllegalArgumentException("Missing ion supply");
        // The membrane gates transfer. Ions already on the same side can recombine locally.
        int water = consume(net, PROTON, HYDROXIDE);
        int acid = consume(net, PROTON, CHLORIDE);
        int salt = consume(net, SODIUM, CHLORIDE);
        int base = consume(net, SODIUM, HYDROXIDE);
        net.values().removeIf(n -> n == 0);
        return new CellProducts(water, acid, salt, base, net);
    }

    private static int consume(EnumMap<Ions, Long> net, Ions positive, Ions negative) {
        long amount = Math.min(net.getOrDefault(positive, 0L), net.getOrDefault(negative, 0L));
        if (amount == 0) return 0;
        net.put(positive, net.get(positive) - amount);
        net.put(negative, net.get(negative) - amount);
        return Math.toIntExact(amount);
    }
}
