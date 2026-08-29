package tfar.minecartjump.network;


import net.minecraft.resources.ResourceLocation;
import tfar.minecartjump.MinecartJump;
import tfar.minecartjump.platform.Services;


import java.util.Locale;

public class PacketHandler {

    public static void registerPackets() {
        Services.PLATFORM.registerServerPacket(C2SInputPacket.class, C2SInputPacket::fromPacket);

    }

    public static ResourceLocation packet(Class<?> clazz) {
        return MinecartJump.id(clazz.getName().toLowerCase(Locale.ROOT));
    }

}
