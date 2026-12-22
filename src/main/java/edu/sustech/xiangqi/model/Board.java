package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，存放棋盘核心数据

import java.util.ArrayList;        // 导入动态数组类，用来保存走棋历史
import java.util.Arrays;           // 导入数组工具类，重置棋盘时批量清空
import java.util.List;             // 导入列表接口，声明棋谱和历史用

/**
 * 棋盘：保存局面，裁决“这一步能不能走”，并记录回合、胜负和棋谱。
 *
 * <p>分工：棋子类只回答“形状对不对”，<b>所有</b>通用规则都在这里——
 * 是否轮到你、是否吃自己的子、走完会不会送将/将帅照面、是否被将死或困毙。</p>
 *
 * <p>坐标约定：row 0 在最上面（黑方底线），row 9 在最下面（红方底线）。</p>
 */
public final class Board {                    // 定义棋盘类，final表示不允许被继承

    public static final int ROWS = 10;        // 公开常量：棋盘总行数（10条横线）
    public static final int COLS = 9;         // 公开常量：棋盘总列数（9条竖线）

    /** 局面数据：grid[row][col] 为 null 表示空点。 */
    private final Piece[][] grid = new Piece[ROWS][COLS];  // 二维数组保存每个交叉点上的棋子，null表示空位

    /** 走棋记录，界面右侧的“走棋记录”和以后存档都靠它。 */
    private final List<Move> history = new ArrayList<>();  // 动态列表按顺序保存每一步棋的记录

    private Side current = Side.RED;          // 当前轮到哪一方走棋，开局默认红方先走
    private GameStatus status = GameStatus.PLAYING;  // 当前对局状态，默认进行中
    private Move lastMove;                    // 上一步棋的记录，没有走动过时为null

    public Board() {                          // 公开构造方法：创建棋盘对象时自动调用
        reset();                              // 调用重置方法，摆好开局棋子
    }

    // ---------------------------------------------------------------- 局面

    /** 恢复开局：重新摆子，并清空回合、胜负、上一步和棋谱。 */
    public void reset() {                     // 公开方法：把棋盘恢复成标准开局
        for (Piece[] row : grid) {            // 遍历每一行
            Arrays.fill(row, null);           // 把整行清空成null（没有棋子）
        }
        setupBackRank(Side.BLACK, 0);         // 把黑方底线棋子摆在第0行（车马象士将士象马车）
        setupBackRank(Side.RED, 9);           // 把红方底线棋子摆在第9行（车马相仕帅仕相马车）

        set(7, 2, new Cannon(Side.RED));      // 红方炮摆在(7,2)，即红方第2列炮位
        set(7, 6, new Cannon(Side.RED));      // 红方炮摆在(7,6)，即红方第6列炮位
        set(2, 2, new Cannon(Side.BLACK));    // 黑方炮摆在(2,2)，即黑方第2列炮位
        set(2, 6, new Cannon(Side.BLACK));    // 黑方炮摆在(2,6)，即黑方第6列炮位

        for (int col = 0; col < COLS; col += 2) {  // 遍历第0、2、4、6、8列（每隔一列放一个兵）
            set(6, col, new Soldier(Side.RED));    // 红方兵摆在第6行（己方一侧的兵线）
            set(3, col, new Soldier(Side.BLACK));  // 黑方卒摆在第3行（己方一侧的卒线）
        }

        current = Side.RED;                   // 重置回合：红方先走
        status = GameStatus.PLAYING;          // 重置状态：对局进行中
        lastMove = null;                      // 清空上一步记录
        history.clear();                      // 清空走棋历史
    }

    /** 底线一排：车 马 象 士 将 士 象 马 车。 */
    private void setupBackRank(Side side, int row) {  // 私有方法：在指定行摆下一整排底线棋子
        set(row, 0, new Rook(side));          // 最左边第0列放车
        set(row, 1, new Horse(side));         // 第1列放马
        set(row, 2, new Elephant(side));      // 第2列放象/相
        set(row, 3, new Advisor(side));       // 第3列放士/仕
        set(row, 4, new General(side));       // 第4列放将/帅（中间位置）
        set(row, 5, new Advisor(side));       // 第5列放士/仕
        set(row, 6, new Elephant(side));      // 第6列放象/相
        set(row, 7, new Horse(side));         // 第7列放马
        set(row, 8, new Rook(side));          // 最右边第8列放车
    }

    private void set(int row, int col, Piece piece) {  // 私有方法：把棋子放进指定坐标（重置开局内部使用）
        grid[row][col] = piece;               // 直接写入二维数组对应位置
    }

    // ---------------------------------------------------------------- 查询

    public boolean isInside(int row, int col) {  // 公开方法：判断行列坐标是否在棋盘范围内
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;  // 行在0~9且列在0~8才合法
    }

    public Piece getPieceAt(int row, int col) {  // 公开方法：获取指定位置上的棋子
        return isInside(row, col) ? grid[row][col] : null;  // 坐标合法才返回棋子，否则返回null防止越界
    }

    public boolean hasPiece(int row, int col) {  // 公开方法：判断指定位置是否有棋子
        return getPieceAt(row, col) != null;     // 取到非null的棋子说明该位置有子
    }

    public boolean isEmpty(int row, int col) {  // 公开方法：判断指定位置是否为空位
        return getPieceAt(row, col) == null;    // 取到null说明该位置没有子
    }

    public Side currentSide() {            // 公开方法：查询当前轮到哪一方
        return current;                    // 返回当前回合的阵营
    }

    public GameStatus status() {           // 公开方法：查询当前对局状态
        return status;                     // 返回状态枚举（进行中/红胜/黑胜/和棋）
    }

    public boolean isGameOver() {          // 公开方法：判断对局是否已经结束
        return status.isOver();            // 状态不是“进行中”就代表结束
    }

    /** 上一步棋；还没走过棋时为 null。 */
    public Move lastMove() {               // 公开方法：获取上一步棋的记录
        return lastMove;                   // 返回上一步记录对象
    }

    /** 棋谱（不可修改的副本）。 */
    public List<Move> history() {          // 公开方法：获取完整走棋历史
        return List.copyOf(history);       // 返回不可修改的副本，防止外部改动
    }

    public String lastMoveText() {         // 公开方法：获取上一步棋的文字说明
        return lastMove == null ? "" : lastMove.notation();  // 没有上一步返回空串，否则返回棋谱文字
    }

    /**
     * 数一数同一条直线（同一行或同一列）上两点之间有几个棋子，不含两端。
     * 车的通路判断、炮的炮架判断都用它。
     */
    public int countBetween(int fromRow, int fromCol, int toRow, int toCol) {  // 公开方法：统计起点终点间夹了几个棋子
        if (fromRow != toRow && fromCol != toCol) {  // 起点终点既不同行也不同列（斜线）
            // 只有同行/同列才有“中间”可言，斜着数没有意义，直接当 0 个处理
            return 0;                      // 斜线场景返回0
        }
        int stepRow = Integer.signum(toRow - fromRow);  // 行的步进方向：-1向上、0不动、+1向下
        int stepCol = Integer.signum(toCol - fromCol);  // 列的步进方向：-1向左、0不动、+1向右
        int count = 0;                    // 统计中间棋子数量的计数器，初始为0
        for (int row = fromRow + stepRow, col = fromCol + stepCol;  // 从起点旁边第一个点开始遍历
             row != toRow || col != toCol;                         // 只要还没到终点就继续
             row += stepRow, col += stepCol) {                     // 每一步都按方向继续走
            if (grid[row][col] != null) {  // 当前遍历到的位置有棋子
                count++;                   // 计数器加一
            }
        }
        return count;                      // 返回中间棋子总数
    }

    /** 找到某一方的将/帅；找不到返回 null。 */
    public Square findGeneral(Side side) {  // 公开方法：定位某方的将/帅坐标
        for (int row = 0; row < ROWS; row++) {  // 遍历每一行
            for (int col = 0; col < COLS; col++) {  // 遍历每一列
                Piece piece = grid[row][col];   // 取出当前位置的棋子
                if (piece instanceof General && piece.side() == side) {  // 是“将/帅”且属于指定阵营
                    return Square.of(row, col);  // 返回找到的坐标
                }
            }
        }
        return null;                      // 整个棋盘都没有，返回null
    }

    // ---------------------------------------------------------------- 走棋

    /**
     * 尝试走一步棋。只有全部检查通过才会真正落子并切换回合，返回是否成功。
     * <p>界面点击、AI 选点、以及“还有没有棋可走”的判定最终都走这一个入口。</p>
     */
    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {  // 公开方法：尝试把棋子从起点走到终点
        if (status.isOver() || !isLegalMove(fromRow, fromCol, toRow, toCol, current)) {  // 对局已结束或这一步本身不合法
            return false;                  // 移动失败
        }

        Piece moving = grid[fromRow][fromCol];  // 取出起点上正在移动的棋子
        Piece captured = grid[toRow][toCol];    // 取出终点上可能被吃掉的棋子（吃子功能）
        grid[fromRow][fromCol] = null;          // 起点清空，棋子离开
        grid[toRow][toCol] = moving;            // 终点放入移动的棋子（覆盖被吃棋子，实现吃子）

        lastMove = new Move(moving, Square.of(fromRow, fromCol), Square.of(toRow, toCol), captured);  // 生成一步棋的记录并保存
        history.add(lastMove);                  // 把这步棋追加进棋谱列表

        current = current.opposite();           // 切换到对方回合
        // 换人之后，如果对方一步合法棋都没有，就是被将死或困毙——两种都判对方赢
        if (!hasAnyLegalMove(current)) {        // 对方不存在任何合法走法
            status = current == Side.RED ? GameStatus.BLACK_WIN : GameStatus.RED_WIN;  // 对方是红方则黑胜，对方是黑方则红胜
        }
        return true;                            // 返回移动成功
    }

    /** 规则裁决：它只看不改，所以可以被反复调用来“试走”。 */
    private boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol, Side side) {  // 私有方法：判断一步棋是否满足全部基本规则
        if (!isInside(fromRow, fromCol) || !isInside(toRow, toCol)) {  // 起点或终点超出棋盘
            return false;                      // 坐标非法，直接失败
        }
        Piece piece = grid[fromRow][fromCol];  // 取出起点的棋子
        if (piece == null || piece.side() != side) {  // 起点是空位，或者不是当前回合方的棋子
            return false;                      // 无子可走或未轮到自己，失败
        }
        if (fromRow == toRow && fromCol == toCol) {  // 起点和终点是同一个位置
            return false;                      // 原地踏步不算走棋，失败
        }
        Piece target = grid[toRow][toCol];     // 取出终点的棋子
        if (target != null && target.side() == side) {  // 终点有棋子且是自己人
            return false;                      // 不能吃自己的子，失败
        }
        if (!piece.canMove(this, fromRow, fromCol, toRow, toCol)) {  // 该棋子的走法形状本身不合法
            return false;                      // 走法不符合规则，失败
        }
        return safeAfterMove(fromRow, fromCol, toRow, toCol);  // 最后检查走完后自己将帅是否安全
    }

    /**
     * 在棋盘上真的挪一下再挪回来，检查走完之后自己的将/帅是否安全。
     * <p>棋盘只有 10×9，这样做比维护一份副本简单得多。</p>
     */
    private boolean safeAfterMove(int fromRow, int fromCol, int toRow, int toCol) {  // 私有方法：模拟走棋后检查己方将帅安全
        Piece moving = grid[fromRow][fromCol];  // 暂存起点要移动的棋子
        Piece captured = grid[toRow][toCol];    // 暂存终点可能被吃的棋子

        grid[fromRow][fromCol] = null;          // 先模拟：起点清空
        grid[toRow][toCol] = moving;            // 先模拟：终点放入移动棋子
        boolean safe = !isInCheck(moving.side());  // 走完后己方将帅没被将军说明安全
        grid[fromRow][fromCol] = moving;        // 还原：把棋子放回起点
        grid[toRow][toCol] = captured;          // 还原：把终点恢复成原样

        return safe;                            // 返回走完后是否安全
    }

    /**
     * 某一方的将/帅是否正被将军。
     * <p>两种情况：有敌子能一步吃掉它，或者双方将帅照面。</p>
     */
    public boolean isInCheck(Side side) {       // 公开方法：判断某方是否正被将军
        Square general = findGeneral(side);     // 找到该方的将/帅位置
        if (general == null) {                  // 该方已经没有将帅（理论上不会发生）
            return false;                       // 不算被将军
        }
        return isAttackedBy(general, side.opposite()) || generalsFaceEachOther();  // 被敌方棋子攻击，或双方将帅照面，都算将军
    }

    private boolean isAttackedBy(Square target, Side attacker) {  // 私有方法：判断一个位置能否被某方的任意棋子攻击到
        for (int row = 0; row < ROWS; row++) {  // 遍历每一行
            for (int col = 0; col < COLS; col++) {  // 遍历每一列
                Piece piece = grid[row][col];   // 取出当前位置的棋子
                if (piece != null && piece.side() == attacker  // 该位置有棋子且属于攻击方
                        && piece.canMove(this, row, col, target.row(), target.col())) {  // 并且这个棋子能按规则走到目标位置
                    return true;                // 存在能攻击到目标的棋子，返回true
                }
            }
        }
        return false;                           // 没有任何棋子能攻击到目标
    }

    /** 将帅在同一列且中间没有任何棋子。 */
    private boolean generalsFaceEachOther() {   // 私有方法：判断双方将帅是否直接照面（中间无子）
        Square red = findGeneral(Side.RED);     // 找红方帅的位置
        Square black = findGeneral(Side.BLACK); // 找黑方将的位置
        if (red == null || black == null || red.col() != black.col()) {  // 任何一方没有将帅，或两将不在同一列
            return false;                       // 不构成照面条件
        }
        int from = Math.min(red.row(), black.row()) + 1;  // 从两个将帅之间靠上那个的下一行开始检查
        int to = Math.max(red.row(), black.row());        // 到两个将帅之间靠下那个所在行结束
        for (int row = from; row < to; row++) {  // 遍历两将帅之间的所有行
            if (grid[row][red.col()] != null) {  // 中间这一列有棋子隔开
                return false;                    // 有子隔开，不算照面
            }
        }
        return true;                             // 中间完全空，算照面将军
    }

    /** 某一方是否还有至少一步合法棋（将死/困毙的判断基础）。 */
    public boolean hasAnyLegalMove(Side side) {  // 公开方法：判断某方是否还存在合法走法
        for (int row = 0; row < ROWS; row++) {   // 遍历每一行
            for (int col = 0; col < COLS; col++) {  // 遍历每一列
                Piece piece = grid[row][col];      // 取出当前位置的棋子
                if (piece != null && piece.side() == side && !legalMovesFrom(row, col).isEmpty()) {  // 是本方棋子且存在合法落点
                    return true;                   // 有棋可走
                }
            }
        }
        return false;                              // 所有棋子都没有合法走法
    }

    /**
     * 某个棋子所有合法的落点。
     * <p>界面选中棋子后画提示点用，也顺便给“这一步能不能走”提供了数据。</p>
     */
    public List<Square> legalMovesFrom(int row, int col) {  // 公开方法：列出某个位置棋子的全部合法落点
        Piece piece = getPieceAt(row, col);       // 取出该位置的棋子
        if (piece == null) {                      // 位置没有棋子
            return List.of();                     // 返回空列表
        }
        List<Square> targets = new ArrayList<>(); // 创建列表存放所有合法落点
        for (int toRow = 0; toRow < ROWS; toRow++) {  // 遍历所有可能的终点行
            for (int toCol = 0; toCol < COLS; toCol++) {  // 遍历所有可能的终点列
                if (isLegalMove(row, col, toRow, toCol, piece.side())) {  // 这一步行棋符合全部规则
                    targets.add(Square.of(toRow, toCol));  // 把合法落点加入列表
                }
            }
        }
        return targets;                           // 返回全部合法落点
    }

    // ---------------------------------------------------------------- 结束

    /** 认输：轮到走棋的一方认输，对方获胜。 */
    public void resign(Side side) {               // 公开方法：某方认输
        if (!status.isOver()) {                   // 对局还没结束时才有效
            status = side == Side.RED ? GameStatus.BLACK_WIN : GameStatus.RED_WIN;  // 红方认输则黑胜，黑方认输则红胜
        }
    }

    /** 双方同意，本局和棋。 */
    public void agreeDraw() {                     // 公开方法：双方同意和棋
        if (!status.isOver()) {                   // 对局还没结束时才有效
            status = GameStatus.DRAW;             // 把状态设置为双方和棋
        }
    }

    // ===================== 【新增】兼容原版 XiangQi 存档/读档用的方法 =====================

    /** 查询当前回合是否为红方（原版存读档依赖这个方法名）。 */
    public boolean isRedTurn() {                  // 公开方法：判断当前是否轮到红方
        return current == Side.RED;               // 当前阵营是红方就返回true
    }

    /** 设置当前回合，读档恢复局面时使用（红方=true，黑方=false）。 */
    public void setRedTurn(boolean redTurn) {     // 公开方法：按布尔值设置当前回合
        current = redTurn ? Side.RED : Side.BLACK;  // true设为红方，false设为黑方
    }

    /** 清空整个棋盘，读档前先把旧棋子全部移除。 */
    public void clearPieces() {                   // 公开方法：清空所有棋子
        for (int row = 0; row < ROWS; row++) {    // 遍历每一行
            Arrays.fill(grid[row], null);         // 把该行整体清空成null（无棋子）
        }
    }

    /** 在指定位置直接放置棋子，读档恢复时使用。 */
    public void setPieceAt(int row, int col, Piece piece) {  // 公开方法：把棋子直接放到指定坐标
        if (isInside(row, col)) {                 // 先检查坐标合法性，防止坏数据越界
            grid[row][col] = piece;               // 合法才写入棋子
        }
    }

    /** 读档完成后重置对局状态，保证从存档继续时是一局正常进行的棋。 */
    public void markLoaded() {                    // 公开方法：读档成功后被调用
        status = GameStatus.PLAYING;              // 状态恢复为对局进行中
        lastMove = null;                          // 上一步记录清空（存档不恢复走棋记录）
        history.clear();                          // 棋谱清空（从读档点重新记录）

    }
}