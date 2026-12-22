package edu.sustech.xiangqi.view;  // 声明本类所在的包：视图层，负责主窗口界面

import edu.sustech.xiangqi.Main;                    // 导入程序入口，退出登录后回到登录页
import edu.sustech.xiangqi.i18n.I18n;               // 【新增】国际化管理器，按钮与标签文案
import edu.sustech.xiangqi.model.Board;             // 导入棋盘模型类
import edu.sustech.xiangqi.model.GameStatus;        // 导入对局状态枚举，显示胜负/和棋
import edu.sustech.xiangqi.model.SaveManager;       // 导入存档管理类，负责保存/读取存档
import edu.sustech.xiangqi.profile.ProfileManager;  // 【新增】档案管理器，按用户名取档案（应用皮肤）
import edu.sustech.xiangqi.profile.UserProfile;     // 【新增】用户档案，读取棋盘/棋子皮肤与设置

import javax.swing.BorderFactory;  // 边框工厂，给组件添加带内边距的边框
import javax.swing.Box;            // Box容器，用来构造标题条和弹性空白
import javax.swing.BoxLayout;      // 盒式布局管理器，侧栏信息框纵向排列
import javax.swing.JButton;        // Swing按钮组件
import javax.swing.JFrame;         // Swing窗口组件
import javax.swing.JLabel;         // Swing文本标签组件
import javax.swing.JOptionPane;    // Swing对话框，提示存档结果
import javax.swing.JPanel;         // Swing面板组件
import javax.swing.JScrollPane;    // Swing滚动面板，包住走棋记录
import javax.swing.JTextArea;      // Swing多行文本区，显示走棋记录
import java.awt.BorderLayout;      // 边框布局管理器，主窗口东南西北中布局
import java.awt.Color;             // 颜色类
import java.awt.Cursor;            // 鼠标指针
import java.awt.Dimension;         // 尺寸类
import java.awt.FlowLayout;        // 流式布局管理器，按钮排成一行
import java.awt.Font;              // 字体类
import java.awt.GridLayout;        // 网格布局管理器，侧栏纵向堆叠
import java.awt.Window;            // 窗口基类，退出登录时关闭所有窗口
import java.io.File;               // 文件类，退出登录时删除登录状态文件
import java.util.ArrayList;        // 列表实现，保存信息框标题
import java.util.LinkedHashMap;    // 有序映射，保存按钮与文案键的对应关系
import java.util.List;             // 列表接口
import java.util.Map;              // 映射接口

/**
 * 主窗口：棋盘 + 工具栏 + 侧栏（对局信息/走棋记录）+ 底部提示。
 *
 * <p>【合并说明】界面骨架与美术风格来自仓库 XiangQi2（木色渐变、精美棋盘）；
 * 融合原 XiangQi 的多用户功能：带用户名构造、存档/读档/退出登录按钮、
 * 游客模式禁用存档读档。所有按钮行为由 {@link edu.sustech.xiangqi.controller.ChessController}
 * 或本类内部的监听器提供。</p>
 *
 * <p>【新增】接入游戏大厅体系：工具栏增加“大厅”“设置”按钮，
 * 界面文案全部走 {@link I18n} 支持中英文，棋盘与棋子配色按档案里的皮肤应用。</p>
 */
@SuppressWarnings("serial")  // Swing组件都实现了Serializable，但没有真正的序列化需求，消除编译警告
public final class ChessFrame extends JFrame {  // 主窗口类，继承JFrame

    /** 默认提示文字（保留常量以兼容旧引用；实际取值请用 {@link #hintDefault()}）。 */
    public static final String HINT_DEFAULT = "点击棋子走棋；点击提示点落子";  // 公开常量：默认底部提示文字

    /** 【新增】返回当前语言下的默认提示文字。 */
    public static String hintDefault() {  // 公开静态方法：默认提示文案
        return I18n.t("hint.default");    // 按当前语言取文案
    }

    // ---------------- 界面核心组件 ----------------
    private final Board board;                       // 棋盘模型引用，整个界面共享
    private final BoardPanel panel;                  // 棋盘绘制面板
    private final String username;                   // 【合并】当前登录用户名，游客模式为null
    private final UserProfile profile;               // 【新增】当前用户档案（皮肤、设置）

    private final JButton newGameButton;            // 新游戏按钮（控制器绑定事件）
    private final JButton resignButton;             // 认输按钮（控制器绑定事件）
    private final JButton drawButton;               // 和棋按钮（控制器绑定事件）
    private final JButton saveButton;               // 【合并】存档按钮
    private final JButton loadButton;               // 【合并】读档按钮
    private final JButton logoutButton;             // 【合并】退出登录按钮
    private final JButton hallButton;               // 【新增】返回游戏大厅按钮
    private final JButton settingsButton;           // 【新增】设置（齿轮）按钮

    private final JLabel turnLabel;                 // 顶部左侧：当前回合文字标签（控制器刷新）
    private final JLabel stateLabelTop;             // 顶部中间：总体状态文字标签
    private final JLabel statusLabel;               // 侧栏“状态”框里的回合标签
    private final JLabel stateLabel;                // 侧栏“状态”框里的详细状态标签
    private final JLabel lastMoveLabel;             // 底部左侧：上一步棋说明
    private final JLabel hintLabel;                 // 底部右侧：操作提示文字
    private final JTextArea moveLog;                // 走棋记录文本区
    private final JLabel userLabel;                 // 【新增】侧栏用户信息标签
    private final String gameMode;                  // 【新增】对局模式标识：pvp/friend/study
    private final JLabel modeLabel;                 // 【新增】侧栏“状态”框里的对局模式标签

    private final Map<JButton, String> buttonKeys = new LinkedHashMap<>();  // 【新增】按钮 → 文案键
    private final List<JLabel> boxTitles = new ArrayList<>();               // 【新增】信息框标题标签
    private boolean hintIsDefault = true;                                   // 【新增】底部提示是否为默认提示

    /** 【合并】读档成功后的回调（由控制器注册，用来清除残留的选中状态）。 */
    private Runnable loadCallback;                  // 读档成功后要执行的回调对象

    /**
     * 【合并】原有构造方法（游客模式）：用户名传null，等价于无登录。
     */
    public ChessFrame(Board board) {                // 单参数构造方法：创建游客对局窗口
        this(board, null, null);                    // 调用三参数构造方法，用户名与档案都传null
    }

    /**
     * 【合并】带用户名构造（登录/注册用户或记住登录恢复时调用）。
     */
    public ChessFrame(Board board, String username) {  // 双参数构造方法：创建登录用户对局窗口
        this(board, username, null);                   // 档案传null，构造里按用户名自动加载
    }

    /**
     * 【新增】带档案构造：大厅进入对局时调用，可应用棋盘背景与棋子皮肤。
     *
     * @param board    棋盘模型
     * @param username 用户名（游客传null）
     * @param profile  用户档案，传null时按用户名自动加载
     */
    public ChessFrame(Board board, String username, UserProfile profile) {  // 三参数构造方法
        this(board, username, profile, "friend");           // 未指定模式时按“与友对弈”处理
    }

    /**
     * 【新增】带模式构造：大厅四个入口各传一个模式标识，界面据此显示模式名，
     * 控制器据此决定是否启用电脑走棋（人机对战）。
     *
     * @param board    棋盘模型
     * @param username 用户名（游客传null）
     * @param profile  用户档案，传null时按用户名自动加载
     * @param gameMode 对局模式：pvp（人机对战）/ friend（与友对弈）/ study（自由打谱）
     */
    public ChessFrame(Board board, String username, UserProfile profile, String gameMode) {  // 四参数构造方法
        super(I18n.t("chess.title"));                       // 调用父类构造，设置窗口标题
        this.board = board;                                 // 保存棋盘模型
        this.panel = new BoardPanel(board);                 // 创建棋盘面板（XiangQi2木纹美术风格）
        this.username = username;                           // 【合并】保存当前登录用户名（游客为null）
        this.gameMode = (gameMode == null || gameMode.isBlank()) ? "friend" : gameMode;  // 【新增】保存对局模式，缺省按与友对弈
        this.profile = profile != null ? profile           // 【新增】优先使用传入的档案
                : (username == null ? ProfileManager.guestProfile() : ProfileManager.loadOrCreate(username));  // 否则按用户名加载

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  // 【改造】关闭对局窗口回到大厅（不退出程序）

        // ===================== 顶部工具条 =====================
        JPanel topBar = new JPanel(new BorderLayout());  // 顶部工具条，使用边框布局（左中右三段）
        topBar.setBackground(wood());                   // 工具条背景为浅木色
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));  // 工具条四周留白

        turnLabel = new JLabel();                       // 创建顶部回合标签
        turnLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));  // 设置回合标签字体：加粗16号
        turnLabel.setForeground(new Color(122, 84, 50));  // 回合标签文字色：深棕色（木色风格）
        topBar.add(turnLabel, BorderLayout.WEST);       // 回合标签放工具条左侧

        stateLabelTop = new JLabel();                   // 创建顶部中间状态标签
        stateLabelTop.setFont(new Font("微软雅黑", Font.PLAIN, 14));  // 设置状态标签字体：常规14号
        stateLabelTop.setForeground(new Color(160, 90, 40));  // 状态标签文字色：暖棕色
        stateLabelTop.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));  // 【新增】中间状态标签左侧留白，避免和回合文字挤在一起
        topBar.add(stateLabelTop, BorderLayout.CENTER); // 状态标签放工具条中间

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));  // 右侧按钮面板，右对齐、间隔6像素
        actions.setOpaque(false);                       // 按钮面板透明，露出工具条木色背景

        newGameButton = button("btn.newGame");          // 【改造】新游戏按钮（文案走 i18n）
        resignButton = button("btn.resign");            // 认输按钮
        drawButton = button("btn.draw");                // 和棋按钮
        saveButton = button("btn.save");                // 【合并】存档按钮
        loadButton = button("btn.load");                // 【合并】读档按钮
        logoutButton = button("btn.logout");            // 【合并】退出登录按钮
        hallButton = button("btn.hall");                // 【新增】返回大厅按钮
        settingsButton = new JButton("⚙");              // 【新增】设置按钮：齿轮符号
        settingsButton.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 16));  // 齿轮字体稍大
        settingsButton.setBackground(new Color(255, 246, 233));  // 与其它按钮同底色
        settingsButton.setForeground(new Color(122, 84, 50));     // 深棕齿轮
        settingsButton.setFocusPainted(false);                   // 去掉焦点框
        settingsButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));  // 手型鼠标
        settingsButton.setPreferredSize(new Dimension(38, 28));  // 小方块按钮

        actions.add(hallButton);                        // 【新增】大厅按钮
        actions.add(newGameButton);                     // 依次放入按钮面板
        actions.add(resignButton);                      // 认输按钮
        actions.add(drawButton);                        // 和棋按钮
        actions.add(saveButton);                        // 【合并】存档按钮
        actions.add(loadButton);                        // 【合并】读档按钮
        if (username != null) {                         // 【合并】只有登录用户才显示退出登录按钮
            actions.add(logoutButton);                  // 游客模式隐藏退出登录按钮
        }
        actions.add(settingsButton);                    // 【新增】设置齿轮放最右
        topBar.add(actions, BorderLayout.EAST);         // 按钮面板放工具条右侧

        // ===================== 侧栏 =====================
        JPanel sidebar = new JPanel(new GridLayout(0, 1, 0, 8));  // 侧栏面板：单列多行网格布局，行间距8像素
        sidebar.setBackground(wood());                  // 侧栏背景浅木色
        sidebar.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));  // 侧栏四周留白

        // 用户信息框
        JPanel userBox = infoBox("label.user");         // 【改造】创建带标题“用户”的信息框
        userLabel = new JLabel();                       // 创建用户标签
        userLabel.setFont(new Font("微软雅黑", Font.BOLD, 15));  // 用户标签字体：加粗15号
        userLabel.setForeground(new Color(30, 60, 90)); // 用户标签文字色：深蓝灰色
        userBox.add(userLabel);                         // 用户标签放入用户信息框

        // 状态信息框
        JPanel stateBox = infoBox("label.state");       // 【改造】创建带标题“状态”的信息框
        modeLabel = new JLabel();                       // 【新增】对局模式标签
        modeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 模式标签字体：常规13号
        modeLabel.setForeground(new Color(120, 90, 60));  // 模式标签文字色：浅棕
        stateBox.add(modeLabel);                        // 【新增】模式标签放在状态框最上方
        statusLabel = new JLabel();                     // 创建回合状态标签
        statusLabel.setFont(new Font("微软雅黑", Font.BOLD, 15));  // 回合标签字体：加粗15号
        statusLabel.setForeground(new Color(176, 42, 38));  // 回合标签默认红色（红方先行）
        stateBox.add(statusLabel);                      // 回合标签放入状态框
        stateLabel = new JLabel();                      // 创建详细状态标签（将军/进行中/胜负）
        stateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 详细状态标签字体
        stateLabel.setForeground(new Color(90, 120, 90));  // 详细状态标签默认绿色
        stateBox.add(stateLabel);                       // 详细状态标签放入状态框

        // 走棋记录框
        JPanel logBox = infoBox("label.moveLog");       // 【改造】创建带标题“走棋记录”的信息框
        moveLog = new JTextArea(12, 20);                // 创建12行20列的多行文本区
        moveLog.setEditable(false);                     // 走棋记录只读，防止误改
        moveLog.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 走棋记录字体
        moveLog.setLineWrap(true);                      // 超长自动换行
        moveLog.setForeground(new Color(30, 45, 30));   // 走棋记录文字色（深墨绿）
        moveLog.setBackground(new Color(248, 244, 234));// 走棋记录背景色（浅米白）
        JScrollPane scroll = new JScrollPane(moveLog);  // 给走棋记录加滚动条
        scroll.setPreferredSize(new Dimension(240, 250));  // 滚动区域大小
        logBox.add(scroll);                             // 滚动面板放入走棋记录框

        sidebar.add(userBox);                           // 侧栏依次放入用户信息框
        sidebar.add(stateBox);                          // 状态信息框
        sidebar.add(logBox);                            // 走棋记录框

        // ===================== 底部提示条 =====================
        JPanel bottom = new JPanel(new BorderLayout()); // 底部提示条，左右布局
        bottom.setBackground(wood());                   // 底部背景浅木色
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));  // 底部四周留白
        lastMoveLabel = new JLabel();                   // 创建“上一步”标签
        lastMoveLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // “上一步”字体
        lastMoveLabel.setForeground(new Color(122, 84, 50));  // “上一步”文字色深棕
        bottom.add(lastMoveLabel, BorderLayout.WEST);   // “上一步”放底部左侧
        hintLabel = new JLabel();                       // 创建提示标签
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 提示字体
        hintLabel.setForeground(new Color(130, 85, 40));// 提示文字色暖棕
        bottom.add(hintLabel, BorderLayout.EAST);       // 提示放底部右侧

        // ===================== 主布局 =====================
        setLayout(new BorderLayout(8, 8));              // 主窗口边框布局，组件间距8像素
        add(topBar, BorderLayout.NORTH);                // 顶部工具条放北区
        add(panel, BorderLayout.CENTER);                // 棋盘面板放中央
        add(sidebar, BorderLayout.EAST);                // 侧栏放东区
        add(bottom, BorderLayout.SOUTH);                // 底部提示条放南区
        getContentPane().setBackground(wood());         // 内容面板背景木色，整体风格统一

        // ===================== 【合并】存档/读档/退出登录事件（游客模式跳过） =====================
        saveButton.addActionListener(e -> save());      // 【合并】存档按钮点击事件
        loadButton.addActionListener(e -> load());      // 【合并】读档按钮点击事件
        if (username != null) {                         // 【合并】仅登录用户绑定退出登录
            logoutButton.addActionListener(e -> logout());  // 【合并】退出登录点击事件
        }
        hallButton.addActionListener(e -> dispose());   // 【新增】返回大厅：关闭对局窗口，露出后面的大厅
        settingsButton.addActionListener(e -> SettingsPanel.showDialog(this, this.profile));  // 【新增】弹出设置对话框

        panel.applySkin(VisualTheme.board(this.profile.boardId()), VisualTheme.piece(this.profile.pieceId()));  // 【修正】用解析后的档案（构造参数 profile 可能为 null）
        I18n.addListener(() -> {                        // 【新增】语言切换监听
            if (isDisplayable()) {                      // 窗口还在显示
                applyLanguage();                        // 刷新本窗口文案
            }
        });

        initDisplay();                                  // 【合并】初始化回合与状态显示
        applyLanguage();                                // 【新增】初始化全部文案

        pack();                                         // 根据内容自动调整窗口大小
        setLocationRelativeTo(null);                    // 窗口居中显示
    }

    // =====================【合并】初始化显示 =====================

    /** 【合并】构造完成后刷新一次侧栏回合标签，防止显示空白。 */
    private void initDisplay() {                 // 私有方法：初始化回合与状态显示
        refreshTurnStatus();                     // 复用读档后的刷新逻辑（回合/状态/上一步）
    }

    /** 【新增】语言切换后刷新本窗口的所有静态文案（对局状态文字由控制器刷新）。 */
    public void applyLanguage() {                        // 公开方法：刷新文案
        setTitle(I18n.t("chess.title"));                 // 窗口标题
        for (Map.Entry<JButton, String> entry : buttonKeys.entrySet()) {  // 遍历所有带文案键的按钮
            entry.getKey().setText(I18n.t(entry.getValue()));             // 按当前语言重设按钮文字
        }
        settingsButton.setToolTipText(I18n.t("btn.settings"));            // 齿轮按钮的悬浮提示
        hallButton.setToolTipText(I18n.t("btn.hall"));                    // 大厅按钮的悬浮提示
        for (JLabel title : boxTitles) {                                  // 遍历信息框标题
            Object key = title.getClientProperty("i18n.key");             // 取出标题的文案键
            if (key instanceof String text) {                             // 键存在
                title.setText(I18n.t(text));                              // 按当前语言重设标题
            }
        }
        userLabel.setText(username != null                                // 登录用户
                ? I18n.t("label.currentUser", username)                   // 显示当前用户
                : I18n.t("guest.no.feature"));                            // 游客显示提示
        modeLabel.setText(I18n.t("label.mode", I18n.t("home." + gameMode)));  // 【新增】显示当前对局模式名
        if (hintIsDefault) {                                              // 底部当前是默认提示
            hintLabel.setText(hintDefault());                             // 跟着语言一起变
        }
        panel.repaint();                                                  // 重绘棋盘（文字/皮肤可能有变化）
    }

    // =====================【合并】工具方法 =====================

    private static Color wood() {                       // 【合并】静态私有方法：全窗口统一的浅木色
        return new Color(240, 214, 170);                // 返回统一的浅木色背景
    }

    /** 【改造】创建统一样式按钮，并登记文案键以便语言切换时刷新。 */
    private JButton button(String key) {                // 私有方法：按文案键创建按钮
        JButton btn = new JButton(I18n.t(key));         // 用当前语言的文案创建按钮
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 按钮字体
        btn.setBackground(new Color(255, 246, 233));    // 按钮背景米白
        btn.setForeground(new Color(122, 84, 50));       // 按钮文字深棕
        btn.setFocusPainted(false);                     // 去掉焦点边框
        buttonKeys.put(btn, key);                       // 记录文案键，供语言切换时刷新
        return btn;                                     // 返回按钮
    }

    /** 【改造】创建带标题的信息框，标题文案走 i18n 并可随语言刷新。 */
    private JPanel infoBox(String titleKey) {           // 私有方法：创建带标题的信息框
        JPanel box = new JPanel();                      // 创建面板
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));  // 纵向盒布局，内容上下排列
        box.setBackground(new Color(250, 240, 222));    // 信息框背景更浅的米色
        box.setBorder(BorderFactory.createCompoundBorder(  // 双层边框：外边框深棕细线 + 内边框留白
                BorderFactory.createLineBorder(new Color(205, 175, 130)),  // 外层细线边框颜色
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));  // 内层留白补丁
        Box titleRow = Box.createHorizontalBox();       // 创建横向标题条
        JLabel titleLabel = new JLabel(I18n.t(titleKey));  // 按当前语言创建标题文本
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 13));  // 标题字体加粗
        titleLabel.setForeground(new Color(140, 96, 56));  // 标题颜色深棕
        titleLabel.putClientProperty("i18n.key", titleKey);  // 记录文案键，语言切换时刷新
        boxTitles.add(titleLabel);                      // 记入列表
        titleRow.add(titleLabel);                       // 标题放入标题条
        titleRow.add(Box.createHorizontalGlue());       // 标题条右侧弹性空白，让标题左对齐
        box.add(titleRow);                              // 标题条放入信息框顶部
        box.add(Box.createVerticalStrut(6));            // 标题和内容之间留6像素空隙
        return box;                                     // 返回信息框
    }

    // ===================== 对外接口（供 ChessController 使用） =====================

    public JButton getNewGameButton() {                 // 公开方法：返回新游戏按钮
        return newGameButton;                           // 返回按钮对象（控制器绑定事件）
    }

    public JButton getResignButton() {                  // 公开方法：返回认输按钮
        return resignButton;                            // 返回按钮对象
    }

    public JButton getDrawButton() {                    // 公开方法：返回和棋按钮
        return drawButton;                              // 返回按钮对象
    }

    public BoardPanel getBoardPanel() {                 // 公开方法：返回棋盘面板
        return panel;                                   // 返回棋盘面板对象
    }

    /** 【新增】公开方法：返回当前用户档案（控制器需要判断游客、积分等）。 */
    public UserProfile getProfile() {                   // 公开方法：取用户档案
        return profile;                                 // 返回档案对象
    }

    /** 【新增】公开方法：返回当前对局模式（控制器据此决定是否让电脑自动走棋）。 */
    public String getGameMode() {                       // 公开方法：取对局模式
        return gameMode;                                // 返回模式标识：pvp/friend/study
    }

    /** 控制器走棋后更新顶部回合文字（红黑颜色），并同步侧栏“状态”框第一行。 */
    public void setTurnText(String text, Color color) { // 公开方法：设置顶部回合标签文字和颜色
        turnLabel.setText(text);                        // 更新回合标签文字
        turnLabel.setForeground(color);                 // 更新回合标签颜色
        statusLabel.setText(I18n.t(board.isRedTurn() ? "status.turn.red" : "status.turn.black"));  // 【改造】同步侧栏回合标签
        statusLabel.setForeground(board.isRedTurn() ? new Color(176, 42, 38) : new Color(45, 45, 45));  // 【合并】同步侧栏回合颜色
    }

    /** 设置侧栏“状态”框里的详细状态文字（将军/进行中/胜负）。 */
    public void setStateText(String text) {             // 公开方法：设置状态框文字
        stateLabel.setText(text);                       // 更新详细状态标签
        stateLabelTop.setText(text);                    // 顶部中间状态标签同步更新
    }

    /** 设置底部“上一步”文字。 */
    public void setLastMoveText(String text) {          // 公开方法：设置上一步说明文字
        lastMoveLabel.setText(text);                    // 更新上一步标签
    }

    /** 追加一条走棋记录到侧栏棋谱。 */
    public void appendMoveRecord(String record) {       // 公开方法：向走棋记录追加一行
        moveLog.append(record + "\n");                  // 追加记录并换行
    }

    /** 清空走棋记录（新游戏时调用）。 */
    public void clearMoveRecords() {                    // 公开方法：清空走棋记录
        moveLog.setText("");                            // 直接把文本区内容清空
    }

    /** 【合并】注册读档成功后的回调（清除选中状态）。 */
    public void setLoadCallback(Runnable callback) {    // 公开方法：设置读档成功后回调
        this.loadCallback = callback;                   // 保存回调对象
    }

    /** 控制“新游戏/认输/和棋”按钮是否可用（终局后禁用）。 */
    public void setActionButtonsEnabled(boolean enabled) {  // 公开方法：设置动作按钮可用状态
        newGameButton.setEnabled(enabled);              // 新游戏按钮
        resignButton.setEnabled(enabled);               // 认输按钮
        drawButton.setEnabled(enabled);                 // 和棋按钮
    }

    /** 设置底部提示文字（正常提示）。 */
    public void setHint(String text) {                  // 公开方法：设置底部提示文字
        hintLabel.setText(text);                        // 更新提示标签
        hintIsDefault = false;                          // 【新增】标记为非默认提示
    }

    /** 设置底部提示文字（错误/非法操作提示，红色）。 */
    public void setHintError(String text) {             // 公开方法：设置红色错误提示
        hintLabel.setText(text);                        // 更新提示文字
        hintLabel.setForeground(new Color(176, 42, 38));  // 文字颜色改为红色
        hintIsDefault = false;                          // 【新增】标记为非默认提示
    }

    // =====================【合并】用户相关功能 =====================

    private void save() {                               // 【合并】私有方法：存档处理
        if (username == null) {                         // 游客模式没有用户名
            JOptionPane.showMessageDialog(this, I18n.t("msg.guest.noSave"), I18n.t("msg.cannotSave"), JOptionPane.WARNING_MESSAGE);  // 【改造】弹窗提示
            return;                                     // 直接返回
        }
        String result = SaveManager.save(board, username, gameMode);  // 【改造】按对局模式存档：自由打谱与对弈存档分开
        if (result == null) {                           // 保存成功
            JOptionPane.showMessageDialog(this, I18n.t("msg.save.ok"), I18n.t("msg.save.title"), JOptionPane.INFORMATION_MESSAGE);  // 【改造】成功提示
            hintLabel.setText(I18n.t("hint.saved"));    // 【改造】更新底部提示
            hintLabel.setForeground(new Color(90, 130, 90));  // 提示颜色改绿色
            hintIsDefault = false;                      // 【新增】标记为非默认提示
        } else {                                        // 保存失败（返回错误原因）
            JOptionPane.showMessageDialog(this, result, I18n.t("msg.save.fail"), JOptionPane.ERROR_MESSAGE);  // 【改造】弹窗显示原因
        }
    }

    private void load() {                               // 【合并】私有方法：读档处理
        if (username == null) {                         // 游客模式没有用户名
            JOptionPane.showMessageDialog(this, I18n.t("msg.guest.noLoad"), I18n.t("msg.cannotLoad"), JOptionPane.WARNING_MESSAGE);  // 【改造】弹窗提示
            return;                                     // 直接返回
        }
        String result = SaveManager.load(board, username, gameMode);  // 【改造】按对局模式读档：自由打谱只读自己的存档
        if (result == null) {                           // 读档成功
            refreshTurnStatus();                        // 刷新回合与状态显示
            panel.repaint();                            // 重绘棋盘显示恢复的棋子
            if (loadCallback != null) {                 // 控制器注册了读档回调
                loadCallback.run();                     // 通知控制器清除选中状态，避免旧选择残留
            }
            JOptionPane.showMessageDialog(this, I18n.t("msg.load.ok"), I18n.t("msg.load.title"), JOptionPane.INFORMATION_MESSAGE);  // 【改造】成功提示
            hintLabel.setText(I18n.t("hint.loaded"));   // 【改造】更新底部提示
            hintLabel.setForeground(new Color(90, 130, 90));  // 提示颜色改绿色
            hintIsDefault = false;                      // 【新增】标记为非默认提示
        } else {                                        // 读档失败（无存档/损坏/非本人存档）
            JOptionPane.showMessageDialog(this, result, I18n.t("msg.load.fail"), JOptionPane.ERROR_MESSAGE);  // 【改造】弹窗显示原因，程序不崩溃
        }
    }

    private void refreshTurnStatus() {                  // 【合并】私有方法：读档后刷新回合与状态
        statusLabel.setText(I18n.t(board.isRedTurn() ? "status.turn.red" : "status.turn.black"));  // 【改造】根据棋盘回合更新回合标签
        statusLabel.setForeground(board.isRedTurn() ? new Color(176, 42, 38) : new Color(45, 45, 45));  // 红方红色、黑方黑色
        stateLabel.setText(I18n.t("status.playing"));   // 【改造】读档后默认对局进行中
        stateLabelTop.setText(I18n.t("status.playing"));// 顶部状态同步
        turnLabel.setText(I18n.t(board.isRedTurn() ? "turn.red" : "turn.black"));  // 【改造】顶部回合标签同步
        turnLabel.setForeground(board.isRedTurn() ? new Color(176, 42, 38) : new Color(45, 45, 45));  // 回合颜色同步
        lastMoveLabel.setText(I18n.t("lastMove.loaded"));  // 【改造】“上一步”显示读档提示
        moveLog.setText("");                             // 走棋记录清空（存档不保存棋谱）
    }

    /** 【改造】退出登录：清状态、关掉大厅与对局窗口、回到登录页。 */
    private void logout() {                             // 【合并】私有方法：退出登录处理
        int answer = JOptionPane.showConfirmDialog(this,                        // 二次确认
                I18n.t("settings.logout.confirm"),                              // 确认文案
                I18n.t("btn.logout"),                                          // 标题
                JOptionPane.YES_NO_OPTION);                                     // 是/否
        if (answer != JOptionPane.YES_OPTION) {                                 // 用户取消
            return;                                                            // 什么都不做
        }
        File statusFile = new File("login_status.txt"); // 定位登录状态文件（Main写入，用于下次自动登录）
        if (statusFile.exists()) {                      // 文件存在说明有记住的登录状态
            statusFile.delete();                        // 删除登录状态文件，下次启动需重新登录
        }
        for (Window window : Window.getWindows()) {     // 【改造】遍历所有窗口
            if (window.isDisplayable()) {               // 仍在显示
                window.dispose();                       // 关闭（大厅、对局、设置对话框）
            }
        }
        Main.showLoginWindow();                         // 【合并】调回登录窗口（Main提供静态方法）
    }
}
