package edu.sustech.xiangqi.model;

/**
 * 一局棋的状态。
 * <p>顺带提供 {@link #describe()}，界面层拿它直接当显示文字，不用再写 if-else 链。</p>
 */
public enum GameStatus {
    PLAYING("对局进行中"),
    RED_WIN("红方获胜"),
    BLACK_WIN("黑方获胜"),
    DRAW("双方和棋");

    private final String description;

    GameStatus(String description) {
        this.description = description;
    }

    public boolean isOver() {
        return this != PLAYING;
    }

    public String describe() {
        return description;
    }
}
