package edu.sustech.xiangqi.controller;  // 声明本类所在的包：控制层，负责响应用户操作

import edu.sustech.xiangqi.model.Board;        // 导入棋盘模型类，走棋规则由它判断
import edu.sustech.xiangqi.model.GameStatus;   // 导入对局状态枚举，判断终局
import edu.sustech.xiangqi.model.Move;         // 导入走棋记录类，追加棋谱文字
import edu.sustech.xiangqi.model.Piece;        // 导入棋子抽象类，判断选中棋子颜色
import edu.sustech.xiangqi.model.Side;         // 导入阵营枚举，判断红黑
import edu.sustech.xiangqi.model.Square;       // 导入坐标类，列出合法落点
import edu.sustech.xiangqi.view.BoardPanel;    // 导入棋盘面板类，显示选中高亮
import edu.sustech.xiangqi.view.ChessFrame;    // 导入主窗口类，刷新回合与提示

import javax.swing.JOptionPane;      // 对话框类，弹窗确认和提示
import javax.swing.SwingUtilities;   // Swing工具类，判断鼠标按键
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
 */
public final class ChessController extends MouseAdapter {  // 象棋控制器，继承鼠标适配器

    private static final Color TURN_RED = new Color(176, 42, 38);    // 红方回合文字颜色：红色
    private static final Color TURN_BLACK = new Color(45, 45, 45);   // 黑方回合文字颜色：深灰黑
    private static final Color GAME_OVER = new Color(25, 90, 160);   // 终局回合文字颜色：蓝色

    private final Board board;            // 棋盘模型引用
    private final BoardPanel boardPanel;  // 棋盘面板引用
    private final ChessFrame frame;       // 主窗口引用

    /** 当前选中的棋子；-1 表示没选中。 */
    private int selectedRow = -1;         // 当前选中棋子的行号，-1表示没有选中
    private int selectedCol = -1;         // 当前选中棋子的列号，-1表示没有选中

    public ChessController(Board board, ChessFrame frame) {  // 构造方法：创建控制器并自动绑定界面
        this.board = board;               // 保存棋盘模型引用
        this.frame = frame;               // 保存主窗口引用
        this.boardPanel = frame.getBoardPanel();  // 从主窗口取出棋盘面板

        // 顶部三个功能按钮的事件在控制器里统一绑定，Main里不用写
        frame.getNewGameButton().addActionListener(e -> startNewGame());  // 新游戏按钮：重开一局
        frame.getResignButton().addActionListener(e -> resign());         // 认输按钮：当前方认输
        frame.getDrawButton().addActionListener(e -> offerDraw());        // 和棋按钮：双方和棋
        frame.setLoadCallback(this::clearSelection);  // 【合并】读档成功后自动清除残留选中状态

        boardPanel.addMouseListener(this);        // 棋盘面板注册鼠标点击监听（本控制器是适配器）
        boardPanel.addMouseMotionListener(this);  // 棋盘面板注册鼠标移动监听（悬停光晕）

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
            frame.setHintError("这一步不合法，试试其他落点");  // 底部显示红色错误提示
        }
    }

    private void selectPiece(int row, int col) {  // 私有方法：选中某枚棋子
        Piece piece = board.getPieceAt(row, col); // 取出该位置的棋子
        if (piece == null || piece.side() != board.currentSide()) {  // 位置为空或不是自己一方的棋子
            return;                               // 不能选中
        }
        List<Square> moves = board.legalMovesFrom(row, col);  // 计算这枚棋子所有合法落点
        if (moves.isEmpty()) {                    // 没有可走的落点（被堵死）
            frame.setHintError("这枚棋子现在不能移动");  // 红色提示
            return;                               // 不选中
        }
        selectedRow = row;                        // 记录选中棋子的行号
        selectedCol = col;                        // 记录选中棋子的列号
        boardPanel.showSelection(row, col, moves);// 棋盘面板显示选中框和合法落点提示
        frame.setHint("已选中 " + piece.side().label() + piece.name() + "，点击合法落点走棋");  // 底部提示当前选中的棋子
    }

    private void clearSelection() {               // 私有方法：清除选中状态
        selectedRow = -1;                         // 行号重置为-1
        selectedCol = -1;                         // 列号重置为-1
        boardPanel.clearSelection();              // 通知棋盘面板擦掉选中框和落点提示
        frame.setHint(ChessFrame.HINT_DEFAULT);   // 底部恢复默认提示
    }

    // ------------------------------------------------------------ 按钮

    private void startNewGame() {                 // 私有方法：新游戏处理
        int answer = JOptionPane.showConfirmDialog(frame,  // 弹出确认对话框
                "确定重新开始一局吗？当前进度会丢失。",       // 提示文字
                "新游戏", JOptionPane.YES_NO_OPTION);  // 标题和按钮选项（是/否）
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
        String side = board.currentSide().label() + "方";  // 拼出当前方名称（如“红方”）
        int answer = JOptionPane.showConfirmDialog(frame,  // 弹出确认对话框
                side + "确定认输吗？", "认输", JOptionPane.YES_NO_OPTION);  // 提示和按钮
        if (answer != JOptionPane.YES_OPTION) {   // 用户没有确认
            return;                               // 取消认输
        }
        board.resign(board.currentSide());        // 让当前方认输，对方获胜
        refreshStatus();                          // 刷新结果显示
        JOptionPane.showMessageDialog(frame, side + "认输，" + board.status().describe() + "！",  // 弹窗显示胜负结果
                "对局结束", JOptionPane.INFORMATION_MESSAGE);  // 信息提示框
    }

    private void offerDraw() {                    // 私有方法：和棋处理
        if (board.isGameOver()) {                 // 对局已结束
            return;                               // 不能再求和
        }
        int answer = JOptionPane.showConfirmDialog(frame,  // 弹出确认对话框
                "双方是否都同意和棋？", "求和", JOptionPane.YES_NO_OPTION);  // 询问双方同意
        if (answer != JOptionPane.YES_OPTION) {   // 用户没有确认
            return;                               // 取消和棋
        }
        board.agreeDraw();                        // 把对局状态设为和棋
        refreshStatus();                          // 刷新结果显示
        JOptionPane.showMessageDialog(frame, "双方同意和棋，本局判和。",  // 弹窗提示
                "对局结束", JOptionPane.INFORMATION_MESSAGE);  // 信息提示框
    }

    // ------------------------------------------------------------ 刷新界面

    private void afterMove() {                    // 私有方法：走棋成功后的界面刷新
        Move move = board.lastMove();             // 获取刚走完的这一步棋
        frame.appendMoveRecord("%3d. %s".formatted(board.history().size(), move.notation()));  // 把序号和棋谱文字追加到走棋记录
        refreshStatus();                          // 刷新回合、状态、上一步
        if (board.isGameOver()) {                 // 走完这步对局结束了（将死/困毙）
            JOptionPane.showMessageDialog(frame, board.status().describe() + "！",  // 弹窗显示胜负
                    "对局结束", JOptionPane.INFORMATION_MESSAGE);  // 信息提示框
        }
    }

    private void refreshStatus() {                // 私有方法：刷新回合/状态/上一步显示
        GameStatus status = board.status();       // 获取当前对局状态

        if (status.isOver()) {                    // 对局已结束
            frame.setTurnText("● " + status.describe(), GAME_OVER);  // 顶部回合标签显示结果文字，蓝色
            frame.setStateText(status.describe());  // 状态框显示结果
            frame.setActionButtonsEnabled(false); // 终局后禁用以防误点
        } else {                                  // 对局进行中
            Side side = board.currentSide();      // 获取当前走棋方
            boolean inCheck = board.isInCheck(side);  // 判断当前方是否被将军
            frame.setTurnText("● 轮到" + side.label() + "方走棋" + (inCheck ? " · 将军！" : ""),  // 回合标签：常规或有将军提示
                    side == Side.RED ? TURN_RED : TURN_BLACK);  // 红方红色文字、黑方黑色文字
            frame.setStateText(inCheck ? "被将军，必须应将" : "对局进行中");  // 状态框显示将军或进行中
            frame.setActionButtonsEnabled(true);  // 动作按钮保持可用
        }

        frame.setLastMoveText(board.lastMove() == null ? "尚无走棋" : board.lastMove().notation());  // 底部显示上一步文字
    }
}