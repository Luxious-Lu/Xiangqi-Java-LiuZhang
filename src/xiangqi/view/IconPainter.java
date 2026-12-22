package xiangqi.view;  // 声明包：视图层，负责界面显示

import javax.imageio.ImageIO;
import java.awt.BasicStroke;   // 基础画笔，设置线条粗细
import java.awt.Color;         // 颜色类
import java.awt.Graphics2D;    // 增强绘图对象
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;  // 圆形几何图形
import java.awt.geom.Path2D;     // 路径，用于画多边形（屋顶、角）
import java.awt.geom.RoundRectangle2D;  // 圆角矩形
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * 图标绘制工具：底部导航和模式图标仍用代码手绘；头像优先读取
 * {@code resources/avatars/} 下的角色图片，图片缺失时再退回手绘头像。
 */
public final class IconPainter {  // 图标绘制工具类

    private static final Map<String, String> AVATAR_FILES = Map.of(
            "avatar_default", "avatar_player.png",
            "avatar_nailong", "avatar_nailong.png",
            "avatar_naiwa", "avatar_naiwa.png",
            "avatar_naidan", "avatar_naidan.png",
            "avatar_naiyu", "avatar_naiyu.png",
            "avatar_cat", "avatar_nailong.png",
            "avatar_panda", "avatar_naiwa.png",
            "avatar_tiger", "avatar_naidan.png",
            "avatar_dragon", "avatar_naiyu.png");
    private static final Map<String, BufferedImage> AVATAR_IMAGES = new HashMap<>();

    private IconPainter() {  // 私有构造：工具类禁止实例化
    }

    /** 画“小房子”图标（首页）。 */
    public static void home(Graphics2D g, int x, int y, int size, Color color) {  // 公开静态方法：首页图标
        Graphics2D g2 = (Graphics2D) g.create();                 // 复制绘图对象，避免污染外部状态
        g2.setColor(color);                                      // 设置图标颜色
        g2.setStroke(new BasicStroke(Math.max(1.6f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));  // 线宽随尺寸缩放
        Path2D roof = new Path2D.Double();                        // 屋顶三角形路径
        roof.moveTo(x + size * 0.10, y + size * 0.48);            // 左下角
        roof.lineTo(x + size * 0.50, y + size * 0.14);            // 屋顶尖
        roof.lineTo(x + size * 0.90, y + size * 0.48);            // 右下角
        g2.draw(roof);                                            // 画屋顶
        g2.draw(new RoundRectangle2D.Double(x + size * 0.22, y + size * 0.46, size * 0.56, size * 0.40, size * 0.10, size * 0.10));  // 画房身
        g2.draw(new RoundRectangle2D.Double(x + size * 0.42, y + size * 0.62, size * 0.16, size * 0.24, size * 0.04, size * 0.04));  // 画门
        g2.dispose();                                             // 释放绘图副本
    }

    /** 画“购物袋”图标（积分商城）。 */
    public static void bag(Graphics2D g, int x, int y, int size, Color color) {  // 公开静态方法：商城图标
        Graphics2D g2 = (Graphics2D) g.create();                 // 复制绘图对象
        g2.setColor(color);                                      // 设置颜色
        g2.setStroke(new BasicStroke(Math.max(1.6f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));  // 线宽
        g2.draw(new RoundRectangle2D.Double(x + size * 0.16, y + size * 0.34, size * 0.68, size * 0.52, size * 0.12, size * 0.12));  // 袋身
        g2.draw(new java.awt.geom.Arc2D.Double(x + size * 0.32, y + size * 0.14, size * 0.36, size * 0.40,  // 提手圆弧
                0, 180, java.awt.geom.Arc2D.OPEN));              // 上半圆（开口向下）
        g2.dispose();                                            // 释放绘图副本
    }

    /** 画“齿轮”图标（设置）。 */
    public static void gear(Graphics2D g, int x, int y, int size, Color color) {  // 公开静态方法：设置图标
        Graphics2D g2 = (Graphics2D) g.create();                 // 复制绘图对象
        g2.setColor(color);                                      // 设置颜色
        g2.setStroke(new BasicStroke(Math.max(1.6f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));  // 线宽
        double cx = x + size / 2.0;                              // 圆心X
        double cy = y + size / 2.0;                              // 圆心Y
        double outer = size * 0.34;                              // 齿轮外半径
        double inner = size * 0.20;                              // 齿轮内圈半径
        g2.draw(new Ellipse2D.Double(cx - inner, cy - inner, inner * 2, inner * 2));  // 中心圆
        for (int i = 0; i < 8; i++) {                            // 画8个齿
            double angle = Math.PI * 2 * i / 8;                  // 每个齿的角度
            double x1 = cx + Math.cos(angle) * inner;            // 齿起点X
            double y1 = cy + Math.sin(angle) * inner;            // 齿起点Y
            double x2 = cx + Math.cos(angle) * outer;            // 齿终点X
            double y2 = cy + Math.sin(angle) * outer;            // 齿终点Y
            g2.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));  // 画一根齿
        }
        g2.dispose();                                            // 释放绘图副本
    }

    /** 画“电脑/人机”模式图标：显示器 + 支架。 */
    public static void computer(Graphics2D g, int x, int y, int size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(1.6f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new RoundRectangle2D.Double(x + size * 0.12, y + size * 0.16,
                size * 0.76, size * 0.50, size * 0.12, size * 0.12));
        g2.draw(new java.awt.geom.Line2D.Double(x + size * 0.50, y + size * 0.66,
                x + size * 0.50, y + size * 0.82));
        g2.draw(new java.awt.geom.Line2D.Double(x + size * 0.32, y + size * 0.82,
                x + size * 0.68, y + size * 0.82));
        g2.fillOval((int) (x + size * 0.32), (int) (y + size * 0.32), (int) (size * 0.08), (int) (size * 0.08));
        g2.fillOval((int) (x + size * 0.60), (int) (y + size * 0.32), (int) (size * 0.08), (int) (size * 0.08));
        g2.dispose();
    }

    /** 画“双人/朋友”模式图标：两个头和肩。 */
    public static void friends(Graphics2D g, int x, int y, int size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(1.6f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Ellipse2D.Double(x + size * 0.14, y + size * 0.18, size * 0.28, size * 0.28));
        g2.draw(new Ellipse2D.Double(x + size * 0.58, y + size * 0.18, size * 0.28, size * 0.28));
        g2.draw(new java.awt.geom.Arc2D.Double(x + size * 0.06, y + size * 0.46,
                size * 0.44, size * 0.42, 0, 180, java.awt.geom.Arc2D.OPEN));
        g2.draw(new java.awt.geom.Arc2D.Double(x + size * 0.50, y + size * 0.46,
                size * 0.44, size * 0.42, 0, 180, java.awt.geom.Arc2D.OPEN));
        g2.dispose();
    }

    /** 画“自由打谱/学习”模式图标：一本打开的书。 */
    public static void book(Graphics2D g, int x, int y, int size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setColor(color);
        g2.setStroke(new BasicStroke(Math.max(1.6f, size / 14f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D left = new Path2D.Double();
        left.moveTo(x + size * 0.50, y + size * 0.28);
        left.curveTo(x + size * 0.38, y + size * 0.20, x + size * 0.20, y + size * 0.22,
                x + size * 0.12, y + size * 0.30);
        left.lineTo(x + size * 0.12, y + size * 0.78);
        left.curveTo(x + size * 0.22, y + size * 0.70, x + size * 0.38, y + size * 0.70,
                x + size * 0.50, y + size * 0.78);
        left.closePath();
        g2.draw(left);
        Path2D right = new Path2D.Double();
        right.moveTo(x + size * 0.50, y + size * 0.28);
        right.curveTo(x + size * 0.62, y + size * 0.20, x + size * 0.80, y + size * 0.22,
                x + size * 0.88, y + size * 0.30);
        right.lineTo(x + size * 0.88, y + size * 0.78);
        right.curveTo(x + size * 0.78, y + size * 0.70, x + size * 0.62, y + size * 0.70,
                x + size * 0.50, y + size * 0.78);
        right.closePath();
        g2.draw(right);
        g2.draw(new java.awt.geom.Line2D.Double(x + size * 0.50, y + size * 0.28,
                x + size * 0.50, y + size * 0.78));
        g2.dispose();
    }

    /**
     * 画头像：圆形底色 + 不同头像ID对应不同装饰（猫耳、熊猫耳、虎纹、龙角）。
     */
    public static void avatar(Graphics2D g, int x, int y, int size, String avatarId) {  // 公开静态方法：头像图标
        Graphics2D g2 = (Graphics2D) g.create();                 // 复制绘图对象
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // 抗锯齿
        BufferedImage image = avatarImage(avatarId);
        if (image != null) {
            drawImageAvatar(g2, x, y, size, image);
            g2.dispose();
            return;
        }
        Color base = baseColor(avatarId);                        // 根据头像ID取底色
        double r = size * 0.46;                                  // 圆半径
        double cx = x + size / 2.0;                              // 圆心X
        double cy = y + size / 2.0;                              // 圆心Y
        g2.setColor(base);                                       // 底色
        g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));  // 画脸
        g2.setColor(new Color(255, 255, 255, 190));              // 白色半透明装饰色
        String id = avatarId == null ? "" : avatarId;            // 空值保护
        if (id.contains("cat")) {                                // 灵猫：两只三角耳
            g2.setColor(base.darker());                          // 耳朵用深一号的颜色
            g2.fill(triangle(cx - r * 0.62, cy - r * 0.72, r * 0.44, size * 0.18));  // 左耳
            g2.fill(triangle(cx + r * 0.62, cy - r * 0.72, r * 0.44, size * 0.18));  // 右耳
        } else if (id.contains("panda")) {                       // 熊猫：黑色圆耳
            g2.setColor(new Color(40, 40, 40));                  // 黑色
            g2.fill(new Ellipse2D.Double(cx - r * 0.95, cy - r * 0.95, r * 0.62, r * 0.62));  // 左耳
            g2.fill(new Ellipse2D.Double(cx + r * 0.33, cy - r * 0.95, r * 0.62, r * 0.62));  // 右耳
        } else if (id.contains("tiger")) {                       // 猛虎：深色虎纹
            g2.setColor(new Color(70, 45, 20, 200));             // 深棕纹
            g2.setStroke(new BasicStroke(Math.max(1.2f, size / 18f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));  // 线宽
            g2.draw(new java.awt.geom.Line2D.Double(cx - r * 0.5, cy - r * 0.15, cx - r * 0.1, cy - r * 0.35));  // 左纹
            g2.draw(new java.awt.geom.Line2D.Double(cx + r * 0.1, cy - r * 0.35, cx + r * 0.5, cy - r * 0.15));  // 右纹
        } else if (id.contains("dragon")) {                      // 苍龙：两只尖角
            g2.setColor(new Color(240, 230, 200));               // 象牙色角
            g2.fill(triangle(cx - r * 0.55, cy - r * 0.85, r * 0.30, size * 0.26));  // 左角
            g2.fill(triangle(cx + r * 0.55, cy - r * 0.85, r * 0.30, size * 0.26));  // 右角
        } else {                                                 // 默认棋手：画成棋子的双圈
            g2.setColor(new Color(255, 250, 240, 220));          // 米白
            g2.setStroke(new BasicStroke(Math.max(1.2f, size / 20f)));  // 线宽
            g2.draw(new Ellipse2D.Double(cx - r * 0.62, cy - r * 0.62, r * 1.24, r * 1.24));  // 内圈
            g2.draw(new java.awt.geom.Line2D.Double(cx - r * 0.32, cy, cx + r * 0.32, cy));   // 横线
            g2.draw(new java.awt.geom.Line2D.Double(cx, cy - r * 0.32, cx, cy + r * 0.32));   // 竖线
        }
        g2.setColor(new Color(120, 84, 50, 160));                // 描边色
        g2.setStroke(new BasicStroke(Math.max(1.2f, size / 22f)));  // 描边线宽
        g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));  // 给脸描边
        g2.dispose();                                            // 释放绘图副本
    }

    private static void drawImageAvatar(Graphics2D g, int x, int y, int size, BufferedImage image) {
        double r = size * 0.46;
        double cx = x + size / 2.0;
        double cy = y + size / 2.0;
        Ellipse2D circle = new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);

        Graphics2D clipped = (Graphics2D) g.create();
        clipped.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        clipped.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        clipped.setColor(PosterStyle.isMinimalMode() ? PosterStyle.MIN_CARD
                : (PosterStyle.isCollageMode() ? PosterStyle.J_PAPER_LIGHT : PosterStyle.PAPER));
        clipped.fill(circle);
        clipped.clip(circle);
        clipped.drawImage(image, (int) Math.round(cx - r), (int) Math.round(cy - r),
                (int) Math.round(r * 2), (int) Math.round(r * 2), null);
        clipped.dispose();

        Color ring = PosterStyle.isMinimalMode() ? PosterStyle.MIN_LINE
                : (PosterStyle.isCollageMode() ? PosterStyle.J_BROWN : PosterStyle.MAROON_DEEP);
        g.setColor(ring);
        g.setStroke(new BasicStroke(Math.max(1.2f, size / 22f)));
        g.draw(circle);
    }

    private static BufferedImage avatarImage(String avatarId) {
        if (avatarId == null) {
            return null;
        }
        BufferedImage cached = AVATAR_IMAGES.get(avatarId);
        if (cached != null) {
            return cached;
        }
        String file = AVATAR_FILES.get(avatarId);
        if (file == null) {
            return null;
        }
        try (InputStream in = IconPainter.class.getResourceAsStream("/avatars/" + file)) {
            if (in != null) {
                BufferedImage loaded = ImageIO.read(in);
                if (loaded != null) {
                    AVATAR_IMAGES.put(avatarId, loaded);
                    return loaded;
                }
            }
        } catch (IOException ignored) {
            // 资源读取失败时尝试项目目录，仍失败则回退手绘头像
        }
        File fallback = new File("resources/avatars", file);
        if (fallback.isFile()) {
            try {
                BufferedImage loaded = ImageIO.read(fallback);
                if (loaded != null) {
                    AVATAR_IMAGES.put(avatarId, loaded);
                    return loaded;
                }
            } catch (IOException ignored) {
                // 回退手绘头像
            }
        }
        return null;
    }

    /** 内部工具：三角形路径（尖朝上，cx/cy 为顶点位置）。 */
    private static Path2D triangle(double cx, double cy, double halfWidth, double height) {  // 私有静态方法：三角形
        Path2D path = new Path2D.Double();                        // 新建路径
        path.moveTo(cx, cy);                                      // 顶点
        path.lineTo(cx - halfWidth, cy + height);                 // 左下
        path.lineTo(cx + halfWidth, cy + height);                 // 右下
        path.closePath();                                         // 闭合
        return path;                                              // 返回路径
    }

    /** 内部工具：头像底色映射。 */
    private static Color baseColor(String avatarId) {  // 私有静态方法：头像底色
        String id = avatarId == null ? "" : avatarId;  // 空值保护
        if (id.contains("cat")) {                      // 灵猫
            return new Color(235, 165, 90);            // 橘色
        }
        if (id.contains("panda")) {                    // 熊猫
            return new Color(245, 245, 245);           // 白色
        }
        if (id.contains("tiger")) {                    // 猛虎
            return new Color(230, 175, 60);            // 虎黄
        }
        if (id.contains("dragon")) {                   // 苍龙
            return new Color(90, 150, 145);            // 青色
        }
        return new Color(198, 148, 92);                // 默认：木棕
    }
}
