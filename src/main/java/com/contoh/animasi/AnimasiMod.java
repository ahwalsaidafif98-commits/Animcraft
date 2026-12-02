package com.contoh.animasi;

import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;

@Mod(modid = "waneknainanimation", name = "Waneknain Animation", version = "1.0.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class AnimasiMod {

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        Pustaka.muat(net.minecraft.client.Minecraft.getMinecraft().mcDataDir);
        Pemasang.pasangModelPemain();
        Pemasang.pasangItemRenderer();
        FMLCommonHandler.instance().bus().register(new AyunanSaatPakaiItem());
    }
}
