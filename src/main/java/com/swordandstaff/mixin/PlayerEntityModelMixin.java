package com.swordandstaff.mixin;

import com.swordandstaff.client.animation.AnimationPose;
import com.swordandstaff.client.animation.PlayerAnimatorController;
import com.swordandstaff.weapon.CombatWeaponItem;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class PlayerEntityModelMixin<T extends LivingEntity> {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void swordandstaff$applyPose(T entity, float limbAngle, float limbDistance,
                                         float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof PlayerEntity player)) return;
        if (!(player.getMainHandStack().getItem() instanceof CombatWeaponItem)
                && !PlayerAnimatorController.isAnimating(player.getUuid())) return;

        AnimationPose pose = PlayerAnimatorController.getPose(player.getUuid());
        if (pose == null) return;

        BipedEntityModel<?> self = (BipedEntityModel<?>) (Object) this;
        self.body.pitch += pose.bodyPitch;
        self.body.yaw += pose.bodyYaw;
        self.body.roll += pose.bodyRoll;

        self.head.pitch += pose.headPitch;
        self.head.yaw += pose.headYaw;
        self.head.roll += pose.headRoll;

        self.rightArm.pitch = pose.rightArmPitch;
        self.rightArm.yaw = pose.rightArmYaw;
        self.rightArm.roll = pose.rightArmRoll;

        self.leftArm.pitch = pose.leftArmPitch;
        self.leftArm.yaw = pose.leftArmYaw;
        self.leftArm.roll = pose.leftArmRoll;

        if (PlayerAnimatorController.isAnimating(player.getUuid())) {
            self.rightLeg.pitch = pose.rightLegPitch;
            self.leftLeg.pitch = pose.leftLegPitch;
        }
    }
}
