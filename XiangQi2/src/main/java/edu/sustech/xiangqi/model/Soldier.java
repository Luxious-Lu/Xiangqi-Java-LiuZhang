package edu.sustech.xiangqi.model;

/**
 * 兵 / 卒：没过头只能向前一格；过河后还可以左右走一格；永不后退。
 * <p>红黑共用这一个类，方向由 {@link Side#forwardStep()} 决定。</p>
 */
public final class Soldier extends Piece {

    public Soldier(Side side) {
        super(side == Side.RED ? "兵" : "卒", side);
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int dr = toRow - fromRow;
        int dc = toCol - fromCol;

        if (dr == side().forwardStep() && dc == 0) {
            return true;    // 向前一步永远可以
        }
        // 过河之后可以左右平移一格（dr == 0）
        return side().hasCrossed(fromRow) && dr == 0 && Math.abs(dc) == 1;
    }
}
