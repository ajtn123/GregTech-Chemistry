// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.Species.Portion;

import java.util.List;

import static cc.aoii.chemistry.reaction.IndustrialSalts.salt;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.FLOTATION_CELL;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.FLOTATION;
import static cc.aoii.chemistry.reaction.Species.Form.LIQUID;
import static cc.aoii.chemistry.reaction.Species.Form.MILLED;
import static cc.aoii.chemistry.reaction.Species.amounts;

/** The same prepared ore and froth grade can use different collectors and frothing agents. */
public record FlotationFeed(Species feed, Species froth, Portion xanthate, int turpentine, int ticks, int power) {
    @FunctionalInterface
    public interface Treatment {
        void register(Builder catalog, FlotationFeed feed);
    }

    static final Species SODIUM = salt("sodium_ethylxanthate", 12, "C3H5OS2Na");
    static final Species POTASSIUM = salt("potassium_ethylxanthate", 12, "C3H5OS2K");
    static final Species TURPENTINE = Species.of("gregtech_chemistry:turpentine", LIQUID, 1000, "C10H16");
    public static final Species GLYCOL = Species.of("gregtech_chemistry:polypropylene_glycol_425", LIQUID, 7200, "C21H44O8");
    public static final Species COLLECTOR = Species.of("gregtech_chemistry:sodium_diisobutyl_dithiophosphinate_solution",
            LIQUID, 18000, "C8H44PS2NaO13");

    static void pack(Builder catalog, PackReagent.Keys keys, Treatment... treatments) {
        for (var charge : List.of(
                ore("pyrope", SODIUM, 8000, 7680),
                ore("redstone", SODIUM, 13000, 7680),
                ore("chalcopyrite", POTASSIUM, 12000, 7680),
                new FlotationFeed(keys.dust(PackReagent.METAL_COMPOUND_PARTICLES), froth("metal_compound_particle"),
                        SODIUM.amount(32), 12000, 4800, 7680),
                ore("monazite", SODIUM, 30000, 30720),
                new FlotationFeed(milled("enriched_naquadah"), froth("enriched_naquadah"),
                        POTASSIUM.amount(64), 280000, 2400, 491520),
                ore("grossular", POTASSIUM, 28000, 30720),
                ore("nickel", POTASSIUM, 25000, 7680),
                ore("almandine", SODIUM, 18000, 7680),
                ore("platinum", SODIUM, 35000, 30720),
                ore("pentlandite", POTASSIUM, 14000, 30720),
                ore("spessartine", POTASSIUM, 35000, 30720),
                ore("sphalerite", SODIUM, 14000, 30720))) {
            charge.recover(catalog, "", charge.xanthate, TURPENTINE.amount(charge.turpentine), 1000);
            for (var treatment : treatments) treatment.register(catalog, charge);
        }
    }

    private static FlotationFeed ore(String name, Species salt, int turpentine, int power) {
        return new FlotationFeed(milled(name), froth(name), salt.amount(32), turpentine, 4800, power);
    }

    private static Species milled(String name) {
        return Species.stream("gtceu:" + name, MILLED);
    }

    static Species froth(String name) {
        return Species.stream("gregtech_chemistry:" + name + "_front", LIQUID);
    }

    public void recover(Builder catalog, String suffix, Portion collector, Portion frother, int volume) {
        if (frother.species().form() != LIQUID) throw new IllegalArgumentException("Expected a liquid frother");
        var charge = collector.species().form().solid()
                ? amounts(collector, feed.amount(64), frother)
                : amounts(feed.amount(64), frother, collector);
        var path = froth.path() + suffix;
        catalog.recover("flotation/" + path, Recovery.of("Collect the prepared ore as a measured volume of froth.",
                        charge, amounts(froth.amount(volume))),
                FLOTATION.run(FLOTATION_CELL, path, ticks, power));
    }
}
