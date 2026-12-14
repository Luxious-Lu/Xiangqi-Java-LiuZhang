package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，负责棋盘数据

// 保存棋盘数据，并统一检查和执行移动
public class Board {
    // 定义棋盘大小
    public static final int ROWS = 10;  // 棋盘总行数（纵向10条线），常量不可修改
    public static final int COLS = 9;   // 棋盘总列数（横向9条线），常量不可修改

    // 存储棋子位置
    private final Piece[][] pieces = new Piece[ROWS][COLS];  // 二维数组保存每个交叉点上的棋子，null表示空位

    private boolean redTurn = true;  // 【新增】当前回合标记：true=轮到红方走棋，false=轮到黑方走棋，开局红先

    public Board() {  // 棋盘构造方法，创建棋盘对象时自动执行
        initializePieces();  // 调用初始化方法，把棋子摆到开局位置
    }

    private void initializePieces() {  // 初始化棋子布局的私有方法，只在构造时调用一次
        pieces[9][3] = new AdvisorPiece();        // 在红方底线(第9行)第3列放一个红仕
        pieces[9][4] = new GeneralPiece();        // 在红方底线(第9行)第4列放红帅
        pieces[9][5] = new AdvisorPiece();        // 在红方底线(第9行)第5列放一个红仕
        // 红兵
        pieces[7][0] = new SoldierPiece();        // 第7行第0列放红兵
        pieces[7][2] = new SoldierPiece();        // 第7行第2列放红兵
        pieces[7][4] = new SoldierPiece();        // 第7行第4列放红兵
        pieces[7][6] = new SoldierPiece();        // 第7行第6列放红兵
        pieces[7][8] = new SoldierPiece();        // 第7行第8列放红兵
        // 黑卒
        pieces[2][0] = new SoldierPieceBlack();   // 第2行第0列放黑卒
        pieces[2][2] = new SoldierPieceBlack();   // 第2行第2列放黑卒
        pieces[2][4] = new SoldierPieceBlack();   // 第2行第4列放黑卒
        pieces[2][6] = new SoldierPieceBlack();   // 第2行第6列放黑卒
        pieces[2][8] = new SoldierPieceBlack();   // 第2行第8列放黑卒
    }

    public boolean isInside(int row, int col) {  // 判断给定的行、列是否在棋盘范围内
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;  // 行在0~9之间且列在0~8之间才算合法位置
    }

    public Piece getPieceAt(int row, int col) {  // 获取指定位置上的棋子
        if (!isInside(row, col)) {  // 如果坐标超出棋盘范围
            return null;            // 直接返回null，防止数组越界异常
        }
        return pieces[row][col];    // 返回该位置的棋子对象，没有棋子时返回null
    }

    // ===================== 【新增】回合相关方法 =====================

    public boolean isRedTurn() {  // 查询当前轮到哪一方走棋
        return redTurn;           // 返回回合标记：true红方回合，false黑方回合
    }

    public void setRedTurn(boolean redTurn) {  // 设置当前回合，读档恢复局面时使用
        this.redTurn = redTurn;                // 把传入的回合标记保存到本对象的字段中
    }

    // ===================== 【新增】存读档支持方法 =====================

    public void clearPieces() {  // 清空整个棋盘，读档前先把旧棋子全部移除
        for (int row = 0; row < ROWS; row++) {      // 遍历每一行
            for (int col = 0; col < COLS; col++) {  // 遍历每一列
                pieces[row][col] = null;            // 把该位置置为null，表示没有棋子
            }
        }
    }

    public void setPieceAt(int row, int col, Piece piece) {  // 在指定位置直接放置棋子，读档恢复时使用
        if (isInside(row, col)) {      // 先检查坐标是否合法，防止坏数据导致越界
            pieces[row][col] = piece;  // 把棋子对象放进数组对应位置
        }
    }

    // ==============================================================

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {  // 尝试把棋子从(fromRow,fromCol)走到(toRow,toCol)，成功返回true
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {  // 起点或终点任何一个超出棋盘都不行
            return false;  // 坐标非法，移动失败
        }
        if (fromRow == toRow && fromCol == toCol) {  // 起点和终点是同一个位置，等于没走
            return false;  // 原地不动不算合法移动
        }

        Piece piece = getPieceAt(fromRow, fromCol);  // 取出起点位置上的棋子
        if (piece == null) {  // 起点上根本没有棋子
            return false;     // 无子可走，移动失败
        }

        // 【新增】回合检查：只允许当前回合的一方移动自己的棋子
        if (piece.isRed() != redTurn) {  // 棋子颜色与当前回合不一致（如红方回合动了黑棋）
            return false;                // 违反轮流走棋规则，移动失败
        }

        // TODO: 区分己方占用与敌方棋子，并实现吃子
        if (getPieceAt(toRow, toCol) != null) {  // 终点已经有棋子（目前版本不允许吃子，终点必须为空）
            return false;                        // 终点被占用，移动失败
        }

        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {  // 调用棋子自己的走法规则判断这一步是否合法
            return false;  // 不符合该棋子的走法规则（如兵斜着走），移动失败
        }

        // TODO: 检查走完后己方将帅是否安全
        pieces[fromRow][fromCol] = null;   // 把起点位置清空，棋子从这里离开
        pieces[toRow][toCol] = piece;      // 把棋子放到终点位置，完成移动

        redTurn = !redTurn;  // 【新增】移动成功后切换回合：红走完轮到黑，黑走完轮到红
        return true;         // 返回true表示本次移动成功
    }
}
