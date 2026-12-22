package edu.sustech.xiangqi;  // 声明本类所在的包：程序入口包

import edu.sustech.xiangqi.controller.ChessController;  // 导入象棋控制器类，负责鼠标走棋
import edu.sustech.xiangqi.i18n.I18n;                   // 【新增】国际化管理器，登录页文案与语言开关
import edu.sustech.xiangqi.model.Board;                 // 导入棋盘模型类，存放棋子数据
import edu.sustech.xiangqi.profile.ProfileManager;      // 【新增】档案管理器，新用户创建档案并赠送初始物品
import edu.sustech.xiangqi.profile.UserProfile;         // 【新增】用户档案，进入大厅时携带
import edu.sustech.xiangqi.view.BrightnessManager;      // 【新增】亮度管理器，登录页也应用亮度设置
import edu.sustech.xiangqi.view.ChessFrame;             // 导入主窗口类，显示对局界面
import edu.sustech.xiangqi.view.GameHallFrame;          // 【新增】游戏大厅窗口，登录后先进入大厅
import edu.sustech.xiangqi.view.LanguageSwitch;         // 【新增】中英文切换开关组件

import javax.swing.BorderFactory;   // 边框工厂，给登录面板添加木色边框
import javax.swing.Box;             // 【新增】Box容器，标题行左右配平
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
import java.awt.BorderLayout;       // 【新增】边界布局，标题行左侧占位/中间标题/右侧语言开关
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
import java.awt.GridLayout;         // 【新增】网格布局，排列身份验证弹窗里的输入框
import java.time.DayOfWeek;         // 【新增】星期枚举，判断未成年人允许登录的日期
import java.time.LocalDate;         // 【新增】本地日期，解析出生日期并计算年龄
import java.time.LocalDateTime;     // 【新增】本地日期时间，判断当前是否处于允许登录的时段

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
                String[] record = findUserRecord(remembered);        // 【新增】取出该用户的完整记录（含姓名、身份证号）
                String idCard = (record != null && record.length >= 4) ? record[3].trim() : null;  // 【新增】取身份证号，旧格式账号为null
                if (canLoginNow(idCard)) {       // 【新增】成年用户、旧账号或处于未成年人允许时段
                    enterHall(remembered, null); // 【改造】直接以该用户身份进入游戏大厅（登录状态持久化）
                } else {                         // 【新增】未成年用户且当前不在允许时段
                    deleteLoginStatus();         // 【新增】清除记住登录状态，避免每次启动都被反复拦截
                    JOptionPane.showMessageDialog(null, I18n.t("msg.minor.time.block"));  // 【改造】时段限制提示（多语言）
                    showLoginWindow();           // 【新增】提示后再显示登录窗口，让用户自行选择
                }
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
        JFrame loginFrame = new JFrame(I18n.t("login.title"));  // 【改造】创建登录窗口，标题多语言
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // 点窗口×直接退出程序
        loginFrame.setSize(520, 500);            // 设置登录窗口大小（加宽，保证标题行与输入框都有足够宽度）
        loginFrame.setResizable(false);          // 固定窗口大小，避免拖窄后网格布局把输入框压成细条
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

        // ------------- 标题（右上角带中英文切换开关） -------------
        JLabel title = new JLabel(I18n.t("login.heading"), SwingConstants.CENTER);  // 【改造】窗口大标题（多语言）
        title.setFont(new Font("楷体", Font.BOLD, 40));  // 楷体加粗40号，突出标题
        title.setForeground(new Color(122, 84, 50));     // 标题文字深棕色（木色风格）
        JPanel titleRow = new JPanel(new BorderLayout());  // 【新增】标题行：标题居中、语言开关靠右
        titleRow.setOpaque(false);                         // 透明，露出木色背景
        titleRow.add(Box.createHorizontalStrut(86), BorderLayout.WEST);  // 左侧等宽占位，保证标题真正居中
        titleRow.add(title, BorderLayout.CENTER);                        // 标题放中间
        titleRow.add(new LanguageSwitch(), BorderLayout.EAST);           // 【新增】中英文切换开关（控制所有页面）
        c.gridx = 0;                             // 组件所在列：第0列
        c.gridy = 0;                             // 组件所在行：第0行
        background.add(titleRow, c);             // 把标题行放进背景面板

        // ------------- 副标题 -------------
        JLabel subtitle = new JLabel(I18n.t("login.subtitle"), SwingConstants.CENTER);  // 【改造】副标题提示操作流程（多语言）
        subtitle.setFont(new Font("微软雅黑", Font.PLAIN, 13));  // 常规字体
        subtitle.setForeground(new Color(160, 115, 75));  // 浅棕色文字
        c.gridy = 1;                             // 下一行
        background.add(subtitle, c);             // 放入背景面板

        // ------------- 三个模式按钮 -------------
        JPanel modeRow = new JPanel();           // 创建模式按钮行面板
        modeRow.setOpaque(false);                // 按钮行透明，露出木色背景

        JButton btnLoginMode = boardStyleButton(I18n.t("mode.login"));     // 【改造】登录模式按钮（多语言）
        JButton btnRegisterMode = boardStyleButton(I18n.t("mode.register"));  // 【改造】注册模式按钮（多语言）
        JButton btnGuestMode = boardStyleButton(I18n.t("mode.guest"));  // 【改造】游客模式按钮（多语言）

        modeRow.add(btnLoginMode);               // 放入登录按钮
        modeRow.add(btnRegisterMode);            // 放入注册按钮
        modeRow.add(btnGuestMode);               // 放入游客按钮
        c.gridy = 2;                             // 模式行所在行
        background.add(modeRow, c);              // 放入背景面板

        // ------------- 用户名 -------------
        JLabel label = new JLabel(I18n.t("label.username"));      // 【改造】用户名标签（多语言）
        label.setFont(new Font("微软雅黑", Font.BOLD, 14));  // 加粗字体
        label.setForeground(new Color(122, 84, 50));  // 深棕色
        c.gridy = 3;                             // 所在行
        background.add(label, c);                // 放入背景面板

        JTextField userText = new JTextField(30);  // 用户名单行输入框，宽度30列（约420px）
        userText.setMinimumSize(new Dimension(220, 30));  // 设置最小宽度，防止网格布局空间不足时把输入框压成细条
        userText.setFont(new Font("微软雅黑", Font.PLAIN, 14));  // 输入字体
        userText.setBackground(new Color(255, 250, 240));  // 输入框米白底色
        userText.setForeground(new Color(60, 40, 20));     // 输入文字深棕色
        c.gridy = 4;                             // 所在行
        background.add(userText, c);             // 放入背景面板

        // ------------- 密码 -------------
        JLabel pwdLabel = new JLabel(I18n.t("label.password"));     // 【改造】密码标签（多语言）
        pwdLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));  // 加粗字体
        pwdLabel.setForeground(new Color(122, 84, 50));  // 深棕色
        c.gridy = 5;                             // 所在行
        background.add(pwdLabel, c);             // 放入背景面板

        JPanel pwdRow = new JPanel();            // 创建密码输入行（输入框+眼睛按钮）
        pwdRow.setOpaque(false);                 // 透明露出背景

        JPasswordField pwdText = new JPasswordField(26);  // 密码专用输入框，26列宽度与用户名框视觉对齐
        pwdText.setMinimumSize(new Dimension(160, 30));  // 设置最小宽度，防止网格布局空间不足时被压成细条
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
            JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.selected.login"));  // 【改造】提示用户（多语言）
        });
        btnRegisterMode.addActionListener(e -> { // 注册模式按钮
            selectMode = "register";             // 模式标记设为注册
            JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.selected.register"));  // 【改造】提示用户（多语言）
        });
        btnGuestMode.addActionListener(e -> {    // 游客模式按钮
            selectMode = "guest";                // 模式标记设为游客
            JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.selected.guest"));  // 【改造】提示用户（多语言）
        });

        // ------------- 确认按钮：所有登录/注册/游客逻辑统一在这里 -------------
        JButton btnConfirm = boardStyleButton(I18n.t("btn.confirm"));  // 【改造】大号确认按钮（多语言）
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
                enterHall(null, loginFrame);     // 【改造】以游客身份进入游戏大厅（用户名null），并关闭登录窗口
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
                        String[] parts = line.split(",");  // 按逗号切分：用户名,密码[,姓名,身份证号]
                        if (parts.length >= 2) { // 【新增】兼容旧的两段格式与新的四段格式
                            allUser.add(parts[0].trim());  // 把用户名加入集合，用于查重
                        }
                    }
                } catch (IOException ex) {       // 文件不存在或读取失败
                    // 文件不存在 = 还没有任何注册用户，不视为错误
                }
                if (allUser.contains(username)) {  // 用户名已经在集合中
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.user.exists"));  // 【改造】重复名提示（多语言）
                    return;                      // 停止注册
                }
                // ----------------【新增】未成年身份验证：弹窗输入姓名 + 身份证号 ----------------
                String[] identity = askIdentity(loginFrame);  // 【新增】弹出身份验证对话框，返回{姓名,身份证号}，取消返回null
                if (identity == null) {          // 【新增】用户取消或关闭了身份验证弹窗
                    return;                      // 【新增】终止本次注册
                }
                String realName = identity[0];   // 【新增】用户填写的姓名
                String idCard = identity[1];     // 【新增】用户填写的身份证号（已统一转大写）
                if (!isValidIdCard(idCard)) {    // 【新增】校验18位长度、字符、出生日期和末位校验码
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.id.format"));  // 【改造】格式错误提示（多语言）
                    return;                      // 【新增】终止本次注册
                }
                if (!new File(IDENTITY_FILE).exists()) {  // 【新增】身份信息库文件不存在，无法查证
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.identity.file.missing"));  // 【改造】明确提示缺失原因（多语言）
                    return;                      // 【新增】终止本次注册
                }
                if (!verifyIdentity(realName, idCard)) {  // 【新增】到 Identity.txt 身份库中比对“姓名 + 身份证号”
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.id.mismatch"));  // 【改造】比对失败提示（多语言）
                    return;                      // 【新增】终止本次注册
                }
                boolean adult = isAdult(idCard); // 【新增】依据身份证出生日期判断是否已满18周岁
                try (BufferedWriter writer = new BufferedWriter(new FileWriter("User.txt", true))) {  // 追加方式打开用户文件
                    writer.write(username + "," + password + "," + realName + "," + idCard);  // 【新增】写入“用户名,密码,姓名,身份证号”
                    writer.newLine();            // 换行
                    writer.flush();              // 刷新缓冲区确保落盘
                    String userType = I18n.t(adult ? "user.type.adult" : "user.type.minor");  // 【新增】用户类型文案（多语言）
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.register.ok.detail", realName, userType));  // 【改造】成功提示并说明登录时段（多语言）
                } catch (IOException ex) {       // 写入失败
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.register.fail"));  // 【改造】错误提示（多语言）
                    return;                      // 停止后续动作
                }
                ProfileManager.loadOrCreate(username);  // 【新增】为新注册用户建立档案：赠送初始头像、初始配乐、初始音效等
                if (!adult && !inMinorWindow()) {  // 【新增】未成年用户且当前不在允许登录的时段
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.register.minor.block"));  // 【改造】提示当前无法进入（多语言）
                    return;                      // 【新增】不进入对局，回到登录页等待允许时段
                }
                writeLoginStatus(username);       // 【合并】注册成功后记住登录状态
                enterHall(username, loginFrame);  // 【改造】注册成功后进入游戏大厅
                return;                          // 注册分支处理完毕
            }

            // ---------------- 登录校验逻辑 ----------------
            if ("login".equals(selectMode)) {    // 用户选择的是登录模式
                boolean loginSuccess = false;    // 登录是否成功的标记
                String loginIdCard = null;       // 【新增】登录账号的身份证号，旧格式账号保持null
                try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {  // 打开用户文件
                    String line;                 // 临时保存当前读取的一行
                    while ((line = br.readLine()) != null) {  // 逐行读取
                        line = line.trim();      // 去掉行首尾空白
                        if (line.isEmpty()) {    // 空行跳过
                            continue;            // 继续读下一行
                        }
                        String[] parts = line.split(",");  // 按逗号切分
                        if (parts.length >= 2 && parts[0].trim().equals(username) && parts[1].trim().equals(password)) {  // 【新增】兼容两段/四段格式的账号密码匹配
                            loginSuccess = true; // 登录成功
                            if (parts.length >= 4) {  // 【新增】新格式记录里带身份信息
                                loginIdCard = parts[3].trim();  // 【新增】取出身份证号用于成年判断
                            }
                            break;               // 找到匹配就停止读取
                        }
                    }
                } catch (IOException ex) {       // 读取失败
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.read.user.fail"));  // 【改造】错误提示（多语言）
                    return;                      // 停止
                }
                if (loginSuccess) {              // 校验通过
                    if (!canLoginNow(loginIdCard)) {  // 【新增】未成年用户且当前不在周五/六/日 20:00-21:00
                        JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.minor.time.block"));  // 【改造】时段限制提示（多语言）
                        return;                  // 【新增】拒绝本次登录
                    }
                    writeLoginStatus(username);  // 【合并】登录成功后记住登录状态（持久化）
                    enterHall(username, loginFrame);  // 【改造】登录成功后进入游戏大厅
                } else {                         // 校验失败
                    JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.login.fail"));  // 【改造】错误提示（多语言）
                }
                return;                          // 登录分支处理完毕
            }

            // ---------------- 还没选模式的提示 ----------------
            JOptionPane.showMessageDialog(loginFrame, I18n.t("msg.choose.mode"));  // 【改造】未选模式提示（多语言）
        });

        // -------------【新增】登录页的中英文切换刷新 -------------
        I18n.addListener(() -> {                 // 注册语言切换监听（登录页也要跟着切换）
            if (!loginFrame.isDisplayable()) {   // 窗口已关闭则不再刷新
                return;                          // 直接返回，避免操作已销毁组件
            }
            loginFrame.setTitle(I18n.t("login.title"));        // 刷新窗口标题
            title.setText(I18n.t("login.heading"));            // 刷新大标题
            subtitle.setText(I18n.t("login.subtitle"));        // 刷新副标题
            btnLoginMode.setText(I18n.t("mode.login"));        // 刷新登录模式按钮
            btnRegisterMode.setText(I18n.t("mode.register"));  // 刷新注册模式按钮
            btnGuestMode.setText(I18n.t("mode.guest"));        // 刷新游客模式按钮
            label.setText(I18n.t("label.username"));           // 刷新用户名标签
            pwdLabel.setText(I18n.t("label.password"));        // 刷新密码标签
            btnConfirm.setText(I18n.t("btn.confirm"));         // 刷新确认按钮
        });

        BrightnessManager.applyTo(loginFrame);   // 【新增】应用当前亮度设置（登录页同样受亮度影响）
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

    /**
     * 【新增】以指定用户名（可为null游客）进入游戏大厅，并关闭登录窗口。
     * <p>登录与棋盘之间插入大厅：登录成功后先加载用户档案（首次自动赠送初始物品），
     * 应用上次保存的亮度/音量，再打开大厅窗口。</p>
     */
    private static void enterHall(String username, JFrame loginFrame) {  // 【新增】静态私有方法：进入游戏大厅
        UserProfile profile = (username == null)             // 【新增】游客没有注册账号
                ? ProfileManager.guestProfile()              // 【新增】使用内存游客档案（不落盘、不记分）
                : ProfileManager.loadOrCreate(username);     // 【新增】加载或创建档案，首次自动赠送初始物品
        ProfileManager.applySettings(profile);               // 【新增】应用该用户上次保存的亮度与音量
        GameHallFrame hall = new GameHallFrame(profile);     // 【新增】创建游戏大厅窗口
        hall.setVisible(true);                               // 【新增】显示大厅
        if (loginFrame != null) {                            // 如果登录窗口还在
            loginFrame.dispose();                            // 关闭登录窗口，避免窗口堆积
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
                if (parts.length >= 2 && parts[0].trim().equals(username)) {  // 【新增】兼容两段与四段格式的用户名匹配
                    return true;                 // 用户存在
                }
            }
        } catch (IOException e) {                // 文件不存在或读取失败
            return false;                        // 用户不存在
        }
        return false;                            // 遍历完仍没找到，说明用户不存在
    }

    // =====================【新增】未成年身份验证与登录时段限制 =====================

    /** 身份信息库文件名：每行“姓名,身份证号”，注册时用于查证比对。 */
    private static final String IDENTITY_FILE = "Identity.txt";  // 【新增】常量：身份信息库文件名

    /**
     * 【新增】弹出未成年身份验证对话框，收集姓名与身份证号。
     *
     * @param parent 父窗口，用于对话框居中与模态
     * @return 长度为2的数组 {姓名, 身份证号}；用户取消或输入为空时返回 null
     */
    private static String[] askIdentity(JFrame parent) {  // 【新增】静态私有方法：弹窗采集身份信息
        JTextField nameField = new JTextField(16);  // 【新增】姓名输入框
        JTextField idField = new JTextField(18);    // 【新增】身份证号输入框
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));  // 【新增】2行2列表格布局承载标签与输入框
        panel.add(new JLabel("姓名："));            // 【新增】第一行左侧：姓名标签
        panel.add(nameField);                       // 【新增】第一行右侧：姓名输入框
        panel.add(new JLabel("身份证号："));        // 【新增】第二行左侧：身份证号标签
        panel.add(idField);                         // 【新增】第二行右侧：身份证号输入框
        int option = JOptionPane.showConfirmDialog(parent, panel, "未成年身份验证",  // 【新增】显示确认对话框，标题为未成年身份验证
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);  // 【新增】确定/取消两个按钮，无图标样式
        if (option != JOptionPane.OK_OPTION) {      // 【新增】用户点了取消或直接关闭对话框
            return null;                            // 【新增】返回null表示放弃注册
        }
        String name = nameField.getText().trim();   // 【新增】读取姓名并去掉首尾空白
        String id = idField.getText().trim().toUpperCase();  // 【新增】读取身份证号并统一转大写（兼容末位x）
        if (name.isEmpty() || id.isEmpty()) {       // 【新增】姓名或身份证号为空
            JOptionPane.showMessageDialog(parent, "姓名与身份证号都不能为空！");  // 【新增】空值提示
            return null;                            // 【新增】返回null终止注册
        }
        return new String[]{name, id};              // 【新增】返回采集到的姓名与身份证号
    }

    /**
     * 【新增】到 Identity.txt 身份库中比对“姓名 + 身份证号”是否成对存在。
     *
     * @return 成对匹配返回 true，否则返回 false
     */
    private static boolean verifyIdentity(String name, String idCard) {  // 【新增】静态私有方法：身份信息比对
        try (BufferedReader br = new BufferedReader(new FileReader(IDENTITY_FILE))) {  // 【新增】打开身份信息库
            String line;                            // 【新增】临时保存当前行
            while ((line = br.readLine()) != null) {  // 【新增】逐行读取
                line = line.trim();                 // 【新增】去掉首尾空白
                if (line.isEmpty()) {               // 【新增】空行跳过
                    continue;                       // 【新增】继续下一行
                }
                String[] parts = line.split(",");   // 【新增】按逗号切分为 姓名、身份证号
                if (parts.length >= 2                  // 【新增】至少两段
                        && parts[0].trim().equals(name)                    // 【新增】姓名完全一致
                        && parts[1].trim().toUpperCase().equals(idCard)) {  // 【新增】身份证号完全一致（忽略大小写）
                    return true;                    // 【新增】姓名与身份证号成对匹配，验证通过
                }
            }
        } catch (IOException e) {                   // 【新增】身份库不存在或读取失败
            return false;                           // 【新增】无法查证，按不通过处理
        }
        return false;                               // 【新增】遍历完仍未匹配，验证不通过
    }

    /**
     * 【新增】校验中国大陆18位居民身份证号：长度、字符、出生日期、末位校验码。
     *
     * @return 合法返回 true，否则返回 false
     */
    private static boolean isValidIdCard(String id) {  // 【新增】静态私有方法：身份证格式校验
        if (id == null || id.length() != 18) {      // 【新增】必须正好18位
            return false;                           // 【新增】长度不对直接不合法
        }
        for (int i = 0; i < 17; i++) {              // 【新增】前17位必须全是数字
            if (!Character.isDigit(id.charAt(i))) { // 【新增】发现非数字字符
                return false;                       // 【新增】不合法
            }
        }
        char last = id.charAt(17);                  // 【新增】取第18位校验位
        if (!Character.isDigit(last) && last != 'X') {  // 【新增】校验位只能是数字或大写X
            return false;                           // 【新增】不合法
        }
        int[] weights = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};  // 【新增】ISO 7064:1983.MOD 11-2 加权因子
        char[] codes = {'1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2'};  // 【新增】余数0~10对应的校验字符表
        int sum = 0;                                // 【新增】加权和累加器
        for (int i = 0; i < 17; i++) {              // 【新增】对前17位逐位加权求和
            sum += (id.charAt(i) - '0') * weights[i];  // 【新增】数字值乘以对应权重累加
        }
        if (codes[sum % 11] != last) {               // 【新增】用加权和模11查表得到应有校验位
            return false;                            // 【新增】校验位不一致，号码非法
        }
        return parseBirthDate(id) != null;           // 【新增】出生日期必须真实存在（排除 20230230 这类假日期）
    }

    /**
     * 【新增】从身份证第7-14位解析出生日期。
     *
     * @return 解析成功返回 LocalDate，非法返回 null
     */
    private static LocalDate parseBirthDate(String id) {  // 【新增】静态私有方法：解析身份证出生日期
        if (id == null || id.length() < 14) {        // 【新增】长度不足14位无法解析
            return null;                             // 【新增】返回null
        }
        try {
            int year = Integer.parseInt(id.substring(6, 10));   // 【新增】第7-10位为出生年份
            int month = Integer.parseInt(id.substring(10, 12));  // 【新增】第11-12位为出生月份
            int day = Integer.parseInt(id.substring(12, 14));    // 【新增】第13-14位为出生日
            return LocalDate.of(year, month, day);   // 【新增】构造日期，非法日期会抛异常
        } catch (RuntimeException e) {               // 【新增】数字格式错误或日期不存在
            return null;                             // 【新增】解析失败返回null
        }
    }

    /**
     * 【新增】依据身份证出生日期判断用户是否已满18周岁。
     *
     * @return 成年返回 true；未成年或无法解析返回 false（按保护未成年人优先处理）
     */
    private static boolean isAdult(String id) {      // 【新增】静态私有方法：成年判断
        LocalDate birth = parseBirthDate(id);        // 【新增】解析出生日期
        if (birth == null) {                         // 【新增】解析失败（数据异常）
            return false;                            // 【新增】按未成年处理，避免绕过时段限制
        }
        return !LocalDate.now().isBefore(birth.plusYears(18));  // 【新增】今天不早于18周岁生日即为成年
    }

    /**
     * 【新增】判断当前是否处于未成年人允许登录的时段：周五、周六、周日 20:00-21:00。
     *
     * @return 在允许时段内返回 true
     */
    private static boolean inMinorWindow() {         // 【新增】静态私有方法：未成年允许时段判断
        LocalDateTime now = LocalDateTime.now();     // 【新增】取当前系统时间
        DayOfWeek day = now.getDayOfWeek();          // 【新增】取当前星期
        boolean allowedDay = day == DayOfWeek.FRIDAY  // 【新增】周五允许
                || day == DayOfWeek.SATURDAY         // 【新增】周六允许
                || day == DayOfWeek.SUNDAY;          // 【新增】周日允许
        return allowedDay && now.getHour() == 20;    // 【新增】日期命中且小时为20点（20:00:00-20:59:59）
    }

    /**
     * 【新增】判断当前时刻该账号能否登录：旧账号与成年人放行，未成年人受时段限制。
     *
     * @param idCard 身份证号，null/空表示旧格式账号（无身份信息）
     * @return 允许登录返回 true
     */
    private static boolean canLoginNow(String idCard) {  // 【新增】静态私有方法：登录时段总判定
        if (idCard == null || idCard.isBlank()) {    // 【新增】旧格式账号没有身份信息
            return true;                             // 【新增】不做时段限制，保证原有账号可正常使用
        }
        if (isAdult(idCard)) {                       // 【新增】成年人
            return true;                             // 【新增】任意时段可登录
        }
        return inMinorWindow();                      // 【新增】未成年人只能在周五/六/日 20:00-21:00 登录
    }

    /**
     * 【新增】按用户名查找完整用户记录。
     *
     * @return {用户名, 密码, 姓名, 身份证号}；旧格式返回长度2的数组；找不到返回 null
     */
    private static String[] findUserRecord(String username) {  // 【新增】静态私有方法：查找用户记录
        try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {  // 【新增】打开用户文件
            String line;                             // 【新增】临时保存当前行
            while ((line = br.readLine()) != null) { // 【新增】逐行读取
                line = line.trim();                  // 【新增】去掉首尾空白
                if (line.isEmpty()) {                // 【新增】空行跳过
                    continue;                        // 【新增】继续下一行
                }
                String[] parts = line.split(",");    // 【新增】按逗号切分
                if (parts.length >= 2 && parts[0].trim().equals(username)) {  // 【新增】用户名匹配
                    return parts;                    // 【新增】返回该用户的完整字段
                }
            }
        } catch (IOException e) {                    // 【新增】文件不存在或读取失败
            return null;                             // 【新增】返回null
        }
        return null;                                 // 【新增】未找到该用户
    }

    /** 【新增】删除记住登录状态文件，用于自动登录被时段限制拦截后清理状态。 */
    private static void deleteLoginStatus() {        // 【新增】静态私有方法：清除记住登录状态
        File file = new File(LOGIN_STATUS_FILE);     // 【新增】定位登录状态文件
        if (file.exists()) {                         // 【新增】文件存在才尝试删除
            file.delete();                           // 【新增】删除文件，删除失败也不影响后续流程
        }
    }
}