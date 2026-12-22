package xiangqi.view;

import xiangqi.Main;
import xiangqi.i18n.I18n;
import xiangqi.model.Board;
import xiangqi.model.Move;
import xiangqi.model.SaveManager;
import xiangqi.profile.UserProfile;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 主窗口：上面一条浅粉镶边的欧式横幅，中间是细边框棋盘，右边是信息卡片。
 * 按钮的点击逻辑还是交给控制器，这里只负责摆组件和换颜色。
 */
@SuppressWarnings("serial")
public final class ChessFrame extends JFrame {

    private final Board board;
    private final BoardPanel panel;
    private final String username;
    private final String gameMode;
    private final UserProfile profile;

    private final JButton newGameButton;
    private final JButton resignButton;
    private final JButton drawButton;
    private final JButton saveButton;
    private final JButton loadButton;
    private final JButton logoutButton;
    private final JButton hallButton;
    private final TitleArt titleArt;

    private final JLabel turnLabel;       // 横幅上的回合标签
    private final JLabel stateLabelTop;   // 横幅上的状态标签
    private final JLabel statusLabel;     // 侧栏里的回合文字
    private final JLabel stateLabel;      // 侧栏里的状态文字
    private final JLabel lastMoveLabel;   // 底部：上一步
    private final JLabel hintLabel;       // 底部：操作提示
    private final JTextArea moveLog;      // 走棋记录
    private final PosterStyle.PosterCard userBox;   // 用户卡片
    private final PosterStyle.PosterCard stateBox;  // 状态卡片
    private final PosterStyle.PosterCard logBox;   // 记录/被吃子共用的卡片
    private final JLabel userLabel;       // 用户卡片里的文字
    private final JScrollPane logScroll;           // 同一块滚动区，换里面的内容
    private final CapturedPanel capturedPanel;     // 被吃子展示
    private final PosterStyle.PosterButton movesTab;
    private final PosterStyle.PosterButton capturedTab;
    private final EffectLayer effectLayer;

    private Runnable loadCallback;
    private boolean showingMoves = true;
    private final Runnable languageListener = this::refreshLanguage;
    private final Runnable skinListener = this::refreshSkin;

    public ChessFrame(Board board) {
        this(board, null, "friend", null);
    }

    public ChessFrame(Board board, String username) {
        this(board, username, "friend", null);
    }

    public ChessFrame(Board board, String username, String gameMode) {
        this(board, username, gameMode, null);
    }

    public ChessFrame(Board board, String username, String gameMode, UserProfile profile) {
        super(I18n.t("chess.title"));
        this.board = board;
        this.panel = new BoardPanel(board);
        this.username = username;
        this.profile = profile;
        this.gameMode = gameMode == null || gameMode.isBlank() ? "friend" : gameMode;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // 整个窗口先用一张旧纸背景兜底
        PosterStyle.Backdrop root = new PosterStyle.Backdrop(new BorderLayout(0, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 14, 10, 14));
        setContentPane(root);

        // 吃子/将军特效层盖在内容面板上，平时隐藏
        effectLayer = new EffectLayer();
        setGlassPane(effectLayer);
        effectLayer.setVisible(false);

        // ================= 顶部横幅 =================
        HeaderBar header = new HeaderBar(new BorderLayout(6, 2));
        header.setBorder(BorderFactory.createEmptyBorder(8, 16, 12, 20));

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        titleArt = new TitleArt();
        titleRow.add(titleArt, BorderLayout.WEST);

        // 右边的两个小标签：回合和状态
        JPanel badges = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        badges.setOpaque(false);

        turnLabel = new PosterStyle.Badge("", PosterStyle.PAPER_TINT);
        turnLabel.setFont(PosterStyle.uiFont(Font.BOLD, 14));
        turnLabel.setPreferredSize(new Dimension(230, 36));
        badges.add(turnLabel);

        stateLabelTop = new PosterStyle.Badge("", PosterStyle.PAPER);
        stateLabelTop.setFont(PosterStyle.uiFont(Font.BOLD, 13));
        stateLabelTop.setPreferredSize(new Dimension(172, 34));
        badges.add(stateLabelTop);

        titleRow.add(badges, BorderLayout.EAST);
        header.add(titleRow, BorderLayout.NORTH);

        // 按钮排成一行，靠右放
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        actions.setOpaque(false);

        newGameButton = posterButton(I18n.t("btn.newGame"), PosterStyle.PAPER, 86, 34);
        resignButton = posterButton(I18n.t("btn.resign"), PosterStyle.PAPER_TINT, 72, 34);
        drawButton = posterButton(I18n.t("btn.draw"), PosterStyle.PAPER_TINT, 72, 34);
        saveButton = posterButton(I18n.t("btn.save"), PosterStyle.PAPER_TINT, 96, 34);
        loadButton = posterButton(I18n.t("btn.load"), PosterStyle.RUST, 96, 34);
        logoutButton = posterButton(I18n.t("btn.logout"), PosterStyle.PAPER_TINT, 92, 34);
        hallButton = posterButton(I18n.t("btn.hall"), PosterStyle.PAPER_TINT, 82, 34);

        actions.add(newGameButton);
        actions.add(resignButton);
        actions.add(drawButton);
        actions.add(saveButton);
        actions.add(loadButton);
        if (username != null) {
            actions.add(logoutButton);
        }
        actions.add(hallButton);

        // 对局中也能切换中英文，风格与大厅按钮一致
        actions.add(new LanguageSwitch(76, 34));
        header.add(actions, BorderLayout.SOUTH);

        root.add(header, BorderLayout.NORTH);
        // 横幅到这里就搭好了，下面开始做右侧栏

        // ================= 右侧信息栏 =================
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(266, 0));

        // 用户卡片
        userBox = new PosterStyle.PosterCard(I18n.t("label.user"), "PLAYER", PosterStyle.RUST);
        userBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        userLabel = new JLabel();
        userLabel.setFont(PosterStyle.uiFont(Font.BOLD, 15));
        userLabel.setForeground(PosterStyle.INK);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        // 游客模式还是能下棋的，只是不能存档，所以这里把提示写清楚
        userLabel.setText(username != null ? I18n.t("label.currentUser", username)
                : I18n.t("label.guestNoSave"));
        userBox.add(userLabel);
        lockHeight(userBox);
        sidebar.add(userBox);
        sidebar.add(Box.createVerticalStrut(12));

        // 状态卡片
        stateBox = new PosterStyle.PosterCard(I18n.t("label.state"), "STATUS", PosterStyle.MAROON);
        stateBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusLabel = new JLabel();
        statusLabel.setFont(PosterStyle.uiFont(Font.BOLD, 15));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stateBox.add(statusLabel);
        stateBox.add(Box.createVerticalStrut(4));

        stateLabel = new JLabel();
        stateLabel.setFont(PosterStyle.uiFont(Font.PLAIN, 13));
        stateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        stateBox.add(stateLabel);
        lockHeight(stateBox);
        sidebar.add(stateBox);
        sidebar.add(Box.createVerticalStrut(12));

        // 走棋记录 / 被吃子共用的卡片，高度不固定，剩下的空间都给它
        logBox = new PosterStyle.PosterCard(I18n.t("label.moveLog"), "MOVES", PosterStyle.RUST_DARK);
        logBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        moveLog = new JTextArea(8, 20);
        moveLog.setEditable(false);
        moveLog.setLineWrap(true);
        moveLog.setWrapStyleWord(true);
        moveLog.setFont(PosterStyle.uiFont(Font.PLAIN, 13));
        moveLog.setForeground(PosterStyle.INK);
        moveLog.setBackground(PosterStyle.isMinimalMode() ? PosterStyle.MIN_CARD : PosterStyle.CREAM);
        moveLog.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        capturedPanel = new CapturedPanel(board);

        logScroll = new JScrollPane(moveLog);
        logScroll.setPreferredSize(new Dimension(226, 190));
        logScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        logScroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        PosterStyle.styleScroll(logScroll);
        logScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        // 两个小标签，点了就在走棋记录和被吃子之间切
        movesTab = new PosterStyle.PosterButton(I18n.t("tab.moves"), PosterStyle.RUST, 104, 28);
        capturedTab = new PosterStyle.PosterButton(I18n.t("tab.captured"), PosterStyle.CREAM, 82, 28);
        movesTab.setToolTipText(I18n.t("tip.moves"));
        capturedTab.setToolTipText(I18n.t("tip.captured"));
        movesTab.setActive(true);
        JPanel recordTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        recordTabs.setOpaque(false);
        recordTabs.setAlignmentX(Component.LEFT_ALIGNMENT);
        recordTabs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        recordTabs.add(movesTab);
        recordTabs.add(capturedTab);
        logBox.add(recordTabs);
        logBox.add(Box.createVerticalStrut(6));
        logBox.add(logScroll);
        logBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        sidebar.add(logBox);

        movesTab.addActionListener(e -> showRecordView(true));
        capturedTab.addActionListener(e -> showRecordView(false));

        // 棋盘放中间，侧栏放右边
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);
        body.add(panel, BorderLayout.CENTER);
        body.add(sidebar, BorderLayout.EAST);
        root.add(body, BorderLayout.CENTER);

        // ================= 底部提示条 =================
        FooterBar bottom = new FooterBar(new BorderLayout(12, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(6, 16, 10, 20));

        lastMoveLabel = new JLabel();
        lastMoveLabel.setFont(PosterStyle.uiFont(Font.BOLD, 13));
        lastMoveLabel.setForeground(PosterStyle.INK);
        bottom.add(lastMoveLabel, BorderLayout.WEST);

        hintLabel = new JLabel();
        hintLabel.setFont(PosterStyle.uiFont(Font.PLAIN, 13));
        hintLabel.setForeground(PosterStyle.INK);
        hintLabel.setHorizontalAlignment(JLabel.RIGHT);
        bottom.add(hintLabel, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        // ================= 按钮事件 =================
        saveButton.addActionListener(e -> save());
        loadButton.addActionListener(e -> load());
        if (username != null) {
            logoutButton.addActionListener(e -> logout());
        }
        hallButton.addActionListener(e -> dispose());

        I18n.addListener(languageListener);
        PosterStyle.addSkinListener(skinListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                I18n.removeListener(languageListener);
                PosterStyle.removeSkinListener(skinListener);
            }
        });

        initDisplay();
        pack();
        setLocationRelativeTo(null);
    }

    // ================= 初始化和小工具 =================

    private void initDisplay() {
        refreshTurnStatus();
    }

    /** 皮肤切换后刷新标准组件（主要是走棋记录滚动区）的背景和滚动条。 */
    private void refreshSkin() {
        if (!isDisplayable()) {
            return;
        }
        moveLog.setBackground(PosterStyle.isMinimalMode() ? PosterStyle.MIN_CARD : PosterStyle.CREAM);
        PosterStyle.styleScroll(logScroll);
        repaint();
    }

    /** 语言切换后，刷新本窗口里所有静态文案和自绘标题；对局状态由控制器同步刷新。 */
    private void refreshLanguage() {
        if (!isDisplayable()) {
            return;
        }
        setTitle(I18n.t("chess.title"));
        newGameButton.setText(I18n.t("btn.newGame"));
        resignButton.setText(I18n.t("btn.resign"));
        drawButton.setText(I18n.t("btn.draw"));
        saveButton.setText(I18n.t("btn.save"));
        loadButton.setText(I18n.t("btn.load"));
        logoutButton.setText(I18n.t("btn.logout"));
        hallButton.setText(I18n.t("btn.hall"));

        movesTab.setText(I18n.t("tab.moves"));
        capturedTab.setText(I18n.t("tab.captured"));
        movesTab.setToolTipText(I18n.t("tip.moves"));
        capturedTab.setToolTipText(I18n.t("tip.captured"));

        userBox.setHeader(I18n.t("label.user"), "PLAYER");
        stateBox.setHeader(I18n.t("label.state"), "STATUS");
        logBox.setHeader(I18n.t(showingMoves ? "label.moveLog" : "label.captured"),
                showingMoves ? "MOVES" : "CAPTURED");
        userLabel.setText(username != null
                ? I18n.t("label.currentUser", username)
                : I18n.t("label.guestNoSave"));

        hintLabel.setForeground(PosterStyle.INK);
        hintLabel.setText(I18n.t("hint.default"));
        refreshMoveLog();
        panel.repaint();
        capturedPanel.refresh();
        titleArt.repaint();
    }

    /** 切换语言时把已有棋谱按当前语言重写一遍。 */
    private void refreshMoveLog() {
        StringBuilder text = new StringBuilder();
        List<Move> history = board.history();
        for (int i = 0; i < history.size(); i++) {
            text.append("%3d. %s".formatted(i + 1, I18n.moveText(history.get(i)))).append('\n');
        }
        moveLog.setText(text.toString());
    }

    /** 检查记录、新游戏、认输、和棋这几个按钮用同一个样式。 */
    private static JButton posterButton(String text, Color fill, int width, int height) {
        return new PosterStyle.PosterButton(text, fill, width, height);
    }

    /** 把卡片高度固定住，不让它被 BoxLayout 拉得忽高忽低。 */
    private static void lockHeight(JComponent card) {
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
    }

    // ================= 控制器要调用的方法 =================

    public JButton getNewGameButton() {
        return newGameButton;
    }

    public JButton getResignButton() {
        return resignButton;
    }

    public JButton getDrawButton() {
        return drawButton;
    }

    public BoardPanel getBoardPanel() {
        return panel;
    }

    /** 当前对局模式：pvp / friend / study。 */
    public String getGameMode() {
        return gameMode;
    }

    /** 当前玩家的档案；直接构造窗口（例如测试）时可能为 null。 */
    public UserProfile getProfile() {
        return profile;
    }

    /** 控制器刷新回合时，顶部标签和侧栏第一行一起改。 */
    public void setTurnText(String text, Color color) {
        turnLabel.setText(text);
        turnLabel.setForeground(color);
        statusLabel.setText(I18n.t(board.isRedTurn() ? "status.turn.red" : "status.turn.black"));
        statusLabel.setForeground(board.isRedTurn()
                ? (PosterStyle.isCollageMode() ? PosterStyle.J_ROSE_DARK : PosterStyle.MAROON_DEEP)
                : (PosterStyle.isCollageMode() ? PosterStyle.J_BROWN_DARK : PosterStyle.INK));
    }

    /** 状态文字会在横幅和侧栏各显示一次；normal 表示是否“对局进行中”。 */
    public void setStateText(String text, boolean normal) {
        stateLabel.setText(text);
        stateLabelTop.setText(text);
        // 将军/结束这种状态用深色，普通进行中用偏赭的暗色
        if (PosterStyle.isCollageMode()) {
            stateLabel.setForeground(normal ? PosterStyle.J_OLIVE_DARK : PosterStyle.J_ROSE_DARK);
        } else {
            stateLabel.setForeground(normal ? PosterStyle.RUST_DARK : PosterStyle.MAROON_DEEP);
        }
    }

    public void setLastMoveText(String text) {
        lastMoveLabel.setText(I18n.t("lastMove.prefix", text));
    }

    public void appendMoveRecord(String record) {
        moveLog.append(record + "\n");
        capturedPanel.refresh();
        panel.repaint();
    }

    public void clearMoveRecords() {
        moveLog.setText("");
        capturedPanel.refresh();
    }

    /** 控制器走完一步后调用：有吃子就放吃子特效，有将军就再放将军特效。 */
    public void playMoveEffects(Move move, boolean givesCheck, Runnable afterEffects) {
        List<EffectLayer.Effect> effects = new ArrayList<>();
        if (move != null && move.isCapture()) {
            effects.add(EffectLayer.capture(move.piece()));
        }
        if (givesCheck) {
            effects.add(EffectLayer.check());
        }
        boolean hasEffect = !effects.isEmpty();
        if (hasEffect) {
            panel.setHideGameOver(true);
        }
        Runnable wrapped = () -> {
            if (hasEffect) {
                panel.setHideGameOver(false);
                panel.repaint();
            }
            if (afterEffects != null) {
                afterEffects.run();
            }
        };
        panel.repaint();
        capturedPanel.refresh();
        effectLayer.play(effects, wrapped);
    }

    /** 右侧下半张卡在走棋记录和被吃子之间切换。 */
    private void showRecordView(boolean moves) {
        showingMoves = moves;
        if (moves) {
            logScroll.setViewportView(moveLog);
            logBox.setHeader(I18n.t("label.moveLog"), "MOVES");
        } else {
            capturedPanel.refresh();
            logScroll.setViewportView(capturedPanel);
            logBox.setHeader(I18n.t("label.captured"), "CAPTURED");
        }
        movesTab.setActive(moves);
        capturedTab.setActive(!moves);
        movesTab.setFill(moves ? PosterStyle.RUST : PosterStyle.CREAM);
        capturedTab.setFill(!moves ? PosterStyle.RUST : PosterStyle.CREAM);
        logScroll.getViewport().setViewPosition(new java.awt.Point(0, 0));
        logScroll.revalidate();
        logScroll.repaint();
    }

    public void setLoadCallback(Runnable callback) {
        this.loadCallback = callback;
    }

    /** 终局以后只锁认输和和棋，新游戏要一直能点，不然结算卡片上的提示就白写了。 */
    public void setActionButtonsEnabled(boolean enabled) {
        newGameButton.setEnabled(true);
        resignButton.setEnabled(enabled);
        drawButton.setEnabled(enabled);
    }

    public void setHint(String text) {
        hintLabel.setForeground(PosterStyle.INK);
        hintLabel.setText(text);
    }

    /** 出错提示用红色，和正常提示区分开。 */
    public void setHintError(String text) {
        hintLabel.setForeground(
                PosterStyle.isCollageMode() ? PosterStyle.J_ROSE_DARK : PosterStyle.RED);
        hintLabel.setText(text);
    }

    // ================= 存档 / 读档 / 退出登录 =================

    private void save() {
        if (username == null) {
            PosterDialog.warn(this, I18n.t("msg.guest.noSave"), I18n.t("msg.cannotSave"));
            return;
        }
        String result = SaveManager.save(board, username, gameMode);
        if (result == null) {
            PosterDialog.info(this, I18n.t("msg.save.ok"), I18n.t("msg.save.title"));
            hintLabel.setForeground(
                    PosterStyle.isCollageMode() ? PosterStyle.J_OLIVE_DARK : PosterStyle.MAROON_DEEP);
            hintLabel.setText(I18n.t("hint.saved"));
        } else {
            PosterDialog.error(this, result, I18n.t("msg.save.fail"));
        }
    }

    private void load() {
        if (username == null) {
            PosterDialog.warn(this, I18n.t("msg.guest.noLoad"), I18n.t("msg.cannotLoad"));
            return;
        }
        String result = SaveManager.load(board, username, gameMode);
        if (result == null) {
            refreshTurnStatus();
            panel.repaint();
            if (loadCallback != null) {
                loadCallback.run();
            }
            PosterDialog.info(this, I18n.t("msg.load.ok"), I18n.t("msg.load.title"));
            hintLabel.setForeground(
                    PosterStyle.isCollageMode() ? PosterStyle.J_OLIVE_DARK : PosterStyle.MAROON_DEEP);
            hintLabel.setText(I18n.t("hint.loaded"));
        } else {
            PosterDialog.error(this, result, I18n.t("msg.load.fail"));
        }
    }

    /** 开局或者读档以后，把界面上和回合有关的文字都刷一遍。 */
    private void refreshTurnStatus() {
        statusLabel.setText(I18n.t(board.isRedTurn() ? "status.turn.red" : "status.turn.black"));
        statusLabel.setForeground(board.isRedTurn()
                ? (PosterStyle.isCollageMode() ? PosterStyle.J_ROSE_DARK : PosterStyle.MAROON_DEEP)
                : (PosterStyle.isCollageMode() ? PosterStyle.J_BROWN_DARK : PosterStyle.INK));

        setStateText(I18n.t("status.playing"), true);
        turnLabel.setText(I18n.t(board.isRedTurn() ? "turn.red" : "turn.black"));
        turnLabel.setForeground(board.isRedTurn()
                ? (PosterStyle.isCollageMode() ? PosterStyle.J_ROSE_DARK : PosterStyle.MAROON_DEEP)
                : (PosterStyle.isCollageMode() ? PosterStyle.J_BROWN_DARK : PosterStyle.INK));

        lastMoveLabel.setText(I18n.t("lastMove.prefix", I18n.t("lastMove.none")));
        hintLabel.setForeground(PosterStyle.INK);
        hintLabel.setText(I18n.t("hint.default"));
        moveLog.setText("");
        capturedPanel.refresh();
        panel.repaint();
    }

    private void logout() {
        if (PosterDialog.confirm(this, I18n.t("settings.logout.confirm"), I18n.t("btn.logout"))) {
            Main.logout();
        }
    }

    // ================= 几个自己画的小组件 =================

    /** 顶部深栗色油墨横幅，边上两道浅色镶线，下面垫一层暗影。 */
    private static class HeaderBar extends JPanel {
        HeaderBar(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth() - 6;
            int h = getHeight() - 6;

            if (PosterStyle.isMinimalMode()) {
                g.setColor(PosterStyle.MIN_CARD);
                g.fillRoundRect(0, 0, w, h, 10, 10);
                g.setColor(PosterStyle.MIN_LINE);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, w, h, 10, 10);
                g.dispose();
                return;
            }

            Shape oldClip = g.getClip();
            g.clip(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));

            if (PosterStyle.isCollageMode()) {
                // 手帐背景的横幅改用深牛皮纸/亚麻布质感，不再用栗红油墨
                g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 180));
                g.fillRoundRect(6, 6, w, h, 10, 10);
                g.setPaint(new GradientPaint(0, 0, new Color(0x6C5440),
                        w, h, new Color(0x433326)));
                g.fillRoundRect(0, 0, w, h, 10, 10);

                g.setColor(PosterStyle.alpha(PosterStyle.J_KRAFT_LIGHT, 14));
                g.setStroke(new BasicStroke(1f));
                for (int i = 0; i < w; i += 9) {
                    g.drawLine(i, 0, i, h);
                }
                for (int i = 0; i < h; i += 8) {
                    g.drawLine(0, i, w, i);
                }
            } else {
                // 红白复古背景：原来的深栗色油墨底
                g.setColor(PosterStyle.alpha(PosterStyle.WINE, 190));
                g.fillRoundRect(6, 6, w, h, 10, 10);
                g.setPaint(new GradientPaint(0, 0, new Color(0x652B28),
                        w, h, new Color(0x451A1C)));
                g.fillRoundRect(0, 0, w, h, 10, 10);

                g.setColor(PosterStyle.alpha(PosterStyle.PAPER_TINT, 18));
                g.setStroke(new BasicStroke(1f));
                for (int i = -h; i < w + h; i += 22) {
                    g.drawLine(i, 0, i + h, h);
                }
            }
            PosterStyle.agedTexture(g, w, h, 63, 18);
            PosterStyle.inkWear(g, w, h, 67, 360, 28);
            g.setClip(oldClip);

            // 背景一缝线收边，背景二浅色双线收边
            PosterStyle.paintLightFrame(g, 0, 0, w, h, 10);
            g.dispose();
        }
    }

    /** 横幅左边的标题：背景一剪报字，背景二奶油色描边字。 */
    private static class TitleArt extends JPanel {
        TitleArt() {
            setOpaque(false);
            setPreferredSize(new Dimension(340, 56));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            String heading = I18n.t("art.title");
            String subtitle = "XIANGQI · RENAISSANCE";
            if (PosterStyle.isMinimalMode()) {
                PosterStyle.paintUiText(g, heading, 4, 0, 332, 36,
                        34, Font.BOLD, 0, PosterStyle.MIN_INK, javax.swing.SwingConstants.LEFT);
                PosterStyle.paintEnglishText(g, subtitle, 0, 36, 340, 18,
                        12, Font.BOLD, 1, PosterStyle.MIN_MUTED, javax.swing.SwingConstants.LEFT);
                g.dispose();
                return;
            }
            // 背景一剪报拼贴，背景二换回奶油色描边标题
            if (PosterStyle.isCollageMode()) {
                PosterStyle.ransomText(g, heading, 4, 0, 332, 46, 4101, true);
            } else {
                PosterStyle.paintVintageTitle(g, heading, 4, 0, 332, 46,
                        42, 2, PosterStyle.PAPER, PosterStyle.INK,
                        PosterStyle.RUST, 2, 3);
            }

            // 下面一行英文小字，放在标题正下方
            PosterStyle.paintEnglishText(g, subtitle, 0, 40, 340, 16,
                    12, Font.BOLD, 1, PosterStyle.PAPER_TINT,
                    javax.swing.SwingConstants.CENTER);
            g.dispose();
        }
    }

    /** 底部羊皮纸提示条，也压了一圈深粉细边。 */
    private static class FooterBar extends JPanel {
        FooterBar(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth() - 6;
            int h = getHeight() - 6;
            if (PosterStyle.isMinimalMode()) {
                g.setColor(PosterStyle.MIN_CARD);
                g.fillRoundRect(0, 0, w, h, 8, 8);
                g.setColor(PosterStyle.MIN_LINE);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, w, h, 8, 8);
                g.dispose();
                return;
            }
            if (PosterStyle.isCollageMode()) {
                g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 125));
                g.fillRoundRect(6, 5, w, h, 8, 8);
                g.setColor(PosterStyle.J_PAPER);
                g.fillRoundRect(0, 0, w, h, 8, 8);
            } else {
                g.setColor(PosterStyle.alpha(PosterStyle.MAROON_DEEP, 140));
                g.fillRoundRect(6, 5, w, h, 8, 8);
                g.setColor(PosterStyle.PAPER);
                g.fillRoundRect(0, 0, w, h, 8, 8);
            }
            PosterStyle.paintFineFrame(g, 0, 0, w, h, 8);
            g.dispose();
        }
    }
}
