package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放棋子抽象类

/**
 * 棋子抽象类。
 * <p>棋子只保存“名字 + 阵营”，具体走法交给子类重写 {@link #canMove}。</p>
 */
public abstract class Piece {         // 定义棋子抽象父类，所有具体棋子都要继承它

    private final String name;        // 棋子名字（车/马/炮/象/士/将/兵等），final表示创建后不可变
    private final Side side;          // 棋子阵营（红方或黑方），final表示创建后不可变

    protected Piece(String name, Side side) {  // 受保护的构造方法：子类创建棋子时传入名字和阵营
        this.name = name;             // 保存棋子名字
        this.side = side;             // 保存棋子阵营
    }

    public String name() {            // 公开方法：获取棋子名字
        return name;                  // 返回棋子名字
    }

    public Side side() {              // 公开方法：获取棋子阵营
        return side;                  // 返回阵营
    }

    /**
     * 判断这个棋子的“走法形状”是否合法。
     * <p>只关心棋子怎么走，不检查是否吃自己的子、走完会不会被将军——
     * 那两件事对所有棋子都一样，交给 {@link Board#tryMove} 统一处理，避免写七遍。</p>
     */
    public abstract boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol);  // 抽象方法：每种棋子自己实现走法规则，board用于查路况，from/to是起终点行列

    @Override
    public String toString() {        // 重写toString方法，便于调试打印
        return side.label() + name;   // 返回类似“红车”“黑炮”这样的文字
    }
}