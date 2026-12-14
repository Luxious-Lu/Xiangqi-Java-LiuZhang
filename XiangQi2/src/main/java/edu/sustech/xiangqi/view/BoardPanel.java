package edu.sustech.xiangqi.view;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.Move;
import edu.sustech.xiangqi.model.Piece;
import edu.sustech.xiangqi.model.Side;
import edu.sustech.xiangqi.model.Square;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.util.List;

/**
 * 棋盘视图：只负责“画”，不处理任何点击逻辑。
 *
 * <p>画的内容按从后到前的顺序：木纹底色 → 棋盘格线和九宫 → 兵/炮位标记 → “楚河 汉界”
 * → 上一步高亮 → 悬停光晕 → 棋子 → 可落子提示 → 选中框 → 将军红光 → 终局遮罩。</p>
 */
@SuppressWarnings("serial") //  Swing 组件都实现了 Serializable，但棋盘模型不需要被序列化
public final class BoardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int CELL = 56;        // 相邻交叉点的距离
    private static final int PIECE_R = 23;     // 棋子半径
    private static final int HIT_R = 26;       // 点击判定半径
    private static final int PAD = 34;         // 棋盘四周留白

    private static final Color LINE = new Color(122, 84, 50);
    private static final Color WOOD_LIGHT = new Color(247, 232, 201);
    private static final Color WOOD_DARK = new Color(233, 206, 161);
    private static final Color RED_TEXT = new Color(176, 42, 38);
    private static final Color BLACK_TEXT = new Color(42, 42, 42);
    private static final Color AMBER = new Color(245, 150, 40);

    private final Board board;

    // 下面这些只是“界面状态”，不参与规则判断
    private int selectedRow = -1;
    private int selectedCol = -1;
    private List<Square> targets = List.of();
    private int hoverRow = -1;
    private int hoverCol = -1;

    public BoardPanel(Board board) {
        this.board = board;
        setPreferredSize(new Dimension(
                (Board.COLS - 1) * CELL + PAD * 2,
                (Board.ROWS - 1) * CELL + PAD * 2));
        setOpaque(true);
    }

    // ------------------------------------------------------------ 对外接口

    /**
     * 把鼠标像素坐标换算成棋盘交叉点。
     * <p>先四舍五入到最近的交叉点，再检查距离，避免点在棋子附近也误判。</p>
     */
    public Point getIntersectionAt(int x, int y) {
        int col = (int) Math.round((x - originX()) / (double) CELL);
        int row = (int) Math.round((y - originY()) / (double) CELL);
        if (!board.isInside(row, col)) {
            return null;
        }
        int dx = x - screenX(col);
        int dy = y - screenY(row);
        return dx * dx + dy * dy <= HIT_R * HIT_R ? new Point(col, row) : null;
    }

    /** 选中某个棋子，并把它的合法落点一起显示出来。 */
    public void showSelection(int row, int col, List<Square> targets) {
        this.selectedRow = row;
        this.selectedCol = col;
        this.targets = targets;
        repaint();
    }

    public void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        targets = List.of();
        repaint();
    }

    /** 鼠标悬停在某个点上时给个淡淡的光晕；传 -1 表示离开棋盘。 */
    public void showHover(int row, int col) {
        if (row == hoverRow && col == hoverCol) {
            return;
        }
        hoverRow = row;
        hoverCol = col;
        repaint();
    }

    // ------------------------------------------------------------ 绘制

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        paintBackground(g);
        paintGrid(g);
        paintPositionMarks(g);
        paintRiverText(g);
        paintLastMove(g);
        paintHover(g);
        paintPieces(g);
        paintTargets(g);
        paintSelection(g);
        paintCheckGlow(g);
        paintGameOver(g);

        g.dispose();
    }

    private void paintBackground(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, getWidth(), getHeight(), WOOD_DARK));
        g.fillRect(0, 0, getWidth(), getHeight());

        // 四周叠几层很淡的线，做出一点“木板内凹”的层次
        g.setColor(new Color(120, 84, 50, 26));
        for (int i = 0; i < 5; i++) {
            g.drawRect(i, i, getWidth() - 1 - i * 2, getHeight() - 1 - i * 2);
        }
    }

    private void paintGrid(Graphics2D g) {
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.5f));

        for (int row = 0; row < Board.ROWS; row++) {
            g.drawLine(screenX(0), screenY(row), screenX(Board.COLS - 1), screenY(row));
        }
        for (int col = 0; col < Board.COLS; col++) {
            if (col == 0 || col == Board.COLS - 1) {
                g.drawLine(screenX(col), screenY(0), screenX(col), screenY(Board.ROWS - 1));
            } else {
                // 中间的竖线在河界处断开
                g.drawLine(screenX(col), screenY(0), screenX(col), screenY(4));
                g.drawLine(screenX(col), screenY(5), screenX(col), screenY(Board.ROWS - 1));
            }
        }

        // 两个九宫的斜线
        g.drawLine(screenX(3), screenY(0), screenX(5), screenY(2));
        g.drawLine(screenX(5), screenY(0), screenX(3), screenY(2));
        g.drawLine(screenX(3), screenY(7), screenX(5), screenY(9));
        g.drawLine(screenX(5), screenY(7), screenX(3), screenY(9));

        // 棋盘外框
        g.setStroke(new BasicStroke(2.6f));
        g.drawRect(screenX(0) - 6, screenY(0) - 6,
                (Board.COLS - 1) * CELL + 12, (Board.ROWS - 1) * CELL + 12);
    }

    /** 真实棋盘上炮位和兵/卒位的“L”形小标记。 */
    private void paintPositionMarks(Graphics2D g) {
        g.setColor(LINE);
        g.setStroke(new BasicStroke(1.3f));

        int[][] cannonPoints = {{2, 1}, {2, 7}, {7, 1}, {7, 7}};
        for (int[] point : cannonPoints) {
            drawMark(g, point[0], point[1]);
        }
        for (int col = 0; col < Board.COLS; col += 2) {
            drawMark(g, 3, col);
            drawMark(g, 6, col);
        }
    }

    private void drawMark(Graphics2D g, int row, int col) {
        int x = screenX(col);
        int y = screenY(row);
        int gap = 5;

        // 每个角只在棋盘内部那一侧画
        if (col > 0 && row > 0) {
            corner(g, x - gap, y - gap, -1, -1);
        }
        if (col < Board.COLS - 1 && row > 0) {
            corner(g, x + gap, y - gap, 1, -1);
        }
        if (col > 0 && row < Board.ROWS - 1) {
            corner(g, x - gap, y + gap, -1, 1);
        }
        if (col < Board.COLS - 1 && row < Board.ROWS - 1) {
            corner(g, x + gap, y + gap, 1, 1);
        }
    }

    private void corner(Graphics2D g, int x, int y, int dx, int dy) {
        g.drawLine(x, y, x + dx * 9, y);
        g.drawLine(x, y, x, y + dy * 9);
    }

    private void paintRiverText(Graphics2D g) {
        g.setFont(new Font("楷体", Font.BOLD, 26));
        g.setColor(new Color(118, 82, 48));
        int riverY = (screenY(4) + screenY(5)) / 2;
        drawCentered(g, "楚 河", (screenX(1) + screenX(3)) / 2, riverY);
        drawCentered(g, "汉 界", (screenX(5) + screenX(7)) / 2, riverY);
    }

    private void paintLastMove(Graphics2D g) {
        Move last = board.lastMove();
        if (last == null) {
            return;
        }
        g.setColor(new Color(255, 183, 77, 58));
        for (Square square : List.of(last.from(), last.to())) {
            int x = screenX(square.col());
            int y = screenY(square.row());
            g.fillRoundRect(x - 26, y - 26, 52, 52, 14, 14);
        }
        // 终点再加一圈深一点的边，一眼能看出走到哪了
        Square to = last.to();
        g.setColor(new Color(240, 140, 30, 210));
        g.setStroke(new BasicStroke(2.2f));
        g.drawRoundRect(screenX(to.col()) - 26, screenY(to.row()) - 26, 52, 52, 14, 14);
    }

    private void paintHover(Graphics2D g) {
        if (hoverRow < 0 || board.getPieceAt(hoverRow, hoverCol) == null) {
            return;
        }
        if (hoverRow == selectedRow && hoverCol == selectedCol) {
            return;
        }
        int x = screenX(hoverCol);
        int y = screenY(hoverRow);
        int r = PIECE_R + 4;
        g.setColor(new Color(255, 255, 255, 80));
        g.fillOval(x - r, y - r, r * 2, r * 2);
    }

    private void paintPieces(Graphics2D g) {
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null) {
                    paintPiece(g, piece, row, col);
                }
            }
        }
    }

    private void paintPiece(Graphics2D g, Piece piece, int row, int col) {
        int x = screenX(col);
        int y = screenY(row);

        // 1. 影子：偏移 2~3 像素的深色椭圆，让棋子“浮”起来
        g.setColor(new Color(60, 40, 20, 45));
        g.fillOval(x - PIECE_R + 2, y - PIECE_R + 3, PIECE_R * 2, PIECE_R * 2);

        // 2. 棋面：左上角亮、右下角暗的径向渐变，模拟木头的弧度
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(x - 7f, y - 9f), PIECE_R * 2f,
                new float[]{0f, 0.65f, 1f},
                new Color[]{new Color(255, 252, 242), new Color(244, 228, 197), new Color(219, 191, 148)}));
        g.fillOval(x - PIECE_R, y - PIECE_R, PIECE_R * 2, PIECE_R * 2);
        g.setPaint(null);

        // 3. 外圈 + 内圈
        g.setColor(new Color(120, 84, 50));
        g.setStroke(new BasicStroke(2.2f));
        g.drawOval(x - PIECE_R, y - PIECE_R, PIECE_R * 2, PIECE_R * 2);
        g.setColor(new Color(120, 84, 50, 110));
        g.setStroke(new BasicStroke(1f));
        g.drawOval(x - PIECE_R + 4, y - PIECE_R + 4, (PIECE_R - 4) * 2, (PIECE_R - 4) * 2);

        // 4. 字
        g.setFont(new Font("楷体", Font.BOLD, 27));
        g.setColor(piece.side() == Side.RED ? RED_TEXT : BLACK_TEXT);
        drawCentered(g, piece.name(), x, y);
    }

    /** 可落子提示：空点画绿点，能吃的子画红圈。 */
    private void paintTargets(Graphics2D g) {
        for (Square target : targets) {
            int x = screenX(target.col());
            int y = screenY(target.row());
            if (board.hasPiece(target.row(), target.col())) {
                g.setColor(new Color(200, 40, 40, 190));
                g.setStroke(new BasicStroke(3f));
                int r = PIECE_R + 4;
                g.drawOval(x - r, y - r, r * 2, r * 2);
            } else {
                g.setColor(new Color(60, 150, 90, 165));
                g.fillOval(x - 7, y - 7, 14, 14);
                g.setColor(new Color(40, 110, 65, 210));
                g.setStroke(new BasicStroke(1.2f));
                g.drawOval(x - 7, y - 7, 14, 14);
            }
        }
    }

    private void paintSelection(Graphics2D g) {
        if (selectedRow < 0) {
            return;
        }
        int x = screenX(selectedCol);
        int y = screenY(selectedRow);
        int r = PIECE_R + 5;

        g.setColor(new Color(255, 179, 0, 85));
        g.setStroke(new BasicStroke(7f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
        g.setColor(new Color(226, 138, 0));
        g.setStroke(new BasicStroke(2.4f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
    }

    /** 被将军时给将/帅套一圈红光。 */
    private void paintCheckGlow(Graphics2D g) {
        if (board.isGameOver() || !board.isInCheck(board.currentSide())) {
            return;
        }
        Square general = board.findGeneral(board.currentSide());
        if (general == null) {
            return;
        }
        int x = screenX(general.col());
        int y = screenY(general.row());
        int r = PIECE_R + 6;

        g.setColor(new Color(220, 38, 38, 70));
        g.setStroke(new BasicStroke(9f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
        g.setColor(new Color(200, 30, 30));
        g.setStroke(new BasicStroke(1.8f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
    }

    /** 终局遮罩：压暗棋盘，中间放一张“结果卡片”。 */
    private void paintGameOver(Graphics2D g) {
        if (!board.isGameOver()) {
            return;
        }
        int x = screenX(0) - PAD;
        int y = screenY(0) - PAD;
        int w = (Board.COLS - 1) * CELL + PAD * 2;
        int h = (Board.ROWS - 1) * CELL + PAD * 2;

        g.setColor(new Color(25, 20, 15, 140));
        g.fillRoundRect(x, y, w, h, 26, 26);

        // 中间一块深色卡片，避免文字和棋盘线、河界文字糊在一起
        int cardWidth = 360;
        int cardHeight = 152;
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        g.setColor(new Color(24, 18, 12, 212));
        g.fillRoundRect(cx - cardWidth / 2, cy - cardHeight / 2, cardWidth, cardHeight, 22, 22);
        g.setColor(new Color(255, 214, 140, 90));
        g.setStroke(new BasicStroke(1.6f));
        g.drawRoundRect(cx - cardWidth / 2, cy - cardHeight / 2, cardWidth, cardHeight, 22, 22);

        g.setColor(new Color(255, 214, 140));
        g.setFont(new Font("楷体", Font.BOLD, 44));
        drawCentered(g, board.status().describe(), cx, cy - 16);

        g.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        g.setColor(new Color(255, 255, 255, 200));
        drawCentered(g, "点击「新游戏」再来一局", cx, cy + 42);
    }

    // ------------------------------------------------------------ 坐标

    private int originX() {
        return (getWidth() - (Board.COLS - 1) * CELL) / 2;
    }

    private int originY() {
        return (getHeight() - (Board.ROWS - 1) * CELL) / 2;
    }

    private int screenX(int col) {
        return originX() + col * CELL;
    }

    private int screenY(int row) {
        return originY() + row * CELL;
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int centerY) {
        FontMetrics metrics = g.getFontMetrics();
        int baseline = centerY + (metrics.getAscent() - metrics.getDescent()) / 2;
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }
}
