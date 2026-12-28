package mahoraga;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

public class Packets {
    public static final int SWORD = 100, BLOCK_ON = 101, BLOCK_OFF = 102, DESUMMON = 103;

    public static class Action implements IMessage {
        public int id;
        public Action() {}
        public Action(int id) { this.id = id; }
        public void fromBytes(ByteBuf b) { id = b.readByte(); }
        public void toBytes(ByteBuf b) { b.writeByte(id); }
    }

    public static class ActionHandler implements IMessageHandler<Action, IMessage> {
        public IMessage onMessage(Action m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            State s = Transformation.get(p);
            if (s.phase != State.FORM) return null;
            Attack a = Attack.byId(m.id);
            if (a != null) Combat.start(p, s, a);
            else if (m.id == DESUMMON) Transformation.desummon(p, s);
            else {
                if (m.id == SWORD && s.attack < 0) s.sword = !s.sword;
                if (m.id == BLOCK_ON && s.attack < 0) s.block = true;
                if (m.id == BLOCK_OFF) s.block = false;
                Transformation.sync(p, s);
            }
            return null;
        }
    }

    public static class Sync implements IMessage {
        public int entityId;
        public NBTTagCompound tag;
        public Sync() {}
        public Sync(int entityId, NBTTagCompound tag) { this.entityId = entityId; this.tag = tag; }
        public void fromBytes(ByteBuf b) { entityId = b.readInt(); tag = ByteBufUtils.readTag(b); }
        public void toBytes(ByteBuf b) { b.writeInt(entityId); ByteBufUtils.writeTag(b, tag); }
    }

    public static class SyncHandler implements IMessageHandler<Sync, IMessage> {
        public IMessage onMessage(Sync m, MessageContext ctx) {
            MahoragaMod.proxy.sync(m.entityId, m.tag);
            return null;
        }
    }

    public static class Fx implements IMessage {
        public static final int NOTICE = 0, BEAM = 1, SHAKE = 2;
        public int type, a, b;
        public double x1, y1, z1, x2, y2, z2;

        public static Fx notice(int category, int percent) {
            Fx f = new Fx();
            f.a = category;
            f.b = percent;
            return f;
        }

        public static Fx shake() {
            Fx f = new Fx();
            f.type = SHAKE;
            return f;
        }

        public static Fx beam(EntityPlayerMP p, double x, double y, double z, boolean world) {
            Fx f = new Fx();
            f.type = BEAM;
            f.a = world ? 1 : 0;
            f.x1 = p.posX;
            f.y1 = p.posY + 1.6;
            f.z1 = p.posZ;
            f.x2 = x;
            f.y2 = y;
            f.z2 = z;
            return f;
        }

        public void fromBytes(ByteBuf in) {
            type = in.readByte();
            a = in.readInt();
            b = in.readInt();
            x1 = in.readDouble(); y1 = in.readDouble(); z1 = in.readDouble();
            x2 = in.readDouble(); y2 = in.readDouble(); z2 = in.readDouble();
        }

        public void toBytes(ByteBuf out) {
            out.writeByte(type);
            out.writeInt(a);
            out.writeInt(b);
            out.writeDouble(x1); out.writeDouble(y1); out.writeDouble(z1);
            out.writeDouble(x2); out.writeDouble(y2); out.writeDouble(z2);
        }
    }

    public static class FxHandler implements IMessageHandler<Fx, IMessage> {
        public IMessage onMessage(Fx m, MessageContext ctx) {
            MahoragaMod.proxy.fx(m);
            return null;
        }
    }
}
