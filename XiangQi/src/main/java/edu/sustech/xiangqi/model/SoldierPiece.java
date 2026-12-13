package edu.sustech.xiangqi.model;
//红兵
public class SoldierPiece extends Piece {
    public SoldierPiece() {
        super("兵", true);
    }



    @Override
    public boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        // 计算行变化量：目标行 - 起始行
        int dr = toRow - fromRow;
        // 计算列变化量：目标列 - 起始列
        int dc = toCol - fromCol;

        // 兵只能走一格（横一格或者竖一格），不能斜着走，不能一次走多格
        if (Math.abs(dr) + Math.abs(dc) != 1) {
            // 移动距离不是一格，走法非法
            return false;
        }

        // 红兵：行号变小是向前；dr>0代表行号变大 = 向后退，兵永远不能后退
        if (dr > 0) {
            return false;
        }

        // 判断是否过河：红兵起始行 <=4 代表已经过河（楚河汉界在4、5行之间）
        boolean isCrossRiver = fromRow <= 4;

        // 没过河的时候：只能直直向前一格，不能左右走
        if (!isCrossRiver) {
            // dr == -1 向前一行，dc == 0 列不变
            return dr == -1 && dc == 0;
        }
        // 走到这里说明已经过河，前面已经保证：只走一格、不后退
        // 过河兵允许向前、向左、向右一格，直接放行
        return true;
    }
}
