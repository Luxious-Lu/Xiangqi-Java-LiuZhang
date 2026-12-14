package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * 主窗口：顶部工具栏、中间棋盘、右侧对局信息 + 走棋记录、底部状态栏。
 *
 * <p>这里只搭界面和提供几个 setter，点击以后干什么写在
 * {@code ChessController} 里——视图和逻辑分开，改界面不影响规则。</p>
 */
public final class ChessFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    /** 底部提示的默认文字。 */
    public static final String HINT_DEFAULT = "点击自己的棋子选中，再点击提示点走棋";

    private static final Color BG = new Color(247, 238, 220);
    private static final Color INK = new Color(96, 66, 36);
    private static final Color MUTED = new Color(150, 122, 92);
    private static final Color RED = new Color(176, 42, 38);
    private static final Color BORDER = new Color(206, 178, 138);

    /** 还没走棋时棋谱框里的占位文字。 */
    private static final String LOG_PLACEHOLDER = "还没有走棋";

    private final BoardPanel boardPanel;
    private final JLabel turnLabel;
    private final JLabel stateLabel;
    private final JLabel lastMoveLabel;
    private final JLabel hintLabel;
    private final JTextArea moveLog;
    private final JButton newGameButton;
    private final JButton resignButton;
    private final JButton drawButton;

    /** 棋谱框里现在是不是只有占位文字。 */
    private boolean logEmpty = true;

    public ChessFrame(Board board) {
        super("中国象棋 · Xiangqi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        boardPanel = new BoardPanel(board);

        // ---------- 顶部：轮到谁 + 三个按钮 ----------
        turnLabel = new JLabel("● 轮到红方走棋");
        turnLabel.setFont(new Font("微软雅黑", Font.BOLD, 21));
        turnLabel.setForeground(RED);

        newGameButton = createButton("新游戏");
        resignButton = createButton("认输");
        drawButton = createButton("求和");

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(newGameButton);
        actions.add(resignButton);
        actions.add(drawButton);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(12, 16, 10, 16));
        // 放 CENTER 而不是 WEST：不管文字多长，它都能拿到“按钮之外的全部宽度”，不会被截断
        toolbar.add(turnLabel, BorderLayout.CENTER);
        toolbar.add(actions, BorderLayout.EAST);

        // ---------- 右侧：对局信息 + 走棋记录 ----------
        stateLabel = new JLabel("状态：对局进行中");
        stateLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        stateLabel.setForeground(INK);
        stateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        moveLog = new JTextArea(LOG_PLACEHOLDER);
        moveLog.setEditable(false);
        moveLog.setLineWrap(true);
        moveLog.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        moveLog.setForeground(new Color(70, 52, 32));
        moveLog.setBackground(new Color(253, 249, 240));
        moveLog.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane logScroll = new JScrollPane(moveLog);
        logScroll.setBorder(BorderFactory.createLineBorder(BORDER));
        logScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        logScroll.getViewport().setBackground(new Color(253, 249, 240));

        JPanel head = new JPanel();
        head.setLayout(new BoxLayout(head, BoxLayout.Y_AXIS));
        head.setOpaque(false);
        head.add(sectionTitle("对局信息"));
        head.add(Box.createVerticalStrut(6));
        head.add(stateLabel);
        head.add(Box.createVerticalStrut(18));
        head.add(sectionTitle("走棋记录"));
        head.add(Box.createVerticalStrut(6));

        JPanel side = new JPanel(new BorderLayout(0, 10));
        side.setOpaque(false);
        side.setBorder(new EmptyBorder(2, 4, 12, 14));
        side.setPreferredSize(new Dimension(232, 10));
        side.add(head, BorderLayout.NORTH);
        side.add(logScroll, BorderLayout.CENTER);

        // ---------- 底部：上一步 + 操作提示 ----------
        lastMoveLabel = new JLabel("上一步：无");
        lastMoveLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        lastMoveLabel.setForeground(INK);

        hintLabel = new JLabel(HINT_DEFAULT);
        hintLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        hintLabel.setForeground(MUTED);

        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(4, 16, 10, 16));
        bottom.add(lastMoveLabel, BorderLayout.WEST);
        bottom.add(hintLabel, BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.add(toolbar, BorderLayout.NORTH);
        root.add(boardPanel, BorderLayout.CENTER);
        root.add(side, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------ 给控制器用

    public BoardPanel getBoardPanel() {
        return boardPanel;
    }

    public JButton getNewGameButton() {
        return newGameButton;
    }

    public JButton getResignButton() {
        return resignButton;
    }

    public JButton getDrawButton() {
        return drawButton;
    }

    /** 顶部大字的回合提示，例如“● 轮到黑方走棋 · 将军！”。 */
    public void setTurnText(String text, Color color) {
        turnLabel.setText(text);
        turnLabel.setForeground(color);
        // 文字变长以后要让布局重新量一次，否则标签会按旧宽度把字截成“...”
        revalidate();
    }

    /** 右侧“状态：……”。 */
    public void setStateText(String text) {
        stateLabel.setText("状态：" + text);
        revalidate();
    }

    public void setLastMoveText(String text) {
        lastMoveLabel.setText("上一步：" + text);
        revalidate();
    }

    public void setHint(String text) {
        hintLabel.setText(text);
        hintLabel.setForeground(MUTED);
    }

    /** 用来提示“这一步不能走”，文字变红。 */
    public void setHintError(String text) {
        hintLabel.setText(text);
        hintLabel.setForeground(RED);
    }

    public void appendMoveRecord(String text) {
        if (logEmpty) {
            // 第一条记录来了，先把占位文字清掉
            moveLog.setText("");
            logEmpty = false;
        }
        moveLog.append(text + "\n");
        moveLog.setCaretPosition(moveLog.getDocument().getLength());
    }

    public void clearMoveRecords() {
        logEmpty = true;
        moveLog.setText(LOG_PLACEHOLDER);
    }

    /** 棋局结束后把“认输 / 求和”变灰，“新游戏”始终可用。 */
    public void setActionButtonsEnabled(boolean enabled) {
        resignButton.setEnabled(enabled);
        drawButton.setEnabled(enabled);
    }

    // ------------------------------------------------------------ 小工具

    private static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));
        label.setForeground(INK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private static JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(new Color(255, 250, 240));
        button.setForeground(new Color(92, 62, 32));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(7, 18, 7, 18)));
        return button;
    }
}
