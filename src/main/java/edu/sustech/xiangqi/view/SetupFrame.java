package edu.sustech.xiangqi.view;  // 声明本类所在的包：视图层

import edu.sustech.xiangqi.i18n.I18n;            // 国际化管理器，按钮与提示文案
import edu.sustech.xiangqi.model.Board;         // 棋盘模型，确认后把局面交给对局界面
import edu.sustech.xiangqi.model.SaveManager;   // 【新增】存档管理，王者归来读自由打谱自己的存档

import javax.swing.BorderFactory;   // 边框工厂，给面板加内边距
import javax.swing.JButton;         // 按钮组件
import javax.swing.JFrame;          // 窗口基类
import javax.swing.JLabel;          // 文本标签
import javax.swing.JOptionPane;     // 轻量弹窗，撤回/确认/读档的提示
import javax.swing.JPanel;          // 面板组件
import java.awt.BorderLayout;       // 边框布局
import java.awt.Color;              // 颜色类
import java.awt.FlowLayout;         // 流式布局，按钮横排
import java.awt.Font;               // 字体类
import java.awt.GraphicsEnvironment; // 取屏幕可用区域，避免窗口高出屏幕
import java.awt.Rectangle;          // 屏幕可用区域矩形
import java.util.function.Consumer; // 消费者函数式接口，确认后回调

/**
 * 【新增】自由打谱窗口：上方黑方棋子托盘、下方红方棋子托盘、中间空棋盘。
 *
 * <p>与对局窗口分开实现，避免摆谱时的任意局面被 {@code Board} 的胜负判定干扰。
 * 棋子总数固定每方 16 枚，只在“托盘”和“棋盘”之间移动，不会凭空增加或消失。</p>
 *
 * <p>顶部按钮：撤回（回到上一步）、清空棋盘、王者归来（读自由打谱存档）、确认（把局面交给对局界面）、返回大厅。</p>
 */
public final class SetupFrame extends JFrame {  // 摆谱窗口

    private static final long serialVersionUID = 1L;  // 序列化版本号，消除警告

    private final SetupPanel canvas;           // 中间摆谱画布
    private final JLabel titleLabel;           // 顶部标题
    private final JLabel countLabel;           // 顶部已摆放数量
    private final JLabel hintLabel;            // 底部操作提示
    private final JButton undoButton;          // 【新增】撤回按钮
    private final JButton clearButton;         // 清空棋盘按钮
    private final JButton loadButton;          // 【新增】王者归来按钮：读自由打谱存档
    private final JButton confirmButton;       // 【新增】确认按钮
    private final JButton hallButton;          // 返回大厅按钮
    private final String username;             // 【新增】当前登录用户名（游客为 null），决定存档文件
    private final Consumer<Board> onConfirm;   // 【新增】确认后的回调，参数是摆好的棋盘

    /** 无参构造：只摆谱、不接管确认结果、不能读档。 */
    public SetupFrame() {                                  // 无参构造
        this(null, null);                                  // 转交带参构造
    }

    /** 兼容构造：只接管确认回调，游客身份。 */
    public SetupFrame(Consumer<Board> onConfirm) {         // 兼容旧调用
        this(null, onConfirm);                             // 转交带参构造
    }

    /**
     * 带参构造：搭好顶部工具条、中间画布、底部提示。
     *
     * @param username  当前登录用户名，游客传 null（读档会提示无法读档）
     * @param onConfirm 点击“确认”或读档成功后回调，参数是棋盘；传 null 表示不进入对局
     */
    public SetupFrame(String username, Consumer<Board> onConfirm) {  // 带参构造
        super(I18n.t("setup.title"));                      // 窗口标题走 i18n
        this.username = username;                          // 保存用户名，用于定位自由打谱存档
        this.onConfirm = onConfirm;                        // 保存确认回调
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);  // 关闭只关本窗口，不影响大厅

        canvas = new SetupPanel();                         // 创建摆谱画布
        canvas.setOnPlacementChange(this::refreshCount);   // 棋盘变化时刷新“已摆放 N 枚”与撤回按钮状态

        JPanel topBar = new JPanel(new BorderLayout());    // 顶部工具条
        topBar.setBackground(wood());                      // 浅木色背景
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));  // 四周留白

        JPanel titleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));  // 标题区
        titleBox.setOpaque(false);                         // 透明，露出木色
        titleLabel = new JLabel(I18n.t("setup.title"));    // 标题文字
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 17));  // 标题字体
        titleLabel.setForeground(new Color(122, 84, 50));  // 深棕色
        countLabel = new JLabel();                         // 已摆放数量
        countLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 小字
        countLabel.setForeground(new Color(160, 115, 75)); // 浅棕色
        titleBox.add(titleLabel);                          // 加标题
        titleBox.add(countLabel);                          // 加数量
        topBar.add(titleBox, BorderLayout.WEST);           // 标题区放左侧

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));  // 右侧按钮区
        actions.setOpaque(false);                          // 透明
        undoButton = button("setup.undo");                 // 【新增】撤回按钮
        clearButton = button("setup.clear");               // 清空棋盘按钮
        loadButton = button("setup.load");                 // 【新增】王者归来按钮
        confirmButton = primaryButton("setup.confirm");    // 【新增】确认按钮（深棕底，主操作）
        hallButton = button("setup.back");                 // 返回大厅按钮
        actions.add(undoButton);                           // 加撤回按钮
        actions.add(clearButton);                          // 加清空按钮
        actions.add(loadButton);                           // 加王者归来按钮
        actions.add(confirmButton);                        // 加确认按钮
        actions.add(hallButton);                           // 加返回按钮
        topBar.add(actions, BorderLayout.EAST);            // 按钮区放右侧

        JPanel bottom = new JPanel(new BorderLayout());     // 底部提示条
        bottom.setBackground(wood());                      // 浅木色
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));  // 留白
        hintLabel = new JLabel(I18n.t("setup.hint"));      // 操作提示文字
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 提示字体
        hintLabel.setForeground(new Color(130, 85, 40));   // 暖棕色
        bottom.add(hintLabel, BorderLayout.WEST);          // 提示放左侧

        setLayout(new BorderLayout());                     // 主窗口边框布局
        add(topBar, BorderLayout.NORTH);                   // 顶部工具条
        add(canvas, BorderLayout.CENTER);                  // 中间画布
        add(bottom, BorderLayout.SOUTH);                   // 底部提示
        getContentPane().setBackground(wood());            // 内容面板木色

        undoButton.addActionListener(e -> undo());         // 【新增】撤回：恢复上一步
        clearButton.addActionListener(e -> canvas.clearBoard());  // 清空：所有棋子回托盘
        loadButton.addActionListener(e -> loadSave());     // 【新增】王者归来：读自由打谱存档直接开局
        confirmButton.addActionListener(e -> confirm());   // 【新增】确认：把局面交给对局界面
        hallButton.addActionListener(e -> dispose());      // 返回大厅：关闭本窗口

        I18n.addListener(() -> {                           // 语言切换监听
            if (isDisplayable()) {                         // 窗口还在显示
                applyLanguage();                           // 刷新文案
            }
        });

        applyLanguage();                                   // 初始化文案
        refreshCount();                                    // 初始化数量显示
        pack();                                            // 按内容调整窗口大小
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();  // 屏幕可用区域（不含任务栏）
        int width = Math.min(getWidth(), usable.width);    // 宽度不超过可用宽度
        int height = Math.min(getHeight(), usable.height); // 高度不超过可用高度，小屏上画布会被压矮但布局自适应
        setSize(width, height);                            // 应用限制后的尺寸
        setLocation(usable.x + (usable.width - width) / 2, usable.y + (usable.height - height) / 2);  // 在可用区域内居中
    }

    /** 【新增】撤回上一步；没有可撤回的操作时给出提示。 */
    private void undo() {                                  // 私有方法：撤回
        if (!canvas.undo()) {                              // 撤回失败
            JOptionPane.showMessageDialog(this, I18n.t("setup.nothingToUndo"),  // 提示没有可撤回的步骤
                    I18n.t("setup.title"), JOptionPane.INFORMATION_MESSAGE);   // 标题与类型
        }
    }

    /** 【新增】王者归来：读取自由打谱存档，直接进入棋盘对弈界面。 */
    private void loadSave() {                              // 私有方法：读自由打谱存档
        if (username == null) {                            // 游客没有自己的存档
            JOptionPane.showMessageDialog(this, I18n.t("msg.guest.noLoad"),     // 提示游客无法读档
                    I18n.t("msg.cannotLoad"), JOptionPane.WARNING_MESSAGE);     // 标题与类型
            return;                                        // 留在摆谱界面
        }
        Board board = new Board();                         // 新建棋盘用来承载存档局面
        String result = SaveManager.load(board, username, "study");  // 只读自由打谱自己的存档，绝不碰对弈存档
        if (result != null) {                              // 读档失败（没有存档、已损坏等）
            JOptionPane.showMessageDialog(this, result, I18n.t("msg.load.fail"), JOptionPane.ERROR_MESSAGE);  // 弹出失败原因
            return;                                        // 留在摆谱界面
        }
        dispose();                                         // 关闭摆谱窗口
        if (onConfirm != null) {                           // 有回调才继续
            onConfirm.accept(board);                       // 直接进入棋盘对弈界面
        }
    }

    /** 【新增】确认局面：双方将帅齐全才允许进入对局，随后关闭本窗口并回调。 */
    private void confirm() {                               // 私有方法：确认
        if (!canvas.hasBothGenerals()) {                   // 红黑将帅没摆全
            JOptionPane.showMessageDialog(this, I18n.t("setup.needGenerals"),  // 提示补齐将帅
                    I18n.t("setup.title"), JOptionPane.WARNING_MESSAGE);       // 警告类型
            return;                                        // 不进入对局
        }
        Board board = canvas.toBoard();                    // 把摆好的局面导出成棋盘
        dispose();                                         // 关闭摆谱窗口
        if (onConfirm != null) {                           // 有回调才继续
            onConfirm.accept(board);                       // 交给大厅打开对局界面
        }
    }

    /** 刷新顶部“已摆放 N 枚”文字，并同步撤回按钮可用状态。 */
    private void refreshCount() {                          // 私有方法：刷新数量
        countLabel.setText(I18n.t("setup.count", canvas.placedCount()));  // 按当前语言拼数量
        undoButton.setEnabled(canvas.undoDepth() > 0);     // 【新增】有可撤回步骤才可点击
    }

    /** 语言切换后刷新本窗口所有静态文案。 */
    private void applyLanguage() {                         // 私有方法：刷新文案
        setTitle(I18n.t("setup.title"));                   // 窗口标题
        titleLabel.setText(I18n.t("setup.title"));         // 顶部标题
        undoButton.setText(I18n.t("setup.undo"));          // 【新增】撤回按钮
        clearButton.setText(I18n.t("setup.clear"));        // 清空按钮
        loadButton.setText(I18n.t("setup.load"));          // 【新增】王者归来按钮
        confirmButton.setText(I18n.t("setup.confirm"));    // 【新增】确认按钮
        hallButton.setText(I18n.t("setup.back"));          // 返回按钮
        hintLabel.setText(I18n.t("setup.hint"));           // 底部提示
        refreshCount();                                    // 数量文字与按钮状态
    }

    /** 统一风格按钮：米白底、深棕字。 */
    private static JButton button(String key) {            // 私有方法：创建按钮
        JButton btn = new JButton(I18n.t(key));            // 按当前语言取文案
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 13)); // 按钮字体
        btn.setBackground(new Color(255, 246, 233));       // 米白背景
        btn.setForeground(new Color(122, 84, 50));         // 深棕文字
        btn.setFocusPainted(false);                        // 去掉焦点框
        return btn;                                        // 返回按钮
    }

    /** 【新增】主操作按钮：深棕底、米白字，用于“确认”。 */
    private static JButton primaryButton(String key) {     // 私有方法：创建主操作按钮
        JButton btn = new JButton(I18n.t(key));            // 按当前语言取文案
        btn.setFont(new Font("微软雅黑", Font.BOLD, 13));  // 按钮字体（加粗）
        btn.setBackground(new Color(122, 84, 50));         // 深棕背景
        btn.setForeground(new Color(255, 246, 233));       // 米白文字
        btn.setFocusPainted(false);                        // 去掉焦点框
        return btn;                                        // 返回按钮
    }

    /** 全窗口统一的浅木色。 */
    private static Color wood() {                          // 私有方法：木色
        return new Color(240, 214, 170);                   // 与对局窗口一致的浅木色
    }
}
