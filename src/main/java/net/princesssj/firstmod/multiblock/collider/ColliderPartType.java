package net.princesssj.firstmod.multiblock.collider;

public enum ColliderPartType {
    CASING,
    GLASS,
    POWER_PORT,
    ITEM_PORT,
    CONTROLLER,
    COIL,
    CORE;

    public boolean isShell() {
        return this == CASING || this == GLASS || this == POWER_PORT || this == ITEM_PORT || this == CONTROLLER;
    }
}
