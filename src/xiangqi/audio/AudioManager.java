package xiangqi.audio;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.JavaSoundAudioDevice;
import javazoom.jl.player.Player;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * 音频管理器：选择配乐、在游戏期间循环播放、实时音量。
 * <p>配乐只在游戏窗口打开时开始播放（startBgm），关闭窗口后停止（stopBgm）；
 * 同一时刻打开多个游戏窗口时用引用计数保持音乐，直到最后一个窗口关闭。</p>
 */
public final class AudioManager {

    private static final Object LOCK = new Object();

    /** 新旧配乐 ID 到 MP3 资源的映射（旧 ID 用于兼容旧档案，正常会在读取时迁移）。 */
    private static final Map<String, String> BGM_FILES = Map.of(
            "bgm_sunshine", "/audio/sunshine.mp3",
            "bgm_aerosol", "/audio/aerosol_of_my_love.mp3",
            "bgm_werq", "/audio/werq.mp3",
            "bgm_default", "/audio/sunshine.mp3",
            "bgm_guqin", "/audio/aerosol_of_my_love.mp3",
            "bgm_battle", "/audio/werq.mp3");

    private static volatile int volume = 70;
    private static volatile String selectedBgmId = null;
    private static volatile String activeBgmId = null;
    private static volatile boolean playing = false;

    private static int gameSessions = 0;
    private static long generation = 0;
    private static Player activePlayer;
    private static InputStream activeStream;
    private static Thread playbackThread;

    private AudioManager() {
    }

    public static void setVolume(int value) {
        volume = Math.max(0, Math.min(100, value));
    }

    public static int getVolume() {
        return volume;
    }

    /** 当前选中的配乐 ID（不一定正在播放，游戏外不播放）。 */
    public static String currentBgm() {
        return selectedBgmId;
    }

    /** 当前真正在播放的配乐 ID；没在播放时返回 null。 */
    public static String playingBgm() {
        return activeBgmId;
    }

    public static boolean isPlaying() {
        return playing;
    }

    /**
     * 选择档案中的配乐。只记录选择，不在大厅里开播；
     * 如果此时已有游戏窗口打开，则立即切换曲目。
     */
    public static void setBgm(String bgmId) {
        synchronized (LOCK) {
            if (selectedBgmId == null ? bgmId == null : selectedBgmId.equals(bgmId)) {
                return;
            }
            selectedBgmId = bgmId;
            if (gameSessions > 0) {
                restartPlaybackLocked();
            }
        }
    }

    /** 兼容旧调用：语义与 {@link #setBgm(String)} 相同。 */
    public static void playBgm(String bgmId) {
        setBgm(bgmId);
    }

    /** 游戏窗口打开：开始或继续播放配乐。 */
    public static void startBgm() {
        synchronized (LOCK) {
            gameSessions++;
            if (gameSessions == 1) {
                restartPlaybackLocked();
            }
        }
    }

    /** 游戏窗口关闭：最后一个窗口关闭时停止配乐。 */
    public static void stopBgm() {
        synchronized (LOCK) {
            if (gameSessions > 0) {
                gameSessions--;
            }
            if (gameSessions == 0) {
                stopPlaybackLocked();
            }
        }
    }

    /** 返回登录页或退出登录时强制停止并清空当前选择。 */
    public static void stopAll() {
        synchronized (LOCK) {
            gameSessions = 0;
            selectedBgmId = null;
            stopPlaybackLocked();
        }
    }

    private static void restartPlaybackLocked() {
        stopPlaybackLocked();
        String id = selectedBgmId;
        if (id == null || !BGM_FILES.containsKey(id)) {
            return;
        }
        final long gen = generation;
        Thread thread = new Thread(() -> playLoop(id, BGM_FILES.get(id), gen), "xiangqi-bgm");
        thread.setDaemon(true);
        playbackThread = thread;
        thread.start();
    }

    private static void stopPlaybackLocked() {
        generation++;
        Player player = activePlayer;
        activePlayer = null;
        if (player != null) {
            try {
                player.close();
            } catch (Throwable ignored) {
                // 播放线程可能正好在收尾
            }
        }
        InputStream stream = activeStream;
        activeStream = null;
        closeQuietly(stream);
        Thread thread = playbackThread;
        playbackThread = null;
        if (thread != null) {
            thread.interrupt();
        }
        playing = false;
        activeBgmId = null;
    }

    private static void playLoop(String id, String resource, long gen) {
        while (true) {
            synchronized (LOCK) {
                if (gen != generation || gameSessions <= 0 || !id.equals(selectedBgmId)) {
                    return;
                }
            }
            InputStream in = openStream(resource);
            if (in == null) {
                return;
            }
            Player player;
            try {
                player = new Player(in, new VolumeAudioDevice());
            } catch (JavaLayerException | RuntimeException e) {
                closeQuietly(in);
                return;
            }
            synchronized (LOCK) {
                if (gen != generation || gameSessions <= 0 || !id.equals(selectedBgmId)) {
                    closeQuietly(in);
                    try {
                        player.close();
                    } catch (Throwable ignored) {
                    }
                    return;
                }
                activePlayer = player;
                activeStream = in;
                activeBgmId = id;
                playing = true;
            }
            boolean completed = false;
            try {
                player.play();
                completed = true;
            } catch (JavaLayerException | RuntimeException e) {
                completed = false;
            } finally {
                synchronized (LOCK) {
                    if (activePlayer == player) {
                        activePlayer = null;
                        activeStream = null;
                        activeBgmId = null;
                        playing = false;
                    }
                }
                closeQuietly(in);
            }
            if (!completed) {
                return;
            }
            synchronized (LOCK) {
                if (gen != generation || gameSessions <= 0 || !id.equals(selectedBgmId)) {
                    return;
                }
            }
            // 回到 while 顶部，从第一帧重新播放，形成循环
        }
    }

    private static InputStream openStream(String resource) {
        InputStream in = AudioManager.class.getResourceAsStream(resource);
        if (in != null) {
            return new BufferedInputStream(in);
        }
        File file = new File("resources/audio", resource.substring(resource.lastIndexOf('/') + 1));
        if (file.isFile()) {
            try {
                return new BufferedInputStream(new FileInputStream(file));
            } catch (IOException ignored) {
                // 资源缺失就不播放
            }
        }
        return null;
    }

    private static void closeQuietly(InputStream in) {
        if (in != null) {
            try {
                in.close();
            } catch (IOException ignored) {
            }
        }
    }

    /** 播放一次音效（暂未接入音效资源）。 */
    public static void playSfx(String sfxId) {
        // 暂无音效资源
    }

    /** 使用 JLayer 的 Java Sound 输出，并在写入前按当前音量缩放采样。 */
    private static final class VolumeAudioDevice extends JavaSoundAudioDevice {

        @Override
        protected void writeImpl(short[] samples, int offs, int len) throws JavaLayerException {
            int current = getVolume();
            if (current >= 100) {
                super.writeImpl(samples, offs, len);
                return;
            }
            short[] output = new short[len];
            if (current > 0) {
                float factor = current / 100f;
                for (int i = 0; i < len; i++) {
                    output[i] = (short) Math.round(samples[offs + i] * factor);
                }
            }
            super.writeImpl(output, 0, len);
        }
    }
}
