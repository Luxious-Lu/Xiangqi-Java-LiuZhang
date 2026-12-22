package xiangqi.view;

import xiangqi.i18n.I18n;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 把 JOptionPane 换成了自己画的复古小卡片。
 * 原来的系统弹窗是灰色的，放在这套旧纸海报界面里太出戏。
 */
public final class PosterDialog {

    public static final int INFO = 0;
    public static final int WARN = 1;
    public static final int ERROR = 2;

    private PosterDialog() {
        // 只放静态方法，不用 new
    }

    public static void info(Component parent, String message, String title) {
        show(parent, message, title, false, INFO);
    }

    public static void warn(Component parent, String message, String title) {
        show(parent, message, title, false, WARN);
    }

    public static void error(Component parent, String message, String title) {
        show(parent, message, title, false, ERROR);
    }

    /** 返回 true 表示点了“确定”，点取消或者关窗口都是 false。 */
    public static boolean confirm(Component parent, String message, String title) {
        return show(parent, message, title, true, INFO);
    }

    private static boolean show(Component parent, String message, String title,
                                boolean question, int type) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : (parent == null ? null : SwingUtilities.getWindowAncestor(parent));
        JDialog dialog;
        if (owner == null) {
            dialog = new JDialog((JFrame) null, title, true);
        } else {
            dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        }
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        // 最外层还是旧纸背景，中间放一张小卡片
        PosterStyle.Backdrop root = new PosterStyle.Backdrop(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // 标题带都用深色，和海报上的招牌带一样
        Color accent = PosterStyle.WINE;
        if (type == WARN) {
            accent = PosterStyle.RUST_DARK;
        } else if (type == ERROR) {
            accent = PosterStyle.RED;
        }

        String cardTitle = question ? I18n.t("dlg.confirm.title")
                : (type == INFO ? I18n.t("dlg.notice") : I18n.t("dlg.warning"));
        String tag = question ? "CONFIRM" : (type == ERROR ? "ERROR"
                : (type == WARN ? "WARNING" : "NOTICE"));

        PosterStyle.PosterCard card = new PosterStyle.PosterCard(cardTitle, tag, accent);
        card.setBorder(BorderFactory.createEmptyBorder(52, 22, 16, 26));

        // 消息也用统一字体，太长会自动换行
        JLabel text = new JLabel("<html><body style='width:300px'>"
                + escape(message) + "</body></html>");
        text.setFont(PosterStyle.uiFont(Font.PLAIN, 14));
        text.setForeground(PosterStyle.INK);
        text.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(text);
        card.add(Box.createVerticalStrut(16));

        boolean[] result = {false};
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (question) {
            PosterStyle.PosterButton cancel =
                    new PosterStyle.PosterButton(I18n.t("btn.cancel"), PosterStyle.CREAM, 84, 36);
            cancel.addActionListener(e -> dialog.dispose());
            buttons.add(cancel);
        }

        PosterStyle.PosterButton ok =
                new PosterStyle.PosterButton(I18n.t(question ? "btn.ok" : "btn.gotit"),
                        PosterStyle.MAROON, 96, 36);
        ok.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        buttons.add(ok);
        card.add(buttons);

        root.add(card, BorderLayout.CENTER);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(ok);

        // 按 Esc 当取消，和大部分弹窗的习惯一致
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                ok.requestFocusInWindow();
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return result[0];
    }

    /** HTML 里的 & 和尖括号要转义，不然弹窗内容会乱。 */
    private static String escape(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
    }
}
