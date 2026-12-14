package edu.sustech.xiangqi.view;  // 声明本类所在的包：视图层，负责界面显示

import edu.sustech.xiangqi.model.Board;         // 导入棋盘模型类，界面需要读取棋盘数据来绘制
import edu.sustech.xiangqi.model.SaveManager;   // 【新增】导入存档管理类，实现存档/读档功能

import javax.swing.*;  // 导入Swing所有GUI组件（窗口、按钮、标签等）

public final class ChessFrame extends JFrame {          // 象棋主窗口类，继承JFrame，final表示不允许被继承
    private static final long serialVersionUID = 1L;    // 序列化版本号，消除Swing组件的序列化警告

    private final BoardPanel boardPanel;                // 棋盘面板组件，负责绘制棋盘和棋子
    private final Board board;                          // 【新增】保存棋盘模型引用，存档/读档、显示回合时要用
    private final String username;                      // 【新增】当前登录用户名；null表示游客模式
    private final JLabel turnLabel;                     // 【新增】显示“当前回合”的文字标签

    public ChessFrame(Board board) {  // 原有的构造方法（保留原方法名和参数，保证旧代码不受影响）
        this(board, null);            // 调用新的双参数构造方法，用户名传null，等价于游客模式
    }

    public ChessFrame(Board board, String username) {   // 【新增】带用户名的构造方法，username为null表示游客
        super("中国象棋");                               // 调用父类JFrame构造方法，设置窗口标题为“中国象棋”
        this.board = board;                             // 把棋盘模型保存到字段中，供存档/读档使用
        this.username = username;                       // 把当前用户名保存到字段中，null代表游客
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 点击窗口右上角×时，直接退出整个程序
        boardPanel = new BoardPanel(board);             // 创建棋盘面板，并把棋盘模型交给它绘制
        boardPanel.setLayout(null);                     // 关键：关闭布局管理器，组件用绝对坐标定位

        JButton button = new JButton("Click");          // 创建一个演示按钮，文字为Click
        button.setBounds(10, 10, 80, 30);               // 设置按钮位置和大小：x, y, 宽, 高
        boardPanel.add(button);                         // 把按钮添加到棋盘面板上
        JLabel label = new JLabel("Sample");            // 创建一个演示标签，初始文字为Sample
        label.setBounds(100, 10, 80, 30);               // 设置标签位置和大小
        boardPanel.add(label);                          // 把标签添加到棋盘面板上
        button.addActionListener(e -> {                 // 给演示按钮注册点击事件监听器
            label.setText("Click");                     // 点击后把标签文字改成Click
        });

        // ===================== 【新增】当前回合显示 =====================
        turnLabel = new JLabel();                       // 创建回合显示标签
        turnLabel.setBounds(200, 10, 160, 30);          // 设置标签位置和大小，放在演示组件右侧
        boardPanel.add(turnLabel);                      // 把回合标签添加到棋盘面板上
        refreshTurnLabel();                             // 初始化时刷新一次，显示出“当前回合：红方”

        // ===================== 【新增】存档按钮 =====================
        JButton saveButton = new JButton("存档");        // 创建存档按钮
        saveButton.setBounds(380, 10, 80, 30);          // 设置存档按钮的位置和大小
        boardPanel.add(saveButton);                     // 把存档按钮添加到棋盘面板上
        saveButton.addActionListener(e -> {             // 给存档按钮注册点击事件
            if (username == null) {                     // username为null说明当前是游客模式
                JOptionPane.showMessageDialog(this, "游客模式无法存档，请先登录！");  // 弹窗提示游客不能存档
                return;                                 // 直接结束，不执行保存
            }
            String result = SaveManager.save(board, username);  // 调用存档管理类保存局面，返回null表示成功
            if (result == null) {                       // 保存成功
                JOptionPane.showMessageDialog(this, "存档成功！旧存档已被覆盖。");  // 弹窗提示成功
            } else {                                    // 保存失败，result里是失败原因
                JOptionPane.showMessageDialog(this, result);      // 弹窗显示失败原因
            }
        });

        // ===================== 【新增】读档按钮 =====================
        JButton loadButton = new JButton("读档");        // 创建读档按钮
        loadButton.setBounds(470, 10, 80, 30);          // 设置读档按钮的位置和大小
        boardPanel.add(loadButton);                     // 把读档按钮添加到棋盘面板上
        loadButton.addActionListener(e -> {             // 给读档按钮注册点击事件
            if (username == null) {                     // username为null说明当前是游客模式
                JOptionPane.showMessageDialog(this, "游客模式无法读档，请先登录！");  // 弹窗提示游客不能读档
                return;                                 // 直接结束，不执行读取
            }
            String result = SaveManager.load(board, username);  // 调用存档管理类读取局面，返回null表示成功
            if (result == null) {                       // 读档成功
                refreshTurnLabel();                     // 刷新回合显示，与存档里恢复的回合保持一致
                boardPanel.repaint();                   // 重新绘制棋盘，把恢复出来的棋子显示到界面上
                JOptionPane.showMessageDialog(this, "读档成功！");  // 弹窗提示成功
            } else {                                    // 读档失败（无存档/文件损坏/非本人存档）
                JOptionPane.showMessageDialog(this, result);      // 弹窗显示具体原因，程序不会崩溃
            }
        });

        setContentPane(boardPanel);                     // 把棋盘面板设置为窗口的内容面板
        setSize(1000, 1000);                            // 设置窗口大小：宽1000像素，高1000像素
        setResizable(false);                            // 禁止用户拖动改变窗口大小，防止棋盘错位
        setLocationRelativeTo(null);                    // 让窗口显示在屏幕正中央
    }

    public void refreshTurnLabel() {  // 【新增】刷新回合显示标签，走棋成功或读档后调用
        turnLabel.setText("当前回合：" + (board.isRedTurn() ? "红方" : "黑方"));  // 根据棋盘里的回合标记更新文字
    }

    public BoardPanel getBoardPanel() {  // 获取棋盘面板，外部（Main）用它注册鼠标监听器
        return boardPanel;               // 返回棋盘面板对象
    }
}
