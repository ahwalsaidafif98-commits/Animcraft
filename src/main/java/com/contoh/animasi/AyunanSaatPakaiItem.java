package com.contoh.animasi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Tahan klik kiri saat block / makan / memanah: tangan berayun.
 * Hanya visual di layar sendiri, tidak mengirim paket ke server.
 */
public class AyunanSaatPakaiItem {

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || mc.currentScreen != null) return;
        if (!p.isUsingItem() || !mc.gameSettings.keyBindAttack.isKeyDown()) return;

        // 6 tick = durasi ayunan normal
        if (!p.isSwingInProgress || p.swingProgressInt >= 3 || p.swingProgressInt < 0) {
            p.swingProgressInt = -1;
            p.isSwingInProgress = true;
        }
    }
}
