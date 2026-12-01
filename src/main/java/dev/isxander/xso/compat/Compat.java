package dev.isxander.xso.compat;

import net.minecraftforge.fml.ModList;

public class Compat {
    public static final boolean SODIUM_EXTRA = mod("embeddium_extra");
    public static final boolean IRIS = mod("oculus");

    private static boolean mod(String id) {
        return ModList.get().isLoaded(id);
    }
}