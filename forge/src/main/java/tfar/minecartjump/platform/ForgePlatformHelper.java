package tfar.minecartjump.platform;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.PacketDistributor;
import tfar.minecartjump.ForgePacketHandler;
import tfar.minecartjump.network.C2SModPacket;
import tfar.minecartjump.network.S2CModPacket;
import tfar.minecartjump.platform.services.IPlatformHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;

import java.util.function.Function;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {

        return "Forge";
    }

    @Override
    public boolean isModLoaded(String modId) {

        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {

        return !FMLLoader.isProduction();
    }

    static int i;

    public <MSG extends C2SModPacket> void registerServerPacket(Class<MSG> packetLocation, Function<FriendlyByteBuf,MSG> reader) {
        ForgePacketHandler.INSTANCE.registerMessage(i++, packetLocation, MSG::write, reader, ForgePacketHandler.wrapC2S());
    }

    public <MSG extends S2CModPacket> void registerClientPacket(Class<MSG> packetLocation, Function<FriendlyByteBuf,MSG> reader) {
        ForgePacketHandler.INSTANCE.registerMessage(i++, packetLocation, MSG::write, reader, ForgePacketHandler.wrapS2C());
    }

    @Override
    public void sendToClient(S2CModPacket msg, ServerPlayer player) {
        ForgePacketHandler.sendToClient(msg,player);
    }

    @Override
    public void sendToTrackingClients(S2CModPacket msg, Entity entity) {
        ForgePacketHandler.INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity),msg);
    }


    @Override
    public void sendToServer(C2SModPacket msg) {
        ForgePacketHandler.sendToServer(msg);
    }

}