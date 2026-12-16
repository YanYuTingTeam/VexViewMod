package net.minecraft.client.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public abstract class AbstractClientPlayer extends Entity {
    private final GameProfile profile;

    public AbstractClientPlayer(World world, GameProfile profile) {
        super(world);
        this.profile = profile;
    }

    public GameProfile getGameProfile() {
        return profile;
    }
}
