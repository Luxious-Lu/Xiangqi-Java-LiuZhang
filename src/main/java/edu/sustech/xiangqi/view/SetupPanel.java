package edu.sustech.xiangqi.view;  // 声明本类所在的包：视图层

import edu.sustech.xiangqi.model.Advisor;      // 士/仕棋子
import edu.sustech.xiangqi.model.Board;        // 棋盘常量：行数与列数
import edu.sustech.xiangqi.model.Cannon;       // 炮棋子
import edu.sustech.xiangqi.model.Elephant;     // 象/相棋子
import edu.sustech.xiangqi.model.General;      // 将/帅棋子
import edu.sustech.xiangqi.model.Horse;        // 马棋子
import edu.sustech.xiangqi.model.Piece;        // 棋子抽象类
import edu.sustech.xiangqi.model.Rook;         // 车棋子
import edu.sustech.xiangqi.model.Side;         // 红黑阵营枚举
import edu.sustech.xiangqi.model.Soldier;      // 兵/卒棋子

import javax.swing.JPanel;                     // Swing面板基类
import java.awt.BasicStroke;                   // 线宽与虚线样式
import java.awt.Color;                         // 颜色类
import java.awt.Dimension;                     // 尺寸类
import java.awt.Font;                          // 字体类
import java.awt.FontMetrics;                   // 字体度量，用于文字居中
import java.awt.GradientPaint;                 // 线性渐变画笔
import java.awt.Graphics;                      // 基础画笔
import java.awt.Graphics2D;                    // 2D画笔，支持抗锯齿与渐变
import java.awt.Point;                         // 整型点坐标
import java.awt.RadialGradientPaint;           // 径向渐变画笔（棋子棋面）
import java.awt.RenderingHints;                // 渲染提示（抗锯齿开关）
import java.awt.event.MouseAdapter;            // 鼠标适配器，只重写需要的方法
import java.awt.event.MouseEvent;              // 鼠标事件
import java.awt.geom.Point2D;                  // 浮点点坐标（径向渐变中心）
import java.util.ArrayDeque;                   // 【新增】双端队列，用作撤回栈
import java.util.Deque;                        // 【新增】双端队列接口

/**
 * 【新增】自由打谱画布：上下两个棋子托盘 + 中间空棋盘，用于摆出任意局面。
 *
 * <p>交互规则：</p>
 * <ul>
 *   <li>点托盘里的棋子 → 选中它（金色圆环）；</li>
 *   <li>点棋盘交叉点 → 把选中的棋子放到该点；</li>
 *   <li>点棋盘上已有的棋子 → 选中它，再点别的空点即可移动；</li>
 *   <li>点已选中的棋子或点棋盘外 → 取消选中。</li>
 * </ul>
 *
 * <p>每方 16 枚棋子始终存在：要么在托盘槽位里，要么在棋盘上，数量不会变。
 * 托盘槽位固定，棋子被取走后原位留下虚线空圈，方便看出还剩哪些没摆。</p>
 */
public final class SetupPanel extends JPanel {  // 摆谱画布，继承 JPanel

    private static final long serialVersionUID = 1L;  // 序列化版本号，消除警告

    private static final int CELL = 56;         // 相邻交叉点距离（像素），与对局棋盘一致
    private static final int PIECE_R = 23;      // 棋子半径（像素）
    private static final int HIT_R = 26;        // 点击判定半径（像素）
    private static final int PAD = 34;          // 棋盘四周留白（像素）
    private static final int TRAY_ROW_H = 50;   // 托盘每行高度（像素）
    private static final int TRAY_H = TRAY_ROW_H * 2;  // 托盘总高度：两行
    private static final int BOARD_W = (Board.COLS - 1) * CELL;  // 棋盘网格宽度
    private static final int BOARD_H = (Board.ROWS - 1) * CELL;  // 棋盘网格高度
    private static final int WIDTH = BOARD_W + PAD * 2;          // 面板总宽
    private static final int HEIGHT = TRAY_H * 2 + BOARD_H + PAD * 2;  // 面板总高：上下托盘 + 棋盘

    private static final Color LINE = new Color(122, 84, 50);          // 棋盘线条：深棕
    private static final Color WOOD_LIGHT = new Color(247, 232, 201);  // 木纹亮色
    private static final Color WOOD_DARK = new Color(233, 206, 161);   // 木纹暗色
    private static final Color RED_TEXT = new Color(176, 42, 38);      // 红方棋子文字色
    private static final Color BLACK_TEXT = new Color(42, 42, 42);     // 黑方棋子文字色
    private static final Color FACE_LIGHT = new Color(255, 252, 242);  // 棋子面亮色
    private static final Color FACE_MID = new Color(244, 228, 197);    // 棋子面中间色
    private static final Color FACE_DARK = new Color(219, 191, 148);   // 棋子面暗色
    private static final Color PIECE_BORDER = new Color(120, 84, 50);  // 棋子外圈色
    private static final Color PICK = new Color(240, 170, 40);         // 选中高亮金色

    /** 托盘 16 个槽位的棋子类型，顺序为：车马象士将士象马车 / 炮炮 / 卒卒卒卒卒。 */
    private static final String[] SLOT_KIND = {
            "rook", "horse", "elephant", "advisor", "general", "advisor", "elephant", "horse", "rook",  // 第一行9枚
            "cannon", "cannon",                                                                        // 第二行：两门炮
            "soldier", "soldier", "soldier", "soldier", "soldier"                                      // 第二行：五个兵卒
    };

    private final Piece[][] cells = new Piece[Board.ROWS][Board.COLS];  // 棋盘上每个交叉点的棋子，null表示空
    private final Piece[] blackSlots = new Piece[16];  // 黑方托盘槽位，null表示这枚棋子已放到棋盘
    private final Piece[] redSlots = new Piece[16];    // 红方托盘槽位，null表示这枚棋子已放到棋盘

    private Piece picked;          // 当前选中的棋子，null表示没有选中
    private int pickedSide;        // 选中棋子来自哪一方：1=黑，2=红
    private int pickedSlot = -1;   // 选中棋子来自托盘的槽位索引，-1表示来自棋盘
    private int pickedRow = -1;    // 选中棋子来自棋盘时的行号，-1表示来自托盘
    private int pickedCol = -1;    // 选中棋子来自棋盘时的列号

    private Runnable onPlacementChange;  // 棋盘局面变化回调，窗口用它刷新底部提示

    private final Deque<Snapshot> undoStack = new ArrayDeque<>();  // 【新增】撤回栈：每次落子/移动前压入一份局面快照
    private static final int UNDO_LIMIT = 200;                     // 【新增】撤回栈最大深度，防止长时间摆谱占内存

    /** 【新增】局面快照：棋盘与两侧托盘槽位的副本，用于“撤回”恢复上一步。 */
    private record Snapshot(Piece[][] cells, Piece[] blackSlots, Piece[] redSlots) { }

    /** 构造：铺满两个托盘，清空棋盘，注册鼠标监听。 */
    public SetupPanel() {                                 // 构造方法
        for (int i = 0; i < 16; i++) {                    // 逐个填充托盘槽位
            blackSlots[i] = createPiece(Side.BLACK, SLOT_KIND[i]);  // 上托盘放黑方 16 枚
            redSlots[i] = createPiece(Side.RED, SLOT_KIND[i]);      // 下托盘放红方 16 枚
        }
        setPreferredSize(new Dimension(WIDTH, HEIGHT));   // 固定画布尺寸，窗口包住即可
        setOpaque(true);                                  // 不透明，才能画自己的木色背景
        addMouseListener(new MouseAdapter() {             // 注册鼠标点击监听
            @Override
            public void mousePressed(MouseEvent event) {  // 按下即响应，操作更跟手
                handleClick(event.getX(), event.getY());  // 统一交给点击处理
            }
        });
    }

    /** 设置局面变化回调（窗口注册，用来刷新提示文字）。 */
    public void setOnPlacementChange(Runnable callback) {  // 公开方法：注册回调
        this.onPlacementChange = callback;                 // 保存回调
    }

    /** 棋盘上已经摆了多少枚棋子。 */
    public int placedCount() {                             // 公开方法：统计已摆放数量
        int count = 0;                                     // 计数器
        for (int r = 0; r < Board.ROWS; r++) {             // 遍历行
            for (int c = 0; c < Board.COLS; c++) {         // 遍历列
                if (cells[r][c] != null) {                 // 该点有棋子
                    count++;                               // 计数加一
                }
            }
        }
        return count;                                      // 返回总数
    }

    /** 清空棋盘：把棋盘上的棋子全部收回各自托盘，选中状态一并取消。 */
    public void clearBoard() {                             // 公开方法：清空棋盘
        if (placedCount() > 0) {                           // 【新增】棋盘上有棋子才值得记录
            pushUndo();                                    // 记录清空前的局面，便于撤回
        }
        for (int r = 0; r < Board.ROWS; r++) {             // 遍历行
            for (int c = 0; c < Board.COLS; c++) {         // 遍历列
                Piece piece = cells[r][c];                 // 取出该点棋子
                if (piece != null) {                       // 有棋子才处理
                    returnPieceToTray(piece);              // 放回托盘对应槽位
                    cells[r][c] = null;                    // 棋盘该点清空
                }
            }
        }
        clearPick();                                       // 取消选中
        repaint();                                         // 重绘
        fireChange();                                      // 通知窗口刷新提示
    }

    // ------------------------------------------------------------ 撤回与导出

    /** 【新增】把当前局面压入撤回栈：棋盘逐行复制，两侧托盘各复制一份。 */
    private void pushUndo() {                              // 私有方法：记录快照
        Piece[][] cellsCopy = new Piece[Board.ROWS][Board.COLS];  // 新建棋盘副本
        for (int r = 0; r < Board.ROWS; r++) {             // 逐行处理
            cellsCopy[r] = cells[r].clone();               // 该行引用整体复制
        }
        undoStack.push(new Snapshot(cellsCopy, blackSlots.clone(), redSlots.clone()));  // 压入栈顶
        while (undoStack.size() > UNDO_LIMIT) {            // 超过深度上限
            undoStack.removeLast();                        // 丢掉最早的一份快照
        }
    }

    /** 【新增】撤回上一步：恢复到上一次落子/移动/清空之前的局面。 */
    public boolean undo() {                                // 公开方法：撤回一步
        if (undoStack.isEmpty()) {                         // 没有可撤回的操作
            return false;                                  // 返回失败，由窗口给出提示
        }
        Snapshot snapshot = undoStack.pop();               // 取出最近一份快照
        for (int r = 0; r < Board.ROWS; r++) {             // 逐行恢复棋盘
            System.arraycopy(snapshot.cells()[r], 0, cells[r], 0, Board.COLS);  // 覆盖该行内容
        }
        System.arraycopy(snapshot.blackSlots(), 0, blackSlots, 0, 16);  // 恢复黑方托盘槽位
        System.arraycopy(snapshot.redSlots(), 0, redSlots, 0, 16);      // 恢复红方托盘槽位
        clearPick();                                       // 取消选中，避免指向已经不存在的棋子
        repaint();                                         // 重绘画布
        fireChange();                                      // 通知窗口刷新“已摆放 N 枚”
        return true;                                       // 撤回成功
    }

    /** 【新增】撤回栈里还剩多少步（窗口据此决定撤回按钮是否可点）。 */
    public int undoDepth() {                               // 公开方法：可撤回步数
        return undoStack.size();                           // 返回栈大小
    }

    /** 【新增】红黑双方的将/帅是否都已经摆到棋盘上。 */
    public boolean hasBothGenerals() {                     // 公开方法：检查双方将帅
        boolean red = false;                               // 红帅是否已摆
        boolean black = false;                             // 黑将是否已摆
        for (int r = 0; r < Board.ROWS; r++) {             // 遍历行
            for (int c = 0; c < Board.COLS; c++) {         // 遍历列
                Piece piece = cells[r][c];                 // 取出该点棋子
                if (piece instanceof General) {            // 判断是不是将/帅
                    if (piece.side() == Side.RED) {        // 红方
                        red = true;                        // 记下红帅已摆
                    } else {                               // 黑方
                        black = true;                      // 记下黑将已摆
                    }
                }
            }
        }
        return red && black;                               // 两边都有才算通过
    }

    /** 【新增】把摆好的局面导出成可以直接对弈的 Board（红方先行、状态为进行中）。 */
    public Board toBoard() {                               // 公开方法：导出局面
        Board board = new Board();                         // 新建棋盘（内部会先摆标准开局）
        board.clearPieces();                               // 清掉标准开局
        for (int r = 0; r < Board.ROWS; r++) {             // 遍历行
            for (int c = 0; c < Board.COLS; c++) {         // 遍历列
                if (cells[r][c] != null) {                 // 该点有棋子
                    board.setPieceAt(r, c, cells[r][c]);   // 原样放到棋盘上
                }
            }
        }
        board.setRedTurn(true);                            // 红方先行
        board.markLoaded();                                // 重置为“对局进行中”，清空棋谱与上一步
        return board;                                      // 返回可对弈的棋盘
    }

    // ------------------------------------------------------------ 交互

    /** 统一处理一次鼠标点击：先看托盘，再看棋盘。 */
    private void handleClick(int x, int y) {               // 私有方法：点击分发
        double s = scale();                                // 【新增】与绘制一致的缩放比例
        if (s != 1.0) {                                    // 【新增】面板被压小时先把点击坐标换算回设计坐标
            x = (int) Math.round(x / s);                   // 水平换算
            y = (int) Math.round(y / s);                   // 垂直换算
        }
        int side = hitTraySide(x, y);                      // 判断是否点在某个托盘棋子上
        if (side != 0) {                                   // 点中了托盘区域
            int index = hitTrayIndex(x, y, side);          // 取出具体槽位
            Piece[] slots = side == 1 ? blackSlots : redSlots;  // 对应方的槽位数组
            if (index < 0 || slots[index] == null) {       // 空槽或没命中
                return;                                    // 空槽点了没反应
            }
            Piece piece = slots[index];                    // 该槽位里的棋子
            if (picked == piece) {                         // 再次点击同一枚棋子
                clearPick();                               // 取消选中
                repaint();                                 // 重绘
                return;                                    // 处理结束
            }
            putBackHeld();                                 // 之前拿着的棋子先归位
            picked = piece;                                // 选中这枚棋子
            pickedSide = side;                             // 记录它属于哪一方
            pickedSlot = index;                            // 记录槽位
            pickedRow = -1;                                // 不是来自棋盘
            pickedCol = -1;                                // 不是来自棋盘
            repaint();                                     // 重绘显示金色圆环
            return;                                        // 处理结束
        }

        Point point = getIntersectionAt(x, y);             // 换算成棋盘交叉点
        if (point == null) {                               // 点在棋盘外
            clearPick();                                   // 取消选中
            repaint();                                     // 重绘
            return;                                        // 处理结束
        }
        int row = point.y;                                 // 交叉点行号
        int col = point.x;                                 // 交叉点列号

        if (picked == null) {                              // 手上没有棋子
            if (cells[row][col] != null) {                 // 该点已有棋子
                picked = cells[row][col];                  // 直接选中它，准备移动
                pickedSlot = -1;                           // 不是来自托盘
                pickedRow = row;                           // 记住原位置行
                pickedCol = col;                           // 记住原位置列
                pickedSide = picked.side() == Side.BLACK ? 1 : 2;  // 记录阵营
                repaint();                                 // 重绘高亮
            }
            return;                                        // 处理结束
        }

        if (cells[row][col] == picked) {                   // 点回了这枚棋子原来所在的位置
            clearPick();                                   // 视为取消选中
            repaint();                                     // 重绘
            return;                                        // 处理结束
        }

        pushUndo();                                        // 【新增】落子前先记录当前局面，供“撤回”使用
        Piece occupied = cells[row][col];                  // 目标点上的棋子（可能为空）
        if (occupied != null) {                            // 目标点已经有别的棋子
            returnPieceToTray(occupied);                   // 把那枚棋子先收回托盘
        }
        if (pickedSlot >= 0) {                             // 棋子来自托盘
            Piece[] slots = pickedSide == 1 ? blackSlots : redSlots;  // 对应方槽位
            slots[pickedSlot] = null;                      // 托盘槽位清空
        }
        if (pickedRow >= 0) {                              // 棋子来自棋盘
            cells[pickedRow][pickedCol] = null;            // 原位置清空
        }
        cells[row][col] = picked;                          // 把棋子放到目标点
        clearPick();                                       // 放好后取消选中
        repaint();                                         // 重绘
        fireChange();                                      // 通知窗口刷新提示
    }

    /** 把手上拿着但还没放下的棋子送回原处（点别的棋子时调用）。 */
    private void putBackHeld() {                           // 私有方法：归还未放置的选中棋子
        if (picked == null) {                              // 没拿棋子
            return;                                        // 直接返回
        }
        if (pickedSlot >= 0) {                             // 来自托盘：托盘槽位本来就没清空，无需处理
            clearPick();                                   // 只清掉选中标记
            return;                                        // 返回
        }
        clearPick();                                       // 来自棋盘：棋盘上也没清空，只清标记
    }

    /** 把一枚棋子放回它所属阵营的托盘槽位，优先放回同类型的空槽。 */
    private void returnPieceToTray(Piece piece) {          // 私有方法：棋子回托盘
        Piece[] slots = piece.side() == Side.BLACK ? blackSlots : redSlots;  // 对应方槽位
        String kind = kindOf(piece);                       // 这枚棋子的类型
        for (int i = 0; i < 16; i++) {                     // 第一轮：找同类型的空槽
            if (slots[i] == null && SLOT_KIND[i].equals(kind)) {  // 类型匹配且为空
                slots[i] = piece;                          // 放回该槽
                return;                                    // 完成
            }
        }
        for (int i = 0; i < 16; i++) {                     // 第二轮：随便找个空槽
            if (slots[i] == null) {                        // 找到空槽
                slots[i] = piece;                          // 放回该槽
                return;                                    // 完成
            }
        }
    }

    /** 取消选中状态。 */
    private void clearPick() {                             // 私有方法：清除选中
        picked = null;                                     // 没有选中的棋子
        pickedSlot = -1;                                   // 槽位重置
        pickedRow = -1;                                    // 行号重置
        pickedCol = -1;                                    // 列号重置
    }

    /** 通知窗口局面已变化。 */
    private void fireChange() {                            // 私有方法：触发回调
        if (onPlacementChange != null) {                   // 注册过回调
            onPlacementChange.run();                       // 执行回调
        }
    }

    // ------------------------------------------------------------ 坐标换算

    /** 【新增】等比缩放比例：面板比设计尺寸小时整体缩小，避免棋盘与下方托盘重叠。 */
    private double scale() {                               // 私有方法：缩放比例
        if (getWidth() <= 0 || getHeight() <= 0) {         // 还没布局
            return 1.0;                                    // 默认不缩放
        }
        double sx = getWidth() / (double) WIDTH;           // 水平可容纳比例
        double sy = getHeight() / (double) HEIGHT;         // 垂直可容纳比例
        return Math.min(1.0, Math.min(sx, sy));            // 只缩小不放大，大屏保持原尺寸
    }

    private int originX() {                                // 棋盘网格左边界像素坐标
        return PAD;                                        // 固定左边距
    }

    private int originY() {                                // 棋盘网格上边界像素坐标
        return TRAY_H + PAD;                               // 上托盘高度 + 留白
    }

    private int screenX(int col) {                         // 列号转像素X
        return originX() + col * CELL;                     // 左边距 + 列号×格距
    }

    private int screenY(int row) {                         // 行号转像素Y
        return originY() + row * CELL;                     // 上边距 + 行号×格距
    }

    /** 托盘槽位的水平中心：第一行 9 枚等分铺满，第二行 7 枚居中。 */
    private int slotX(int index) {                         // 槽位水平坐标
        double unit = WIDTH / 9.0;                         // 一行 9 枚等分的宽度
        if (index < 9) {                                   // 第一行
            return (int) Math.round(unit * (index + 0.5)); // 等分位置中心
        }
        return (int) Math.round(WIDTH / 2.0 + (index - 9 - 3) * unit);  // 第二行 7 枚居中排布
    }

    /** 上方托盘槽位的垂直中心。 */
    private int topSlotY(int index) {                      // 上托盘纵坐标
        return index < 9 ? TRAY_ROW_H / 2 : TRAY_ROW_H + TRAY_ROW_H / 2;  // 第一行/第二行中心
    }

    /** 下方托盘槽位的垂直中心（按面板实际高度贴底，避免窗口尺寸变化时被裁掉）。 */
    private int bottomSlotY(int index) {                   // 下托盘纵坐标
        return HEIGHT - TRAY_H + topSlotY(index);          // 【改造】按设计高度贴底，实际缩放由绘制层统一处理
    }

    /** 判断点击是否落在某个托盘棋子上，返回 1=上托盘、2=下托盘、0=没有。 */
    private int hitTraySide(int x, int y) {                // 托盘命中判断
        for (int i = 0; i < 16; i++) {                     // 遍历槽位
            if (dist2(x, y, slotX(i), topSlotY(i)) <= HIT_R * HIT_R) {  // 命中上托盘
                return 1;                                  // 返回上托盘
            }
            if (dist2(x, y, slotX(i), bottomSlotY(i)) <= HIT_R * HIT_R) {  // 命中下托盘
                return 2;                                  // 返回下托盘
            }
        }
        return 0;                                          // 都没命中
    }

    /** 在指定托盘里找被点中的槽位索引，找不到返回 -1。 */
    private int hitTrayIndex(int x, int y, int side) {     // 槽位索引判断
        for (int i = 0; i < 16; i++) {                     // 遍历槽位
            int cy = side == 1 ? topSlotY(i) : bottomSlotY(i);  // 该方槽位的纵坐标
            if (dist2(x, y, slotX(i), cy) <= HIT_R * HIT_R) {   // 命中
                return i;                                  // 返回索引
            }
        }
        return -1;                                         // 未命中
    }

    /** 把像素坐标换算成最近的棋盘交叉点，超出判定半径返回 null。 */
    private Point getIntersectionAt(int x, int y) {        // 像素转交叉点
        int col = (int) Math.round((x - originX()) / (double) CELL);  // 四舍五入得到列号
        int row = (int) Math.round((y - originY()) / (double) CELL);  // 四舍五入得到行号
        if (row < 0 || row >= Board.ROWS || col < 0 || col >= Board.COLS) {  // 超出棋盘范围
            return null;                                   // 无效
        }
        if (dist2(x, y, screenX(col), screenY(row)) > HIT_R * HIT_R) {  // 离交叉点太远
            return null;                                   // 无效
        }
        return new Point(col, row);                        // 返回（x=列，y=行）
    }

    private static int dist2(int x1, int y1, int x2, int y2) {  // 距离平方，避免开方
        int dx = x1 - x2;                                  // 水平差
        int dy = y1 - y2;                                  // 垂直差
        return dx * dx + dy * dy;                          // 返回平方和
    }

    // ------------------------------------------------------------ 绘制

    @Override
    protected void paintComponent(Graphics graphics) {     // 重写绘制
        super.paintComponent(graphics);                    // 先做父类基础绘制
        Graphics2D g = (Graphics2D) graphics.create();     // 复制画笔
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // 抗锯齿
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);  // 文字抗锯齿

        double s = scale();                                // 【新增】面板被压小时整体等比缩小
        g.scale(s, s);                                     // 【新增】之后所有绘制都使用设计坐标
        paintBackground(g);                                // 木纹背景
        paintTray(g, 1);                                   // 上方黑方托盘
        paintBoard(g);                                     // 棋盘网格与文字
        paintBoardPieces(g);                               // 棋盘上已摆放的棋子
        paintTray(g, 2);                                   // 下方红方托盘
        paintPick(g);                                      // 选中高亮

        g.dispose();                                       // 释放画笔
    }

    private void paintBackground(Graphics2D g) {           // 木纹渐变背景
        double s = scale();                                // 【新增】当前缩放比例
        int w = Math.max(WIDTH, (int) Math.ceil(getWidth() / s));   // 【改造】逻辑宽度：至少覆盖设计尺寸，避免大屏露底
        int h = Math.max(HEIGHT, (int) Math.ceil(getHeight() / s));  // 【改造】逻辑高度
        g.setPaint(new GradientPaint(0, 0, WOOD_LIGHT, w, h, WOOD_DARK));  // 左上到右下渐变
        g.fillRect(0, 0, w, h);                            // 铺满面板
        g.setColor(new Color(LINE.getRed(), LINE.getGreen(), LINE.getBlue(), 26));  // 很淡的线条色
        for (int i = 0; i < 5; i++) {                      // 画五层内凹边框
            g.drawRect(i, i, w - 1 - i * 2, h - 1 - i * 2); // 逐层内缩
        }
    }

    private void paintTray(Graphics2D g, int side) {       // 绘制某一方的托盘
        Piece[] slots = side == 1 ? blackSlots : redSlots; // 对应方槽位
        for (int i = 0; i < 16; i++) {                     // 遍历 16 个槽位
            int cx = slotX(i);                             // 槽位水平中心
            int cy = side == 1 ? topSlotY(i) : bottomSlotY(i);  // 槽位垂直中心
            if (slots[i] != null) {                        // 槽位里还有棋子
                drawPiece(g, slots[i], cx, cy);            // 画出这枚棋子
            } else {                                       // 棋子已经被放到棋盘
                g.setColor(new Color(LINE.getRed(), LINE.getGreen(), LINE.getBlue(), 70));  // 淡棕色
                g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,  // 虚线画笔
                        10f, new float[]{5f, 5f}, 0f));    // 5像素实线5像素空白
                g.drawOval(cx - PIECE_R, cy - PIECE_R, PIECE_R * 2, PIECE_R * 2);  // 空槽画虚线圆
            }
        }
    }

    private void paintBoard(Graphics2D g) {                // 绘制棋盘网格
        g.setColor(LINE);                                  // 线条颜色
        g.setStroke(new BasicStroke(1.5f));                // 线宽1.5

        for (int row = 0; row < Board.ROWS; row++) {       // 每条横线
            g.drawLine(screenX(0), screenY(row), screenX(Board.COLS - 1), screenY(row));  // 从左到右
        }
        for (int col = 0; col < Board.COLS; col++) {       // 每条竖线
            if (col == 0 || col == Board.COLS - 1) {       // 最左最右整条画
                g.drawLine(screenX(col), screenY(0), screenX(col), screenY(Board.ROWS - 1));
            } else {                                       // 中间竖线在河界断开
                g.drawLine(screenX(col), screenY(0), screenX(col), screenY(4));  // 上半段
                g.drawLine(screenX(col), screenY(5), screenX(col), screenY(Board.ROWS - 1));  // 下半段
            }
        }

        g.drawLine(screenX(3), screenY(0), screenX(5), screenY(2));  // 上方九宫斜线
        g.drawLine(screenX(5), screenY(0), screenX(3), screenY(2));  // 上方九宫斜线
        g.drawLine(screenX(3), screenY(7), screenX(5), screenY(9));  // 下方九宫斜线
        g.drawLine(screenX(5), screenY(7), screenX(3), screenY(9));  // 下方九宫斜线

        g.setStroke(new BasicStroke(2.6f));                // 外框更粗
        g.drawRect(screenX(0) - 6, screenY(0) - 6, BOARD_W + 12, BOARD_H + 12);  // 棋盘外框

        paintPositionMarks(g);                             // 炮位兵位小标记
        paintRiverText(g);                                 // 楚河汉界
    }

    private void paintPositionMarks(Graphics2D g) {        // 炮位与兵位的 L 形标记
        g.setColor(LINE);                                  // 与棋盘线同色
        g.setStroke(new BasicStroke(1.3f));                // 细线
        int[][] cannonPoints = {{2, 1}, {2, 7}, {7, 1}, {7, 7}};  // 四个炮位
        for (int[] point : cannonPoints) {                 // 逐个画
            drawMark(g, point[0], point[1]);               // 画四个角的 L
        }
        for (int col = 0; col < Board.COLS; col += 2) {    // 兵卒所在列
            drawMark(g, 3, col);                           // 黑方卒位
            drawMark(g, 6, col);                           // 红方兵位
        }
    }

    private void drawMark(Graphics2D g, int row, int col) {  // 在指定交叉点画四个 L 形角
        int x = screenX(col);                              // 像素X
        int y = screenY(row);                              // 像素Y
        int gap = 5;                                       // 离交叉点间距
        if (col > 0 && row > 0) {                          // 左上角在棋盘内
            corner(g, x - gap, y - gap, -1, -1);           // 画左上
        }
        if (col < Board.COLS - 1 && row > 0) {             // 右上角
            corner(g, x + gap, y - gap, 1, -1);            // 画右上
        }
        if (col > 0 && row < Board.ROWS - 1) {             // 左下角
            corner(g, x - gap, y + gap, -1, 1);            // 画左下
        }
        if (col < Board.COLS - 1 && row < Board.ROWS - 1) {  // 右下角
            corner(g, x + gap, y + gap, 1, 1);             // 画右下
        }
    }

    private void corner(Graphics2D g, int x, int y, int dx, int dy) {  // 画一个 L 形角
        g.drawLine(x, y, x + dx * 9, y);                   // 水平段
        g.drawLine(x, y, x, y + dy * 9);                   // 垂直段
    }

    private void paintRiverText(Graphics2D g) {            // 楚河汉界文字
        g.setFont(new Font("楷体", Font.BOLD, 26));        // 楷体加粗26号
        g.setColor(new Color(118, 82, 48));                // 深棕色
        int riverY = (screenY(4) + screenY(5)) / 2;        // 河界垂直中心
        drawCentered(g, "楚 河", (screenX(1) + screenX(3)) / 2, riverY);  // 左侧文字
        drawCentered(g, "汉 界", (screenX(5) + screenX(7)) / 2, riverY);  // 右侧文字
    }

    private void paintBoardPieces(Graphics2D g) {          // 绘制棋盘上已摆放的棋子
        for (int row = 0; row < Board.ROWS; row++) {       // 遍历行
            for (int col = 0; col < Board.COLS; col++) {   // 遍历列
                if (cells[row][col] != null) {             // 该点有棋子
                    drawPiece(g, cells[row][col], screenX(col), screenY(row));  // 画出来
                }
            }
        }
    }

    private void drawPiece(Graphics2D g, Piece piece, int x, int y) {  // 绘制一枚棋子
        g.setColor(new Color(60, 40, 20, 45));             // 阴影色
        g.fillOval(x - PIECE_R + 2, y - PIECE_R + 3, PIECE_R * 2, PIECE_R * 2);  // 画阴影

        g.setPaint(new RadialGradientPaint(                // 棋面径向渐变
                new Point2D.Float(x - 7f, y - 9f), PIECE_R * 2f,  // 渐变中心偏左上
                new float[]{0f, 0.65f, 1f},                // 渐变位置
                new Color[]{FACE_LIGHT, FACE_MID, FACE_DARK}));  // 三段颜色
        g.fillOval(x - PIECE_R, y - PIECE_R, PIECE_R * 2, PIECE_R * 2);  // 填充棋面
        g.setPaint(null);                                  // 恢复纯色

        g.setColor(PIECE_BORDER);                          // 外圈颜色
        g.setStroke(new BasicStroke(2.2f));                // 外圈线宽
        g.drawOval(x - PIECE_R, y - PIECE_R, PIECE_R * 2, PIECE_R * 2);  // 画外圈
        g.setColor(new Color(PIECE_BORDER.getRed(), PIECE_BORDER.getGreen(), PIECE_BORDER.getBlue(), 110));  // 内圈半透明
        g.setStroke(new BasicStroke(1f));                  // 内圈线宽
        g.drawOval(x - PIECE_R + 4, y - PIECE_R + 4, (PIECE_R - 4) * 2, (PIECE_R - 4) * 2);  // 画内圈

        g.setFont(new Font("楷体", Font.BOLD, 27));        // 棋子字体
        g.setColor(piece.side() == Side.RED ? RED_TEXT : BLACK_TEXT);  // 红字/黑字
        drawCentered(g, piece.name(), x, y);               // 居中写棋子名
    }

    private void paintPick(Graphics2D g) {                 // 绘制选中高亮
        if (picked == null) {                              // 没有选中
            return;                                        // 不画
        }
        int cx;                                            // 高亮圆心X
        int cy;                                            // 高亮圆心Y
        if (pickedSlot >= 0) {                             // 选中来自托盘
            cx = slotX(pickedSlot);                        // 托盘槽位水平位置
            cy = pickedSide == 1 ? topSlotY(pickedSlot) : bottomSlotY(pickedSlot);  // 对应托盘纵坐标
        } else {                                           // 选中来自棋盘
            cx = screenX(pickedCol);                       // 棋盘列位置
            cy = screenY(pickedRow);                       // 棋盘行位置
        }
        int r = PIECE_R + 4;                               // 高亮圈比棋子大4像素
        g.setColor(PICK);                                  // 金色
        g.setStroke(new BasicStroke(3.2f));                // 粗线
        g.drawOval(cx - r, cy - r, r * 2, r * 2);          // 画金色圆环
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int centerY) {  // 文字居中绘制
        FontMetrics fm = g.getFontMetrics();               // 当前字体度量
        int x = centerX - fm.stringWidth(text) / 2;        // 水平居中
        int y = centerY + (fm.getAscent() - fm.getDescent()) / 2;  // 垂直居中
        g.drawString(text, x, y);                          // 绘制文字
    }

    // ------------------------------------------------------------ 棋子创建

    private static Piece createPiece(Side side, String kind) {  // 按类型名创建棋子
        return switch (kind) {                             // 根据类型字符串分支
            case "rook" -> new Rook(side);                 // 车
            case "horse" -> new Horse(side);               // 马
            case "elephant" -> new Elephant(side);         // 象/相
            case "advisor" -> new Advisor(side);           // 士/仕
            case "general" -> new General(side);           // 将/帅
            case "cannon" -> new Cannon(side);             // 炮
            case "soldier" -> new Soldier(side);           // 兵/卒
            default -> throw new IllegalArgumentException("未知棋子类型: " + kind);  // 防御
        };
    }

    private static String kindOf(Piece piece) {            // 反查棋子类型名
        if (piece instanceof Rook) {                       // 车
            return "rook";                                 // 返回类型名
        }
        if (piece instanceof Horse) {                      // 马
            return "horse";                                // 返回类型名
        }
        if (piece instanceof Elephant) {                   // 象
            return "elephant";                             // 返回类型名
        }
        if (piece instanceof Advisor) {                    // 士
            return "advisor";                              // 返回类型名
        }
        if (piece instanceof General) {                    // 将
            return "general";                              // 返回类型名
        }
        if (piece instanceof Cannon) {                     // 炮
            return "cannon";                               // 返回类型名
        }
        if (piece instanceof Soldier) {                    // 兵
            return "soldier";                              // 返回类型名
        }
        return "soldier";                                  // 兜底
    }
}
