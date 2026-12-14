package edu.sustech.xiangqi.model;

/** 象 / 相：走"田"字，不能过河，象眼不能被堵。 */
public final class Elephant extends Piece {

    public Elephant(Side side) {
        super(side == Side.RED ? "相" : "象", side);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (Math.abs(toRow - fromRow) != 2 || Math.abs(toCol - fromCol) != 2) {
            return false;
        }
        if (side().hasCrossed(toRow)) {
            return false;   // 过河了就犯规
        }
        // 田字中心点就是象眼，被占住就不能走
        return board.isEmpty((fromRow + toRow) / 2, (fromCol + toCol) / 2);
    }
}
