package com.contoh.animasi;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;

/**
 * Mengganti model dan renderer bawaan lewat reflection.
 * Field dicari berdasarkan TIPE, jadi tetap jalan di nama obfuscated.
 */
public final class Pemasang {

    private Pemasang() {}

    @SuppressWarnings("unchecked")
    public static void pasangModelPemain() {
        Map<String, RenderPlayer> skinMap =
                Minecraft.getMinecraft().getRenderManager().getSkinMap();

        for (Map.Entry<String, RenderPlayer> entry : skinMap.entrySet()) {
            RenderPlayer render = entry.getValue();
            boolean slim = "slim".equals(entry.getKey());

            ModelPemain model = new ModelPemain(0.0F, slim);
            set(cariField(RendererLivingEntity.class, ModelBase.class), render, model);

            Field layerField = cariField(RendererLivingEntity.class, List.class);
            List<Object> layers = (List<Object>) get(layerField, render);

            for (int i = 0; i < layers.size(); i++) {
                Object layer = layers.get(i);
                if (layer instanceof LayerCustomHead) {
                    // Layer ini menyimpan referensi kepala model lama
                    layers.set(i, new LayerCustomHead(model.bipedHead));
                } else if (layer.getClass() == LayerBipedArmor.class) {
                    layers.set(i, new LapisanArmor(render));
                }
            }
        }
    }

    public static void pasangItemRenderer() {
        Minecraft mc = Minecraft.getMinecraft();
        ItemRendererLama renderer = new ItemRendererLama(mc);
        set(cariField(Minecraft.class, ItemRenderer.class), mc, renderer);
        set(cariField(EntityRenderer.class, ItemRenderer.class), mc.entityRenderer, renderer);
    }

    private static Field cariField(Class<?> pemilik, Class<?> tipe) {
        for (Field field : pemilik.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && field.getType() == tipe) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new IllegalStateException("Field " + tipe.getName()
                + " tidak ada di " + pemilik.getName());
    }

    private static Object get(Field field, Object target) {
        try {
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void set(Field field, Object target, Object value) {
        try {
            field.set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
