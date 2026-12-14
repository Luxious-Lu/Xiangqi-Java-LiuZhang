package edu.sustech.xiangqi.model;

/**
 * 棋盘上的一个交叉点：row 0~9（从上到下），col 0~8（从左到右）。
 * <p>用 record 而不是 int[]，好处是自带 equals/hashCode，
 * 可以直接放进 List 里做 {@code contains} 判断，也不会被误改。</p>
 */
public record Square(int row, int col) {

    public static Square of(int row, int col) {
        return new Square(row, col);
    }
}
