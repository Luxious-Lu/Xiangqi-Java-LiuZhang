package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层

// 棋子的抽象父类。棋子保存身份信息，所在位置由 Board 的数组下标表示

public abstract class Piece {                  // 棋子抽象类，abstract表示不能直接new，必须由具体棋子类继承
    private final String name;                 // 棋子显示在界面上的名字（兵/卒/仕/士/帅），final表示创建后不可修改
    private final boolean isRed;               // 棋子阵营标记：true=红方，false=黑方，final表示创建后不可修改

    protected Piece(String name, boolean isRed) {  // 受保护的构造方法，只有子类创建棋子时调用
        this.name = name;                          // 把棋子名字保存到字段
        this.isRed = isRed;                        // 把阵营标记保存到字段
    }

    public String getName() {  // 获取棋子名字，界面绘制和存档时调用
        return name;           // 返回棋子名字字符串
    }

    public boolean isRed() {  // 查询棋子属于红方还是黑方
        return isRed;         // 返回true表示红方，false表示黑方
    }

    /**
     * 判断本棋子的局部走法是否合法
     * @return 是否可以移动
     */
    public abstract boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol);  // 抽象方法：每种棋子自己实现自己的走法规则，返回true表示可以走
}
