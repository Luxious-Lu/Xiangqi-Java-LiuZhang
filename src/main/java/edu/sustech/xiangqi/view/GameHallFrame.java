package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import edu.sustech.xiangqi.controller.ChessController;  // 导入控制器，进入对局时绑定走棋事件
import edu.sustech.xiangqi.i18n.I18n;                   // 导入国际化管理器
import edu.sustech.xiangqi.model.Board;                 // 导入棋盘模型
import edu.sustech.xiangqi.profile.UserProfile;         // 导入用户档案

import javax.swing.BorderFactory;   // 边框工厂
import javax.swing.Icon;            // 图标接口，导航按钮自绘图标
import javax.swing.JButton;         // 按钮
import javax.swing.JComponent;      // 轻量组件，自绘头像
import javax.swing.JFrame;          // 窗口
import javax.swing.JLabel;          // 标签
import javax.swing.JOptionPane;     // 弹窗
import javax.swing.JPanel;          // 面板
import javax.swing.SwingConstants;  // 对齐常量
import java.awt.BorderLayout;       // 边框布局
import java.awt.CardLayout;         // 卡片布局，三个页面切换
import java.awt.Color;              // 颜色类
import java.awt.Component;          // 组件基类
import java.awt.Cursor;             // 鼠标指针
import java.awt.Dimension;          // 尺寸
import java.awt.FlowLayout;         // 流式布局
import java.awt.Font;               // 字体
import java.awt.Graphics;           // 绘图对象
import java.awt.Graphics2D;         // 增强绘图对象
import java.awt.GridLayout;         // 网格布局
import java.util.ArrayList;         // 列表实现
import java.util.List;              // 列表接口

/**
 * 【新增】游戏大厅：登录之后、对局之前的中间枢纽页面。
 *
 * <p>布局：</p>
 * <ul>
 *   <li>顶部：左上角头像 + 用户ID，正上方荣誉与积分，右上角中英文切换开关；</li>
 *   <li>中间：首页（三个玩法模块）/ 积分商城 / 设置 三页切换；</li>
 *   <li>底部：小房子（首页）、购物袋（积分商城）、齿轮（设置）三个导航图标。</li>
 * </ul>
 */
public final class GameHallFrame extends JFrame {  // 游戏大厅窗口

    private static final long serialVersionUID = 1L;  // 序列化版本号

    /** 三个页面的卡片名，顺序与底部导航一致。 */
    private static final String[] CARD_NAMES = {"home", "store", "settings"};  // 页面标识

    private final UserProfile profile;                       // 当前用户档案
    private final CardLayout cards = new CardLayout();       // 页面切换布局
    private final JPanel content = new JPanel(cards);        // 页面容器
    private final JLabel nameLabel;                          // 顶部：用户名
    private final JLabel idLabel;                            // 顶部：用户ID
    private final JLabel honorLabel;                         // 顶部：荣誉
    private final JLabel pointsLabel;                        // 顶部：积分
    private final AvatarView avatarView;                     // 顶部：自绘头像
    private final List<NavButton> navButtons = new ArrayList<>();  // 底部导航按钮

    private final HomePanel homePanel;        // 首页
    private final StorePanel storePanel;      // 积分商城
    private final SettingsPanel settingsPanel; // 设置

    /**
     * @param profile 登录用户档案（游客传入 guestProfile）
     */
    public GameHallFrame(UserProfile profile) {  // 构造方法
        super(I18n.t("hall.title"));             // 窗口标题
        this.profile = profile;                  // 保存档案
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // 关闭大厅即退出程序
        setSize(1000, 680);                      // 初始窗口尺寸
        setMinimumSize(new Dimension(900, 620)); // 最小尺寸，保证布局不挤
        setLocationRelativeTo(null);             // 居中显示

        JPanel root = Theme.gradientPanel(new BorderLayout());  // 木色渐变背景
        setContentPane(root);                                   // 设为内容面板

        // ===================== 顶部信息栏 =====================
        JPanel top = new JPanel(new BorderLayout(12, 0));        // 左中右三段
        top.setOpaque(false);                                    // 透明
        top.setBorder(BorderFactory.createEmptyBorder(14, 18, 8, 18));  // 留白

        JPanel userBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));  // 左上角：头像 + 名字ID
        userBox.setOpaque(false);                                            // 透明
        avatarView = new AvatarView();                                       // 自绘头像
        userBox.add(avatarView);                                             // 头像放最左
        JPanel nameBox = new JPanel(new GridLayout(2, 1, 0, 2));             // 名字与ID上下两行
        nameBox.setOpaque(false);                                            // 透明
        nameLabel = Theme.label(displayName(), 16, true, Theme.BROWN);       // 用户名
        idLabel = Theme.label("", 12, false, Theme.BROWN_LIGHT);             // 用户ID
        nameBox.add(nameLabel);                                              // 名字在上
        nameBox.add(idLabel);                                                // ID在下
        userBox.add(nameBox);                                                // 加入左上角
        top.add(userBox, BorderLayout.WEST);                                 // 放顶部左侧

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 8));  // 正上方：荣誉与积分
        stats.setOpaque(false);                                              // 透明
        honorLabel = Theme.label("", 15, true, Theme.GOLD);                  // 荣誉（金色）
        pointsLabel = Theme.label("", 15, true, Theme.RED);                  // 积分（红色）
        stats.add(honorLabel);                                               // 荣誉
        stats.add(pointsLabel);                                              // 积分
        top.add(stats, BorderLayout.CENTER);                                 // 放顶部中间

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));  // 右上角：语言开关
        rightBox.setOpaque(false);                                            // 透明
        rightBox.add(new LanguageSwitch());                                   // 中英文切换开关
        top.add(rightBox, BorderLayout.EAST);                                 // 放顶部右侧

        root.add(top, BorderLayout.NORTH);                                    // 顶部栏放入窗口北区

        // ===================== 中间三个页面 =====================
        content.setOpaque(false);                                             // 透明
        content.setBorder(BorderFactory.createEmptyBorder(4, 26, 4, 26));     // 左右留白
        homePanel = new HomePanel(profile, this::openGame);                    // 首页：点击模块打开对局
        storePanel = new StorePanel(profile, this::refreshHeader);             // 商城：兑换后刷新顶部积分
        settingsPanel = new SettingsPanel(profile, this);                      // 设置：退出登录回到登录页
        content.add(homePanel, CARD_NAMES[0]);                                 // 页面0：首页
        content.add(storePanel, CARD_NAMES[1]);                                // 页面1：商城
        content.add(settingsPanel, CARD_NAMES[2]);                             // 页面2：设置
        root.add(content, BorderLayout.CENTER);                                // 页面容器放中间

        // ===================== 底部导航 =====================
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 46, 6));      // 底部导航条
        nav.setBackground(Theme.WOOD);                                         // 木色底
        nav.setBorder(BorderFactory.createEmptyBorder(2, 0, 6, 0));            // 上下留白
        nav.add(createNav(0, "home"));                                         // 小房子：首页
        nav.add(createNav(1, "bag"));                                          // 购物袋：积分商城
        nav.add(createNav(2, "gear"));                                         // 齿轮：设置
        root.add(nav, BorderLayout.SOUTH);                                      // 导航条放南区

        I18n.addListener(() -> {            // 语言切换监听
            if (isDisplayable()) {          // 窗口还在显示
                applyLanguage();            // 刷新全部文字
            }
        });
        applyLanguage();                    // 初始化文案
        switchTo(0);                        // 默认显示首页
        BrightnessManager.applyTo(this);    // 应用当前亮度设置
    }

    /** 创建底部导航按钮。 */
    private NavButton createNav(int index, String iconKind) {  // 私有方法：创建导航按钮
        NavButton button = new NavButton(index, iconKind);     // 新建按钮
        navButtons.add(button);                                // 记入列表
        return button;                                         // 返回按钮
    }

    /** 切换到指定页面并更新导航高亮。 */
    private void switchTo(int index) {  // 私有方法：切换页面
        cards.show(content, CARD_NAMES[index]);  // 卡片布局切页
        for (int i = 0; i < navButtons.size(); i++) {  // 遍历导航按钮
            navButtons.get(i).setActive(i == index);   // 当前页高亮
        }
    }

    /** 打开对局界面（四个玩法模块共用，模式标识决定界面显示与是否启用电脑走棋）。 */
    private void openGame(String mode) {  // 私有方法：进入对局
        String username = "guest".equals(profile.username()) ? null : profile.username();  // 游客不存档
        if ("study".equals(mode)) {                                       // 【新增】自由打谱：进入空棋盘摆谱界面
            SetupFrame setupFrame = new SetupFrame(username, this::openSetupGame);  // 【改造】传入用户名（王者归来读档用）与确认回调
            setupFrame.setVisible(true);                                  // 显示摆谱窗口
            return;                                                       // 摆谱不走对局流程，直接返回
        }
        Board board = new Board();                                        // 新棋盘（标准开局）
        ChessFrame frame = new ChessFrame(board, username, profile, mode); // 【改造】把模式标识传进对局窗口，界面显示模式名
        new ChessController(board, frame);                                // 绑定走棋事件（人机模式由控制器驱动电脑走棋）
        frame.setVisible(true);                                           // 显示对局窗口（大厅保留在后面）
    }

    /** 【新增】自由打谱点“确认”后：用摆好的局面直接进入对局界面，功能与“与友对弈”一致。 */
    private void openSetupGame(Board board) {  // 私有方法：以自定义局面开局
        String username = "guest".equals(profile.username()) ? null : profile.username();  // 游客不存档
        ChessFrame frame = new ChessFrame(board, username, profile, "study");  // 模式仍标为“自由打谱”
        new ChessController(board, frame);                                // 绑定走棋事件（study 不触发电脑走棋）
        frame.setVisible(true);                                           // 显示对局窗口（大厅保留在后面）
    }

    /** 顶部显示名：游客显示“游客”，登录用户显示用户名。 */
    private String displayName() {  // 私有方法：显示名
        return "guest".equals(profile.username()) ? I18n.t("hall.guest") : profile.username();  // 游客/用户名
    }

    /** 刷新顶部积分与头像（兑换、装备后调用）。 */
    public void refreshHeader() {  // 公开方法：刷新顶部信息
        pointsLabel.setText(I18n.t("hall.points") + " · " + profile.points());  // 积分
        honorLabel.setText(I18n.t("hall.honor") + " · " + I18n.t(profile.honorKey()));  // 荣誉随积分变化
        avatarView.repaint();  // 头像可能刚换过，重绘
    }

    /** 语言切换后刷新全部文字。 */
    public void applyLanguage() {  // 公开方法：刷新文案
        setTitle(I18n.t("hall.title"));                                  // 窗口标题
        nameLabel.setText(displayName());                                // 用户名/游客
        idLabel.setText(I18n.t("hall.id", profile.userId()));            // 用户ID
        honorLabel.setText(I18n.t("hall.honor") + " · " + I18n.t(profile.honorKey()));  // 荣誉
        pointsLabel.setText(I18n.t("hall.points") + " · " + profile.points());          // 积分
        navButtons.get(0).setText(I18n.t("nav.home"));                   // 首页按钮文字
        navButtons.get(1).setText(I18n.t("nav.store"));                  // 商城按钮文字
        navButtons.get(2).setText(I18n.t("nav.settings"));               // 设置按钮文字
        homePanel.applyLanguage();                                       // 首页文案
        storePanel.applyLanguage();                                      // 商城文案
        settingsPanel.applyLanguage();                                   // 设置文案
    }

    /** 顶部头像：用 IconPainter 按当前头像ID手绘。 */
    private final class AvatarView extends JComponent {  // 内部类：头像组件

        private static final long serialVersionUID = 1L;  // 序列化版本号

        AvatarView() {                                     // 构造方法
            setPreferredSize(new Dimension(48, 48));       // 头像尺寸
        }

        @Override
        protected void paintComponent(Graphics g) {        // 重写绘制
            IconPainter.avatar((Graphics2D) g, 0, 0, Math.min(getWidth(), getHeight()), profile.avatarId());  // 画头像
        }
    }

    /** 底部导航按钮：自绘图标 + 文字，当前页高亮。 */
    private final class NavButton extends JButton {  // 内部类：导航按钮

        private static final long serialVersionUID = 1L;  // 序列化版本号

        NavButton(int index, String iconKind) {  // 构造方法
            setIcon(new PaintedIcon(iconKind, 26));                 // 自绘图标
            setVerticalTextPosition(SwingConstants.BOTTOM);          // 文字在图标下方
            setHorizontalTextPosition(SwingConstants.CENTER);        // 文字水平居中
            setFont(new Font("微软雅黑", Font.PLAIN, 12));             // 文字字体
            setForeground(Theme.BROWN_LIGHT);                        // 默认文字色
            setFocusPainted(false);                                  // 去掉焦点框
            setContentAreaFilled(false);                             // 透明按钮
            setBorderPainted(false);                                 // 无边框
            setPreferredSize(new Dimension(104, 60));                // 按钮尺寸
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));  // 手型鼠标
            addActionListener(e -> switchTo(index));                 // 点击切页
        }

        void setActive(boolean active) {  // 包内方法：设置高亮状态
            setForeground(active ? Theme.RED : Theme.BROWN_LIGHT);    // 当前页红色，其他浅棕
            setFont(new Font("微软雅黑", active ? Font.BOLD : Font.PLAIN, 12));  // 当前页加粗
            repaint();                                                 // 重绘图标颜色
        }
    }

    /** 自绘图标：把 IconPainter 的三个画法包装成 Swing 图标。 */
    private static final class PaintedIcon implements Icon {  // 内部类：手绘图标

        private final String kind;  // 图标类型：home/bag/gear
        private final int size;     // 图标尺寸

        PaintedIcon(String kind, int size) {  // 构造方法
            this.kind = kind;                 // 保存类型
            this.size = size;                 // 保存尺寸
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {  // 绘制图标
            Graphics2D g2 = (Graphics2D) g.create();                    // 复制绘图对象
            Color color = c.getForeground();                            // 跟随按钮前景色（高亮时变红）
            switch (kind) {                                             // 按类型分派
                case "home" -> IconPainter.home(g2, x, y, size, color);  // 小房子
                case "bag" -> IconPainter.bag(g2, x, y, size, color);    // 购物袋
                default -> IconPainter.gear(g2, x, y, size, color);      // 齿轮
            }
            g2.dispose();                                               // 释放绘图副本
        }

        @Override
        public int getIconWidth() {  // 图标宽度
            return size;             // 返回尺寸
        }

        @Override
        public int getIconHeight() {  // 图标高度
            return size;              // 返回尺寸
        }
    }
}
