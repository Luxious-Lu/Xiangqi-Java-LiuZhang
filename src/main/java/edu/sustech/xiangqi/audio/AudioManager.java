package edu.sustech.xiangqi.audio;  // 声明包：音频播放（音效与配乐）

/**
 * 【新增】音频管理器：统一管理配乐与音效的音量，并预留播放接口。
 *
 * <p>当前版本项目里没有附带音频资源文件，所以 {@link #playBgm(String)} 与
 * {@link #playSfx(String)} 只记录状态、不真正发声；后续把音频文件放到
 * {@code audio/} 目录后，在这两个方法里用 javax.sound.sampled 加载播放即可，
 * 界面层不需要任何改动。</p>
 */
public final class AudioManager {  // 音频管理器（工具类）

    /** 当前音量百分比：0~100。 */
    private static int volume = 70;  // 默认音量 70

    /** 当前配乐ID（对应商品目录里的 BGM 商品）。 */
    private static String currentBgmId = null;  // 当前播放的配乐

    private AudioManager() {  // 私有构造：工具类禁止实例化
    }

    /** 设置音量（0~100）。 */
    public static void setVolume(int value) {  // 公开静态方法：设置音量
        volume = Math.max(0, Math.min(100, value));  // 限制在 0~100
    }

    /** 读取当前音量。 */
    public static int getVolume() {  // 公开静态方法：读取音量
        return volume;              // 返回当前值
    }

    /** 读取当前配乐ID。 */
    public static String currentBgm() {  // 公开静态方法：当前配乐
        return currentBgmId;             // 返回配乐ID
    }

    /**
     * 切换背景配乐（预留实现）。
     *
     * @param bgmId 商品目录里的配乐ID，null 表示停止播放
     */
    public static void playBgm(String bgmId) {  // 公开静态方法：播放配乐
        currentBgmId = bgmId;                   // 记录当前配乐，供界面显示
        // TODO 后续完善：从 audio/<bgmId>.wav 加载音频流，按 volume 设置音量循环播放
    }

    /**
     * 播放一次音效（预留实现）。
     *
     * @param sfxId 商品目录里的音效ID
     */
    public static void playSfx(String sfxId) {  // 公开静态方法：播放音效
        // TODO 后续完善：从 audio/<sfxId>.wav 加载音频流，按 volume 设置音量单次播放
    }
}
