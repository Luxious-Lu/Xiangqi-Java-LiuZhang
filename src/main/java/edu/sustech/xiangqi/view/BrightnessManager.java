package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import javax.swing.JComponent;        // 轻量组件，用作遮罩层
import javax.swing.RootPaneContainer; // 根面板容器接口，提供 glassPane 设置
import java.awt.Color;                // 颜色类
import java.awt.Graphics;             // 绘图对象
import java.awt.Graphics2D;           // 增强绘图对象
import java.awt.Window;               // 窗口基类，遍历所有窗口应用遮罩

/**
 * 【新增】页面亮度管理器：用“黑色半透明遮罩”实现全局调暗。
 *
 * <p>实现要点：把遮罩放在每个窗口的 glassPane（玻璃面板）上，
 * 并重写 {@code contains} 返回 false，让鼠标事件穿透遮罩，
 * 这样调暗后按钮依然可以点击。</p>
 */
public final class BrightnessManager {  // 亮度管理器（工具类）

    /** 当前亮度百分比：40~100，100 表示完全不遮罩。 */
    private static int brightness = 100;  // 默认最亮

    private BrightnessManager() {  // 私有构造：工具类禁止实例化
    }

    /** 设置亮度并立即应用到所有已打开窗口。 */
    public static void setBrightness(int value) {  // 公开静态方法：设置亮度
        brightness = Math.max(40, Math.min(100, value));  // 限制在 40~100 之间
        applyAll();                                    // 立即刷新所有窗口
    }

    /** 读取当前亮度。 */
    public static int getBrightness() {  // 公开静态方法：读取亮度
        return brightness;              // 返回当前值
    }

    /** 给所有已打开窗口重新挂上遮罩层。 */
    public static void applyAll() {  // 公开静态方法：应用到所有窗口
        for (Window window : Window.getWindows()) {  // 遍历 JVM 里所有窗口
            applyTo(window);                         // 逐个应用
        }
    }

    /** 给单个窗口挂遮罩层（窗口创建后调用一次即可，之后亮度变化会自动重绘）。 */
    public static void applyTo(Window window) {  // 公开静态方法：应用到单个窗口
        if (!(window instanceof RootPaneContainer container)) {  // 不是带根面板的窗口（如对话框）
            return;                                              // 跳过
        }
        JComponent glass = createGlass();                        // 创建穿透鼠标的遮罩组件
        container.setGlassPane(glass);                           // 安装为玻璃面板
        glass.setVisible(brightness < 100);                      // 亮度不足时才显示
        glass.repaint();                                         // 立即重绘
    }

    /** 创建遮罩组件：画黑色半透明层，但鼠标事件直接穿透。 */
    private static JComponent createGlass() {  // 私有静态方法：创建遮罩
        return new JComponent() {              // 匿名子类
            private static final long serialVersionUID = 1L;  // 序列化版本号

            {
                setOpaque(false);              // 透明背景，不遮挡绘制流程
            }

            @Override
            protected void paintComponent(Graphics g) {  // 重写绘制：铺半透明黑
                if (brightness >= 100) {                 // 亮度满值
                    return;                              // 不绘制
                }
                Graphics2D g2 = (Graphics2D) g.create(); // 复制绘图对象
                float alpha = (100 - brightness) / 100f * 0.65f;  // 亮度越低越黑，最多65%不透明度
                g2.setColor(new Color(0f, 0f, 0f, Math.min(0.75f, alpha)));  // 黑色半透明
                g2.fillRect(0, 0, getWidth(), getHeight());  // 铺满窗口
                g2.dispose();                            // 释放绘图副本
            }

            @Override
            public boolean contains(int x, int y) {  // 重写命中测试
                return false;                        // 永远不命中，鼠标事件穿透到下层组件
            }
        };
    }
}
