package xiangqi.controller;

import xiangqi.i18n.I18n;
import xiangqi.model.Board;
import xiangqi.model.GameStatus;
import xiangqi.model.Move;
import xiangqi.model.Piece;
import xiangqi.model.Side;
import xiangqi.model.SimpleAI;
import xiangqi.model.Square;
import xiangqi.profile.PointsRules;
import xiangqi.profile.ProfileManager;
import xiangqi.profile.UserProfile;
import xiangqi.view.BoardPanel;
import xiangqi.view.ChessFrame;
import xiangqi.view.PosterDialog;
import xiangqi.view.PosterStyle;

import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/**
 * 控制器：把棋盘上的点击翻译成走棋动作，再让界面跟着刷新。
 * 走棋规则都在 Board 里，这里只负责“点了谁、选中谁、走不走得成”。
 */
public final class ChessController extends MouseAdapter {

    private final Board board;
    private final BoardPanel boardPanel;
    private final ChessFrame frame;
    private final String gameMode;
    private boolean aiThinking;
    private boolean scoreSettled;
    private Timer aiTimer;

    // 当前选中的棋子，-1 表示没选中
    private int selectedRow = -1;
    private int selectedCol = -1;
    private final Runnable languageListener = this::refreshLanguage;

    public ChessController(Board board, ChessFrame frame) {
        this.board = board;
        this.frame = frame;
        this.boardPanel = frame.getBoardPanel();
        this.gameMode = frame.getGameMode();

        // 顶部的三个按钮在这里绑定事件
        frame.getNewGameButton().addActionListener(e -> startNewGame());
        frame.getResignButton().addActionListener(e -> resign());
        frame.getDrawButton().addActionListener(e -> offerDraw());
        // 读档成功后，控制器也要把旧的选中状态和积分结算标记清掉
        frame.setLoadCallback(this::handleLoaded);

        boardPanel.addMouseListener(this);
        boardPanel.addMouseMotionListener(this);

        I18n.addListener(languageListener);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                I18n.removeListener(languageListener);
                if (aiTimer != null) {
                    aiTimer.stop();
                }
                aiThinking = false;
            }
        });
        refreshStatus();
    }

    /** 切换语言后刷新状态栏、按钮提示和当前选中棋子的提示。 */
    private void refreshLanguage() {
        if (!frame.isDisplayable()) {
            return;
        }
        refreshStatus();
        if (aiThinking) {
            frame.setHint(I18n.t("hint.aiThinking"));
            frame.setActionButtonsEnabled(false);
            return;
        }
        if (selectedRow >= 0) {
            Piece piece = board.getPieceAt(selectedRow, selectedCol);
            if (piece != null) {
                frame.setHint(I18n.t("hint.selected",
                        I18n.sideShort(piece.side()), I18n.pieceName(piece.name())));
                return;
            }
        }
        frame.setHint(I18n.t("hint.default"));
    }

    // ================= 鼠标 =================

    @Override
    public void mouseClicked(MouseEvent event) {
        if (!SwingUtilities.isLeftMouseButton(event)) {
            return; // 只响应左键
        }
        Point point = boardPanel.getIntersectionAt(event.getX(), event.getY());
        if (point != null) {
            // Point 里的 x 是列，y 是行
            handleClick(point.y, point.x);
        }
    }

    @Override
    public void mouseMoved(MouseEvent event) {
        Point point = boardPanel.getIntersectionAt(event.getX(), event.getY());
        if (point == null) {
            boardPanel.showHover(-1, -1);
        } else {
            boardPanel.showHover(point.y, point.x);
        }
    }

    @Override
    public void mouseExited(MouseEvent event) {
        boardPanel.showHover(-1, -1);
    }

    /** 一次点击的完整判断：选中、换选、或者试着走棋。 */
    private void handleClick(int row, int col) {
        if (aiThinking || board.isGameOver()) {
            return;
        }

        // 再点一次已经选中的棋子就是取消选中
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
            return;
        }

        // 还没选中任何棋子，先试着选中当前点
        if (selectedRow < 0) {
            selectPiece(row, col);
            return;
        }

        Piece clicked = board.getPieceAt(row, col);
        if (clicked != null && clicked.side() == board.currentSide()) {
            // 点到自己的另一枚棋子就换选
            selectPiece(row, col);
            return;
        }

        if (board.tryMove(selectedRow, selectedCol, row, col)) {
            clearSelection();
            afterMove();
        } else {
            frame.setHintError(I18n.t("hint.illegal"));
        }
    }

    private void selectPiece(int row, int col) {
        Piece piece = board.getPieceAt(row, col);
        if (piece == null || piece.side() != board.currentSide()) {
            return;
        }

        List<Square> moves = board.legalMovesFrom(row, col);
        if (moves.isEmpty()) {
            frame.setHintError(I18n.t("hint.cannotMove"));
            return;
        }

        selectedRow = row;
        selectedCol = col;
        boardPanel.showSelection(row, col, moves);
        frame.setHint(I18n.t("hint.selected",
                I18n.sideShort(piece.side()), I18n.pieceName(piece.name())));
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        boardPanel.clearSelection();
        frame.setHint(I18n.t("hint.default"));
    }

    // ================= 按钮 =================

    private void startNewGame() {
        if (!PosterDialog.confirm(frame, I18n.t("msg.newGame.confirm"), I18n.t("msg.newGame.title"))) {
            return;
        }

        cancelAi();
        board.reset();
        scoreSettled = false;
        clearSelection();
        frame.clearMoveRecords();
        frame.setActionButtonsEnabled(true);
        refreshStatus();
    }

    private void resign() {
        if (aiThinking || board.isGameOver()) {
            return;
        }

        String side = I18n.sideName(board.currentSide());
        if (!PosterDialog.confirm(frame, I18n.t("msg.resign.confirm", side), I18n.t("msg.resign.title"))) {
            return;
        }

        board.resign(board.currentSide());
        refreshStatus();
        String settlement = settlePoints();
        String message = I18n.t("msg.resign.done", side, I18n.statusText(board.status()));
        if (!settlement.isEmpty()) {
            message += "\n" + settlement;
        }
        PosterDialog.info(frame, message, I18n.t("msg.gameOver.title"));
    }

    private void offerDraw() {
        if (aiThinking || board.isGameOver()) {
            return;
        }

        if (!PosterDialog.confirm(frame, I18n.t("msg.draw.confirm"), I18n.t("msg.draw.title"))) {
            return;
        }

        board.agreeDraw();
        refreshStatus();
        String settlement = settlePoints();
        String message = I18n.t("msg.draw.done");
        if (!settlement.isEmpty()) {
            message += "\n" + settlement;
        }
        PosterDialog.info(frame, message, I18n.t("msg.gameOver.title"));
    }

    // ================= 刷新界面 =================

    private void afterMove() {
        Move move = board.lastMove();
        frame.appendMoveRecord("%3d. %s".formatted(board.history().size(), I18n.moveText(move)));
        refreshStatus();

        boolean over = board.isGameOver();
        String settlement = over ? settlePoints() : "";
        boolean givesCheck = board.isInCheck(board.currentSide());
        // 特效放完以后再弹终局提示或让电脑走棋，避免结算框/电脑动作盖住动画
        Runnable afterEffects = () -> {
            if (over) {
                String message = I18n.statusText(board.status()) + "!";
                if (!settlement.isEmpty()) {
                    message += "\n" + settlement;
                }
                PosterDialog.info(frame, message, I18n.t("msg.gameOver.title"));
            } else {
                maybeAiMove();
            }
        };
        frame.playMoveEffects(move, givesCheck, afterEffects);
    }

    /** 对局结束时结算一次积分。返回给终局弹窗显示的文案；无结算时返回空串。 */
    private String settlePoints() {
        if (scoreSettled || !board.isGameOver()) {
            return "";
        }
        scoreSettled = true;
        int reward = PointsRules.reward(gameMode, board.status());
        UserProfile profile = frame.getProfile();
        if (reward > 0 && profile != null) {
            profile.addPoints(reward);
            ProfileManager.save(profile);
            String key = switch (board.status()) {
                case RED_WIN -> "points.win";
                case DRAW -> "points.draw";
                case BLACK_WIN -> "points.loss";
                case PLAYING -> "";
            };
            return key.isEmpty() ? "" : I18n.t(key, reward, profile.points());
        }
        if ("study".equals(gameMode)) {
            return I18n.t("points.none.study");
        }
        if ("friend".equals(gameMode)) {
            return I18n.t("points.none.friend");
        }
        return "";
    }

    /** 读档后重置选中状态与结算标记，避免读到终局棋谱时重复结算。 */
    private void handleLoaded() {
        clearSelection();
        scoreSettled = false;
    }

    /** 人机对战：电脑执黑，在红方走完且特效结束后自动走一步。 */
    private void maybeAiMove() {
        if (!"pvp".equals(gameMode) || aiThinking) {
            return;
        }
        if (board.isGameOver() || board.currentSide() != Side.BLACK || !frame.isDisplayable()) {
            return;
        }
        aiThinking = true;
        clearSelection();
        frame.setHint(I18n.t("hint.aiThinking"));
        frame.setActionButtonsEnabled(false);

        aiTimer = new Timer(450, e -> {
            try {
                if (!frame.isDisplayable()) {
                    return;
                }
                SimpleAI.Choice choice = SimpleAI.chooseMove(board);
                if (choice != null && board.tryMove(choice.from().row(), choice.from().col(),
                        choice.to().row(), choice.to().col())) {
                    afterMove();
                } else {
                    refreshStatus();
                }
            } finally {
                aiThinking = false;
                if (frame.isDisplayable()) {
                    frame.setHint(I18n.t("hint.default"));
                }
            }
        });
        aiTimer.setRepeats(false);
        aiTimer.start();
    }

    /** 新开一局或窗口关闭时取消尚未触发的电脑计时器。 */
    private void cancelAi() {
        if (aiTimer != null) {
            aiTimer.stop();
        }
        aiThinking = false;
    }

    /** 每次走完棋、开新局或者读档以后都会执行一次。 */
    private void refreshStatus() {
        GameStatus status = board.status();

        if (status.isOver()) {
            frame.setTurnText(I18n.t("turn.over", I18n.statusText(status)),
                PosterStyle.isCollageMode() ? PosterStyle.J_BROWN_DARK : PosterStyle.WINE);
            frame.setStateText(I18n.statusText(status), false);
            // 认输和和棋不能点了，但新游戏还留着
            frame.setActionButtonsEnabled(false);
        } else {
            Side side = board.currentSide();
            boolean inCheck = board.isInCheck(side);
            String text = I18n.t(side == Side.RED ? "turn.red" : "turn.black")
                    + (inCheck ? I18n.t("turn.check") : "");
            frame.setTurnText(text, side == Side.RED
                ? (PosterStyle.isCollageMode() ? PosterStyle.J_ROSE_DARK : PosterStyle.MAROON_DEEP)
                : (PosterStyle.isCollageMode() ? PosterStyle.J_BROWN_DARK : PosterStyle.INK));
            frame.setStateText(I18n.t(inCheck ? "status.check" : "status.playing"), !inCheck);
            frame.setActionButtonsEnabled(true);
        }

        if (board.lastMove() == null) {
            frame.setLastMoveText(I18n.t("lastMove.none"));
        } else {
            frame.setLastMoveText(I18n.moveText(board.lastMove()));
        }
    }
}
