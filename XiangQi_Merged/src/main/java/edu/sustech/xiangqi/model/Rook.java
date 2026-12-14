package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放“车”棋子类

/** 车：直线走，路上不能有子。 */
public final class Rook extends Piece {  // 定义车棋子类，继承抽象棋子类，final表示不允许再被继承

    public Rook(Side side) {             // 构造方法：创建一枚指定阵营的车
        super("车", side);               // 调用父类构造方法：名字是“车”，阵营由参数决定
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 重写走法规则：判断车能不能从起点走到终点
        if (fromRow != toRow && fromCol != toCol) {  // 起点和终点既不同行也不同列，就是斜着走
            return false;                            // 车不能斜走，直接判定非法
        }
        return board.countBetween(fromRow, fromCol, toRow, toCol) == 0;  // 同一行或同一列且中间没有任何棋子才能走（countBetween统计两点间棋子数）
    }
}