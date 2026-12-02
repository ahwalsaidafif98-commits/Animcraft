package com.contoh.animasi;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;

public class ModelArmor extends ModelBiped {

    public ModelArmor(float ukuran) {
        super(ukuran);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbAmount, float age,
                                  float yaw, float pitch, float scale, Entity entity) {
        Animator.reset(this);
        super.setRotationAngles(limbSwing, limbAmount, age, yaw, pitch, scale, entity);
        Animator.terapkan(this, limbSwing, limbAmount, age, entity);
        copyModelAngles(bipedHead, bipedHeadwear);
    }
}
