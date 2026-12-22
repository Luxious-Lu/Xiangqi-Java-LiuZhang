package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放“马”棋子类

/** 马：走“日”字，注意蹩马腿。 */
public final class Horse extends Piece {  // 定义马棋子类，继承抽象棋子类，final表示不允许再被继承

    public Horse(Side side) {             // 构造方法：创建一枚指定阵营的马
        super("马", side);                // 调用父类构造方法：名字是“马”，阵营由参数决定
    }

    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 重写走法规则：判断马能不能从起点走到终点
        int dr = toRow - fromRow;         // 计算行方向的变化量
        int dc = toCol - fromCol;         // 计算列方向的变化量

        if (Math.abs(dr) == 2 && Math.abs(dc) == 1) {  // 纵向走“日”字：行变化2格、列变化1格
            // 竖着走两格时，马腿在起点正上/正下方（dr / 2 要么 1 要么 -1）
            return board.isEmpty(fromRow + dr / 2, fromCol);  // 马腿位置（起点行加半个行变化量、同列）必须是空位，否则蹩腿
        }
        if (Math.abs(dr) == 1 && Math.abs(dc) == 2) {  // 横向走“日”字：行变化1格、列变化2格
            // 横着走两格时，马腿在起点正左/正右方
            return board.isEmpty(fromRow, fromCol + dc / 2);  // 马腿位置（同行、起点列加半个列变化量）必须是空位，否则蹩腿
        }
        return false;                      // 其他走法都不符合“日”字，判定非法
    }
}