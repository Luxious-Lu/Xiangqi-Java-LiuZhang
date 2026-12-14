package edu.sustech.xiangqi.model;

/** 车：直线走，路上不能有子。 */
public final class Rook extends Piece {

    public Rook(Side side) {
        super("车", side);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (fromRow != toRow && fromCol != toCol) {
            return false;   // 必须是同一行或同一列
        }
        return board.countBetween(fromRow, fromCol, toRow, toCol) == 0;
    }
}
