package cn.voicechat.subtitle;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import cn.voicechat.subtitle.client.SubtitleConfig;

@Mod(VoiceChatSubtitle.MOD_ID)
public final class VoiceChatSubtitle {
    public static final String MOD_ID = "voicechat_subtitle";
    public VoiceChatSubtitle() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SubtitleConfig.SPEC);
    }
}
