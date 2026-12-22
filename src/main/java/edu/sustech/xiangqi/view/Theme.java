package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import javax.swing.BorderFactory;  // 边框工厂，给卡片加木色细边
import javax.swing.JButton;        // 按钮组件
import javax.swing.JLabel;         // 文本标签
import javax.swing.JPanel;         // 面板组件

import java.awt.Color;             // 颜色类
import java.awt.Font;              // 字体类
import java.awt.GradientPaint;     // 渐变画笔
import java.awt.Graphics;          // 绘图对象
import java.awt.Graphics2D;        // 增强绘图对象
import java.awt.LayoutManager;     // 布局管理器接口
import java.awt.RenderingHints;    // 渲染提示（抗锯齿）

/**
 * 【新增】全局视觉主题：统一大厅、商城、设置页的木色风格。
 *
 * <p>把颜色常量与常用组件工厂集中在这里，后续换皮肤只改这一个文件。</p>
 */
public final class Theme {  // 视觉主题工具类

    public static final Color WOOD_LIGHT = new Color(247, 232, 201);   // 木色渐变起点：米黄（同 XiangQi2 棋盘底色）
    public static final Color WOOD_DARK = new Color(233, 206, 161);    // 木色渐变终点：浅棕（同 XiangQi2 棋盘底色）
    public static final Color WOOD = new Color(240, 214, 170);         // 纯色木色背景（主背景）
    public static final Color CARD = new Color(252, 244, 230);         // 卡片/走棋记录底色
    public static final Color BROWN = new Color(122, 84, 50);          // 主文字色：深棕（同棋盘线色）
    public static final Color BROWN_LIGHT = new Color(160, 115, 75);   // 次要文字色：浅棕
    public static final Color LINE = new Color(205, 175, 130);         // 边框线色
    public static final Color RED = new Color(176, 42, 38);            // 强调红（积分/错误，同 XiangQi2 RED）
    public static final Color GREEN = new Color(90, 130, 90);          // 成功绿
    public static final Color GOLD = new Color(196, 138, 32);          // 荣誉金色

    private Theme() {  // 私有构造：工具类禁止实例化
    }

    /** 木色渐变背景面板（登录页、大厅、设置页通用）。 */
    public static JPanel gradientPanel(LayoutManager layout) {  // 公开静态方法：创建渐变背景面板
        JPanel panel = new JPanel(layout) {                     // 匿名子类重写绘制
            private static final long serialVersionUID = 1L;    // 序列化版本号

            @Override
            protected void paintComponent(Graphics g) {          // 重写绘制：铺木色渐变
                super.paintComponent(g);                         // 先执行默认绘制
                Graphics2D g2 = (Graphics2D) g;                  // 转为增强绘图对象
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // 抗锯齿
                g2.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, getWidth(), getHeight(), WOOD_DARK));      // 左上到右下渐变
                g2.fillRect(0, 0, getWidth(), getHeight());      // 铺满整个面板
            }
        };
        panel.setOpaque(false);                                  // 让自绘渐变生效
        return panel;                                            // 返回面板
    }

    /** 统一样式的木色按钮。 */
    public static JButton button(String text) {  // 公开静态方法：创建按钮
        JButton btn = new JButton(text);                          // 用文字创建按钮
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 14));         // 按钮字体
        btn.setBackground(new Color(255, 246, 233));              // 按钮米白底色
        btn.setForeground(new Color(122, 84, 50));                // 按钮深棕文字
        btn.setFocusPainted(false);                               // 去掉焦点框
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));  // 鼠标变手型
        return btn;                                               // 返回按钮
    }

    /** 卡片面板：米白底 + 木色细边 + 内边距。 */
    public static JPanel card() {  // 公开静态方法：创建卡片面板
        JPanel panel = new JPanel();                             // 创建面板
        panel.setBackground(CARD);                               // 卡片底色
        panel.setBorder(BorderFactory.createCompoundBorder(       // 双层边框
                BorderFactory.createLineBorder(LINE, 1, true),    // 外层圆角细线
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));// 内层留白
        return panel;                                            // 返回卡片
    }

    /** 统一风格的文字标签。 */
    public static JLabel label(String text, int size, boolean bold, Color color) {  // 公开静态方法：创建标签
        JLabel label = new JLabel(text);                          // 用文字创建标签
        label.setFont(new Font("微软雅黑", bold ? Font.BOLD : Font.PLAIN, size));  // 设置字体
        label.setForeground(color);                               // 设置文字颜色
        return label;                                             // 返回标签
    }
}
