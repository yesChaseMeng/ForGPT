package cn.voicechat.subtitle.client;

import net.minecraft.network.chat.Component;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "voicechat_subtitle", value = Dist.CLIENT)
public final class SubtitleHud {
    private SubtitleHud() { }

    @SubscribeEvent
    public static void render(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.HOTBAR.type()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        SubtitleStore.prune();
        GuiGraphics g = event.getGuiGraphics();
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        int bottomMargin = SubtitleConfig.BOTTOM_MARGIN.get();
        int lineSpacing = SubtitleConfig.LINE_SPACING.get();
        int maxLines = SubtitleConfig.MAX_LINES.get();
        // The baseline is now 100 GUI pixels above the bottom by default,
        // leaving a clear gap above the hotbar and offhand slot.
        int y = height - bottomMargin;
        int shown = 0;
        for (var entry : SubtitleStore.snapshot().entrySet()) {
            if (shown >= maxLines) break;
            Player player = mc.level.getPlayerByUUID(entry.getKey());
            String name = player == null ? "玩家" : player.getGameProfile().getName();
            String line = name + "：" + entry.getValue().text();
            int maxWidth = Math.min(width - 24, 520);
            if (mc.font.width(line) > maxWidth) {
                Component text = Component.literal(line);
                line = mc.font.substrByWidth(text, maxWidth - 12).getString() + "…";
            }
            int x = (width - mc.font.width(line) - 16) / 2;
            int lineY = y - shown * lineSpacing;
            g.fill(x, lineY - 3, x + mc.font.width(line) + 16, lineY + 13, 0x99000000);
            g.drawString(mc.font, line, x + 8, lineY, 0xFFFFFF, false);
            shown++;
        }
        if (shown == 0 && !SubtitleStore.status().isBlank()) {
            String s = SubtitleStore.status();
            int x = (width - mc.font.width(s)) / 2;
            g.drawString(mc.font, s, x, height - bottomMargin, 0xFFCCCCCC, false);
        }
    }
}
