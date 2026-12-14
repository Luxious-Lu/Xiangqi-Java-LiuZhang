package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放“炮”棋子类

/**
 * 炮：直线走。
 * <p>不吃子时中间必须是空的；吃子时中间必须正好有一个“炮架”。</p>
 */
public final class Cannon extends Piece {  // 定义炮棋子类，继承抽象棋子类，final表示不允许再被继承

    public Cannon(Side side) {             // 构造方法：创建一枚指定阵营的炮
        super("炮", side);                 // 调用父类构造方法：名字是“炮”，阵营由参数决定
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 重写走法规则：判断炮能不能从起点走到终点
        if (fromRow != toRow && fromCol != toCol) {  // 起点和终点既不同行也不同列，说明是斜着走
            return false;                            // 炮不能斜走，直接判定非法
        }
        int screens = board.countBetween(fromRow, fromCol, toRow, toCol);  // 统计起点终点之间隔了几个棋子（炮架数）
        boolean targetEmpty = board.isEmpty(toRow, toCol);  // 判断终点是不是空位
        // 不吃子：0 个炮架；吃子：恰好 1 个炮架
        return targetEmpty ? screens == 0 : screens == 1;  // 空位移动要求中间0个棋子，吃子要求中间恰好1个棋子做炮架
    }
}