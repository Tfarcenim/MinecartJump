package tfar.minecartjump;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import tfar.minecartjump.client.MinecartJumpClientForge;
import tfar.minecartjump.mixin.EntityTypeAccess;
import tfar.minecartjump.network.PacketHandler;

@Mod(Constants.MOD_ID)
public class MinecartJumpForge {
    
    public MinecartJumpForge() {
        IEventBus  bus = FMLJavaModLoadingContext.get().getModEventBus();
        // This method is invoked by the Forge mod loader when it is ready
        // to load your mod. You can access Forge and Common code in this
        // project.

        bus.addListener(this::setup);
        // Use Forge to bootstrap the Common mod.
        PacketHandler.registerPackets();
        MinecartJump.init();
        if (FMLEnvironment.dist.isClient()) {
            MinecartJumpClientForge.init(bus);
        }
    }

    void setup(FMLCommonSetupEvent event) {
        ((EntityTypeAccess) EntityType.MINECART).setUpdateInterval(1);
    }

}