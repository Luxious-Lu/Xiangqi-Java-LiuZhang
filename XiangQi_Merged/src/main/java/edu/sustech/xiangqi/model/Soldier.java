package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放“兵/卒”棋子类

/**
 * 兵 / 卒：没过头只能向前一格；过河后还可以左右走一格；永不后退。
 * <p>红黑共用这一个类，方向由 {@link Side#forwardStep()} 决定。</p>
 */
public final class Soldier extends Piece {  // 定义兵棋子类，继承抽象棋子类，final表示不允许再被继承

    public Soldier(Side side) {             // 构造方法：创建一枚指定阵营的兵
        super(side == Side.RED ? "兵" : "卒", side);  // 红方叫“兵”，黑方叫“卒”，阵营由参数决定
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 重写走法规则：判断兵能不能从起点走到终点
        int dr = toRow - fromRow;         // 计算行方向的变化量
        int dc = toCol - fromCol;         // 计算列方向的变化量

        if (dr == side().forwardStep() && dc == 0) {  // 行变化正好等于己方前进方向（红-1黑+1）且列不变，就是向前一步
            return true;                  // 向前一步永远合法
        }
        // 过河之后可以左右平移一格（dr == 0）
        return side().hasCrossed(fromRow) && dr == 0 && Math.abs(dc) == 1;  // 已经过河且左右平移一格才合法，永不后退
    }
}