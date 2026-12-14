package edu.sustech.xiangqi.model;

/**
 * 一步棋的完整记录：走的哪个棋子、从哪到哪、吃掉了什么。
 * <p>用不可变的 record，走棋历史和"上一步"都可以直接共享，不怕被改。</p>
 */
public record Move(Piece piece, Square from, Square to, Piece captured) {

    public boolean isCapture() {
        return captured != null;
    }

    /** 给界面显示的棋谱文字，例如 {@code 红 车 (9,0)→(9,4) 吃 黑 马}。 */
    public String notation() {
        String base = "%s %s (%d,%d)→(%d,%d)".formatted(
                piece.side().label(), piece.name(),
                from.row(), from.col(), to.row(), to.col());
        return isCapture()
                ? base + " 吃 " + captured.side().label() + " " + captured.name()
                : base;
    }

    @Override
    public String toString() {
        return notation();
    }
}
