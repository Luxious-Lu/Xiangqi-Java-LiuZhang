package edu.sustech.xiangqi.model;

/** 将 / 帅：九宫内上下左右走一格。 */
public final class General extends Piece {

    public General(Side side) {
        super(side == Side.RED ? "帅" : "将", side);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int dr = Math.abs(toRow - fromRow);
        int dc = Math.abs(toCol - fromCol);
        // 只走一格且必须直走：dr + dc == 1 恰好排除了斜走、原地和连走
        return dr + dc == 1 && side().inPalace(toRow, toCol);
    }
}
