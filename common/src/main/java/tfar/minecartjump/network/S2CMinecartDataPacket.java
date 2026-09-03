package tfar.minecartjump.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import tfar.minecartjump.MinecartDuck;

public record S2CMinecartDataPacket(int entityId,int derailed) implements S2CModPacket{

    public S2CMinecartDataPacket(FriendlyByteBuf buf) {
        this(buf.readInt(),buf.readInt());
    }

    @Override
    public void handleClient() {
        Entity entity = Minecraft.getInstance().level.getEntity(entityId);
        if (entity instanceof AbstractMinecart abstractMinecart) {
            ((MinecartDuck)abstractMinecart).setForceDerail(derailed);
        }
    }

    @Override
    public void write(FriendlyByteBuf to) {
        to.writeInt(entityId);
        to.writeInt(derailed);
    }
}
