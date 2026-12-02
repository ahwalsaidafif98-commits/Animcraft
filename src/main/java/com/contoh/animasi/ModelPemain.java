package com.contoh.animasi;

import net.minecraft.client.model.ModelPlayer;
import net.minecraft.entity.Entity;

public class ModelPemain extends ModelPlayer {

    public ModelPemain(float ukuran, boolean slim) {
        super(ukuran, slim);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbAmount, float age,
                                  float yaw, float pitch, float scale, Entity entity) {
        Animator.reset(this);
        super.setRotationAngles(limbSwing, limbAmount, age, yaw, pitch, scale, entity);
        Animator.terapkan(this, limbSwing, limbAmount, age, entity);

        // Samakan lapisan luar skin dengan bagian tubuh utama
        copyModelAngles(bipedLeftLeg, bipedLeftLegwear);
        copyModelAngles(bipedRightLeg, bipedRightLegwear);
        copyModelAngles(bipedLeftArm, bipedLeftArmwear);
        copyModelAngles(bipedRightArm, bipedRightArmwear);
        copyModelAngles(bipedBody, bipedBodyWear);
        copyModelAngles(bipedHead, bipedHeadwear);
    }
}
