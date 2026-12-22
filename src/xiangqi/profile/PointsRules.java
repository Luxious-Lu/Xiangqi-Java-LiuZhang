package xiangqi.profile;

import xiangqi.model.GameStatus;

/**
 * 积分奖励规则。
 * <p>只有人机对战（pvp，玩家执红、电脑执黑）计入积分：
 * 胜 +100、和 +40、负 +20。与友对弈是本机友谊赛、自由打谱是摆谱工具，
 * 都不产生积分，避免同一账号通过本地对局刷分。</p>
 */
public final class PointsRules {

    /** 人机对战：玩家红方获胜。 */
    public static final int PVP_WIN = 100;
    /** 人机对战：和棋。 */
    public static final int PVP_DRAW = 40;
    /** 人机对战：玩家红方落败的安慰分。 */
    public static final int PVP_LOSS = 20;

    private PointsRules() {
    }

    /** 本局应得积分；不计分的模式或未结束的对局返回 0。 */
    public static int reward(String mode, GameStatus status) {
        if (!"pvp".equals(mode) || status == null) {
            return 0;
        }
        return switch (status) {
            case RED_WIN -> PVP_WIN;
            case DRAW -> PVP_DRAW;
            case BLACK_WIN -> PVP_LOSS;
            case PLAYING -> 0;
        };
    }

    /** 该模式是否参与积分结算。 */
    public static boolean earnsPoints(String mode) {
        return "pvp".equals(mode);
    }
}
