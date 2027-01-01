package cn.voicechat.subtitle.client;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client-side HUD settings. Forge creates config/voicechat_subtitle-client.toml automatically. */
public final class SubtitleConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue BOTTOM_MARGIN;
    public static final ForgeConfigSpec.IntValue LINE_SPACING;
    public static final ForgeConfigSpec.IntValue MAX_LINES;
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("hud");
        BOTTOM_MARGIN = BUILDER
                .comment("Vertical position of subtitles: distance in GUI pixels from the bottom of the screen. Increase this to move subtitles higher.")
                .defineInRange("bottomMargin", 100, 40, 300);
        LINE_SPACING = BUILDER
                .comment("Vertical distance between subtitle lines, in GUI pixels.")
                .defineInRange("lineSpacing", 18, 10, 40);
        MAX_LINES = BUILDER
                .comment("Maximum number of subtitle lines shown at once.")
                .defineInRange("maxLines", 3, 1, 8);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private SubtitleConfig() { }
}
