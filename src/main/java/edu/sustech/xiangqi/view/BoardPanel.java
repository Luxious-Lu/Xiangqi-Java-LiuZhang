package edu.sustech.xiangqi.view;  // 声明本类所在的包：视图层，负责界面绘制

import edu.sustech.xiangqi.model.Board;  // 导入棋盘模型类，读取棋子数据
import edu.sustech.xiangqi.model.Move;   // 导入走棋记录类，绘制上一步高亮
import edu.sustech.xiangqi.model.Piece;  // 导入棋子抽象类，获取棋子名字和颜色
import edu.sustech.xiangqi.model.Side;   // 导入阵营枚举，判断棋子颜色
import edu.sustech.xiangqi.model.Square; // 导入坐标类，定位棋盘交叉点
import edu.sustech.xiangqi.view.VisualTheme.BoardSkin;  // 【新增】棋盘皮肤配色（嵌套类型需显式导入）
import edu.sustech.xiangqi.view.VisualTheme.PieceSkin;  // 【新增】棋子皮肤配色（嵌套类型需显式导入）

import javax.swing.JPanel;               // Swing面板类，本类继承它作为棋盘画布
import java.awt.BasicStroke;             // 画笔线条样式，控制线宽
import java.awt.Color;                   // 颜色类
import java.awt.Dimension;               // 尺寸类，设置面板首选大小
import java.awt.Font;                    // 字体类
import java.awt.FontMetrics;             // 字体测量类，用来把文字画到正中央
import java.awt.GradientPaint;           // 渐变画笔，画出木纹底色
import java.awt.Graphics;                // 基础绘图对象
import java.awt.Graphics2D;              // 增强版绘图对象，支持抗锯齿
import java.awt.Point;                   // 点坐标类，表示棋盘交叉点
import java.awt.RadialGradientPaint;     // 径向渐变画笔，画出棋子弧面
import java.awt.RenderingHints;          // 渲染提示类，开启抗锯齿让画面平滑
import java.awt.geom.Point2D;            // 二维点类，径向渐变中心用
import java.util.List;                   // 列表接口，保存可落子提示点

/**
 * 棋盘视图：只负责“画”，不处理任何点击逻辑。
 *
 * <p>画的内容按从后到前的顺序：木纹底色 → 棋盘格线和九宫 → 兵/炮位标记 → “楚河 汉界”
 * → 上一步高亮 → 悬停光晕 → 棋子 → 可落子提示 → 选中框 → 将军红光 → 终局遮罩。</p>
 */
@SuppressWarnings("serial") //  Swing 组件都实现了 Serializable，但棋盘模型不需要被序列化
public final class BoardPanel extends JPanel {  // 棋盘面板类，继承JPanel，final表示不允许被继承
    private static final long serialVersionUID = 1L;  // 序列化版本号，消除Swing组件的序列化警告

    private static final int CELL = 56;        // 相邻交叉点的距离（像素）
    private static final int PIECE_R = 23;     // 棋子半径（像素）
    private static final int HIT_R = 26;       // 点击判定半径（像素）
    private static final int PAD = 34;         // 棋盘四周留白（像素）

    // 【改造】下面几个颜色去掉了 final，改为可变的静态字段：
    // 这样商城兑换“棋盘背景/棋子皮肤”后，可以整体替换配色而不用重建棋盘面板。
    private static Color LINE = new Color(122, 84, 50);        // 棋盘线条颜色：深棕色
    private static Color WOOD_LIGHT = new Color(247, 232, 201); // 木纹底色偏浅：米黄色
    private static Color WOOD_DARK = new Color(233, 206, 161);  // 木纹底色偏深：浅棕色
    private static Color RED_TEXT = new Color(176, 42, 38);     // 红方棋子文字颜色
    private static Color BLACK_TEXT = new Color(42, 42, 42);    // 黑方棋子文字颜色
    private static Color AMBER = new Color(245, 150, 40);       // 琥珀色（备用高亮色）
    private static Color FACE_LIGHT = new Color(255, 252, 242); // 【新增】棋子面渐变亮色（默认象牙白）
    private static Color FACE_MID = new Color(244, 228, 197);   // 【新增】棋子面渐变中间色
    private static Color FACE_DARK = new Color(219, 191, 148);  // 【新增】棋子面渐变暗色
    private static Color PIECE_BORDER = new Color(120, 84, 50); // 【新增】棋子外圈颜色

    private final Board board;                 // 棋盘模型引用，绘制时从这里取棋子

    // 下面这些只是“界面状态”，不参与规则判断
    private int selectedRow = -1;              // 当前选中棋子的行号，-1表示没有选中
    private int selectedCol = -1;              // 当前选中棋子的列号，-1表示没有选中
    private List<Square> targets = List.of();  // 当前选中棋子的合法落点列表，默认空
    private int hoverRow = -1;                 // 鼠标悬停的行号，-1表示不在棋盘上
    private int hoverCol = -1;                 // 鼠标悬停的列号，-1表示不在棋盘上

    public BoardPanel(Board board) {           // 棋盘面板构造方法
        this.board = board;                    // 保存棋盘模型引用
        setPreferredSize(new Dimension(        // 设置面板首选大小，让窗口刚好包住棋盘
                (Board.COLS - 1) * CELL + PAD * 2,  // 宽度 = 8个格距 + 左右留白
                (Board.ROWS - 1) * CELL + PAD * 2));  // 高度 = 9个格距 + 上下留白
        setOpaque(true);                       // 面板需要不透明，才能显示自定义背景
    }

    // ------------------------------------------------------------ 对外接口

    /**
     * 把鼠标像素坐标换算成棋盘交叉点。
     * <p>先四舍五入到最近的交叉点，再检查距离，避免点在棋子附近也误判。</p>
     */
    public Point getIntersectionAt(int x, int y) {  // 公开方法：把鼠标像素坐标换算成最近的棋盘交叉点
        int col = (int) Math.round((x - originX()) / (double) CELL);  // 横向像素减左边距再除以格距，四舍五入得到列号
        int row = (int) Math.round((y - originY()) / (double) CELL);  // 纵向像素减上边距再除以格距，四舍五入得到行号
        if (!board.isInside(row, col)) {       // 换算出的行、列超出棋盘范围
            return null;                       // 返回null表示这次点击无效
        }
        int dx = x - screenX(col);             // 鼠标与最近交叉点的水平像素差
        int dy = y - screenY(row);             // 鼠标与最近交叉点的垂直像素差
        return dx * dx + dy * dy <= HIT_R * HIT_R ? new Point(col, row) : null;  // 距离在判定半径内则命中，否则无效
    }

    /** 选中某个棋子，并把它的合法落点一起显示出来。 */
    public void showSelection(int row, int col, List<Square> targets) {  // 公开方法：设置选中棋子并显示合法落点
        this.selectedRow = row;                // 记录要高亮的行号
        this.selectedCol = col;                // 记录要高亮的列号
        this.targets = targets;                // 保存合法落点列表
        repaint();                             // 触发重绘，立刻显示选中框和提示点
    }

    public void clearSelection() {             // 公开方法：取消所有选中状态
        selectedRow = -1;                      // 行号重置为-1，表示没有选中
        selectedCol = -1;                      // 列号重置为-1，表示没有选中
        targets = List.of();                   // 清空合法落点列表
        repaint();                             // 触发重绘，擦掉选中框和提示点
    }

    /** 鼠标悬停在某个点上时给个淡淡的光晕；传 -1 表示离开棋盘。 */
    public void showHover(int row, int col) {  // 公开方法：设置鼠标悬停位置
        if (row == hoverRow && col == hoverCol) {  // 位置没有变化
            return;                            // 无需重绘，直接返回
        }
        hoverRow = row;                        // 记录新的悬停行号
        hoverCol = col;                        // 记录新的悬停列号
        repaint();                             // 触发重绘，显示或擦掉光晕
    }

    /**
     * 【新增】应用棋盘背景皮肤与棋子皮肤。
     * <p>商城兑换并“装备”后由 ChessFrame 调用，替换配色并立即重绘。</p>
     */
    public void applySkin(BoardSkin boardSkin, PieceSkin pieceSkin) {  // 公开方法：换肤
        if (boardSkin != null) {                    // 传入了棋盘皮肤
            LINE = boardSkin.line();                // 替换棋盘线条色
            WOOD_LIGHT = boardSkin.woodLight();     // 替换底色亮色
            WOOD_DARK = boardSkin.woodDark();       // 替换底色暗色
        }
        if (pieceSkin != null) {                    // 传入了棋子皮肤
            FACE_LIGHT = pieceSkin.faceLight();     // 替换棋子面亮色
            FACE_MID = pieceSkin.faceMid();         // 替换棋子面中间色
            FACE_DARK = pieceSkin.faceDark();       // 替换棋子面暗色
            PIECE_BORDER = pieceSkin.border();      // 替换棋子外圈色
        }
        repaint();                                  // 立即重绘，让新皮肤生效
    }

    // ------------------------------------------------------------ 绘制

    @Override
    protected void paintComponent(Graphics graphics) {  // 重写父类JPanel的绘制方法，Swing每次需要重画时自动调用
        super.paintComponent(graphics);        // 先调用父类方法，完成背景填充等基本绘制
        Graphics2D g = (Graphics2D) graphics.create();  // 复制一个增强版画笔，用完销毁不影响原画笔
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // 开启抗锯齿，圆和文字边缘更平滑
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);  // 开启文字抗锯齿，汉字更清晰

        paintBackground(g);                    // 绘制木纹渐变背景
        paintGrid(g);                          // 绘制棋盘格线和九宫
        paintPositionMarks(g);                 // 绘制兵/炮位小标记
        paintRiverText(g);                     // 绘制“楚河 汉界”文字
        paintLastMove(g);                      // 绘制上一步高亮
        paintHover(g);                         // 绘制鼠标悬停光晕
        paintPieces(g);                        // 绘制所有棋子
        paintTargets(g);                       // 绘制可落子提示点
        paintSelection(g);                     // 绘制选中框
        paintCheckGlow(g);                     // 绘制被将军的红光
        paintGameOver(g);                      // 绘制终局遮罩和结果卡片

        g.dispose();                           // 销毁复制的画笔，释放系统资源
    }

    private void paintBackground(Graphics2D g) {  // 私有方法：绘制木纹渐变背景
        g.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, getWidth(), getHeight(), WOOD_DARK));  // 设置从左上浅色到右下深色的渐变
        g.fillRect(0, 0, getWidth(), getHeight());  // 用渐变铺满整个面板
        // 四周叠几层很淡的线，做出一点“木板内凹”的层次
        g.setColor(new Color(LINE.getRed(), LINE.getGreen(), LINE.getBlue(), 26));  // 非常淡的线条色，透明度26（跟随皮肤）
        for (int i = 0; i < 5; i++) {          // 循环5次，画5层嵌套边框
            g.drawRect(i, i, getWidth() - 1 - i * 2, getHeight() - 1 - i * 2);  // 每层向内缩2像素画一个矩形
        }
    }

    private void paintGrid(Graphics2D g) {     // 私有方法：绘制棋盘网格线
        g.setColor(LINE);                      // 设置颜色为深棕色
        g.setStroke(new BasicStroke(1.5f));    // 设置线宽为1.5像素

        for (int row = 0; row < Board.ROWS; row++) {  // 遍历10行
            g.drawLine(screenX(0), screenY(row), screenX(Board.COLS - 1), screenY(row));  // 每一行画一条横线，从最左列连到最右列
        }
        for (int col = 0; col < Board.COLS; col++) {  // 遍历9列
            if (col == 0 || col == Board.COLS - 1) {  // 最左、最右两条边线
                g.drawLine(screenX(col), screenY(0), screenX(col), screenY(Board.ROWS - 1));  // 边线一竖到底（从第0行连到第9行）
            } else {                           // 中间的竖线在河界处断开
                g.drawLine(screenX(col), screenY(0), screenX(col), screenY(4));  // 上半段：从第0行画到第4行
                g.drawLine(screenX(col), screenY(5), screenX(col), screenY(Board.ROWS - 1));  // 下半段：从第5行画到第9行
            }
        }

        // 两个九宫的斜线
        g.drawLine(screenX(3), screenY(0), screenX(5), screenY(2));  // 黑方九宫对角线：左上到右下
        g.drawLine(screenX(5), screenY(0), screenX(3), screenY(2));  // 黑方九宫对角线：右上到左下
        g.drawLine(screenX(3), screenY(7), screenX(5), screenY(9));  // 红方九宫对角线：左上到右下
        g.drawLine(screenX(5), screenY(7), screenX(3), screenY(9));  // 红方九宫对角线：右上到左下

        // 棋盘外框
        g.setStroke(new BasicStroke(2.6f));    // 外框线更粗：2.6像素
        g.drawRect(screenX(0) - 6, screenY(0) - 6,  // 从左上角往外扩6像素开始画外框
                (Board.COLS - 1) * CELL + 12, (Board.ROWS - 1) * CELL + 12);  // 外框宽度高度都比棋盘大12像素
    }

    /** 真实棋盘上炮位和兵/卒位的“L”形小标记。 */
    private void paintPositionMarks(Graphics2D g) {  // 私有方法：绘制兵/炮位的小标记
        g.setColor(LINE);                      // 标记颜色与棋盘线一致
        g.setStroke(new BasicStroke(1.3f));    // 标记线宽1.3像素

        int[][] cannonPoints = {{2, 1}, {2, 7}, {7, 1}, {7, 7}};  // 四个炮位的坐标（黑炮2行，红炮7行）
        for (int[] point : cannonPoints) {     // 遍历四个炮位
            drawMark(g, point[0], point[1]);   // 在每个炮位画L形标记
        }
        for (int col = 0; col < Board.COLS; col += 2) {  // 遍历第0、2、4、6、8列（兵卒位置）
            drawMark(g, 3, col);               // 黑方卒位第3行画标记
            drawMark(g, 6, col);               // 红方兵位第6行画标记
        }
    }

    private void drawMark(Graphics2D g, int row, int col) {  // 私有方法：在指定点画四个角的L形小标记
        int x = screenX(col);                  // 计算该点的水平像素坐标
        int y = screenY(row);                  // 计算该点的垂直像素坐标
        int gap = 5;                           // 标记离交叉点的间距

        // 每个角只在棋盘内部那一侧画
        if (col > 0 && row > 0) {              // 左上角在棋盘内
            corner(g, x - gap, y - gap, -1, -1);  // 画左上角的L形
        }
        if (col < Board.COLS - 1 && row > 0) { // 右上角在棋盘内
            corner(g, x + gap, y - gap, 1, -1);  // 画右上角的L形
        }
        if (col > 0 && row < Board.ROWS - 1) { // 左下角在棋盘内
            corner(g, x - gap, y + gap, -1, 1);  // 画左下角的L形
        }
        if (col < Board.COLS - 1 && row < Board.ROWS - 1) {  // 右下角在棋盘内
            corner(g, x + gap, y + gap, 1, 1);  // 画右下角的L形
        }
    }

    private void corner(Graphics2D g, int x, int y, int dx, int dy) {  // 私有方法：画一个L形小标记
        g.drawLine(x, y, x + dx * 9, y);       // 水平方向画一段9像素的线段
        g.drawLine(x, y, x, y + dy * 9);       // 垂直方向画一段9像素的线段
    }

    private void paintRiverText(Graphics2D g) {  // 私有方法：绘制楚河汉界文字
        g.setFont(new Font("楷体", Font.BOLD, 26));  // 设置字体：楷体、加粗、26号
        g.setColor(new Color(118, 82, 48));    // 文字颜色为深棕色
        int riverY = (screenY(4) + screenY(5)) / 2;  // 计算河界文字的垂直中心（第4、5行中间）
        drawCentered(g, "楚 河", (screenX(1) + screenX(3)) / 2, riverY);  // 在左侧第1~3列中间写“楚 河”
        drawCentered(g, "汉 界", (screenX(5) + screenX(7)) / 2, riverY);  // 在右侧第5~7列中间写“汉 界”
    }

    private void paintLastMove(Graphics2D g) {  // 私有方法：绘制上一步高亮
        Move last = board.lastMove();          // 获取上一步棋的记录
        if (last == null) {                    // 还没有走过棋
            return;                            // 什么都不画
        }
        g.setColor(new Color(255, 183, 77, 58));  // 淡橙色半透明
        for (Square square : List.of(last.from(), last.to())) {  // 遍历起、终点两个位置
            int x = screenX(square.col());     // 计算该位置水平像素坐标
            int y = screenY(square.row());     // 计算该位置垂直像素坐标
            g.fillRoundRect(x - 26, y - 26, 52, 52, 14, 14);  // 在起点和终点画半透明圆角方块
        }
        // 终点再加一圈深一点的边，一眼能看出走到哪了
        Square to = last.to();                 // 取终点坐标
        g.setColor(new Color(240, 140, 30, 210));  // 深橙色
        g.setStroke(new BasicStroke(2.2f));    // 边框线宽2.2像素
        g.drawRoundRect(screenX(to.col()) - 26, screenY(to.row()) - 26, 52, 52, 14, 14);  // 终点点一圈深色边框
    }

    private void paintHover(Graphics2D g) {    // 私有方法：绘制鼠标悬停光晕
        if (hoverRow < 0 || board.getPieceAt(hoverRow, hoverCol) == null) {  // 悬停点不在棋盘上或没有棋子
            return;                            // 不画光晕
        }
        if (hoverRow == selectedRow && hoverCol == selectedCol) {  // 悬停点就是已选中的棋子
            return;                            // 已有选中框，不再画光晕
        }
        int x = screenX(hoverCol);             // 计算悬停位置水平像素坐标
        int y = screenY(hoverRow);             // 计算悬停位置垂直像素坐标
        int r = PIECE_R + 4;                   // 光晕半径比棋子大4像素
        g.setColor(new Color(255, 255, 255, 80));  // 白色半透明
        g.fillOval(x - r, y - r, r * 2, r * 2);  // 画一个白色半透明圆作为光晕
    }

    private void paintPieces(Graphics2D g) {   // 私有方法：绘制所有棋子
        for (int row = 0; row < Board.ROWS; row++) {  // 遍历每一行
            for (int col = 0; col < Board.COLS; col++) {  // 遍历每一列
                Piece piece = board.getPieceAt(row, col);  // 取出当前位置的棋子
                if (piece != null) {           // 该位置有棋子
                    paintPiece(g, piece, row, col);  // 绘制这枚棋子
                }
            }
        }
    }

    private void paintPiece(Graphics2D g, Piece piece, int row, int col) {  // 私有方法：绘制单枚棋子
        int x = screenX(col);                  // 计算棋子圆心的水平像素坐标
        int y = screenY(row);                  // 计算棋子圆心的垂直像素坐标

        // 1. 影子：偏移 2~3 像素的深色椭圆，让棋子“浮”起来
        g.setColor(new Color(60, 40, 20, 45));  // 深棕色半透明，做阴影
        g.fillOval(x - PIECE_R + 2, y - PIECE_R + 3, PIECE_R * 2, PIECE_R * 2);  // 在棋子右下偏移处画阴影圆

        // 2. 棋面：左上角亮、右下角暗的径向渐变，模拟木头的弧度
        g.setPaint(new RadialGradientPaint(    // 设置径向渐变画笔
                new Point2D.Float(x - 7f, y - 9f), PIECE_R * 2f,  // 渐变中心在左上偏，半径为棋子直径
                new float[]{0f, 0.65f, 1f},    // 渐变在0、0.65、1三个位置切换颜色
                new Color[]{FACE_LIGHT, FACE_MID, FACE_DARK}));  // 从亮到暗三段色（跟随棋子皮肤）
        g.fillOval(x - PIECE_R, y - PIECE_R, PIECE_R * 2, PIECE_R * 2);  // 用径向渐变填充棋子圆形
        g.setPaint(null);                      // 清除渐变，恢复纯色绘制

        // 3. 外圈 + 内圈
        g.setColor(PIECE_BORDER);              // 外圈颜色（跟随棋子皮肤）
        g.setStroke(new BasicStroke(2.2f));    // 外圈线宽2.2像素
        g.drawOval(x - PIECE_R, y - PIECE_R, PIECE_R * 2, PIECE_R * 2);  // 画棋子外圈
        g.setColor(new Color(PIECE_BORDER.getRed(), PIECE_BORDER.getGreen(), PIECE_BORDER.getBlue(), 110));  // 内圈同色半透明
        g.setStroke(new BasicStroke(1f));      // 内圈线宽1像素
        g.drawOval(x - PIECE_R + 4, y - PIECE_R + 4, (PIECE_R - 4) * 2, (PIECE_R - 4) * 2);  // 画比外圈小4像素的内圈

        // 4. 字
        g.setFont(new Font("楷体", Font.BOLD, 27));  // 设置棋子字体：楷体、加粗、27号
        g.setColor(piece.side() == Side.RED ? RED_TEXT : BLACK_TEXT);  // 红方棋子用红色字，黑方棋子用黑色字
        drawCentered(g, piece.name(), x, y);   // 把棋子名字写在棋子正中央
    }

    /** 可落子提示：空点画绿点，能吃的子画红圈。 */
    private void paintTargets(Graphics2D g) {  // 私有方法：绘制合法落点提示
        for (Square target : targets) {        // 遍历所有合法落点
            int x = screenX(target.col());     // 计算落点水平像素坐标
            int y = screenY(target.row());     // 计算落点垂直像素坐标
            if (board.hasPiece(target.row(), target.col())) {  // 落点上有敌方棋子（可吃）
                g.setColor(new Color(200, 40, 40, 190));  // 红色半透明
                g.setStroke(new BasicStroke(3f));  // 红圈线宽3像素
                int r = PIECE_R + 4;           // 红圈比棋子大4像素
                g.drawOval(x - r, y - r, r * 2, r * 2);  // 画吃子提示红圈
            } else {                           // 落点是空位（可行走）
                g.setColor(new Color(60, 150, 90, 165));  // 绿色半透明
                g.fillOval(x - 7, y - 7, 14, 14);  // 画绿色实心圆点
                g.setColor(new Color(40, 110, 65, 210));  // 深绿色
                g.setStroke(new BasicStroke(1.2f));  // 小圆点边框线宽1.2像素
                g.drawOval(x - 7, y - 7, 14, 14);  // 画绿色圆点边框
            }
        }
    }

    private void paintSelection(Graphics2D g) {  // 私有方法：绘制选中框
        if (selectedRow < 0) {                 // 没有选中的棋子
            return;                            // 不画选中框
        }
        int x = screenX(selectedCol);          // 计算选中棋子水平像素坐标
        int y = screenY(selectedRow);          // 计算选中棋子垂直像素坐标
        int r = PIECE_R + 5;                   // 选中框比棋子大5像素

        g.setColor(new Color(255, 179, 0, 85));  // 金色半透明
        g.setStroke(new BasicStroke(7f));      // 外圈线宽7像素
        g.drawOval(x - r, y - r, r * 2, r * 2);  // 画外层较粗的金色光圈
        g.setColor(new Color(226, 138, 0));    // 深金色
        g.setStroke(new BasicStroke(2.4f));    // 内圈线宽2.4像素
        g.drawOval(x - r, y - r, r * 2, r * 2);  // 画内层清晰的选中圈
    }

    /** 被将军时给将/帅套一圈红光。 */
    private void paintCheckGlow(Graphics2D g) {  // 私有方法：绘制将军红光
        if (board.isGameOver() || !board.isInCheck(board.currentSide())) {  // 对局已结束，或当前方没有被将军
            return;                            // 不画红光
        }
        Square general = board.findGeneral(board.currentSide());  // 找到当前方将/帅的位置
        if (general == null) {                 // 找不到将帅（异常情况）
            return;                            // 不画
        }
        int x = screenX(general.col());        // 计算将帅水平像素坐标
        int y = screenY(general.row());        // 计算将帅垂直像素坐标
        int r = PIECE_R + 6;                   // 红光半径比棋子大6像素

        g.setColor(new Color(220, 38, 38, 70));  // 红色半透明
        g.setStroke(new BasicStroke(9f));      // 外层红光很粗：9像素
        g.drawOval(x - r, y - r, r * 2, r * 2);  // 画大范围红光
        g.setColor(new Color(200, 30, 30));    // 鲜艳的红色
        g.setStroke(new BasicStroke(1.8f));    // 内圈线宽1.8像素
        g.drawOval(x - r, y - r, r * 2, r * 2);  // 画清晰的红色圈
    }

    /** 终局遮罩：压暗棋盘，中间放一张“结果卡片”。 */
    private void paintGameOver(Graphics2D g) {  // 私有方法：绘制终局遮罩
        if (!board.isGameOver()) {             // 对局还没结束
            return;                            // 不画遮罩
        }
        int x = screenX(0) - PAD;              // 遮罩左上角水平坐标（棋盘左边再往左留白）
        int y = screenY(0) - PAD;              // 遮罩左上角垂直坐标（棋盘上边再往上留白）
        int w = (Board.COLS - 1) * CELL + PAD * 2;  // 遮罩宽度 = 棋盘宽度 + 留白
        int h = (Board.ROWS - 1) * CELL + PAD * 2;  // 遮罩高度 = 棋盘高度 + 留白

        g.setColor(new Color(25, 20, 15, 140));  // 深色半透明
        g.fillRoundRect(x, y, w, h, 26, 26);   // 画盖住整个棋盘的半透明圆角矩形

        // 中间一块深色卡片，避免文字和棋盘线、河界文字糊在一起
        int cardWidth = 360;                   // 结果卡片宽度
        int cardHeight = 152;                  // 结果卡片高度
        int cx = getWidth() / 2;               // 卡片中心水平坐标（面板中央）
        int cy = getHeight() / 2;              // 卡片中心垂直坐标（面板中央）
        g.setColor(new Color(24, 18, 12, 212));  // 近黑色深色卡片
        g.fillRoundRect(cx - cardWidth / 2, cy - cardHeight / 2, cardWidth, cardHeight, 22, 22);  // 画结果卡片
        g.setColor(new Color(255, 214, 140, 90));  // 金色半透明
        g.setStroke(new BasicStroke(1.6f));    // 卡片边框线宽1.6像素
        g.drawRoundRect(cx - cardWidth / 2, cy - cardHeight / 2, cardWidth, cardHeight, 22, 22);  // 画卡片边框

        g.setColor(new Color(255, 214, 140));  // 金色文字
        g.setFont(new Font("楷体", Font.BOLD, 44));  // 大号楷体加粗
        drawCentered(g, board.status().describe(), cx, cy - 16);  // 在卡片中央偏上显示结果文字

        g.setFont(new Font("微软雅黑", Font.PLAIN, 15));  // 提示文字用稍小字号
        g.setColor(new Color(255, 255, 255, 200));  // 白色半透明
        drawCentered(g, "点击「新游戏」再来一局", cx, cy + 42);  // 在卡片下方提示如何重开
    }

    // ------------------------------------------------------------ 坐标

    private int originX() {                    // 私有方法：计算棋盘左边缘在面板中的像素位置
        return (getWidth() - (Board.COLS - 1) * CELL) / 2;  // 面板宽度减棋盘宽度再除以2，实现水平居中
    }

    private int originY() {                    // 私有方法：计算棋盘上边缘在面板中的像素位置
        return (getHeight() - (Board.ROWS - 1) * CELL) / 2;  // 面板高度减棋盘高度再除以2，实现垂直居中
    }

    private int screenX(int col) {             // 私有方法：把列号换算成屏幕水平像素坐标
        return originX() + col * CELL;         // 像素x = 左边缘位置 + 列号 × 格距
    }

    private int screenY(int row) {             // 私有方法：把行号换算成屏幕垂直像素坐标
        return originY() + row * CELL;         // 像素y = 上边缘位置 + 行号 × 格距
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int centerY) {  // 私有方法：把文字画在以指定点为中心的位置
        FontMetrics metrics = g.getFontMetrics();  // 获取当前字体的测量信息
        int baseline = centerY + (metrics.getAscent() - metrics.getDescent()) / 2;  // 计算文字基线位置，保证垂直居中
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);  // 水平方向左移半个字宽保证居中，然后画出文字
    }
}