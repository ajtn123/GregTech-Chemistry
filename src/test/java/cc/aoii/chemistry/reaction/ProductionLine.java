// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.OperatingWindow.Cost;
import cc.aoii.chemistry.reaction.ReactionCatalog.Equipment;

import java.util.HashMap;
import java.util.Map;

import static cc.aoii.chemistry.reaction.Reactions.CATALOG;

/** Run complete charges in order. Credit only guaranteed products and keep startup stock separate from net use. */
final class ProductionLine {
    private final ReactionCatalog catalog;
    final Map<Species, Integer> net = new HashMap<>();
    final Map<Species, Integer> startup = new HashMap<>();
    final Map<Species, Integer> losses = new HashMap<>();
    long ticks;
    long eu;

    ProductionLine() {
        this(CATALOG);
    }

    ProductionLine(ReactionCatalog catalog) {
        this.catalog = catalog;
    }

    ProductionLine run(int count, Equipment machine, String path) {
        var plan = catalog.find(machine, path);
        for (int i = 0; i < count; i++) {
            charge(plan.batch(), plan.route().cost());
        }
        return this;
    }

    ProductionLine charge(Batch batch, Cost cost) {
        // A required input with a partial consumption chance might be spent on every charge.
        batch.inputs().forEach((feed, n) -> {
            int balance = net.merge(feed, -n, Math::addExact);
            if (balance < 0) startup.merge(feed, -balance, Math::max);
        });
        batch.outputs().forEach((product, n) -> net.merge(product, n, Math::addExact));
        batch.losses().forEach((product, n) -> losses.merge(product, n, Math::addExact));
        net.values().removeIf(n -> n == 0);
        ticks += cost.ticks();
        eu += (long) cost.ticks() * cost.euPerTick();
        return this;
    }

    ProductionLine solvay() {
        return run(1, Equipment.RETORT, "quicklime_from_calcite")
                .run(2, Equipment.REACTOR, "sodium_bicarbonate_from_salt")
                .run(1, Equipment.RETORT, "soda_ash_from_bicarbonate")
                .run(1, Equipment.REACTOR, "calcium_chloride_from_quicklime");
    }
}
