package cn.voicechat.subtitle.client;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class SubtitleStore {
    public record Line(String text, long updatedAt, boolean finished) { }
    private static final Map<UUID, Line> LINES = new ConcurrentHashMap<>();
    private static volatile String status = "正在等待 Simple Voice Chat 音频…";
    private SubtitleStore() { }
    public static void put(UUID id, String text, boolean finished) { LINES.put(id, new Line(text, System.currentTimeMillis(), finished)); }
    public static Map<UUID, Line> snapshot() { return Map.copyOf(LINES); }
    public static String status() { return status; }
    public static void setStatus(String value) { status = value; }
    public static void prune() { long now = System.currentTimeMillis(); LINES.entrySet().removeIf(e -> now - e.getValue().updatedAt() > 6500); }
}
