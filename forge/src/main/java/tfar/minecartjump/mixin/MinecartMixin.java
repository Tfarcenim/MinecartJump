package tfar.minecartjump.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tfar.minecartjump.MinecartDuck;
import tfar.minecartjump.network.S2CMinecartDataPacket;
import tfar.minecartjump.platform.Services;

import javax.annotation.Nullable;

@Mixin(AbstractMinecart.class)
public abstract class MinecartMixin extends Entity implements MinecartDuck {

    @Shadow
    private boolean onRails;

    public MinecartMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    public abstract void setDragAir(double par1);

    @Shadow
    private static Pair<Vec3i, Vec3i> exits(RailShape shape) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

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
            if (!level().isClientSide) {
                Services.PLATFORM.sendToTrackingClients(new S2CMinecartDataPacket(getId(),forceDerail), this);
            }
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

    @Inject(method = "tick", at = @At("HEAD"))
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

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/AbstractMinecart;canUseRail()Z"))
    private void midTick(CallbackInfo ci) {
        if (wasOnRails && !onRails) {
            coyoteTime = 8;
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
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


    @Inject(method = "canUseRail", at = @At("RETURN"), cancellable = true, remap = false)
    private void forceDerail(CallbackInfoReturnable<Boolean> cir) {
        if (forceDerail > 0) {
            cir.setReturnValue(false);
        }
    }


    /**
     * @author tfar
     * @reason dirty and lazy but it works
     */
    @Overwrite
    @Nullable
    public Vec3 getPos(double x, double y, double z) {
        int i = Mth.floor(x);
        int j = Mth.floor(y);
        int k = Mth.floor(z);
        if (forceDerail <=0 && this.level().getBlockState(new BlockPos(i, j - 1, k)).is(BlockTags.RAILS)) {//change 1
            --j;
        }

        BlockState blockstate = this.level().getBlockState(new BlockPos(i, j, k));
        if (forceDerail <= 0 && BaseRailBlock.isRail(blockstate)) {//change 2
            RailShape railshape = ((BaseRailBlock)blockstate.getBlock()).getRailDirection(blockstate, this.level(),
                    new BlockPos(i, j, k), (AbstractMinecart)(Object)this);
            Pair<Vec3i, Vec3i> pair = exits(railshape);
            Vec3i vec3i = pair.getFirst();
            Vec3i vec3i1 = pair.getSecond();
            double d0 = (double)i + 0.5D + (double)vec3i.getX() * 0.5D;
            double d1 = (double)j + 0.0625D + (double)vec3i.getY() * 0.5D;
            double d2 = (double)k + 0.5D + (double)vec3i.getZ() * 0.5D;
            double d3 = (double)i + 0.5D + (double)vec3i1.getX() * 0.5D;
            double d4 = (double)j + 0.0625D + (double)vec3i1.getY() * 0.5D;
            double d5 = (double)k + 0.5D + (double)vec3i1.getZ() * 0.5D;
            double d6 = d3 - d0;
            double d7 = (d4 - d1) * 2.0D;
            double d8 = d5 - d2;
            double d9;
            if (d6 == 0.0D) {
                d9 = z - (double)k;
            } else if (d8 == 0.0D) {
                d9 = x - (double)i;
            } else {
                double d10 = x - d0;
                double d11 = z - d2;
                d9 = (d10 * d6 + d11 * d8) * 2.0D;
            }

            x = d0 + d6 * d9;
            y = d1 + d7 * d9;
            z = d2 + d8 * d9;
            if (d7 < 0.0D) {
                ++y;
            } else if (d7 > 0.0D) {
                y += 0.5D;
            }

            return new Vec3(x, y, z);
        } else {
            return null;
        }
    }
}
