package edu.sustech.xiangqi.profile;  // 声明包：用户档案（积分、荣誉、装扮、偏好设置）

import edu.sustech.xiangqi.audio.AudioManager;   // 导入音频管理器，应用音量设置
import edu.sustech.xiangqi.store.StoreCatalog;   // 导入商品目录，读取初始赠送商品
import edu.sustech.xiangqi.store.StoreItem;      // 导入商品模型，用于兑换与装备
import edu.sustech.xiangqi.view.BrightnessManager;  // 导入亮度管理器，应用亮度设置

import java.io.File;                // 文件类，判断档案文件是否存在
import java.io.FileInputStream;     // 文件输入流，读取 properties
import java.io.FileOutputStream;    // 文件输出流，写出 properties
import java.io.IOException;         // IO异常
import java.util.LinkedHashSet;     // 有序集合，解析已拥有商品列表
import java.util.Properties;        // 属性表，档案的存储格式
import java.util.Set;               // 集合接口

/**
 * 【新增】用户档案管理器：负责档案的读取、保存、初始赠送、兑换与装备。
 *
 * <p>存储方式：每个用户在程序目录下有一个 {@code profile_<用户名>.properties} 文件，
 * 用 Java 自带 Properties 保存，读写简单且不怕字段增删。</p>
 */
public final class ProfileManager {  // 档案管理器（工具类）

    /** 新玩家的初始积分：足够体验几次兑换，后续可由对局奖励补充。 */
    public static final int INIT_POINTS = 1000;  // 初始积分常量

    private ProfileManager() {  // 私有构造：工具类禁止实例化
    }

    /** 档案文件名：profile_用户名.properties。 */
    public static File fileOf(String username) {  // 公开静态方法：定位档案文件
        return new File("profile_" + username + ".properties");  // 按用户名生成文件名
    }

    /**
     * 读取档案；不存在则创建默认档案（含初始赠送）并立即保存。
     */
    public static UserProfile loadOrCreate(String username) {  // 公开静态方法：读档或建档
        UserProfile existing = load(username);                 // 先尝试读取已有档案
        if (existing != null) {                                // 档案存在
            return existing;                                   // 直接返回
        }
        UserProfile created = createDefault(username);          // 创建默认档案（含初始赠送）
        save(created);                                          // 立即落盘
        return created;                                         // 返回新档案
    }

    /** 读取档案；文件不存在或读取失败返回 null。 */
    public static UserProfile load(String username) {  // 公开静态方法：读取档案
        File file = fileOf(username);                  // 定位档案文件
        if (!file.exists()) {                          // 文件不存在
            return null;                               // 说明还没建档
        }
        Properties props = new Properties();           // 创建属性表
        try (FileInputStream in = new FileInputStream(file)) {  // 打开文件输入流
            props.load(in);                            // 载入全部键值
        } catch (IOException e) {                      // 读取失败
            return null;                               // 当作没有档案，由调用方重建
        }
        Set<String> owned = new LinkedHashSet<>();     // 已拥有商品集合
        String ownedText = props.getProperty("owned", "");  // 读取已拥有商品串
        for (String id : ownedText.split(",")) {       // 按逗号切分
            String trimmed = id.trim();                // 去掉空白
            if (!trimmed.isEmpty()) {                  // 跳过空项
                owned.add(trimmed);                    // 加入集合
            }
        }
        return new UserProfile(                        // 组装档案对象
                username,                              // 用户名
                props.getProperty("userId", defaultUserId(username)),  // 显示ID（旧档案缺失则现算）
                props.getProperty("avatar", StoreCatalog.INIT_AVATAR),  // 头像
                parseInt(props.getProperty("points"), INIT_POINTS),     // 积分
                owned,                                 // 已拥有商品
                props.getProperty("board", StoreCatalog.INIT_BOARD),    // 棋盘背景
                props.getProperty("piece", StoreCatalog.INIT_PIECE),    // 棋子皮肤
                props.getProperty("bgm", StoreCatalog.INIT_BGM),        // 配乐
                props.getProperty("sfx", StoreCatalog.INIT_SFX),        // 音效
                parseInt(props.getProperty("brightness"), 100),         // 亮度
                parseInt(props.getProperty("volume"), 70));             // 音量
    }

    /** 创建新玩家默认档案：初始积分 + 初始音效/头像/配乐/棋盘/皮肤赠送。 */
    public static UserProfile createDefault(String username) {  // 公开静态方法：创建默认档案
        Set<String> owned = new LinkedHashSet<>();              // 已拥有集合
        owned.add(StoreCatalog.INIT_AVATAR);                    // 赠送初始头像
        owned.add(StoreCatalog.INIT_BGM);                       // 赠送初始配乐
        owned.add(StoreCatalog.INIT_SFX);                       // 赠送初始音效
        owned.add(StoreCatalog.INIT_BOARD);                     // 赠送初始棋盘背景
        owned.add(StoreCatalog.INIT_PIECE);                     // 赠送初始棋子皮肤
        return new UserProfile(username, defaultUserId(username),  // 用户名与显示ID
                StoreCatalog.INIT_AVATAR, INIT_POINTS, owned,      // 默认头像、初始积分、已拥有集合
                StoreCatalog.INIT_BOARD, StoreCatalog.INIT_PIECE,  // 默认棋盘背景与棋子皮肤
                StoreCatalog.INIT_BGM, StoreCatalog.INIT_SFX,      // 默认配乐与音效
                100, 70);                                          // 默认亮度100、音量70
    }

    /** 游客档案：内存对象，不落盘，保证游客也能浏览大厅与商城。 */
    public static UserProfile guestProfile() {  // 公开静态方法：游客临时档案
        UserProfile guest = createDefault("guest");  // 用默认模板创建
        return guest;                                // 返回（调用方不应保存）
    }

    /** 保存档案到磁盘。 */
    public static void save(UserProfile profile) {  // 公开静态方法：保存档案
        Properties props = new Properties();        // 创建属性表
        props.setProperty("userId", profile.userId());          // 显示ID
        props.setProperty("avatar", profile.avatarId());        // 头像
        props.setProperty("points", String.valueOf(profile.points()));  // 积分
        props.setProperty("owned", String.join(",", profile.owned()));  // 已拥有商品
        props.setProperty("board", profile.boardId());          // 棋盘背景
        props.setProperty("piece", profile.pieceId());          // 棋子皮肤
        props.setProperty("bgm", profile.bgmId());              // 配乐
        props.setProperty("sfx", profile.sfxId());              // 音效
        props.setProperty("brightness", String.valueOf(profile.brightness()));  // 亮度
        props.setProperty("volume", String.valueOf(profile.volume()));          // 音量
        try (FileOutputStream out = new FileOutputStream(fileOf(profile.username()))) {  // 覆盖写出
            props.store(out, "XiangQi user profile");           // 保存并写注释
        } catch (IOException e) {                               // 写入失败
            // 保存失败不影响当前会话使用，静默忽略
        }
    }

    /**
     * 兑换商品：积分足够且未拥有时扣分并加入已拥有集合。
     *
     * @return 兑换成功返回 true
     */
    public static boolean buy(UserProfile profile, StoreItem item) {  // 公开静态方法：兑换商品
        if (profile.owns(item.id())) {                                // 已经拥有
            return false;                                             // 不重复扣分
        }
        if (profile.points() < item.price()) {                        // 积分不足
            return false;                                             // 兑换失败
        }
        profile.addPoints(-item.price());                             // 扣除积分
        profile.addOwned(item.id());                                  // 记入已拥有
        if (!"guest".equals(profile.username())) {                    // 游客不落盘
            save(profile);                                            // 保存档案
        }
        return true;                                                  // 兑换成功
    }

    /** 装备商品：切换对应栏目的当前装备并保存（游客只在内存生效）。 */
    public static void equip(UserProfile profile, StoreItem item) {  // 公开静态方法：装备商品
        switch (item.category()) {                                    // 按商品分类分别处理
            case BOARD -> profile.setBoardId(item.id());              // 棋盘背景
            case PIECE -> profile.setPieceId(item.id());              // 棋子皮肤
            case BGM -> profile.setBgmId(item.id());                  // 配乐
            case SFX -> profile.setSfxId(item.id());                  // 音效
            case AVATAR -> profile.setAvatarId(item.id());            // 头像
        }
        applySettings(profile);                                       // 立即应用相关设置（音频等）
        if (!"guest".equals(profile.username())) {                    // 游客不落盘
            save(profile);                                            // 保存档案
        }
    }

    /** 把档案里的亮度、音量应用到运行时（登录后或修改设置时调用）。 */
    public static void applySettings(UserProfile profile) {  // 公开静态方法：应用个性化设置
        BrightnessManager.setBrightness(profile.brightness());  // 应用页面亮度
        AudioManager.setVolume(profile.volume());               // 应用音效音量
        AudioManager.playBgm(profile.bgmId());                  // 播放当前配乐（无资源时静默）
    }

    /** 内部工具：按用户名生成稳定的显示ID。 */
    private static String defaultUserId(String username) {  // 私有静态方法：生成显示ID
        int hash = Math.abs(username.hashCode()) % 10000;   // 用户名哈希取后四位
        return String.format("U%04d", hash);                // 格式化成 U0421 这样的ID
    }

    /** 内部工具：解析整数，失败时用默认值。 */
    private static int parseInt(String text, int fallback) {  // 私有静态方法：安全转整数
        try {
            return Integer.parseInt(text == null ? "" : text.trim());  // 尝试解析
        } catch (NumberFormatException e) {                        // 解析失败
            return fallback;                                       // 使用默认值
        }
    }
}
