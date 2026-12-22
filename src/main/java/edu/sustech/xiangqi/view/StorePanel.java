package edu.sustech.xiangqi.view;  // 声明包：视图层，负责界面显示

import edu.sustech.xiangqi.i18n.I18n;                // 导入国际化管理器
import edu.sustech.xiangqi.profile.ProfileManager;  // 导入档案管理器，执行兑换与装备
import edu.sustech.xiangqi.profile.UserProfile;     // 导入用户档案
import edu.sustech.xiangqi.store.StoreCatalog;      // 导入商品目录
import edu.sustech.xiangqi.store.StoreCategory;     // 导入商品分类
import edu.sustech.xiangqi.store.StoreItem;         // 导入商品模型

import javax.swing.BorderFactory;  // 边框工厂
import javax.swing.JButton;        // 按钮
import javax.swing.JLabel;         // 标签
import javax.swing.JOptionPane;    // 弹窗
import javax.swing.JPanel;         // 面板
import javax.swing.JScrollPane;    // 滚动面板
import javax.swing.JTabbedPane;    // 选项卡面板
import javax.swing.SwingConstants; // 对齐常量
import java.awt.BorderLayout;      // 边框布局
import java.awt.Color;             // 颜色类
import java.awt.Dimension;         // 尺寸
import java.awt.FlowLayout;        // 流式布局
import java.awt.Font;              // 字体
import java.awt.GridLayout;        // 网格布局

/**
 * 【新增】积分商城：用积分兑换棋盘背景、配乐、棋子皮肤、音效、头像。
 *
 * <p>顶部显示积分余额；下面按分类分页；每件商品一张卡片，
 * 未拥有显示“兑换”，已拥有显示“装备”，正在使用显示“已装备”。</p>
 */
public final class StorePanel extends JPanel {  // 积分商城面板

    private static final long serialVersionUID = 1L;  // 序列化版本号

    private final UserProfile profile;   // 当前用户档案
    private final Runnable onChange;     // 兑换/装备后的回调（大厅刷新积分显示）
    private final JLabel balanceLabel;   // 积分余额标签
    private final JPanel body;           // 商城主体（每次刷新重建）
    private final JLabel guestTip;       // 游客提示

    /**
     * @param profile  当前用户档案
     * @param onChange 兑换或装备成功后触发的回调
     */
    public StorePanel(UserProfile profile, Runnable onChange) {  // 构造方法
        this.profile = profile;             // 保存档案
        this.onChange = onChange;           // 保存回调
        setLayout(new BorderLayout(0, 10)); // 上下结构
        setOpaque(false);                   // 透明

        JPanel header = new JPanel(new BorderLayout());  // 顶部信息区
        header.setOpaque(false);                         // 透明
        balanceLabel = Theme.label("", 16, true, Theme.RED);  // 积分余额（红色醒目）
        header.add(balanceLabel, BorderLayout.WEST);          // 余额放左
        guestTip = Theme.label("", 12, false, Theme.BROWN_LIGHT);  // 游客提示
        header.add(guestTip, BorderLayout.EAST);              // 提示放右
        add(header, BorderLayout.NORTH);                      // 放入顶部

        body = new JPanel(new BorderLayout());  // 商城主体
        body.setOpaque(false);                  // 透明
        add(body, BorderLayout.CENTER);         // 放入中间

        rebuild();        // 首次构建商品列表
        applyLanguage();  // 初始化文案
    }

    /** 重建商品区（兑换后积分与状态会变，直接整体重建最省事）。 */
    private void rebuild() {  // 私有方法：重建商城内容
        body.removeAll();                                       // 清空旧内容
        JTabbedPane tabs = new JTabbedPane();                    // 分类选项卡
        tabs.setFont(new Font("微软雅黑", Font.PLAIN, 13));        // 选项卡字体
        tabs.addTab(I18n.t("store.cat.board"), scrollOf(StoreCategory.BOARD));    // 棋盘背景页
        tabs.addTab(I18n.t("store.cat.piece"), scrollOf(StoreCategory.PIECE));    // 棋子皮肤页
        tabs.addTab(I18n.t("store.cat.bgm"), scrollOf(StoreCategory.BGM));        // 配乐页
        tabs.addTab(I18n.t("store.cat.sfx"), scrollOf(StoreCategory.SFX));        // 音效页
        tabs.addTab(I18n.t("store.cat.avatar"), scrollOf(StoreCategory.AVATAR));  // 头像页
        body.add(tabs, BorderLayout.CENTER);                     // 放入主体
        body.revalidate();                                       // 重新布局
        body.repaint();                                          // 重绘
        refreshBalance();                                        // 刷新余额文字
    }

    /** 把某个分类的商品装进可滚动面板。 */
    private JScrollPane scrollOf(StoreCategory category) {  // 私有方法：生成分类页
        JPanel list = new JPanel(new GridLayout(0, 3, 12, 12));  // 每行3张卡片
        list.setBackground(Theme.WOOD_LIGHT);                     // 浅木色底
        list.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));  // 四周留白
        for (StoreItem item : StoreCatalog.byCategory(category)) {  // 遍历该分类商品
            list.add(itemCard(item));                               // 添加商品卡片
        }
        JScrollPane scroll = new JScrollPane(list);  // 外层滚动
        scroll.getVerticalScrollBar().setUnitIncrement(16);  // 滚动步长
        scroll.setBorder(null);                              // 去掉边框
        return scroll;                                       // 返回滚动面板
    }

    /** 单件商品卡片。 */
    private JPanel itemCard(StoreItem item) {  // 私有方法：生成商品卡片
        JPanel card = new JPanel(new BorderLayout(0, 6));  // 上下结构
        card.setBackground(Theme.CARD);                     // 卡片底色
        card.setBorder(BorderFactory.createCompoundBorder(   // 卡片边框
                BorderFactory.createLineBorder(Theme.LINE, 1, true),  // 细线
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));    // 内边距

        JLabel name = Theme.label(item.name(), 14, true, Theme.BROWN);  // 商品名
        name.setHorizontalAlignment(SwingConstants.CENTER);             // 居中
        card.add(name, BorderLayout.NORTH);                             // 名称放顶部

        JLabel price = Theme.label(item.isFree() ? I18n.t("store.free") : I18n.t("store.price", item.price()),  // 价格文字
                12, false, item.isFree() ? Theme.GREEN : Theme.RED);    // 免费绿色、收费红色
        price.setHorizontalAlignment(SwingConstants.CENTER);            // 居中
        card.add(price, BorderLayout.CENTER);                           // 价格放中间

        card.add(actionButton(item), BorderLayout.SOUTH);               // 操作按钮放底部
        return card;                                                    // 返回卡片
    }

    /** 根据拥有/装备状态生成“兑换 / 装备 / 已装备”按钮。 */
    private JButton actionButton(StoreItem item) {  // 私有方法：生成操作按钮
        boolean owned = profile.owns(item.id());    // 是否已拥有
        boolean equipped = isEquipped(item);        // 是否正在使用
        JButton button;                             // 按钮变量
        if (equipped) {                             // 正在使用
            button = Theme.button(I18n.t("store.equipped"));  // 已装备
            button.setEnabled(false);                          // 不可再点
        } else if (owned) {                         // 已拥有但未装备
            button = Theme.button(I18n.t("store.equip"));      // 装备按钮
            button.addActionListener(e -> {                     // 点击装备
                ProfileManager.equip(profile, item);            // 切换装备并保存
                afterChange();                                  // 通知大厅刷新
            });
        } else {                                    // 还没拥有
            button = Theme.button(I18n.t("store.buy"));        // 兑换按钮
            button.addActionListener(e -> {                     // 点击兑换
                if (ProfileManager.buy(profile, item)) {        // 积分足够，扣分成功
                    JOptionPane.showMessageDialog(this, I18n.t("store.buy.ok", item.name()));  // 成功提示
                    afterChange();                              // 通知大厅刷新
                } else {                                        // 积分不足
                    JOptionPane.showMessageDialog(this, I18n.t("store.not.enough"),  // 提示
                            I18n.t("store.title"), JOptionPane.WARNING_MESSAGE);     // 警告样式
                }
            });
        }
        button.setPreferredSize(new Dimension(96, 28));  // 按钮尺寸统一
        return button;                                   // 返回按钮
    }

    /** 判断某商品是否正在使用。 */
    private boolean isEquipped(StoreItem item) {  // 私有方法：是否已装备
        return switch (item.category()) {          // 按分类比较当前装备ID
            case BOARD -> item.id().equals(profile.boardId());    // 棋盘背景
            case PIECE -> item.id().equals(profile.pieceId());    // 棋子皮肤
            case BGM -> item.id().equals(profile.bgmId());        // 配乐
            case SFX -> item.id().equals(profile.sfxId());        // 音效
            case AVATAR -> item.id().equals(profile.avatarId());  // 头像
        };
    }

    /** 兑换或装备后的统一处理：重建商城、刷新余额、通知大厅。 */
    private void afterChange() {  // 私有方法：状态变更处理
        rebuild();                // 重建商品列表（状态文字变化）
        if (onChange != null) {   // 回调存在
            onChange.run();       // 通知大厅刷新积分与头像
        }
    }

    /** 刷新积分余额文字。 */
    private void refreshBalance() {  // 私有方法：刷新余额
        balanceLabel.setText(I18n.t("store.balance", profile.points()));  // 显示当前积分
    }

    /** 语言切换后刷新商城文字（选项卡与商品卡片整体重建）。 */
    public void applyLanguage() {  // 公开方法：刷新文案
        guestTip.setText("guest".equals(profile.username()) ? I18n.t("store.guest.tip") : "");  // 游客提示
        rebuild();                 // 重建以刷新所有文案
    }
}
