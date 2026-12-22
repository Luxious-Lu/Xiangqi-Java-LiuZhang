package xiangqi.view;

import xiangqi.i18n.I18n;
import xiangqi.profile.UserProfile;
import xiangqi.store.StoreCatalog;
import xiangqi.store.StoreItem;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 大厅首页：三张紧凑的模式卡片 + 当前皮肤卡片。
 * <p>卡片全部沿用 untitled5 的 PosterCard/字体/配色。</p>
 */
public final class HomePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final UserProfile profile;
    private final Consumer<String> onOpenGame;
    private final JLabel welcomeLabel;
    private final JLabel tipLabel;
    private final List<ModuleCard> cards = new ArrayList<>();
    private final PosterStyle.PosterCard skinCard;
    private final JLabel skinNameLabel;
    private final JLabel skinHintLabel;
    private final SkinPreview skinPreview;

    public HomePanel(UserProfile profile, Consumer<String> onOpenGame) {
        this.profile = profile;
        this.onOpenGame = onOpenGame;
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        welcomeLabel = label("", 20, true, PosterStyle.INK);
        tipLabel = label("", 13, false, PosterStyle.MAROON_DEEP);
        header.add(welcomeLabel, BorderLayout.NORTH);
        header.add(tipLabel, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        JPanel grid = new JPanel(new GridLayout(1, 3, 18, 18));
        grid.setOpaque(false);
        grid.setPreferredSize(new Dimension(0, 240));
        grid.add(createCard("pvp", "VS COMPUTER", PosterStyle.RUST, "computer"));
        grid.add(createCard("friend", "FRIEND", PosterStyle.MAROON, "friends"));
        grid.add(createCard("study", "STUDY", PosterStyle.RUST_DARK, "book"));
        body.add(grid, BorderLayout.NORTH);

        skinCard = new PosterStyle.PosterCard(I18n.t("home.skinTitle"), "LOOK", PosterStyle.MAROON);
        JPanel skinRow = new JPanel(new BorderLayout(18, 0));
        skinRow.setOpaque(false);
        skinPreview = new SkinPreview();
        skinRow.add(skinPreview, BorderLayout.WEST);

        JPanel skinText = new JPanel();
        skinText.setLayout(new javax.swing.BoxLayout(skinText, javax.swing.BoxLayout.Y_AXIS));
        skinText.setOpaque(false);
        skinNameLabel = label("", 18, true, PosterStyle.INK);
        skinNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        skinHintLabel = label("", 13, false, PosterStyle.MAROON_DEEP);
        skinHintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        skinText.add(skinNameLabel);
        skinText.add(Box.createVerticalStrut(6));
        skinText.add(skinHintLabel);
        skinRow.add(skinText, BorderLayout.CENTER);
        skinRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        skinCard.add(Box.createVerticalGlue());
        skinCard.add(skinRow);
        skinCard.add(Box.createVerticalGlue());
        body.add(skinCard, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
        applyLanguage();
    }

    private ModuleCard createCard(String key, String tag, Color accent, String iconKind) {
        ModuleCard card = new ModuleCard(key, tag, accent, iconKind);
        cards.add(card);
        return card;
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(PosterStyle.uiFont(bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    public void applyLanguage() {
        String name = "guest".equals(profile.username()) ? I18n.t("hall.guest") : profile.username();
        welcomeLabel.setText(I18n.t("home.welcome", name));
        tipLabel.setText(I18n.t("home.tip"));
        for (ModuleCard card : cards) {
            card.applyLanguage();
        }
        skinCard.setHeader(I18n.t("home.skinTitle"), "LOOK");
        skinHintLabel.setText(I18n.t("home.skinHint"));
        refreshSkin();
    }

    /** 商城换肤后刷新当前皮肤卡片。 */
    public void refreshSkin() {
        StoreItem skin = StoreCatalog.byId(profile.skinId());
        skinNameLabel.setText(skin == null ? "" : skin.name());
        skinPreview.repaint();
        repaint();
    }

    /** 卡片整块可点：把鼠标事件装到卡片和它内部的所有子组件上。 */
    private void installClick(Component component, MouseAdapter listener) {
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        component.addMouseListener(listener);
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                installClick(child, listener);
            }
        }
    }

    private final class ModuleCard extends PosterStyle.PosterCard {

        private static final long serialVersionUID = 1L;

        private final String key;
        private final String tag;
        private final JLabel descLabel;
        private final JLabel enterLabel;
        private boolean hovered;

        ModuleCard(String key, String tag, Color accent, String iconKind) {
            super(I18n.t("home." + key), tag, accent);
            this.key = key;
            this.tag = tag;

            JPanel row = new JPanel(new BorderLayout(14, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
            row.add(new ModuleIcon(iconKind), BorderLayout.WEST);
            descLabel = label("", 14, false, PosterStyle.INK);
            descLabel.setVerticalAlignment(JLabel.CENTER);
            row.add(descLabel, BorderLayout.CENTER);
            add(Box.createVerticalGlue());
            add(row);
            add(Box.createVerticalGlue());
            enterLabel = label("", 12, false, PosterStyle.MAROON_DEEP);
            enterLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            add(enterLabel);

            MouseAdapter click = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (onOpenGame != null) {
                        onOpenGame.accept(ModuleCard.this.key);
                    }
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            };
            installClick(this, click);
        }

        void applyLanguage() {
            setHeader(I18n.t("home." + key), tag);
            descLabel.setText(I18n.t("home." + key + ".desc"));
            enterLabel.setText(I18n.t("home.enter"));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (!hovered) {
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(PosterStyle.alpha(
                    PosterStyle.isMinimalMode() ? PosterStyle.MIN_LINE : PosterStyle.CREAM, 80));
            g.fillRoundRect(2, 2, getWidth() - 6, getHeight() - 6, 10, 10);
            g.dispose();
        }
    }

    /** 模式图标：手绘线稿，跟随后海报风格取色。 */
    private static final class ModuleIcon extends JComponent {

        private static final long serialVersionUID = 1L;
        private final String kind;

        ModuleIcon(String kind) {
            this.kind = kind;
            setOpaque(false);
            setPreferredSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = PosterStyle.isMinimalMode() ? PosterStyle.MIN_ACCENT : PosterStyle.MAROON_DEEP;
            int size = Math.min(getWidth(), getHeight()) - 6;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            switch (kind) {
                case "computer" -> IconPainter.computer(g, x, y, size, color);
                case "friends" -> IconPainter.friends(g, x, y, size, color);
                default -> IconPainter.book(g, x, y, size, color);
            }
            g.dispose();
        }
    }

    /** 当前皮肤的小预览。 */
    private static final class SkinPreview extends JComponent {

        private static final long serialVersionUID = 1L;

        SkinPreview() {
            setOpaque(false);
            setPreferredSize(new Dimension(200, 88));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            PosterStyle.paintMiniPreview(g, getWidth(), getHeight());
            g.dispose();
        }
    }
}
