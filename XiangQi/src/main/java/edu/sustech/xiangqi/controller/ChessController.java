package edu.sustech.xiangqi.controller;  // 声明本类所在的包：控制层，负责响应用户操作

import edu.sustech.xiangqi.model.Board;      // 导入棋盘模型类，走棋规则由它判断
import edu.sustech.xiangqi.model.Piece;      // 导入棋子抽象类，判断棋子颜色时要用
import edu.sustech.xiangqi.view.BoardPanel;  // 导入棋盘面板类，控制选中高亮效果
import edu.sustech.xiangqi.view.ChessFrame;  // 【新增】导入主窗口类，走棋后刷新回合显示

import javax.swing.SwingUtilities;           // Swing工具类，用来判断鼠标按的是哪个键
import java.awt.Point;                       // 点坐标类，表示鼠标点中的棋盘交叉点
import java.awt.event.MouseAdapter;          // 鼠标事件适配器，继承它只需重写需要的方法
import java.awt.event.MouseEvent;            // 鼠标事件对象，携带点击位置等信息

// 处理点击和选中状态
public class ChessController extends MouseAdapter {  // 象棋控制器，继承鼠标适配器，响应棋盘上的鼠标点击
    private final Board board;                       // 棋盘模型引用，所有走棋都交给它判断和执行
    private final BoardPanel boardPanel;             // 棋盘面板引用，用来显示/清除选中的高亮圆圈
    private ChessFrame chessFrame;                   // 【新增】主窗口引用（可为null），走棋成功后刷新回合显示

    // 默认 -1 没有选中任何棋子
    private int selectedRow = -1;  // 当前选中棋子的行号，-1表示没有选中
    private int selectedCol = -1;  // 当前选中棋子的列号，-1表示没有选中

    public ChessController(Board board, BoardPanel boardPanel) {  // 原有的构造方法（保留原方法名和参数）
        this.board = board;              // 保存棋盘模型引用
        this.boardPanel = boardPanel;    // 保存棋盘面板引用
    }

    public ChessController(Board board, BoardPanel boardPanel, ChessFrame chessFrame) {  // 【新增】带主窗口的构造方法
        this(board, boardPanel);         // 先调用原构造方法完成基本赋值
        this.chessFrame = chessFrame;    // 再保存主窗口引用，用于刷新回合显示
    }

    @Override  // 重写父类MouseAdapter的方法
    public void mouseClicked(MouseEvent event) {       // 鼠标点击棋盘时自动触发该方法
        if (!SwingUtilities.isLeftMouseButton(event)) {  // 只响应鼠标左键点击
            return;                                      // 右键、中键等其他按键直接忽略
        }

        Point position = boardPanel.getIntersectionAt(event.getX(), event.getY());  // 把鼠标像素坐标换算成棋盘交叉点（行、列）
        if (position != null) {                          // position为null说明点在棋盘外或离交叉点太远
            handleClick(position.y, position.x);         // Point中x是列、y是行，传给点击处理逻辑
        }
    }

    private void handleClick(int row, int col) {  // 处理一次有效点击的核心逻辑，参数是交叉点的行、列
        if (row == selectedRow && col == selectedCol) {  // 点击的正是当前已选中的棋子
            clearSelection();                            // 再点一次等于取消选中
            return;                                      // 处理完毕
        }

        Piece clickedPiece = board.getPieceAt(row, col);  // 取出被点击位置上的棋子
        if (selectedRow == -1) {                          // 当前还没有选中任何棋子
            if (clickedPiece != null) {                   // 点到的位置上有棋子
                select(row, col);                         // 把这枚棋子选中，显示高亮
            }
            return;                                       // 第一次点击只负责选中，结束
        }

        // 点击另一枚己方棋子时切换选择
        Piece selectedPiece = board.getPieceAt(selectedRow, selectedCol);  // 取出之前已选中的棋子
        if (clickedPiece != null && selectedPiece != null           // 前后两个位置都有棋子
                && clickedPiece.isRed() == selectedPiece.isRed()) { // 并且两枚棋子颜色相同（都是自己人）
            select(row, col);                                       // 改为选中新点击的那枚棋子
            return;                                                 // 换选完毕，不执行移动
        }

        // 移动失败时保留选择，用户可以继续选择其他落点
        if (board.tryMove(selectedRow, selectedCol, row, col)) {  // 尝试把选中的棋子走到点击位置，规则由棋盘判断
            clearSelection();                                     // 移动成功后清除选中状态
            if (chessFrame != null) {                             // 【新增】如果创建控制器时传了主窗口
                chessFrame.refreshTurnLabel();                    // 【新增】刷新界面上的“当前回合”显示
            }
        }
    }

    private void select(int row, int col) {  // 选中指定位置的棋子
        selectedRow = row;                   // 记录选中棋子的行号
        selectedCol = col;                   // 记录选中棋子的列号
        boardPanel.showSelection(row, col);  // 通知面板在该位置画高亮圆圈
    }

    private void clearSelection() {          // 清除当前选中状态
        selectedRow = -1;                    // 行号重置为-1，表示没有选中
        selectedCol = -1;                    // 列号重置为-1，表示没有选中
        boardPanel.showSelection(-1, -1);    // 通知面板擦掉高亮圆圈（传-1即不画）
    }
}
