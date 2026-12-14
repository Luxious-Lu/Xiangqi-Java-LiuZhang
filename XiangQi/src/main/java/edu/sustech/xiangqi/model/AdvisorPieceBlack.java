package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层

public class AdvisorPieceBlack extends Piece {  // 黑士类，继承棋子抽象父类
    public AdvisorPieceBlack() {                // 黑士构造方法
        super("士", false);                     // 调用父类构造：名字是“士”，false表示黑方（修正：原来误写成true，会导致黑士被当成红方棋子，回合判断失效）
    }

    @Override                               // 重写父类的走法规则方法
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {  // 判断黑士从起点走到终点是否合法
        // 行和列必须都变化一格，不能直走、原地停留或跨越多格
        if (Math.abs(toRow - fromRow) != 1 || Math.abs(toCol - fromCol) != 1) {  // 行、列变化量绝对值必须都等于1（即斜走一格）
            return false;                   // 不是斜走一格，走法非法
        }

        // 列判断
        if (toCol < 3 || toCol > 5) {       // 九宫只在第3~5列之间
            return false;                   // 目标列超出九宫范围，走法非法
        }

        // 行判断（黑方九宫在棋盘顶部第0~2行，补齐原来TODO缺失的黑方行判断）
        return toRow >= 0 && toRow <= 2;    // 目标行必须落在黑方九宫的第0~2行范围内
    }
}
