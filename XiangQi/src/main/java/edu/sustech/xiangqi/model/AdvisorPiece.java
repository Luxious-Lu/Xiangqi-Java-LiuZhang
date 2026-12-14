package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层

// 红仕：每次斜走一格，不能离开红方九宫

public class AdvisorPiece extends Piece {   // 红仕类，继承棋子抽象父类
    public AdvisorPiece() {                 // 红仕构造方法
        super("仕", true);                  // 调用父类构造：名字是“仕”，true表示红方
    }

    @Override                               // 重写父类的走法规则方法
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 判断红仕从起点走到终点是否合法
        // 行和列必须都变化一格，不能直走、原地停留或跨越多格
        if (Math.abs(toRow - fromRow) != 1 || Math.abs(toCol - fromCol) != 1) {  // 行、列变化量绝对值必须都等于1（即斜走一格）
            return false;                   // 不是斜走一格，走法非法
        }

        // 列判断
        if (toCol < 3 || toCol > 5) {       // 九宫只在第3~5列之间
            return false;                   // 目标列超出九宫范围，走法非法
        }

        // 行判断
        return toRow >= 7 && toRow <= 9;    // 红方九宫在第7~9行之间，目标行必须落在这个范围内
    }
}
