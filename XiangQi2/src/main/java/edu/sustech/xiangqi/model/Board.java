package edu.sustech.xiangqi.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 棋盘：保存局面，裁决“这一步能不能走”，并记录回合、胜负和棋谱。
 *
 * <p>分工：棋子类只回答“形状对不对”，<b>所有</b>通用规则都在这里——
 * 是否轮到你、是否吃自己的子、走完会不会送将/将帅照面、是否被将死或困毙。</p>
 *
 * <p>坐标约定：row 0 在最上面（黑方底线），row 9 在最下面（红方底线）。</p>
 */
public final class Board {

    public static final int ROWS = 10;
    public static final int COLS = 9;

    /** 局面数据：grid[row][col] 为 null 表示空点。 */
    private final Piece[][] grid = new Piece[ROWS][COLS];

    /** 走棋记录，界面右侧的“走棋记录”和以后存档都靠它。 */
    private final List<Move> history = new ArrayList<>();

    private Side current = Side.RED;
    private GameStatus status = GameStatus.PLAYING;
    private Move lastMove;

    public Board() {
        reset();
    }

    // ---------------------------------------------------------------- 局面

    /** 恢复开局：重新摆子，并清空回合、胜负、上一步和棋谱。 */
    public void reset() {
        for (Piece[] row : grid) {
            Arrays.fill(row, null);
        }
        setupBackRank(Side.BLACK, 0);
        setupBackRank(Side.RED, 9);

        set(7, 2, new Cannon(Side.RED));
        set(7, 6, new Cannon(Side.RED));
        set(2, 2, new Cannon(Side.BLACK));
        set(2, 6, new Cannon(Side.BLACK));

        for (int col = 0; col < COLS; col += 2) {
            set(6, col, new Soldier(Side.RED));
            set(3, col, new Soldier(Side.BLACK));
        }

        current = Side.RED;
        status = GameStatus.PLAYING;
        lastMove = null;
        history.clear();
    }

    /** 底线一排：车 马 象 士 将 士 象 马 车。 */
    private void setupBackRank(Side side, int row) {
        set(row, 0, new Rook(side));
        set(row, 1, new Horse(side));
        set(row, 2, new Elephant(side));
        set(row, 3, new Advisor(side));
        set(row, 4, new General(side));
        set(row, 5, new Advisor(side));
        set(row, 6, new Elephant(side));
        set(row, 7, new Horse(side));
        set(row, 8, new Rook(side));
    }

    private void set(int row, int col, Piece piece) {
        grid[row][col] = piece;
    }

    // ---------------------------------------------------------------- 查询

    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public Piece getPieceAt(int row, int col) {
        return isInside(row, col) ? grid[row][col] : null;
    }

    public boolean hasPiece(int row, int col) {
        return getPieceAt(row, col) != null;
    }

    public boolean isEmpty(int row, int col) {
        return getPieceAt(row, col) == null;
    }

    public Side currentSide() {
        return current;
    }

    public GameStatus status() {
        return status;
    }

    public boolean isGameOver() {
        return status.isOver();
    }

    /** 上一步棋；还没走过棋时为 null。 */
    public Move lastMove() {
        return lastMove;
    }

    /** 棋谱（不可修改的副本）。 */
    public List<Move> history() {
        return List.copyOf(history);
    }

    public String lastMoveText() {
        return lastMove == null ? "" : lastMove.notation();
    }

    /**
     * 数一数同一条直线（同一行或同一列）上两点之间有几个棋子，不含两端。
     * 车的通路判断、炮的炮架判断都用它。
     */
    public int countBetween(int fromRow, int fromCol, int toRow, int toCol) {
        if (fromRow != toRow && fromCol != toCol) {
            // 只有同行/同列才有“中间”可言，斜着数没有意义，直接当 0 个处理
            return 0;
        }
        int stepRow = Integer.signum(toRow - fromRow);
        int stepCol = Integer.signum(toCol - fromCol);
        int count = 0;
        for (int row = fromRow + stepRow, col = fromCol + stepCol;
             row != toRow || col != toCol;
             row += stepRow, col += stepCol) {
            if (grid[row][col] != null) {
                count++;
            }
        }
        return count;
    }

    /** 找到某一方的将/帅；找不到返回 null。 */
    public Square findGeneral(Side side) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Piece piece = grid[row][col];
                if (piece instanceof General && piece.side() == side) {
                    return Square.of(row, col);
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- 走棋

    /**
     * 尝试走一步棋。只有全部检查通过才会真正落子并切换回合，返回是否成功。
     * <p>界面点击、AI 选点、以及“还有没有棋可走”的判定最终都走这一个入口。</p>
     */
    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (status.isOver() || !isLegalMove(fromRow, fromCol, toRow, toCol, current)) {
            return false;
        }

        Piece moving = grid[fromRow][fromCol];
        Piece captured = grid[toRow][toCol];
        grid[fromRow][fromCol] = null;
        grid[toRow][toCol] = moving;

        lastMove = new Move(moving, Square.of(fromRow, fromCol), Square.of(toRow, toCol), captured);
        history.add(lastMove);

        current = current.opposite();
        // 换人之后，如果对方一步合法棋都没有，就是被将死或困毙——两种都判对方赢
        if (!hasAnyLegalMove(current)) {
            status = current == Side.RED ? GameStatus.BLACK_WIN : GameStatus.RED_WIN;
        }
        return true;
    }

    /** 规则裁决：它只看不改，所以可以被反复调用来“试走”。 */
    private boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol, Side side) {
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {
            return false;
        }
        Piece piece = grid[fromRow][fromCol];
        if (piece == null || piece.side() != side) {
            return false;                       // 空格，或者还没轮到它走
        }
        if (fromRow == toRow && fromCol == toCol) {
            return false;
        }
        Piece target = grid[toRow][toCol];
        if (target != null && target.side() == side) {
            return false;                       // 不能吃自己的子
        }
        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        return safeAfterMove(fromRow, fromCol, toRow, toCol);
    }

    /**
     * 在棋盘上真的挪一下再挪回来，检查走完之后自己的将/帅是否安全。
     * <p>棋盘只有 10×9，这样做比维护一份副本简单得多。</p>
     */
    private boolean safeAfterMove(int fromRow, int fromCol, int toRow, int toCol) {
        Piece moving = grid[fromRow][fromCol];
        Piece captured = grid[toRow][toCol];

        grid[fromRow][fromCol] = null;
        grid[toRow][toCol] = moving;
        boolean safe = !isInCheck(moving.side());
        grid[fromRow][fromCol] = moving;
        grid[toRow][toCol] = captured;

        return safe;
    }

    /**
     * 某一方的将/帅是否正被将军。
     * <p>两种情况：有敌子能一步吃掉它，或者双方将帅照面。</p>
     */
    public boolean isInCheck(Side side) {
        Square general = findGeneral(side);
        if (general == null) {
            return false;
        }
        return isAttackedBy(general, side.opposite()) || generalsFaceEachOther();
    }

    private boolean isAttackedBy(Square target, Side attacker) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Piece piece = grid[row][col];
                if (piece != null && piece.side() == attacker
                        && piece.canMove(this, row, col, target.row(), target.col())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 将帅在同一列且中间没有任何棋子。 */
    private boolean generalsFaceEachOther() {
        Square red = findGeneral(Side.RED);
        Square black = findGeneral(Side.BLACK);
        if (red == null || black == null || red.col() != black.col()) {
            return false;
        }
        int from = Math.min(red.row(), black.row()) + 1;
        int to = Math.max(red.row(), black.row());
        for (int row = from; row < to; row++) {
            if (grid[row][red.col()] != null) {
                return false;
            }
        }
        return true;
    }

    /** 某一方是否还有至少一步合法棋（将死/困毙的判断基础）。 */
    public boolean hasAnyLegalMove(Side side) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                Piece piece = grid[row][col];
                if (piece != null && piece.side() == side && !legalMovesFrom(row, col).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 某个棋子所有合法的落点。
     * <p>界面选中棋子后画提示点用，也顺便给“这一步能不能走”提供了数据。</p>
     */
    public List<Square> legalMovesFrom(int row, int col) {
        Piece piece = getPieceAt(row, col);
        if (piece == null) {
            return List.of();
        }
        List<Square> targets = new ArrayList<>();
        for (int toRow = 0; toRow < ROWS; toRow++) {
            for (int toCol = 0; toCol < COLS; toCol++) {
                if (isLegalMove(row, col, toRow, toCol, piece.side())) {
                    targets.add(Square.of(toRow, toCol));
                }
            }
        }
        return targets;
    }

    // ---------------------------------------------------------------- 结束

    /** 认输：轮到走棋的一方认输，对方获胜。 */
    public void resign(Side side) {
        if (!status.isOver()) {
            status = side == Side.RED ? GameStatus.BLACK_WIN : GameStatus.RED_WIN;
        }
    }

    /** 双方同意，本局和棋。 */
    public void agreeDraw() {
        if (!status.isOver()) {
            status = GameStatus.DRAW;
        }
    }
}
