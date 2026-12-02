package com.contoh.animasi;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Memainkan animasi Bedrock pada model pemain.
 * Jika arah putaran atau posisi terasa terbalik di game, ubah tanda di bawah ini.
 */
public final class PemutarClip {

    // === Tanda konversi Bedrock -> Java (ubah ke 1 atau -1 untuk menyesuaikan) ===
    static final float ROT_X = -1.0F, ROT_Y = -1.0F, ROT_Z = 1.0F;
    static final float POS_X = -1.0F, POS_Y = -1.0F, POS_Z = 1.0F;
    static final float DURASI_CAMPUR = 4.0F; // tick

    private static final int KEPALA = 0, BADAN = 1, TANGAN_KANAN = 2, TANGAN_KIRI = 3, KAKI_KANAN = 4, KAKI_KIRI = 5;

    private static final class Pose {
        final float[][] v = new float[6][6]; // rotasi xyz (derajat), posisi xyz (piksel)
        final boolean[] ada = new boolean[6];
    }

    private static final class Status {
        String klip, klipLama;
        float mulai, mulaiLama, mulaiCampur, umurTerakhir;
    }

    private static final Map<Entity, Status> STATUS = new WeakHashMap<Entity, Status>();

    private PemutarClip() {}

    /** @return true jika animasi ditangani di sini (atau sengaja dibiarkan bawaan). */
    public static boolean terapkan(ModelBiped m, float limbAmount, float age, EntityPlayer p) {
        if (!Pustaka.siap()) return false;

        boolean diUdara = !p.onGround && !p.isRiding() && !p.isInWater()
                && !p.isOnLadder() && !p.capabilities.isFlying;
        boolean bergerak = limbAmount > 0.05F;
        String pilih = null;
        if (p.isRiding() || p.isInWater() || p.isOnLadder() || p.capabilities.isFlying) {
            pilih = null; // biarkan animasi bawaan
        } else if (diUdara) {
            pilih = "lompat";
        } else if (p.isSneaking()) {
            pilih = bergerak ? "jongkok_jalan" : "jongkok_diam";
        } else if (bergerak && p.isSprinting()) {
            pilih = "lari";
        } else if (bergerak) {
            pilih = "jalan";
        } else {
            pilih = "diam";
        }
        if (pilih == null || Pustaka.ambil(pilih) == null) return true;

        Status s = STATUS.get(p);
        if (s == null || age < s.umurTerakhir - 1.0F) {
            s = new Status();
            s.klip = pilih;
            s.mulai = age;
            s.mulaiCampur = -1000.0F;
            STATUS.put(p, s);
        }
        s.umurTerakhir = age;
        if (!pilih.equals(s.klip)) {
            s.klipLama = s.klip;
            s.mulaiLama = s.mulai;
            s.klip = pilih;
            s.mulai = age;
            s.mulaiCampur = age;
        }

        Pose sekarang = hitung(Pustaka.ambil(s.klip), (age - s.mulai) / 20.0F);
        float bobot = Math.min(1.0F, (age - s.mulaiCampur) / DURASI_CAMPUR);
        if (bobot < 1.0F && s.klipLama != null && Pustaka.ambil(s.klipLama) != null) {
            Pose lama = hitung(Pustaka.ambil(s.klipLama), (age - s.mulaiLama) / 20.0F);
            for (int b = 0; b < 6; b++) {
                if (!sekarang.ada[b] && !lama.ada[b]) continue;
                for (int c = 0; c < 6; c++) {
                    sekarang.v[b][c] = lama.v[b][c] + (sekarang.v[b][c] - lama.v[b][c]) * bobot;
                }
                sekarang.ada[b] = true;
            }
        }

        boolean tanganBebas = m.swingProgress <= 0.0F && !m.aimedBow && m.heldItemRight != 3;
        pasang(m.bipedHead, sekarang, KEPALA, true, true);
        pasang(m.bipedBody, sekarang, BADAN, false, true);
        pasang(m.bipedRightLeg, sekarang, KAKI_KANAN, false, true);
        pasang(m.bipedLeftLeg, sekarang, KAKI_KIRI, false, true);
        if (tanganBebas) {
            pasang(m.bipedRightArm, sekarang, TANGAN_KANAN, false, true);
            pasang(m.bipedLeftArm, sekarang, TANGAN_KIRI, false, true);
        }
        return true;
    }

    private static void pasang(net.minecraft.client.model.ModelRenderer r, Pose pose, int b,
                               boolean tambah, boolean dengan) {
        if (!pose.ada[b]) return;
        float[] v = pose.v[b];
        float rx = ROT_X * (float) Math.toRadians(v[0]);
        float ry = ROT_Y * (float) Math.toRadians(v[1]);
        float rz = ROT_Z * (float) Math.toRadians(v[2]);
        if (tambah) {
            r.rotateAngleX += rx;
            r.rotateAngleY += ry;
            r.rotateAngleZ += rz;
        } else {
            r.rotateAngleX = rx;
            r.rotateAngleY = ry;
            r.rotateAngleZ = rz;
        }
        r.rotationPointX += POS_X * v[3];
        r.rotationPointY += POS_Y * v[4];
        r.rotationPointZ += POS_Z * v[5];
    }

    private static float[] atau0(float[] v) { return v == null ? new float[3] : v; }

    private static Pose hitung(Klip k, float detik) {
        float t = k.waktu(detik);
        Pose p = new Pose();

        float[] wr = k.rotasi("waist", t), br = k.rotasi("body", t);
        float[] wp = k.posisi("waist", t), bp = k.posisi("body", t), rp = k.posisi("root", t);
        float[] kr = k.rotasi("head", t), kp = k.posisi("head", t);
        float[] tkr = k.rotasi("rightArm", t), tkp = k.posisi("rightArm", t);
        float[] tir = k.rotasi("leftArm", t), tip = k.posisi("leftArm", t);
        float[] fkr = k.rotasi("rightLeg", t), fkp = k.posisi("rightLeg", t);
        float[] fir = k.rotasi("leftLeg", t), fip = k.posisi("leftLeg", t);

        boolean punyaBadan = wr != null || br != null || wp != null || bp != null || rp != null;
        float[] badanRot = new float[3], badanPos = new float[3];
        for (int c = 0; c < 3; c++) {
            badanRot[c] = atau0(wr)[c] + atau0(br)[c];
            badanPos[c] = atau0(rp)[c] + atau0(wp)[c] + atau0(bp)[c];
        }
        isi(p, BADAN, punyaBadan, badanRot, badanPos, null, null);
        isi(p, KEPALA, punyaBadan || kr != null || kp != null, badanRot, badanPos, kr, kp);
        isi(p, TANGAN_KANAN, punyaBadan || tkr != null || tkp != null, badanRot, badanPos, tkr, tkp);
        isi(p, TANGAN_KIRI, punyaBadan || tir != null || tip != null, badanRot, badanPos, tir, tip);

        // Kaki ada di bawah "root": hanya ikut posisi root
        float[] rootPos = atau0(rp);
        isi(p, KAKI_KANAN, fkr != null || fkp != null || rp != null, new float[3], rootPos, fkr, fkp);
        isi(p, KAKI_KIRI, fir != null || fip != null || rp != null, new float[3], rootPos, fir, fip);
        return p;
    }

    private static void isi(Pose p, int b, boolean ada, float[] indukRot, float[] indukPos,
                            float[] rot, float[] pos) {
        p.ada[b] = ada;
        if (!ada) return;
        for (int c = 0; c < 3; c++) {
            p.v[b][c] = indukRot[c] + (rot == null ? 0.0F : rot[c]);
            p.v[b][3 + c] = indukPos[c] + (pos == null ? 0.0F : pos[c]);
        }
    }
}
