package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放一步棋的记录数据

/**
 * 一步棋的完整记录：走的哪个棋子、从哪到哪、吃掉了什么。
 * <p>用不可变的 record，走棋历史和“上一步”都可以直接共享，不怕被改。</p>
 */
public record Move(Piece piece, Square from, Square to, Piece captured) {  // 定义一步棋的记录类：piece是移动的棋子，from是起点，to是终点，captured是被吃掉的棋子（无则null）

    public boolean isCapture() {      // 公开方法：判断这一步是否吃子
        return captured != null;      // 只要被吃棋子不为空，就是吃子
    }

    /** 给界面显示的棋谱文字，例如 {@code 红 车 (9,0)→(9,4) 吃 黑 马}。 */
    public String notation() {        // 公开方法：生成这步棋的棋谱文字
        String base = "%s %s (%d,%d)→(%d,%d)".formatted(  // 格式化普通走棋文字：颜色、名字、起点坐标、终点坐标
                piece.side().label(), piece.name(),       // 依次填入：阵营标签（红/黑）、棋子名字
                from.row(), from.col(), to.row(), to.col());  // 依次填入：起点行、起点列、终点行、终点列
        return isCapture()                                // 判断这步是不是吃子
                ? base + " 吃 " + captured.side().label() + " " + captured.name()  // 是吃子：在末尾追加被吃棋子的颜色和名字
                : base;                                   // 不是吃子：直接返回普通走棋文字
    }

    @Override
    public String toString() {        // 重写toString方法
        return notation();            // 直接把棋谱文字当作对象的字符串表示
    }
}