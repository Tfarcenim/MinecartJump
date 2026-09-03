package tfar.minecartjump.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.phys.Vec3;
import tfar.minecartjump.MinecartDuck;
import tfar.minecartjump.mixin.MinecartAccess;
import tfar.minecartjump.platform.Services;

public enum C2SInputPacket implements C2SModPacket{
    INSTANCE;
    private C2SInputPacket() {}

    public static C2SInputPacket fromPacket(FriendlyByteBuf buf) {
        return C2SInputPacket.INSTANCE;
    }

    public void send() {
        Services.PLATFORM.sendToServer(this);
    }


    @Override
    public void handleServer(ServerPlayer player) {
        Entity vehicle = player.getVehicle();
        if (vehicle instanceof Minecart minecart && (minecart.isOnRails() || ((MinecartDuck)minecart).getCoyoteTime()>0)) {
            ((MinecartDuck)minecart).setForceDerail(16);
            minecart.addDeltaMovement(new Vec3(0,.5,0));
        }
    }

    @Override
    public void write(FriendlyByteBuf to) {
    }
}
