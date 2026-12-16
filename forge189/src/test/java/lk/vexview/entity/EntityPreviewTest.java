package lk.vexview.entity;

import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import org.junit.After;
import org.junit.Test;

public class EntityPreviewTest {
    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }

    @After
    public void leaveWorld() {
        Minecraft.getMinecraft().theWorld = null;
    }

    @Test
    public void followsTheCurrentWorldAndSkipsMissingEntities() {
        Minecraft minecraft = Minecraft.getMinecraft();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "preview");
        check(VexEntityGeter.m1(profile) == null, "No named preview before joining");
        check(VexEntityGeter.m2("COW") == null, "No entity preview before joining");
        VexEntityRender.m2(0, 0, 1, 0, 0, null, false);
        VexEntityRender.m3(0, 0, 1, null, true);

        WorldClient first = new WorldClient();
        minecraft.theWorld = first;
        Entity cow = VexEntityGeter.m2("COW");
        check(cow instanceof EntityCow && cow.worldObj == first, "First preview uses the joined world");
        VexPlayerEntity loaded = new VexPlayerEntity(first, profile);
        first.loadedEntityList.add(loaded);
        check(VexEntityGeter.m1(profile) == loaded, "Named preview reuses the current loaded player");

        WorldClient next = new WorldClient();
        minecraft.theWorld = next;
        check(VexEntityGeter.m2("COW").worldObj == next, "New entity preview uses the new world");
        Entity donkey = VexEntityGeter.m2("DONKEY");
        check(donkey instanceof EntityHorse && donkey.worldObj == next, "Existing fallback keeps its type");
        check(VexEntityGeter.m2("AREA_EFFECT_CLOUD") == null, "Unsupported type keeps its null fallback");
        check(VexEntityGeter.m2("PLAYER").worldObj == next, "Generic player preview uses the new world");
        Entity replacement = VexEntityGeter.m1(profile);
        check(replacement != loaded && replacement.worldObj == next, "Named preview ignores the previous world");
        check(new VexPlayerEntity(first).worldObj == first, "Player preview constructor honors its argument");

        minecraft.theWorld = null;
        check(VexEntityGeter.m1(profile) == null && VexEntityGeter.m2("COW") == null,
            "No previews after leaving");
    }
}
