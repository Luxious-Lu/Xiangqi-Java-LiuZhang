package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放“将/帅”棋子类

/** 将 / 帅：九宫内上下左右走一格。 */
public final class General extends Piece {  // 定义将棋子类，继承抽象棋子类，final表示不允许再被继承

    public General(Side side) {             // 构造方法：创建一枚指定阵营的将
        super(side == Side.RED ? "帅" : "将", side);  // 红方叫“帅”，黑方叫“将”，阵营由参数决定
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 重写走法规则：判断将能不能从起点走到终点
        int dr = Math.abs(toRow - fromRow);  // 计算行方向变化量的绝对值
        int dc = Math.abs(toCol - fromCol);  // 计算列方向变化量的绝对值
        // 只走一格且必须直走：dr + dc == 1 恰好排除了斜走、原地和连走
        return dr + dc == 1 && side().inPalace(toRow, toCol);  // 上下左右只动一格，且终点必须在己方九宫内
    }
}