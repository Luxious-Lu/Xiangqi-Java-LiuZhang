package edu.sustech.xiangqi.view;  // 声明本类所在的包：视图层，负责界面绘制

import edu.sustech.xiangqi.model.Board;  // 导入棋盘模型类，读取棋子数据
import edu.sustech.xiangqi.model.Piece;  // 导入棋子抽象类，获取棋子名字和颜色

import javax.swing.JPanel;               // Swing面板类，本类继承它作为棋盘画布
import java.awt.BasicStroke;             // 画笔线条样式，控制线宽
import java.awt.Color;                   // 颜色类
import java.awt.Dimension;               // 尺寸类，设置面板首选大小
import java.awt.Font;                    // 字体类
import java.awt.FontMetrics;             // 字体测量类，用来把文字画到正中央
import java.awt.Graphics;                // 基础绘图对象
import java.awt.Graphics2D;              // 增强版绘图对象，支持抗锯齿
import java.awt.Point;                   // 点坐标类，表示棋盘交叉点
import java.awt.RenderingHints;          // 渲染提示类，开启抗锯齿让画面平滑

// 绘制棋盘、棋子和选中效果
public final class BoardPanel extends JPanel {                 // 棋盘面板类，继承JPanel，final表示不允许被继承
    private static final long serialVersionUID = 1L;           // 序列化版本号，消除Swing组件的序列化警告
    private static final int CELL_SIZE = 52;                   // 相邻两条线之间的像素距离（格子边长）
    private static final int MARGIN = 36;                      // 棋盘四周留白的像素宽度
    private static final int PIECE_RADIUS = 21;                // 棋子圆形的半径（像素）
    private static final int HIT_RADIUS = 23;                  // 点击判定半径：鼠标落在交叉点附近23像素内都算点中

    private final Board board;                                 // 棋盘模型引用，绘制时从这里取棋子
    private int highlightedRow = -1;                           // 当前高亮（选中）棋子的行号，-1表示没有选中
    private int highlightedCol = -1;                           // 当前高亮（选中）棋子的列号，-1表示没有选中

    public BoardPanel(Board board) {                           // 棋盘面板构造方法
        this.board = board;                                    // 保存棋盘模型引用
        setBackground(new Color(239, 218, 179));               // 设置面板背景色为木棋盘一样的米黄色
        setPreferredSize(new Dimension(                        // 设置面板首选大小，让窗口刚好包住棋盘
                MARGIN * 2 + CELL_SIZE * (Board.COLS - 1),     // 宽度 = 左右留白 + 8个格子间距（9列有8个间隔）
                MARGIN * 2 + CELL_SIZE * (Board.ROWS - 1)));   // 高度 = 上下留白 + 9个格子间距（10行有9个间隔）
    }

    // 返回交叉点坐标
    public Point getIntersectionAt(int x, int y) {             // 把鼠标像素坐标换算成最近的棋盘交叉点
        int col = (int) Math.round((x - MARGIN) / (double) CELL_SIZE);  // 横向像素减去左边距再除以格距，四舍五入得到列号
        int row = (int) Math.round((y - MARGIN) / (double) CELL_SIZE);  // 纵向像素减去上边距再除以格距，四舍五入得到行号
        if (!board.isInside(row, col)) {                       // 换算出的行、列超出棋盘范围
            return null;                                       // 返回null表示这次点击无效
        }

        int dx = x - screenX(col);                             // 鼠标与最近交叉点的水平像素差
        int dy = y - screenY(row);                             // 鼠标与最近交叉点的垂直像素差
        if (dx * dx + dy * dy > HIT_RADIUS * HIT_RADIUS) {     // 距离平方超过判定半径平方（避免开根号，效率更高）
            return null;                                       // 离交叉点太远，点击无效
        }
        return new Point(col, row);                            // 命中！返回交叉点坐标，注意Point的x存列、y存行
    }

    public void showSelection(int row, int col) {              // 设置选中高亮位置，传-1表示取消高亮
        highlightedRow = row;                                  // 记录要高亮的行号
        highlightedCol = col;                                  // 记录要高亮的列号

        repaint();                                             // 触发面板重绘，让高亮圆圈马上显示/消失
    }

    @Override                                                  // 重写父类JPanel的绘制方法
    protected void paintComponent(Graphics graphics) {         // Swing每次需要重画面板时自动调用此方法
        super.paintComponent(graphics);                        // 先调用父类方法，完成背景填充等基本绘制
        Graphics2D g = (Graphics2D) graphics.create();         // 复制一个增强版画笔，用完销毁不影响原画笔
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // 开启抗锯齿，圆和文字边缘更平滑
        drawBoard(g);                                          // 绘制棋盘网格线、九宫斜线、楚河汉界
        drawPieces(g);                                         // 绘制所有棋子和选中高亮
        g.dispose();                                           // 销毁复制的画笔，释放系统资源
    }

    private void drawBoard(Graphics2D g) {                     // 绘制棋盘本身的线条和文字
        g.setColor(new Color(117, 83, 51));                    // 设置线条颜色为深棕色
        g.setStroke(new BasicStroke(1.5f));                    // 设置线宽为1.5像素

        for (int row = 0; row < Board.ROWS; row++) {           // 遍历10行
            drawGridLine(g, row, 0, row, Board.COLS - 1);      // 每一行画一条横线，从最左列连到最右列
        }
        for (int col = 0; col < Board.COLS; col++) {           // 遍历9列
            if (col == 0 || col == Board.COLS - 1) {           // 最左、最右两条边线
                drawGridLine(g, 0, col, Board.ROWS - 1, col);  // 边线一竖到底（从第0行连到第9行）
            } else {                                           // 中间的竖线被楚河汉界断开
                drawGridLine(g, 0, col, 4, col);               // 上半段：从第0行画到第4行
                drawGridLine(g, 5, col, Board.ROWS - 1, col);  // 下半段：从第5行画到第9行
            }
        }

        // 上下九宫各有两条对角线。
        drawGridLine(g, 0, 3, 2, 5);                           // 黑方九宫对角线：左上到右下
        drawGridLine(g, 0, 5, 2, 3);                           // 黑方九宫对角线：右上到左下
        drawGridLine(g, 7, 3, 9, 5);                           // 红方九宫对角线：左上到右下
        drawGridLine(g, 7, 5, 9, 3);                           // 红方九宫对角线：右上到左下

        g.setFont(new Font(Font.SERIF, Font.BOLD, 23));        // 设置字体：衬线体、加粗、23号，用来写楚河汉界
        int riverY = (screenY(4) + screenY(5)) / 2;            // 计算楚河汉界的垂直中心位置（第4、5行正中间）
        drawCenteredText(g, "楚 河", screenX(2), riverY);      // 在河界左侧写“楚 河”
        drawCenteredText(g, "汉 界", screenX(6), riverY);      // 在河界右侧写“汉 界”
    }

    private void drawPieces(Graphics2D g) {                    // 绘制棋盘上所有棋子
        for (int row = 0; row < Board.ROWS; row++) {           // 遍历每一行
            for (int col = 0; col < Board.COLS; col++) {       // 遍历每一列
                Piece piece = board.getPieceAt(row, col);      // 取出该位置的棋子
                if (piece == null) {                           // 该位置没有棋子
                    continue;                                  // 跳过，检查下一个位置
                }

                int x = screenX(col);                          // 计算该棋子圆心的水平像素坐标
                int y = screenY(row);                          // 计算该棋子圆心的垂直像素坐标
                if (row == highlightedRow && col == highlightedCol) {  // 这个位置正是当前选中的棋子
                    g.setColor(new Color(31, 120, 119));       // 设置高亮圆圈颜色为青绿色
                    g.setStroke(new BasicStroke(3));           // 高亮圆圈线宽3像素
                    int radius = PIECE_RADIUS + 5;             // 高亮圆比棋子大5像素，套在棋子外面
                    g.drawOval(x - radius, y - radius, radius * 2, radius * 2);  // 画出选中高亮圆圈
                }

                g.setColor(new Color(255, 248, 228));          // 设置棋子底色为米白色
                g.fillOval(x - PIECE_RADIUS, y - PIECE_RADIUS, PIECE_RADIUS * 2, PIECE_RADIUS * 2);  // 画实心圆作为棋子身体
                g.setColor(new Color(120, 79, 45));            // 设置棋子边框颜色为棕色
                g.setStroke(new BasicStroke(2));               // 棋子边框线宽2像素
                g.drawOval(x - PIECE_RADIUS, y - PIECE_RADIUS, PIECE_RADIUS * 2, PIECE_RADIUS * 2);  // 画出棋子外圈边框
                g.setColor(piece.isRed() ? new Color(177, 43, 39) : new Color(43, 43, 43));  // 红方棋子用红色字，黑方棋子用黑色字
                g.setFont(new Font(Font.SERIF, Font.BOLD, 28));  // 设置棋子字体：衬线体、加粗、28号
                drawCenteredText(g, piece.getName(), x, y);    // 把棋子名字（兵/卒/仕/士/帅）写在棋子正中央
            }
        }
    }

    private void drawGridLine(Graphics2D g, int fromRow, int fromCol, int toRow, int toCol) {  // 画一条从起点到终点的棋盘线
        g.drawLine(screenX(fromCol), screenY(fromRow), screenX(toCol), screenY(toRow));        // 把行列换算成像素坐标后画直线
    }

    private void drawCenteredText(Graphics2D g, String text, int x, int y) {  // 把文字画在以(x,y)为中心的位置
        FontMetrics metrics = g.getFontMetrics();                             // 获取当前字体的测量信息
        int baseline = y + (metrics.getAscent() - metrics.getDescent()) / 2;  // 计算文字基线位置，保证垂直居中
        g.drawString(text, x - metrics.stringWidth(text) / 2, baseline);      // 水平方向左移半个字宽，保证水平居中，然后画出文字
    }

    private int screenX(int col) {         // 把列号换算成屏幕水平像素坐标
        return MARGIN + col * CELL_SIZE;   // 像素x = 左边距 + 列号 × 格距
    }

    private int screenY(int row) {         // 把行号换算成屏幕垂直像素坐标
        return MARGIN + row * CELL_SIZE;   // 像素y = 上边距 + 行号 × 格距
    }
}