package xiangqi.view;

import xiangqi.audio.AudioManager;
import xiangqi.i18n.I18n;
import xiangqi.model.Board;
import xiangqi.model.SaveManager;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.function.Consumer;

/**
 * 自由打谱窗口：上下两个棋子托盘 + 中间空棋盘。
 * <p>功能沿用 untitled9 的摆谱交互（托盘取子、落子、移动、撤回、清空、读自由打谱存档、确认开局），
 * 视觉改用 untitled5 的 PosterStyle，并跟随当前皮肤与亮度。</p>
 */
public final class SetupFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final SetupPanel canvas;
    private final PosterStyle.PosterCard topCard;
    private final JLabel countLabel;
    private final PosterStyle.Badge hintLabel;
    private final PosterStyle.PosterButton undoButton;
    private final PosterStyle.PosterButton clearButton;
    private final PosterStyle.PosterButton loadButton;
    private final PosterStyle.PosterButton confirmButton;
    private final PosterStyle.PosterButton hallButton;
    private final String username;
    private final Consumer<Board> onConfirm;
    private final Runnable languageListener = this::applyLanguage;

    public SetupFrame() {
        this(null, null);
    }

    public SetupFrame(Consumer<Board> onConfirm) {
        this(null, onConfirm);
    }

    public SetupFrame(String username, Consumer<Board> onConfirm) {
        super(I18n.t("setup.title"));
        this.username = username;
        this.onConfirm = onConfirm;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        PosterStyle.Backdrop root = new PosterStyle.Backdrop(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(8, 14, 10, 14));
        setContentPane(root);

        canvas = new SetupPanel();
        canvas.setOnPlacementChange(this::refreshCount);

        topCard = new PosterStyle.PosterCard(I18n.t("setup.title"), "SETUP", PosterStyle.RUST_DARK);
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        countLabel = new JLabel();
        countLabel.setFont(PosterStyle.uiFont(Font.BOLD, 14));
        countLabel.setForeground(PosterStyle.MAROON_DEEP);
        toolbar.add(countLabel, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        actions.setOpaque(false);
        undoButton = button("setup.undo", PosterStyle.PAPER_TINT, 84, 34);
        clearButton = button("setup.clear", PosterStyle.PAPER_TINT, 104, 34);
        loadButton = button("setup.load", PosterStyle.PAPER_TINT, 104, 34);
        confirmButton = button("setup.confirm", PosterStyle.MAROON, 84, 34);
        hallButton = button("setup.back", PosterStyle.PAPER_TINT, 104, 34);
        actions.add(undoButton);
        actions.add(clearButton);
        actions.add(loadButton);
        actions.add(confirmButton);
        actions.add(hallButton);
        toolbar.add(actions, BorderLayout.EAST);
        topCard.add(toolbar);
        root.add(topCard, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(canvas);
        root.add(center, BorderLayout.CENTER);

        hintLabel = new PosterStyle.Badge(I18n.t("setup.hint"), PosterStyle.PAPER_TINT);
        hintLabel.setFont(PosterStyle.uiFont(Font.PLAIN, 13));
        root.add(hintLabel, BorderLayout.SOUTH);

        undoButton.addActionListener(e -> undo());
        clearButton.addActionListener(e -> canvas.clearBoard());
        loadButton.addActionListener(e -> loadSave());
        confirmButton.addActionListener(e -> confirm());
        hallButton.addActionListener(e -> dispose());

        I18n.addListener(languageListener);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                AudioManager.startBgm();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                AudioManager.stopBgm();
                I18n.removeListener(languageListener);
            }
        });

        applyLanguage();
        pack();
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(getWidth(), usable.width);
        int height = Math.min(getHeight(), usable.height);
        setSize(width, height);
        setLocation(usable.x + (usable.width - width) / 2,
                usable.y + (usable.height - height) / 2);
        setResizable(false);
    }

    private static PosterStyle.PosterButton button(String key, Color fill, int width, int height) {
        return new PosterStyle.PosterButton(I18n.t(key), fill, width, height);
    }

    private void undo() {
        if (!canvas.undo()) {
            PosterDialog.info(this, I18n.t("setup.nothingToUndo"), I18n.t("setup.title"));
        }
    }

    /** 王者归来：读取自由打谱自己的存档，直接进入棋盘对局界面。 */
    private void loadSave() {
        if (username == null) {
            PosterDialog.warn(this, I18n.t("msg.guest.noLoad"), I18n.t("msg.cannotLoad"));
            return;
        }
        Board board = new Board();
        String result = SaveManager.load(board, username, "study");
        if (result != null) {
            PosterDialog.error(this, result, I18n.t("msg.load.fail"));
            return;
        }
        dispose();
        if (onConfirm != null) {
            onConfirm.accept(board);
        }
    }

    /** 确认局面：红黑将帅齐全才允许进入对局。 */
    private void confirm() {
        if (!canvas.hasBothGenerals()) {
            PosterDialog.warn(this, I18n.t("setup.needGenerals"), I18n.t("setup.title"));
            return;
        }
        Board board = canvas.toBoard();
        dispose();
        if (onConfirm != null) {
            onConfirm.accept(board);
        }
    }

    private void refreshCount() {
        countLabel.setText(I18n.t("setup.count", canvas.placedCount()));
        undoButton.setEnabled(canvas.undoDepth() > 0);
    }

    private void applyLanguage() {
        setTitle(I18n.t("setup.title"));
        topCard.setHeader(I18n.t("setup.title"), "SETUP");
        undoButton.setText(I18n.t("setup.undo"));
        clearButton.setText(I18n.t("setup.clear"));
        loadButton.setText(I18n.t("setup.load"));
        confirmButton.setText(I18n.t("setup.confirm"));
        hallButton.setText(I18n.t("setup.back"));
        hintLabel.setText(I18n.t("setup.hint"));
        refreshCount();
    }
}
