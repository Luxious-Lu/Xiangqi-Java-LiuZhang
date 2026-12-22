package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放“士/仕”棋子类

/** 士 / 仕：九宫内斜走一格。 */
public final class Advisor extends Piece {  // 定义士棋子类，继承抽象棋子类，final表示不允许再被继承

    public Advisor(Side side) {             // 构造方法：创建一枚指定阵营的士
        super(side == Side.RED ? "仕" : "士", side);  // 红方叫“仕”，黑方叫“士”，阵营由参数决定
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 重写走法规则：判断士能不能从起点走到终点
        return Math.abs(toRow - fromRow) == 1            // 行方向必须正好变化1格（只能走一格）
                && Math.abs(toCol - fromCol) == 1        // 列方向必须正好变化1格（必须是斜走）
                && side().inPalace(toRow, toCol);        // 终点必须落在己方九宫内
    }
}