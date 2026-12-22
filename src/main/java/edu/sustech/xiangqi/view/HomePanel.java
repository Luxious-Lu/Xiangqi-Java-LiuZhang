package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import edu.sustech.xiangqi.i18n.I18n;          // 导入国际化管理器
import edu.sustech.xiangqi.profile.UserProfile;  // 导入用户档案，显示欢迎语

import javax.swing.BorderFactory;   // 边框工厂
import javax.swing.JLabel;          // 文本标签
import javax.swing.JPanel;          // 面板
import javax.swing.SwingConstants;  // 常量：居中对齐
import java.awt.BorderLayout;       // 边框布局
import java.awt.Color;              // 颜色类
import java.awt.Cursor;             // 鼠标指针
import java.awt.Dimension;          // 尺寸
import java.awt.Font;               // 字体
import java.awt.GridBagConstraints; // 网格包约束
import java.awt.GridBagLayout;      // 网格包布局：让卡片横排整体垂直居中
import java.awt.GridLayout;         // 网格布局
import java.awt.Insets;             // 内边距
import java.awt.event.MouseAdapter; // 鼠标适配器
import java.awt.event.MouseEvent;   // 鼠标事件
import java.util.ArrayList;         // 列表实现
import java.util.List;              // 列表接口
import java.util.function.Consumer; // 消费者函数式接口，点击模块时回调

/**
 * 【新增】大厅首页：人机对战、与友对弈、自由打谱三个模块。
 *
 * <p>布局：顶部欢迎区，中部三张等宽卡片横排并整体垂直居中。
 * 每张卡片是「图标在上、标题居中、描述在下」的竖版样式，
 * 点击后通过回调把模块标识交给大厅处理。</p>
 */
public final class HomePanel extends JPanel {  // 大厅首页面板

    private static final long serialVersionUID = 1L;  // 序列化版本号

    private final UserProfile profile;              // 当前用户档案，用于显示欢迎语
    private final Consumer<String> onOpenGame;      // 点击模块的回调，参数是模块标识
    private final JLabel welcomeLabel;              // 欢迎语标签
    private final JLabel tipLabel;                  // 提示标签
    private final List<ModuleCard> cards = new ArrayList<>();  // 模块卡片列表

    /**
     * @param profile    当前用户档案
     * @param onOpenGame 点击某个模块时的回调，参数为 pvp/friend/study
     */
    public HomePanel(UserProfile profile, Consumer<String> onOpenGame) {  // 构造方法
        this.profile = profile;                 // 保存档案
        this.onOpenGame = onOpenGame;           // 保存回调
        setLayout(new BorderLayout(0, 18));     // 上下结构，欢迎区与卡片区留 18 像素间距
        setOpaque(false);                       // 透明，露出大厅木色背景

        // ---------------- 顶部欢迎区 ----------------
        JPanel header = new JPanel(new BorderLayout(0, 6));                 // 欢迎语在上、提示在下
        header.setOpaque(false);                                            // 透明
        header.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));      // 四周留一点白
        welcomeLabel = Theme.label("", 22, true, Theme.BROWN);              // 欢迎语标签（大号加粗）
        tipLabel = Theme.label("", 13, false, Theme.BROWN_LIGHT);           // 提示标签（小号浅色）
        header.add(welcomeLabel, BorderLayout.NORTH);                       // 欢迎语放上面
        header.add(tipLabel, BorderLayout.SOUTH);                           // 提示放下面
        add(header, BorderLayout.NORTH);                                    // 放入顶部

        // ---------------- 中部三张卡片 ----------------
        JPanel center = new JPanel(new GridBagLayout());                    // 用网格包布局做垂直居中
        center.setOpaque(false);                                            // 透明

        JPanel row = new JPanel(new GridLayout(1, 3, 20, 0));               // 一行三列，列间距 20
        row.setOpaque(false);                                               // 透明
        row.setPreferredSize(new Dimension(0, 190));                        // 固定卡片高度，避免被拉满
        row.add(createCard("pvp", "🤖"));      // 人机对战
        row.add(createCard("friend", "👥"));   // 与友对弈
        row.add(createCard("study", "📖"));    // 自由打谱

        GridBagConstraints gc = new GridBagConstraints();                   // 布局约束
        gc.gridx = 0;                                                       // 第 0 列
        gc.gridy = 0;                                                       // 第 0 行
        gc.weightx = 1;                                                     // 水平方向吃满剩余空间
        gc.weighty = 1;                                                     // 垂直方向也参与分配，实现居中
        gc.fill = GridBagConstraints.HORIZONTAL;                            // 横向拉满
        gc.anchor = GridBagConstraints.CENTER;                              // 纵向居中
        gc.insets = new Insets(0, 0, 0, 0);                                 // 无额外外边距
        center.add(row, gc);                                                // 卡片行放入中间
        add(center, BorderLayout.CENTER);                                   // 放入中部

        applyLanguage();                                                    // 初始化文案
    }

    /** 创建一张模块卡片。 */
    private ModuleCard createCard(String key, String emoji) {  // 私有方法：创建卡片
        ModuleCard card = new ModuleCard(key, emoji);          // 新建卡片
        cards.add(card);                                       // 记入列表，便于统一刷新文字
        return card;                                           // 返回卡片
    }

    /** 语言切换后刷新全部文字。 */
    public void applyLanguage() {  // 公开方法：刷新文案
        String name = "guest".equals(profile.username()) ? I18n.t("hall.guest") : profile.username();  // 游客显示“游客”
        welcomeLabel.setText(I18n.t("home.welcome", name));  // 欢迎语
        tipLabel.setText(I18n.t("home.tip"));                // 提示
        for (ModuleCard card : cards) {                      // 遍历全部卡片
            card.applyLanguage();                            // 各自刷新标题与描述
        }
    }

    /**
     * 模块卡片：竖版样式，图标在上、标题居中、描述在下，整张卡片可点击，鼠标悬停有高亮。
     */
    private final class ModuleCard extends JPanel {  // 内部类：模块卡片

        private static final long serialVersionUID = 1L;  // 序列化版本号
        private final String key;                          // 模块标识：pvp/friend/study
        private final JLabel titleLabel;                   // 标题标签
        private final JLabel descLabel;                    // 描述标签
        private final Color normalBg = new Color(252, 244, 230);  // 常态背景
        private final Color hoverBg = new Color(255, 250, 238);   // 悬停背景

        ModuleCard(String key, String emoji) {  // 构造方法
            this.key = key;                     // 保存模块标识
            setLayout(new BorderLayout(0, 10)); // 图标在上、文字在下，间距 10
            setBackground(normalBg);            // 默认背景
            setBorder(BorderFactory.createCompoundBorder(  // 卡片边框
                    BorderFactory.createLineBorder(Theme.LINE, 1, true),  // 圆角细线
                    BorderFactory.createEmptyBorder(24, 20, 24, 20)));   // 内边距
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));   // 鼠标变手型

            JLabel icon = new JLabel(emoji, SwingConstants.CENTER);      // 模块图标（emoji）
            icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 46));    // 大号图标字体
            icon.setPreferredSize(new Dimension(0, 62));                 // 图标区域高度固定
            add(icon, BorderLayout.NORTH);                               // 图标放上方

            JPanel text = new JPanel(new GridLayout(2, 1, 0, 6));         // 文字区两行
            text.setOpaque(false);                                       // 透明
            titleLabel = Theme.label("", 20, true, Theme.BROWN);         // 标题
            titleLabel.setHorizontalAlignment(SwingConstants.CENTER);    // 标题居中
            descLabel = Theme.label("", 13, false, Theme.BROWN_LIGHT);   // 描述
            descLabel.setHorizontalAlignment(SwingConstants.CENTER);     // 描述居中
            text.add(titleLabel);                                        // 标题行
            text.add(descLabel);                                         // 描述行
            add(text, BorderLayout.CENTER);                              // 文字区放中间

            addMouseListener(new MouseAdapter() {  // 鼠标交互
                @Override
                public void mouseEntered(MouseEvent e) {  // 鼠标进入
                    setBackground(hoverBg);               // 提亮背景
                    repaint();                            // 重绘
                }

                @Override
                public void mouseExited(MouseEvent e) {   // 鼠标离开
                    setBackground(normalBg);              // 恢复背景
                    repaint();                            // 重绘
                }

                @Override
                public void mouseClicked(MouseEvent e) {  // 点击卡片
                    if (onOpenGame != null) {             // 回调存在
                        onOpenGame.accept(key);           // 通知大厅打开对应模式
                    }
                }
            });
        }

        /** 刷新卡片文字。 */
        void applyLanguage() {  // 包内方法：刷新文案
            titleLabel.setText(I18n.t("home." + key));           // 标题：home.pvp 等
            descLabel.setText(I18n.t("home." + key + ".desc"));  // 描述：home.pvp.desc 等
        }
    }
}
