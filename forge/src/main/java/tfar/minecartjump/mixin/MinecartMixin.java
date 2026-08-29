package tfar.minecartjump.mixin;

import net.minecraft.world.entity.vehicle.AbstractMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tfar.minecartjump.MinecartDuck;

@Mixin(AbstractMinecart.class)
public abstract class MinecartMixin implements MinecartDuck {

    @Shadow
    private boolean onRails;

    @Shadow
    public abstract void setDragAir(double par1);

    @Unique
    private int forceDerail;

    @Unique
    private int coyoteTime;

    @Unique
    private boolean wasOnRails;

    @Override
    public int getForceDerail() {
        return forceDerail;
    }

    @Override
    public void setForceDerail(int forceDerail) {
        if (forceDerail > 0) {
            setDragAir(1);
            onRails = false;
            coyoteTime = 0;
        }
        this.forceDerail = forceDerail;
    }

    @Override
    public void setCoyoteTime(int coyoteTime) {
        this.coyoteTime = coyoteTime;
    }

    @Override
    public int getCoyoteTime() {
        return coyoteTime;
    }

    @Inject(method = "tick",at = @At("HEAD"))
    private void beginTick(CallbackInfo ci) {

    if (wasOnRails && !onRails) {
        coyoteTime = 8;
    }

        if (forceDerail > 0) {
            forceDerail--;
        }
        if (coyoteTime > 0) {
            coyoteTime--;
        }
    }

    @Inject(method = "tick",at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/AbstractMinecart;canUseRail()Z"))
    private void midTick(CallbackInfo ci) {
        if (wasOnRails && !onRails) {
            coyoteTime = 8;
        }
    }

    @Inject(method = "tick",at = @At("RETURN"))
    private void endTick(CallbackInfo ci) {
        wasOnRails = onRails;
    }

    /**
     * @author
     *
     */
    @Overwrite
    protected float getBlockSpeedFactor() {
        return 1;
    }


    @Inject(method = "canUseRail",at = @At("RETURN"),cancellable = true,remap = false)
    private void forceDerail(CallbackInfoReturnable<Boolean> cir){
        if (forceDerail > 0) {
            cir.setReturnValue(false);
        }
    }
}
