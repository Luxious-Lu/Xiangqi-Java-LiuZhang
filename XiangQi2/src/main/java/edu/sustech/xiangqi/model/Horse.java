package edu.sustech.xiangqi.model;

/** 马：走"日"字，注意蹩马腿。 */
public final class Horse extends Piece {

    public Horse(Side side) {
        super("马", side);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int dr = toRow - fromRow;
        int dc = toCol - fromCol;

        if (Math.abs(dr) == 2 && Math.abs(dc) == 1) {
            // 竖着走两格时，马腿在起点正上/正下方（dr / 2 要么 1 要么 -1）
            return board.isEmpty(fromRow + dr / 2, fromCol);
        }
        if (Math.abs(dr) == 1 && Math.abs(dc) == 2) {
            // 横着走两格时，马腿在起点正左/正右方
            return board.isEmpty(fromRow, fromCol + dc / 2);
        }
        return false;
    }
}
