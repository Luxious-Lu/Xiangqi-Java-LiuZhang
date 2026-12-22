package xiangqi.profile;

import xiangqi.audio.AudioManager;
import xiangqi.skin.Skin;
import xiangqi.store.StoreCatalog;
import xiangqi.store.StoreCategory;
import xiangqi.store.StoreItem;
import xiangqi.view.BrightnessManager;
import xiangqi.view.PosterStyle;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * 用户档案管理器：创建/读取/保存档案，处理商城兑换与装备。
 * <p>游客档案只在内存中修改，不落盘；非游客写入 profile_用户名.properties。</p>
 */
public final class ProfileManager {

    /** 新用户初始积分：沿用 untitled8。 */
    public static final int INIT_POINTS = 1000;

    /** 旧版头像 ID → 新版奶家头像 ID，老档案读取时自动迁移。 */
    private static final Map<String, String> LEGACY_AVATAR_IDS = Map.of(
            "avatar_cat", "avatar_nailong",
            "avatar_panda", "avatar_naiwa",
            "avatar_tiger", "avatar_naidan",
            "avatar_dragon", "avatar_naiyu");

    /** 旧版配乐 ID → 新版配乐 ID。 */
    private static final Map<String, String> LEGACY_BGM_IDS = Map.of(
            "bgm_default", "bgm_sunshine",
            "bgm_guqin", "bgm_aerosol",
            "bgm_battle", "bgm_werq");

    private ProfileManager() {
    }

    /** 档案文件名：profile_用户名.properties。 */
    public static File fileOf(String username) {
        return new File("profile_" + username + ".properties");
    }

    /** 读取档案；不存在则创建默认档案并保存。 */
    public static UserProfile loadOrCreate(String username) {
        UserProfile existing = load(username);
        if (existing != null) {
            return existing;
        }
        UserProfile created = createDefault(username);
        if (!"guest".equals(username)) {
            save(created);
        }
        return created;
    }

    /** 读取档案；文件不存在或读取失败返回 null。 */
    public static UserProfile load(String username) {
        File file = fileOf(username);
        if (!file.exists()) {
            return null;
        }
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(file)) {
            props.load(in);
        } catch (IOException e) {
            return null;
        }

        Set<String> owned = new LinkedHashSet<>();
        String ownedText = props.getProperty("owned", "");
        for (String id : ownedText.split(",")) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty()) {
                owned.add(migrateLegacyId(trimmed));
            }
        }
        // 这三件是基础物品，旧档案缺字段时也自动补上
        owned.add(StoreCatalog.INIT_SKIN);
        owned.add(StoreCatalog.INIT_AVATAR);
        owned.add(StoreCatalog.INIT_BGM);

        String avatarId = migrateLegacyId(props.getProperty("avatar", StoreCatalog.INIT_AVATAR));
        if (!validOwned(owned, avatarId, StoreCategory.AVATAR)) {
            avatarId = StoreCatalog.INIT_AVATAR;
        }
        String bgmId = migrateLegacyId(props.getProperty("bgm", StoreCatalog.INIT_BGM));
        if (!validOwned(owned, bgmId, StoreCategory.BGM)) {
            bgmId = StoreCatalog.INIT_BGM;
        }
        String skinId = props.getProperty("skin", StoreCatalog.INIT_SKIN);
        if (!validOwned(owned, skinId, StoreCategory.SKIN)) {
            skinId = StoreCatalog.INIT_SKIN;
        }

        return new UserProfile(
                username,
                props.getProperty("userId", defaultUserId(username)),
                avatarId,
                parseInt(props.getProperty("points"), INIT_POINTS),
                owned,
                skinId,
                bgmId,
                parseInt(props.getProperty("brightness"), 100),
                parseInt(props.getProperty("volume"), 70));
    }

    /** 创建新玩家默认档案。 */
    public static UserProfile createDefault(String username) {
        Set<String> owned = new LinkedHashSet<>();
        owned.add(StoreCatalog.INIT_SKIN);
        owned.add(StoreCatalog.INIT_AVATAR);
        owned.add(StoreCatalog.INIT_BGM);
        return new UserProfile(username, defaultUserId(username), StoreCatalog.INIT_AVATAR,
                INIT_POINTS, owned, StoreCatalog.INIT_SKIN, StoreCatalog.INIT_BGM, 100, 70);
    }

    /** 游客临时档案：不落盘。 */
    public static UserProfile guestProfile() {
        return createDefault("guest");
    }

    /** 保存档案；游客不写文件。 */
    public static void save(UserProfile profile) {
        if ("guest".equals(profile.username())) {
            return;
        }
        Properties props = new Properties();
        props.setProperty("userId", profile.userId());
        props.setProperty("avatar", profile.avatarId());
        props.setProperty("points", String.valueOf(profile.points()));
        props.setProperty("owned", String.join(",", profile.owned()));
        props.setProperty("skin", profile.skinId());
        props.setProperty("bgm", profile.bgmId());
        props.setProperty("brightness", String.valueOf(profile.brightness()));
        props.setProperty("volume", String.valueOf(profile.volume()));
        try (FileOutputStream out = new FileOutputStream(fileOf(profile.username()))) {
            props.store(out, "XiangQi user profile");
        } catch (IOException e) {
            // 保存失败不影响本次会话使用
        }
    }

    /** 兑换商品：扣分并加入已拥有集合，返回是否成功。 */
    public static boolean buy(UserProfile profile, StoreItem item) {
        if (profile.owns(item.id())) {
            return false;
        }
        if (profile.points() < item.price()) {
            return false;
        }
        profile.addPoints(-item.price());
        profile.addOwned(item.id());
        save(profile);
        return true;
    }

    /** 装备一件已拥有的商品；皮肤会立即应用到所有窗口。 */
    public static void equip(UserProfile profile, StoreItem item) {
        if (!profile.owns(item.id())) {
            return;
        }
        switch (item.category()) {
            case SKIN -> profile.setSkinId(item.id());
            case BGM -> profile.setBgmId(item.id());
            case AVATAR -> profile.setAvatarId(item.id());
        }
        applySettings(profile);
        save(profile);
    }

    /** 应用档案的皮肤、亮度、音量和配乐；未知或未拥有的皮肤/配乐回退默认。 */
    public static void applySettings(UserProfile profile) {
        String skinId = profile.skinId();
        if (!profile.owns(skinId) || !validOwned(profile.owned(), skinId, StoreCategory.SKIN)) {
            skinId = StoreCatalog.INIT_SKIN;
            profile.setSkinId(skinId);
        }
        PosterStyle.applySkin(Skin.fromId(skinId).id());
        BrightnessManager.setBrightness(profile.brightness());
        AudioManager.setVolume(profile.volume());
        String bgmId = profile.bgmId();
        if (!profile.owns(bgmId) || !validOwned(profile.owned(), bgmId, StoreCategory.BGM)) {
            bgmId = StoreCatalog.INIT_BGM;
            profile.setBgmId(bgmId);
        }
        AudioManager.setBgm(bgmId);
    }

    private static boolean validOwned(Set<String> owned, String id, StoreCategory category) {
        StoreItem item = StoreCatalog.byId(id);
        return item != null && item.category() == category && owned.contains(id);
    }

    private static String migrateLegacyId(String id) {
        String avatar = LEGACY_AVATAR_IDS.get(id);
        if (avatar != null) {
            return avatar;
        }
        return LEGACY_BGM_IDS.getOrDefault(id, id);
    }

    /** 按用户名生成稳定的显示 ID。 */
    private static String defaultUserId(String username) {
        int hash = Math.abs(username.hashCode()) % 10000;
        return String.format("U%04d", hash);
    }

    private static int parseInt(String text, int fallback) {
        try {
            return Integer.parseInt(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
