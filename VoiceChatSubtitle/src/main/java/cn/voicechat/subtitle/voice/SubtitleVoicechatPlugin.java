package cn.voicechat.subtitle.voice;

import cn.voicechat.subtitle.asr.SpeechEngine;
import cn.voicechat.subtitle.client.SubtitleStore;
import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.ClientReceiveSoundEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;

@ForgeVoicechatPlugin
public final class SubtitleVoicechatPlugin implements VoicechatPlugin {
    @Override public String getPluginId() { return "voicechat_subtitle"; }

    @Override
    public void initialize(de.maxhenkel.voicechat.api.VoicechatApi api) {
        SpeechEngine.initialize();
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(ClientReceiveSoundEvent.EntitySound.class, event -> {
            short[] frame = event.getRawAudio();
            if (frame == null) return;
            SpeechEngine.accept(event.getEntityId(), frame.clone());
        });
    }
}
