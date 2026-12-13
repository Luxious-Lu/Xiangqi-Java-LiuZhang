package edu.sustech.xiangqi;

/*初版import edu.sustech.xiangqi.controller.ChessController;
import edu.sustech.xiangqi.model.Board;
import edu.sustech.xiangqi.view.ChessFrame;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

// 程序入口
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JFrame loginFrame=new JFrame("登录");
                loginFrame.setSize(400,400);
                loginFrame.setLayout(null);
                JButton login=new JButton("登录");
                login.setBounds(100,100,100,20);
                loginFrame.add(login);
                login.addActionListener(e -> {
                    Board board = new Board();
                    ChessFrame frame = new ChessFrame(board);
                    ChessController controller = new ChessController(board, frame.getBoardPanel());

                    frame.getBoardPanel().addMouseListener(controller);
                    frame.setVisible(true);
                   //
                });
                JLabel label=new JLabel("用户名");
                label.setBounds(20,20,100,20);
                loginFrame.add(label);
                JTextField shurukuang=new JTextField();
                shurukuang.setBounds(120,20,100,20);
                loginFrame.add(shurukuang);

                JLabel Pinlabel =new JLabel("密码");
                Pinlabel.setBounds(20,40,100,20);
                loginFrame.add(Pinlabel);
                JTextField Pinshurukuang =new JTextField();
                Pinshurukuang.setBounds(120,40,100,20);
                loginFrame.add(Pinshurukuang);

                JButton register=new JButton("注册");
                register.setBounds(200,100,100,20);
                loginFrame.add(register);
                register.addActionListener(e -> {
                    try{
                        BufferedWriter writer=new BufferedWriter(new FileWriter("User.txt",true));
                        writer.write(Pinshurukuang.getText()+"\n");
                        writer.flush();
                        writer.close();
                    }catch(IOException eee){
                        System.out.println("Error");
                    }
                });loginFrame.setVisible(true);
            }
        });
    }
}*/
import edu.sustech.xiangqi.controller.ChessController;  // 导入象棋控制器类，处理鼠标走棋逻辑
import edu.sustech.xiangqi.model.Board;                 // 导入棋盘模型，存放棋子数据
import edu.sustech.xiangqi.view.ChessFrame;             // 导入象棋主界面窗口类
import javax.swing.*;                                    // 导入Swing所有GUI组件（窗口、按钮、输入框等）
import java.util.HashSet;                               // 【新增】集合，用来快速判断用户名是否重复
import java.io.BufferedReader;                           // 缓冲字符读流，读取用户账号文件
import java.io.BufferedWriter;                           // 缓冲字符写流，写入账号文件
import java.io.FileReader;                               // 文件字符读取流
import java.io.FileWriter;                               // 文件字符写入流
import java.io.IOException;                              // IO异常，文件读写出错时抛出

// 程序入口类
public class Main {
    // 全局标记，记录当前选中模式：login / register / guest
    private static String selectMode = "";

    public static void main(String[] args) {  // Java程序入口方法，args是命令行参数
        // Swing规范：GUI界面代码放到事件调度线程EDT中执行，防止界面乱掉、并发异常
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {  // 线程要执行的任务，所有登录界面代码写在这里
                JFrame loginFrame = new JFrame("登录");  // 创建登录窗口对象，窗口标题为“登录”
                loginFrame.setSize(400, 400);            // 设置登录窗口大小：宽400像素，高400像素
                loginFrame.setLayout(null);               // 关闭自动布局管理器，使用绝对坐标定位组件
                loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 点窗口×，直接退出整个程序

                // ===================== 上方三个模式按钮 =====================
                JButton btnLoginMode = new JButton("登录");     // 选择登录模式按钮
                btnLoginMode.setBounds(30, 20, 90, 25);        // 位置大小
                loginFrame.add(btnLoginMode);                   // 加到窗口
                btnLoginMode.addActionListener(e -> {
                    selectMode = "login";                       // 切换模式标记为登录
                    JOptionPane.showMessageDialog(loginFrame, "已选中：登录，请输入账号密码后点确认");
                });

                JButton btnRegisterMode = new JButton("注册");  // 选择注册模式按钮
                btnRegisterMode.setBounds(140, 20, 90, 25);    // 位置大小
                loginFrame.add(btnRegisterMode);                // 加到窗口
                btnRegisterMode.addActionListener(e -> {
                    selectMode = "register";                    // 切换模式标记为注册
                    JOptionPane.showMessageDialog(loginFrame, "已选中：注册，请输入账号密码后点确认");
                });

                JButton btnGuestMode = new JButton("游客模式");  // 选择游客模式按钮
                btnGuestMode.setBounds(250, 20, 90, 25);        // 位置大小
                loginFrame.add(btnGuestMode);                   // 加到窗口
                btnGuestMode.addActionListener(e -> {
                    selectMode = "guest";                       // 切换模式标记为游客
                    JOptionPane.showMessageDialog(loginFrame, "已选中：游客模式，点击确认直接进入游戏，无需账号");
                });
                // ==========================================================

                JLabel label = new JLabel("用户名");      // 创建文字标签，提示“用户名”
                label.setBounds(20, 70, 100, 20);         // y坐标下移，避开上方三个按钮
                loginFrame.add(label);                    // 将用户名标签添加到登录窗口上

                JTextField userText = new JTextField();   // 创建用户名单行输入框
                userText.setBounds(120, 70, 100, 20);     // y坐标同步下移
                loginFrame.add(userText);                 // 添加用户名输入框到窗口

                JLabel pwdLabel = new JLabel("密码");      // 创建文字标签，提示“密码”
                pwdLabel.setBounds(20, 100, 100, 20);     // y坐标下移
                loginFrame.add(pwdLabel);                  // 添加密码标签到窗口

                JPasswordField pwdText = new JPasswordField(); // 密码专用输入框，输入内容自动隐藏为黑点
                pwdText.setBounds(120, 100, 100, 20);    // 密码输入框位置大小
                loginFrame.add(pwdText);                 // 添加密码输入框到窗口

                // 🔸【新增】密码右侧眼睛切换按钮 🔒 / 👁
                JButton eyeBtn = new JButton("🔒");             // 默认锁图标：密码隐藏
                eyeBtn.setBounds(225, 100, 30, 20);           // 放在密码框右侧
                eyeBtn.setFocusable(false);                    // 点击时不会抢夺焦点
                eyeBtn.setBorderPainted(false);                // 去掉按钮边框
                eyeBtn.setContentAreaFilled(false);            // 去掉按钮背景填充
                eyeBtn.setOpaque(false);                       // 设置透明
                eyeBtn.setFont(pwdText.getFont());             // 和密码输入框字体保持一致
                eyeBtn.setHorizontalAlignment(SwingConstants.CENTER); // 图标水平居中
                eyeBtn.setVerticalAlignment(SwingConstants.CENTER);   // 图标垂直居中
                loginFrame.add(eyeBtn);

                // 密码显示状态标记，数组包装，供内部lambda修改
                final boolean[] isPwdShow = {false};

                // 点击切换明文/密文
                eyeBtn.addActionListener(e -> {
                    if (isPwdShow[0]) {
                        // 当前明文 → 切回隐藏
                        pwdText.setEchoChar('•');
                        eyeBtn.setText("🔒");
                        isPwdShow[0] = false;
                    } else {
                        // 当前隐藏 → 切换明文
                        pwdText.setEchoChar((char) 0);
                        eyeBtn.setText("👁");
                        isPwdShow[0] = true;
                    }
                });

                // 确认按钮，所有逻辑统一在这里执行！
                JButton btnConfirm = new JButton("确认");
                btnConfirm.setBounds(120, 150, 100, 30);
                loginFrame.add(btnConfirm);
                btnConfirm.addActionListener(e -> {
                    String username = userText.getText().trim();       // 获取输入的用户名，去掉首尾空格
                    String password = new String(pwdText.getPassword()).trim(); // 获取密码

                    // 游客模式分支：直接进游戏，不读写文件
                    if ("guest".equals(selectMode)) {
                        Board board = new Board();
                        ChessFrame frame = new ChessFrame(board);
                        ChessController controller = new ChessController(board, frame.getBoardPanel());
                        frame.getBoardPanel().addMouseListener(controller);
                        frame.setVisible(true);
                        loginFrame.dispose();
                        return;
                    }

                    // 登录/注册都必须填写账号密码
                    if ("login".equals(selectMode) || "register".equals(selectMode)) {
                        if (username.isEmpty() || password.isEmpty()) {
                            JOptionPane.showMessageDialog(loginFrame, "用户名和密码不能为空！");
                            return;
                        }
                    }

                    // ---------------- 注册逻辑 + 查重 ----------------
                    if ("register".equals(selectMode)) {
                        HashSet<String> allUser = new HashSet<>(); // 存放所有已存在用户名
                        // 读取全部已有用户名
                        try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {
                            String line;
                            while ((line = br.readLine()) != null) {
                                line = line.trim();
                                if (line.isEmpty()) continue;
                                String[] parts = line.split(",");
                                if (parts.length == 2) {
                                    allUser.add(parts[0]);
                                }
                            }
                        } catch (IOException ex) {
                            // 文件不存在=还没有任何用户，不报错
                        }
                        // 判断用户名是否已经存在
                        if (allUser.contains(username)) {
                            JOptionPane.showMessageDialog(loginFrame, "该用户名已存在，无法注册！");
                            return;
                        }
                        // 用户名不存在，写入文件
                        try (BufferedWriter writer = new BufferedWriter(new FileWriter("User.txt", true))) {
                            writer.write(username + "," + password);
                            writer.newLine();
                            writer.flush();
                            JOptionPane.showMessageDialog(loginFrame, "注册成功！");
                        } catch (IOException ex) {
                            JOptionPane.showMessageDialog(loginFrame, "注册失败，写入文件出错！");
                            ex.printStackTrace();
                        }
                    }
                    // ---------------- 登录校验逻辑 ----------------
                    else if ("login".equals(selectMode)) {
                        boolean loginSuccess = false;
                        try (BufferedReader br = new BufferedReader(new FileReader("User.txt"))) {
                            String line;
                            while ((line = br.readLine()) != null) {
                                line = line.trim();
                                if (line.isEmpty()) continue;
                                String[] parts = line.split(",");
                                if (parts.length == 2 && parts[0].equals(username) && parts[1].equals(password)) {
                                    loginSuccess = true;
                                    break;
                                }
                            }
                        } catch (IOException ex) {
                            JOptionPane.showMessageDialog(loginFrame, "读取用户文件失败！");
                            ex.printStackTrace();
                        }
                        if (loginSuccess) {
                            Board board = new Board();
                            ChessFrame frame = new ChessFrame(board);
                            ChessController controller = new ChessController(board, frame.getBoardPanel());
                            frame.getBoardPanel().addMouseListener(controller);
                            frame.setVisible(true);
                            loginFrame.dispose();
                        } else {
                            JOptionPane.showMessageDialog(loginFrame, "用户名或密码错误！");
                        }
                    }
                    // 还没有选择模式的提示
                    else {
                        JOptionPane.showMessageDialog(loginFrame, "请先选择模式：登录 / 注册 / 游客模式");
                    }
                });

                loginFrame.setVisible(true); // 把登录窗口显示出来
            }
        });
    }
}
