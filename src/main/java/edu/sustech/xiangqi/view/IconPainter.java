package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import java.awt.BasicStroke;   // 基础画笔，设置线条粗细
import java.awt.Color;         // 颜色类
import java.awt.Graphics2D;    // 增强绘图对象
import java.awt.geom.Ellipse2D;  // 圆形几何图形
import java.awt.geom.Path2D;     // 路径，用于画多边形（屋顶、角）
import java.awt.geom.RoundRectangle2D;  // 圆角矩形

/**
 * 【新增】图标绘制工具：用代码手绘底部导航图标和头像，不依赖任何图片资源。
 *
 * <p>好处：换语言、换分辨率都不会糊，也不需要往项目里塞图片文件。</p>
 */
public final class IconPainter {  // 图标绘制工具类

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

    /**
     * 画头像：圆形底色 + 不同头像ID对应不同装饰（猫耳、熊猫耳、虎纹、龙角）。
     */
    public static void avatar(Graphics2D g, int x, int y, int size, String avatarId) {  // 公开静态方法：头像图标
        Graphics2D g2 = (Graphics2D) g.create();                 // 复制绘图对象
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);  // 抗锯齿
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
