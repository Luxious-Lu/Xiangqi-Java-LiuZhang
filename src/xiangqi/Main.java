package xiangqi;

import xiangqi.audio.AudioManager;
import xiangqi.i18n.I18n;
import xiangqi.profile.ProfileManager;
import xiangqi.profile.UserProfile;
import xiangqi.skin.Skin;
import xiangqi.view.BrightnessManager;
import xiangqi.view.GameHallFrame;
import xiangqi.view.LanguageSwitch;
import xiangqi.view.PosterDialog;
import xiangqi.view.PosterStyle;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;

/**
 * 程序入口。启动时先看上次有没有记住登录，没有就打开登录页。
 * 登录页固定使用基础极简皮肤，登录后由账号档案应用商城装备的皮肤并进入大厅。
 */
public class Main {

    private static final String LOGIN_STATUS_FILE = "login_status.txt";

    // 当前选的模式：login / register / guest，空字符串表示还没选
    private static String selectMode = "";

    public static void main(String[] args) {
        // 界面放在 Swing 自己的事件线程里启动，这是 Swing 的老规矩
        SwingUtilities.invokeLater(() -> {
            String remembered = readLoginStatus();
            if (remembered != null && userExists(remembered)) {
                // 上次登录过，而且是有效用户，直接进入大厅
                enterHall(remembered, null);
            } else {
                showLoginWindow();
            }
        });
    }

    // ================= 登录窗口 =================

    public static void showLoginWindow() {
        // 每次回到登录页都当没选过模式，免得还沿用上一次的选择
        selectMode = "";
        // 登录页没有已登录账号，统一使用基础极简皮肤与默认亮度/音量
        PosterStyle.applySkin(Skin.MINIMAL.id());
        BrightnessManager.setBrightness(100);
        AudioManager.setVolume(70);
        AudioManager.stopAll();

        JFrame loginFrame = new JFrame(I18n.t("login.title"));
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setResizable(false);

        PosterStyle.Backdrop root = new PosterStyle.Backdrop(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(8, 26, 24, 26));
        loginFrame.setContentPane(root);

        // 顶部大标题
        root.add(new LoginTitle(), BorderLayout.NORTH);

        // 中间的表单卡片
        JPanel card = new LoginCard(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        root.add(card, BorderLayout.CENTER);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        c.anchor = GridBagConstraints.WEST;
        int row = 0;

        // ---------------- 模式选择 ----------------
        JLabel modeLabel = new JLabel(I18n.t("login.mode.label"));
        modeLabel.setFont(PosterStyle.uiFont(Font.BOLD, 13));
        modeLabel.setForeground(PosterStyle.INK);
        c.gridy = row++;
        card.add(modeLabel, c);

        PosterStyle.PosterButton btnLoginMode = new PosterStyle.PosterButton(I18n.t("mode.login"), PosterStyle.CREAM, 120, 42);
        PosterStyle.PosterButton btnRegisterMode = new PosterStyle.PosterButton(I18n.t("mode.register"), PosterStyle.CREAM, 120, 42);
        PosterStyle.PosterButton btnGuestMode = new PosterStyle.PosterButton(I18n.t("mode.guest"), PosterStyle.CREAM, 120, 42);
        PosterStyle.PosterButton[] modeButtons = {btnLoginMode, btnRegisterMode, btnGuestMode};

        JPanel modeRow = new JPanel(new GridLayout(1, 3, 8, 0));
        modeRow.setOpaque(false);
        modeRow.add(btnLoginMode);
        modeRow.add(btnRegisterMode);
        modeRow.add(btnGuestMode);
        c.gridy = row++;
        card.add(modeRow, c);

        JLabel modeHint = new JLabel(I18n.t("login.mode.hint"), SwingConstants.CENTER);
        modeHint.setFont(PosterStyle.uiFont(Font.BOLD, 12));
        modeHint.setForeground(PosterStyle.MAROON_DEEP);
        c.gridy = row++;
        card.add(modeHint, c);

        // ---------------- 用户名 ----------------
        JLabel userLabel = new JLabel(I18n.t("label.username"));
        userLabel.setFont(PosterStyle.uiFont(Font.BOLD, 13));
        userLabel.setForeground(PosterStyle.INK);
        c.gridy = row++;
        card.add(userLabel, c);

        JTextField userText = new JTextField();
        userText.setPreferredSize(new Dimension(380, 46));
        PosterStyle.styleField(userText);
        c.gridy = row++;
        card.add(userText, c);

        // ---------------- 密码 ----------------
        JLabel pwdLabel = new JLabel(I18n.t("label.password"));
        pwdLabel.setFont(PosterStyle.uiFont(Font.BOLD, 13));
        pwdLabel.setForeground(PosterStyle.INK);
        c.gridy = row++;
        card.add(pwdLabel, c);

        JPanel pwdRow = new JPanel(new BorderLayout(8, 0));
        pwdRow.setOpaque(false);
        pwdRow.setPreferredSize(new Dimension(380, 46));

        JPasswordField pwdText = new JPasswordField();
        PosterStyle.styleField(pwdText);
        pwdRow.add(pwdText, BorderLayout.CENTER);

        // 这个小按钮用来切换密码明文/密文
        PosterStyle.PosterButton eyeBtn = new PosterStyle.PosterButton(I18n.t("btn.show"), PosterStyle.CREAM, 64, 42);
        pwdRow.add(eyeBtn, BorderLayout.EAST);
        c.gridy = row++;
        card.add(pwdRow, c);

        final boolean[] pwdHidden = {true};
        eyeBtn.addActionListener(e -> {
            pwdHidden[0] = !pwdHidden[0];
            if (pwdHidden[0]) {
                pwdText.setEchoChar('●');
                eyeBtn.setText(I18n.t("btn.show"));
            } else {
                pwdText.setEchoChar((char) 0);
                eyeBtn.setText(I18n.t("btn.hide"));
            }
        });

        // ---------------- 确认按钮 ----------------
        PosterStyle.PosterButton btnConfirm = new PosterStyle.PosterButton(I18n.t("btn.confirm"), PosterStyle.MAROON, 250, 50);
        btnConfirm.setFont(PosterStyle.uiFont(Font.BOLD, 17));
        JPanel confirmRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        confirmRow.setOpaque(false);
        confirmRow.add(btnConfirm);
        c.gridy = row++;
        card.add(confirmRow, c);

        JLabel tip = new JLabel(I18n.t("login.tip"), SwingConstants.CENTER);
        tip.setFont(PosterStyle.uiFont(Font.PLAIN, 12));
        tip.setForeground(PosterStyle.MAROON_DEEP);
        c.gridy = row;
        card.add(tip, c);

        // 点模式按钮的时候，只改选中状态和提示文字，不再弹窗打断
        btnLoginMode.addActionListener(e -> {
            selectMode = "login";
            markMode(modeButtons, btnLoginMode);
            modeHint.setText(I18n.t("login.hint.login"));
        });
        btnRegisterMode.addActionListener(e -> {
            selectMode = "register";
            markMode(modeButtons, btnRegisterMode);
            modeHint.setText(I18n.t("login.hint.register"));
        });
        btnGuestMode.addActionListener(e -> {
            selectMode = "guest";
            markMode(modeButtons, btnGuestMode);
            modeHint.setText(I18n.t("login.hint.guest"));
        });

        // ---------------- 确认按钮的整套逻辑 ----------------
        btnConfirm.addActionListener(e -> {
            String username = userText.getText().trim();
            String password = new String(pwdText.getPassword()).trim();

            // 游客：删掉记住的登录状态，直接进游戏
            if ("guest".equals(selectMode)) {
                File statusFile = new File(LOGIN_STATUS_FILE);
                if (statusFile.exists()) {
                    statusFile.delete();
                }
                enterHall(null, loginFrame);
                return;
            }

            // 登录和注册必须先填账号密码
            if ("login".equals(selectMode) || "register".equals(selectMode)) {
                if (username.isEmpty() || password.isEmpty()) {
                    PosterDialog.warn(loginFrame, I18n.t("msg.empty.account"), I18n.t("dlg.notice"));
                    return;
                }
            }

            // 注册：先查重，再追加到 User.txt
            if ("register".equals(selectMode)) {
                HashSet<String> allUser = new HashSet<>();
                try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) {
                            continue;
                        }
                        String[] parts = line.split(",");
                        if (parts.length == 2) {
                            allUser.add(parts[0].trim());
                        }
                    }
                } catch (IOException ex) {
                    // 文件还不存在，说明还没人注册过，不算错误
                }

                if (allUser.contains(username)) {
                    PosterDialog.warn(loginFrame, I18n.t("msg.user.exists"), I18n.t("dlg.register.fail.title"));
                    return;
                }

                try (BufferedWriter writer = new BufferedWriter(new FileWriter("User.txt", true))) {
                    writer.write(username + "," + password);
                    writer.newLine();
                } catch (IOException ex) {
                    PosterDialog.error(loginFrame, I18n.t("msg.register.fail"), I18n.t("dlg.register.fail.title"));
                    return;
                }

                PosterDialog.info(loginFrame, I18n.t("msg.register.ok"), I18n.t("dlg.register.title"));
                writeLoginStatus(username);
                enterHall(username, loginFrame);
                return;
            }

            // 登录：逐行找有没有对应的用户名和密码
            if ("login".equals(selectMode)) {
                boolean loginSuccess = false;
                try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty()) {
                            continue;
                        }
                        String[] parts = line.split(",");
                        if (parts.length == 2
                                && parts[0].trim().equals(username)
                                && parts[1].trim().equals(password)) {
                            loginSuccess = true;
                            break;
                        }
                    }
                } catch (IOException ex) {
                    PosterDialog.error(loginFrame, I18n.t("msg.read.user.fail"), I18n.t("dlg.login.fail.title"));
                    return;
                }

                if (loginSuccess) {
                    writeLoginStatus(username);
                    enterHall(username, loginFrame);
                } else {
                    PosterDialog.warn(loginFrame, I18n.t("msg.login.fail"), I18n.t("dlg.login.fail.title"));
                }
                return;
            }

            // 走到这里说明连模式都没点
            PosterDialog.warn(loginFrame, I18n.t("msg.choose.mode"), I18n.t("dlg.notice"));
        });

        // 语言切换后，登录页所有控件和提示一起刷新
        Runnable refreshLanguage = () -> {
            if (!loginFrame.isDisplayable()) {
                return;
            }
            loginFrame.setTitle(I18n.t("login.title"));
            modeLabel.setText(I18n.t("login.mode.label"));
            btnLoginMode.setText(I18n.t("mode.login"));
            btnRegisterMode.setText(I18n.t("mode.register"));
            btnGuestMode.setText(I18n.t("mode.guest"));
            modeHint.setText(modeHintText(selectMode));
            userLabel.setText(I18n.t("label.username"));
            pwdLabel.setText(I18n.t("label.password"));
            eyeBtn.setText(I18n.t(pwdHidden[0] ? "btn.show" : "btn.hide"));
            btnConfirm.setText(I18n.t("btn.confirm"));
            tip.setText(I18n.t("login.tip"));
            loginFrame.repaint();
        };
        I18n.addListener(refreshLanguage);
        loginFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                I18n.removeListener(refreshLanguage);
            }
        });

        loginFrame.pack();
        loginFrame.setSize(560, Math.max(680, loginFrame.getHeight()));
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setVisible(true);
    }

    // ================= 登录页用到的小组件 =================

    /** 登录页顶部的欧式标题：背景一剪报字，背景二描边字；左上角是语言按钮。 */
    private static class LoginTitle extends JPanel {
        private static final long serialVersionUID = 1L;

        private final Runnable languageListener = this::refreshLanguage;

        LoginTitle() {
            setOpaque(false);
            setLayout(null);
            setPreferredSize(new Dimension(500, 142));

            // 左上角放中英文切换按钮；风格选择已移到商城，登录页不再提供免费换背景
            LanguageSwitch languageSwitch = new LanguageSwitch(100, 30);
            languageSwitch.setBounds(0, 2, 100, 30);
            add(languageSwitch);

            I18n.addListener(languageListener);
        }

        private void refreshLanguage() {
            if (!isDisplayable()) {
                return;
            }
            repaint();
        }

        @Override
        public void removeNotify() {
            I18n.removeListener(languageListener);
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();

            if (PosterStyle.isMinimalMode()) {
                PosterStyle.paintUiText(g, I18n.t("login.heading"), 26, 38, width - 52, 64,
                        44, Font.BOLD, 0, PosterStyle.MIN_INK, SwingConstants.CENTER);
                g.setColor(PosterStyle.MIN_LINE);
                g.setStroke(new BasicStroke(1f));
                g.drawLine(width / 5, 104, width - width / 5, 104);
                PosterStyle.paintUiText(g, I18n.t("login.subtitle"), 20, 112, width - 40, 24,
                        14, Font.PLAIN, 0, PosterStyle.MIN_MUTED, SwingConstants.CENTER);
                g.dispose();
                return;
            }

            // 顶部一块深色卷边招牌，浅色英文放在中间
            String slogan = "CHINESE CHESS";
            int sloganWidth = PosterStyle.englishTextWidth(g, slogan, 15, Font.BOLD, 0);
            int ribbonW = sloganWidth + 78;
            int ribbonX = (width - ribbonW) / 2;
            int ribbonY = 4;
            int ribbonH = 26;

            if (PosterStyle.isCollageMode()) {
                // 背景一：棕色牛皮纸小标签 + 缝线
                g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 170));
                g.fillRoundRect(ribbonX + 2, ribbonY + 3, ribbonW, ribbonH, 6, 6);
                g.setColor(PosterStyle.J_BROWN);
                g.fillRoundRect(ribbonX, ribbonY, ribbonW, ribbonH, 6, 6);
            } else {
                g.setColor(PosterStyle.alpha(PosterStyle.WINE, 170));
                g.fillRoundRect(ribbonX + 2, ribbonY + 3, ribbonW, ribbonH, ribbonH, ribbonH);
                g.setColor(PosterStyle.WINE);
                g.fillRoundRect(ribbonX, ribbonY, ribbonW, ribbonH, ribbonH, ribbonH);
            }
            PosterStyle.paintLightEdge(g, ribbonX, ribbonY, ribbonW,
                    ribbonH, PosterStyle.isCollageMode() ? 6 : ribbonH);

            PosterStyle.paintEnglishText(g, slogan, ribbonX, ribbonY, ribbonW, ribbonH,
                    15, Font.BOLD, 0,
                    PosterStyle.isCollageMode() ? PosterStyle.J_PAPER_LIGHT : PosterStyle.PAPER_TINT,
                    SwingConstants.CENTER);

            // 背景一：剪报拼贴；背景二：旧式描边大字
            String heading = I18n.t("login.heading");
            if (PosterStyle.isCollageMode()) {
                PosterStyle.ransomText(g, heading, 26, 46, width - 52, 70, 4101, true);
            } else {
                PosterStyle.paintVintageTitle(g, heading, 26, 46, width - 52, 70,
                        64, 4, PosterStyle.PAPER, PosterStyle.MAROON_DEEP,
                        PosterStyle.WINE, 3, 4);
            }

            // 大标题下面一行小字，也用统一字体
            String sub = I18n.t("login.subtitle");
            PosterStyle.paintUiText(g, sub, 20, 118, width - 40, 22,
                    14, Font.BOLD, 0,
                    PosterStyle.isCollageMode() ? PosterStyle.J_BROWN : PosterStyle.MAROON_DEEP,
                    SwingConstants.CENTER);

            g.dispose();
        }
    }

    /** 登录表单外面的奶油色卡片。 */
    private static class LoginCard extends JPanel {
        private static final long serialVersionUID = 1L;

        LoginCard(GridBagLayout layout) {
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

            if (PosterStyle.isCollageMode()) {
                // 背景一：一张旧的空白手帐纸，顶上压一条手撕牛皮纸
                g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 145));
                g.fillRoundRect(6, 7, w, h, 8, 8);
                g.setPaint(new GradientPaint(0, 0, PosterStyle.J_PAPER_LIGHT,
                        0, h, PosterStyle.J_PAPER));
                g.fillRoundRect(0, 0, w, h, 8, 8);
                g.setPaint(null);

                Shape oldClip = g.getClip();
                g.clip(new RoundRectangle2D.Double(0, 0, w, h, 8, 8));
                Path2D strip = new Path2D.Double();
                strip.moveTo(0, 0);
                strip.lineTo(w, 0);
                strip.lineTo(w, 9);
                int teeth = 16;
                for (int i = teeth; i >= 0; i--) {
                    double x = w * i / (double) teeth;
                    double y = 11 + ((i % 2 == 0) ? 3 : -1);
                    strip.lineTo(x, y);
                }
                strip.closePath();
                g.setColor(PosterStyle.J_KRAFT);
                g.fill(strip);
                g.setColor(PosterStyle.alpha(PosterStyle.J_KRAFT_DARK, 180));
                g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0f, new float[]{5f, 4f}, 0f));
                g.drawLine(4, 5, w - 4, 5);
                PosterStyle.agedTexture(g, w, h, 41, 18);
                PosterStyle.inkWear(g, w, 34, 43, 70, 18);
                PosterStyle.agedVignette(g, w, h, 18);
                g.setClip(oldClip);
            } else {
                // 背景二：原来的酒红阴影和羊皮纸卡片
                g.setColor(PosterStyle.MAROON_DEEP);
                g.fillRoundRect(6, 7, w, h, 10, 10);
                g.setPaint(new GradientPaint(0, 0, PosterStyle.PAPER,
                        0, h, PosterStyle.mix(PosterStyle.CREAM, PosterStyle.WINE, 0.06)));
                g.fillRoundRect(0, 0, w, h, 10, 10);
                g.setPaint(null);

                Shape oldClip = g.getClip();
                g.clip(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));
                g.setColor(PosterStyle.MAROON);
                g.fillRect(0, 0, w, 10);
                g.setColor(PosterStyle.MAROON_DEEP);
                g.fillRect(0, 10, w, 1);
                PosterStyle.agedTexture(g, w, h, 41, 20);
                PosterStyle.inkWear(g, w, 40, 43, 90, 22);
                PosterStyle.stippleCorner(g, 2, 2, 1, 1, 110, 6, 3, PosterStyle.alpha(PosterStyle.INK, 28));
                PosterStyle.stippleCorner(g, w - 2, 2, -1, 1, 110, 6, 3, PosterStyle.alpha(PosterStyle.INK, 28));
                PosterStyle.stippleCorner(g, 2, h - 2, 1, -1, 110, 6, 3, PosterStyle.alpha(PosterStyle.INK, 28));
                PosterStyle.stippleCorner(g, w - 2, h - 2, -1, -1, 110, 6, 3, PosterStyle.alpha(PosterStyle.INK, 28));
                PosterStyle.agedVignette(g, w, h, 24);
                g.setClip(oldClip);
            }

            PosterStyle.paintFineFrame(g, 0, 0, w, h, 10);
            g.dispose();
        }
    }

    // ================= 若干工具方法 =================

    /** 根据当前模式生成提示文字，切换语言时复用。 */
    private static String modeHintText(String mode) {
        if ("login".equals(mode)) {
            return I18n.t("login.hint.login");
        }
        if ("register".equals(mode)) {
            return I18n.t("login.hint.register");
        }
        if ("guest".equals(mode)) {
            return I18n.t("login.hint.guest");
        }
        return I18n.t("login.mode.hint");
    }

    /** 三个模式按钮只能选一个：背景一靠下划线，背景二靠按钮底色区分。 */
    private static void markMode(PosterStyle.PosterButton[] buttons,
                                 PosterStyle.PosterButton selected) {
        for (PosterStyle.PosterButton button : buttons) {
            button.setFill(button == selected ? PosterStyle.RUST : PosterStyle.CREAM);
            button.setActive(button == selected);
        }
    }

    /** 进入游戏大厅，并把登录窗口关掉。 */
    private static void enterHall(String username, JFrame loginFrame) {
        UserProfile profile = username == null
                ? ProfileManager.guestProfile()
                : ProfileManager.loadOrCreate(username);
        ProfileManager.applySettings(profile);
        GameHallFrame hall = new GameHallFrame(profile);
        hall.setVisible(true);
        if (loginFrame != null) {
            loginFrame.dispose();
        }
    }

    /** 退出登录：关闭大厅/对局/弹窗，恢复基础极简，再回到登录页。 */
    public static void logout() {
        File statusFile = new File(LOGIN_STATUS_FILE);
        if (statusFile.exists()) {
            statusFile.delete();
        }
        for (Window window : Window.getWindows()) {
            if (window.isDisplayable()) {
                window.dispose();
            }
        }
        PosterStyle.applySkin(Skin.MINIMAL.id());
        showLoginWindow();
    }

    private static void writeLoginStatus(String username) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOGIN_STATUS_FILE))) {
            writer.write(username);
            writer.flush();
        } catch (IOException e) {
            // 记不住就算了，不影响进游戏
        }
    }

    private static String readLoginStatus() {
        File file = new File(LOGIN_STATUS_FILE);
        if (!file.exists()) {
            return null;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line = br.readLine();
            return line == null ? null : line.trim();
        } catch (IOException e) {
            return null;
        }
    }

    private static boolean userExists(String username) {
        try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length == 2 && parts[0].trim().equals(username)) {
                    return true;
                }
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }
}
