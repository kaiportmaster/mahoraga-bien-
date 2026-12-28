package mahoraga;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.minecraftforge.common.config.Configuration;

public class MahoragaConfig {
    public static double maxHp = 1500, regenPerSecond = 3, blockReduction = 0.7, fallResistance = 0.8;
    public static int exposuresNeeded = 5;
    public static float modelScale = 0.6F, cameraDistance = 8F;
    public static boolean friendlyFire = false, destroyBlocks = false;
    public static Set<String> breakable = new HashSet<String>();

    public static void load(File file) {
        Configuration c = new Configuration(file);
        c.load();
        maxHp = c.get("health", "maxHp", maxHp).getDouble(maxHp);
        regenPerSecond = c.get("health", "regenPerSecond", regenPerSecond).getDouble(regenPerSecond);
        blockReduction = c.get("combat", "blockReduction", blockReduction).getDouble(blockReduction);
        fallResistance = c.get("combat", "fallResistance", fallResistance).getDouble(fallResistance);
        friendlyFire = c.get("combat", "friendlyFire", friendlyFire).getBoolean(friendlyFire);
        exposuresNeeded = Math.max(2, c.get("adaptation", "exposuresNeeded", exposuresNeeded).getInt());
        modelScale = (float) c.get("visual", "modelScale", modelScale).getDouble(modelScale);
        cameraDistance = (float) c.get("visual", "cameraDistance", cameraDistance).getDouble(cameraDistance);
        destroyBlocks = c.get("world", "worldSlashDestroysBlocks", destroyBlocks).getBoolean(destroyBlocks);
        breakable = new HashSet<String>(Arrays.asList(c.get("world", "breakableBlocks",
                new String[] {"minecraft:leaves", "minecraft:tallgrass"}).getStringList()));
        for (Attack a : Attack.values()) {
            if (a == Attack.HURT || a == Attack.COUNTER_HIT) continue;
            a.damage = (float) c.get("damage", a.name(), a.damage).getDouble(a.damage);
            a.cooldown = c.get("cooldownTicks", a.name(), a.cooldown).getInt();
        }
        c.save();
    }
}
