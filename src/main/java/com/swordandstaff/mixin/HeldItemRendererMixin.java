package com.swordandstaff.mixin;

import com.swordandstaff.client.animation.AnimationPose;
import com.swordandstaff.client.animation.PlayerAnimatorController;
import com.swordandstaff.weapon.CombatWeaponItem;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void swordandstaff$applyWeaponPose(AbstractClientPlayerEntity player, float tickDelta, float pitch,
                                               Hand hand, float swingProgress, ItemStack item,
                                               float equipProgress, MatrixStack matrices,
                                               VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (hand != Hand.MAIN_HAND || !(item.getItem() instanceof CombatWeaponItem)) return;
        AnimationPose pose = PlayerAnimatorController.getPose(player.getUuid());
        if (pose == null) return;
        matrices.multiply(RotationAxis.POSITIVE_X.rotation(pose.weaponPitch * 0.65f));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(pose.weaponYaw * 0.65f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotation(pose.weaponRoll * 0.65f));
    }
}
