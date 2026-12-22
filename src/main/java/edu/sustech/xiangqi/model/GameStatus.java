package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放对局状态数据

/**
 * 一局棋的状态。
 * <p>顺带提供 {@link #describe()}，界面层拿它直接当显示文字，不用再写 if-else 链。</p>
 */
public enum GameStatus {              // 定义对局状态枚举类型
    PLAYING("对局进行中"),            // 状态常量：对局正在进行
    RED_WIN("红方获胜"),              // 状态常量：红方获胜
    BLACK_WIN("黑方获胜"),            // 状态常量：黑方获胜
    DRAW("双方和棋");                 // 状态常量：双方和棋

    private final String description; // 保存每个状态对应给用户看的中文描述

    GameStatus(String description) {  // 枚举构造方法：把描述文字传入并保存
        this.description = description;  // 保存中文描述到成员变量
    }

    public boolean isOver() {         // 公开方法：判断对局是否已经结束
        return this != PLAYING;       // 只要不是PLAYING（进行中）就代表已经结束
    }

    public String describe() {        // 公开方法：获取状态的中文描述
        return description;           // 返回保存的中文描述字符串
    }
}