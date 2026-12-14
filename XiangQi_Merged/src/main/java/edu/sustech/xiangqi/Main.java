package edu.sustech.xiangqi;  // 声明本类所在的包：程序入口包

import edu.sustech.xiangqi.controller.ChessController;  // 导入象棋控制器类，负责鼠标走棋
import edu.sustech.xiangqi.model.Board;                 // 导入棋盘模型类，存放棋子数据
import edu.sustech.xiangqi.view.ChessFrame;             // 导入主窗口类，显示对局界面

import javax.swing.BorderFactory;   // 边框工厂，给登录面板添加木色边框
import javax.swing.JButton;         // 按钮组件
import javax.swing.JFrame;          // 窗口组件
import javax.swing.JLabel;          // 文字标签组件
import javax.swing.JOptionPane;     // 对话框组件
import javax.swing.JPanel;          // 面板组件
import javax.swing.JPasswordField;  // 密码输入框
import javax.swing.JTextField;      // 用户单行输入框
import javax.swing.SwingConstants;  // 常量类，设置对齐方式
import javax.swing.SwingUtilities;  // Swing工具类，GUI代码放到事件线程
import java.awt.Color;              // 颜色类
import java.awt.Dimension;          // 尺寸类
import java.awt.Font;               // 字体类
import java.awt.GradientPaint;      // 渐变画笔，绘制木色渐变背景
import java.awt.Graphics;           // 基础绘图对象
import java.awt.Graphics2D;         // 增强绘图对象
import java.awt.GridBagConstraints; // 网格约束，控制组件位置
import java.awt.GridBagLayout;      // 网格布局，自动排列组件
import java.awt.Insets;             // 边距类，控制组件间距
import java.awt.RenderingHints;     // 渲染提示，开启抗锯齿
import java.io.BufferedReader;      // 缓冲读流，读取用户文件
import java.io.BufferedWriter;      // 缓冲写流，写入用户文件
import java.io.File;                // 文件对象，判断登录状态文件
import java.io.FileReader;          // 文件字符读流
import java.io.FileWriter;          // 文件字符写流
import java.io.IOException;         // IO异常
import java.util.HashSet;           // 集合，存放所有用户名做查重

/**
 * 程序入口：启动时先尝试恢复上次登录，否则显示登录窗口。
 *
 * <p>【合并说明】登录/注册/游客逻辑、密码眼睛切换、“记住登录”来自原 XiangQi，
 * 界面美术风格改成与棋盘一致的木色渐变风格（参照 XiangQi2 的配色）；
 * 进入对局统一使用带用户名的 {@link ChessFrame#ChessFrame(Board, String)} 构造，
 * 修复了原版登录后用户名丢失、存档功能对登录用户也失效的缺陷。</p>
 */
public class Main {                              // 程序入口类

    /** 登录状态文件名：记录当前记住登录的用户名，实现“退出后登录状态持久化”。 */
    private static final String LOGIN_STATUS_FILE = "login_status.txt";  // 常量：记住登录状态的文件名

    /** 当前选中的模式：login / register / guest。 */
    private static String selectMode = "";       // 静态字段：记录用户在登录页选择的操作模式

    public static void main(String[] args) {     // Java程序入口方法
        SwingUtilities.invokeLater(() -> {       // Swing规范：把GUI代码放到事件调度线程执行，防止界面并发问题
            String remembered = readLoginStatus();  // 【合并】读取上次记住登录的用户名（null表示没有）
            if (remembered != null && userExists(remembered)) {  // 【合并】有记住的用户且该用户确实存在
                enterGame(remembered, null);     // 【合并】直接以该用户身份进入对局（登录状态持久化）
            } else {                             // 【合并】没有有效登录状态
                showLoginWindow();               // 【合并】显示登录窗口，等待用户操作
            }
        });
    }

    // =====================【合并】登录窗口 =====================

    /**
     * 显示登录窗口（静态方法，退出登录时也由 ChessFrame 调用回来）。
     * <p>美术风格与棋盘界面一致：米黄→浅棕的木色渐变背景、深棕色文字、楷体标题。</p>
     */
    public static void showLoginWindow() {       // 公开静态方法：显示登录窗口
        JFrame loginFrame = new JFrame("中国象棋 - 登录");  // 创建登录窗口对象，标题指明用途
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // 点窗口×直接退出程序
        loginFrame.setSize(460, 480);            // 设置登录窗口大小
        loginFrame.setLocationRelativeTo(null);  // 窗口居中显示

        // 自定义渐变背景面板：米黄→浅棕（与棋盘木色风格一致）
        JPanel background = new JPanel(new GridBagLayout()) {  // 创建背景面板，使用网格布局，并重写背景绘制
            private static final long serialVersionUID = 1L;   // 序列化版本号

            @Override
            protected void paintComponent(Graphics g) {  // 重写绘制方法：画出木色渐变背景
                super.paintComponent(g);                 // 先让父类完成基本绘制
                Graphics2D g2 = (Graphics2D) g;          // 转成增强绘图对象
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);  // 开启抗锯齿让文字更平滑
                g2.setPaint(new GradientPaint(0, 0, new Color(247, 232, 201),  // 渐变起点：米黄色
                        getWidth(), getHeight(), new Color(233, 206, 161)));   // 渐变终点：浅棕色（右下角）
                g2.fillRect(0, 0, getWidth(), getHeight());  // 用渐变铺满整个背景面板
            }
        };
        background.setBorder(BorderFactory.createLineBorder(new Color(205, 175, 130), 2));  // 面板外圈加一条深棕细边
        loginFrame.setContentPane(background);   // 把渐变背景设为窗口内容面板

        GridBagConstraints c = new GridBagConstraints();  // 创建网格约束对象，逐行摆放组件
        c.insets = new Insets(8, 30, 8, 30);     // 组件四周留白

        // ------------- 标题 -------------
        JLabel title = new JLabel("中 国 象 棋", SwingConstants.CENTER);  // 窗口大标题
        title.setFont(new Font("楷体", Font.BOLD, 40));  // 楷体加粗40号，突出标题
        title.setForeground(new Color(122, 84, 50));     // 标题文字深棕色（木色风格）
        c.gridx = 0;                             // 组件所在列：第0列
        c.gridy = 0;                             // 组件所在行：第0行
        background.add(title, c);                // 把标题放进背景面板

        // ------------- 副标题 -------------
        JLabel subtitle = new JLabel("登录 / 注册 / 游客模式，先选模式再确认", SwingConstants.CENTER);  // 副标题提示操作流程
        subtitle.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 常规字体
        subtitle.setForeground(new Color(160, 115, 75));  // 浅棕色文字
        c.gridy = 1;                             // 下一行
        background.add(subtitle, c);             // 放入背景面板

        // ------------- 三个模式按钮 -------------
        JPanel modeRow = new JPanel();           // 创建模式按钮行面板
        modeRow.setOpaque(false);                // 按钮行透明，露出木色背景

        JButton btnLoginMode = boardStyleButton("登 录");     // 登录模式按钮（木色风格）
        JButton btnRegisterMode = boardStyleButton("注 册");  // 注册模式按钮（木色风格）
        JButton btnGuestMode = boardStyleButton("游客模式");  // 游客模式按钮（木色风格）

        modeRow.add(btnLoginMode);               // 放入登录按钮
        modeRow.add(btnRegisterMode);            // 放入注册按钮
        modeRow.add(btnGuestMode);               // 放入游客按钮
        c.gridy = 2;                             // 模式行所在行
        background.add(modeRow, c);              // 放入背景面板

        // ------------- 用户名 -------------
        JLabel label = new JLabel("用户名");      // 用户名标签
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));  // 加粗字体
        label.setForeground(new Color(122, 84, 50));  // 深棕色
        c.gridy = 3;                             // 所在行
        background.add(label, c);                // 放入背景面板

        JTextField userText = new JTextField(18);  // 用户名单行输入框，宽度18列
        userText.setFont(new Font("微软雅黑", Font.PLAIN, 14));  // 输入字体
        userText.setBackground(new Color(255, 250, 240));  // 输入框米白底色
        userText.setForeground(new Color(60, 40, 20));     // 输入文字深棕色
        c.gridy = 4;                             // 所在行
        background.add(userText, c);             // 放入背景面板

        // ------------- 密码 -------------
        JLabel pwdLabel = new JLabel("密码");     // 密码标签
        pwdLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));  // 加粗字体
        pwdLabel.setForeground(new Color(122, 84, 50));  // 深棕色
        c.gridy = 5;                             // 所在行
        background.add(pwdLabel, c);             // 放入背景面板

        JPanel pwdRow = new JPanel();            // 创建密码输入行（输入框+眼睛按钮）
        pwdRow.setOpaque(false);                 // 透明露出背景

        JPasswordField pwdText = new JPasswordField(15);  // 密码专用输入框，输入内容自动隐藏
        pwdText.setFont(new Font("微软雅黑", Font.PLAIN, 14));  // 输入字体
        pwdText.setBackground(new Color(255, 250, 240));  // 米白底色
        pwdText.setForeground(new Color(60, 40, 20));     // 深棕色文字
        pwdRow.add(pwdText);                     // 把密码框放入密码行

        JButton eyeBtn = new JButton("🔒");      // 密码眼睛切换按钮，默认锁图标表示隐藏
        eyeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 14));  // 图标字体
        eyeBtn.setContentAreaFilled(false);      // 去掉按钮背景填充
        eyeBtn.setBorderPainted(false);          // 去掉按钮边框
        eyeBtn.setFocusable(false);              // 点击时不抢焦点
        pwdRow.add(eyeBtn);                      // 把眼睛按钮放入密码行
        c.gridy = 6;                             // 所在行
        background.add(pwdRow, c);               // 放入背景面板

        // 密码显示状态标记，用数组包装以便在lambda内修改
        final boolean[] isPwdShow = {false};     // 初始状态：密码隐藏

        eyeBtn.addActionListener(e -> {          // 眼睛按钮点击：切换明文/密文
            if (isPwdShow[0]) {                  // 当前是明文状态
                pwdText.setEchoChar('•');        // 恢复隐藏符号
                eyeBtn.setText("🔒");            // 图标切回锁
            } else {                             // 当前是隐藏状态
                pwdText.setEchoChar((char) 0);   // 显示明文
                eyeBtn.setText("👁");            // 图标切回眼睛
            }
            isPwdShow[0] = !isPwdShow[0];        // 翻转显示状态标记
        });

        // ------------- 模式按钮事件（只切换模式标记） -------------
        btnLoginMode.addActionListener(e -> {    // 登录模式按钮
            selectMode = "login";                // 模式标记设为登录
            JOptionPane.showMessageDialog(loginFrame, "已选中：登录，请输入账号密码后点确认");  // 提示用户
        });
        btnRegisterMode.addActionListener(e -> { // 注册模式按钮
            selectMode = "register";             // 模式标记设为注册
            JOptionPane.showMessageDialog(loginFrame, "已选中：注册，请输入新的账号密码后点确认");  // 提示用户
        });
        btnGuestMode.addActionListener(e -> {    // 游客模式按钮
            selectMode = "guest";                // 模式标记设为游客
            JOptionPane.showMessageDialog(loginFrame, "已选中：游客模式，点确认直接进入（无法存档/读档）");  // 提示用户
        });

        // ------------- 确认按钮：所有登录/注册/游客逻辑统一在这里 -------------
        JButton btnConfirm = boardStyleButton("确  认");  // 大号确认按钮（木色风格）
        btnConfirm.setPreferredSize(new Dimension(200, 44));  // 设置按钮尺寸更醒目
        c.gridy = 7;                             // 所在行
        background.add(btnConfirm, c);           // 放入背景面板

        btnConfirm.addActionListener(e -> {      // 确认按钮点击事件
            String username = userText.getText().trim();         // 获取输入的用户名，去掉首尾空格
            String password = new String(pwdText.getPassword()).trim();  // 获取输入的密码

            // ---------------- 游客模式：直接进游戏，不读写文件 ----------------
            if ("guest".equals(selectMode)) {    // 用户选择的是游客模式
                File statusFile = new File(LOGIN_STATUS_FILE);  // 找到记住登录状态文件
                if (statusFile.exists()) {       // 如果之前曾经记住登录
                    statusFile.delete();         // 游客不持久化，删除记住的登录状态
                }
                enterGame(null, loginFrame);     // 以游客身份进入对局（用户名null），并关闭登录窗口
                return;                          // 游客分支处理完毕
            }

            // ---------------- 登录/注册必须填写账号密码 ----------------
            if ("login".equals(selectMode) || "register".equals(selectMode)) {  // 选择了登录或注册模式
                if (username.isEmpty() || password.isEmpty()) {  // 用户名或密码为空
                    JOptionPane.showMessageDialog(loginFrame, "用户名和密码不能为空！");  // 弹窗提示
                    return;                      // 结束本次点击
                }
            }

            // ---------------- 注册逻辑 + 查重 ----------------
            if ("register".equals(selectMode)) { // 用户选择的是注册模式
                HashSet<String> allUser = new HashSet<>();  // 集合保存所有已存在的用户名
                try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {  // 打开用户文件读取
                    String line;                 // 临时保存当前读取的一行
                    while ((line = br.readLine()) != null) {  // 逐行读取直到文件末尾
                        line = line.trim();      // 去掉行首尾空白
                        if (line.isEmpty()) {    // 空行跳过
                            continue;            // 继续读下一行
                        }
                        String[] parts = line.split(",");  // 按逗号切分：用户名,密码
                        if (parts.length == 2) { // 格式正确的行
                            allUser.add(parts[0].trim());  // 把用户名加入集合，用于查重
                        }
                    }
                } catch (IOException ex) {       // 文件不存在或读取失败
                    // 文件不存在 = 还没有任何注册用户，不视为错误
                }
                if (allUser.contains(username)) {  // 用户名已经在集合中
                    JOptionPane.showMessageDialog(loginFrame, "该用户名已存在，无法注册！");  // 重复名提示
                    return;                      // 停止注册
                }
                try (BufferedWriter writer = new BufferedWriter(new FileWriter("User.txt", true))) {  // 追加方式打开用户文件
                    writer.write(username + "," + password);  // 写入“用户名,密码”
                    writer.newLine();            // 换行
                    writer.flush();              // 刷新缓冲区确保落盘
                    JOptionPane.showMessageDialog(loginFrame, "注册成功！");  // 成功提示
                } catch (IOException ex) {       // 写入失败
                    JOptionPane.showMessageDialog(loginFrame, "注册失败，写入文件出错！");  // 错误提示
                    return;                      // 停止后续动作
                }
                writeLoginStatus(username);       // 【合并】注册成功后记住登录状态
                enterGame(username, loginFrame); // 【合并】以新用户身份进入对局
                return;                          // 注册分支处理完毕
            }

            // ---------------- 登录校验逻辑 ----------------
            if ("login".equals(selectMode)) {    // 用户选择的是登录模式
                boolean loginSuccess = false;    // 登录是否成功的标记
                try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {  // 打开用户文件
                    String line;                 // 临时保存当前读取的一行
                    while ((line = br.readLine()) != null) {  // 逐行读取
                        line = line.trim();      // 去掉行首尾空白
                        if (line.isEmpty()) {    // 空行跳过
                            continue;            // 继续读下一行
                        }
                        String[] parts = line.split(",");  // 按逗号切分
                        if (parts.length == 2 && parts[0].trim().equals(username) && parts[1].trim().equals(password)) {  // 用户名和密码都匹配
                            loginSuccess = true; // 登录成功
                            break;               // 找到匹配就停止读取
                        }
                    }
                } catch (IOException ex) {       // 读取失败
                    JOptionPane.showMessageDialog(loginFrame, "读取用户文件失败！");  // 错误提示
                    return;                      // 停止
                }
                if (loginSuccess) {              // 校验通过
                    writeLoginStatus(username);  // 【合并】登录成功后记住登录状态（持久化）
                    enterGame(username, loginFrame);  // 【合并】以登录用户身份进入对局
                } else {                         // 校验失败
                    JOptionPane.showMessageDialog(loginFrame, "用户名或密码错误！");  // 错误提示
                }
                return;                          // 登录分支处理完毕
            }

            // ---------------- 还没选模式的提示 ----------------
            JOptionPane.showMessageDialog(loginFrame, "请先选择模式：登录 / 注册 / 游客模式");  // 未选模式提示
        });

        loginFrame.setVisible(true);             // 显示登录窗口
    }

    // =====================【合并】工具方法 =====================

    /** 创建与棋盘/主窗口一致风格（米白底、深棕字、圆角感）的按钮。 */
    private static JButton boardStyleButton(String text) {  // 静态私有方法：创建木色风格按钮
        JButton btn = new JButton(text);         // 用文字创建按钮
        btn.setFont(new Font("微软雅黑", Font.PLAIN, 14));  // 设置按钮字体
        btn.setBackground(new Color(255, 246, 233));  // 按钮背景米白色
        btn.setForeground(new Color(122, 84, 50));    // 按钮文字深棕色
        btn.setFocusPainted(false);              // 去掉焦点边框
        return btn;                              // 返回按钮对象
    }

    /** 以指定用户名（可为null游客）进入对局窗口，并关闭登录窗口。 */
    private static void enterGame(String username, JFrame loginFrame) {  // 静态私有方法：进入对局
        Board board = new Board();               // 创建一张新棋盘（标准开局、红方先行）
        ChessFrame frame = new ChessFrame(board, username);  // 创建主窗口并传入用户名（null即游客）
        new ChessController(board, frame);       // 创建控制器：自动绑定按钮事件和棋盘鼠标监听
        frame.setVisible(true);                  // 显示对局窗口
        if (loginFrame != null) {                // 如果登录窗口还在
            loginFrame.dispose();                // 关闭登录窗口，避免窗口堆积
        }
    }

    /** 写入记住登录状态文件：内容为用户名。 */
    private static void writeLoginStatus(String username) {  // 静态私有方法：记住登录用户名
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(LOGIN_STATUS_FILE))) {  // 覆盖方式打开登录状态文件
            writer.write(username);              // 写入当前用户名
            writer.flush();                      // 刷新确保落盘
        } catch (IOException e) {                // 写入失败
            // 记住登录失败不影响继续游戏，静默忽略
        }
    }

    /** 读取记住登录的用户名；没有文件或内容为空返回 null。 */
    private static String readLoginStatus() {    // 静态私有方法：读取记住的登录用户名
        File file = new File(LOGIN_STATUS_FILE); // 定位登录状态文件
        if (!file.exists()) {                    // 文件不存在
            return null;                         // 说明没有记住任何用户
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {  // 打开登录状态文件
            String line = br.readLine();         // 读取第一行
            return line == null ? null : line.trim();  // 获取用户名并去掉空白，空文件返回null
        } catch (IOException e) {                // 读取失败
            return null;                         // 当作没有记住用户
        }
    }

    /** 判断指定用户名是否已经注册（用于恢复登录时校验）。 */
    private static boolean userExists(String username) {  // 静态私有方法：判断用户是否存在
        try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {  // 打开用户文件
            String line;                         // 临时保存当前行
            while ((line = br.readLine()) != null) {  // 逐行读取
                line = line.trim();              // 去掉空白
                if (line.isEmpty()) {            // 空行跳过
                    continue;                    // 继续下一行
                }
                String[] parts = line.split(",");  // 按逗号切分
                if (parts.length == 2 && parts[0].trim().equals(username)) {  // 用户名匹配
                    return true;                 // 用户存在
                }
            }
        } catch (IOException e) {                // 文件不存在或读取失败
            return false;                        // 用户不存在
        }
        return false;                            // 遍历完仍没找到，说明用户不存在
    }
}