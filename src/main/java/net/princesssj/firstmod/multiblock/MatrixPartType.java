package net.princesssj.firstmod.multiblock;

public enum MatrixPartType {
    /** Required on every edge and corner; allowed on faces. */
    CASING,
    /** Faces only. */
    GLASS,
    /** Faces only. Energy goes in and out through these. */
    PORT,
    /** Faces only, exactly one per matrix. Holds the energy. */
    CONTROLLER,
    /** Interior only. Adds capacity. */
    CELL,
    /** Interior only. Adds transfer rate. */
    PROVIDER;

    /** True for the blocks that make up the outer walls. */
    public boolean isShell() {
        return this == CASING || this == GLASS || this == PORT || this == CONTROLLER;
    }
}
