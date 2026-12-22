package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import java.awt.Color;  // 颜色类

/**
 * 【新增】棋盘与棋子的视觉皮肤定义。
 *
 * <p>商城兑换的“棋盘背景”“棋子皮肤”最终都落到这里的配色上：
 * {@link BoardPanel} 每次绘制时从当前皮肤取色，所以换皮肤只需要
 * 调一次 {@code BoardPanel.applySkin(...)}，不用改绘制逻辑。</p>
 */
public final class VisualTheme {  // 视觉皮肤工具类

    private VisualTheme() {  // 私有构造：工具类禁止实例化
    }

    /**
     * 棋盘皮肤：线条色 + 木纹深浅两色。
     */
    public record BoardSkin(String id, Color line, Color woodLight, Color woodDark) {  // 棋盘配色
    }

    /**
     * 棋子皮肤：棋子面渐变三色 + 外圈色。
     */
    public record PieceSkin(String id, Color faceLight, Color faceMid, Color faceDark, Color border) {  // 棋子配色
    }

    /** 按商品ID取棋盘皮肤；未知ID回退到经典木纹。 */
    public static BoardSkin board(String id) {  // 公开静态方法：取棋盘皮肤
        String key = id == null ? "" : id;      // 空值保护
        return switch (key) {                   // 按ID匹配
            case "board_bamboo" -> new BoardSkin(key,                              // 青竹棋盘
                    new Color(46, 92, 62), new Color(226, 240, 216), new Color(186, 214, 178));  // 深绿线条 + 淡竹绿木纹
            case "board_ink" -> new BoardSkin(key,                                 // 水墨棋盘
                    new Color(40, 40, 44), new Color(242, 242, 238), new Color(206, 208, 204));  // 墨黑线条 + 宣纸灰白
            case "board_sakura" -> new BoardSkin(key,                              // 樱粉棋盘
                    new Color(150, 84, 96), new Color(252, 236, 238), new Color(240, 206, 212));  // 樱红线条 + 淡粉木纹
            default -> new BoardSkin("board_classic",                              // 经典木纹（默认）
                    new Color(122, 84, 50), new Color(247, 232, 201), new Color(233, 206, 161));  // 原版木色三件套
        };
    }

    /** 按商品ID取棋子皮肤；未知ID回退到经典象牙棋子。 */
    public static PieceSkin piece(String id) {  // 公开静态方法：取棋子皮肤
        String key = id == null ? "" : id;      // 空值保护
        return switch (key) {                   // 按ID匹配
            case "piece_jade" -> new PieceSkin(key,                                         // 青玉棋子
                    new Color(238, 252, 244), new Color(206, 238, 220), new Color(160, 208, 186),  // 玉白渐变
                    new Color(74, 130, 106));                                                // 墨绿外圈
            case "piece_gold" -> new PieceSkin(key,                                         // 鎏金棋子
                    new Color(255, 250, 224), new Color(246, 226, 168), new Color(226, 190, 110),  // 金色渐变
                    new Color(150, 108, 34));                                                // 深金外圈
            default -> new PieceSkin("piece_classic",                                        // 经典象牙棋子（默认）
                    new Color(255, 252, 242), new Color(244, 228, 197), new Color(219, 191, 148),  // 象牙渐变
                    new Color(120, 84, 50));                                                 // 木棕外圈
        };
    }
}
