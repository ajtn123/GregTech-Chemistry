// SPDX-License-Identifier: LGPL-3.0-only
// Adapted from GregTech CEu f013911b and GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.reaction;

import cc.aoii.chemistry.reaction.ReactionCatalog.Builder;
import cc.aoii.chemistry.reaction.ReactionCatalog.Route;

import static cc.aoii.chemistry.reaction.Equation.balance;
import static cc.aoii.chemistry.reaction.InorganicSpecies.*;
import static cc.aoii.chemistry.reaction.OrganicSpecies.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Equipment.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Group.POLYMERIZATION;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Method.*;
import static cc.aoii.chemistry.reaction.ReactionCatalog.Route.run;
import static cc.aoii.chemistry.reaction.Species.Form.*;
import static cc.aoii.chemistry.reaction.Species.amounts;
import static java.util.List.of;

/** Balance monomer synthesis first. GT measures polymer yield in mB of usable resin per charge. */
final class PolymerReactions {
    private PolymerReactions() {}

    static final Species AIR = feed("air", GAS);
    static final Species RUBY_ROD = Species.stream("gtceu:ruby", ROD);
    static final Species PVAC = feed("polyvinyl_acetate", LIQUID);

    static void register(Builder catalog) {
        monomers(catalog);
        for (var family : Addition.values()) family.register(catalog);
        ResinReactions.register(catalog);
        EngineeringPolymers.register(catalog);
        SpecialtyPolymers.register(catalog);
    }

    private static void monomers(Builder catalog) {
        // Three buckets of dilute acid hold two buckets of acid and one of water from the alcohol.
        catalog.add("monomer/ethanol", RULE, balance(of(SULFURIC_ACID, ETHANOL), of(ETHYLENE, DILUTED_SULFURIC)),
                run(REACTOR, "ethylene_from_ethanol", 1200, 120).circuit(1));
        catalog.add("monomer/glycerol", RULE, balance(of(GLYCEROL, CARBON_DIOXIDE), of(ETHYLENE, OXYGEN)),
                run(REACTOR, "ethylene_from_glycerol", 400, 200));

        catalog.add("monomer/oxychlorination", RULE,
                balance(of(OXYGEN, HYDROCHLORIC_ACID, ETHYLENE), of(WATER, VINYL_CHLORIDE)),
                run(REACTOR, "vinyl_chloride_from_hydrochloric", 160, 30).circuit(3));
        catalog.add("monomer/chlorinate_ethylene", RULE,
                balance(of(CHLORINE, ETHYLENE), of(VINYL_CHLORIDE, HYDROCHLORIC_ACID)),
                run(REACTOR, "vinyl_chloride_from_chlorine", 160, 30).circuit(1));
        catalog.add("monomer/chlorinate_ethane", RULE,
                balance(of(CHLORINE, ETHANE), of(VINYL_CHLORIDE, HYDROCHLORIC_ACID)),
                run(REACTOR, "vinyl_chloride_from_ethane", 160, 30).circuit(1));
        // Element totals alone cannot fix the split between the two carbon donors.
        catalog.add("monomer/vinyl_acetate", HANDWRITTEN,
                new Equation(amounts(OXYGEN.amount(1000), ACETIC_ACID.amount(1000), ETHYLENE.amount(1000)),
                        amounts(WATER.amount(1000), VINYL_ACETATE.amount(1000))),
                run(REACTOR, "vinyl_acetate", 180, 30).circuit(3));

        var chloroform = balance(of(CHLORINE, METHANE), of(HYDROCHLORIC_ACID, CHLOROFORM));
        var fluorinate = balance(of(CHLOROFORM, HYDROFLUORIC_ACID), of(HYDROCHLORIC_ACID, TETRAFLUOROETHYLENE));
        catalog.add("monomer/chloroform", RULE, chloroform, run(REACTOR, "chloroform", 80, 30).circuit(1));
        catalog.add("monomer/fluorination", RULE, fluorinate,
                run(REACTOR, "tetrafluoroethylene_from_chloroform", 480, 240));
        var shortcut = Equation.combine(chloroform.times(2), fluorinate)
                .inputOrder(HYDROFLUORIC_ACID, METHANE, CHLORINE)
                .outputOrder(TETRAFLUOROETHYLENE, HYDROCHLORIC_ACID);
        catalog.add("monomer/direct_fluorination", RULE, shortcut,
                run(LARGE_REACTOR, "tetrafluoroethylene_from_methane", 540, 7680).circuit(24));

        var alkylation = balance(of(ETHYLENE, BENZENE), of(ETHYLBENZENE));
        var dehydrogenation = balance(of(ETHYLBENZENE), of(STYRENE, HYDROGEN));
        catalog.add("monomer/styrene", RULE, Equation.combine(alkylation, dehydrogenation).outputOrder(HYDROGEN, STYRENE),
                run(REACTOR, "styrene_from_benzene", 120, 30));
        catalog.add("monomer/dehydrogenation", RULE, dehydrogenation,
                run(REACTOR, "styrene_from_ethylbenzene", 30, 30).circuit(1));
    }

    private enum Addition {
        PE("polyethylene", ETHYLENE, feed("polyethylene", LIQUID)),
        PVC("polyvinyl_chloride", VINYL_CHLORIDE, feed("polyvinyl_chloride", LIQUID)),
        PTFE("ptfe", TETRAFLUOROETHYLENE, feed("polytetrafluoroethylene", LIQUID)),
        ACETATE("pva", VINYL_ACETATE, PVAC),
        PS("polystyrene", STYRENE, Species.stream("gregtech_chemistry:polystyrene", LIQUID));

        private final String path;
        private final Species monomer;
        private final Species resin;

        Addition(String path, Species monomer, Species resin) {
            this.path = path;
            this.monomer = monomer;
            this.resin = resin;
        }

        private void register(Builder catalog) {
            String air = path + "_from_air";
            String oxygen = path + "_from_oxygen";
            String bulkAir = path + "_from_tetrachloride_air";
            String bulkOxygen = path + "_from_tetrachloride_oxygen";
            var specialist = POLYMERIZATION.run(POLYMERIZER, this == PS ? "styrene_from_oxygen" : oxygen, 160, 30)
                    .circuit(1);
            var bulk = POLYMERIZATION.run(POLYMERIZER, bulkOxygen, 800, 30).circuit(2);

            if (this == PS) {
                // Air is a lower-yield alternative inside the same specialist machine.
                small(catalog, AIR, 144, POLYMERIZATION.run(POLYMERIZER, air, 160, 30).circuit(1));
                small(catalog, OXYGEN, 216, specialist);
                bulk(catalog, OXYGEN, 4320, bulk);
                return;
            }
            if (this == PE) {
                small(catalog, AIR, 126, POLYMERIZATION.run(REACTOR, air, 300, 7).contact(600).using(RUBY_ROD.amount(1)));
                small(catalog, OXYGEN, 144, POLYMERIZATION.run(REACTOR, oxygen, 160, 30).circuit(4).contact(600));
                small(catalog, OXYGEN, 216, specialist);
            } else {
                small(catalog, AIR, 144, run(REACTOR, air, 160, 30).circuit(1));
                if (this == PVC) {
                    small(catalog, OXYGEN, 144,
                            POLYMERIZATION.run(REACTOR, oxygen, 180, 30).contact(700).using(RUBY_ROD.amount(1)));
                    small(catalog, OXYGEN, 216, specialist);
                } else {
                    small(catalog, OXYGEN, 216, run(REACTOR, oxygen, 160, 30).circuit(1), specialist);
                }
            }
            int circuit = this == PE ? 3 : 2;
            bulk(catalog, AIR, 3240, run(LARGE_REACTOR, bulkAir, 800, 30).circuit(circuit));
            bulk(catalog, OXYGEN, 4320, run(LARGE_REACTOR, bulkOxygen, 800, 30).circuit(circuit), bulk);
        }

        private String key(String process, Species gas) {
            return "addition/" + path + "/" + process + (gas == AIR ? "air" : "oxygen");
        }

        private Formulation charge(Species gas, int yield) {
            return new Formulation("The process gas sets the usable resin yield for a 144 mB monomer charge.",
                    amounts(gas.amount(1000), monomer.amount(144)), amounts(resin.amount(yield)));
        }

        private void small(Builder catalog, Species gas, int yield, Route... routes) {
            String process = routes[0].conditions().contactKelvin() > 0 ? "heated_" : "";
            for (int i = 0; i < routes.length; i++) {
                if (routes[i].equipment() != REACTOR) continue;
                int min = Math.max(500, routes[i].conditions().contactKelvin());
                routes[i] = routes[i].inChamber(new OperatingWindow(min, min + 200, 100, 600, true));
                if (this == PE) routes[i] = routes[i].inSteel();
            }
            catalog.formulate(key(process, gas), charge(gas, yield), routes);
        }

        private void bulk(Builder catalog, Species gas, int yield, Route... routes) {
            var batch = new Formulation("Bulk resin yield includes the consumed titanium tetrachloride charge.",
                    amounts(gas.amount(7500), monomer.amount(2160), TITANIUM_TETRACHLORIDE.amount(100)),
                    amounts(resin.amount(yield)));
            for (int i = 0; i < routes.length; i++) {
                if (routes[i].equipment() == LARGE_REACTOR) {
                    routes[i] = routes[i].inChamber(new OperatingWindow(650, 850, 300, 600, true));
                }
            }
            catalog.formulate(key("bulk_", gas), batch, routes);
        }
    }
}
