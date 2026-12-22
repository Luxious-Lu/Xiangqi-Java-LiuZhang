package xiangqi.view;

import xiangqi.Main;
import xiangqi.audio.AudioManager;
import xiangqi.i18n.I18n;
import xiangqi.profile.ProfileManager;
import xiangqi.profile.UserProfile;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * 大厅设置页：页面亮度与音效音量调节，以及退出登录。
 * <p>亮度通过 PosterStyle.Backdrop 上的半透明遮罩实现，
 * 不会占用对局窗口用于吃子/将军特效的 glassPane。</p>
 */
public final class SettingsPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final UserProfile profile;
    private final PosterStyle.PosterCard card;
    private final JLabel brightnessLabel;
    private final JLabel volumeLabel;
    private final JLabel tipLabel;
    private final JSlider brightnessSlider;
    private final JSlider volumeSlider;
    private final PosterStyle.PosterButton logoutButton;

    public SettingsPanel(UserProfile profile) {
        this.profile = profile;
        setLayout(new BorderLayout());
        setOpaque(false);

        card = new PosterStyle.PosterCard(I18n.t("settings.title"), "SETTINGS", PosterStyle.MAROON);
        card.setBorder(BorderFactory.createEmptyBorder(50, 30, 24, 30));

        brightnessLabel = label("", 16, true, PosterStyle.INK);
        brightnessLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(brightnessLabel);
        card.add(Box.createVerticalStrut(6));
        brightnessSlider = new JSlider(40, 100, profile.brightness());
        styleSlider(brightnessSlider);
        card.add(brightnessSlider);
        card.add(Box.createVerticalStrut(22));

        volumeLabel = label("", 16, true, PosterStyle.INK);
        volumeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(volumeLabel);
        card.add(Box.createVerticalStrut(6));
        volumeSlider = new JSlider(0, 100, profile.volume());
        styleSlider(volumeSlider);
        card.add(volumeSlider);
        card.add(Box.createVerticalStrut(18));

        tipLabel = label("", 12, false, PosterStyle.MAROON_DEEP);
        tipLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(tipLabel);
        card.add(Box.createVerticalStrut(18));

        logoutButton = new PosterStyle.PosterButton(I18n.t("btn.logout"),
                PosterStyle.MAROON, 170, 38);
        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(new Dimension(170, 38));
        logoutButton.addActionListener(e -> logout());
        card.add(logoutButton);

        add(card, BorderLayout.NORTH);

        brightnessSlider.addChangeListener(e -> {
            int value = brightnessSlider.getValue();
            profile.setBrightness(value);
            BrightnessManager.setBrightness(value);
            ProfileManager.save(profile);
            refreshTexts();
        });
        volumeSlider.addChangeListener(e -> {
            int value = volumeSlider.getValue();
            profile.setVolume(value);
            AudioManager.setVolume(value);
            ProfileManager.save(profile);
            refreshTexts();
        });

        applyLanguage();
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(PosterStyle.uiFont(bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private static void styleSlider(JSlider slider) {
        slider.setOpaque(false);
        slider.setFocusable(false);
        slider.setPaintTicks(false);
        slider.setPaintLabels(false);
        slider.setForeground(PosterStyle.MAROON_DEEP);
        slider.setPreferredSize(new Dimension(360, 38));
        slider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        slider.setUI(new PosterSliderUI(slider));
    }

    public void applyLanguage() {
        card.setHeader(I18n.t("settings.title"), "SETTINGS");
        refreshTexts();
        card.repaint();
    }

    private void refreshTexts() {
        brightnessLabel.setText(I18n.t("settings.brightnessValue", profile.brightness()));
        volumeLabel.setText(I18n.t("settings.volumeValue", profile.volume()));
        tipLabel.setText(I18n.t("settings.tip"));
        logoutButton.setText(I18n.t("btn.logout"));
    }

    private void logout() {
        if (PosterDialog.confirm(this, I18n.t("settings.logout.confirm"), I18n.t("btn.logout"))) {
            Main.logout();
        }
    }

    /** untitled5 配色的简单滑块：细轨道 + 圆形滑块。 */
    private static final class PosterSliderUI extends BasicSliderUI {

        PosterSliderUI(JSlider slider) {
            super(slider);
        }

        @Override
        public void paintFocus(Graphics g) {
            // 不画系统焦点框
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cy = trackRect.y + trackRect.height / 2;
            int x1 = trackRect.x;
            int x2 = trackRect.x + trackRect.width;
            int thumbX = thumbRect.x + thumbRect.width / 2;

            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(PosterStyle.isMinimalMode()
                    ? PosterStyle.MIN_LINE
                    : PosterStyle.alpha(PosterStyle.MAROON_LIGHT, 160));
            g2.drawLine(x1, cy, x2, cy);
            g2.setColor(PosterStyle.isMinimalMode()
                    ? PosterStyle.MIN_ACCENT : PosterStyle.RUST);
            g2.drawLine(x1, cy, Math.max(x1, thumbX), cy);
            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cx = thumbRect.x + thumbRect.width / 2;
            int cy = thumbRect.y + thumbRect.height / 2;
            int r = 9;
            g2.setColor(PosterStyle.isMinimalMode() ? PosterStyle.MIN_CARD : PosterStyle.PAPER);
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);
            g2.setColor(PosterStyle.isMinimalMode() ? PosterStyle.MIN_ACCENT : PosterStyle.MAROON_DEEP);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - r, cy - r, r * 2, r * 2);
            g2.dispose();
        }
    }
}
