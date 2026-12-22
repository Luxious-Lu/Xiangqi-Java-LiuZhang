package xiangqi.view;

import xiangqi.i18n.I18n;
import xiangqi.model.Board;
import xiangqi.model.Move;
import xiangqi.model.Piece;
import xiangqi.model.Side;
import xiangqi.model.Square;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.List;
import java.util.Random;

/**
 * 棋盘画板：只负责把棋盘和棋子画出来，鼠标点击交给控制器处理。
 * 跟随当前皮肤：基础极简、旧纸手帐、红白复古分别使用平面棋子/纸片/浮雕棋子。
 */
@SuppressWarnings("serial")
public final class BoardPanel extends JPanel {

    private static final int CELL = 48;       // 两个交叉点之间的距离
    private static final int PIECE_R = 20;    // 棋子半径
    private static final int HIT_R = 23;      // 点击判定半径，稍微比棋子大一点
    private static final int PAD = 34;        // 棋盘四周留白，顺便给外框阴影腾地方
    private static final int CARD_GAP = 27;   // 棋盘卡片比格线大出来的一圈

    private final Board board;

    // 这些只是画图用的临时状态，不参与走棋规则
    private int selectedRow = -1;
    private int selectedCol = -1;
    private List<Square> targets = List.of();
    private boolean hideGameOver;
    private int hoverRow = -1;
    private int hoverCol = -1;

    public BoardPanel(Board board) {
        this.board = board;
        setPreferredSize(new Dimension(
                (Board.COLS - 1) * CELL + PAD * 2,
                (Board.ROWS - 1) * CELL + PAD * 2));
        setOpaque(true);
    }

    // ================= 给控制器用的方法 =================

    /** 把鼠标的像素坐标换成最近的棋盘交叉点，离得太远就返回 null。 */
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

    /** 选中棋子，同时把能走的位置也标记出来。 */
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

    /** 鼠标移到哪个交叉点上，就在那个位置画个浅色圆。 */
    public void showHover(int row, int col) {
        if (row == hoverRow && col == hoverCol) {
            return;
        }
        hoverRow = row;
        hoverCol = col;
        repaint();
    }

    // ================= 绘制入口 =================

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 从后往前画，下面的东西会被上面的盖住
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

    // ================= 背景和棋盘 =================

    private void paintBackground(Graphics2D g) {
        int width = getWidth();
        int height = getHeight();

        if (PosterStyle.isMinimalMode()) {
            paintMinimalBackground(g, width, height);
            return;
        }

        // 背景一是旧纸手帐；背景二保持原来的旧纸栗红光线
        if (PosterStyle.isCollageMode()) {
            PosterStyle.paintJournalBackdrop(g, width, height, 41, true);
        } else {
            g.setPaint(new GradientPaint(0, 0, PosterStyle.PAPER_BASE,
                    width, height, new Color(0xE2CDB1)));
            g.fillRect(0, 0, width, height);
            PosterStyle.paintSunburst(g, width / 2, (int) (height * 0.36),
                    (int) (Math.max(width, height) * 0.82), 36, PosterStyle.MAROON, 18);
            Color dots = PosterStyle.alpha(PosterStyle.INK, 36);
            PosterStyle.stippleCorner(g, 6, 6, 1, 1, 150, 6, 3, dots);
            PosterStyle.stippleCorner(g, width - 6, 6, -1, 1, 150, 6, 3, dots);
            PosterStyle.stippleCorner(g, 6, height - 6, 1, -1, 150, 6, 3, dots);
            PosterStyle.stippleCorner(g, width - 6, height - 6, -1, -1, 150, 6, 3, dots);
            PosterStyle.agedTexture(g, width, height, 41, 28);
            PosterStyle.agedVignette(g, width, height, 48);
        }

        // 棋盘卡片的位置，要比格线大一圈，不然边上的棋子会贴着边框
        int x = originX() - CARD_GAP;
        int y = originY() - CARD_GAP;
        int w = (Board.COLS - 1) * CELL + CARD_GAP * 2;
        int h = (Board.ROWS - 1) * CELL + CARD_GAP * 2;
        boolean journal = PosterStyle.isCollageMode();

        if (journal) {
            // 手帐背景：牛皮纸底板、棕色软阴影
            g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 160));
            g.fillRoundRect(x + 6, y + 7, w, h, 8, 8);
            g.setColor(PosterStyle.J_CREAM);
            g.fillRoundRect(x, y, w, h, 8, 8);
        } else {
            // 红白复古背景：深栗红阴影和旧纸底板
            g.setColor(PosterStyle.MAROON_DEEP);
            g.fillRoundRect(x + 6, y + 7, w, h, 10, 10);
            g.setColor(PosterStyle.CREAM);
            g.fillRoundRect(x, y, w, h, 10, 10);
        }

        // 真正下棋的纸面
        int paperX = originX() - 14;
        int paperY = originY() - 14;
        int paperW = (Board.COLS - 1) * CELL + 28;
        int paperH = (Board.ROWS - 1) * CELL + 28;
        g.setColor(journal ? PosterStyle.J_PAPER : PosterStyle.PAPER);
        g.fillRoundRect(paperX, paperY, paperW, paperH, 8, 8);

        int riverTop = screenY(4);
        int riverHeight = screenY(5) - screenY(4);
        if (journal) {
            // 手帐背景：河界变成一条旧报纸剪下来的新闻纸条
            g.setColor(PosterStyle.J_NEWSPRINT);
            g.fillRect(paperX + 2, riverTop, paperW - 4, riverHeight);
            Graphics2D news = (Graphics2D) g.create();
            news.clipRect(paperX + 2, riverTop, paperW - 4, riverHeight);
            Random newsRandom = new Random(73);
            news.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 36));
            news.setStroke(new BasicStroke(1f));
            for (int row = 0; row < 7; row++) {
                int yy = riverTop + 5 + row * 7;
                int start = paperX + 12 + newsRandom.nextInt(20);
                while (start < paperX + paperW - 16) {
                    int len = 7 + newsRandom.nextInt(18);
                    news.drawLine(start, yy, Math.min(start + len, paperX + paperW - 10), yy);
                    start += len + 5 + newsRandom.nextInt(9);
                }
            }
            news.dispose();
            g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 130));
            g.fillRect(paperX + 2, riverTop + 1, paperW - 4, 1);
            g.fillRect(paperX + 2, screenY(5) - 2, paperW - 4, 1);
        } else {
            // 红白复古背景：深栗色招牌带 + 斜刻线
            g.setColor(PosterStyle.MAROON);
            g.fillRect(paperX + 2, riverTop, paperW - 4, riverHeight);

            Graphics2D bandHatch = (Graphics2D) g.create();
            bandHatch.clipRect(paperX + 2, riverTop, paperW - 4, riverHeight);
            bandHatch.setColor(PosterStyle.alpha(PosterStyle.PAPER_TINT, 20));
            bandHatch.setStroke(new BasicStroke(1f));
            for (int i = paperX - riverHeight; i < paperX + paperW; i += 14) {
                bandHatch.drawLine(i, riverTop, i + riverHeight, riverTop + riverHeight);
            }
            bandHatch.dispose();

            g.setColor(PosterStyle.alpha(PosterStyle.PAPER_TINT, 170));
            g.fillRect(paperX + 2, riverTop + 3, paperW - 4, 1);
            g.fillRect(paperX + 2, screenY(5) - 4, paperW - 4, 1);
        }

        // 纸面围一圈墨线
        g.setColor(PosterStyle.alpha(journal ? PosterStyle.J_BROWN : PosterStyle.MAROON_DEEP, 210));
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(paperX, paperY, paperW, paperH, 8, 8);

        // 棋盘纸面也过一遍旧纸纹理，再画边框
        PosterStyle.agedTexture(g, width, height, 43, journal ? 14 : 18);
        PosterStyle.agedVignette(g, width, height, journal ? 22 : 26);
        PosterStyle.paintFineFrame(g, x, y, w, h, journal ? 8 : 10);
    }

    /** 基础极简棋盘：纯色背景、平面棋盘板、细线，无旧纸与纹理。 */
    private void paintMinimalBackground(Graphics2D g, int width, int height) {
        g.setColor(PosterStyle.MIN_BG);
        g.fillRect(0, 0, width, height);

        int x = originX() - CARD_GAP;
        int y = originY() - CARD_GAP;
        int w = (Board.COLS - 1) * CELL + CARD_GAP * 2;
        int h = (Board.ROWS - 1) * CELL + CARD_GAP * 2;
        g.setColor(PosterStyle.MIN_CARD);
        g.fillRoundRect(x, y, w, h, 12, 12);
        g.setColor(PosterStyle.MIN_LINE);
        g.setStroke(new BasicStroke(1.2f));
        g.drawRoundRect(x, y, w, h, 12, 12);

        int paperX = originX() - 14;
        int paperY = originY() - 14;
        int paperW = (Board.COLS - 1) * CELL + 28;
        int paperH = (Board.ROWS - 1) * CELL + 28;
        g.setColor(PosterStyle.MIN_CARD);
        g.fillRoundRect(paperX, paperY, paperW, paperH, 6, 6);
        g.setColor(PosterStyle.MIN_LINE);
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(paperX, paperY, paperW, paperH, 6, 6);

        int riverTop = screenY(4);
        int riverHeight = screenY(5) - screenY(4);
        g.setColor(new Color(0xF4F1EA));
        g.fillRect(paperX + 2, riverTop, paperW - 4, riverHeight);
        g.setColor(PosterStyle.MIN_LINE);
        g.drawLine(paperX + 2, riverTop, paperX + paperW - 2, riverTop);
        g.drawLine(paperX + 2, riverTop + riverHeight, paperX + paperW - 2, riverTop + riverHeight);
    }

    private void paintGrid(Graphics2D g) {
        g.setColor(PosterStyle.isMinimalMode() ? PosterStyle.MIN_INK
                : (PosterStyle.isCollageMode() ? PosterStyle.J_BROWN : PosterStyle.INK));
        g.setStroke(new BasicStroke(PosterStyle.isMinimalMode() ? 1.1f : 1.4f));

        // 横线：十条，都是整条
        for (int row = 0; row < Board.ROWS; row++) {
            g.drawLine(screenX(0), screenY(row),
                    screenX(Board.COLS - 1), screenY(row));
        }

        // 竖线：两边到底，中间的被河界断开
        for (int col = 0; col < Board.COLS; col++) {
            if (col == 0 || col == Board.COLS - 1) {
                g.drawLine(screenX(col), screenY(0),
                        screenX(col), screenY(Board.ROWS - 1));
            } else {
                g.drawLine(screenX(col), screenY(0), screenX(col), screenY(4));
                g.drawLine(screenX(col), screenY(5), screenX(col), screenY(Board.ROWS - 1));
            }
        }

        // 两个九宫的斜线
        g.drawLine(screenX(3), screenY(0), screenX(5), screenY(2));
        g.drawLine(screenX(5), screenY(0), screenX(3), screenY(2));
        g.drawLine(screenX(3), screenY(7), screenX(5), screenY(9));
        g.drawLine(screenX(5), screenY(7), screenX(3), screenY(9));
    }

    /** 炮位和兵卒位旁边的 L 形小标记。 */
    private void paintPositionMarks(Graphics2D g) {
        g.setColor(PosterStyle.isMinimalMode() ? PosterStyle.MIN_INK
                : (PosterStyle.isCollageMode() ? PosterStyle.J_BROWN : PosterStyle.INK));
        g.setStroke(new BasicStroke(1.2f));

        int[][] cannons = {{2, 1}, {2, 7}, {7, 1}, {7, 7}};
        for (int[] point : cannons) {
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

    /** 河界上的“楚河 / 汉界”：手帐背景是旧报纸上的墨字，复古背景是浅色字。 */
    private void paintRiverText(Graphics2D g) {
        int riverY = (screenY(4) + screenY(5)) / 2;

        int leftX = (screenX(1) + screenX(3)) / 2;
        int rightX = (screenX(5) + screenX(7)) / 2;

        if (PosterStyle.isMinimalMode()) {
            PosterStyle.paintUiText(g, "楚 河", leftX - 50, riverY - 17,
                    100, 34, 25, Font.BOLD, 0, PosterStyle.MIN_INK,
                    javax.swing.SwingConstants.CENTER);
            PosterStyle.paintUiText(g, "汉 界", rightX - 50, riverY - 17,
                    100, 34, 25, Font.BOLD, 0, PosterStyle.MIN_INK,
                    javax.swing.SwingConstants.CENTER);
            return;
        }

        if (PosterStyle.isCollageMode()) {
            PosterStyle.paintUiText(g, "楚 河", leftX - 50, riverY - 17,
                    100, 34, 27, Font.BOLD, 0, PosterStyle.J_BROWN_DARK,
                    javax.swing.SwingConstants.CENTER);
            PosterStyle.paintUiText(g, "汉 界", rightX - 50, riverY - 17,
                    100, 34, 27, Font.BOLD, 0, PosterStyle.J_BROWN_DARK,
                    javax.swing.SwingConstants.CENTER);
            PosterStyle.diamond(g, screenX(0) + 12, riverY, 4.2,
                    PosterStyle.J_BROWN, PosterStyle.J_PAPER_LIGHT);
            PosterStyle.diamond(g, screenX(8) - 12, riverY, 4.2,
                    PosterStyle.J_BROWN, PosterStyle.J_PAPER_LIGHT);
            return;
        }

        // 深色河界上印浅色字，先垫一点黑影子
        PosterStyle.paintUiText(g, "楚 河", leftX - 50 + 1, riverY - 17 + 1,
                100, 34, 27, Font.BOLD, 0, PosterStyle.alpha(PosterStyle.INK, 190),
                javax.swing.SwingConstants.CENTER);
        PosterStyle.paintUiText(g, "汉 界", rightX - 50 + 1, riverY - 17 + 1,
                100, 34, 27, Font.BOLD, 0, PosterStyle.alpha(PosterStyle.INK, 190),
                javax.swing.SwingConstants.CENTER);
        PosterStyle.paintUiText(g, "楚 河", leftX - 50, riverY - 17,
                100, 34, 27, Font.BOLD, 0, PosterStyle.PAPER,
                javax.swing.SwingConstants.CENTER);
        PosterStyle.paintUiText(g, "汉 界", rightX - 50, riverY - 17,
                100, 34, 27, Font.BOLD, 0, PosterStyle.PAPER,
                javax.swing.SwingConstants.CENTER);

        PosterStyle.diamond(g, screenX(0) + 12, riverY, 4.2,
                PosterStyle.PAPER_TINT, PosterStyle.WINE);
        PosterStyle.diamond(g, screenX(8) - 12, riverY, 4.2,
                PosterStyle.PAPER_TINT, PosterStyle.WINE);
    }

    // ================= 高亮和提示 =================

    private void paintLastMove(Graphics2D g) {
        Move last = board.lastMove();
        if (last == null) {
            return;
        }

        // 起点和终点都铺一块浅赭石色，大小跟着格子走
        int size = CELL - 2;
        for (Square square : List.of(last.from(), last.to())) {
            int x = screenX(square.col());
            int y = screenY(square.row());
            if (PosterStyle.isMinimalMode()) {
                g.setColor(new Color(0xEFE7DA));
            } else if (PosterStyle.isCollageMode()) {
                g.setColor(PosterStyle.alpha(PosterStyle.J_ROSE, 105));
            } else {
                g.setColor(PosterStyle.alpha(PosterStyle.MAROON_LIGHT, 150));
            }
            g.fillRoundRect(x - size / 2, y - size / 2, size, size, 16, 16);
        }

        // 终点再描一圈边，方便找到最后走到哪
        Square to = last.to();
        g.setColor(PosterStyle.isMinimalMode()
                ? PosterStyle.alpha(PosterStyle.MIN_INK, 120)
                : (PosterStyle.isCollageMode()
                ? PosterStyle.alpha(PosterStyle.J_ROSE_DARK, 165)
                : PosterStyle.alpha(PosterStyle.MAROON_DEEP, 160)));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(screenX(to.col()) - size / 2, screenY(to.row()) - size / 2,
                size, size, 16, 16);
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
        int r = PIECE_R + 5;
        g.setColor(PosterStyle.isMinimalMode()
                ? PosterStyle.alpha(PosterStyle.MIN_LINE, 120)
                : PosterStyle.alpha(PosterStyle.isCollageMode()
                ? PosterStyle.J_KRAFT_LIGHT : PosterStyle.CREAM, 130));
        g.fillOval(x - r, y - r, r * 2, r * 2);
    }

    /** 可落子的空位画青色圆点，能吃的棋子外面套一个深粉圈。 */
    private void paintTargets(Graphics2D g) {
        if (PosterStyle.isMinimalMode()) {
            for (Square target : targets) {
                int x = screenX(target.col());
                int y = screenY(target.row());
                if (board.hasPiece(target.row(), target.col())) {
                    int r = PIECE_R + 5;
                    g.setColor(PosterStyle.alpha(PosterStyle.MIN_ACCENT, 210));
                    g.setStroke(new BasicStroke(3.2f));
                    g.drawOval(x - r, y - r, r * 2, r * 2);
                } else {
                    g.setColor(PosterStyle.MIN_ACCENT);
                    g.fillOval(x - 6, y - 6, 12, 12);
                }
            }
            return;
        }
        for (Square target : targets) {
            int x = screenX(target.col());
            int y = screenY(target.row());

            boolean journal = PosterStyle.isCollageMode();
            if (board.hasPiece(target.row(), target.col())) {
                int r = PIECE_R + 5;
                g.setColor(PosterStyle.alpha(journal ? PosterStyle.J_OLIVE : PosterStyle.MAROON, 230));
                g.setStroke(new BasicStroke(7f));
                g.drawOval(x - r, y - r, r * 2, r * 2);
                g.setColor(journal ? PosterStyle.J_OLIVE_DARK : PosterStyle.MAROON_DEEP);
                g.setStroke(new BasicStroke(3f));
                g.drawOval(x - r, y - r, r * 2, r * 2);
            } else {
                g.setColor(journal ? PosterStyle.J_ROSE_DARK : PosterStyle.RUST_DARK);
                g.fillOval(x - 8, y - 8, 16, 16);
                g.setColor(journal ? PosterStyle.J_BROWN : PosterStyle.INK);
                g.setStroke(new BasicStroke(2.2f));
                g.drawOval(x - 8, y - 8, 16, 16);
                // 左上角点一点浅色，圆点有点光
                g.setColor(PosterStyle.alpha(
                        journal ? PosterStyle.J_PAPER_LIGHT : PosterStyle.CREAM, 200));
                g.fillOval(x - 4, y - 5, 4, 4);
            }
        }
    }

    private void paintSelection(Graphics2D g) {
        if (selectedRow < 0) {
            return;
        }

        int x = screenX(selectedCol);
        int y = screenY(selectedRow);
        int r = PIECE_R + 6;

        // 外面一圈粗线，里面再来一圈细线
        g.setColor(PosterStyle.alpha(
                PosterStyle.isCollageMode() ? PosterStyle.J_ROSE : PosterStyle.MAROON, 225));
        g.setStroke(new BasicStroke(9f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
        g.setColor(PosterStyle.isCollageMode() ? PosterStyle.J_ROSE_DARK : PosterStyle.MAROON_DEEP);
        g.setStroke(new BasicStroke(2.4f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
    }

    /** 被将军的一方，将/帅外面套红圈提醒。 */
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
        int r = PIECE_R + 7;

        Color glow = PosterStyle.isCollageMode() ? PosterStyle.J_ROSE_DARK : PosterStyle.RED;
        g.setColor(PosterStyle.alpha(glow, 80));
        g.setStroke(new BasicStroke(11f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
        g.setColor(glow);
        g.setStroke(new BasicStroke(2.2f));
        g.drawOval(x - r, y - r, r * 2, r * 2);
    }

    // ================= 棋子 =================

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

    /**
     * 棋子做成了文艺复兴那种圆形浮雕章：外面一圈凸起的边，
     * 中间挖下去一块，字是凸出来的，旁边再围一圈小珠子。
     */
    private void paintPiece(Graphics2D g, Piece piece, int row, int col) {
        if (PosterStyle.isMinimalMode()) {
            paintMinimalPiece(g, piece, row, col);
            return;
        }
        if (PosterStyle.isCollageMode()) {
            paintJournalPiece(g, piece, row, col);
            return;
        }
        int x = screenX(col);
        int y = screenY(row);
        int d = PIECE_R * 2;
        boolean red = piece.side() == Side.RED;

        // 阴影叠两层，越往右下越深一点
        g.setColor(PosterStyle.alpha(PosterStyle.INK, 30));
        g.fillOval(x - PIECE_R + 4, y - PIECE_R + 5, d, d);
        g.setColor(PosterStyle.alpha(PosterStyle.INK, 55));
        g.fillOval(x - PIECE_R + 2, y - PIECE_R + 3, d, d);

        // 底子都是旧纸色，红方略偏赭石，黑方更接近灰黄
        Color baseLight = red ? new Color(0xFBF1E0) : new Color(0xF8EEDC);
        Color baseMid = red ? new Color(0xDDB9A5) : new Color(0xD9C1A5);
        Color baseDark = red ? new Color(0xB27C6B) : new Color(0xA78A6B);
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(x - 7f, y - 8f), PIECE_R * 2f,
                new float[]{0f, 0.62f, 1f},
                new Color[]{baseLight, baseMid, baseDark}));
        g.fillOval(x - PIECE_R, y - PIECE_R, d, d);
        g.setPaint(null);

        // 最外面一圈深色勾线
        Color rimLight = red ? new Color(0xF3DDC3) : new Color(0xEFDCC1);
        Color rimDark = red ? new Color(0x6A2B29) : new Color(0x4A3128);
        g.setColor(red ? PosterStyle.MAROON_DEEP : PosterStyle.INK);
        g.setStroke(new BasicStroke(1.3f));
        g.drawOval(x - PIECE_R, y - PIECE_R, d, d);

        // 凸起来的外沿，左上亮、右下暗
        int rimR = PIECE_R - 2;
        g.setPaint(new GradientPaint(x - PIECE_R, y - PIECE_R, rimLight,
                x + PIECE_R, y + PIECE_R, rimDark));
        g.setStroke(new BasicStroke(2.8f));
        g.drawOval(x - rimR, y - rimR, rimR * 2, rimR * 2);
        g.setPaint(null);

        // 外沿左上角再补一小段高光，凸起的感觉会更明显
        g.setColor(PosterStyle.alpha(PosterStyle.CREAM, 140));
        g.setStroke(new BasicStroke(1.3f));
        g.drawArc(x - rimR, y - rimR, rimR * 2, rimR * 2, 100, 55);

        // 中间凹下去的底
        int fieldR = PIECE_R - 5;
        Color fieldLight = red ? new Color(0xF2DAC5) : new Color(0xEEDCC5);
        Color fieldMid = red ? new Color(0xD9AD97) : new Color(0xCCB091);
        Color fieldDark = red ? new Color(0xA86F5F) : new Color(0x9B7B5E);
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(x + 4f, y + 5f), fieldR * 2f,
                new float[]{0f, 0.55f, 1f},
                new Color[]{fieldLight, fieldMid, fieldDark}));
        g.fillOval(x - fieldR, y - fieldR, fieldR * 2, fieldR * 2);
        g.setPaint(null);

        // 凹槽边缘：左上压暗，右下提亮
        g.setColor(PosterStyle.alpha(rimDark, 130));
        g.setStroke(new BasicStroke(1.1f));
        g.drawArc(x - fieldR, y - fieldR, fieldR * 2, fieldR * 2, 100, 80);
        g.setColor(PosterStyle.alpha(rimLight, 165));
        g.drawArc(x - fieldR, y - fieldR, fieldR * 2, fieldR * 2, 280, 80);

        // 内圈排一圈小凸点，像老棋子边缘的珠子
        int beads = 20;
        double beadRing = PIECE_R - 3.6;
        for (int i = 0; i < beads; i++) {
            double angle = i * Math.PI * 2 / beads;
            double bx = x + Math.cos(angle) * beadRing;
            double by = y + Math.sin(angle) * beadRing;

            g.setColor(PosterStyle.alpha(PosterStyle.INK, 85));
            g.fill(new Ellipse2D.Double(bx - 0.7, by - 0.4, 2.2, 2.2));
            g.setColor(PosterStyle.WINE);
            g.fill(new Ellipse2D.Double(bx - 1.1, by - 1.1, 2.2, 2.2));
            g.setColor(PosterStyle.MAROON);
            g.fill(new Ellipse2D.Double(bx - 0.9, by - 0.9, 1.8, 1.8));
            g.setColor(PosterStyle.alpha(PosterStyle.MAROON_LIGHT, 245));
            g.fill(new Ellipse2D.Double(bx - 0.6, by - 0.8, 1.1, 1.1));
        }

        // 凹面里刻几道斜线，模仿木刻版画的排线阴影
        Graphics2D hatch = (Graphics2D) g.create();
        hatch.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        hatch.clip(new Ellipse2D.Double(x - fieldR + 1, y - fieldR + 1,
                (fieldR - 1) * 2, (fieldR - 1) * 2));
        hatch.setColor(PosterStyle.alpha(PosterStyle.MAROON_DEEP, 30));
        hatch.setStroke(new BasicStroke(0.8f));
        for (int dx = -fieldR * 2; dx < fieldR * 2; dx += 4) {
            hatch.drawLine(x + dx, y - fieldR, x + dx + fieldR * 2, y + fieldR);
        }
        hatch.dispose();

        // 石面上点几颗很淡的斑点，免得看起来像塑料
        Random speck = new Random(row * 31L + col * 17L + (red ? 3 : 9));
        for (int i = 0; i < 6; i++) {
            double angle = speck.nextDouble() * Math.PI * 2;
            double distance = speck.nextDouble() * (fieldR - 3);
            int sx = (int) Math.round(x + Math.cos(angle) * distance);
            int sy = (int) Math.round(y + Math.sin(angle) * distance);
            g.setColor(PosterStyle.alpha(rimDark, 18 + speck.nextInt(18)));
            g.fillOval(sx, sy, 1 + speck.nextInt(2), 1 + speck.nextInt(2));
        }

        // 字是凸出来的：左上画一点浅色高光，右下压一点阴影，最后再盖主色
        // 字也统一成微软雅黑
        Color ink = red ? PosterStyle.WINE : PosterStyle.INK;
        PosterStyle.paintUiText(g, piece.name(), x - 17, y - 17,
                32, 32, 25, Font.BOLD, 0,
                PosterStyle.alpha(red ? new Color(0xFFE8D8) : new Color(0xFFF2DA), 150),
                javax.swing.SwingConstants.CENTER);
        PosterStyle.paintUiText(g, piece.name(), x - 15, y - 15,
                32, 32, 25, Font.BOLD, 0,
                PosterStyle.alpha(PosterStyle.INK, 90),
                javax.swing.SwingConstants.CENTER);
        PosterStyle.paintUiText(g, piece.name(), x - 16, y - 16,
                32, 32, 25, Font.BOLD, 0, ink,
                javax.swing.SwingConstants.CENTER);
    }

    /** 基础极简棋子：白底圆片 + 细线圈 + 棋子字，不加阴影和纹理。 */
    private void paintMinimalPiece(Graphics2D g, Piece piece, int row, int col) {
        int x = screenX(col);
        int y = screenY(row);
        int d = PIECE_R * 2;
        boolean red = piece.side() == Side.RED;
        Color ink = red ? PosterStyle.MAROON_DEEP : PosterStyle.MIN_INK;
        g.setColor(PosterStyle.MIN_CARD);
        g.fillOval(x - PIECE_R, y - PIECE_R, d, d);
        g.setColor(ink);
        g.setStroke(new BasicStroke(1.6f));
        g.drawOval(x - PIECE_R, y - PIECE_R, d, d);
        PosterStyle.paintUiText(g, piece.name(), x - 17, y - 17,
                34, 34, 26, Font.BOLD, 0, ink,
                javax.swing.SwingConstants.CENTER);
    }

    /** 手帐背景里的棋子：撕下来的圆纸片 + 墨印章，不再用金属浮雕那一套。 */
    private void paintJournalPiece(Graphics2D g, Piece piece, int row, int col) {
        int x = screenX(col);
        int y = screenY(row);
        int d = PIECE_R * 2;
        boolean red = piece.side() == Side.RED;
        Random random = new Random(row * 43L + col * 29L + (red ? 5 : 11));

        // 纸片阴影
        g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 34));
        g.fillOval(x - PIECE_R + 3, y - PIECE_R + 4, d, d);
        g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 50));
        g.fillOval(x - PIECE_R + 1, y - PIECE_R + 2, d, d);

        Color paper = red ? PosterStyle.J_PAPER_LIGHT : PosterStyle.J_KRAFT_LIGHT;
        Color ink = red ? PosterStyle.J_ROSE_DARK : PosterStyle.J_BROWN_DARK;
        Color ring = red ? PosterStyle.J_ROSE : PosterStyle.J_OLIVE;

        // 一圈不太规则的纸边，像随手撕下来的圆纸片
        Path2D shape = new Path2D.Double();
        int points = 72;
        for (int i = 0; i < points; i++) {
            double angle = i * Math.PI * 2 / points;
            double r = PIECE_R + (random.nextDouble() * 1.8 - 0.9);
            double px = x + Math.cos(angle) * r;
            double py = y + Math.sin(angle) * r;
            if (i == 0) {
                shape.moveTo(px, py);
            } else {
                shape.lineTo(px, py);
            }
        }
        shape.closePath();

        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(x - 4f, y - 5f), PIECE_R * 2f,
                new float[]{0f, 0.55f, 1f},
                new Color[]{PosterStyle.lighten(paper, 0.05), paper,
                        PosterStyle.mix(paper, PosterStyle.J_BROWN_DARK, 0.1)}));
        g.fill(shape);
        g.setPaint(null);

        // 纸纤维和旧纸小点，压在圆片里面
        Graphics2D texture = (Graphics2D) g.create();
        texture.clip(shape);
        texture.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 30));
        for (int i = 0; i < 7; i++) {
            int fx = x - 15 + random.nextInt(30);
            int fy = y - 15 + random.nextInt(30);
            texture.drawLine(fx, fy, fx + 3 + random.nextInt(6), fy);
        }
        for (int i = 0; i < 5; i++) {
            int sx = x - 14 + random.nextInt(28);
            int sy = y - 14 + random.nextInt(28);
            texture.fillOval(sx, sy, 1, 1);
        }
        texture.dispose();

        // 纸边和一圈虚线针脚
        g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 165));
        g.setStroke(new BasicStroke(1.3f));
        g.draw(shape);
        g.setColor(PosterStyle.alpha(ring, 155));
        g.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0f, new float[]{3f, 3f}, 0f));
        g.drawOval(x - PIECE_R + 5, y - PIECE_R + 5, (PIECE_R - 5) * 2, (PIECE_R - 5) * 2);

        // 轻轻描一点纸面卷边，不要做成高光塑料感
        g.setColor(PosterStyle.alpha(PosterStyle.J_PAPER_LIGHT, 105));
        g.setStroke(new BasicStroke(1.6f));
        g.drawArc(x - PIECE_R + 2, y - PIECE_R + 2, (PIECE_R - 2) * 2, (PIECE_R - 2) * 2,
                205, 55);

        // 字像盖上去的墨印：下边压一点影子，再盖深色主字
        PosterStyle.paintUiText(g, piece.name(), x - 15, y - 15,
                32, 32, 25, Font.BOLD, 0, PosterStyle.alpha(ink, 70),
                javax.swing.SwingConstants.CENTER);
        PosterStyle.paintUiText(g, piece.name(), x - 16, y - 16,
                32, 32, 25, Font.BOLD, 0, ink,
                javax.swing.SwingConstants.CENTER);
    }

    // ================= 终局遮罩 =================

    /** 吃子/将军特效播放时先别把终局结果卡片露出来，不然特效后面会叠一张结算卡。 */
    public void setHideGameOver(boolean hide) {
        this.hideGameOver = hide;
        repaint();
    }

    private void paintGameOver(Graphics2D g) {
        if (!board.isGameOver() || hideGameOver) {
            return;
        }

        boolean journal = PosterStyle.isCollageMode();
        int cardW = 360;
        int cardH = 178;
        int x = (getWidth() - cardW) / 2;
        int y = (getHeight() - cardH) / 2;

        if (PosterStyle.isMinimalMode()) {
            g.setColor(PosterStyle.alpha(PosterStyle.MIN_INK, 100));
            g.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, 10, 10);
            g.setColor(PosterStyle.MIN_CARD);
            g.fillRoundRect(x, y, cardW, cardH, 10, 10);
            g.setColor(PosterStyle.MIN_LINE);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(x, y, cardW, cardH, 10, 10);
            String result = I18n.statusText(board.status());
            PosterStyle.paintUiText(g, "FINIS", getWidth() / 2 - 80, y + 18, 160, 24,
                    13, Font.BOLD, 0, PosterStyle.MIN_MUTED, javax.swing.SwingConstants.CENTER);
            PosterStyle.paintUiText(g, result, x + 20, y + 58, cardW - 40, 46,
                    30, Font.BOLD, 0, PosterStyle.MIN_INK, javax.swing.SwingConstants.CENTER);
            PosterStyle.paintUiText(g, I18n.t("gameover.newGame"),
                    getWidth() / 2 - 160, y + 131, 320, 25,
                    13, Font.PLAIN, 0, PosterStyle.MIN_MUTED, javax.swing.SwingConstants.CENTER);
            return;
        }

        // 把棋盘压暗：手帐背景用旧棕色，复古背景用深栗色
        g.setColor(journal
                ? PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 180)
                : PosterStyle.alpha(PosterStyle.WINE, 185));
        g.fillRoundRect(8, 8, getWidth() - 16, getHeight() - 16, 10, 10);

        // 结果卡片 + 阴影
        if (journal) {
            g.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 165));
            g.fillRoundRect(x + 7, y + 8, cardW, cardH, 8, 8);
            g.setColor(PosterStyle.J_PAPER_LIGHT);
            g.fillRoundRect(x, y, cardW, cardH, 8, 8);
        } else {
            g.setColor(PosterStyle.MAROON_DEEP);
            g.fillRoundRect(x + 7, y + 8, cardW, cardH, 10, 10);
            g.setColor(PosterStyle.PAPER);
            g.fillRoundRect(x, y, cardW, cardH, 10, 10);
        }
        PosterStyle.agedTexture(g, getWidth(), getHeight(), 57, journal ? 10 : 12);
        PosterStyle.paintFineFrame(g, x, y, cardW, cardH, journal ? 8 : 10);

        // 小标题和胜负结果：背景一剪报拼贴，背景二恢复普通老式排版
        String result = I18n.statusText(board.status());
        if (PosterStyle.isCollageMode()) {
            PosterStyle.ransomText(g, "FINIS", getWidth() / 2 - 80, y + 20,
                    160, 34, 6101, true);
            PosterStyle.ransomText(g, result,
                    x + 20, y + 62, cardW - 40, 44, 6102, true);
        } else {
            PosterStyle.paintEnglishText(g, "FINIS", getWidth() / 2 - 80, y + 20,
                    160, 30, 22, Font.BOLD, 0, PosterStyle.MAROON_DEEP,
                    javax.swing.SwingConstants.CENTER);
            g.setColor(PosterStyle.MAROON);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(getWidth() / 2 - 34, y + 56, getWidth() / 2 + 34, y + 56);
            PosterStyle.paintUiText(g, result, x + 20, y + 62,
                    cardW - 40, 44, 34, Font.BOLD, 0, PosterStyle.WINE,
                    javax.swing.SwingConstants.CENTER);
        }

        // 底部提示也用统一字体
        PosterStyle.paintUiText(g, I18n.t("gameover.newGame"),
                getWidth() / 2 - 160, y + 131, 320, 25,
                13, Font.PLAIN, 0, PosterStyle.INK,
                javax.swing.SwingConstants.CENTER);
    }

    // ================= 坐标换算 =================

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

}
