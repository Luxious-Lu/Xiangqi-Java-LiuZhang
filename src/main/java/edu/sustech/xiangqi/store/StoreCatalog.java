package edu.sustech.xiangqi.store;  // 声明包：积分商城数据层

import java.util.ArrayList;  // 列表实现，保存全部商品
import java.util.List;       // 列表接口

/**
 * 【新增】商品目录：集中定义商城里所有商品，以及新玩家初始赠送的那几件。
 *
 * <p>后续要加商品，只需要在 {@link #ITEMS} 里补一行，商城界面会自动显示。</p>
 */
public final class StoreCatalog {  // 商品目录（工具类）

    /** 初始头像ID：新玩家注册即赠送并默认装备。 */
    public static final String INIT_AVATAR = "avatar_default";  // 初始头像

    /** 初始配乐ID：新玩家注册即赠送并默认装备。 */
    public static final String INIT_BGM = "bgm_default";        // 初始配乐

    /** 初始音效ID：新玩家注册即赠送并默认装备。 */
    public static final String INIT_SFX = "sfx_default";        // 初始音效

    /** 初始棋盘背景ID：默认装备（免费）。 */
    public static final String INIT_BOARD = "board_classic";    // 初始棋盘背景

    /** 初始棋子皮肤ID：默认装备（免费）。 */
    public static final String INIT_PIECE = "piece_classic";    // 初始棋子皮肤

    /** 全部商品列表：新增商品直接往这里加。 */
    private static final List<StoreItem> ITEMS = new ArrayList<>();  // 商品总表

    static {  // 静态初始化块：登记所有商品
        // ---------------- 棋盘背景 ----------------
        ITEMS.add(new StoreItem(INIT_BOARD, StoreCategory.BOARD, "古典木纹", "Classic Wood", 0));   // 初始棋盘背景（免费）
        ITEMS.add(new StoreItem("board_bamboo", StoreCategory.BOARD, "青竹棋盘", "Bamboo Board", 300));  // 青竹主题
        ITEMS.add(new StoreItem("board_ink", StoreCategory.BOARD, "水墨棋盘", "Ink Board", 500));    // 水墨主题
        ITEMS.add(new StoreItem("board_sakura", StoreCategory.BOARD, "樱粉棋盘", "Sakura Board", 800));  // 樱粉主题

        // ---------------- 棋子皮肤 ----------------
        ITEMS.add(new StoreItem(INIT_PIECE, StoreCategory.PIECE, "经典棋子", "Classic Pieces", 0));  // 初始棋子皮肤（免费）
        ITEMS.add(new StoreItem("piece_jade", StoreCategory.PIECE, "青玉棋子", "Jade Pieces", 400));  // 青玉皮肤
        ITEMS.add(new StoreItem("piece_gold", StoreCategory.PIECE, "鎏金棋子", "Gold Pieces", 900));  // 鎏金皮肤

        // ---------------- 配乐 ----------------
        ITEMS.add(new StoreItem(INIT_BGM, StoreCategory.BGM, "静谧古意", "Serene", 0));              // 初始配乐（免费）
        ITEMS.add(new StoreItem("bgm_guqin", StoreCategory.BGM, "月下古琴", "Moonlit Guqin", 200));   // 古琴配乐
        ITEMS.add(new StoreItem("bgm_battle", StoreCategory.BGM, "沙场战意", "Battlefield", 600));    // 战意配乐

        // ---------------- 音效 ----------------
        ITEMS.add(new StoreItem(INIT_SFX, StoreCategory.SFX, "木质落子", "Wooden Click", 0));        // 初始音效（免费）
        ITEMS.add(new StoreItem("sfx_bell", StoreCategory.SFX, "清铃落子", "Bell Click", 150));       // 清铃音效

        // ---------------- 头像 ----------------
        ITEMS.add(new StoreItem(INIT_AVATAR, StoreCategory.AVATAR, "棋手", "Player", 0));            // 初始头像（免费）
        ITEMS.add(new StoreItem("avatar_cat", StoreCategory.AVATAR, "灵猫", "Cat", 100));            // 灵猫头像
        ITEMS.add(new StoreItem("avatar_panda", StoreCategory.AVATAR, "熊猫", "Panda", 200));        // 熊猫头像
        ITEMS.add(new StoreItem("avatar_tiger", StoreCategory.AVATAR, "猛虎", "Tiger", 400));        // 猛虎头像
        ITEMS.add(new StoreItem("avatar_dragon", StoreCategory.AVATAR, "苍龙", "Dragon", 800));      // 苍龙头像
    }

    private StoreCatalog() {  // 私有构造：工具类禁止实例化
    }

    /** 按分类取商品列表（保持登记顺序）。 */
    public static List<StoreItem> byCategory(StoreCategory category) {  // 公开静态方法：按分类筛选
        List<StoreItem> result = new ArrayList<>();                      // 结果列表
        for (StoreItem item : ITEMS) {                                   // 遍历全部商品
            if (item.category() == category) {                           // 分类匹配
                result.add(item);                                        // 加入结果
            }
        }
        return result;                                                   // 返回该分类商品
    }

    /** 按ID查商品；找不到返回 null。 */
    public static StoreItem byId(String id) {  // 公开静态方法：按ID查商品
        for (StoreItem item : ITEMS) {         // 遍历全部商品
            if (item.id().equals(id)) {        // ID 匹配
                return item;                   // 返回商品
            }
        }
        return null;                           // 没找到
    }

    /** 全部商品（只读用途，如统计）。 */
    public static List<StoreItem> all() {  // 公开静态方法：全部商品
        return List.copyOf(ITEMS);         // 返回不可变副本
    }
}
