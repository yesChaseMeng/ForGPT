package cn.voicechat.subtitle.asr;

import cn.voicechat.subtitle.client.SubtitleStore;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.LibVosk;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.*;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Per-speaker streaming Vosk recognizers. Audio is processed off the Minecraft thread. */
public final class SpeechEngine {
    private static final float SAMPLE_RATE = 48000.0f;
    private static final Pattern TEXT = Pattern.compile("\\\"text\\\"\\s*:\\s*\\\"(.*?)\\\"");
    private static final Pattern PARTIAL = Pattern.compile("\\\"partial\\\"\\s*:\\s*\\\"(.*?)\\\"");
    private static final ThreadPoolExecutor WORKERS = new ThreadPoolExecutor(
            1, 1, 0L, TimeUnit.MILLISECONDS,
            new ArrayBlockingQueue<>(512),
            r -> { Thread t = new Thread(r, "VoiceSubtitle-ASR"); t.setDaemon(true); return t; },
            new ThreadPoolExecutor.DiscardOldestPolicy());
    private static final Map<UUID, Recognizer> RECOGNIZERS = new ConcurrentHashMap<>();
    private static final AtomicBoolean STARTED = new AtomicBoolean(false);
    private static volatile Model model;
    private static volatile String startupError;

    private SpeechEngine() { }

    public static void initialize() {
        if (!STARTED.compareAndSet(false, true)) return;
        WORKERS.execute(() -> {
            try {
                Path modelPath = Paths.get("config", "voicechat_subtitle", "vosk-model-small-cn-0.22");
                if (!Files.isDirectory(modelPath)) {
                    startupError = "缺少中文语音模型：请阅读模组目录中的 README，下载并解压 Vosk small-cn-0.22";
                    SubtitleStore.setStatus(startupError);
                    return;
                }
                LibVosk.setLogLevel(org.vosk.LogLevel.WARNINGS);
                model = new Model(modelPath.toAbsolutePath().toString());
                SubtitleStore.setStatus("离线语音识别已就绪");
            } catch (Throwable e) {
                startupError = "语音识别初始化失败：" + e.getClass().getSimpleName();
                SubtitleStore.setStatus(startupError);
            }
        });
    }

    public static void accept(UUID speaker, short[] pcm) {
        if (model == null || speaker == null) return;
        WORKERS.execute(() -> process(speaker, pcm));
    }

    private static void process(UUID speaker, short[] pcm) {
        try {
            Recognizer recognizer = RECOGNIZERS.computeIfAbsent(speaker, id -> {
                try { return new Recognizer(model, SAMPLE_RATE); }
                catch (IOException e) { throw new RuntimeException(e); }
            });
            if (pcm.length == 0) {
                String result = recognizer.getFinalResult();
                publish(speaker, result, true);
                recognizer.reset();
                return;
            }
            ByteBuffer bytes = ByteBuffer.allocate(pcm.length * 2).order(ByteOrder.LITTLE_ENDIAN);
            for (short sample : pcm) bytes.putShort(sample);
            byte[] data = bytes.array();
            if (recognizer.acceptWaveForm(data, data.length)) publish(speaker, recognizer.getResult(), true);
            else publish(speaker, recognizer.getPartialResult(), false);
        } catch (Throwable e) {
            SubtitleStore.setStatus("识别异常：" + e.getClass().getSimpleName());
        }
    }

    private static void publish(UUID speaker, String json, boolean isFinal) {
        if (json == null || json.isBlank()) return;
        Matcher matcher = (isFinal ? TEXT : PARTIAL).matcher(json);
        if (matcher.find()) {
            String value = unescape(matcher.group(1)).trim();
            if (!value.isEmpty()) SubtitleStore.put(speaker, value, isFinal);
        }
    }

    private static String unescape(String s) {
        return s.replace("\\\\", "\\").replace("\\\"", "\"").replace("\\n", " ");
    }
}
