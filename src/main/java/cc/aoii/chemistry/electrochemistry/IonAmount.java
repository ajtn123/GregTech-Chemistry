// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.electrochemistry;

import java.util.Objects;

public record IonAmount(Ions ion, long amount) {
    public IonAmount {
        Objects.requireNonNull(ion);
        if (amount < 1) throw new IllegalArgumentException("Expected a positive amount of " + ion);
    }
}
