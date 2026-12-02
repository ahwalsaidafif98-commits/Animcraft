package com.contoh.animasi;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

/** Semua rumus animasi tubuh. Ubah angka di sini untuk mengatur gaya gerak. */
public final class Animator {

    private static final class Status {
        float umurTerakhir;
        float jalan, lari, udara;
    }

    private static final Map<Entity, Status> STATUS = new WeakHashMap<Entity, Status>();

    private Animator() {}

    /** Nilai yang tidak di-reset oleh Minecraft harus dinolkan tiap frame. */
    public static void reset(ModelBiped m) {
        m.bipedHead.rotateAngleZ = 0.0F;
        m.bipedBody.rotateAngleZ = 0.0F;
        m.bipedRightLeg.rotateAngleY = 0.0F;
        m.bipedLeftLeg.rotateAngleY = 0.0F;
        m.bipedRightLeg.rotateAngleZ = 0.0F;
        m.bipedLeftLeg.rotateAngleZ = 0.0F;
        m.bipedHead.rotationPointX = 0.0F;
        m.bipedHead.rotationPointZ = 0.0F;
        m.bipedBody.rotationPointX = 0.0F;
        m.bipedBody.rotationPointY = 0.0F;
        m.bipedBody.rotationPointZ = 0.0F;
        m.bipedRightLeg.rotationPointX = -1.9F;
        m.bipedLeftLeg.rotationPointX = 1.9F;
        m.bipedRightArm.rotationPointX = -5.0F;
        m.bipedRightArm.rotationPointZ = 0.0F;
        m.bipedLeftArm.rotationPointX = 5.0F;
        m.bipedLeftArm.rotationPointZ = 0.0F;
    }

    public static void terapkan(ModelBiped m, float limbSwing, float limbAmount,
                                float age, Entity entity) {
        if (!(entity instanceof EntityPlayer)) return;
        // Tangan orang pertama memanggil model dengan umur 0: jangan diubah
        if (age == 0.0F) return;

        EntityPlayer p = (EntityPlayer) entity;
        if (p.isPlayerSleeping()) return;
        // Animasi dari pack Bedrock (jika file .mcpack ada di .minecraft/animasi)
        if (PemutarClip.terapkan(m, limbAmount, age, p)) return;

        Status s = STATUS.get(entity);
        if (s == null) {
            s = new Status();
            s.umurTerakhir = age;
            STATUS.put(entity, s);
        }
        float delta = MathHelper.clamp_float(age - s.umurTerakhir, 0.0F, 2.0F);
        s.umurTerakhir = age;

        boolean diUdara = !p.onGround && !p.isRiding() && !p.isInWater()
                && !p.isOnLadder() && !p.capabilities.isFlying;
        boolean bergerak = limbAmount > 0.05F && !diUdara && !p.isRiding();

        s.jalan = dekati(s.jalan, bergerak ? 1.0F : 0.0F, delta * 0.25F);
        s.lari = dekati(s.lari, bergerak && p.isSprinting() ? 1.0F : 0.0F, delta * 0.2F);
        s.udara = dekati(s.udara, diUdara ? 1.0F : 0.0F, delta * 0.25F);

        boolean memanah = m.aimedBow;
        boolean kananBebas = !memanah && m.heldItemRight != 3 && m.swingProgress <= 0.0F;
        boolean kiriBebas = !memanah;

        // --- Diam: bernapas ---
        float diam = (1.0F - s.jalan) * (1.0F - s.udara);
        float napas = MathHelper.sin(age * 0.08F);
        if (kananBebas) {
            m.bipedRightArm.rotateAngleZ += diam * (0.05F + napas * 0.03F);
            m.bipedRightArm.rotateAngleX += diam * napas * 0.04F;
        }
        if (kiriBebas) {
            m.bipedLeftArm.rotateAngleZ -= diam * (0.05F + napas * 0.03F);
            m.bipedLeftArm.rotateAngleX -= diam * napas * 0.04F;
        }
        if (!m.isRiding) {
            m.bipedRightLeg.rotateAngleZ += diam * 0.04F;
            m.bipedLeftLeg.rotateAngleZ -= diam * 0.04F;
        }

        // --- Jalan: badan berputar mengikuti langkah ---
        float langkah = MathHelper.sin(limbSwing * 0.6662F);
        float putar = langkah * 0.15F * s.jalan * Math.min(limbAmount, 1.0F);
        if (!memanah) {
            m.bipedBody.rotateAngleY += putar;
            m.bipedRightArm.rotateAngleY += putar;
            m.bipedLeftArm.rotateAngleY += putar;
        }

        // --- Lari: ayunan lebih lebar ---
        if (kananBebas) {
            m.bipedRightArm.rotateAngleX *= 1.0F + 0.4F * s.lari;
            m.bipedRightArm.rotateAngleZ += 0.15F * s.lari;
        }
        if (kiriBebas) {
            m.bipedLeftArm.rotateAngleX *= 1.0F + 0.4F * s.lari;
            m.bipedLeftArm.rotateAngleZ -= 0.15F * s.lari;
        }

        // --- Lompat dan jatuh ---
        if (s.udara > 0.0F) {
            boolean jatuh = p.posY - p.prevPosY < -0.1D;
            float lebar = jatuh ? 0.9F + MathHelper.sin(age * 0.6F) * 0.1F : 0.4F;
            if (kananBebas) {
                m.bipedRightArm.rotateAngleX = campur(m.bipedRightArm.rotateAngleX, -0.35F, s.udara);
                m.bipedRightArm.rotateAngleZ = campur(m.bipedRightArm.rotateAngleZ, lebar, s.udara);
            }
            if (kiriBebas) {
                m.bipedLeftArm.rotateAngleX = campur(m.bipedLeftArm.rotateAngleX, -0.35F, s.udara);
                m.bipedLeftArm.rotateAngleZ = campur(m.bipedLeftArm.rotateAngleZ, -lebar, s.udara);
            }
            m.bipedRightLeg.rotateAngleX = campur(m.bipedRightLeg.rotateAngleX, -0.45F, s.udara);
            m.bipedLeftLeg.rotateAngleX = campur(m.bipedLeftLeg.rotateAngleX, 0.25F, s.udara);
        }

        // Bahu mengikuti putaran badan
        float y = m.bipedBody.rotateAngleY;
        m.bipedRightArm.rotationPointZ = MathHelper.sin(y) * 5.0F;
        m.bipedRightArm.rotationPointX = -MathHelper.cos(y) * 5.0F;
        m.bipedLeftArm.rotationPointZ = -MathHelper.sin(y) * 5.0F;
        m.bipedLeftArm.rotationPointX = MathHelper.cos(y) * 5.0F;

        // --- Lari: badan condong ke depan (tidak saat jongkok) ---
        if (!m.isSneak && !m.isRiding && s.lari > 0.0F) {
            float condong = 0.25F * s.lari;
            m.bipedBody.rotateAngleX += condong;
            float z = 0.1F + MathHelper.sin(condong) * 12.0F;
            float tinggi = MathHelper.cos(condong) * 12.0F;
            m.bipedRightLeg.rotationPointZ = z;
            m.bipedLeftLeg.rotationPointZ = z;
            m.bipedRightLeg.rotationPointY = tinggi;
            m.bipedLeftLeg.rotationPointY = tinggi;
            float bahu = MathHelper.sin(condong) * 2.0F;
            m.bipedRightArm.rotationPointZ += bahu;
            m.bipedLeftArm.rotationPointZ += bahu;
        }
    }

    private static float dekati(float nilai, float target, float langkah) {
        if (nilai < target) return Math.min(nilai + langkah, target);
        return Math.max(nilai - langkah, target);
    }

    private static float campur(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
