package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放棋子阵营数据

/**
 * 阵营。
 * <p>红方在棋盘下方（行号大），黑方在上方；红方先行。</p>
 * <p>把“红/黑”做成枚举，棋子只需要保存一个 {@code Side}，
 * 原本要写两遍的红黑棋子类就可以合并成一个类 + 一个参数。</p>
 */
public enum Side {                    // 定义阵营枚举类型：只有红、黑两个值
    RED("红"), BLACK("黑");           // 枚举常量：RED代表红方、BLACK代表黑方，各自带一个中文标签

    private final String label;       // 保存该阵营的中文标签（“红”或“黑”）

    Side(String label) {              // 枚举构造方法：创建每个常量时把标签存进来
        this.label = label;           // 把传入的中文标签保存到成员变量
    }

    /** “红”或“黑”，拼提示文字时用。 */
    public String label() {           // 公开方法：获取阵营的中文标签
        return label;                 // 返回保存好的中文标签
    }

    public Side opposite() {          // 公开方法：获取对方的阵营
        return this == RED ? BLACK : RED;  // 红方返回黑方，黑方返回红方（三目运算符）
    }

    /** 兵/卒向前一步时行号的变化量：红方向上（-1），黑方向下（+1）。 */
    public int forwardStep() {        // 公开方法：返回兵卒向前走一步的行号变化量
        return this == RED ? -1 : 1;  // 红方在下方，向上是-1；黑方在上方，向下是+1
    }

    /** 这一方是否已经过河。红方过河是到了第4行及更上面，黑方过河是到了第5行及更下面。 */
    public boolean hasCrossed(int row) {  // 公开方法：判断某个行号是否已经过了楚河汉界
        return this == RED ? row <= 4 : row >= 5;  // 红方行号<=4算过河，黑方行号>=5算过河
    }

    /** 九宫：列固定 3~5，红方 7~9 行，黑方 0~2 行。 */
    public boolean inPalace(int row, int col) {  // 公开方法：判断某个坐标是否在己方九宫内
        if (col < 3 || col > 5) {                // 列号不在3到5之间（九宫的列范围）
            return false;                        // 列不合法，直接返回不在九宫
        }
        return this == RED ? row >= 7 && row <= 9 : row >= 0 && row <= 2;  // 红方九宫是7~9行，黑方九宫是0~2行
    }
}