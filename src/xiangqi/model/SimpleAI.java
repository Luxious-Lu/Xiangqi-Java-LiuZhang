package xiangqi.model;  // 声明本类所在的包：模型层，和棋盘规则放在一起

import java.util.ArrayList;        // 引入可变数组：用来收集同分的候选走法
import java.util.List;             // 引入列表接口：候选走法列表的类型
import java.util.Random;           // 引入随机数：用于同分走法随机选择与扰动

/**
 * 【新增】简易象棋 AI：供“人机对战”模式下电脑执黑自动走棋。
 * <p>只做一步搜索，用启发式评分挑最划算的一步：吃子价值最高，其次避免送子，再往对方将帅方向推进。</p>
 * <p>不追求棋力，目标是让人机对战能真正跑起来、每步都合法且看起来有点章法。</p>
 */
public final class SimpleAI {      // 工具类：全部静态方法，不需要实例

    /** 候选走法：起点格与终点格。走法本身还没执行，所以不产生 Move 记录。 */
    public record Choice(Square from, Square to) { }  // 用 record 表示一步待执行的走法

    private static final Random RANDOM = new Random();  // 共享随机源，用于同分随机挑选

    private SimpleAI() { }                             // 私有构造：禁止外部创建实例

    /**
     * 为当前行棋方选择一步走法。
     *
     * @param board 棋盘模型（已包含合法走法判定，legalMovesFrom 已排除送将）
     * @return 选中的走法；无路可走或棋局已结束时返回 null
     */
    public static Choice chooseMove(Board board) {      // 公开方法：AI 的核心入口
        if (board == null || board.isGameOver()) {      // 棋盘为空或棋局已结束
            return null;                                // 无需走棋
        }
        Side me = board.currentSide();                  // 当前该走的一方（AI 自己）
        Side enemy = (me == Side.RED) ? Side.BLACK : Side.RED;  // 对方阵营

        List<Choice> best = new ArrayList<>();          // 收集当前最高分的所有走法
        int bestScore = Integer.MIN_VALUE;              // 当前最高分，初始为最小整数

        for (int r = 0; r < Board.ROWS; r++) {          // 逐行扫描棋盘
            for (int c = 0; c < Board.COLS; c++) {      // 逐列扫描棋盘
                Piece piece = board.getPieceAt(r, c);   // 取出该格棋子
                if (piece == null || piece.side() != me) {  // 空格或对方棋子
                    continue;                           // 跳过，只看自己的子
                }
                for (Square target : board.legalMovesFrom(r, c)) {  // 遍历该子的所有合法落点
                    int score = evaluate(board, enemy, r, c, target);  // 给这一步打分
                    if (score > bestScore) {            // 找到更高分
                        bestScore = score;              // 更新最高分
                        best.clear();                   // 清空旧候选
                        best.add(new Choice(new Square(r, c), target));  // 记录新候选
                    } else if (score == bestScore) {    // 与最高分相同
                        best.add(new Choice(new Square(r, c), target));  // 追加为并列候选
                    }
                }
            }
        }
        if (best.isEmpty()) {                           // 一步都走不了
            return null;                                // 交给调用方按“无路可走”处理
        }
        return best.get(RANDOM.nextInt(best.size()));   // 同分随机挑一步，避免每局走法完全一致
    }

    /**
     * 给一步棋打分：分数越高越优先。
     *
     * @param board  棋盘
     * @param enemy  对方阵营
     * @param fromR  起点行
     * @param fromC  起点列
     * @param target 终点格
     * @return 该走法的得分
     */
    private static int evaluate(Board board, Side enemy, int fromR, int fromC, Square target) {  // 私有方法：启发式评分
        Piece moving = board.getPieceAt(fromR, fromC);  // 准备移动的棋子
        if (moving == null) {                           // 理论上不会为空，做防御
            return Integer.MIN_VALUE;                   // 无效走法给最低分
        }
        int toR = target.row();                         // 终点行
        int toC = target.col();                         // 终点列
        Piece victim = board.getPieceAt(toR, toC);      // 终点上的棋子（可能为空）

        int score = 0;                                  // 初始得分

        if (victim != null) {                           // 这一步能吃子
            score += valueOf(victim) * 12;              // 吃子收益权重最高
        }

        if (isAttackedBy(board, enemy, toR, toC)) {     // 落点被对方攻击
            score -= valueOf(moving) * 8;               // 按自己这枚子的价值扣分，避免白送
        }

        Square enemyGeneral = board.findGeneral(enemy);  // 找对方将帅位置
        if (enemyGeneral != null) {                      // 对方将帅还在场上
            int before = Math.abs(fromR - enemyGeneral.row()) + Math.abs(fromC - enemyGeneral.col());  // 走之前与对方将帅的距离
            int after = Math.abs(toR - enemyGeneral.row()) + Math.abs(toC - enemyGeneral.col());       // 走之后与对方将帅的距离
            score += (before - after) * 3;               // 越靠近对方将帅加分越多，鼓励主动进攻
        }

        score += RANDOM.nextInt(7);                      // 加入少量随机扰动，让同分走法有变化

        return score;                                    // 返回最终得分
    }

    /**
     * 判断某个格子是否被指定阵营的任意棋子攻击。
     * <p>用棋子自身的 canMove 做几何判定，不做完整模拟，作为启发式足够。</p>
     *
     * @param board    棋盘
     * @param attacker 攻击方阵营
     * @param row      待检查的格子行
     * @param col      待检查的格子列
     * @return 被攻击返回 true
     */
    private static boolean isAttackedBy(Board board, Side attacker, int row, int col) {  // 私有方法：落点威胁检测
        for (int r = 0; r < Board.ROWS; r++) {           // 逐行扫描
            for (int c = 0; c < Board.COLS; c++) {       // 逐列扫描
                Piece piece = board.getPieceAt(r, c);    // 取出该格棋子
                if (piece == null || piece.side() != attacker) {  // 空格或非攻击方
                    continue;                            // 跳过
                }
                if (piece.canMove(board, r, c, row, col)) {  // 该子能否走到目标格
                    return true;                         // 能走到即视为被攻击
                }
            }
        }
        return false;                                    // 没有任何对方棋子能到达
    }

    /**
     * 棋子价值表：用于吃子收益与送子惩罚。
     *
     * @param piece 棋子
     * @return 估值（分值越大越重要）
     */
    private static int valueOf(Piece piece) {            // 私有方法：棋子估值
        if (piece instanceof General) {                  // 将/帅
            return 10000;                                // 最高价值
        }
        if (piece instanceof Rook) {                     // 车
            return 900;                                  // 车是主力
        }
        if (piece instanceof Cannon) {                   // 炮
            return 450;                                  // 炮略低于车
        }
        if (piece instanceof Horse) {                    // 马
            return 400;                                  // 马与炮接近
        }
        if (piece instanceof Elephant) {                 // 象/相
            return 200;                                  // 防守子
        }
        if (piece instanceof Advisor) {                  // 士/仕
            return 200;                                  // 防守子
        }
        if (piece instanceof Soldier) {                  // 兵/卒
            return 100;                                  // 最低价值
        }
        return 10;                                       // 兜底
    }
}
