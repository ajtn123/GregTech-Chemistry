// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

public enum MembraneType {
    PROTON, CATION, ANION;

    public boolean permits(Ions ion) {
        return switch (this) {
            case PROTON -> ion == Ions.PROTON;
            case CATION -> ion != Ions.PROTON && ion.charge() > 0;
            case ANION -> ion.charge() < 0;
        };
    }
}
