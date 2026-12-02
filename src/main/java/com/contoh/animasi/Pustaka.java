package com.contoh.animasi;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Memuat animasi dari file .mcpack milik pemain sendiri.
 * Taruh file-nya di folder ".minecraft/animasi/". File pack TIDAK ikut dibundel ke mod.
 */
public final class Pustaka {

    // {nama, file animasi, id animasi, paksa ulang}
    private static final String[][] DAFTAR = {
        {"diam",          "player.parado.animation.json",   "animation.player.parado",    "1"},
        {"jalan",         "player.mov.animation.json",      "animation.player.andar",     "1"},
        {"lari",          "player.mov.animation.json",      "animation.player.correr",    "1"},
        {"lompat",        "player.animation.pular.json",    "animation.player.pular_d",   "0"},
        {"jongkok_diam",  "player.animation.abaixado.json", "animation.player.abaixado_p", "1"},
        {"jongkok_jalan", "player.animation.abaixado.json", "animation.player.abaixado_m", "1"},
    };

    private static final Map<String, Klip> KLIP = new HashMap<String, Klip>();

    private Pustaka() {}

    public static boolean siap() { return !KLIP.isEmpty(); }

    public static Klip ambil(String nama) { return KLIP.get(nama); }

    public static void muat(File dataMc) {
        File folder = new File(dataMc, "animasi");
        File[] daftar = folder.listFiles();
        if (daftar == null) {
            System.out.println("[Waneknain Animation] Folder " + folder + " tidak ada; memakai animasi bawaan mod.");
            return;
        }
        for (File f : daftar) {
            String n = f.getName().toLowerCase();
            if (!n.endsWith(".mcpack") && !n.endsWith(".zip")) continue;
            try {
                muatDari(f);
                if (siap()) {
                    System.out.println("[Waneknain Animation] " + KLIP.size() + " animasi dimuat dari " + f.getName());
                    return;
                }
            } catch (Exception e) {
                System.out.println("[Waneknain Animation] Gagal membaca " + f.getName() + ": " + e);
            }
        }
        System.out.println("[Waneknain Animation] Tidak ada animasi yang cocok di " + folder + "; memakai animasi bawaan mod.");
    }

    private static byte[] semua(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        in.close();
        return out.toByteArray();
    }

    private static void muatDari(File berkas) throws IOException {
        ZipFile zip = new ZipFile(berkas);
        try {
            Map<String, byte[]> isi = null;
            ZipEntry arsip = zip.getEntry("__brarchive/animations.brarchive");
            if (arsip != null) isi = BrArchive.baca(semua(zip.getInputStream(arsip)));

            JsonParser parser = new JsonParser();
            Map<String, JsonObject> cache = new HashMap<String, JsonObject>();
            for (String[] d : DAFTAR) {
                JsonObject dokumen = cache.get(d[1]);
                if (dokumen == null) {
                    byte[] data = null;
                    if (isi != null) data = isi.get(d[1]);
                    if (data == null) {
                        ZipEntry e = zip.getEntry("animations/" + d[1]);
                        if (e != null) data = semua(zip.getInputStream(e));
                    }
                    if (data == null) continue;
                    dokumen = parser.parse(new String(data, "UTF-8")).getAsJsonObject();
                    cache.put(d[1], dokumen);
                }
                JsonElement anim = dokumen.getAsJsonObject("animations").get(d[2]);
                if (anim == null || !anim.isJsonObject()) continue;
                KLIP.put(d[0], new Klip(anim.getAsJsonObject(), "1".equals(d[3])));
            }
        } finally {
            zip.close();
        }
    }
}
