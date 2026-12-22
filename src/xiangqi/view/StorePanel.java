package xiangqi.view;

import xiangqi.i18n.I18n;
import xiangqi.profile.ProfileManager;
import xiangqi.profile.UserProfile;
import xiangqi.store.StoreCatalog;
import xiangqi.store.StoreCategory;
import xiangqi.store.StoreItem;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分商城：分类只保留皮肤、配乐、头像。
 * <p>商城的按钮、卡片、弹窗都复用 untitled5 的 PosterStyle，
 * 皮肤购买后在档案中记录并可通过「装备」立即切换整套风格。</p>
 */
public final class StorePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final String BGM_CREDIT = "Kevin MacLeod (incompetech.com) · CC BY 4.0";

    private final UserProfile profile;
    private final Runnable onChange;
    private final JLabel balanceLabel;
    private final JLabel rulesLabel;
    private final JLabel guestTip;
    private final JPanel body;
    private final List<PosterStyle.PosterButton> tabButtons = new ArrayList<>();
    private StoreCategory category = StoreCategory.SKIN;

    public StorePanel(UserProfile profile, Runnable onChange) {
        this.profile = profile;
        this.onChange = onChange;
        setLayout(new BorderLayout(0, 10));
        setOpaque(false);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        balanceLabel = label("", 16, true, PosterStyle.MAROON_DEEP);
        header.add(balanceLabel, BorderLayout.WEST);
        guestTip = label("", 12, false, PosterStyle.RUST_DARK);
        header.add(guestTip, BorderLayout.EAST);
        north.add(header, BorderLayout.NORTH);

        rulesLabel = label("", 12, false, PosterStyle.RUST_DARK);
        rulesLabel.setBorder(BorderFactory.createEmptyBorder(2, 2, 0, 2));
        north.add(rulesLabel, BorderLayout.CENTER);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tabs.setOpaque(false);
        for (StoreCategory value : StoreCategory.values()) {
            PosterStyle.PosterButton button =
                    new PosterStyle.PosterButton(I18n.t(tabKey(value)), PosterStyle.CREAM, 120, 32);
            button.addActionListener(e -> select(value));
            tabButtons.add(button);
            tabs.add(button);
        }
        north.add(tabs, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        add(body, BorderLayout.CENTER);

        applyLanguage();
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(PosterStyle.uiFont(bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private static String tabKey(StoreCategory category) {
        return switch (category) {
            case SKIN -> "store.cat.skin";
            case BGM -> "store.cat.bgm";
            case AVATAR -> "store.cat.avatar";
        };
    }

    private static String tagOf(StoreCategory category) {
        return switch (category) {
            case SKIN -> "SKIN";
            case BGM -> "BGM";
            case AVATAR -> "AVATAR";
        };
    }

    private static Color accentOf(StoreCategory category) {
        return switch (category) {
            case SKIN -> PosterStyle.RUST;
            case BGM -> PosterStyle.MAROON;
            case AVATAR -> PosterStyle.RUST_DARK;
        };
    }

    /** 切到某个分类。 */
    public void select(StoreCategory value) {
        category = value;
        updateTabs();
        rebuild();
    }

    private void updateTabs() {
        StoreCategory[] values = StoreCategory.values();
        for (int i = 0; i < tabButtons.size(); i++) {
            PosterStyle.PosterButton button = tabButtons.get(i);
            button.setText(I18n.t(tabKey(values[i])));
            boolean active = values[i] == category;
            button.setFill(active ? PosterStyle.RUST : PosterStyle.CREAM);
            button.setActive(active);
        }
    }

    private void rebuild() {
        body.removeAll();
        int columns = category == StoreCategory.AVATAR ? 5 : 3;
        JPanel list = new JPanel(new GridLayout(0, columns, 12, 12));
        list.setOpaque(false);
        list.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        for (StoreItem item : StoreCatalog.byCategory(category)) {
            list.add(itemCard(item));
        }
        JPanel listWrap = new JPanel(new BorderLayout());
        listWrap.setOpaque(false);
        listWrap.add(list, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(listWrap);
        PosterStyle.styleScroll(scroll);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        body.add(scroll, BorderLayout.CENTER);
        body.revalidate();
        body.repaint();
        refreshBalance();
    }

    private JPanel itemCard(StoreItem item) {
        PosterStyle.PosterCard card =
                new PosterStyle.PosterCard(item.name(), tagOf(item.category()), accentOf(item.category()));
        card.setBorder(BorderFactory.createEmptyBorder(50, 16, 14, 18));

        if (item.category() == StoreCategory.AVATAR) {
            card.add(new AvatarPreview(item.id()));
            card.add(Box.createVerticalStrut(8));
        }
        if (item.category() == StoreCategory.BGM) {
            JLabel credit = label(BGM_CREDIT, 11, false, PosterStyle.RUST_DARK);
            credit.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(credit);
            card.add(Box.createVerticalStrut(6));
        }

        JLabel price = label(item.isFree() ? I18n.t("store.free") : I18n.t("store.price", item.price()),
                14, true, item.isFree() ? PosterStyle.RUST_DARK : PosterStyle.MAROON_DEEP);
        price.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(price);
        card.add(Box.createVerticalStrut(8));

        PosterStyle.PosterButton action = actionButton(item);
        action.setAlignmentX(Component.LEFT_ALIGNMENT);
        action.setPreferredSize(new Dimension(110, 30));
        action.setMaximumSize(new Dimension(110, 30));
        card.add(action);
        return card;
    }

    private static final class AvatarPreview extends JComponent {

        private static final long serialVersionUID = 1L;
        private final String avatarId;

        AvatarPreview(String avatarId) {
            this.avatarId = avatarId;
            setOpaque(false);
            setPreferredSize(new Dimension(84, 84));
            setMaximumSize(new Dimension(84, 84));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            IconPainter.avatar(g, 0, 0, Math.min(getWidth(), getHeight()), avatarId);
            g.dispose();
        }
    }

    private PosterStyle.PosterButton actionButton(StoreItem item) {
        boolean owned = profile.owns(item.id());
        boolean equipped = isEquipped(item);
        if (equipped) {
            PosterStyle.PosterButton button =
                    new PosterStyle.PosterButton(I18n.t("store.equipped"), PosterStyle.PAPER_TINT, 110, 30);
            button.setEnabled(false);
            return button;
        }
        if (owned) {
            PosterStyle.PosterButton button =
                    new PosterStyle.PosterButton(I18n.t("store.equip"), PosterStyle.RUST, 110, 30);
            button.addActionListener(e -> {
                ProfileManager.equip(profile, item);
                afterChange();
            });
            return button;
        }
        PosterStyle.PosterButton button =
                new PosterStyle.PosterButton(I18n.t("store.buy"), PosterStyle.MAROON, 110, 30);
        button.addActionListener(e -> {
            if (ProfileManager.buy(profile, item)) {
                PosterDialog.info(this, I18n.t("store.buy.ok", item.name()), I18n.t("store.title"));
                afterChange();
            } else {
                PosterDialog.warn(this, I18n.t("store.not.enough"), I18n.t("store.title"));
            }
        });
        return button;
    }

    private boolean isEquipped(StoreItem item) {
        return switch (item.category()) {
            case SKIN -> item.id().equals(profile.skinId());
            case BGM -> item.id().equals(profile.bgmId());
            case AVATAR -> item.id().equals(profile.avatarId());
        };
    }

    private void afterChange() {
        rebuild();
        if (onChange != null) {
            onChange.run();
        }
    }

    public void refreshBalance() {
        balanceLabel.setText(I18n.t("store.balance", profile.points()));
    }

    public void applyLanguage() {
        guestTip.setText("guest".equals(profile.username()) ? I18n.t("store.guest.tip") : "");
        rulesLabel.setText(I18n.t("points.rule"));
        updateTabs();
        rebuild();
    }
}
