package edu.sustech.xiangqi.controller;

import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.model.GameStatus;
import edu.sustech.xiangqi.model.Move;
import edu.sustech.xiangqi.model.Piece;
import edu.sustech.xiangqi.model.Side;
import edu.sustech.xiangqi.model.Square;
import edu.sustech.xiangqi.view.BoardPanel;
import edu.sustech.xiangqi.view.ChessFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * 控制器：把鼠标点击和按钮点击翻译成对 {@link Board} 的调用，再把结果刷新到界面上。
 *
 * <p>它自己不实现任何走棋规则——合法性由 Board 判断，界面只负责显示
 * （选中框、可落子提示、上一步、棋谱、将军和终局）。</p>
 */
public final class ChessController extends MouseAdapter {

    private static final Color TURN_RED = new Color(176, 42, 38);
    private static final Color TURN_BLACK = new Color(45, 45, 45);
    private static final Color GAME_OVER = new Color(25, 90, 160);

    private final Board board;
    private final BoardPanel boardPanel;
    private final ChessFrame frame;

    /** 当前选中的棋子；-1 表示没选中。 */
    private int selectedRow = -1;
    private int selectedCol = -1;

    public ChessController(Board board, ChessFrame frame) {
        this.board = board;
        this.frame = frame;
        this.boardPanel = frame.getBoardPanel();

        frame.getNewGameButton().addActionListener(e -> startNewGame());
        frame.getResignButton().addActionListener(e -> resign());
        frame.getDrawButton().addActionListener(e -> offerDraw());

        // 控制器自己挂监听，省的 Main 里再写一行
        boardPanel.addMouseListener(this);
        boardPanel.addMouseMotionListener(this);

        refreshStatus();
    }

    // ------------------------------------------------------------ 鼠标

    @Override
    public void mouseClicked(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) {
            return;
        }
        Point point = boardPanel.getIntersectionAt(event.getX(), event.getY());
        if (point != null) {
            handleClick(point.y, point.x);
        }
    }

    @Override
    public void mouseMoved(MouseEvent event) {
        Point point = boardPanel.getIntersectionAt(event.getX(), event.getY());
        boardPanel.showHover(point == null ? -1 : point.y, point == null ? -1 : point.x);
    }

    @Override
    public void mouseExited(MouseEvent event) {
        boardPanel.showHover(-1, -1);
    }

    /**
     * 点击规则：没选中就选自己的子；已选中就换选自己的另一枚子，或者尝试走到点击处。
     */
    private void handleClick(int row, int col) {
        if (board.isGameOver()) {
            return;
        }
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            return;
        }
        if (selectedRow < 0) {
            selectPiece(row, col);
            return;
        }

        Piece clicked = board.getPieceAt(row, col);
        if (clicked != null && clicked.side() == board.currentSide()) {
            selectPiece(row, col);
            return;
        }

        if (board.tryMove(selectedRow, selectedCol, row, col)) {
            clearSelection();
            afterMove();
        } else {
            frame.setHintError("这一步不合法，换个落点试试");
        }
    }

    private void selectPiece(int row, int col) {
        Piece piece = board.getPieceAt(row, col);
        if (piece == null || piece.side() != board.currentSide()) {
            return;
        }
        List<Square> moves = board.legalMovesFrom(row, col);
        if (moves.isEmpty()) {
            frame.setHintError("这枚棋子现在没有可以走的位置");
            return;
        }
        selectedRow = row;
        selectedCol = col;
        boardPanel.showSelection(row, col, moves);
        frame.setHint("已选中 " + piece.side().label() + piece.name() + "，点击提示点落子");
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        boardPanel.clearSelection();
        frame.setHint(ChessFrame.HINT_DEFAULT);
    }

    // ------------------------------------------------------------ 按钮

    private void startNewGame() {
        int answer = JOptionPane.showConfirmDialog(frame,
                "确定重新开始一局吗？当前进度会丢失。",
                "新游戏", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        board.reset();
        clearSelection();
        frame.clearMoveRecords();
        frame.setActionButtonsEnabled(true);
        refreshStatus();
    }

    private void resign() {
        if (board.isGameOver()) {
            return;
        }
        String side = board.currentSide().label() + "方";
        int answer = JOptionPane.showConfirmDialog(frame,
                side + "确定认输吗？", "认输", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        board.resign(board.currentSide());
        refreshStatus();
        JOptionPane.showMessageDialog(frame, side + "认输，" + board.status().describe() + "！",
                "对局结束", JOptionPane.INFORMATION_MESSAGE);
    }

    private void offerDraw() {
        if (board.isGameOver()) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(frame,
                "双方是否都同意和棋？", "求和", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        board.agreeDraw();
        refreshStatus();
        JOptionPane.showMessageDialog(frame, "双方同意和棋，本局判和。",
                "对局结束", JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------------------------ 刷新界面

    private void afterMove() {
        Move move = board.lastMove();
        frame.appendMoveRecord("%3d. %s".formatted(board.history().size(), move.notation()));
        refreshStatus();

        if (board.isGameOver()) {
            JOptionPane.showMessageDialog(frame, board.status().describe() + "！",
                    "对局结束", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void refreshStatus() {
        GameStatus status = board.status();

        if (status.isOver()) {
            frame.setTurnText("● " + status.describe(), GAME_OVER);
            frame.setStateText(status.describe());
            frame.setActionButtonsEnabled(false);
        } else {
            Side side = board.currentSide();
            boolean inCheck = board.isInCheck(side);
            frame.setTurnText("● 轮到" + side.label() + "方走棋" + (inCheck ? " · 将军！" : ""),
                    side == Side.RED ? TURN_RED : TURN_BLACK);
            frame.setStateText(inCheck ? "被将军，必须应将" : "对局进行中");
            frame.setActionButtonsEnabled(true);
        }

        frame.setLastMoveText(board.lastMove() == null ? "无" : board.lastMove().notation());
    }
}
