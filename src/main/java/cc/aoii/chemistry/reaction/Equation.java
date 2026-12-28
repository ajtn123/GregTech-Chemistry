// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static java.math.BigInteger.ONE;
import static java.math.BigInteger.ZERO;

/**
 * Quantities are actual GT item counts or mB in slot order. Losses are accounted for in the balance
 * and never exported to a hatch. An unassayed stream requires a reason and forbids inferred chemistry.
 */
public record Equation(Map<Species, Integer> inputs, Map<Species, Integer> outputs,
                       Map<Species, Integer> losses, String assayNote) implements Batch {
    public Equation(Map<Species, Integer> inputs, Map<Species, Integer> outputs) {
        this(inputs, outputs, Map.of(), "");
    }

    public Equation {
        inputs = streams(inputs);
        outputs = streams(outputs);
        losses = losses.isEmpty() ? Map.of() : streams(losses);
        boolean unassayed = inputs.keySet().stream().anyMatch(Species::unassayed) ||
                outputs.keySet().stream().anyMatch(Species::unassayed);
        if (unassayed) {
            checkSolids(inputs);
            if (assayNote.isBlank() || !losses.isEmpty()) {
                throw new IllegalArgumentException("An unassayed split needs a reason and cannot infer losses");
            }
        } else {
            if (!assayNote.isEmpty() || losses.keySet().stream().anyMatch(Species::unassayed)) {
                throw new IllegalArgumentException("All losses of an assayed process must be accounted for");
            }
            // A spent additive is charged and lost in identical units. Only material entering
            // the reaction or being formed by it has to make up whole solid formula units.
            var reacting = new LinkedHashMap<>(inputs);
            var formed = new LinkedHashMap<>(outputs);
            losses.forEach((species, amount) -> {
                if (species.form().solid() && !formed.containsKey(species) && reacting.remove(species, amount)) return;
                formed.merge(species, amount, Math::addExact);
            });
            checkSolids(reacting);
            checkSolids(formed);
            verify(inputs, outputs, losses);
        }
    }

    private static void verify(Map<Species, Integer> inputs, Map<Species, Integer> outputs,
                               Map<Species, Integer> losses) {
        // A 5 mB distillery run and a 1,000 mB tower run must close to the same precision.
        BigInteger scale = ONE;
        for (var side : List.of(inputs, outputs, losses)) {
            for (var species : side.keySet()) {
                var units = BigInteger.valueOf(species.units());
                scale = scale.divide(scale.gcd(units)).multiply(units);
            }
        }
        var totals = new LinkedHashMap<String, BigInteger>();
        accumulate(totals, inputs, scale);
        accumulate(totals, outputs, scale.negate());
        accumulate(totals, losses, scale.negate());
        totals.values().removeIf(ZERO::equals);
        if (!totals.isEmpty()) throw new IllegalArgumentException("Unbalanced equation " + totals);
    }

    static Map<Species, Integer> side(Map<Species, Integer> amounts) {
        var result = streams(amounts);
        checkSolids(result);
        return result;
    }

    private static void checkSolids(Map<Species, Integer> amounts) {
        amounts.forEach((species, quantity) -> {
            if (species.form().solid() && species.assay() != Species.Assay.POWDER && quantity % species.units() != 0) {
                throw new IllegalArgumentException("Incomplete solid batch for " + species.id());
            }
        });
    }

    /** Derive the smallest exact composition of a bulk powder, including fractional shares of earlier blends. */
    public static Species powder(String id, int dusts, Map<Species, Integer> ingredients) {
        if (dusts < 1) throw new IllegalArgumentException("Expected a positive powder yield");
        var feeds = side(ingredients);
        BigInteger scale = ONE;
        for (var feed : feeds.keySet()) {
            if (feed.unassayed() || feed.charge() != 0 ||
                    feed.form().solid() && feed.form() != Species.Form.DUST && feed.form() != Species.Form.SMALL_DUST) {
                throw new IllegalArgumentException("Expected an assayed powder or fluid, got " + feed.id());
            }
            var units = BigInteger.valueOf(feed.units());
            scale = scale.divide(scale.gcd(units)).multiply(units);
        }
        var totals = new LinkedHashMap<String, BigInteger>();
        accumulate(totals, feeds, scale);
        totals.remove("charge");
        var units = scale.multiply(BigInteger.valueOf(dusts));
        var divisor = totals.values().stream().reduce(units, BigInteger::gcd);
        var atoms = new LinkedHashMap<String, Integer>();
        totals.forEach((symbol, count) -> atoms.put(symbol, count.divide(divisor).intValueExact()));
        return new Species(id, Species.Form.DUST, units.divide(divisor).intValueExact(), atoms, 0, Species.Assay.POWDER);
    }

    static Map<Species, Integer> streams(Map<Species, Integer> amounts) {
        if (amounts.isEmpty()) throw new IllegalArgumentException("Empty reaction side");
        amounts.forEach((species, quantity) -> {
            if (quantity <= 0) {
                throw new IllegalArgumentException("Invalid amount of " + species.id() + ": " + quantity);
            }
        });
        return Collections.unmodifiableMap(new LinkedHashMap<>(amounts));
    }

    private static void accumulate(Map<String, BigInteger> totals, Map<Species, Integer> side, BigInteger scale) {
        side.forEach((species, quantity) -> {
            var count = scale.divide(BigInteger.valueOf(species.units())).multiply(BigInteger.valueOf(quantity));
            species.atoms().forEach((atom, n) -> totals.merge(atom, count.multiply(BigInteger.valueOf(n)), BigInteger::add));
            totals.merge("charge", count.multiply(BigInteger.valueOf(species.charge())), BigInteger::add);
        });
    }

    /** Only source declarations with an unassayed stream can opt out of elemental accounting. */
    public static Equation declared(String note, Map<Species, Integer> feeds, Map<Species, Integer> products) {
        if (note.isBlank()) throw new IllegalArgumentException("Missing assay note");
        return new Equation(feeds, products, Map.of(), note);
    }

    /** Route part or all of a product to an unrecovered stream. The physical feed stays unchanged. */
    public Equation discard(Species product, int amount) {
        int available = outputs.getOrDefault(product, 0);
        if (amount <= 0 || amount > available) throw new IllegalArgumentException("Invalid loss of " + product.id());
        var delivered = new LinkedHashMap<>(outputs);
        if (amount == available) delivered.remove(product);
        else delivered.put(product, available - amount);
        var lost = new LinkedHashMap<>(losses);
        lost.merge(product, amount, Math::addExact);
        return new Equation(inputs, delivered, lost, assayNote);
    }

    /** Spend this material on each run, with no recoverable residue or contribution to product yield. */
    public Equation consumeAid(Species.Portion aid) {
        var material = aid.species();
        if (material.unassayed() || inputs.containsKey(material) ||
                outputs.containsKey(material) || losses.containsKey(material)) {
            throw new IllegalArgumentException("Expected a distinct, assayed additive");
        }
        var feeds = new LinkedHashMap<>(inputs);
        var spent = new LinkedHashMap<>(losses);
        feeds.put(material, aid.amount());
        spent.put(material, aid.amount());
        return new Equation(feeds, outputs, spent, assayNote);
    }

    private void requireClosed() {
        if (!assayNote.isEmpty() || !losses.isEmpty()) {
            throw new IllegalArgumentException("Cannot infer a route through losses or unassayed material");
        }
    }

    public Equation reverse() {
        requireClosed();
        return new Equation(outputs, inputs);
    }

    /** Preserve the machine's hatch and viewer order after combining several equations. */
    public Equation inputOrder(Species... order) {
        return new Equation(reorder(inputs, order), outputs, losses, assayNote);
    }

    public Equation outputOrder(Species... order) {
        return new Equation(inputs, reorder(outputs, order), losses, assayNote);
    }

    private static Map<Species, Integer> reorder(Map<Species, Integer> side, Species[] order) {
        var ordered = new LinkedHashMap<Species, Integer>();
        for (var species : order) {
            if (!side.containsKey(species) || ordered.put(species, side.get(species)) != null) {
                throw new IllegalArgumentException("Invalid slot order at " + species.id());
            }
        }
        if (ordered.size() != side.size()) throw new IllegalArgumentException("Incomplete slot order");
        return ordered;
    }

    public Equation times(int batches) {
        if (batches < 1) throw new IllegalArgumentException("Non-positive batch count");
        return new Equation(scale(inputs, batches), scale(outputs, batches), scale(losses, batches), assayNote);
    }

    static Map<Species, Integer> scale(Map<Species, Integer> side, int batches) {
        var result = new LinkedHashMap<Species, Integer>();
        side.forEach((material, amount) -> result.put(material, Math.multiplyExact(amount, batches)));
        return result;
    }

    /** Split a batch only if every stream, including unrecovered products, divides exactly. */
    public Equation portion(int divisor) {
        if (divisor < 1) throw new IllegalArgumentException("Non-positive batch divisor");
        if (divisor == 1) return this;
        return new Equation(divide(inputs, divisor), divide(outputs, divisor), divide(losses, divisor), assayNote);
    }

    private static Map<Species, Integer> divide(Map<Species, Integer> side, int divisor) {
        var result = new LinkedHashMap<Species, Integer>();
        side.forEach((material, amount) -> {
            if (amount % divisor != 0) throw new IllegalArgumentException("Fractional amount of " + material.id());
            result.put(material, amount / divisor);
        });
        return result;
    }

    /** Only explicitly selected chains may cancel internal streams. Distinct grades never cancel. */
    public static Equation combine(Equation... steps) {
        var net = new LinkedHashMap<Species, Long>();
        for (var step : steps) {
            step.requireClosed();
            step.inputs.forEach((s, q) -> net.merge(s, -(long) q, Math::addExact));
            step.outputs.forEach((s, q) -> net.merge(s, (long) q, Math::addExact));
        }
        var feeds = new LinkedHashMap<Species, Integer>();
        var products = new LinkedHashMap<Species, Integer>();
        net.forEach((s, q) -> {
            if (q < 0) feeds.put(s, Math.toIntExact(Math.negateExact(q)));
            if (q > 0) products.put(s, Math.toIntExact(q));
        });
        return new Equation(feeds, products);
    }

    /**
     * Balance an author's approved participants once when building the catalog. Each row is a conserved
     * element or charge. Only a unique, strictly positive ratio is allowed. Underdetermined product
     * splits must use an explicit balanced equation instead of silently picking a yield.
     */
    public static Equation balance(List<Species> feeds, List<Species> products) {
        var all = new ArrayList<>(feeds);
        all.addAll(products);
        if (feeds.isEmpty() || products.isEmpty() || all.stream().anyMatch(Species::unassayed) ||
                all.stream().distinct().count() != all.size()) {
            throw new IllegalArgumentException("Expected distinct reactants and products");
        }
        int columns = all.size();
        var names = all.stream().map(Species::id).toList();
        var elements = all.stream().flatMap(s -> s.atoms().keySet().stream()).distinct().sorted().toList();
        var rows = new BigInteger[elements.size() + 1][columns];
        for (int c = 0; c < columns; c++) {
            var substance = all.get(c);
            long sign = c < feeds.size() ? 1 : -1;
            for (int r = 0; r < elements.size(); r++) {
                rows[r][c] = BigInteger.valueOf(sign * substance.atoms().getOrDefault(elements.get(r), 0));
            }
            rows[elements.size()][c] = BigInteger.valueOf(sign * substance.charge());
        }

        // A positive solution necessarily includes the last species. Fix that coefficient as
        // the scale and diagonalize the preceding columns using only integer row operations.
        int last = columns - 1;
        for (int c = 0; c < last; c++) {
            int pivot = c;
            while (pivot < rows.length && rows[pivot][c].signum() == 0) pivot++;
            if (pivot >= rows.length) throw new IllegalArgumentException("No unique balance for " + names);
            var swap = rows[c];
            rows[c] = rows[pivot];
            rows[pivot] = swap;
            for (int r = 0; r < rows.length; r++) {
                if (r == c || rows[r][c].signum() == 0) continue;
                var factor = rows[r][c];
                var divisor = factor.gcd(rows[c][c]);
                var left = rows[c][c].divide(divisor);
                var right = factor.divide(divisor);
                for (int j = 0; j < columns; j++) {
                    rows[r][j] = rows[r][j].multiply(left).subtract(rows[c][j].multiply(right));
                }
            }
        }
        for (int r = last; r < rows.length; r++) {
            if (rows[r][last].signum() != 0) throw new IllegalArgumentException("Impossible balance for " + names);
        }
        BigInteger scale = ONE;
        for (int c = 0; c < last; c++) {
            var denominator = rows[c][c].abs().divide(rows[c][c].gcd(rows[c][last]));
            scale = scale.divide(scale.gcd(denominator)).multiply(denominator);
        }
        var inputs = new LinkedHashMap<Species, Integer>();
        var outputs = new LinkedHashMap<Species, Integer>();
        for (int c = 0; c < columns; c++) {
            var count = c == last ? scale : scale.multiply(rows[c][last]).negate().divide(rows[c][c]);
            if (count.signum() <= 0) throw new IllegalArgumentException("Non-positive balance for " + names);
            var species = all.get(c);
            int quantity = count.multiply(BigInteger.valueOf(species.units())).intValueExact();
            (c < feeds.size() ? inputs : outputs).put(species, quantity);
        }
        return new Equation(inputs, outputs);
    }
}
