package net.v972.dinnerware;

import net.minecraft.resources.Identifier;

public final class DinnerwareConstants {
    public static final String MOD_ID = "dinnerware";

    private DinnerwareConstants() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
