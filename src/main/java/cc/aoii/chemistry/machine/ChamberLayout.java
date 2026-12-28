// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.chemistry.machine;

/** Permanent chamber addresses. A missing extension only makes the associated addresses unavailable. */
public enum ChamberLayout {
    PLANT(2, 4),
    COMPLEX(8, 16);

    private static final int BANK_SIZE = 8;
    private static final int BACK_START = 6;

    public final int base;
    public final int size;

    ChamberLayout(int base, int size) {
        this.base = base;
        this.size = size;
    }

    public int installed(int additional) {
        return base + Math.clamp(additional, 0, size - base);
    }

    /** Both ends of the 13-aisle complex have eight colors. Count from the controller plane at zero. */
    public int address(int color, int depth) {
        if (color < 0 || color >= BANK_SIZE || depth < 0) return -1;
        int index = this == COMPLEX && depth >= BACK_START ? color + BANK_SIZE : color;
        return index < size ? index : -1;
    }

    public boolean rear(int slot) {
        return this == COMPLEX && slot >= BANK_SIZE;
    }

    public int colorIndex(int slot) {
        return slot % BANK_SIZE;
    }

    /** Zero means no link. Other values are the one-based address displayed next to the source letter. */
    public boolean acceptsSource(int destination, int source) {
        return this == COMPLEX && destination >= 0 && destination < size &&
                source >= 0 && source <= size && source != destination + 1;
    }

    /** Independent of inventory levels. Only the installed coil can raise the Complex's parallel budget. */
    public int parallels(int installed, long capability) {
        return (int) Math.clamp(capability, installed, Integer.MAX_VALUE);
    }
}
