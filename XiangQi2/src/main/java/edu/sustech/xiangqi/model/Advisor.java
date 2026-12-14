package edu.sustech.xiangqi.model;

/** 士 / 仕：九宫内斜走一格。 */
public final class Advisor extends Piece {

    public Advisor(Side side) {
        super(side == Side.RED ? "仕" : "士", side);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        return Math.abs(toRow - fromRow) == 1
                && Math.abs(toCol - fromCol) == 1
                && side().inPalace(toRow, toCol);
    }
}
