package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import edu.sustech.xiangqi.Main;                    // 导入程序入口，退出登录后回到登录页
import edu.sustech.xiangqi.i18n.I18n;               // 导入国际化管理器
import edu.sustech.xiangqi.profile.ProfileManager;  // 导入档案管理器，保存设置
import edu.sustech.xiangqi.profile.UserProfile;     // 导入用户档案

import javax.swing.BorderFactory;  // 边框工厂
import javax.swing.JButton;        // 按钮
import javax.swing.JDialog;        // 对话框
import javax.swing.JLabel;         // 标签
import javax.swing.JOptionPane;    // 弹窗
import javax.swing.JPanel;         // 面板
import javax.swing.JSlider;        // 滑块
import javax.swing.SwingConstants; // 对齐常量
import java.awt.BorderLayout;      // 边框布局
import java.awt.Dialog;            // 对话框基类
import java.awt.Dimension;         // 尺寸
import java.awt.Font;              // 字体
import java.awt.GridLayout;        // 网格布局
import java.awt.Window;            // 窗口基类
import java.io.File;               // 文件类，删除登录状态

/**
 * 【新增】设置页：页面亮度、音效音量、退出登录。
 *
 * <p>既作为大厅底部的“设置”页内嵌显示，也通过 {@link #showDialog(Window, UserProfile)}
 * 供棋盘页的齿轮图标弹出使用，两种场景共用同一套逻辑。</p>
 */
public final class SettingsPanel extends JPanel {  // 设置面板

    private static final long serialVersionUID = 1L;  // 序列化版本号

    private final UserProfile profile;   // 当前用户档案
    private final Window owner;          // 所属窗口（用于刷新标题、退出时关闭）
    private final JLabel titleLabel;     // 页面标题
    private final JLabel brightnessText; // 亮度数值文字
    private final JLabel volumeText;     // 音量数值文字
    private final JLabel tipLabel;       // 底部提示
    private final JSlider brightnessSlider;  // 亮度滑块
    private final JSlider volumeSlider;      // 音量滑块
    private final JButton logoutButton;      // 退出登录按钮

    /**
     * @param profile 当前用户档案
     * @param owner   所属窗口，可为 null（大厅内嵌时）
     */
    public SettingsPanel(UserProfile profile, Window owner) {  // 构造方法
        this.profile = profile;                              // 保存档案
        this.owner = owner;                                  // 保存所属窗口
        setLayout(new BorderLayout(0, 16));                  // 上下结构
        setOpaque(false);                                    // 透明

        titleLabel = Theme.label("", 20, true, Theme.BROWN); // 页面标题
        add(titleLabel, BorderLayout.NORTH);                 // 标题放顶部

        JPanel form = new JPanel(new GridLayout(6, 1, 0, 8));  // 表单区：6行
        form.setOpaque(false);                                 // 透明
        form.setBorder(BorderFactory.createEmptyBorder(6, 40, 6, 40));  // 左右留白

        brightnessText = Theme.label("", 14, true, Theme.BROWN);  // 亮度标题
        form.add(brightnessText);                                 // 加入表单
        brightnessSlider = new JSlider(40, 100, profile.brightness());  // 亮度滑块：40~100
        brightnessSlider.setOpaque(false);                        // 透明
        brightnessSlider.setMajorTickSpacing(20);                 // 大刻度
        brightnessSlider.setMinorTickSpacing(5);                  // 小刻度
        brightnessSlider.setPaintTicks(true);                     // 显示刻度
        brightnessSlider.setPaintLabels(true);                    // 显示数字
        brightnessSlider.setFont(new Font("微软雅黑", Font.PLAIN, 11));  // 刻度字体
        form.add(brightnessSlider);                               // 加入表单

        volumeText = Theme.label("", 14, true, Theme.BROWN);      // 音量标题
        form.add(volumeText);                                     // 加入表单
        volumeSlider = new JSlider(0, 100, profile.volume());      // 音量滑块：0~100
        volumeSlider.setOpaque(false);                            // 透明
        volumeSlider.setMajorTickSpacing(25);                     // 大刻度
        volumeSlider.setMinorTickSpacing(5);                      // 小刻度
        volumeSlider.setPaintTicks(true);                         // 显示刻度
        volumeSlider.setPaintLabels(true);                        // 显示数字
        volumeSlider.setFont(new Font("微软雅黑", Font.PLAIN, 11));  // 刻度字体
        form.add(volumeSlider);                                   // 加入表单

        tipLabel = Theme.label("", 12, false, Theme.BROWN_LIGHT); // 提示文字
        tipLabel.setHorizontalAlignment(SwingConstants.CENTER);   // 居中
        form.add(tipLabel);                                       // 加入表单
        add(form, BorderLayout.CENTER);                           // 表单放中间

        JPanel bottom = new JPanel();                             // 底部按钮区
        bottom.setOpaque(false);                                  // 透明
        logoutButton = Theme.button("");                          // 退出登录按钮
        logoutButton.setPreferredSize(new Dimension(160, 38));    // 按钮尺寸
        bottom.add(logoutButton);                                 // 加入底部
        add(bottom, BorderLayout.SOUTH);                          // 底部放最下

        brightnessSlider.addChangeListener(e -> {                 // 亮度滑块变化
            int value = brightnessSlider.getValue();              // 取当前值
            profile.setBrightness(value);                         // 写入档案
            BrightnessManager.setBrightness(value);               // 立即应用遮罩
            ProfileManager.save(profile);                         // 自动保存
            refreshTexts();                                       // 刷新数值文字
        });
        volumeSlider.addChangeListener(e -> {                     // 音量滑块变化
            int value = volumeSlider.getValue();                  // 取当前值
            profile.setVolume(value);                             // 写入档案
            edu.sustech.xiangqi.audio.AudioManager.setVolume(value);  // 立即应用音量
            ProfileManager.save(profile);                         // 自动保存
            refreshTexts();                                       // 刷新数值文字
        });
        logoutButton.addActionListener(e -> logout());             // 退出登录

        I18n.addListener(() -> {                                  // 语言切换时刷新文字
            if (isDisplayable()) {                                // 面板还在显示
                applyLanguage();                                  // 刷新
            }
        });
        applyLanguage();                                          // 初始化文案
    }

    /** 弹出模态设置对话框（棋盘页齿轮图标调用）。 */
    public static void showDialog(Window owner, UserProfile profile) {  // 公开静态方法：弹设置框
        JDialog dialog = new JDialog(owner, I18n.t("settings.title"), Dialog.ModalityType.APPLICATION_MODAL);  // 模态对话框
        dialog.setContentPane(new SettingsPanel(profile, dialog));  // 内容为设置面板
        dialog.setSize(460, 440);                                   // 对话框尺寸
        dialog.setLocationRelativeTo(owner);                        // 相对父窗口居中
        BrightnessManager.applyTo(dialog);                          // 对话框也应用亮度遮罩
        dialog.setVisible(true);                                    // 显示对话框
    }

    /** 刷新数值与标题文字。 */
    private void refreshTexts() {  // 私有方法：刷新文案
        titleLabel.setText(I18n.t("settings.title"));                                     // 页面标题
        brightnessText.setText(I18n.t("settings.brightness") + "：" + profile.brightness() + "%");  // 亮度数值
        volumeText.setText(I18n.t("settings.volume") + "：" + profile.volume() + "%");      // 音量数值
        tipLabel.setText(I18n.t("settings.tip"));                                          // 提示
        logoutButton.setText(I18n.t("settings.logout"));                                   // 退出登录按钮
    }

    /** 语言切换后刷新文字（同时刷新对话框标题）。 */
    public void applyLanguage() {  // 公开方法：刷新文案
        if (owner instanceof Dialog dialog) {           // 独立对话框场景
            dialog.setTitle(I18n.t("settings.title"));  // 同步对话框标题
        }
        refreshTexts();                                 // 刷新面板内文字
    }

    /** 退出登录：清除记住登录状态、关闭所有游戏窗口、回到登录页。 */
    private void logout() {  // 私有方法：退出登录
        int answer = JOptionPane.showConfirmDialog(this,   // 二次确认
                I18n.t("settings.logout.confirm"),          // 提示文字
                I18n.t("settings.logout.title"),            // 标题
                JOptionPane.YES_NO_OPTION);                 // 是/否
        if (answer != JOptionPane.YES_OPTION) {             // 用户取消
            return;                                        // 什么都不做
        }
        File status = new File("login_status.txt");         // 登录状态文件
        if (status.exists()) {                              // 存在则删除
            status.delete();                                // 删除后下次启动需要重新登录
        }
        for (Window window : Window.getWindows()) {         // 遍历所有窗口
            if (window.isDisplayable()) {                   // 仍在显示
                window.dispose();                           // 关闭（大厅、棋盘、设置对话框）
            }
        }
        Main.showLoginWindow();                             // 回到登录页面
    }
}
