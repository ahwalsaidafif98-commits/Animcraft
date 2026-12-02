package com.contoh.animasi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

/** Animasi orang pertama gaya 1.7: ayunan tetap terlihat saat item dipakai. */
public class ItemRendererLama extends ItemRenderer {

    private final Minecraft mc;

    public ItemRendererLama(Minecraft mc) {
        super(mc);
        this.mc = mc;
    }

    @Override
    public void renderItemInFirstPerson(float pt) {
        EntityPlayerSP p = mc.thePlayer;
        ItemStack item = p.getCurrentEquippedItem();
        EnumAction aksi = item == null ? EnumAction.NONE : item.getItemUseAction();

        // Di luar keadaan "sedang memakai item", pakai animasi bawaan
        if (p.getItemInUseCount() <= 0 || aksi == EnumAction.NONE) {
            super.renderItemInFirstPerson(pt);
            return;
        }

        float ayun = p.getSwingProgress(pt);
        float pitch = p.prevRotationPitch + (p.rotationPitch - p.prevRotationPitch) * pt;
        float yaw = p.prevRotationYaw + (p.rotationYaw - p.prevRotationYaw) * pt;

        // Pencahayaan
        GlStateManager.pushMatrix();
        GlStateManager.rotate(pitch, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();

        int cahaya = mc.theWorld.getCombinedLight(
                new BlockPos(p.posX, p.posY + p.getEyeHeight(), p.posZ), 0);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,
                (float) (cahaya & 65535), (float) (cahaya >> 16));

        // Tangan sedikit tertinggal saat kamera diputar
        float armPitch = p.prevRenderArmPitch + (p.renderArmPitch - p.prevRenderArmPitch) * pt;
        float armYaw = p.prevRenderArmYaw + (p.renderArmYaw - p.prevRenderArmYaw) * pt;
        GlStateManager.rotate((p.rotationPitch - armPitch) * 0.1F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate((p.rotationYaw - armYaw) * 0.1F, 0.0F, 1.0F, 0.0F);

        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();

        if (aksi == EnumAction.EAT || aksi == EnumAction.DRINK) {
            makan(p, item, pt);
            posisiDasar(ayun);
        } else if (aksi == EnumAction.BLOCK) {
            posisiDasar(ayun);
            tangkis();
        } else if (aksi == EnumAction.BOW) {
            posisiDasar(ayun);
            busur(p, item, pt);
        }

        renderItem(p, item, ItemCameraTransforms.TransformType.FIRST_PERSON);

        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        RenderHelper.disableStandardItemLighting();
    }

    private void posisiDasar(float ayun) {
        GlStateManager.translate(0.56F, -0.52F, -0.72F);
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
        float a = MathHelper.sin(ayun * ayun * (float) Math.PI);
        float b = MathHelper.sin(MathHelper.sqrt_float(ayun) * (float) Math.PI);
        GlStateManager.rotate(a * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(b * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(b * -80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(0.4F, 0.4F, 0.4F);
    }

    private void tangkis() {
        GlStateManager.translate(-0.5F, 0.2F, 0.0F);
        GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
    }

    private void makan(EntityPlayerSP p, ItemStack item, float pt) {
        float sisa = p.getItemInUseCount() - pt + 1.0F;
        float rasio = sisa / item.getMaxItemUseDuration();
        float goyang = MathHelper.abs(MathHelper.cos(sisa / 4.0F * (float) Math.PI) * 0.1F);
        if (rasio >= 0.8F) goyang = 0.0F;
        GlStateManager.translate(0.0F, goyang, 0.0F);
        float t = 1.0F - (float) Math.pow(rasio, 27.0D);
        GlStateManager.translate(t * 0.6F, t * -0.5F, 0.0F);
        GlStateManager.rotate(t * 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(t * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(t * 30.0F, 0.0F, 0.0F, 1.0F);
    }

    private void busur(EntityPlayerSP p, ItemStack item, float pt) {
        GlStateManager.rotate(-18.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(-12.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-8.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(-0.9F, 0.2F, 0.0F);
        float lama = item.getMaxItemUseDuration() - (p.getItemInUseCount() - pt + 1.0F);
        float tarik = lama / 20.0F;
        tarik = Math.min((tarik * tarik + tarik * 2.0F) / 3.0F, 1.0F);
        if (tarik > 0.1F) {
            float getar = MathHelper.sin((lama - 0.1F) * 1.3F) * (tarik - 0.1F);
            GlStateManager.translate(0.0F, getar * 0.01F, 0.0F);
        }
        GlStateManager.translate(0.0F, 0.0F, tarik * 0.1F);
        GlStateManager.scale(1.0F, 1.0F, 1.0F + tarik * 0.2F);
    }
}
