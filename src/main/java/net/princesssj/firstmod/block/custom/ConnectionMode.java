package net.princesssj.firstmod.block.custom;

import net.minecraft.util.StringRepresentable;

public enum ConnectionMode implements StringRepresentable {
    NORMAL("normal"),
    EXTRACT("extract"),
    INSERT("insert"),
    NONE("none");

    private final String name;

    ConnectionMode(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public boolean isConnected() {
        return this != NONE;
    }

    public ConnectionMode next() {
        return switch (this) {
            case NORMAL -> EXTRACT;
            case EXTRACT -> INSERT;
            case INSERT -> NONE;
            case NONE -> NORMAL;
        };
    }
}
