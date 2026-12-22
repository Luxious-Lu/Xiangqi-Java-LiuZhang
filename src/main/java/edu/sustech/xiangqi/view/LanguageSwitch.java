package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import edu.sustech.xiangqi.i18n.I18n;  // 导入国际化管理器，读取与切换当前语言

import javax.swing.JComponent;  // 轻量组件基类，自绘开关用它
import java.awt.BasicStroke;    // 画笔，画圆角边框
import java.awt.Color;          // 颜色类
import java.awt.Cursor;         // 鼠标指针类型
import java.awt.Dimension;      // 尺寸类
import java.awt.Font;           // 字体类
import java.awt.FontMetrics;    // 字体度量，用于文字居中
import java.awt.Graphics;       // 绘图对象
import java.awt.Graphics2D;     // 增强绘图对象
import java.awt.RenderingHints; // 抗锯齿提示
import java.awt.event.MouseAdapter;  // 鼠标适配器
import java.awt.event.MouseEvent;    // 鼠标事件
import java.awt.geom.RoundRectangle2D;  // 圆角矩形

/**
 * 【新增】语言开关：一个“中 | EN”的小胶囊按钮，点击在中文与英文之间切换。
 *
 * <p>放在登录页和大厅右上角；点击后通过 {@link I18n#toggle()} 通知全站刷新文字。</p>
 */
public final class LanguageSwitch extends JComponent {  // 语言开关组件

    private static final long serialVersionUID = 1L;  // 序列化版本号
    private static final int WIDTH = 86;              // 开关宽度
    private static final int HEIGHT = 28;             // 开关高度

    public LanguageSwitch() {  // 构造方法
        setPreferredSize(new Dimension(WIDTH, HEIGHT));  // 首选尺寸
        setMinimumSize(new Dimension(WIDTH, HEIGHT));    // 最小尺寸
        setMaximumSize(new Dimension(WIDTH, HEIGHT));    // 最大尺寸
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));  // 鼠标变手型
        setToolTipText("中文 / English");                 // 悬停提示
        addMouseListener(new MouseAdapter() {             // 监听点击
            @Override
            public void mouseClicked(MouseEvent e) {      // 点击事件
                I18n.toggle();                            // 切换语言并通知所有窗口刷新
            }
        });
        I18n.addListener(this::repaint);                  // 语言变化时重绘自己（高亮段跟着换）
    }

    @Override
    protected void paintComponent(Graphics g) {  // 重写绘制：画胶囊与两段文字
        Graphics2D g2 = (Graphics2D) g.create();                                  // 复制绘图对象
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // 抗锯齿
        int w = getWidth();                                                       // 当前宽度
        int h = getHeight();                                                      // 当前高度
        g2.setColor(new Color(255, 250, 240, 220));                               // 胶囊底色：米白半透明
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, h, h));                   // 画圆角胶囊
        g2.setColor(new Color(190, 158, 116));                                    // 边框色
        g2.setStroke(new BasicStroke(1f));                                        // 线宽
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, h, h));       // 画边框
        boolean zh = !I18n.isEn();                                                // 当前是否中文
        int half = w / 2;                                                         // 左右各占一半
        if (zh) {                                                                 // 中文激活：高亮左半
            g2.setColor(new Color(122, 84, 50));                                  // 高亮底色深棕
            g2.fill(new RoundRectangle2D.Double(2, 2, half - 2, h - 4, h - 4, h - 4));  // 左侧胶囊
        } else {                                                                  // 英文激活：高亮右半
            g2.setColor(new Color(122, 84, 50));                                  // 高亮底色深棕
            g2.fill(new RoundRectangle2D.Double(half, 2, half - 2, h - 4, h - 4, h - 4));  // 右侧胶囊
        }
        g2.setFont(new Font("微软雅黑", Font.BOLD, 12));                          // 文字字体
        FontMetrics fm = g2.getFontMetrics();                                     // 字体度量
        drawCentered(g2, fm, "中", half / 2, h, zh);                              // 左段文字“中”
        drawCentered(g2, fm, "EN", half + half / 2, h, !zh);                      // 右段文字“EN”
        g2.dispose();                                                             // 释放绘图副本
    }

    /** 内部工具：把文字画在指定水平中心并垂直居中。 */
    private void drawCentered(Graphics2D g2, FontMetrics fm, String text, int centerX, int height, boolean active) {  // 私有方法：居中文字
        g2.setColor(active ? new Color(255, 248, 235) : new Color(140, 100, 60));  // 激活段米白字，未激活段棕色字
        int x = centerX - fm.stringWidth(text) / 2;                                // 水平居中坐标
        int y = (height - fm.getHeight()) / 2 + fm.getAscent();                    // 垂直居中坐标
        g2.drawString(text, x, y);                                                 // 绘制文字
    }
}
