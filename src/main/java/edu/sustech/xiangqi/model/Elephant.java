package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放“象/相”棋子类

/** 象 / 相：走“田”字，不能过河，象眼不能被堵。 */
public final class Elephant extends Piece {  // 定义象棋子类，继承抽象棋子类，final表示不允许再被继承

    public Elephant(Side side) {             // 构造方法：创建一枚指定阵营的象
        super(side == Side.RED ? "相" : "象", side);  // 红方叫“相”，黑方叫“象”，阵营由参数决定
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 重写走法规则：判断象能不能从起点走到终点
        if (Math.abs(toRow - fromRow) != 2 || Math.abs(toCol - fromCol) != 2) {  // 行、列都必须正好走2格（“田”字对角）
            return false;                            // 不符合田字，判定非法
        }
        if (side().hasCrossed(toRow)) {              // 终点已经越过楚河汉界
            return false;                            // 象不能过河，判定非法
        }
        // 田字中心点就是象眼，被占住就不能走
        return board.isEmpty((fromRow + toRow) / 2, (fromCol + toCol) / 2);  // 检查田字中心（象眼）是空位才能走，否则塞象眼
    }
}