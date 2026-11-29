package net.v972.dinnerware.client.animation;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AnimationUtils;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;

public final class TrayThirdPersonAnimationProvider implements DinnerwareThirdPersonAnimationProvider {
    @Override
    public boolean poseRightArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm mainArm) {
        model.rightArm.xRot = -((float) Math.PI / 8F);
        AnimationUtils.bobModelPart(model.rightArm, state.ageInTicks, -1.0F);  // * -1 from regular

        return true;
    }

    @Override
    public boolean poseLeftArm(ItemStack stack, HumanoidModel<?> model, HumanoidRenderState state, HumanoidArm mainArm) {
        model.leftArm.xRot = -((float) Math.PI / 8F);
        AnimationUtils.bobModelPart(model.leftArm, state.ageInTicks, 1.0F);  // * -1 from regular

        return true;
    }

    @Override
    public boolean isTwoHanded() {
        return true;
    }
}