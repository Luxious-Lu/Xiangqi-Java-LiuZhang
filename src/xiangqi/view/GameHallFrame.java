package xiangqi.view;

import xiangqi.audio.AudioManager;
import xiangqi.controller.ChessController;
import xiangqi.i18n.I18n;
import xiangqi.model.Board;
import xiangqi.profile.UserProfile;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * 游戏大厅：沿用 untitled8 的「首页 / 积分商城 / 设置」三页结构，
 * 但所有背景、卡片、按钮都用 untitled5 的 PosterStyle 绘制。
 */
public final class GameHallFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String[] CARD_NAMES = {"home", "store", "settings"};

    private final UserProfile profile;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel nameLabel;
    private final JLabel idLabel;
    private final JLabel pointsLabel;
    private final AvatarView avatarView;
    private final PosterStyle.PosterCard headerCard;
    private final HomePanel homePanel;
    private final StorePanel storePanel;
    private final SettingsPanel settingsPanel;
    private final List<PosterStyle.PosterButton> navButtons = new ArrayList<>();
    private final Runnable languageListener = this::applyLanguage;

    public GameHallFrame(UserProfile profile) {
        super(I18n.t("hall.title"));
        this.profile = profile;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 720);
        setMinimumSize(new Dimension(940, 660));

        PosterStyle.Backdrop root = new PosterStyle.Backdrop(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(8, 16, 10, 16));
        setContentPane(root);

        // ================= 顶部个人信息横幅 =================
        headerCard = new PosterStyle.PosterCard(I18n.t("hall.title"), "HALL", PosterStyle.RUST_DARK);
        JPanel headerRow = new JPanel(new BorderLayout(16, 0));
        headerRow.setOpaque(false);

        JPanel userBox = new JPanel(new BorderLayout(10, 0));
        userBox.setOpaque(false);
        avatarView = new AvatarView();
        userBox.add(avatarView, BorderLayout.WEST);
        JPanel names = new JPanel(new GridLayout(2, 1, 0, 2));
        names.setOpaque(false);
        nameLabel = label("", 18, true, PosterStyle.INK);
        idLabel = label("", 12, false, PosterStyle.MAROON_DEEP);
        names.add(nameLabel);
        names.add(idLabel);
        userBox.add(names, BorderLayout.CENTER);
        headerRow.add(userBox, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 8));
        stats.setOpaque(false);
        pointsLabel = label("", 14, true, PosterStyle.RUST_DARK);
        stats.add(pointsLabel);
        headerRow.add(stats, BorderLayout.CENTER);
        headerRow.add(new LanguageSwitch(86, 28), BorderLayout.EAST);
        headerCard.add(headerRow);
        root.add(headerCard, BorderLayout.NORTH);

        // ================= 中部三个页面 =================
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        homePanel = new HomePanel(profile, this::openGame);
        storePanel = new StorePanel(profile, this::afterStoreChange);
        settingsPanel = new SettingsPanel(profile);
        content.add(homePanel, CARD_NAMES[0]);
        content.add(storePanel, CARD_NAMES[1]);
        content.add(settingsPanel, CARD_NAMES[2]);
        root.add(content, BorderLayout.CENTER);

        // ================= 底部导航 =================
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 4));
        nav.setOpaque(false);
        String[] navKeys = {"nav.home", "nav.store", "nav.settings"};
        for (int i = 0; i < navKeys.length; i++) {
            final int index = i;
            PosterStyle.PosterButton button =
                    new PosterStyle.PosterButton(I18n.t(navKeys[i]), PosterStyle.CREAM, 150, 36);
            button.addActionListener(e -> switchTo(index));
            navButtons.add(button);
            nav.add(button);
        }
        root.add(nav, BorderLayout.SOUTH);

        I18n.addListener(languageListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                I18n.removeListener(languageListener);
            }
        });

        applyLanguage();
        switchTo(0);
        setLocationRelativeTo(null);
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(PosterStyle.uiFont(bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private String displayName() {
        return "guest".equals(profile.username()) ? I18n.t("hall.guest") : profile.username();
    }

    public void refreshHeader() {
        nameLabel.setText(displayName());
        idLabel.setText(I18n.t("hall.id", profile.userId()));
        pointsLabel.setText(I18n.t("hall.points") + " · " + profile.points());
        avatarView.repaint();
    }

    public void applyLanguage() {
        setTitle(I18n.t("hall.title"));
        headerCard.setHeader(I18n.t("hall.title"), "HALL");
        String[] navKeys = {"nav.home", "nav.store", "nav.settings"};
        for (int i = 0; i < navButtons.size(); i++) {
            navButtons.get(i).setText(I18n.t(navKeys[i]));
        }
        refreshHeader();
        homePanel.applyLanguage();
        storePanel.applyLanguage();
        settingsPanel.applyLanguage();
        repaint();
    }

    private void switchTo(int index) {
        cards.show(content, CARD_NAMES[index]);
        for (int i = 0; i < navButtons.size(); i++) {
            PosterStyle.PosterButton button = navButtons.get(i);
            boolean active = i == index;
            button.setFill(active ? PosterStyle.RUST : PosterStyle.CREAM);
            button.setActive(active);
        }
        if (index == 1) {
            storePanel.refreshBalance();
        }
    }

    private void openGame(String mode) {
        String username = "guest".equals(profile.username()) ? null : profile.username();
        if ("study".equals(mode)) {
            SetupFrame setupFrame = new SetupFrame(username, this::openSetupGame);
            setupFrame.setVisible(true);
            setupFrame.setLocationRelativeTo(this);
            return;
        }
        openChessFrame(new Board(), username, mode);
    }

    /** 自由打谱确认/读档后，以摆好的局面进入对局界面（不触发电脑走棋）。 */
    private void openSetupGame(Board board) {
        String username = "guest".equals(profile.username()) ? null : profile.username();
        openChessFrame(board, username, "study");
    }

    /** 统一创建对局窗口，并把大厅档案传入；对局结束/关闭后刷新大厅积分。 */
    private void openChessFrame(Board board, String username, String mode) {
        ChessFrame frame = new ChessFrame(board, username, mode, profile);
        new ChessController(board, frame);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                AudioManager.startBgm();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                AudioManager.stopBgm();
                refreshHeader();
                storePanel.refreshBalance();
            }
        });
        frame.setVisible(true);
        frame.setLocationRelativeTo(this);
    }

    private void afterStoreChange() {
        refreshHeader();
        homePanel.refreshSkin();
    }

    /** 顶部头像：用 IconPainter 手绘。 */
    private final class AvatarView extends JComponent {

        private static final long serialVersionUID = 1L;

        AvatarView() {
            setPreferredSize(new Dimension(50, 50));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            IconPainter.avatar(g, 0, 0, Math.min(getWidth(), getHeight()), profile.avatarId());
            g.dispose();
        }
    }
}
