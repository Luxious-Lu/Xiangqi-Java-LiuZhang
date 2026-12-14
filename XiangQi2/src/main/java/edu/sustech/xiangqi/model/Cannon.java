package edu.sustech.xiangqi.model;

/**
 * 炮：直线走。
 * <p>不吃子时中间必须是空的；吃子时中间必须正好有一个"炮架"。</p>
 */
public final class Cannon extends Piece {

    public Cannon(Side side) {
        super("炮", side);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (fromRow != toRow && fromCol != toCol) {
            return false;
        }
        int screens = board.countBetween(fromRow, fromCol, toRow, toCol);
        boolean targetEmpty = board.isEmpty(toRow, toCol);
        // 不吃子：0 个炮架；吃子：恰好 1 个炮架
        return targetEmpty ? screens == 0 : screens == 1;
    }
}
