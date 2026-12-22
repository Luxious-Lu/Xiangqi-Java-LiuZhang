package xiangqi.view;

import xiangqi.i18n.I18n;
import xiangqi.model.Board;
import xiangqi.model.Piece;
import xiangqi.model.Side;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

/**
 * 右侧的“被吃子”展示区：按红方、黑方分两堆，把已经从棋盘上消失的棋子用小图章摆出来。
 * 这里不另外记一份吃子列表，直接拿棋盘当前剩下的棋子跟开局比，读档后也能对得上。
 */
public final class CapturedPanel extends JPanel implements Scrollable {

    private static final long serialVersionUID = 1L;

    private static final int COLUMNS = 6;
    private static final int CELL_MAX = 32;
    private static final int PAD = 8;
    private static final int HEADER_H = 20;
    private static final int GROUP_GAP = 8;

    private static final String[] RED_ORDER = {"车", "马", "炮", "相", "仕", "帅", "兵"};
    private static final String[] BLACK_ORDER = {"车", "马", "炮", "象", "士", "将", "卒"};
    private static final int[] START_COUNTS = {2, 2, 2, 2, 2, 1, 5};

    private final Board board;

    public CapturedPanel(Board board) {
        this.board = board;
        setOpaque(false);
    }

    /** 走完棋、开新局、读档后调用一下，重新算高度。 */
    public void refresh() {
        revalidate();
        repaint();
    }

    private List<String> lostPieces(Side side, String[] order) {
        int[] current = new int[order.length];
        for (int row = 0; row < Board.ROWS; row++) {
            for (int col = 0; col < Board.COLS; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null || piece.side() != side) {
                    continue;
                }
                for (int i = 0; i < order.length; i++) {
                    if (order[i].equals(piece.name())) {
                        current[i]++;
                        break;
                    }
                }
            }
        }

        List<String> lost = new ArrayList<>();
        for (int i = 0; i < order.length; i++) {
            int missing = Math.max(0, START_COUNTS[i] - current[i]);
            for (int n = 0; n < missing; n++) {
                lost.add(order[i]);
            }
        }
        return lost;
    }

    private List<String> redLost() {
        return lostPieces(Side.RED, RED_ORDER);
    }

    private List<String> blackLost() {
        return lostPieces(Side.BLACK, BLACK_ORDER);
    }

    private static int rowsFor(int count) {
        return count <= 0 ? 0 : (count + COLUMNS - 1) / COLUMNS;
    }

    private int contentHeight() {
        int height = PAD;
        height += sectionHeight(redLost()) + GROUP_GAP;
        height += sectionHeight(blackLost()) + PAD;
        return height;
    }

    private int sectionHeight(List<String> pieces) {
        int rows = rowsFor(pieces.size());
        if (rows == 0) {
            return HEADER_H + 22;
        }
        return HEADER_H + rows * CELL_MAX;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(220, contentHeight());
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return new Dimension(226, 200);
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 96;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean journal = PosterStyle.isCollageMode();
        boolean minimal = PosterStyle.isMinimalMode();
        List<String> red = redLost();
        List<String> black = blackLost();

        if (red.isEmpty() && black.isEmpty()) {
            g.setColor(minimal ? PosterStyle.MIN_INK : (journal ? PosterStyle.J_BROWN : PosterStyle.MAROON));
            g.setFont(PosterStyle.uiFont(Font.BOLD, 14));
            drawCentered(g, I18n.t("captured.empty"), getWidth() / 2, 72);
            g.setColor(minimal ? PosterStyle.MIN_MUTED
                    : (journal ? PosterStyle.J_KRAFT_DARK : PosterStyle.RUST_DARK));
            g.setFont(PosterStyle.uiFont(Font.PLAIN, 12));
            drawCentered(g, I18n.t("captured.empty.tip"), getWidth() / 2, 96);
            g.dispose();
            return;
        }

        int width = Math.max(120, getWidth() - PAD * 2);
        int cell = Math.min(CELL_MAX, Math.max(26, width / COLUMNS));
        int y = PAD;

        y = paintSection(g, I18n.t("captured.red"), red, y, cell, Side.RED, journal);
        y += GROUP_GAP;
        paintSection(g, I18n.t("captured.black"), black, y, cell, Side.BLACK, journal);
        g.dispose();
    }

    private int paintSection(Graphics2D g, String title, List<String> pieces, int top,
                             int cell, Side side, boolean journal) {
        boolean minimal = PosterStyle.isMinimalMode();
        Color labelColor = minimal ? PosterStyle.MIN_INK
                : (journal ? PosterStyle.J_BROWN_DARK : PosterStyle.MAROON_DEEP);
        Color ruleColor = minimal ? PosterStyle.MIN_LINE
                : (journal ? PosterStyle.J_KRAFT_DARK : PosterStyle.MAROON);

        g.setFont(PosterStyle.uiFont(Font.BOLD, 13));
        g.setColor(labelColor);
        String text = title + (pieces.isEmpty() ? "" : "  " + pieces.size());
        g.drawString(text, PAD, top + 13);

        FontMetrics fm = g.getFontMetrics();
        int lineX = PAD + fm.stringWidth(text) + 8;
        int lineY = top + 9;
        int lineEnd = Math.max(lineX + 10, getWidth() - PAD);
        if (minimal) {
            g.setColor(ruleColor);
            g.setStroke(new BasicStroke(1f));
            g.drawLine(lineX, lineY, lineEnd, lineY);
        } else if (journal) {
            g.setColor(PosterStyle.alpha(ruleColor, 150));
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0f, new float[]{3f, 3f}, 0f));
            g.drawLine(lineX, lineY, lineEnd, lineY);
        } else {
            g.setColor(PosterStyle.alpha(ruleColor, 170));
            g.setStroke(new BasicStroke(1f));
            g.drawLine(lineX, lineY, lineEnd, lineY);
            g.drawLine(lineX, lineY + 3, lineEnd, lineY + 3);
        }

        if (pieces.isEmpty()) {
            g.setColor(minimal ? PosterStyle.MIN_MUTED
                    : (journal ? PosterStyle.J_KRAFT_DARK : PosterStyle.RUST_DARK));
            g.setFont(PosterStyle.uiFont(Font.PLAIN, 12));
            g.drawString(I18n.t("captured.none"), PAD + 2, top + HEADER_H + 12);
            return top + HEADER_H + 22;
        }

        int startY = top + HEADER_H;
        for (int i = 0; i < pieces.size(); i++) {
            int col = i % COLUMNS;
            int row = i / COLUMNS;
            int cx = PAD + col * cell + cell / 2;
            int cy = startY + row * cell + cell / 2;
            paintToken(g, pieces.get(i), side, cx, cy, cell - 4, journal);
        }
        return top + HEADER_H + rowsFor(pieces.size()) * cell;
    }

    /** 一个小圆纸片/小奖章，中间是棋子图标。 */
    private void paintToken(Graphics2D g, String pieceName, Side side, int cx, int cy,
                            int size, boolean journal) {
        int r = size / 2;
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.translate(cx, cy);

        if (PosterStyle.isMinimalMode()) {
            gg.setColor(PosterStyle.MIN_CARD);
            gg.fillOval(-r, -r, r * 2, r * 2);
            gg.setColor(side == Side.RED ? PosterStyle.MAROON_DEEP : PosterStyle.MIN_INK);
            gg.setStroke(new BasicStroke(1.4f));
            gg.drawOval(-r, -r, r * 2, r * 2);
            PieceIcon.paint(gg, pieceName, side, 0, 0, size - 4, false, PosterStyle.MIN_CARD);
        } else if (journal) {
            Color paper = side == Side.RED ? PosterStyle.J_PAPER_LIGHT : PosterStyle.J_KRAFT_LIGHT;
            Ellipse2D shape = new Ellipse2D.Double(-r, -r, r * 2, r * 2);
            gg.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 70));
            gg.fill(new Ellipse2D.Double(-r + 1, -r + 2, r * 2, r * 2));
            gg.setColor(paper);
            gg.fill(shape);
            gg.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 150));
            gg.setStroke(new BasicStroke(0.9f));
            gg.draw(shape);
            gg.setColor(PosterStyle.alpha(
                    side == Side.RED ? PosterStyle.J_ROSE : PosterStyle.J_OLIVE, 155));
            gg.setStroke(new BasicStroke(0.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    0f, new float[]{2.5f, 2.5f}, 0f));
            gg.draw(new Ellipse2D.Double(-r + 4, -r + 4, (r - 4) * 2, (r - 4) * 2));
            PieceIcon.paint(gg, pieceName, side, 0, 0, size - 5, true, paper);
        } else {
            Color paper = PosterStyle.PAPER;
            gg.setColor(PosterStyle.alpha(PosterStyle.WINE, 100));
            gg.fillOval(-r + 1, -r + 2, r * 2, r * 2);
            gg.setColor(paper);
            gg.fillOval(-r, -r, r * 2, r * 2);
            gg.setColor(side == Side.RED ? PosterStyle.MAROON_DEEP : PosterStyle.INK);
            gg.setStroke(new BasicStroke(1.6f));
            gg.drawOval(-r, -r, r * 2, r * 2);
            gg.setColor(PosterStyle.alpha(PosterStyle.MAROON, 185));
            gg.setStroke(new BasicStroke(0.9f));
            gg.drawOval(-r + 3, -r + 3, (r - 3) * 2, (r - 3) * 2);
            PieceIcon.paint(gg, pieceName, side, 0, 0, size - 5, false, paper);
        }
        gg.dispose();
    }

    private static void drawCentered(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
