package com.contoh.animasi;

import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;

/** Armor memakai model beranimasi agar mengikuti gerakan tubuh. */
public class LapisanArmor extends LayerBipedArmor {

    public LapisanArmor(RendererLivingEntity<?> render) {
        super(render);
    }

    @Override
    protected void initArmor() {
        this.modelLeggings = new ModelArmor(0.5F);
        this.modelArmor = new ModelArmor(1.0F);
    }
}
