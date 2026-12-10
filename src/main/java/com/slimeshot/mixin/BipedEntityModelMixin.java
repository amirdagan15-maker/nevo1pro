package com.slimeshot.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.slimeshot.SlimeShot;

import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

/**
 * While a player holding the Slime Blaster swings, both arms pump back -> forward and up,
 * visible in third person and to other players.
 */
@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void slimeshot$pumpArms(T entity, float limbAngle, float limbDistance, float animationProgress,
                                    float headYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof PlayerEntity) || !entity.getMainHandStack().isOf(SlimeShot.SLIME_BLASTER)) {
            return;
        }
        float progress = entity.handSwingProgress;
        if (progress <= 0f) {
            return;
        }
        BipedEntityModel<?> self = (BipedEntityModel<?>) (Object) this;
        float swing = MathHelper.sin(progress * (float) Math.PI); // 0 -> 1 -> 0
        float pitch = -0.5f - swing * 1.7f;                       // low/back -> forward and up
        self.rightArm.pitch = pitch;
        self.leftArm.pitch = pitch;
        self.rightArm.yaw = -0.12f;
        self.leftArm.yaw = 0.12f;
        self.rightArm.roll = 0f;
        self.leftArm.roll = 0f;
    }
}
