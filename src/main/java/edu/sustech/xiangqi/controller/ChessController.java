package edu.sustech.xiangqi.controller;  // 声明本类所在的包：控制层，负责响应用户操作

import edu.sustech.xiangqi.i18n.I18n;           // 【新增】国际化管理器，所有提示与棋谱文字
import edu.sustech.xiangqi.model.Board;        // 导入棋盘模型类，走棋规则由它判断
import edu.sustech.xiangqi.model.GameStatus;   // 导入对局状态枚举，判断终局
import edu.sustech.xiangqi.model.Move;         // 导入走棋记录类，追加棋谱文字
import edu.sustech.xiangqi.model.Piece;        // 导入棋子抽象类，判断选中棋子颜色
import edu.sustech.xiangqi.model.Side;         // 导入阵营枚举，判断红黑
import edu.sustech.xiangqi.model.Square;       // 导入坐标类，列出合法落点
import edu.sustech.xiangqi.model.SimpleAI;     // 【新增】简易 AI，人机对战模式下电脑自动走棋
import edu.sustech.xiangqi.view.BoardPanel;    // 导入棋盘面板类，显示选中高亮
import edu.sustech.xiangqi.view.ChessFrame;    // 导入主窗口类，刷新回合与提示

import javax.swing.JOptionPane;      // 对话框类，弹窗确认和提示
import javax.swing.SwingUtilities;   // Swing工具类，判断鼠标按键
import javax.swing.Timer;            // 【新增】定时器，延时触发电脑走棋
import java.awt.Color;               // 颜色类，设置回合文字颜色
import java.awt.Point;               // 点坐标类，表示棋盘交叉点
import java.awt.event.MouseAdapter;  // 鼠标适配器，只重写需要的方法
import java.awt.event.MouseEvent;    // 鼠标事件对象
import java.util.List;               // 列表接口，保存合法落点

/**
 * 控制器：把鼠标点击和按钮点击翻译成对 {@link Board} 的调用，再把结果刷新到界面上。
 *
 * <p>【合并说明】本类完整采用仓库 XiangQi2 的控制器逻辑（选中/换选/将军提示/
 * 终局弹窗/按钮确认），功能比原 XiangQi 第一份控制器更完整；
 * 因新棋盘模型用 {@link Side} 表示红黑，第一份控制器里按 {@code isRed()} 判断的
 * 构造函数不再适用，统一走本版本的 {@code (Board, ChessFrame)} 构造。</p>
 *
 * <p>【新增】界面文字全部改为通过 {@link I18n} 取文案，切换语言后自动重刷状态与提示。</p>
 */
public final class ChessController extends MouseAdapter {  // 象棋控制器，继承鼠标适配器

    private static final Color TURN_RED = new Color(176, 42, 38);    // 红方回合文字颜色：红色
    private static final Color TURN_BLACK = new Color(45, 45, 45);   // 黑方回合文字颜色：深灰黑
    private static final Color GAME_OVER = new Color(25, 90, 160);   // 终局回合文字颜色：蓝色

    private final Board board;            // 棋盘模型引用
    private final BoardPanel boardPanel;  // 棋盘面板引用
    private final ChessFrame frame;       // 主窗口引用
    private final String gameMode;        // 【新增】对局模式，pvp 时电脑执黑自动走棋

    /** 【新增】电脑思考中标记：为 true 时忽略玩家点击，避免人机模式下抢走黑方棋子。 */
    private boolean aiThinking = false;   // 电脑是否正在思考

    /** 当前选中的棋子；-1 表示没选中。 */
    private int selectedRow = -1;         // 当前选中棋子的行号，-1表示没有选中
    private int selectedCol = -1;         // 当前选中棋子的列号，-1表示没有选中

    public ChessController(Board board, ChessFrame frame) {  // 构造方法：创建控制器并自动绑定界面
        this.board = board;               // 保存棋盘模型引用
        this.frame = frame;               // 保存主窗口引用
        this.boardPanel = frame.getBoardPanel();  // 从主窗口取出棋盘面板
        this.gameMode = frame.getGameMode();      // 【新增】取出对局模式，决定是否启用电脑走棋

        // 顶部三个功能按钮的事件在控制器里统一绑定，Main里不用写
        frame.getNewGameButton().addActionListener(e -> startNewGame());  // 新游戏按钮：重开一局
        frame.getResignButton().addActionListener(e -> resign());         // 认输按钮：当前方认输
        frame.getDrawButton().addActionListener(e -> offerDraw());        // 和棋按钮：双方和棋
        frame.setLoadCallback(this::clearSelection);  // 【合并】读档成功后自动清除残留选中状态

        boardPanel.addMouseListener(this);        // 棋盘面板注册鼠标点击监听（本控制器是适配器）
        boardPanel.addMouseMotionListener(this);  // 棋盘面板注册鼠标移动监听（悬停光晕）

        I18n.addListener(() -> {                  // 【新增】语言切换监听
            if (frame.isDisplayable()) {          // 对局窗口还在显示
                refreshStatus();                  // 重新刷新回合/状态/上一步文字
            }
        });

        refreshStatus();                          // 初始化一次回合/状态/上一步显示
    }

    // ------------------------------------------------------------ 鼠标

    @Override
    public void mouseClicked(MouseEvent event) {  // 重写鼠标点击事件：只处理左键
        if (!SwingUtilities.isLeftMouseButton(event)) {  // 判断点击的不是鼠标左键
            return;                               // 右键、中键直接忽略
        }
        Point point = boardPanel.getIntersectionAt(event.getX(), event.getY());  // 把像素坐标换算成棋盘交叉点
        if (point != null) {                      // 点中了一个有效的交叉点
            handleClick(point.y, point.x);        // Point中x是列、y是行，交给核心点击逻辑
        }
    }

    @Override
    public void mouseMoved(MouseEvent event) {    // 重写鼠标移动事件：更新悬停光晕
        Point point = boardPanel.getIntersectionAt(event.getX(), event.getY());  // 换算鼠标所在交叉点
        boardPanel.showHover(point == null ? -1 : point.y, point == null ? -1 : point.x);  // 有交叉点显示光晕，否则擦除
    }

    @Override
    public void mouseExited(MouseEvent event) {   // 重写鼠标离开事件：擦掉悬停光晕
        boardPanel.showHover(-1, -1);             // 传-1表示不在棋盘上
    }

    /**
     * 点击规则：没选中就选自己的子；已选中就换选自己的另一枚子，或者尝试走到点击处。
     */
    private void handleClick(int row, int col) {  // 私有方法：处理一次有效点击
        if (aiThinking) {                         // 【新增】电脑正在思考
            return;                               // 忽略玩家点击，避免抢走黑方棋子
        }
        if (board.isGameOver()) {                 // 对局已经结束
            return;                               // 棋盘上的点击不再响应
        }
        if (row == selectedRow && col == selectedCol) {  // 点击的正是当前已选中的棋子
            clearSelection();                     // 再点一次等于取消选中
            return;                               // 处理完毕
        }
        if (selectedRow < 0) {                    // 当前还没有选中任何棋子
            selectPiece(row, col);                // 尝试选中点击位置的棋子
            return;                               // 第一次点击只负责选中
        }

        Piece clicked = board.getPieceAt(row, col);  // 取出被点击位置的棋子
        if (clicked != null && clicked.side() == board.currentSide()) {  // 点到了自己一方的棋子
            selectPiece(row, col);                // 换选这枚棋子
            return;                               // 换选完毕后结束
        }

        if (board.tryMove(selectedRow, selectedCol, row, col)) {  // 尝试执行走棋（规则由棋盘判断，含吃子）
            clearSelection();                     // 移动成功后清除选中状态
            afterMove();                          // 走棋成功后刷新棋谱、回合、状态
        } else {                                  // 走棋不合法
            frame.setHintError(I18n.t("hint.illegal"));  // 【改造】底部显示红色错误提示
        }
    }

    private void selectPiece(int row, int col) {  // 私有方法：选中某枚棋子
        Piece piece = board.getPieceAt(row, col); // 取出该位置的棋子
        if (piece == null || piece.side() != board.currentSide()) {  // 位置为空或不是自己一方的棋子
            return;                               // 不能选中
        }
        List<Square> moves = board.legalMovesFrom(row, col);  // 计算这枚棋子所有合法落点
        if (moves.isEmpty()) {                    // 没有可走的落点（被堵死）
            frame.setHintError(I18n.t("hint.cannotMove"));  // 【改造】红色提示
            return;                               // 不选中
        }
        selectedRow = row;                        // 记录选中棋子的行号
        selectedCol = col;                        // 记录选中棋子的列号
        boardPanel.showSelection(row, col, moves);// 棋盘面板显示选中框和合法落点提示
        frame.setHint(I18n.t("hint.selected",     // 【改造】底部提示当前选中的棋子
                I18n.sideName(piece.side()),      // 阵营名称（多语言）
                I18n.pieceName(piece.name())));   // 棋子名称（多语言）
    }

    private void clearSelection() {               // 私有方法：清除选中状态
        selectedRow = -1;                         // 行号重置为-1
        selectedCol = -1;                         // 列号重置为-1
        boardPanel.clearSelection();              // 通知棋盘面板擦掉选中框和落点提示
        frame.setHint(ChessFrame.hintDefault());  // 【改造】底部恢复默认提示（跟随语言）
    }

    // ------------------------------------------------------------ 按钮

    private void startNewGame() {                 // 私有方法：新游戏处理
        int answer = JOptionPane.showConfirmDialog(frame,          // 弹出确认对话框
                I18n.t("msg.newGame.confirm"),                    // 【改造】提示文字
                I18n.t("msg.newGame.title"),                      // 【改造】标题
                JOptionPane.YES_NO_OPTION);                       // 按钮选项（是/否）
        if (answer != JOptionPane.YES_OPTION) {   // 用户没有点“是”
            return;                               // 取消新游戏
        }
        board.reset();                            // 棋盘模型重置为开局
        clearSelection();                         // 清空选中状态
        frame.clearMoveRecords();                 // 清空走棋记录
        frame.setActionButtonsEnabled(true);      // 恢复动作按钮可用
        refreshStatus();                          // 刷新回合、状态、上一步显示
    }

    private void resign() {                       // 私有方法：认输处理
        if (board.isGameOver()) {                 // 对局已结束
            return;                               // 不能再认输
        }
        String side = I18n.sideName(board.currentSide());  // 【改造】当前方名称（多语言）
        int answer = JOptionPane.showConfirmDialog(frame,  // 弹出确认对话框
                I18n.t("msg.resign.confirm", side),        // 【改造】提示文字
                I18n.t("msg.resign.title"),                // 【改造】标题
                JOptionPane.YES_NO_OPTION);                // 是/否
        if (answer != JOptionPane.YES_OPTION) {   // 用户没有确认
            return;                               // 取消认输
        }
        board.resign(board.currentSide());        // 让当前方认输，对方获胜
        refreshStatus();                          // 刷新结果显示
        JOptionPane.showMessageDialog(frame,                                       // 【改造】弹窗显示胜负结果
                I18n.t("msg.resign.done", side, I18n.statusText(board.status())),   // 提示文字
                I18n.t("msg.gameOver.title"),                                       // 标题
                JOptionPane.INFORMATION_MESSAGE);                                   // 信息提示框
    }

    private void offerDraw() {                    // 私有方法：和棋处理
        if (board.isGameOver()) {                 // 对局已结束
            return;                               // 不能再求和
        }
        int answer = JOptionPane.showConfirmDialog(frame,   // 弹出确认对话框
                I18n.t("msg.draw.confirm"),                 // 【改造】询问双方同意
                I18n.t("msg.draw.title"),                   // 【改造】标题
                JOptionPane.YES_NO_OPTION);                 // 是/否
        if (answer != JOptionPane.YES_OPTION) {   // 用户没有确认
            return;                               // 取消和棋
        }
        board.agreeDraw();                        // 把对局状态设为和棋
        refreshStatus();                          // 刷新结果显示
        JOptionPane.showMessageDialog(frame,      // 【改造】弹窗提示
                I18n.t("msg.draw.done"),          // 和棋结果文字
                I18n.t("msg.gameOver.title"),     // 标题
                JOptionPane.INFORMATION_MESSAGE); // 信息提示框
    }

    // ------------------------------------------------------------ 刷新界面

    private void afterMove() {                    // 私有方法：走棋成功后的界面刷新
        Move move = board.lastMove();             // 获取刚走完的这一步棋
        frame.appendMoveRecord("%3d. %s".formatted(board.history().size(), I18n.moveText(move)));  // 【改造】把序号和多语言棋谱追加到走棋记录
        refreshStatus();                          // 刷新回合、状态、上一步
        if (board.isGameOver()) {                 // 走完这步对局结束了（将死/困毙）
            JOptionPane.showMessageDialog(frame,                          // 【改造】弹窗显示胜负
                    I18n.statusText(board.status()) + "!",                // 结果文字
                    I18n.t("msg.gameOver.title"),                         // 标题
                    JOptionPane.INFORMATION_MESSAGE);                     // 信息提示框
            return;                               // 【新增】棋局已结束，不再触发电脑走棋
        }
        maybeAiMove();                            // 【新增】人机模式下轮到电脑时自动走棋
    }

    /**
     * 【新增】人机对战专用：轮到电脑（黑方）时延时自动走一步。
     * <p>玩家走完红方后由 {@link #afterMove()} 调用；电脑走完会再次进入 afterMove，
     * 那时轮到红方，本方法直接返回，不会递归。</p>
     */
    private void maybeAiMove() {                          // 私有方法：电脑走棋调度
        if (!"pvp".equals(gameMode)) {                    // 只有人机对战才让电脑走
            return;                                       // 与友对弈是双人同机，电脑不介入
        }
        if (aiThinking) {                                 // 已经在思考中
            return;                                       // 避免重复调度
        }
        if (board.isGameOver() || board.currentSide() != Side.BLACK) {  // 棋局结束或不是电脑回合
            return;                                       // 不需要电脑走
        }

        aiThinking = true;                                // 标记电脑思考中
        clearSelection();                                 // 清掉残留的选中框
        frame.setHint(I18n.t("hint.aiThinking"));         // 底部提示“电脑思考中”
        frame.setActionButtonsEnabled(false);             // 思考期间禁用按钮，避免误操作打断

        Timer timer = new Timer(450, e -> {               // 延时450毫秒，让玩家看清自己刚走的一步
            try {
                SimpleAI.Choice choice = SimpleAI.chooseMove(board);  // 让 AI 选一步走法
                if (choice != null && board.tryMove(choice.from().row(), choice.from().col(),  // 执行电脑走棋
                        choice.to().row(), choice.to().col())) {
                    afterMove();                          // 成功：刷新棋谱/回合/状态（内部会再判断是否轮到电脑）
                } else {
                    refreshStatus();                      // 无路可走或走棋失败：只刷新状态
                }
            } finally {
                aiThinking = false;                       // 无论成败都解除思考标记
                frame.setHint(ChessFrame.hintDefault());  // 【新增】电脑走完恢复默认提示
            }
        });
        timer.setRepeats(false);                          // 只触发一次
        timer.start();                                    // 启动定时器
    }

    private void refreshStatus() {                // 私有方法：刷新回合/状态/上一步显示
        GameStatus status = board.status();       // 获取当前对局状态

        if (status.isOver()) {                    // 对局已结束
            frame.setTurnText(I18n.t("turn.over", I18n.statusText(status)), GAME_OVER);  // 【改造】顶部回合标签显示结果文字，蓝色
            frame.setStateText(I18n.statusText(status));  // 【改造】状态框显示结果
            frame.setActionButtonsEnabled(false); // 终局后禁用以防误点
        } else {                                  // 对局进行中
            Side side = board.currentSide();      // 获取当前走棋方
            boolean inCheck = board.isInCheck(side);  // 判断当前方是否被将军
            frame.setTurnText(I18n.t(side == Side.RED ? "turn.red" : "turn.black")  // 【改造】回合标签：常规文案
                            + (inCheck ? I18n.t("turn.check") : ""),                // 被将军时追加提示
                    side == Side.RED ? TURN_RED : TURN_BLACK);  // 红方红色文字、黑方黑色文字
            frame.setStateText(I18n.t(inCheck ? "status.check" : "status.playing"));  // 【改造】状态框显示将军或进行中
            frame.setActionButtonsEnabled(true);  // 动作按钮保持可用
        }

        frame.setLastMoveText(board.lastMove() == null                 // 【改造】底部显示上一步文字
                ? I18n.t("lastMove.none")                              // 还没有走棋
                : I18n.moveText(board.lastMove()));                    // 多语言棋谱文字
    }
}
