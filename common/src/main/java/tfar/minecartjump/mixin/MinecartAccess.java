package tfar.minecartjump.mixin;

import net.minecraft.world.entity.vehicle.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(AbstractMinecart.class)
public interface MinecartAccess {
    @Accessor void setOnRails(boolean onRails);
    @Invoker("comeOffTrack") void $comeOffTrack();
}
