package edu.sustech.xiangqi.model;

/**
 * 棋子抽象类。
 * <p>棋子只保存"名字 + 阵营"，具体走法交给子类重写 {@link #canMove}。</p>
 */
public abstract class Piece {

    private final String name;
    private final Side side;

    protected Piece(String name, Side side) {
        this.name = name;
        this.side = side;
    }

    public String name() {
        return name;
    }

    public Side side() {
        return side;
    }

    /**
     * 判断这个棋子的"走法形状"是否合法。
     * <p>只关心棋子怎么走，不检查是否吃自己的子、走完会不会被将军——
     * 那两件事对所有棋子都一样，交给 {@link Board#tryMove} 统一处理，避免写七遍。</p>
     */
    public abstract boolean canMove(Board board, int fromRow, int fromCol, int toRow, int toCol);

    @Override
    public String toString() {
        return side.label() + name;
    }
}
