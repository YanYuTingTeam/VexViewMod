package net.minecraft.client;

import net.minecraft.client.multiplayer.WorldClient;

public final class Minecraft {
    private static final Minecraft INSTANCE = new Minecraft();
    public WorldClient theWorld;

    public static Minecraft getMinecraft() {
        return INSTANCE;
    }
}
