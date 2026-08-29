package tfar.minecartjump.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import tfar.minecartjump.network.C2SInputPacket;

public class MinecartJumpClientForge {

    public static void init(IEventBus bus) {
        MinecraftForge.EVENT_BUS.addListener(MinecartJumpClientForge::onJumpInput);
    }

    static void onJumpInput(InputEvent.Key event) {
        if (event.getAction() == InputConstants.PRESS) {
            int key = event.getKey();
            if(Minecraft.getInstance().options.keyJump.matches(key,event.getScanCode())) {
                C2SInputPacket.INSTANCE.send();
            }
        }
    }
}
