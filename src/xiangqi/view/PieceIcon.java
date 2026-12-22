package xiangqi.view;

import xiangqi.model.Side;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * 棋子的小图标：每种棋子一个图形，车是车轮、马是马头、炮是炮筒……
 * 两个背景只换墨色和纸色，形状一样，画在纸片或奖章上时能看出对应的棋子。
 */
public final class PieceIcon {

    public enum Kind { GENERAL, ADVISOR, ELEPHANT, HORSE, ROOK, CANNON, SOLDIER }

    private PieceIcon() {
        // 工具类不用 new
    }

    public static Kind kindOf(String name) {
        if (name == null) {
            return Kind.SOLDIER;
        }
        return switch (name) {
            case "帅", "将" -> Kind.GENERAL;
            case "仕", "士" -> Kind.ADVISOR;
            case "相", "象" -> Kind.ELEPHANT;
            case "马" -> Kind.HORSE;
            case "车" -> Kind.ROOK;
            case "炮" -> Kind.CANNON;
            case "兵", "卒" -> Kind.SOLDIER;
            default -> Kind.SOLDIER;
        };
    }

    /**
     * 画一枚棋子图标。cx/cy 是图标中心，size 是占用的正方形边长。
     * 图标会按阵营选墨色：红方偏玫瑰红/酒红，黑方偏棕墨/黑墨。
     */
    public static void paint(Graphics2D g, String pieceName, Side side, int cx, int cy,
                             int size, boolean journal, Color paper) {
        paint(g, kindOf(pieceName), side, cx, cy, size, journal, paper);
    }

    public static void paint(Graphics2D g, Kind kind, Side side, int cx, int cy,
                             int size, boolean journal, Color paper) {
        if (PosterStyle.isMinimalMode()) {
            paintMinimal(g, kind, side, cx, cy, size);
            return;
        }
        Color ink = journal
                ? (side == Side.RED ? PosterStyle.J_ROSE_DARK : PosterStyle.J_BROWN_DARK)
                : (side == Side.RED ? PosterStyle.MAROON_DEEP : PosterStyle.INK);

        Graphics2D ig = (Graphics2D) g.create();
        ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ig.translate(cx, cy);
        ig.scale(size / 100.0, size / 100.0);

        Color soft = PosterStyle.mix(ink, paper, journal ? 0.28 : 0.22);
        switch (kind) {
            case GENERAL -> drawCrown(ig, ink, paper, soft);
            case ADVISOR -> drawFan(ig, ink, paper, soft);
            case ELEPHANT -> drawElephant(ig, ink, paper, soft);
            case HORSE -> drawHorse(ig, ink, paper, soft);
            case ROOK -> drawWheel(ig, ink, paper, soft);
            case CANNON -> drawCannon(ig, ink, paper, soft);
            case SOLDIER -> drawSpear(ig, ink, paper, soft);
        }
        ig.dispose();
    }

    /** 基础极简棋子图标：白底圆片 + 细线圈 + 棋子字。 */
    private static void paintMinimal(Graphics2D g, Kind kind, Side side, int cx, int cy, int size) {
        int r = Math.max(2, size / 2 - 1);
        Color ink = side == Side.RED ? PosterStyle.MAROON_DEEP : PosterStyle.MIN_INK;
        Graphics2D ig = (Graphics2D) g.create();
        ig.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ig.setColor(PosterStyle.MIN_CARD);
        ig.fillOval(cx - r, cy - r, r * 2, r * 2);
        ig.setColor(ink);
        ig.setStroke(new BasicStroke(Math.max(1f, size / 24f)));
        ig.drawOval(cx - r, cy - r, r * 2, r * 2);
        String glyph = switch (kind) {
            case GENERAL -> side == Side.RED ? "帅" : "将";
            case ADVISOR -> side == Side.RED ? "仕" : "士";
            case ELEPHANT -> side == Side.RED ? "相" : "象";
            case HORSE -> "马";
            case ROOK -> "车";
            case CANNON -> "炮";
            case SOLDIER -> side == Side.RED ? "兵" : "卒";
        };
        PosterStyle.paintUiText(ig, glyph, cx - size / 2, cy - size / 2, size, size,
                Math.max(8, (int) (size * 0.5)), java.awt.Font.BOLD, 0, ink,
                javax.swing.SwingConstants.CENTER);
        ig.dispose();
    }

    /** 帅/将：一顶三尖冠。 */
    private static void drawCrown(Graphics2D g, Color ink, Color paper, Color soft) {
        Path2D crown = new Path2D.Double();
        crown.moveTo(-35, 23);
        crown.lineTo(-35, -15);
        crown.lineTo(-17, 5);
        crown.lineTo(0, -31);
        crown.lineTo(17, 5);
        crown.lineTo(35, -15);
        crown.lineTo(35, 23);
        crown.closePath();
        g.setColor(ink);
        g.fill(crown);

        // 冠沿的压条和宝石
        g.setColor(paper);
        g.fillRect(-31, 13, 62, 4);
        g.fillOval(-4, 15, 8, 8);
        g.fillOval(-39, -18, 8, 8);
        g.fillOval(-4, -35, 8, 8);
        g.fillOval(31, -18, 8, 8);
        g.setColor(soft);
        g.fillOval(-7, -28, 14, 14);
    }

    /** 仕/士：一把打开的折扇，像军师手里的那把。 */
    private static void drawFan(Graphics2D g, Color ink, Color paper, Color soft) {
        double cx = 0;
        double cy = 35;
        double inner = 16;
        double outer = 56;
        double start = 200;
        double end = 340;

        Path2D fan = new Path2D.Double();
        for (double a = start; a <= end; a += 2) {
            double rad = Math.toRadians(a);
            double x = cx + Math.cos(rad) * outer;
            double y = cy + Math.sin(rad) * outer;
            if (a == start) {
                fan.moveTo(cx + Math.cos(rad) * inner, cy + Math.sin(rad) * inner);
                fan.lineTo(x, y);
            } else {
                fan.lineTo(x, y);
            }
        }
        for (double a = end; a >= start; a -= 2) {
            double rad = Math.toRadians(a);
            fan.lineTo(cx + Math.cos(rad) * inner, cy + Math.sin(rad) * inner);
        }
        fan.closePath();

        g.setColor(soft);
        g.fill(fan);
        g.setColor(ink);
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(fan);

        // 扇骨
        g.setColor(ink);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (double a = 212; a < end; a += 16) {
            double rad = Math.toRadians(a);
            g.drawLine((int) (cx + Math.cos(rad) * (inner + 2)),
                    (int) (cy + Math.sin(rad) * (inner + 2)),
                    (int) (cx + Math.cos(rad) * (outer - 3)),
                    (int) (cy + Math.sin(rad) * (outer - 3)));
        }

        // 扇轴
        g.setColor(ink);
        g.fillOval((int) cx - 7, (int) cy - 7, 14, 14);
        g.setColor(paper);
        g.fillOval((int) cx - 3, (int) cy - 3, 6, 6);
    }

    /** 相/象：正面的象头，长鼻子和大耳朵。 */
    private static void drawElephant(Graphics2D g, Color ink, Color paper, Color soft) {
        // 两只大耳朵
        g.setColor(soft);
        Ellipse2D leftEar = new Ellipse2D.Double(-49, -32, 35, 50);
        Ellipse2D rightEar = new Ellipse2D.Double(14, -32, 35, 50);
        g.fill(leftEar);
        g.fill(rightEar);

        // 脑袋
        g.setColor(ink);
        g.fill(new Ellipse2D.Double(-26, -30, 52, 52));

        // 长鼻子，往右下卷一点
        g.setColor(ink);
        g.setStroke(new BasicStroke(14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D trunk = new Path2D.Double();
        trunk.moveTo(0, 8);
        trunk.curveTo(0, 28, 9, 40, 17, 44);
        trunk.curveTo(23, 46, 27, 40, 23, 34);
        g.draw(trunk);

        // 象牙和眼睛
        g.setColor(paper);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(-21, 18, -29, 34);
        g.drawLine(21, 18, 29, 34);
        g.fillOval(-16, -13, 8, 8);
        g.fillOval(8, -13, 8, 8);

        // 耳朵上轻轻压两道褶子
        g.setColor(PosterStyle.alpha(paper, 115));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(-45, -27, 28, 40, 215, 75, Arc2D.OPEN));
        g.draw(new Arc2D.Double(17, -27, 28, 40, 250, 75, Arc2D.OPEN));
    }

    /** 马：朝左的侧面马头，带两只耳朵和一撮鬃毛。 */
    private static void drawHorse(Graphics2D g, Color ink, Color paper, Color soft) {
        Path2D horse = new Path2D.Double();
        horse.moveTo(-38, 44);          // 脖子前侧底
        horse.lineTo(-27, 20);          // 喉部
        horse.lineTo(-45, 8);           // 下颌
        horse.lineTo(-51, -3);          // 嘴尖
        horse.lineTo(-48, -14);         // 鼻梁
        horse.lineTo(-36, -21);         // 额头
        horse.lineTo(-34, -48);         // 耳朵
        horse.lineTo(-19, -34);         // 耳后
        horse.lineTo(-9, -26);          // 头顶后侧
        horse.lineTo(15, -21);          // 颈部上方
        horse.lineTo(6, -7);            // 鬃毛缺口
        horse.lineTo(27, 5);            // 鬃毛尖
        horse.lineTo(35, 27);
        horse.lineTo(33, 44);
        horse.closePath();

        g.setColor(ink);
        g.fill(horse);

        // 眼睛、鼻孔
        g.setColor(paper);
        g.fillOval(-29, -15, 8, 8);
        g.fillOval(-44, -6, 5, 5);

        // 鬃毛上的一小段刻线
        g.setColor(PosterStyle.alpha(paper, 135));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(2, -17, 20, -4);
        g.drawLine(3, 3, 25, 15);

        // 脖子下缘稍微提亮一点
        g.setColor(soft);
        g.fillOval(-20, 28, 30, 18);
    }

    /** 车：一只木车轮，外面一圈厚轮箍，中间有辐条。 */
    private static void drawWheel(Graphics2D g, Color ink, Color paper, Color soft) {
        g.setColor(ink);
        g.setStroke(new BasicStroke(9f));
        g.drawOval(-42, -42, 84, 84);

        g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            g.drawLine(0, 0, (int) (Math.cos(a) * 34), (int) (Math.sin(a) * 34));
        }

        g.setColor(ink);
        g.fillOval(-12, -12, 24, 24);
        g.setColor(paper);
        g.fillOval(-5, -5, 10, 10);
        g.setColor(soft);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(-46, -46, 92, 92, 190, 70, Arc2D.OPEN));
    }

    /** 炮：斜架着的炮筒，下面带两只小轮。 */
    private static void drawCannon(Graphics2D g, Color ink, Color paper, Color soft) {
        // 炮筒
        g.setColor(ink);
        g.setStroke(new BasicStroke(17f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(-22, 15, 28, -21);

        // 炮口
        g.fillOval(23, -35, 24, 24);
        g.setColor(paper);
        g.fillOval(30, -28, 10, 10);
        g.setColor(ink);
        g.fillOval(33, -25, 4, 4);

        // 炮架和车轮
        g.setColor(soft);
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(-26, 22, 6, 40);

        g.setColor(ink);
        g.setStroke(new BasicStroke(7f));
        g.drawOval(-39, 15, 30, 30);
        g.fillOval(-29, 25, 10, 10);

        g.setColor(paper);
        g.fillOval(-27, 27, 6, 6);
    }

    /** 兵/卒：一杆斜放的长矛，带矛头和红缨。 */
    private static void drawSpear(Graphics2D g, Color ink, Color paper, Color soft) {
        // 矛杆
        g.setColor(ink);
        g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(-28, 36, 18, -22);

        // 矛头
        Path2D head = new Path2D.Double();
        head.moveTo(13, -18);
        head.lineTo(27, -48);
        head.lineTo(36, -23);
        head.closePath();
        g.fill(head);

        // 矛缨和绑绳
        g.setColor(paper);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(18, -17, 30, -8);
        g.drawLine(18, -17, 12, -6);
        g.drawLine(18, -17, 28, -19);
        g.setColor(soft);
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(-27, 26, -17, 33);
        g.drawLine(-21, 18, -11, 25);
    }
}
