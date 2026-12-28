package mahoraga;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;

/** A spatial line with its own hit detection, independent of any weapon hitbox. It passes through walls. */
public class WorldSlash {
    private static final double HALF_WIDTH = 1.5;

    @SuppressWarnings("unchecked")
    public static void execute(EntityPlayerMP p) {
        World w = p.worldObj;
        Vec3 dir = p.getLookVec();
        double x = p.posX, y = p.posY + 1.6, z = p.posZ;
        double len = Attack.WORLD.range;
        Set<Entity> done = new HashSet<Entity>();
        for (double d = 1; d <= len; d += 0.75) {
            double px = x + dir.xCoord * d, py = y + dir.yCoord * d, pz = z + dir.zCoord * d;
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(px - HALF_WIDTH, py - HALF_WIDTH, pz - HALF_WIDTH,
                    px + HALF_WIDTH, py + HALF_WIDTH, pz + HALF_WIDTH);
            for (Entity e : (List<Entity>) w.getEntitiesWithinAABBExcludingEntity(p, box)) {
                if (Combat.valid(p, e) && done.add(e)) Combat.hurt(p, e, Attack.WORLD.damage);
            }
            if (MahoragaConfig.destroyBlocks) cut(p, MathHelper.floor_double(px), MathHelper.floor_double(py), MathHelper.floor_double(pz));
        }
        w.playSoundAtEntity(p, "random.break", 2F, 0.5F);
        w.playSoundAtEntity(p, "mob.wither.shoot", 1F, 0.5F);
        MahoragaMod.net.sendToAllAround(Packets.Fx.beam(p, x + dir.xCoord * len, y + dir.yCoord * len, z + dir.zCoord * len, true),
                new cpw.mods.fml.common.network.NetworkRegistry.TargetPoint(p.dimension, x, y, z, 128));
    }

    private static void cut(EntityPlayerMP p, int x, int y, int z) {
        World w = p.worldObj;
        Block b = w.getBlock(x, y, z);
        if (b.getBlockHardness(w, x, y, z) < 0 || w.getTileEntity(x, y, z) != null) return;
        if (!MahoragaConfig.breakable.contains(String.valueOf(Block.blockRegistry.getNameForObject(b)))) return;
        if (!w.canMineBlock(p, x, y, z)) return;
        // Protection mods can veto this event.
        BlockEvent.BreakEvent e = new BlockEvent.BreakEvent(x, y, z, w, b, w.getBlockMetadata(x, y, z), p);
        if (!MinecraftForge.EVENT_BUS.post(e)) w.func_147480_a(x, y, z, false);
    }
}
