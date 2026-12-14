package edu.sustech.xiangqi;

import edu.sustech.xiangqi.controller.ChessController;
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
                login.addActionListener(e -> {Board board = new Board();
                    ChessFrame frame = new ChessFrame(board);
                    new ChessController(board, frame);   // 控制器会自己给棋盘挂鼠标监听

                    frame.setVisible(true);

                });
                JLabel label=new JLabel("用户名");
                label.setBounds(20,20,100,20);
                loginFrame.add(label);
                JTextField shurukuang=new JTextField();
                shurukuang.setBounds(120,20,100,20);
                loginFrame.add(shurukuang);

                JLabel lab =new JLabel("密码");
                lab.setBounds(20,40,100,20);
                loginFrame.add(lab);
                JTextField shuruk =new JTextField();
                shuruk.setBounds(120,40,100,20);
                loginFrame.add(shuruk);

                JButton register=new JButton("注册");
                register.setBounds(200,100,100,20);
                loginFrame.add(register);
                login.addActionListener(e -> {
                    try{
                        BufferedWriter writer=new BufferedWriter(new FileWriter("User.txt",true));
                        writer.write(shuruk.getText()+"\n");
                        writer.flush();
                        writer.close();
                    } catch (IOException eee) {
                        System.out.println("Error");
                    }

                });loginFrame.setVisible(true);

            }
        });
    }
}
