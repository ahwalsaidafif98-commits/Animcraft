package com.contoh.animasi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Satu animasi Bedrock (keyframe rotasi dan posisi per tulang). */
public class Klip {

    private static final class Kunci {
        float t;
        float[] pre, post;
        boolean catmull;
    }

    public final float panjang;
    public final boolean ulang;
    private final Map<String, Kunci[]> rot = new HashMap<String, Kunci[]>();
    private final Map<String, Kunci[]> pos = new HashMap<String, Kunci[]>();

    public Klip(JsonObject anim, boolean paksaUlang) {
        float p = anim.has("animation_length") ? anim.get("animation_length").getAsFloat() : 0.0F;
        this.panjang = p;
        boolean loop = anim.has("loop") && anim.get("loop").isJsonPrimitive()
                && anim.get("loop").getAsJsonPrimitive().isBoolean() && anim.get("loop").getAsBoolean();
        this.ulang = (loop || paksaUlang) && p > 0.0F;

        if (!anim.has("bones")) return;
        for (Map.Entry<String, JsonElement> e : anim.getAsJsonObject("bones").entrySet()) {
            if (!e.getValue().isJsonObject()) continue;
            JsonObject tulang = e.getValue().getAsJsonObject();
            Kunci[] r = urai(tulang.get("rotation"));
            Kunci[] q = urai(tulang.get("position"));
            if (r != null) rot.put(e.getKey(), r);
            if (q != null) pos.put(e.getKey(), q);
        }
    }

    private static float[] vektor(JsonElement el) {
        if (el == null) return null;
        if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()) {
            float n = el.getAsFloat();
            return new float[] {n, n, n};
        }
        if (!el.isJsonArray()) return null;
        JsonArray a = el.getAsJsonArray();
        if (a.size() != 3) return null;
        float[] v = new float[3];
        for (int i = 0; i < 3; i++) {
            JsonElement x = a.get(i);
            if (!x.isJsonPrimitive() || !x.getAsJsonPrimitive().isNumber()) return null; // molang: dilewati
            v[i] = x.getAsFloat();
        }
        return v;
    }

    private static Kunci[] urai(JsonElement el) {
        if (el == null) return null;
        List<Kunci> daftar = new ArrayList<Kunci>();
        float[] tunggal = vektor(el);
        if (tunggal != null) {
            Kunci k = new Kunci();
            k.pre = k.post = tunggal;
            daftar.add(k);
        } else if (el.isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : el.getAsJsonObject().entrySet()) {
                Kunci k = new Kunci();
                try {
                    k.t = Float.parseFloat(e.getKey());
                } catch (NumberFormatException ex) {
                    return null;
                }
                JsonElement v = e.getValue();
                if (v.isJsonObject()) {
                    JsonObject o = v.getAsJsonObject();
                    k.pre = vektor(o.get("pre"));
                    k.post = vektor(o.get("post"));
                    k.catmull = o.has("lerp_mode") && "catmullrom".equals(o.get("lerp_mode").getAsString());
                    if (k.pre == null) k.pre = k.post;
                    if (k.post == null) k.post = k.pre;
                } else {
                    k.pre = k.post = vektor(v);
                }
                if (k.pre == null) return null;
                daftar.add(k);
            }
        } else {
            return null;
        }
        if (daftar.isEmpty()) return null;
        Collections.sort(daftar, new Comparator<Kunci>() {
            public int compare(Kunci a, Kunci b) { return Float.compare(a.t, b.t); }
        });
        return daftar.toArray(new Kunci[0]);
    }

    public float waktu(float detik) {
        if (panjang <= 0.0F) return 0.0F;
        if (ulang) return detik % panjang;
        return Math.min(detik, panjang);
    }

    public float[] rotasi(String tulang, float t) { return nilai(rot.get(tulang), t); }

    public float[] posisi(String tulang, float t) { return nilai(pos.get(tulang), t); }

    private static float[] nilai(Kunci[] k, float t) {
        if (k == null) return null;
        int n = k.length;
        if (t <= k[0].t) return k[0].pre;
        if (t >= k[n - 1].t) return k[n - 1].post;
        int i = 0;
        while (i + 1 < n && k[i + 1].t <= t) i++;
        Kunci a = k[i], b = k[i + 1];
        float f = (t - a.t) / (b.t - a.t);
        float[] v1 = a.post, v2 = b.pre;
        float[] hasil = new float[3];
        if (a.catmull || b.catmull) {
            float[] v0 = i > 0 ? k[i - 1].post : v1;
            float[] v3 = i + 2 < n ? k[i + 2].pre : v2;
            float f2 = f * f, f3 = f2 * f;
            for (int c = 0; c < 3; c++) {
                hasil[c] = 0.5F * (2.0F * v1[c] + (-v0[c] + v2[c]) * f
                        + (2.0F * v0[c] - 5.0F * v1[c] + 4.0F * v2[c] - v3[c]) * f2
                        + (-v0[c] + 3.0F * v1[c] - 3.0F * v2[c] + v3[c]) * f3);
            }
        } else {
            for (int c = 0; c < 3; c++) hasil[c] = v1[c] + (v2[c] - v1[c]) * f;
        }
        return hasil;
    }
}
