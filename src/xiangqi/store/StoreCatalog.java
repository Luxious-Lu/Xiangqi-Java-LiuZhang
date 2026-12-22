package xiangqi.store;

import xiangqi.skin.Skin;

import java.util.ArrayList;
import java.util.List;

/**
 * 商城商品目录。
 * <p>皮肤分类只有三件：基础极简（免费默认）、手帐拼贴、红白复古。
 * 配乐换成 Kevin MacLeod 的 Sunshine / Aerosol of my Love / Werq；
 * 头像为棋手、奶龙、奶蛙、奶蛋、奶鱼。棋盘、棋子、音效不再登记。</p>
 */
public final class StoreCatalog {

    public static final String INIT_SKIN = Skin.MINIMAL.id();
    public static final String INIT_AVATAR = "avatar_default";
    public static final String INIT_BGM = "bgm_sunshine";

    private static final List<StoreItem> ITEMS = new ArrayList<>();

    static {
        // ---------------- 皮肤：三套整体风格 ----------------
        ITEMS.add(new StoreItem(Skin.MINIMAL.id(), StoreCategory.SKIN,
                Skin.MINIMAL.nameZh(), Skin.MINIMAL.nameEn(), 0));
        ITEMS.add(new StoreItem(Skin.JOURNAL.id(), StoreCategory.SKIN,
                Skin.JOURNAL.nameZh(), Skin.JOURNAL.nameEn(), 300));
        ITEMS.add(new StoreItem(Skin.VINTAGE.id(), StoreCategory.SKIN,
                Skin.VINTAGE.nameZh(), Skin.VINTAGE.nameEn(), 500));

        // ---------------- 配乐 ----------------
        // Kevin MacLeod / incompetech.com，CC BY 4.0；文件在 resources/audio/。
        ITEMS.add(new StoreItem(INIT_BGM, StoreCategory.BGM, "Sunshine", "Sunshine", 0));
        ITEMS.add(new StoreItem("bgm_aerosol", StoreCategory.BGM,
                "Aerosol of my Love", "Aerosol of my Love", 200));
        ITEMS.add(new StoreItem("bgm_werq", StoreCategory.BGM, "Werq", "Werq", 600));

        // ---------------- 头像 ----------------
        // 图片资源在 resources/avatars/ 下，来源见同目录 CREDITS.md。
        ITEMS.add(new StoreItem(INIT_AVATAR, StoreCategory.AVATAR, "棋手", "Player", 0));
        ITEMS.add(new StoreItem("avatar_nailong", StoreCategory.AVATAR, "奶龙", "Nailong", 100));
        ITEMS.add(new StoreItem("avatar_naiwa", StoreCategory.AVATAR, "奶蛙", "Naiwa", 200));
        ITEMS.add(new StoreItem("avatar_naidan", StoreCategory.AVATAR, "奶蛋", "Naidan", 400));
        ITEMS.add(new StoreItem("avatar_naiyu", StoreCategory.AVATAR, "奶鱼", "Naiyu", 800));
    }

    private StoreCatalog() {
    }

    /** 按分类取商品列表（保持登记顺序）。 */
    public static List<StoreItem> byCategory(StoreCategory category) {
        List<StoreItem> result = new ArrayList<>();
        for (StoreItem item : ITEMS) {
            if (item.category() == category) {
                result.add(item);
            }
        }
        return result;
    }

    /** 按 ID 查商品；找不到返回 null。 */
    public static StoreItem byId(String id) {
        for (StoreItem item : ITEMS) {
            if (item.id().equals(id)) {
                return item;
            }
        }
        return null;
    }

    /** 全部商品（只读副本）。 */
    public static List<StoreItem> all() {
        return List.copyOf(ITEMS);
    }
}
