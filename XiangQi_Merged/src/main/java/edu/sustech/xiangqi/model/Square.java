package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放棋盘坐标数据

/**
 * 棋盘上的一个交叉点：row 0~9（从上到下），col 0~8（从左到右）。
 * <p>用 record 而不是 int[]，好处是自带 equals/hashCode，
 * 可以直接放进 List 里做 {@code contains} 判断，也不会被误改。</p>
 */
public record Square(int row, int col) {  // 定义坐标记录类：row是行号，col是列号，record自动生成equals和hashCode

    public static Square of(int row, int col) {  // 静态工厂方法：根据行列创建坐标对象
        return new Square(row, col);             // 返回新建的坐标对象
    }
}