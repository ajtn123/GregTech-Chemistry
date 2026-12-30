// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

import static cc.aoii.chemistry.electrochemistry.ElectrolyteType.WATER;
import static cc.aoii.chemistry.electrochemistry.IonTransfer.supply;
import static cc.aoii.chemistry.electrochemistry.Ions.*;

/** Recombine the surplus ions once per paid pair. Amounts are formula units, before conversion to GT stacks. */
public record CellProducts(int water, int acid, int salt, int base, Map<Ions, Long> remainder) {
    private static final IonTransfer COATING = supply(WATER, ANIMIUM, 2);
    private static final IonTransfer HYDROGEN = supply(WATER, PROTON, 1);
    private static final IonTransfer BRINE = supply(WATER, SODIUM, 1);
    private static final IonTransfer CARRIER = supply(WATER, HYDROXIDE, 1);
    private static final Set<Ions> FUEL_IONS = Set.of(PROTON, CHLORIDE);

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

    /** Only a declared rotor bath retains these two neutral pairs, once per rotor. */
    boolean retainedByRotorBath(IonTransfer coating, IonTransfer partner) {
        if (!coating.equals(COATING)) return false;
        return partner.equals(HYDROGEN) && remainder.equals(Map.of(ANIMIUM, 2L, PROTON, 2L)) ||
                partner.equals(BRINE) && remainder.equals(Map.of(ANIMIUM, 2L, SODIUM, 2L));
    }

    /** Storage scales hydroxide equivalents by membrane efficiency. The signed difference represents
     * charge, not another fluid output. Water forms first, so surplus negative charge retains chloride
     * before hydroxide. Check identities as well as charge to reject unrelated neutral residues. */
    boolean storedCharge(IonTransfer first, IonTransfer second, ReactionBalance ratio, int percent) {
        var fuel = first.fuel() ? first : second;
        var carrier = first.fuel() ? second : first;
        if (!carrier.equals(CARRIER) || !fuel.fuel() || fuel.electrolyte() != WATER || !fuel.required().isEmpty() ||
                !FUEL_IONS.containsAll(fuel.produced().keySet()) || fuel.charge() <= 0) return false;
        long runs = first.fuel() ? ratio.firstMultiplier() : ratio.secondMultiplier();
        long hydroxide = first.fuel() ? ratio.secondMultiplier() : ratio.firstMultiplier();
        long nominal = Math.multiplyExact(fuel.charge(), runs);
        if (Math.multiplyExact(nominal, percent) != Math.multiplyExact(hydroxide, 100L)) return false;
        if (nominal > hydroxide) return remainder.equals(Map.of(PROTON, nominal - hydroxide));
        long excess = hydroxide - nominal;
        long chloride = Math.min(excess, Math.multiplyExact(fuel.produced().getOrDefault(CHLORIDE, 0L), runs));
        var stored = new EnumMap<Ions, Long>(Ions.class);
        if (chloride > 0) stored.put(CHLORIDE, chloride);
        if (excess > chloride) stored.put(HYDROXIDE, excess - chloride);
        return remainder.equals(stored);
    }

    private static int consume(EnumMap<Ions, Long> net, Ions positive, Ions negative) {
        long amount = Math.min(net.getOrDefault(positive, 0L), net.getOrDefault(negative, 0L));
        if (amount == 0) return 0;
        net.put(positive, net.get(positive) - amount);
        net.put(negative, net.get(negative) - amount);
        return Math.toIntExact(amount);
    }
}
