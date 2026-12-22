package xiangqi.view;

import xiangqi.i18n.I18n;
import xiangqi.model.Piece;
import xiangqi.model.Side;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 吃子/将军时的全窗口特效层。它盖在整个对局窗口上：
 * 背景压暗，中间弹出棋子图标或“将军”牌子，随后慢慢淡出。
 * 两个背景各有一套纸片/奖章样式，互动期间会拦掉鼠标，避免特效没播完又走了一步。
 */
public final class EffectLayer extends JComponent {

    private static final long serialVersionUID = 1L;

    private static final String[] TAUNTS = {
            "这一子我先替你收着，别心疼。",
            "手滑了吧？这份大礼我就不客气了。",
            "谢谢投喂，下一手可得把棋子看紧。",
            "棋还长着呢，慢慢心疼。",
            "这一口吃得很香，下一手还请继续配合。",
            "你送来的子，我可没有退货的打算。",
            "棋盘上少一子，心里是不是也空了一块？",
            "别瞪我，是它自己站错位置的。",
            "丢子也要丢得优雅，你这一步很有风度。",
            "放心，我会好好照顾这枚棋子的。",
            "这一下有点疼？下一手别再打瞌睡啦。",
            "吃子归吃子，下一步可要留个心眼。"
    };

    private static final String[] TAUNTS_EN = {
            "I'll hold on to this piece for you — no hard feelings.",
            "Slipped, did you? I'll happily take this gift.",
            "Thanks for feeding me — keep an eye on your pieces.",
            "The game is still long; take your time to grieve.",
            "That was a tasty bite — do keep cooperating.",
            "No returns on the pieces you send my way.",
            "One piece gone — feeling a little empty inside?",
            "Don't glare at me; it simply stood in the wrong place.",
            "Lose a piece with elegance — very graceful of you.",
            "Don't worry, I'll take good care of this piece.",
            "A little painful? Stay awake for the next move.",
            "A capture is a capture — keep your eyes open next time."
    };

    private static final Random TAUNT_RANDOM = new Random();
    private static int lastTaunt = -1;

    private enum Kind { CAPTURE, CHECK }

    public static final class Effect {
        private final Kind kind;
        private final String pieceName;
        private final Side side;
        private final String taunt;
        private final int durationMs;

        private Effect(Kind kind, String pieceName, Side side, String taunt, int durationMs) {
            this.kind = kind;
            this.pieceName = pieceName;
            this.side = side;
            this.taunt = taunt;
            this.durationMs = durationMs;
        }
    }

    private final List<Effect> queue = new ArrayList<>();
    private int current;
    private long startedAt;
    private Timer timer;
    private Runnable onDone;
    private boolean running;

    public EffectLayer() {
        setOpaque(false);
        MouseAdapter blocker = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                e.consume();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                e.consume();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                e.consume();
            }
        };
        addMouseListener(blocker);
        addMouseMotionListener(blocker);
    }

    /** 吃掉一枚棋子的特效，图标用“吃子方”的棋子，配一句随机调侃。 */
    public static Effect capture(Piece piece) {
        String[] taunts = I18n.isEn() ? TAUNTS_EN : TAUNTS;
        int index;
        do {
            index = TAUNT_RANDOM.nextInt(taunts.length);
        } while (taunts.length > 1 && index == lastTaunt);
        lastTaunt = index;
        return new Effect(Kind.CAPTURE, piece.name(), piece.side(), taunts[index], 1800);
    }

    /** 将军提示，样式按当前背景画。 */
    public static Effect check() {
        return new Effect(Kind.CHECK, null, null, null, 1000);
    }

    /** 按顺序播放一组特效，全部播完以后调用 onDone（可能是 null）。 */
    public void play(List<Effect> effects, Runnable done) {
        if (effects == null || effects.isEmpty()) {
            if (done != null) {
                done.run();
            }
            return;
        }
        if (running) {
            // 特效播放时鼠标已经被拦住，正常不会走到这里；真撞上了就只保留原来的队列。
            return;
        }

        queue.clear();
        queue.addAll(effects);
        current = 0;
        onDone = done;
        startedAt = System.currentTimeMillis();
        running = true;
        setVisible(true);
        repaint();
        if (timer == null) {
            timer = new Timer(16, e -> tick());
        }
        timer.start();
    }

    private void tick() {
        if (!running || queue.isEmpty()) {
            return;
        }
        Effect effect = queue.get(current);
        if (System.currentTimeMillis() - startedAt >= effect.durationMs) {
            current++;
            if (current >= queue.size()) {
                finish();
                return;
            }
            startedAt = System.currentTimeMillis();
        }
        repaint();
    }

    private void finish() {
        if (timer != null) {
            timer.stop();
        }
        boolean wasRunning = running;
        running = false;
        queue.clear();
        setVisible(false);
        repaint();
        Runnable callback = onDone;
        onDone = null;
        if (wasRunning && callback != null) {
            callback.run();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        if (!running || queue.isEmpty()) {
            return;
        }
        Effect effect = queue.get(current);
        double progress = Math.min(1.0,
                (System.currentTimeMillis() - startedAt) / (double) effect.durationMs);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean journal = PosterStyle.isCollageMode();
        int width = getWidth();
        int height = getHeight();
        int cx = width / 2;
        int cy = height / 2 - 30;

        if (PosterStyle.isMinimalMode()) {
            paintMinimalEffect(g, effect, progress, width, height, cx, cy);
            g.dispose();
            return;
        }

        if (effect.kind == Kind.CAPTURE) {
            paintCapture(g, effect, progress, journal, width, height, cx, cy);
        } else {
            paintCheck(g, progress, journal, width, height, cx, cy);
        }
        g.dispose();
    }

    /** 基础极简特效：纯色压暗 + 单色圆片/简单提示条。 */
    private void paintMinimalEffect(Graphics2D g, Effect effect, double progress,
                                    int width, int height, int cx, int cy) {
        double fade = 1.0 - smoothstep(0.84, 1.0, progress);
        int dim = (int) ((effect.kind == Kind.CAPTURE ? 110 : 80)
                * smoothstep(0.0, 0.12, progress)
                * (1.0 - smoothstep(0.90, 1.0, progress)));
        if (dim > 0) {
            g.setColor(PosterStyle.alpha(PosterStyle.MIN_INK, dim));
            g.fillRect(0, 0, width, height);
        }

        Graphics2D fx = (Graphics2D) g.create();
        fx.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        fx.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,
                (float) Math.max(0.0, Math.min(1.0, fade))));

        if (effect.kind == Kind.CAPTURE) {
            double grow = Math.min(1.0, progress / 0.5);
            double scale = 0.55 + 0.45 * easeOut(grow);
            int size = (int) (130 * scale);
            PieceIcon.paint(fx, effect.pieceName, effect.side, cx, cy, size, false,
                    PosterStyle.MIN_CARD);

            double tauntIn = smoothstep(0.28, 0.55, progress);
            if (tauntIn > 0.01) {
                Composite old = fx.getComposite();
                multiplyAlpha(fx, tauntIn);
                int maxW = Math.max(140, width - 100);
                Font font = fitFont(fx, effect.taunt, maxW - 40, 18, Font.BOLD);
                fx.setFont(font);
                FontMetrics fm = fx.getFontMetrics();
                int textW = fm.stringWidth(effect.taunt);
                int boxW = Math.min(maxW, Math.max(140, textW + 40));
                int boxH = 38;
                int bx = cx - boxW / 2;
                int by = cy + 112;
                fx.setColor(PosterStyle.MIN_CARD);
                fx.fillRoundRect(bx, by, boxW, boxH, 10, 10);
                fx.setColor(PosterStyle.MIN_LINE);
                fx.setStroke(new BasicStroke(1f));
                fx.drawRoundRect(bx, by, boxW, boxH, 10, 10);
                fx.setColor(PosterStyle.MIN_INK);
                int baseline = by + (boxH - (fm.getAscent() + fm.getDescent())) / 2 + fm.getAscent();
                fx.drawString(effect.taunt, cx - textW / 2, baseline);
                fx.setComposite(old);
            }
        } else {
            double scale = 0.6 + 0.4 * easeOut(Math.min(1.0, progress / 0.5));
            int boxW = (int) (260 * scale);
            int boxH = (int) (90 * scale);
            int bx = cx - boxW / 2;
            int by = cy - boxH / 2;
            fx.setColor(PosterStyle.MIN_CARD);
            fx.fillRoundRect(bx, by, boxW, boxH, 14, 14);
            fx.setColor(PosterStyle.MIN_LINE);
            fx.setStroke(new BasicStroke(1.2f));
            fx.drawRoundRect(bx, by, boxW, boxH, 14, 14);
            String text = I18n.t("effect.check");
            Font font = fitFont(fx, text, Math.max(60, boxW - 30),
                    Math.max(14, (int) (boxH * 0.55)), Font.BOLD);
            fx.setFont(font);
            fx.setColor(PosterStyle.MIN_INK);
            FontMetrics fm = fx.getFontMetrics();
            int baseline = by + (boxH - (fm.getAscent() + fm.getDescent())) / 2 + fm.getAscent();
            fx.drawString(text, cx - fm.stringWidth(text) / 2, baseline);
        }
        fx.dispose();
    }

    // ================= 吃子 =================

    private void paintCapture(Graphics2D g, Effect effect, double progress, boolean journal,
                              int width, int height, int cx, int cy) {
        double grow = Math.min(1.0, progress / 0.56);
        double scale = 0.32 + 0.72 * easeOut(grow);
        if (progress > 0.56) {
            scale += 0.018 * Math.sin((progress - 0.56) * Math.PI * 7);
        }
        double glow = smoothstep(0.28, 0.76, progress)
                * (0.72 + 0.28 * Math.sin((progress - 0.28) * Math.PI * 8));
        double fade = 1.0 - smoothstep(0.88, 1.0, progress);
        double tauntIn = smoothstep(0.32, 0.58, progress);

        int dim = (int) ((journal ? 142 : 155) * smoothstep(0.0, 0.12, progress)
                * (1.0 - smoothstep(0.90, 1.0, progress)));
        dim(g, journal, dim, width, height);

        Graphics2D fx = (Graphics2D) g.create();
        fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) fade));

        if (journal) {
            paintJournalCapture(fx, effect, progress, scale, glow, tauntIn, cx, cy, width);
        } else {
            paintVintageCapture(fx, effect, progress, scale, glow, tauntIn, cx, cy, width);
        }
        fx.dispose();
    }

    private void paintJournalCapture(Graphics2D g, Effect effect, double progress,
                                     double scale, double glow, double tauntIn,
                                     int cx, int cy, int width) {
        drawHalo(g, cx, cy, 190, glow, true);
        drawRays(g, cx, cy, 92, 190, progress * 0.35, glow, true);
        drawGlowRings(g, cx, cy, 112 * scale, glow, true);
        drawGlints(g, cx, cy, 128 * scale, glow, true);

        Color paper = effect.side == Side.RED ? PosterStyle.J_PAPER_LIGHT : PosterStyle.J_KRAFT_LIGHT;
        Color backing = effect.side == Side.RED ? PosterStyle.J_KRAFT_LIGHT : PosterStyle.J_KRAFT;
        Color stitch = effect.side == Side.RED ? PosterStyle.J_ROSE : PosterStyle.J_OLIVE;

        Graphics2D med = (Graphics2D) g.create();
        med.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        med.translate(cx, cy);
        med.scale(scale, scale);

        // 两圈撕边纸片，后面一圈牛皮纸，前面一圈白/牛皮纸
        Random random = new Random(effect.pieceName.hashCode() * 31L
                + (effect.side == Side.RED ? 17 : 29));
        Path2D back = tornCircle(random, 103, 4.2);
        med.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 95));
        med.translate(7, 9);
        med.fill(back);
        med.translate(-7, -9);
        med.setColor(backing);
        med.fill(back);
        med.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 170));
        med.setStroke(new BasicStroke(1.4f));
        med.draw(back);

        Path2D front = tornCircle(new Random(effect.pieceName.hashCode() * 17L + 3), 88, 3.2);
        med.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 85));
        med.translate(4, 6);
        med.fill(front);
        med.translate(-4, -6);
        med.setColor(paper);
        med.fill(front);
        med.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 170));
        med.setStroke(new BasicStroke(1.2f));
        med.draw(front);

        // 一圈缝线
        med.setColor(PosterStyle.alpha(stitch, 185));
        med.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0f, new float[]{4f, 4f}, 0f));
        med.draw(new Ellipse2D.Double(-80, -80, 160, 160));

        // 上方压一小条牛皮纸胶带
        paintTape(med, -68, -104, 108, 24, -13, PosterStyle.J_KRAFT_LIGHT);

        // 周围插两枝压干的叶子
        paintLeaf(med, -98, -42, 42, 15, -122, PosterStyle.J_OLIVE, PosterStyle.J_BROWN);
        paintLeaf(med, -93, -27, 34, 13, -55, PosterStyle.J_OLIVE_DARK, PosterStyle.J_BROWN);
        paintLeaf(med, 87, 39, 38, 13, 42, PosterStyle.J_OLIVE, PosterStyle.J_BROWN);
        paintLeaf(med, 95, 26, 33, 12, 107, PosterStyle.J_OLIVE_DARK, PosterStyle.J_BROWN);

        PieceIcon.paint(med, effect.pieceName, effect.side, 0, 0, 122, true, paper);
        med.dispose();

        if (tauntIn > 0.01) {
            Composite old = g.getComposite();
            multiplyAlpha(g, tauntIn);
            paintJournalTaunt(g, effect.taunt, cx, cy + 136, width - 100);
            g.setComposite(old);
        }
    }

    private void paintVintageCapture(Graphics2D g, Effect effect, double progress,
                                     double scale, double glow, double tauntIn,
                                     int cx, int cy, int width) {
        drawHalo(g, cx, cy, 202, glow, false);
        drawRays(g, cx, cy, 96, 224, progress * 0.55, glow, false);
        drawGlowRings(g, cx, cy, 102 * scale, glow, false);
        drawGlints(g, cx, cy, 118 * scale, glow, false);

        Graphics2D med = (Graphics2D) g.create();
        med.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        med.translate(cx, cy);
        med.scale(scale, scale);

        // 米白圆牌 + 酒红双线
        med.setColor(PosterStyle.alpha(PosterStyle.WINE, 150));
        med.fillOval(-84, -80, 178, 178);
        med.setColor(PosterStyle.PAPER);
        med.fillOval(-88, -88, 176, 176);
        med.setColor(PosterStyle.MAROON_DEEP);
        med.setStroke(new BasicStroke(4f));
        med.drawOval(-88, -88, 176, 176);
        med.setColor(PosterStyle.MAROON);
        med.setStroke(new BasicStroke(1.6f));
        med.drawOval(-79, -79, 158, 158);

        // 圆牌一圈小星点
        med.setColor(PosterStyle.alpha(PosterStyle.RUST, 180));
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI * 2 / 16;
            med.fillOval((int) (Math.cos(a) * 70) - 2, (int) (Math.sin(a) * 70) - 2, 4, 4);
        }

        PieceIcon.paint(med, effect.pieceName, effect.side, 0, 0, 118, false, PosterStyle.PAPER);
        med.dispose();

        if (tauntIn > 0.01) {
            Composite old = g.getComposite();
            multiplyAlpha(g, tauntIn);
            paintVintageTaunt(g, effect.taunt, cx, cy + 136, width - 100);
            g.setComposite(old);
        }
    }

    // ================= 将军 =================

    private void paintCheck(Graphics2D g, double progress, boolean journal,
                            int width, int height, int cx, int cy) {
        double scale = 0.58 + 0.46 * easeOut(Math.min(1.0, progress / 0.5));
        if (progress > 0.5) {
            scale += 0.018 * Math.sin((progress - 0.5) * Math.PI * 6);
        }
        double glow = smoothstep(0.18, 0.66, progress)
                * (0.72 + 0.28 * Math.sin((progress - 0.18) * Math.PI * 8));
        double fade = 1.0 - smoothstep(0.82, 1.0, progress);

        int dim = (int) ((journal ? 105 : 115) * smoothstep(0.0, 0.12, progress)
                * (1.0 - smoothstep(0.86, 1.0, progress)));
        dim(g, journal, dim, width, height);

        Graphics2D fx = (Graphics2D) g.create();
        fx.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) fade));

        if (journal) {
            paintJournalCheck(fx, progress, scale, glow, cx, cy);
        } else {
            paintVintageCheck(fx, progress, scale, glow, cx, cy);
        }
        fx.dispose();
    }

    private void paintJournalCheck(Graphics2D g, double progress, double scale, double glow,
                                   int cx, int cy) {
        drawHalo(g, cx, cy, 215, glow, true);
        drawRays(g, cx, cy, 140, 238, progress * 0.25, glow, true);
        drawGlints(g, cx, cy, 205 * scale, glow, true);

        Graphics2D sign = (Graphics2D) g.create();
        sign.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        sign.translate(cx, cy);
        sign.rotate(Math.toRadians(-2.5));
        sign.scale(scale, scale);

        Random shapeRandom = new Random(9413);
        Path2D back = tornRect(shapeRandom, 352, 148, 4.0);
        sign.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 95));
        sign.translate(6, 8);
        sign.fill(back);
        sign.translate(-6, -8);
        sign.setColor(PosterStyle.J_KRAFT_LIGHT);
        sign.fill(back);

        Path2D front = tornRect(new Random(9414), 326, 120, 3.2);
        sign.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 75));
        sign.translate(3, 4);
        sign.fill(front);
        sign.translate(-3, -4);
        sign.setColor(PosterStyle.J_PAPER_LIGHT);
        sign.fill(front);
        sign.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 160));
        sign.setStroke(new BasicStroke(1.2f));
        sign.draw(front);

        // 虚线针脚
        sign.setColor(PosterStyle.alpha(PosterStyle.J_ROSE_DARK, 170));
        sign.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0f, new float[]{5f, 4f}, 0f));
        sign.draw(new RoundRectangle2D.Double(-151, -49, 302, 98, 12, 12));

        // 左上和右下压两片叶子
        paintLeaf(sign, -150, -39, 38, 14, 208, PosterStyle.J_OLIVE, PosterStyle.J_BROWN);
        paintLeaf(sign, 149, 38, 34, 12, 32, PosterStyle.J_OLIVE, PosterStyle.J_BROWN);

        // 印章
        sign.setColor(PosterStyle.alpha(PosterStyle.J_ROSE_DARK, 170));
        sign.setStroke(new BasicStroke(2f));
        sign.drawOval(120, -49, 28, 28);
        sign.fillOval(131, -38, 6, 6);

        paintCheckText(sign, I18n.t("effect.check"), 0, 0, PosterStyle.J_ROSE_DARK, 58, 280);
        sign.dispose();
    }

    private void paintVintageCheck(Graphics2D g, double progress, double scale, double glow,
                                   int cx, int cy) {
        drawHalo(g, cx, cy, 215, glow, false);
        drawRays(g, cx, cy, 140, 240, progress * 0.4, glow, false);
        drawGlints(g, cx, cy, 195 * scale, glow, false);

        Graphics2D sign = (Graphics2D) g.create();
        sign.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        sign.translate(cx, cy);
        sign.scale(scale, scale);

        sign.setColor(PosterStyle.alpha(PosterStyle.WINE, 140));
        sign.fillRoundRect(-159, -53, 326, 116, 18, 18);
        sign.setColor(PosterStyle.PAPER);
        sign.fillRoundRect(-163, -60, 326, 116, 18, 18);
        sign.setColor(PosterStyle.MAROON_DEEP);
        sign.setStroke(new BasicStroke(3.4f));
        sign.drawRoundRect(-163, -60, 326, 116, 18, 18);
        sign.setColor(PosterStyle.MAROON);
        sign.setStroke(new BasicStroke(1.2f));
        sign.drawRoundRect(-154, -51, 308, 98, 14, 14);

        // 两侧的小星花
        sign.setColor(PosterStyle.alpha(PosterStyle.RUST, 200));
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 3; i++) {
                int x = side * (142 - i * 10);
                int y = -38 + i * 28;
                sign.fillOval(x - 2, y - 2, 4, 4);
            }
        }

        paintCheckText(sign, I18n.t("effect.check"), 0, 0, PosterStyle.MAROON_DEEP, 60, 270);
        sign.dispose();
    }

    // ================= 细节画法 =================

    private void dim(Graphics2D g, boolean journal, int alpha, int width, int height) {
        if (alpha <= 0) {
            return;
        }
        g.setColor(journal
                ? PosterStyle.alpha(new Color(0x2A1F16), alpha)
                : PosterStyle.alpha(PosterStyle.WINE, alpha));
        g.fillRect(0, 0, width, height);
    }

    /** 柔和的外发光。 */
    private void drawHalo(Graphics2D g, int cx, int cy, double radius, double glow, boolean journal) {
        if (glow <= 0.01) {
            return;
        }
        float a = (float) Math.min(1.0, glow);
        Color[] colors;
        if (journal) {
            colors = new Color[]{
                    PosterStyle.alpha(PosterStyle.J_PAPER_LIGHT, (int) (150 * a)),
                    PosterStyle.alpha(PosterStyle.J_GOLD, (int) (88 * a)),
                    PosterStyle.alpha(PosterStyle.J_GOLD, 0)
            };
        } else {
            colors = new Color[]{
                    PosterStyle.alpha(PosterStyle.PAPER_TINT, (int) (165 * a)),
                    PosterStyle.alpha(PosterStyle.RUST, (int) (92 * a)),
                    PosterStyle.alpha(PosterStyle.RUST, 0)
            };
        }
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(cx, cy), (float) radius,
                new float[]{0f, 0.55f, 1f}, colors));
        g.fill(new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2));
        g.setPaint(null);
    }

    /** 放射状光线，复古背景下面那张招牌背后用得多一点。 */
    private void drawRays(Graphics2D g, int cx, int cy, double inner, double outer,
                          double rotation, double glow, boolean journal) {
        if (glow <= 0.01) {
            return;
        }
        int rays = journal ? 18 : 30;
        double base = rotation;
        for (int i = 0; i < rays; i++) {
            double a0 = base + i * Math.PI * 2 / rays;
            double a1 = a0 + (Math.PI * 2 / rays) * (journal ? 0.36 : 0.45);
            Path2D ray = new Path2D.Double();
            ray.moveTo(cx + Math.cos(a0) * inner, cy + Math.sin(a0) * inner);
            ray.lineTo(cx + Math.cos(a0) * outer, cy + Math.sin(a0) * outer);
            ray.lineTo(cx + Math.cos(a1) * outer, cy + Math.sin(a1) * outer);
            ray.lineTo(cx + Math.cos(a1) * inner, cy + Math.sin(a1) * inner);
            ray.closePath();
            Color color;
            if (journal) {
                color = i % 2 == 0 ? PosterStyle.J_PAPER_LIGHT : PosterStyle.J_GOLD;
            } else {
                color = i % 2 == 0 ? PosterStyle.PAPER_TINT : PosterStyle.RUST;
            }
            int alpha = (int) ((journal ? 34 : 58) * Math.min(1.0, glow)
                    * (i % 2 == 0 ? 1.0 : 0.72));
            g.setColor(PosterStyle.alpha(color, alpha));
            g.fill(ray);
        }
    }

    /** 图标外圈的几层发光圆环，让“外发光”明显一点。 */
    private void drawGlowRings(Graphics2D g, int cx, int cy, double baseRadius,
                               double glow, boolean journal) {
        if (glow <= 0.01) {
            return;
        }
        Color color = journal ? PosterStyle.J_PAPER_LIGHT : PosterStyle.PAPER_TINT;
        for (int i = 0; i < 3; i++) {
            double r = baseRadius + i * 15;
            int alpha = (int) ((journal ? 95 : 135) * Math.min(1.0, glow) / (i + 1.0));
            g.setColor(PosterStyle.alpha(color, alpha));
            g.setStroke(new BasicStroke((float) (journal ? 7 - i * 1.8 : 8 - i * 2.0),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        }
    }

    /** 外圈零星的亮片/金粉，手帐像撒了亮片，复古像旧海报上的星点。 */
    private void drawGlints(Graphics2D g, int cx, int cy, double radius,
                            double glow, boolean journal) {
        if (glow <= 0.01) {
            return;
        }
        Random random = new Random(journal ? 5001 : 6001);
        int count = journal ? 12 : 14;
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = radius + random.nextDouble() * 46;
            int x = (int) (cx + Math.cos(angle) * distance);
            int y = (int) (cy + Math.sin(angle) * distance);
            int size = 2 + random.nextInt(journal ? 3 : 2);
            int alpha = (int) ((journal ? 120 : 155) * Math.min(1.0, glow)
                    * (0.45 + random.nextDouble() * 0.55));
            g.setColor(PosterStyle.alpha(
                    journal ? PosterStyle.J_GOLD : PosterStyle.PAPER_TINT, alpha));
            if (journal) {
                g.fillOval(x - size / 2, y - size / 2, size, size);
            } else {
                g.setStroke(new BasicStroke(1.2f));
                g.drawLine(x - size, y, x + size, y);
                g.drawLine(x, y - size, x, y + size);
            }
        }
    }

    /** 把手画在特效层里的文字抄到画布中间。 */
    private void paintCheckText(Graphics2D g, String text, int cx, int cy,
                                Color color, int size, int maxWidth) {
        Font font = fitFont(g, text, maxWidth, size, Font.BOLD);
        g.setFont(font);
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(text);
        int baseline = cy - (fm.getAscent() + fm.getDescent()) / 2 + fm.getAscent();
        g.drawString(text, cx - textW / 2, baseline);
    }

    private void paintJournalTaunt(Graphics2D g, String text, int cx, int cy, int maxWidth) {
        Font font = fitFont(g, text, Math.max(80, maxWidth - 56), 20, Font.BOLD);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(text);
        int boxW = Math.min(maxWidth, Math.max(120, textW + 48));
        int boxH = 40;

        int x = cx - boxW / 2;
        int y = cy - boxH / 2;
        Graphics2D strip = (Graphics2D) g.create();
        strip.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D shape = tornRect(new Random(7711), boxW, boxH, 2.2);
        strip.translate(cx, cy);
        strip.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 75));
        strip.translate(3, 4);
        strip.fill(shape);
        strip.translate(-3, -4);
        strip.setColor(PosterStyle.J_PAPER_LIGHT);
        strip.fill(shape);
        strip.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 160));
        strip.setStroke(new BasicStroke(1f));
        strip.draw(shape);
        strip.setColor(PosterStyle.alpha(PosterStyle.J_KRAFT_DARK, 120));
        strip.setStroke(new BasicStroke(0.8f));
        strip.drawLine((int) (-boxW / 2 + 10), (int) -boxH / 2 + 7,
                (int) (boxW / 2 - 10), (int) -boxH / 2 + 7);
        strip.dispose();

        g.setColor(PosterStyle.J_BROWN_DARK);
        int baseline = cy - (fm.getAscent() + fm.getDescent()) / 2 + fm.getAscent();
        g.drawString(text, cx - textW / 2, baseline);
    }

    private void paintVintageTaunt(Graphics2D g, String text, int cx, int cy, int maxWidth) {
        Font font = fitFont(g, text, Math.max(90, maxWidth - 66), 20, Font.BOLD);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(text);
        int boxW = Math.min(maxWidth, Math.max(140, textW + 52));
        int boxH = 42;

        int x = cx - boxW / 2;
        int y = cy - boxH / 2;
        Graphics2D ribbon = (Graphics2D) g.create();
        ribbon.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ribbon.setColor(PosterStyle.alpha(PosterStyle.WINE, 140));
        ribbon.fillRoundRect(x + 4, y + 6, boxW, boxH, 12, 12);

        // 两侧燕尾
        Path2D leftTail = new Path2D.Double();
        leftTail.moveTo(x + 2, y + 5);
        leftTail.lineTo(x - 18, y + boxH / 2.0);
        leftTail.lineTo(x + 2, y + boxH - 5);
        leftTail.closePath();
        ribbon.setColor(PosterStyle.PAPER);
        ribbon.fill(leftTail);
        ribbon.setColor(PosterStyle.MAROON_DEEP);
        ribbon.setStroke(new BasicStroke(2.2f));
        ribbon.draw(leftTail);

        Path2D rightTail = new Path2D.Double();
        rightTail.moveTo(x + boxW - 2, y + 5);
        rightTail.lineTo(x + boxW + 18, y + boxH / 2.0);
        rightTail.lineTo(x + boxW - 2, y + boxH - 5);
        rightTail.closePath();
        ribbon.setColor(PosterStyle.PAPER);
        ribbon.fill(rightTail);
        ribbon.setColor(PosterStyle.MAROON_DEEP);
        ribbon.draw(rightTail);

        ribbon.setColor(PosterStyle.PAPER);
        ribbon.fillRoundRect(x, y, boxW, boxH, 12, 12);
        ribbon.setColor(PosterStyle.MAROON_DEEP);
        ribbon.setStroke(new BasicStroke(2.4f));
        ribbon.drawRoundRect(x, y, boxW, boxH, 12, 12);
        ribbon.setColor(PosterStyle.MAROON);
        ribbon.setStroke(new BasicStroke(1f));
        ribbon.drawRoundRect(x + 6, y + 6, boxW - 12, boxH - 12, 8, 8);
        ribbon.dispose();

        g.setColor(PosterStyle.MAROON_DEEP);
        int baseline = cy - (fm.getAscent() + fm.getDescent()) / 2 + fm.getAscent();
        g.drawString(text, cx - textW / 2, baseline);
    }

    private static Font fitFont(Graphics2D g, String text, int maxWidth, int startSize, int style) {
        int size = startSize;
        Font font = PosterStyle.uiFont(style, size);
        while (size > 10 && g.getFontMetrics(font).stringWidth(text) > maxWidth) {
            size--;
            font = PosterStyle.uiFont(style, size);
        }
        return font;
    }

    private static void paintTape(Graphics2D g, int x, int y, int w, int h,
                                  double angle, Color color) {
        Graphics2D tape = (Graphics2D) g.create();
        tape.rotate(Math.toRadians(angle), x + w / 2.0, y + h / 2.0);
        tape.setColor(PosterStyle.alpha(PosterStyle.J_BROWN_DARK, 45));
        tape.fillRect(x + 2, y + 3, w, h);
        tape.setColor(PosterStyle.alpha(color, 220));
        tape.fillRect(x, y, w, h);
        tape.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 80));
        tape.setStroke(new BasicStroke(0.8f));
        tape.drawRect(x, y, w, h);
        tape.setColor(PosterStyle.alpha(PosterStyle.J_BROWN, 35));
        for (int i = 0; i < w; i += 7) {
            tape.drawLine(x + i, y + 2, x + i, y + h - 2);
        }
        tape.dispose();
    }

    private static Path2D tornCircle(Random random, double radius, double jitter) {
        Path2D path = new Path2D.Double();
        int points = 76;
        for (int i = 0; i < points; i++) {
            double angle = i * Math.PI * 2 / points;
            double r = radius + (random.nextDouble() * 2 - 1) * jitter;
            double x = Math.cos(angle) * r;
            double y = Math.sin(angle) * r;
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.closePath();
        return path;
    }

    private static Path2D tornRect(Random random, double w, double h, double jitter) {
        double left = -w / 2;
        double right = w / 2;
        double top = -h / 2;
        double bottom = h / 2;
        int steps = 8;
        Path2D path = new Path2D.Double();
        path.moveTo(left, top + rough(random, jitter));
        for (int i = 1; i <= steps; i++) {
            path.lineTo(left + w * i / steps, top + rough(random, jitter * 0.5));
        }
        path.lineTo(right, top + rough(random, jitter));
        for (int i = 1; i <= steps; i++) {
            path.lineTo(right + rough(random, jitter * 0.5), top + h * i / steps);
        }
        path.lineTo(right + rough(random, jitter), bottom);
        for (int i = steps - 1; i >= 0; i--) {
            path.lineTo(left + w * i / steps, bottom + rough(random, jitter * 0.5));
        }
        path.lineTo(left, bottom + rough(random, jitter));
        for (int i = steps - 1; i > 0; i--) {
            path.lineTo(left + rough(random, jitter * 0.5), top + h * i / steps);
        }
        path.closePath();
        return path;
    }

    private static void paintLeaf(Graphics2D g, double x, double y, double length,
                                  double width, double angle, Color fill, Color outline) {
        Graphics2D lg = (Graphics2D) g.create();
        lg.translate(x, y);
        lg.rotate(Math.toRadians(angle));
        Path2D leaf = new Path2D.Double();
        leaf.moveTo(0, 0);
        leaf.curveTo(length * 0.2, -width, length * 0.76, -width * 0.7, length, 0);
        leaf.curveTo(length * 0.76, width * 0.7, length * 0.2, width, 0, 0);
        leaf.closePath();
        lg.setColor(fill);
        lg.fill(leaf);
        lg.setColor(PosterStyle.alpha(outline, 130));
        lg.setStroke(new BasicStroke(0.9f));
        lg.draw(leaf);
        lg.drawLine(0, 0, (int) (length * 0.9), 0);
        lg.dispose();
    }

    private static void multiplyAlpha(Graphics2D g, double factor) {
        Composite composite = g.getComposite();
        if (composite instanceof AlphaComposite alphaComposite) {
            float alpha = (float) Math.max(0.0, Math.min(1.0,
                    alphaComposite.getAlpha() * factor));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        }
    }

    private static double smoothstep(double edge0, double edge1, double x) {
        if (x <= edge0) {
            return 0.0;
        }
        if (x >= edge1) {
            return 1.0;
        }
        double t = (x - edge0) / (edge1 - edge0);
        return t * t * (3 - 2 * t);
    }

    private static double easeOut(double t) {
        double u = 1.0 - Math.max(0.0, Math.min(1.0, t));
        return 1.0 - u * u * u;
    }

    private static double rough(Random random, double amount) {
        return (random.nextDouble() * 2 - 1) * amount;
    }
}
