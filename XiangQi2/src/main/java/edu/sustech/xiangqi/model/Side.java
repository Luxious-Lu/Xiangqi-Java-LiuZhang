package edu.sustech.xiangqi.model;

/**
 * 阵营。
 * <p>红方在棋盘下方（行号大），黑方在上方；红方先行。</p>
 * <p>把“红/黑”做成枚举，棋子只需要保存一个 {@code Side}，
 * 原本要写两遍的红黑棋子类就可以合并成一个类 + 一个参数。</p>
 */
public enum Side {
    RED("红"), BLACK("黑");

    private final String label;

    Side(String label) {
        this.label = label;
    }

    /** “红”或“黑”，拼提示文字时用。 */
    public String label() {
        return label;
    }

    public Side opposite() {
        return this == RED ? BLACK : RED;
    }

    /** 兵/卒向前一步时行号的变化量：红方向上（-1），黑方向下（+1）。 */
    public int forwardStep() {
        return this == RED ? -1 : 1;
    }

    /** 这一方是否已经过河。红方的地盘是 5~9 行，黑方是 0~4 行。 */
    public boolean hasCrossed(int row) {
        return this == RED ? row <= 4 : row >= 5;
    }

    /** 九宫：列固定 3~5，红方 7~9 行，黑方 0~2 行。 */
    public boolean inPalace(int row, int col) {
        if (col < 3 || col > 5) {
            return false;
        }
        return this == RED ? row >= 7 && row <= 9 : row >= 0 && row <= 2;
    }
}
