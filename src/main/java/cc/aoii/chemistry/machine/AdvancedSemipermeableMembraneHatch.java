// SPDX-License-Identifier: LGPL-3.0-only
// Adapted for GT8 from GTOCore 4c4e354d (GregTech Odyssey contributors). See NOTICE.md.
package cc.aoii.chemistry.machine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;

public final class AdvancedSemipermeableMembraneHatch extends SemipermeableMembraneHatch {
    public AdvancedSemipermeableMembraneHatch(BlockEntityCreationInfo info) {
        super(info, MembraneWear.ADVANCED);
    }
}
