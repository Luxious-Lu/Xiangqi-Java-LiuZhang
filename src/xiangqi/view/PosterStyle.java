package xiangqi.view;

import xiangqi.skin.Skin;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Window;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 三套整体皮肤：基础极简（纯色平面）、旧纸手帐（亚麻布、旧纸、剪报字）、
 * 红白复古（奶油旧纸 + 栗红光线）。商城购买并装备后全窗口即时切换。
 */
public final class PosterStyle {

    // 参考海报的配色：旧纸奶油色 + 栗红/酒红油墨，几乎只有这一组颜色
    public static final Color PAPER_BASE = new Color(0xF1E2CB);
    public static final Color PAPER_TINT = new Color(0xEAD8BF);
    public static final Color CREAM = new Color(0xE8D3B5);
    public static final Color PAPER = new Color(0xF8EEDB);
    public static final Color INK = new Color(0x3B2520);
    public static final Color WINE = new Color(0x4A1B1E);
    public static final Color MAROON = new Color(0x7A3834);
    public static final Color MAROON_DEEP = new Color(0x5C2325);
    public static final Color MAROON_LIGHT = new Color(0xC08A73);
    public static final Color RUST = new Color(0x9C5C4C);
    public static final Color RUST_DARK = new Color(0x86483D);
    public static final Color RED = new Color(0x9C3E32);

    // 背景一的手帐旧纸配色：牛皮纸、亚麻、旧报纸和晒干的花草
    public static final Color J_LINEN = new Color(0xD9C4A6);
    public static final Color J_LINEN_DARK = new Color(0xC4AB88);
    public static final Color J_PAPER = new Color(0xF2E7D5);
    public static final Color J_PAPER_LIGHT = new Color(0xFAF3E6);
    public static final Color J_CREAM = new Color(0xE8D9C1);
    public static final Color J_KRAFT = new Color(0xC4A77C);
    public static final Color J_KRAFT_LIGHT = new Color(0xDCC6A4);
    public static final Color J_KRAFT_DARK = new Color(0x8A6A4B);
    public static final Color J_BROWN = new Color(0x5E4936);
    public static final Color J_BROWN_DARK = new Color(0x3D2E23);
    public static final Color J_INK = new Color(0x2D241C);
    public static final Color J_OLIVE = new Color(0x727758);
    public static final Color J_OLIVE_DARK = new Color(0x50563D);
    public static final Color J_ROSE = new Color(0xA56C64);
    public static final Color J_ROSE_DARK = new Color(0x7B4943);
    public static final Color J_GOLD = new Color(0xAD8A59);
    public static final Color J_NEWSPRINT = new Color(0xD7CEBE);

    // 基础极简风格：浅暖白底、细线、少量暗红强调，不画旧纸/剪报/做旧纹理
    public static final Color MIN_BG = new Color(0xFAF8F3);
    public static final Color MIN_CARD = new Color(0xFFFFFF);
    public static final Color MIN_LINE = new Color(0xD8D1C5);
    public static final Color MIN_INK = new Color(0x3B352E);
    public static final Color MIN_MUTED = new Color(0x8A8378);
    public static final Color MIN_ACCENT = new Color(0x7A3834);

    // 拼贴字用的旧杂志纸片色，比主界面稍微跳一点
    private static final Color[] RANSOM_TILES = {
            new Color(0xD8A542), new Color(0x3E8882), new Color(0x30456B),
            new Color(0xC76547), new Color(0xD28A97), new Color(0x97A053),
            new Color(0x7A577F), new Color(0xF2E5D0), new Color(0x272324),
            new Color(0xE4C35F), new Color(0x4F89A5), new Color(0xB84D4E),
            new Color(0xE6D5B9)
    };
    private static final String[] RANSOM_CN_TITLE_FONTS = {
            "华文琥珀", "华文新魏", "黑体", "微软雅黑",
            "华文隶书", "方正姚体", "宋体", "华文行楷"
    };
    private static final String[] RANSOM_CN_BUTTON_FONTS = {
            "华文琥珀", "华文新魏", "黑体", "微软雅黑", "方正姚体"
    };
    private static final String[] RANSOM_EN_FONTS = {
            "Bookman Old Style", "Georgia", "Impact",
            "Franklin Gothic Medium", "Courier New"
    };
    // 当前皮肤：商品 ID 与 Skin 枚举保持一致
    private static Skin skin = Skin.MINIMAL;
    private static final List<Runnable> SKIN_LISTENERS = new ArrayList<>();

    private PosterStyle() {
        // 工具类不用 new
    }

    // ---------------- 皮肤状态与字体/颜色小工具 ----------------

    public static Skin currentSkin() {
        return skin;
    }

    public static String currentSkinId() {
        return skin.id();
    }

    public static boolean isMinimalMode() {
        return skin == Skin.MINIMAL;
    }

    public static boolean isCollageMode() {
        return skin == Skin.JOURNAL;
    }

    public static boolean isVintageMode() {
        return skin == Skin.VINTAGE;
    }

    /**
     * 应用一套皮肤：未知 ID 回退基础极简。
     * 已经开着的窗口不能重开，所以字体和自绘内容由这里统一刷新。
     */
    public static void applySkin(String skinId) {
        Skin next = Skin.fromId(skinId);
        skin = next;
        for (Window window : Window.getWindows()) {
            refreshFonts(window);
            window.repaint();
        }
        fireSkinListeners();
    }

    public static void addSkinListener(Runnable listener) {
        if (listener != null && !SKIN_LISTENERS.contains(listener)) {
            SKIN_LISTENERS.add(listener);
        }
    }

    public static void removeSkinListener(Runnable listener) {
        SKIN_LISTENERS.remove(listener);
    }

    private static void fireSkinListeners() {
        for (Runnable listener : new ArrayList<>(SKIN_LISTENERS)) {
            try {
                listener.run();
            } catch (RuntimeException ignored) {
                // 单个窗口刷新失败不影响其他窗口
            }
        }
    }

    /** 复古背景的英文小标签用 Bookman Old Style；手帐和极简统一用微软雅黑。 */
    public static Font englishFont(int style, int size) {
        if (isVintageMode()) {
            return new Font("Bookman Old Style", style, size);
        }
        return new Font("微软雅黑", style, size);
    }

    public static Font uiFont(int style, int size) {
        if (isVintageMode()) {
            return new Font("华文新魏", style, size);
        }
        return new Font("微软雅黑", style, size);
    }

    /** 换背景时把窗口里现成的标签、输入框字体一起换掉。 */
    private static void refreshFonts(Component component) {
        if (component instanceof JLabel || component instanceof AbstractButton
                || component instanceof JTextComponent) {
            Font font = component.getFont();
            if (font != null) {
                component.setFont(uiFont(font.getStyle(), font.getSize()));
            }
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                refreshFonts(child);
            }
        }
    }

    /** 背景一里把原来的栗红标题条换成牛皮纸、橄榄绿或干玫瑰色。 */
    public static Color journalAccent(Color accent) {
        if (accent.equals(WINE) || accent.equals(MAROON_DEEP)) {
            return J_BROWN_DARK;
        }
        if (accent.equals(MAROON)) {
            return J_BROWN;
        }
        if (accent.equals(RUST_DARK)) {
            return J_KRAFT_DARK;
        }
        if (accent.equals(RUST)) {
            return J_OLIVE_DARK;
        }
        if (accent.equals(RED)) {
            return J_ROSE_DARK;
        }
        if (accent.equals(PAPER_TINT) || accent.equals(CREAM) || accent.equals(PAPER)) {
            return J_KRAFT_LIGHT;
        }
        return J_BROWN;
    }

    /** 根据底色决定文字用深色还是浅色。 */
    public static Color textOn(Color background) {
        int brightness = (background.getRed() * 299
                + background.getGreen() * 587
                + background.getBlue() * 114) / 1000;
        return brightness > 150 ? INK : CREAM;
    }

    public static Color lighten(Color color, double amount) {
        int r = color.getRed() + (int) ((255 - color.getRed()) * amount);
        int g = color.getGreen() + (int) ((255 - color.getGreen()) * amount);
        int b = color.getBlue() + (int) ((255 - color.getBlue()) * amount);
        return new Color(Math.min(r, 255), Math.min(g, 255), Math.min(b, 255));
    }

    /** 把两个颜色按比例混一下，用来压出旧纸和旧漆的暗部。 */
    public static Color mix(Color a, Color b, double amount) {
        int r = a.getRed() + (int) ((b.getRed() - a.getRed()) * amount);
        int g = a.getGreen() + (int) ((b.getGreen() - a.getGreen()) * amount);
        int bl = a.getBlue() + (int) ((b.getBlue() - a.getBlue()) * amount);
        return new Color(r, g, bl);
    }

    public static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    // ---------------- 画图用的小工具 ----------------

    /** 小菱形，拿来当宝石或者分隔符。 */
    public static void diamond(Graphics2D g, double cx, double cy, double r,
                               Color fill, Color outline) {
        Path2D shape = new Path2D.Double();
        shape.moveTo(cx, cy - r);
        shape.lineTo(cx + r, cy);
        shape.lineTo(cx, cy + r);
        shape.lineTo(cx - r, cy);
        shape.closePath();
        g.setColor(fill);
        g.fill(shape);
        if (outline != null) {
            g.setColor(outline);
            g.setStroke(new BasicStroke(1f));
            g.draw(shape);
        }
    }

    // ---------------- 统一字体的普通文字 ----------------

    /** 量一下统一字体下一串文字占多宽。 */
    public static int uiTextWidth(Graphics2D g, String text, int size, int style, int gap) {
        return plainTextWidth(g, text, size, style, gap, false);
    }

    /** 英文小标签单独量宽，背景二里会换成 Bookman Old Style。 */
    public static int englishTextWidth(Graphics2D g, String text, int size, int style, int gap) {
        return plainTextWidth(g, text, size, style, gap, true);
    }

    private static int plainTextWidth(Graphics2D g, String text, int size, int style,
                                      int gap, boolean english) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        Font font = english ? englishFont(style, Math.max(7, size))
                : uiFont(style, Math.max(7, size));
        return g.getFontMetrics(font).stringWidth(text) + gap * (text.length() - 1);
    }

    /**
     * 画统一字体的普通文字，比如标签、提示、棋子和河界上的字。
     * 区域放不下就慢慢缩小，不会把框撑破。
     */
    public static void paintUiText(Graphics2D g, String text, int x, int y, int w, int h,
                                   int baseSize, int style, int gap, Color color, int align) {
        paintPlainText(g, text, x, y, w, h, baseSize, style, gap, color, align, false);
    }

    /** 画英文小标签，背景二里会换成 Bookman Old Style。 */
    public static void paintEnglishText(Graphics2D g, String text, int x, int y, int w, int h,
                                        int baseSize, int style, int gap, Color color, int align) {
        paintPlainText(g, text, x, y, w, h, baseSize, style, gap, color, align, true);
    }

    private static void paintPlainText(Graphics2D g, String text, int x, int y, int w, int h,
                                       int baseSize, int style, int gap, Color color,
                                       int align, boolean english) {
        if (text == null || text.isEmpty() || w <= 0 || h <= 0) {
            return;
        }
        int size = Math.max(7, baseSize);
        int totalWidth;
        int ascent;
        int descent;
        while (true) {
            Font font = english ? englishFont(style, size) : uiFont(style, size);
            FontMetrics fm = g.getFontMetrics(font);
            totalWidth = fm.stringWidth(text) + gap * (text.length() - 1);
            ascent = fm.getAscent();
            descent = fm.getDescent();
            if ((totalWidth <= w && ascent + descent <= h) || size <= 7) {
                break;
            }
            size = Math.max(7, (int) Math.floor(size * 0.92));
        }

        int cursorX;
        if (align == SwingConstants.CENTER) {
            cursorX = x + (w - totalWidth) / 2;
        } else if (align == SwingConstants.RIGHT || align == SwingConstants.TRAILING) {
            cursorX = x + w - totalWidth;
        } else {
            cursorX = x;
        }
        int baseline = y + (h - (ascent + descent)) / 2 + ascent;
        g.setColor(color);
        g.setFont(english ? englishFont(style, size) : uiFont(style, size));
        for (int i = 0; i < text.length(); i++) {
            String one = text.substring(i, i + 1);
            g.drawString(one, cursorX, baseline);
            cursorX += g.getFontMetrics().stringWidth(one);
            if (i < text.length() - 1) {
                cursorX += gap;
            }
        }
    }

    /**
     * 背景二用的旧式描边大标题：奶油色字、深色描边、错位影子。
     * 字还是按统一字体来，只是不做剪报纸片。
     */
    public static void paintVintageTitle(Graphics2D g, String text, int x, int y,
                                         int w, int h, int fontSize, int gap,
                                         Color fill, Color outline, Color shadow,
                                         int outlineWidth, int shadowOffset) {
        if (text == null || text.isEmpty() || w <= 0 || h <= 0) {
            return;
        }
        int size = Math.max(10, fontSize);
        Font font;
        FontMetrics fm;
        int totalWidth;
        while (true) {
            font = uiFont(Font.BOLD, size);
            fm = g.getFontMetrics(font);
            totalWidth = titleTextWidth(fm, text, gap);
            if ((totalWidth <= w && fm.getAscent() + fm.getDescent() <= h) || size <= 10) {
                break;
            }
            size = Math.max(10, (int) Math.floor(size * 0.92));
        }

        int startX = x + (w - totalWidth) / 2;
        int baseline = y + (h - (fm.getAscent() + fm.getDescent())) / 2 + fm.getAscent();

        if (shadow != null) {
            drawTitleText(g, text, font, startX + shadowOffset, baseline + shadowOffset,
                    gap, shadow);
        }
        if (outline != null) {
            for (int dx = -outlineWidth; dx <= outlineWidth; dx++) {
                for (int dy = -outlineWidth; dy <= outlineWidth; dy++) {
                    if (dx != 0 || dy != 0) {
                        drawTitleText(g, text, font, startX + dx, baseline + dy, gap, outline);
                    }
                }
            }
        }
        drawTitleText(g, text, font, startX, baseline, gap, fill);
    }

    private static int titleTextWidth(FontMetrics fm, String text, int gap) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += fm.stringWidth(text.substring(i, i + 1));
        }
        return width + gap * (text.length() - 1);
    }

    private static void drawTitleText(Graphics2D g, String text, Font font,
                                      int x, int baseline, int gap, Color color) {
        g.setFont(font);
        g.setColor(color);
        int cursor = x;
        for (int i = 0; i < text.length(); i++) {
            String one = text.substring(i, i + 1);
            g.drawString(one, cursor, baseline);
            cursor += g.getFontMetrics().stringWidth(one) + gap;
        }
    }

    // ---------------- 剪报拼贴字 ----------------

    /** 一个字的剪报样式：字体、纸片颜色、字色、歪斜角度都在这里定下来。 */
    private static final class RansomGlyph {
        char ch;
        boolean space;
        String family;
        int fontStyle;
        float sizeFactor;
        Color bg;
        Color fg;
        double rotation;
        double dyFactor;
        double gapFactor;
        long shapeSeed;
    }

    /**
     * 把整段文字画成“从旧杂志上剪下来拼在一起”的样子。
     * x、y、w、h 是给它留出的区域，字会自动缩小塞进去，title 为 true 时歪得更厉害。
     */
    public static void ransomText(Graphics2D g, String text, int x, int y, int w, int h,
                                  int seed, boolean title) {
        ransomText(g, text, x, y, w, h, seed, title, 0);
    }

    /** 多一个闪白参数，按钮点击时纸片会亮一下。 */
    public static void ransomText(Graphics2D g, String text, int x, int y, int w, int h,
                                  int seed, boolean title, int flashAlpha) {
        if (text == null || text.trim().isEmpty() || w <= 0 || h <= 0) {
            return;
        }
        String trimmed = text.trim();
        RansomGlyph[] glyphs = makeRansomGlyphs(trimmed, seed, title);

        float base = Math.max(9f, h * (title ? 0.82f : 0.9f));
        float scale = 1f;
        int maxW = Math.max(8, w - 4);
        int maxH = Math.max(8, h - 4);
        int totalW = 0;
        int totalH = 0;
        for (int pass = 0; pass < 36; pass++) {
            int[] dims = ransomDims(g, glyphs, base * scale);
            totalW = dims[0];
            totalH = dims[1];
            if (totalW <= maxW && totalH <= maxH) {
                break;
            }
            scale *= 0.93f;
        }

        float basis = base * scale;
        float cursorX = x + (w - totalW) / 2f;
        float centerY = y + h / 2f;

        for (int i = 0; i < glyphs.length; i++) {
            RansomGlyph glyph = glyphs[i];
            if (glyph.space) {
                cursorX += Math.max(1, Math.round(basis * glyph.gapFactor));
                continue;
            }

            int fontSize = Math.max(7, Math.round(basis * glyph.sizeFactor));
            Font font = new Font(glyph.family, glyph.fontStyle, fontSize);
            FontMetrics fm = g.getFontMetrics(font);
            int pad = Math.max(2, Math.round(fontSize * 0.11f));
            int edge = Math.max(1, Math.round(fontSize * 0.055f));
            int textW = fm.stringWidth(String.valueOf(glyph.ch));
            int innerW = textW + pad * 2;
            int innerH = fm.getAscent() + fm.getDescent() + pad * 2;
            int outerW = innerW + edge * 2;
            int outerH = innerH + edge * 2;
            int gap = (int) Math.max(1, Math.round(basis * glyph.gapFactor));

            double cx = cursorX + outerW / 2.0;
            double cy = centerY + glyph.dyFactor * basis;

            Graphics2D gg = (Graphics2D) g.create();
            gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gg.translate(cx, cy);
            gg.rotate(Math.toRadians(glyph.rotation));

            // 纸片边缘故意弄得不齐，像手撕下来的
            Random shapeRandom = new Random(glyph.shapeSeed);
            Shape outer = tornRect(shapeRandom, outerW, outerH);
            Shape inner = tornRect(shapeRandom, innerW, innerH);

            // 先压一层错位的影子
            double shadow = Math.max(1.2, fontSize * (title ? 0.075 : 0.055));
            gg.translate(shadow, shadow);
            gg.setColor(alpha(INK, 115));
            gg.fill(outer);
            gg.translate(-shadow, -shadow);

            // 纸边 + 纸片底色
            gg.setColor(PAPER_TINT);
            gg.fill(outer);
            gg.setColor(alpha(INK, 150));
            gg.setStroke(new BasicStroke(Math.max(0.6f, fontSize * 0.025f)));
            gg.draw(outer);
            gg.setColor(glyph.bg);
            gg.fill(inner);

            // 把字印在纸片中间
            gg.setFont(font);
            gg.setColor(glyph.fg);
            FontMetrics drawMetrics = gg.getFontMetrics(font);
            String single = String.valueOf(glyph.ch);
            int textX = -drawMetrics.stringWidth(single) / 2;
            int textY = (drawMetrics.getAscent() - drawMetrics.getDescent()) / 2;
            gg.drawString(single, textX, textY);

            // 点击时在纸片上盖一层浅色，闪一下再退掉
            if (flashAlpha > 0) {
                gg.setColor(new Color(255, 250, 235, Math.min(255, flashAlpha)));
                gg.fill(outer);
            }
            gg.dispose();

            cursorX += outerW;
            if (i < glyphs.length - 1) {
                cursorX += gap;
            }
        }
    }

    private static RansomGlyph[] makeRansomGlyphs(String text, int seed, boolean title) {
        Random random = new Random(seed * 31L + text.hashCode());
        RansomGlyph[] glyphs = new RansomGlyph[text.length()];
        Color lastBg = null;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            RansomGlyph glyph = new RansomGlyph();
            glyph.ch = ch;
            glyphs[i] = glyph;

            if (Character.isWhitespace(ch)) {
                glyph.space = true;
                glyph.gapFactor = 0.28 + random.nextDouble() * 0.2;
                continue;
            }

            boolean chinese = ch >= 0x2E80;
            String[] fonts;
            if (chinese) {
                fonts = title ? RANSOM_CN_TITLE_FONTS : RANSOM_CN_BUTTON_FONTS;
            } else {
                fonts = RANSOM_EN_FONTS;
            }
            glyph.family = fonts[random.nextInt(fonts.length)];
            glyph.fontStyle = random.nextDouble() < 0.72 ? Font.BOLD : Font.PLAIN;
            glyph.sizeFactor = title
                    ? 0.84f + random.nextFloat() * 0.32f
                    : 0.92f + random.nextFloat() * 0.16f;
            glyph.rotation = (random.nextDouble() * 2 - 1) * (title ? 8 : 4);
            glyph.dyFactor = (random.nextDouble() * 2 - 1) * (title ? 0.075 : 0.03);
            glyph.gapFactor = 0.018 + random.nextDouble() * (title ? 0.055 : 0.04);

            Color bg = RANSOM_TILES[random.nextInt(RANSOM_TILES.length)];
            for (int tries = 0; lastBg != null && bg.equals(lastBg) && tries < 4; tries++) {
                bg = RANSOM_TILES[random.nextInt(RANSOM_TILES.length)];
            }
            glyph.bg = bg;
            glyph.fg = pickRansomInk(random, bg);
            glyph.shapeSeed = random.nextLong();
            lastBg = bg;
        }
        return glyphs;
    }

    private static int[] ransomDims(Graphics2D g, RansomGlyph[] glyphs, float basis) {
        int totalW = 0;
        int totalH = 0;
        for (int i = 0; i < glyphs.length; i++) {
            RansomGlyph glyph = glyphs[i];
            int gap = (int) Math.max(1, Math.round(basis * glyph.gapFactor));
            if (glyph.space) {
                totalW += gap;
                continue;
            }
            int fontSize = Math.max(7, Math.round(basis * glyph.sizeFactor));
            Font font = new Font(glyph.family, glyph.fontStyle, fontSize);
            FontMetrics fm = g.getFontMetrics(font);
            int pad = Math.max(2, Math.round(fontSize * 0.11f));
            int edge = Math.max(1, Math.round(fontSize * 0.055f));
            int outerW = fm.stringWidth(String.valueOf(glyph.ch)) + pad * 2 + edge * 2;
            int outerH = fm.getAscent() + fm.getDescent() + pad * 2 + edge * 2;
            totalW += outerW;
            totalH = Math.max(totalH, outerH + (int) Math.round(Math.abs(glyph.dyFactor) * basis));
            if (i < glyphs.length - 1) {
                totalW += gap;
            }
        }
        return new int[]{totalW, totalH};
    }

    /** 剪报纸片上的字：纸底浅就用深墨，纸底深就用浅色或一点点彩色。 */
    private static Color pickRansomInk(Random random, Color background) {
        int brightness = (background.getRed() * 299 + background.getGreen() * 587
                + background.getBlue() * 114) / 1000;
        if (brightness > 150) {
            Color[] colors = {INK, MAROON_DEEP, new Color(0x2E4668),
                    new Color(0x3E7F7A), new Color(0x8A4A2D)};
            return colors[random.nextInt(colors.length)];
        }
        Color[] colors = {PAPER, PAPER_TINT, new Color(0xF0D68E), new Color(0xF2C8CF)};
        return colors[random.nextInt(colors.length)];
    }

    /** 手撕纸片的轮廓：四条边和角都有点毛，不是标准的矩形。 */
    private static Shape tornRect(Random random, double w, double h) {
        double jitter = Math.max(1.0, Math.min(w, h) * 0.04);
        double left = -w / 2;
        double top = -h / 2;
        double right = w / 2;
        double bottom = h / 2;

        Path2D shape = new Path2D.Double();
        shape.moveTo(left + rough(random, jitter), top + rough(random, jitter * 0.5));
        shape.lineTo(left + w * 0.33 + rough(random, jitter), top + rough(random, jitter * 0.5));
        shape.lineTo(left + w * 0.66 + rough(random, jitter), top + rough(random, jitter * 0.5));
        shape.lineTo(right - Math.abs(rough(random, jitter)), top + rough(random, jitter * 0.5));
        shape.lineTo(right + rough(random, jitter * 0.4), top + h * 0.33 + rough(random, jitter));
        shape.lineTo(right + rough(random, jitter * 0.4), top + h * 0.66 + rough(random, jitter));
        shape.lineTo(right - Math.abs(rough(random, jitter * 0.5)),
                bottom - Math.abs(rough(random, jitter * 0.4)));
        shape.lineTo(left + w * 0.66 + rough(random, jitter), bottom - rough(random, jitter * 0.4));
        shape.lineTo(left + w * 0.33 + rough(random, jitter), bottom - rough(random, jitter * 0.4));
        shape.lineTo(left + Math.abs(rough(random, jitter * 0.5)), bottom - rough(random, jitter * 0.35));
        shape.lineTo(left - rough(random, jitter * 0.4), top + h * 0.66 + rough(random, jitter));
        shape.lineTo(left - rough(random, jitter * 0.4), top + h * 0.33 + rough(random, jitter));
        shape.closePath();
        return shape;
    }

    private static double rough(Random random, double range) {
        return (random.nextDouble() * 2 - 1) * range;
    }

    /**
     * 旧纸和旧漆的底纹：几团茶渍、一些纸纤维、零星的霉点和小颗粒。
     * 强度由外面给，卡片上淡一点，整张背景上重一点。
     */
    public static void agedTexture(Graphics2D g, int width, int height,
                                   int seed, int strength) {
        if (isMinimalMode() || width <= 0 || height <= 0) {
            return;
        }
        Random random = new Random(seed);
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 淡淡的茶渍，像纸放久了洇出来的印子
        int stains = Math.max(2, Math.min(8, width * height / 90000));
        for (int i = 0; i < stains; i++) {
            int radius = 45 + random.nextInt(Math.max(30, Math.min(width, height) / 2));
            int cx = random.nextInt(width + 1);
            int cy = random.nextInt(height + 1);
            int a = Math.max(3, strength / 2 + random.nextInt(strength / 2 + 1));
            Color tone;
            if (isCollageMode()) {
                tone = random.nextBoolean() ? J_KRAFT_DARK : J_BROWN;
            } else {
                tone = random.nextBoolean() ? RUST_DARK : WINE;
            }
            gg.setPaint(new RadialGradientPaint(
                    new Point2D.Float(cx, cy), radius,
                    new float[]{0f, 0.55f, 1f},
                    new Color[]{alpha(tone, a), alpha(tone, a / 2), alpha(tone, 0)}));
            gg.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }

        // 纸纤维
        int fibers = Math.max(30, Math.min(180, width * height / 1500));
        for (int i = 0; i < fibers; i++) {
            int x = random.nextInt(width + 1);
            int y = random.nextInt(height + 1);
            int length = 4 + random.nextInt(16);
            int dx = length;
            int dy = random.nextBoolean() ? random.nextInt(3) - 1 : 0;
            Color fiberTone = isCollageMode()
                    ? (random.nextBoolean() ? J_BROWN : J_KRAFT_DARK)
                    : (random.nextBoolean() ? RUST_DARK : WINE);
            gg.setColor(alpha(fiberTone, 5 + random.nextInt(Math.max(1, strength / 2))));
            gg.setStroke(new BasicStroke(1f));
            gg.drawLine(x, y, x + dx, y + dy);
        }

        // 零星的褐色小点
        int spots = Math.max(15, Math.min(110, width * height / 4000));
        for (int i = 0; i < spots; i++) {
            int x = random.nextInt(width + 1);
            int y = random.nextInt(height + 1);
            int radius = 1 + random.nextInt(2);
            gg.setColor(alpha(isCollageMode() ? J_BROWN : RUST_DARK,
                    6 + random.nextInt(Math.max(1, strength))));
            gg.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        }

        gg.dispose();
    }

    /** 四角轻轻压暗一点，让画面像一张边缘发黄的旧纸。 */
    public static void agedVignette(Graphics2D g, int width, int height, int strength) {
        if (isMinimalMode() || width <= 0 || height <= 0) {
            return;
        }
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(width / 2f, height * 0.46f),
                Math.max(width, height) * 0.72f,
                new float[]{0.5f, 1f},
                new Color[]{new Color(64, 32, 24, 0),
                        new Color(64, 32, 24, strength)}));
        g.fillRect(0, 0, width, height);
    }

    /** 深色油墨块上露出一点纸底色，像木刻印得不匀的地方。 */
    public static void inkWear(Graphics2D g, int width, int height,
                               int seed, int dots, int maxAlpha) {
        if (isMinimalMode() || width <= 0 || height <= 0) {
            return;
        }
        Random random = new Random(seed);
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < dots; i++) {
            int x = random.nextInt(width + 1);
            int y = random.nextInt(height + 1);
            int radius = 1 + random.nextInt(2);
            gg.setColor(alpha(PAPER_TINT, 5 + random.nextInt(Math.max(1, maxAlpha))));
            gg.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        }
        gg.dispose();
    }

    /**
     * 角落的网点阴影：点沿着对角线越往中间越小，模仿老海报的网点印刷。
     * sx、sy 传 1 或 -1，用来翻转方向。
     */
    public static void stippleCorner(Graphics2D g, int cornerX, int cornerY,
                                     int sx, int sy, int size, int spacing,
                                     int maxRadius, Color color) {
        if (isMinimalMode()) {
            return;
        }
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.translate(cornerX, cornerY);
        gg.scale(sx, sy);
        gg.setColor(color);
        for (int row = 0; row * spacing < size; row++) {
            for (int col = 0; col * spacing < size; col++) {
                double distance = Math.hypot(col * spacing, row * spacing);
                double fade = 1 - distance / size;
                if (fade <= 0.08) {
                    continue;
                }
                int r = Math.max(1, (int) Math.round(maxRadius * fade));
                int x = col * spacing;
                int y = row * spacing;
                gg.fillOval(x - r, y - r, r * 2, r * 2);
            }
        }
        gg.dispose();
    }

    /** 放射状的木刻光线，从海报标题后面往四周散开。 */
    public static void paintSunburst(Graphics2D g, int cx, int cy, int radius,
                                     int rays, Color color, int alpha) {
        if (isMinimalMode()) {
            return;
        }
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.setColor(alpha(color, alpha));
        for (int i = 0; i < rays; i += 2) {
            double a1 = i * Math.PI * 2 / rays;
            double a2 = (i + 1) * Math.PI * 2 / rays;
            Path2D ray = new Path2D.Double();
            ray.moveTo(cx, cy);
            ray.lineTo(cx + Math.cos(a1) * radius, cy + Math.sin(a1) * radius);
            ray.lineTo(cx + Math.cos(a2) * radius, cy + Math.sin(a2) * radius);
            ray.closePath();
            gg.fill(ray);
        }
        gg.dispose();
    }

    // ---------------- 镶边和花纹 ----------------

    /**
     * 背景一：一本旧手帐。亚麻布做底，空白处贴着旧信纸、旧报纸、
     * 干花枝和牛皮纸吊牌，搭配压干的花和叶子。
     */
    public static void paintJournalBackdrop(Graphics2D g, int width, int height,
                                            int seed, boolean board) {
        paintLinenBase(g, width, height, seed);

        if (board) {
            paintScrapbookBoard(g, width, height);
        } else {
            paintScrapbookWindow(g, width, height);
        }

        // 最后压一层旧纸颗粒和暗角，让贴上去的纸片和花草融在一起
        agedTexture(g, width, height, seed, board ? 16 : 18);
        agedVignette(g, width, height, board ? 22 : 26);
    }

    /** 亚麻/粗布底：暖棕色布纹，带横向和纵向的粗线头。 */
    private static void paintLinenBase(Graphics2D g, int width, int height, int seed) {
        g.setPaint(new GradientPaint(0, 0, new Color(0xDFCDB4), width, height,
                new Color(0xC7B08F)));
        g.fillRect(0, 0, width, height);

        // 横向的浅色布纹和纵向的深色布纹
        g.setStroke(new BasicStroke(0.9f));
        for (int y = 0; y < height; y += 4) {
            g.setColor(alpha(new Color(0xFFF6E7), 15));
            g.drawLine(0, y, width, y);
        }
        for (int x = 0; x < width; x += 4) {
            g.setColor(alpha(new Color(0x6A5641), 12));
            g.drawLine(x, 0, x, height);
        }

        // 随机的小线头，让布面不要那么平
        Random random = new Random(seed);
        int slubs = Math.max(180, width * height / 900);
        for (int i = 0; i < slubs; i++) {
            int x = random.nextInt(width + 1);
            int y = random.nextInt(height + 1);
            int len = 3 + random.nextInt(13);
            boolean horizontal = random.nextBoolean();
            Color tone = random.nextBoolean() ? new Color(0x7A634A) : new Color(0xF2E6D2);
            g.setColor(alpha(tone, 9 + random.nextInt(20)));
            g.setStroke(new BasicStroke(1f + random.nextFloat() * 0.7f));
            if (horizontal) {
                g.drawLine(x, y, Math.min(width, x + len), y);
            } else {
                g.drawLine(x, y, x, Math.min(height, y + len));
            }
        }

        // 布面上的小杂质和暗点
        for (int i = 0; i < slubs / 5; i++) {
            int x = random.nextInt(width + 1);
            int y = random.nextInt(height + 1);
            g.setColor(alpha(new Color(0x6A5641), 20 + random.nextInt(30)));
            g.fillOval(x, y, 1 + random.nextInt(2), 1 + random.nextInt(2));
        }
    }

    /** 登录页背景：撕下来的手写纸、旧报纸、压干的花枝和叶子。 */
    private static void paintScrapbookWindow(Graphics2D g, int width, int height) {
        // 左上是一张写满字的旧信纸
        paintPaperScrap(g, 112, 86, 250, 190, -7, 811, 1);

        // 右上是一块剪下来的旧报纸
        paintPaperScrap(g, width - 112, 78, 235, 175, 5, 812, 2);

        // 左边压在纸上的干花和叶子
        paintBotanicalSprig(g, 18, 148, 122, -66, J_OLIVE, 5, false);
        paintPressedFlower(g, 60, 62, 16, J_PAPER_LIGHT, J_GOLD, 6, -20);
        paintPressedFlower(g, 94, 111, 10, lighten(J_ROSE, 0.3), J_GOLD, 5, 15);

        // 右边报纸旁的干枝
        paintBotanicalSprig(g, width - 16, 156, 112, -116, J_OLIVE_DARK, 5, true);
        paintPressedFlower(g, width - 70, 148, 11, J_PAPER_LIGHT, J_GOLD, 5, 10);
    }

    /** 棋盘四周：手写旧纸、报纸、花枝、干花和牛皮纸小吊牌。 */
    private static void paintScrapbookBoard(Graphics2D g, int width, int height) {
        // 卡片后面露出来的两张纸
        paintPaperScrap(g, -14, 214, 180, 250, -5, 821, 1);
        paintPaperScrap(g, width + 12, 168, 185, 250, 6, 822, 2);

        // 左边的枝叶和一朵白花
        paintBotanicalSprig(g, 20, 426, 146, -93, J_OLIVE, 6, false);
        paintPressedFlower(g, 24, 282, 13, J_PAPER_LIGHT, J_GOLD, 6, 10);

        // 右边的花枝、干花和牛皮纸吊牌
        paintBotanicalSprig(g, width - 20, 408, 140, -87, J_OLIVE, 5, true);
        paintPressedFlower(g, width - 24, 312, 12, J_PAPER_LIGHT, J_GOLD, 5, -15);
        paintKraftTag(g, width - 27, 436, 38, 62, 7, 823);
    }

    /**
     * 贴在手帐背景上的一张纸。kind：0 空白旧纸，1 手写信纸，2 旧报纸。
     */
    private static void paintPaperScrap(Graphics2D g, int cx, int cy, int w, int h,
                                        double angle, int seed, int kind) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        gg.translate(cx, cy);
        gg.rotate(Math.toRadians(angle));

        Random shapeRandom = new Random(seed);
        double jitter = Math.max(2.4, Math.min(w, h) * 0.035);
        Path2D shape = tornPageShape(shapeRandom, w, h, jitter);

        gg.setColor(alpha(J_BROWN_DARK, 55));
        gg.translate(4, 5);
        gg.fill(shape);
        gg.translate(-4, -5);

        gg.setColor(kind == 2 ? J_NEWSPRINT : J_PAPER_LIGHT);
        gg.fill(shape);

        Shape oldClip = gg.getClip();
        gg.clip(shape);
        paintScrapGrain(gg, w, h, new Random(seed + 17));
        if (kind == 1) {
            paintHandwrittenContent(gg, w, h, new Random(seed + 31));
        } else if (kind == 2) {
            paintNewsprintContent(gg, w, h, new Random(seed + 37));
        }
        gg.setClip(oldClip);

        gg.setColor(alpha(J_BROWN, 85));
        gg.setStroke(new BasicStroke(0.9f));
        gg.draw(shape);
        gg.dispose();
    }

    /** 一块撕纸的轮廓，四条边都带点毛边。 */
    private static Path2D tornPageShape(Random random, double w, double h, double jitter) {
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

    /** 旧纸上随便撒几根纤维和压痕。 */
    private static void paintScrapGrain(Graphics2D g, double w, double h, Random random) {
        g.setColor(alpha(J_BROWN_DARK, 17));
        for (int i = 0; i < 26; i++) {
            int x = (int) (-w / 2 + random.nextDouble() * w);
            int y = (int) (-h / 2 + random.nextDouble() * h);
            g.drawLine(x, y, x + 3 + random.nextInt(8), y);
        }
        g.setColor(alpha(J_KRAFT_DARK, 22));
        for (int i = 0; i < 18; i++) {
            int x = (int) (-w / 2 + random.nextDouble() * w);
            int y = (int) (-h / 2 + random.nextDouble() * h);
            g.fillOval(x, y, 1 + random.nextInt(2), 1 + random.nextInt(2));
        }
        g.setColor(alpha(Color.WHITE, 38));
        g.setStroke(new BasicStroke(1f));
        g.drawLine((int) (-w / 2 + 6), (int) (-h / 4),
                (int) (w / 2 - 10), (int) (-h / 4 + 2));
    }

    /** 旧信纸上的连笔字：用 Windows 自带的英文手写体写几行日记，低一点透明度当背景。 */
    private static void paintHandwrittenContent(Graphics2D g, double w, double h, Random random) {
        String[] lines = {
                "the afternoon is quiet,",
                "a cup of tea grows cold,",
                "old pages and pressed flowers,",
                "and one slow game of chess."
        };
        int available = (int) (w - 38);
        int fontSize = 14;
        Font font = new Font("Segoe Script", Font.PLAIN, fontSize);
        while (fontSize > 8) {
            FontMetrics fm = g.getFontMetrics(font);
            int maxWidth = 0;
            for (String line : lines) {
                maxWidth = Math.max(maxWidth, fm.stringWidth(line));
            }
            if (maxWidth <= available) {
                break;
            }
            fontSize--;
            font = new Font("Segoe Script", Font.PLAIN, fontSize);
        }

        g.setFont(font);
        g.setColor(alpha(J_BROWN_DARK, 168));
        FontMetrics metrics = g.getFontMetrics();
        double lineGap = Math.min(metrics.getHeight() * 1.25, (h - 50) / lines.length);
        double startY = -h / 2 + 32;

        for (int i = 0; i < lines.length; i++) {
            double y = startY + i * lineGap;
            double x = -w / 2 + 19 + (i == 1 || i == 3 ? random.nextDouble() * 8 : 0);
            g.drawString(lines[i], (float) x, (float) y);
        }

        // 右下角的一点手写签名
        Path2D sign = new Path2D.Double();
        sign.moveTo(w / 2 - 64, h / 2 - 15);
        sign.curveTo(w / 2 - 49, h / 2 - 23, w / 2 - 36, h / 2 - 10,
                w / 2 - 18, h / 2 - 18);
        g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(sign);
    }

    /** 旧报纸上的分栏小字、粗标题和一块网点照片，只是装饰。 */
    private static void paintNewsprintContent(Graphics2D g, double w, double h, Random random) {
        int margin = 11;
        int top = (int) (-h / 2 + 12);
        int bottom = (int) (h / 2 - 10);
        int columns = w > 190 ? 3 : 2;
        double columnGap = 6;
        double columnW = (w - margin * 2 - columnGap * (columns - 1)) / columns;

        g.setColor(alpha(J_BROWN_DARK, 175));
        g.fillRect(-(int) w / 2 + margin, top, (int) (w * 0.56), 4);
        g.fillRect(-(int) w / 2 + margin, top + 7, (int) (w * 0.38), 2);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(-(int) w / 2 + margin, top + 12,
                (int) w / 2 - margin, top + 12);

        int photoCol = columns > 2 ? 1 : 0;
        int photoBottom = top + 18;
        for (int col = 0; col < columns; col++) {
            int cx = (int) (-w / 2 + margin + col * (columnW + columnGap));
            int photoTop = top + 18;
            int photoH = (int) (columnW * 0.55);
            int startY = top + 18;
            if (col == photoCol) {
                // 报纸里的老照片：灰褐色网点块
                g.setColor(new Color(0xC5B9A5));
                g.fillRect(cx, photoTop, (int) columnW, photoH);
                g.setColor(alpha(J_BROWN_DARK, 90));
                for (int py = photoTop + 2; py < photoTop + photoH; py += 3) {
                    for (int px = cx + 2; px < cx + columnW; px += 3) {
                        g.fillOval(px, py, 1, 1);
                    }
                }
                g.setColor(alpha(J_BROWN_DARK, 120));
                g.drawRect(cx, photoTop, (int) columnW, photoH);
                startY = photoTop + photoH + 6;
                photoBottom = startY;
            }
            int y = startY;
            while (y < bottom) {
                int len = (int) (columnW * (0.5 + random.nextDouble() * 0.5));
                g.setColor(alpha(J_BROWN_DARK, 65 + random.nextInt(80)));
                g.fillRect(cx, y, len, 1);
                y += 4 + random.nextInt(2);
            }
            if (col > 0) {
                g.setColor(alpha(J_BROWN_DARK, 65));
                g.drawLine(cx - 3, top + 14, cx - 3, bottom);
            }
        }
        if (photoBottom > top + 20) {
            g.setColor(alpha(J_BROWN_DARK, 55));
            g.drawLine((int) (-w / 2 + margin + photoCol * (columnW + columnGap)),
                    photoBottom - 3,
                    (int) (-w / 2 + margin + photoCol * (columnW + columnGap) + columnW),
                    photoBottom - 3);
        }
    }

    /** 压干的白花：一圈椭圆花瓣和一个花心。 */
    private static void paintPressedFlower(Graphics2D g, int cx, int cy, int radius,
                                           Color petalColor, Color centerColor,
                                           int petals, double startAngle) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.translate(cx, cy);
        gg.rotate(Math.toRadians(startAngle));

        double r = radius;
        Path2D petal = new Path2D.Double();
        petal.moveTo(0, 0);
        petal.curveTo(r * 0.18, -r * 0.48, r * 0.72, -r * 0.62, r, 0);
        petal.curveTo(r * 0.72, r * 0.62, r * 0.18, r * 0.48, 0, 0);
        petal.closePath();

        for (int i = 0; i < petals; i++) {
            gg.setColor(petalColor);
            gg.fill(petal);
            gg.setColor(alpha(J_BROWN, 85));
            gg.setStroke(new BasicStroke(0.8f));
            gg.draw(petal);
            gg.setColor(alpha(J_GOLD, 95));
            gg.drawLine((int) (r * 0.25), 0, (int) (r * 0.85), 0);
            gg.rotate(Math.PI * 2 / petals);
        }

        gg.setColor(centerColor);
        double cr = r * 0.23;
        gg.fillOval((int) -cr, (int) -cr, (int) (cr * 2), (int) (cr * 2));
        gg.setColor(alpha(J_BROWN_DARK, 150));
        gg.fillOval((int) (-cr * 0.4), (int) (-cr * 0.4),
                (int) (cr * 0.8), (int) (cr * 0.8));
        gg.dispose();
    }

    /** 一根干花枝：弯茎上长几对叶子，枝头有时带一串小花苞。 */
    private static void paintBotanicalSprig(Graphics2D g, double x, double y, double length,
                                            double angle, Color leafColor,
                                            int pairs, boolean budTip) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.translate(x, y);
        gg.rotate(Math.toRadians(angle));

        double tipX = length;
        double tipY = -length * 0.06;
        double ctrlX = length * 0.48;
        double ctrlY = -length * 0.18;
        Path2D stem = new Path2D.Double();
        stem.moveTo(0, 0);
        stem.quadTo(ctrlX, ctrlY, tipX, tipY);
        gg.setColor(J_BROWN);
        gg.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        gg.draw(stem);

        for (int i = 0; i < pairs; i++) {
            double t = (i + 1) / (double) (pairs + 1);
            double qx = 2 * (1 - t) * t * ctrlX + t * t * tipX;
            double qy = 2 * (1 - t) * t * ctrlY + t * t * tipY;
            double leafLength = length * (0.26 - t * 0.08);
            double leafWidth = leafLength * 0.35;
            int side = (i % 2 == 0) ? -1 : 1;
            paintLeaf(gg, qx, qy, leafLength, leafWidth, side * 38 + (t - 0.5) * 18,
                    leafColor, alpha(J_BROWN, 110));
        }

        if (budTip) {
            double budR = Math.max(2.5, length * 0.028);
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI * 2 / 6;
                int bx = (int) (tipX + Math.cos(a) * budR * 2.6);
                int by = (int) (tipY + Math.sin(a) * budR * 2.6);
                gg.setColor(i % 2 == 0 ? J_GOLD : J_KRAFT_LIGHT);
                gg.fillOval(bx - (int) budR, by - (int) budR,
                        (int) (budR * 2), (int) (budR * 2));
                gg.setColor(alpha(J_BROWN, 100));
                gg.drawOval(bx - (int) budR, by - (int) budR,
                        (int) (budR * 2), (int) (budR * 2));
            }
        }
        gg.dispose();
    }

    /** 一片压干的小叶子。 */
    private static void paintLeaf(Graphics2D g, double x, double y, double length,
                                  double width, double angle, Color fill, Color outline) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.translate(x, y);
        gg.rotate(Math.toRadians(angle));

        Path2D leaf = new Path2D.Double();
        leaf.moveTo(0, 0);
        leaf.curveTo(length * 0.2, -width, length * 0.76, -width * 0.7, length, 0);
        leaf.curveTo(length * 0.76, width * 0.7, length * 0.2, width, 0, 0);
        leaf.closePath();
        gg.setColor(fill);
        gg.fill(leaf);
        gg.setColor(outline);
        gg.setStroke(new BasicStroke(0.8f));
        gg.draw(leaf);
        gg.setColor(alpha(outline, 140));
        gg.drawLine(0, 0, (int) (length * 0.92), 0);
        gg.dispose();
    }

    /** 牛皮纸小吊牌，顶上有圆孔和一根细麻绳。 */
    private static void paintKraftTag(Graphics2D g, int cx, int cy, int w, int h,
                                      double angle, int seed) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.translate(cx, cy);
        gg.rotate(Math.toRadians(angle));

        Path2D tag = new Path2D.Double();
        tag.moveTo(-w / 2 + 8, -h / 2);
        tag.lineTo(w / 2 - 8, -h / 2);
        tag.lineTo(w / 2, -h / 2 + 8);
        tag.lineTo(w / 2, h / 2 - 5);
        tag.lineTo(-w / 2 + 4, h / 2 - 5);
        tag.lineTo(-w / 2, h / 2 - 9);
        tag.closePath();

        gg.setColor(alpha(J_BROWN_DARK, 50));
        gg.translate(2, 3);
        gg.fill(tag);
        gg.translate(-2, -3);
        gg.setColor(J_KRAFT);
        gg.fill(tag);
        gg.setColor(alpha(J_BROWN, 120));
        gg.setStroke(new BasicStroke(0.9f));
        gg.draw(tag);

        // 小圆孔和垂下来的麻绳
        gg.setColor(J_BROWN_DARK);
        gg.fillOval(-4, -h / 2 + 8, 8, 8);
        gg.setColor(J_PAPER_LIGHT);
        gg.fillOval(-2, -h / 2 + 10, 4, 4);
        Path2D string = new Path2D.Double();
        string.moveTo(0, -h / 2 + 6);
        string.curveTo(w * 0.5, -h / 2 - 10, w * 0.8, -h / 2 + 8, w * 0.65, -h / 2 + 25);
        gg.setColor(alpha(J_BROWN, 180));
        gg.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        gg.draw(string);

        // 盖一个小星星章
        Random random = new Random(seed);
        gg.setColor(alpha(J_BROWN, 150));
        int sx = -2 - random.nextInt(2);
        int sy = (int) (h * 0.12);
        gg.drawLine(sx - 6, sy, sx + 6, sy);
        gg.drawLine(sx, sy - 6, sx, sy + 6);
        gg.drawLine(sx - 4, sy - 4, sx + 4, sy + 4);
        gg.drawLine(sx - 4, sy + 4, sx + 4, sy - 4);
        gg.dispose();
    }

    /** 浅色面板用的边：背景一是一圈缝线，背景二是栗红双线。 */
    public static void paintFineFrame(Graphics2D g, int x, int y, int w, int h, int arc) {
        if (isMinimalMode()) {
            paintMinimalFrame(g, x, y, w, h, arc, false);
            return;
        }
        if (isCollageMode()) {
            paintStitchedFrame(g, x, y, w, h, arc, false);
            return;
        }
        paintFrame(g, x, y, w, h, arc, alpha(MAROON_DEEP, 235),
                alpha(MAROON, 220), 1.8f, 1.0f);
    }

    /** 深色横幅上的边：背景一改成浅色缝线，背景二还是纸色双线。 */
    public static void paintLightFrame(Graphics2D g, int x, int y, int w, int h, int arc) {
        if (isMinimalMode()) {
            paintMinimalFrame(g, x, y, w, h, arc, true);
            return;
        }
        if (isCollageMode()) {
            paintStitchedFrame(g, x, y, w, h, arc, true);
            return;
        }
        paintFrame(g, x, y, w, h, arc, alpha(PAPER_TINT, 240),
                alpha(MAROON_LIGHT, 230), 1.8f, 1.0f);
    }

    /** 背景一的缝线框：外面一根旧棕线，里面一圈虚线针脚。 */
    private static void paintStitchedFrame(Graphics2D g, int x, int y, int w, int h,
                                           int arc, boolean light) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color edge = light ? alpha(J_PAPER, 190) : alpha(J_BROWN, 185);
        Color thread = light ? alpha(J_KRAFT_LIGHT, 235) : alpha(J_KRAFT_DARK, 235);

        gg.setColor(edge);
        gg.setStroke(new BasicStroke(1.1f));
        gg.drawRoundRect(x + 1, y + 1, w - 2, h - 2, arc, arc);

        gg.setColor(thread);
        gg.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0f, new float[]{5f, 4f}, 0f));
        gg.drawRoundRect(x + 5, y + 5, w - 10, h - 10,
                Math.max(arc - 4, 4), Math.max(arc - 4, 4));

        gg.dispose();
    }

    private static void paintFrame(Graphics2D g, int x, int y, int w, int h, int arc,
                                   Color outer, Color inner, float outerWidth, float innerWidth) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        gg.setColor(outer);
        gg.setStroke(new BasicStroke(outerWidth));
        gg.drawRoundRect(x + 1, y + 1, w - 2, h - 2, arc, arc);

        gg.setColor(inner);
        gg.setStroke(new BasicStroke(innerWidth));
        int inset = 5;
        gg.drawRoundRect(x + inset, y + inset, w - inset * 2, h - inset * 2,
                Math.max(arc - inset, 4), Math.max(arc - inset, 4));

        gg.dispose();
    }

    /** 浅底上的小边框：背景一用棕色针脚，背景二仍是栗红双线。 */
    public static void paintFineEdge(Graphics2D g, int x, int y, int w, int h, int arc) {
        if (isMinimalMode()) {
            paintMinimalFrame(g, x, y, w, h, arc, false);
            return;
        }
        if (isCollageMode()) {
            paintStitchedEdge(g, x, y, w, h, arc, false);
            return;
        }
        paintEdge(g, x, y, w, h, arc, alpha(MAROON_DEEP, 225),
                alpha(MAROON, 225), 1.5f, 0.9f);
    }

    /** 深底上的小边框：背景一用浅色针脚，背景二仍是浅色双线。 */
    public static void paintLightEdge(Graphics2D g, int x, int y, int w, int h, int arc) {
        if (isMinimalMode()) {
            paintMinimalFrame(g, x, y, w, h, arc, true);
            return;
        }
        if (isCollageMode()) {
            paintStitchedEdge(g, x, y, w, h, arc, true);
            return;
        }
        paintEdge(g, x, y, w, h, arc, alpha(PAPER_TINT, 240),
                alpha(MAROON_LIGHT, 235), 1.5f, 0.9f);
    }

    private static void paintMinimalFrame(Graphics2D g, int x, int y, int w, int h,
                                          int arc, boolean light) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.setColor(light ? alpha(MIN_LINE, 235) : alpha(MIN_LINE, 255));
        gg.setStroke(new BasicStroke(1f));
        gg.drawRoundRect(x + 1, y + 1, w - 2, h - 2, arc, arc);
        gg.dispose();
    }

    private static void paintStitchedEdge(Graphics2D g, int x, int y, int w, int h,
                                          int arc, boolean light) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.setColor(light ? alpha(J_PAPER, 220) : alpha(J_BROWN, 200));
        gg.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                0f, new float[]{4f, 3f}, 0f));
        gg.drawRoundRect(x + 2, y + 2, w - 4, h - 4, arc, arc);
        gg.dispose();
    }

    private static void paintEdge(Graphics2D g, int x, int y, int w, int h, int arc,
                                  Color outer, Color inner, float outerWidth, float innerWidth) {
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        gg.setColor(outer);
        gg.setStroke(new BasicStroke(outerWidth));
        gg.drawRoundRect(x + 1, y + 1, w - 2, h - 2, arc, arc);

        gg.setColor(inner);
        gg.setStroke(new BasicStroke(innerWidth));
        gg.drawRoundRect(x + 3, y + 3, w - 6, h - 6,
                Math.max(arc - 2, 4), Math.max(arc - 2, 4));

        gg.dispose();
    }

    /** 大厅里的小型当前皮肤预览：迷你棋盘 + 两枚棋子，跟随当前皮肤取色。 */
    public static void paintMiniPreview(Graphics2D g, int width, int height) {
        if (width <= 20 || height <= 20) {
            return;
        }
        Graphics2D gg = (Graphics2D) g.create();
        gg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        gg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Color bg = isMinimalMode() ? MIN_BG : (isCollageMode() ? J_CREAM : PAPER);
        Color board = isMinimalMode() ? MIN_CARD : (isCollageMode() ? J_PAPER_LIGHT : CREAM);
        Color line = isMinimalMode() ? MIN_LINE : (isCollageMode() ? J_BROWN : MAROON_DEEP);

        gg.setColor(alpha(bg, 235));
        gg.fillRoundRect(0, 0, width, height, 10, 10);
        gg.setColor(line);
        gg.setStroke(new BasicStroke(1f));
        gg.drawRoundRect(0, 0, width - 1, height - 1, 10, 10);

        int bx = 10;
        int by = 10;
        int bw = width - 20;
        int bh = height - 20;
        gg.setColor(board);
        gg.fillRoundRect(bx, by, bw, bh, 6, 6);
        gg.setColor(line);
        gg.drawRoundRect(bx, by, bw, bh, 6, 6);

        for (int i = 1; i < 4; i++) {
            int x = bx + bw * i / 4;
            gg.drawLine(x, by + 3, x, by + bh - 3);
        }
        for (int i = 1; i < 3; i++) {
            int y = by + bh * i / 3;
            gg.drawLine(bx + 3, y, bx + bw - 3, y);
        }

        int r = Math.max(8, Math.min(bw, bh) / 7);
        paintMiniPiece(gg, bx + bw / 4, by + bh / 3, r, true, "帅");
        paintMiniPiece(gg, bx + bw * 3 / 4, by + bh * 2 / 3, r, false, "将");
        gg.dispose();
    }

    private static void paintMiniPiece(Graphics2D g, int cx, int cy, int r,
                                       boolean red, String glyph) {
        Color face = isMinimalMode() ? MIN_CARD
                : (isCollageMode() ? (red ? J_PAPER_LIGHT : J_KRAFT_LIGHT) : PAPER);
        Color ink = isMinimalMode() ? (red ? MAROON_DEEP : MIN_INK)
                : (isCollageMode() ? (red ? J_ROSE_DARK : J_BROWN_DARK)
                : (red ? MAROON_DEEP : INK));
        g.setColor(face);
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setColor(ink);
        g.setStroke(new BasicStroke(1.1f));
        g.drawOval(cx - r, cy - r, r * 2, r * 2);
        paintUiText(g, glyph, cx - r, cy - r, r * 2, r * 2,
                Math.max(7, r), Font.BOLD, 0, ink, SwingConstants.CENTER);
    }

    /** 窗口的底色：旧纸、木刻光线、网点阴影和双线边。 */
    public static void paintBackdrop(Graphics2D g, int width, int height) {
        if (isMinimalMode()) {
            g.setColor(MIN_BG);
            g.fillRect(0, 0, width, height);
            g.setColor(MIN_LINE);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(5, 5, width - 10, height - 10, 8, 8);
            return;
        }
        if (isCollageMode()) {
            // 背景一：亚麻布、旧信纸、旧报纸和干花
            paintJournalBackdrop(g, width, height, 23, false);
            paintFineFrame(g, 5, 5, width - 10, height - 10, 10);
            return;
        }

        // 背景二：之前的奶油旧纸 + 栗红放射线
        g.setPaint(new GradientPaint(0, 0, PAPER_BASE, width, height,
                new Color(0xE3CEB2)));
        g.fillRect(0, 0, width, height);

        // 中间亮一点
        g.setPaint(new RadialGradientPaint(
                new Point2D.Float(width / 2f, height * 0.42f),
                Math.max(width, height) * 0.78f,
                new float[]{0f, 0.6f, 1f},
                new Color[]{new Color(255, 246, 226, 110),
                        new Color(255, 246, 226, 35), new Color(255, 246, 226, 0)}));
        g.fillRect(0, 0, width, height);

        // 从中间往四周散开的木刻光线
        paintSunburst(g, width / 2, (int) (height * 0.42),
                (int) (Math.max(width, height) * 0.82), 40, MAROON, 20);

        // 四角的网点阴影，越往中间越稀
        Color dots = alpha(INK, 40);
        stippleCorner(g, 10, 10, 1, 1, 190, 7, 3, dots);
        stippleCorner(g, width - 10, 10, -1, 1, 190, 7, 3, dots);
        stippleCorner(g, 10, height - 10, 1, -1, 190, 7, 3, dots);
        stippleCorner(g, width - 10, height - 10, -1, -1, 190, 7, 3, dots);

        agedTexture(g, width, height, 23, 36);
        agedVignette(g, width, height, 54);

        // 外圈两道墨线
        paintFineFrame(g, 5, 5, width - 10, height - 10, 10);
    }

    // ---------------- 自定义按钮 ----------------

    /**
     * 没有外框的按钮：只把字剪成一张张纸片贴在界面上。
     * 鼠标移上去会稍微放大，点下去纸片闪一下；选中的模式按钮底下多一道手划线。
     */
    public static class PosterButton extends JButton {
        private static final long serialVersionUID = 1L;
        private static final float HOVER_SCALE = 1.06f;

        private Color fill;
        private boolean active;
        private boolean hovered;
        private float scale = 1f;
        private float flash = 0f;
        private Timer animTimer;

        public PosterButton(String text, Color fill, int width, int height) {
            super(text);
            this.fill = fill;
            setFont(uiFont(Font.BOLD, 14));
            setPreferredSize(new Dimension(width, height));
            setMinimumSize(new Dimension(width, height));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder());
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setRolloverEnabled(true);
            setForeground(textOn(fill));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    startAnim();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    startAnim();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        flash = 1f;
                        startAnim();
                    }
                }
            });
        }

        /** fill 只在选中时给下划线用，不再画按钮底色。 */
        public void setFill(Color fill) {
            this.fill = fill;
            setForeground(textOn(fill));
            repaint();
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        /** 鼠标移上来慢慢放大一点，点下去纸片闪一下再恢复。 */
        private void startAnim() {
            if (animTimer == null) {
                animTimer = new Timer(16, e -> {
                    float target = (hovered && isEnabled()) ? HOVER_SCALE : 1f;
                    scale += (target - scale) * 0.28f;
                    if (Math.abs(target - scale) < 0.0015f) {
                        scale = target;
                    }
                    if (flash > 0f) {
                        flash = Math.max(0f, flash - 0.15f);
                    }
                    repaint();
                    if (scale == target && flash <= 0f) {
                        ((Timer) e.getSource()).stop();
                    }
                });
            }
            if (!animTimer.isRunning()) {
                animTimer.start();
            }
        }

        @Override
        public void removeNotify() {
            if (animTimer != null) {
                animTimer.stop();
            }
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean pressed = getModel().isPressed() && getModel().isArmed();

            java.awt.Composite oldComposite = g.getComposite();
            if (!isEnabled()) {
                g.setComposite(java.awt.AlphaComposite.getInstance(
                        java.awt.AlphaComposite.SRC_OVER, 0.45f));
            }

            Graphics2D content = (Graphics2D) g.create();
            content.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            content.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            content.translate(w / 2.0, h / 2.0);
            content.scale(scale, scale);
            content.translate(-w / 2.0, -h / 2.0);
            if (pressed) {
                content.translate(0, 1);
            }

            if (isMinimalMode()) {
                // 基础极简：平面圆角按钮 + 细边，不做剪报或阴影
                int bx = 4;
                int by = 2;
                int bw = w - 8;
                int bh = h - 4;
                Color body = isEnabled() ? fill : new Color(0xE3E1DD);
                content.setColor(body);
                content.fillRoundRect(bx, by, bw, bh, 8, 8);
                content.setColor(MIN_LINE);
                content.setStroke(new BasicStroke(1f));
                content.drawRoundRect(bx, by, bw, bh, 8, 8);
                if (active) {
                    content.setColor(MIN_ACCENT);
                    content.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    content.drawLine(bx + 8, h - 5, bx + bw - 8, h - 5);
                }
                paintUiText(content, getText(), bx + 4, by + 2, bw - 8, bh - 4,
                        getFont().getSize(), getFont().getStyle(), 0,
                        isEnabled() ? textOn(body) : new Color(120, 116, 110),
                        SwingConstants.CENTER);
                if (flash > 0f) {
                    content.setColor(alpha(MIN_CARD, Math.min(255, Math.round(flash * 150f))));
                    content.fillRoundRect(bx, by, bw, bh, 8, 8);
                }
            } else if (isCollageMode()) {
                // 背景一：只画剪报字，不要外面的按钮方框；点下去让纸片亮一下
                ransomText(content, getText(), 4, 2, w - 8, h - 4, 7301, false,
                        Math.round(flash * 165f));

                // 选中的模式，在字底下随手划一道
                if (active) {
                    content.setColor(fill);
                    content.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    Path2D underline = new Path2D.Double();
                    double y = h - 5.0;
                    underline.moveTo(w * 0.16, y);
                    underline.curveTo(w * 0.38, y - 3, w * 0.62, y + 2, w * 0.84, y - 2);
                    content.draw(underline);
                    content.setColor(alpha(fill, 150));
                    content.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    content.drawLine((int) (w * 0.2), (int) y + 2, (int) (w * 0.8), (int) y + 1);
                }
            } else {
                // 背景二：恢复之前那种带底、带双线边的复古按钮
                int bx = 4;
                int by = 2;
                int bw = w - 8;
                int bh = h - 4;
                Color body = isEnabled() ? fill : new Color(0xD8D0D8);
                content.setColor(alpha(WINE, 125));
                content.fillRoundRect(bx + 3, by + 4, bw, bh, 8, 8);
                content.setColor(body);
                content.fillRoundRect(bx, by, bw, bh, 8, 8);
                if (textOn(body).equals(CREAM)) {
                    paintLightEdge(content, bx, by, bw, bh, 8);
                } else {
                    paintFineEdge(content, bx, by, bw, bh, 8);
                }
                paintUiText(content, getText(), bx + 4, by + 2, bw - 8, bh - 4,
                        getFont().getSize(), getFont().getStyle(), 0,
                        isEnabled() ? textOn(body) : new Color(104, 94, 85),
                        SwingConstants.CENTER);
                if (flash > 0f) {
                    content.setColor(alpha(PAPER, Math.min(255, Math.round(flash * 150f))));
                    content.fillRoundRect(bx, by, bw, bh, 8, 8);
                }
            }

            content.dispose();
            g.setComposite(oldComposite);
            g.dispose();
        }
    }

    // ---------------- 自定义信息卡片 ----------------

    /**
     * 侧栏的信息卡片：羊皮纸底、旧纸纹理、彩色标题带和双线细镶边。
     */
    public static class PosterCard extends JPanel {
        private static final long serialVersionUID = 1L;

        private String title;
        private String tag;
        private final Color accent;

        public PosterCard(String title, String tag, Color accent) {
            this.title = title;
            this.tag = tag;
            this.accent = accent;
            setOpaque(false);
            setLayout(new javax.swing.BoxLayout(this, javax.swing.BoxLayout.Y_AXIS));
            // 上面留出标题带的高度
            setBorder(BorderFactory.createEmptyBorder(50, 16, 12, 18));
        }

        /** 走棋记录和被吃子共用一张卡片，切换时换标题和小英文标签。 */
        public void setHeader(String title, String tag) {
            this.title = title;
            this.tag = tag;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth() - 6;
            int h = getHeight() - 6;
            boolean journal = isCollageMode();
            int arc = journal ? 8 : 10;
            Color bandColor = journal ? journalAccent(accent) : accent;

            if (isMinimalMode()) {
                g.setColor(MIN_CARD);
                g.fillRoundRect(0, 0, w, h, 10, 10);
                Shape oldClip = g.getClip();
                g.clip(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));
                g.setColor(bandColor);
                g.fillRect(0, 0, w, 40);
                g.setClip(oldClip);
                g.setColor(MIN_LINE);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, w, h, 10, 10);
                g.drawLine(0, 40, w, 40);
                Color titleColor = textOn(bandColor);
                int tagWidth = englishTextWidth(g, tag, 12, Font.BOLD, 0);
                int titleArea = Math.max(40, w - 14 - tagWidth - 26);
                paintUiText(g, title, 16, 5, titleArea - 4, 30,
                        16, Font.BOLD, 0, titleColor, SwingConstants.LEFT);
                paintEnglishText(g, tag, w - 14 - tagWidth, 9, tagWidth, 22,
                        12, Font.BOLD, 0, alpha(titleColor, 185), SwingConstants.RIGHT);
                g.dispose();
                return;
            }

            if (journal) {
                // 手帐背景：旧纸卡片 + 一点棕色阴影
                g.setColor(alpha(J_BROWN_DARK, 95));
                g.fillRoundRect(4, 5, w, h, arc, arc);
                g.setPaint(new GradientPaint(0, 0, J_PAPER_LIGHT, 0, h, J_PAPER));
                g.fillRoundRect(0, 0, w, h, arc, arc);
                g.setPaint(null);
            } else {
                // 红白复古背景：原来的暗色阴影和旧纸底
                g.setColor(alpha(WINE, 115));
                g.fillRoundRect(4, 5, w, h, arc, arc);
                g.setPaint(new GradientPaint(0, 0, PAPER, 0, h, mix(CREAM, WINE, 0.08)));
                g.fillRoundRect(0, 0, w, h, arc, arc);
                g.setPaint(null);
            }

            Shape oldClip = g.getClip();
            g.clip(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));

            if (journal) {
                // 手帐标题条换成牛皮纸/橄榄绿，外面压一点布纹
                g.setPaint(new GradientPaint(0, 0, lighten(bandColor, 0.05),
                        0, 40, mix(bandColor, J_BROWN_DARK, 0.18)));
                g.fillRect(0, 0, w, 40);
                g.setPaint(null);
                Shape oldHeadClip = g.getClip();
                g.clip(new Rectangle(0, 0, w, 40));
                g.setColor(alpha(J_KRAFT_LIGHT, 15));
                g.setStroke(new BasicStroke(1f));
                for (int i = 0; i < w; i += 9) {
                    g.drawLine(i, 0, i, 40);
                }
                for (int i = 0; i < 40; i += 7) {
                    g.drawLine(0, i, w, i);
                }
                g.setClip(oldHeadClip);
                g.setColor(alpha(J_KRAFT_LIGHT, 180));
                g.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                        0f, new float[]{4f, 4f}, 0f));
                g.drawLine(5, 40, w - 5, 40);
            } else {
                // 红白复古背景：原来的油墨标题带
                g.setPaint(new GradientPaint(0, 0, lighten(accent, 0.14),
                        0, 40, mix(accent, WINE, 0.14)));
                g.fillRect(0, 0, w, 40);
                g.setPaint(null);
                Shape oldHeadClip = g.getClip();
                g.clip(new Rectangle(0, 0, w, 40));
                g.setColor(alpha(PAPER_TINT, 18));
                g.setStroke(new BasicStroke(1f));
                for (int i = -40; i < w + 40; i += 16) {
                    g.drawLine(i, 0, i + 40, 40);
                }
                g.setClip(oldHeadClip);
                g.setColor(alpha(MAROON_LIGHT, 210));
                g.fillRect(0, 40, w, 1);
            }

            // 整张卡片过一遍旧纸纹理，标题带再撒一点没印实的纸白
            agedTexture(g, w, h, 31, 18);
            inkWear(g, w, 40, 35, 140, 25);
            agedVignette(g, w, h, 20);
            g.setClip(oldClip);

            // 背景一缝线框，背景二栗红双线框
            paintFineFrame(g, 0, 0, w, h, arc);

            // 中文标题：背景一剪报拼贴，背景二恢复普通烫印字
            Color titleColor = textOn(bandColor);
            int tagWidth = englishTextWidth(g, tag, 12, Font.BOLD, 0);
            int titleArea = Math.max(40, w - 14 - tagWidth - 26);
            if (isCollageMode()) {
                ransomText(g, title, 12, 3, titleArea, 34, 7600, true);
            } else {
                paintUiText(g, title, 16, 5, titleArea - 4, 30,
                        16, Font.BOLD, 0, titleColor, SwingConstants.LEFT);
            }

            // 右上角英文小标签，背景二换回 Bookman
            paintEnglishText(g, tag, w - 14 - tagWidth, 9, tagWidth, 22,
                    12, Font.BOLD, 0, alpha(titleColor, 185),
                    SwingConstants.RIGHT);

            g.dispose();
        }
    }

    // ---------------- 圆角状态标签 ----------------

    /** 圆角小牌子，也有自己的细双线边。 */
    public static class Badge extends JLabel {
        private static final long serialVersionUID = 1L;

        private final Color fill;

        public Badge(String text, Color fill) {
            super(text, SwingConstants.CENTER);
            this.fill = fill;
            setFont(uiFont(Font.BOLD, 14));
            setForeground(textOn(fill));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(7, 16, 9, 20));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth() - 4;
            int h = getHeight() - 4;
            if (isMinimalMode()) {
                g.setColor(fill);
                g.fillRoundRect(0, 0, w, h, 10, 10);
                g.setColor(MIN_LINE);
                g.setStroke(new BasicStroke(1f));
                g.drawRoundRect(0, 0, w, h, 10, 10);
                paintUiText(g, getText(), 2, 1, w - 2, h - 2,
                        getFont().getSize(), getFont().getStyle(), 0,
                        getForeground(), SwingConstants.CENTER);
                g.dispose();
                return;
            }
            g.setColor(isCollageMode() ? alpha(J_BROWN_DARK, 100) : alpha(WINE, 115));
            g.fillRoundRect(2, 3, w, h, 10, 10);
            g.setColor(fill);
            g.fillRoundRect(0, 0, w, h, 10, 10);
            paintFineEdge(g, 0, 0, w, h, 10);

            paintUiText(g, getText(), 2, 1, w - 2, h - 2,
                    getFont().getSize(), getFont().getStyle(), 0,
                    getForeground(), SwingConstants.CENTER);

            g.dispose();
        }
    }

    // ---------------- 输入框和滚动条 ----------------

    /** 输入框统一用旧纸底，边框和字体跟着当前背景主题走。 */
    public static void styleField(JTextComponent field) {
        if (isMinimalMode()) {
            field.setFont(uiFont(Font.PLAIN, 15));
            field.setBackground(MIN_CARD);
            field.setForeground(MIN_INK);
            field.setCaretColor(MIN_INK);
            field.setSelectionColor(new Color(0xC0B7A8));
            field.setSelectedTextColor(MIN_INK);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(MIN_LINE, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
            return;
        }
        field.setFont(uiFont(Font.PLAIN, 15));
        field.setBackground(PAPER);
        field.setForeground(INK);
        field.setCaretColor(MAROON_DEEP);
        field.setSelectionColor(PAPER_TINT);
        field.setSelectedTextColor(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoseBorder(7, false),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    /** 滚动条也用这套旧纸和栗红配色。 */
    public static void styleScroll(JScrollPane scroll) {
        if (isMinimalMode()) {
            scroll.setBorder(BorderFactory.createLineBorder(MIN_LINE, 1, true));
            scroll.getViewport().setBackground(MIN_BG);
            scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
                @Override
                protected void configureScrollBarColors() {
                    thumbColor = MIN_LINE;
                    trackColor = MIN_BG;
                }

                @Override
                protected JButton createDecreaseButton(int orientation) {
                    return emptyButton();
                }

                @Override
                protected JButton createIncreaseButton(int orientation) {
                    return emptyButton();
                }

                @Override
                protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(MIN_LINE);
                    g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                    g2.dispose();
                }

                @Override
                protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                    g.setColor(MIN_BG);
                    g.fillRect(r.x, r.y, r.width, r.height);
                }
            });
            scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
            return;
        }
        scroll.setBorder(new RoseBorder(11, true));
        scroll.getViewport().setBackground(CREAM);
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = RUST;
                trackColor = CREAM;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return emptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return emptyButton();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(RUST);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(CREAM);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(12, 0));
    }

    private static JButton emptyButton() {
        JButton button = new JButton();
        Dimension zero = new Dimension(0, 0);
        button.setPreferredSize(zero);
        button.setMinimumSize(zero);
        button.setMaximumSize(zero);
        return button;
    }

    /**
     * Swing 组件用的深粉细边框，输入框和滚动面板靠它镶边。
     * ornate 为 true 时用大边框，否则只画外面两圈细线。
     */
    public static class RoseBorder extends AbstractBorder {
        private static final long serialVersionUID = 1L;

        private final int insets;
        private final boolean ornate;

        public RoseBorder(int insets, boolean ornate) {
            this.insets = insets;
            this.ornate = ornate;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(insets, insets, insets, insets);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets result) {
            result.top = insets;
            result.left = insets;
            result.bottom = insets;
            result.right = insets;
            return result;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (ornate) {
                paintFineFrame(g2, x, y, w - 1, h - 1, 8);
            } else {
                paintFineEdge(g2, x, y, w - 1, h - 1, 8);
            }
            g2.dispose();
        }
    }

    /** 带欧式背景的 JPanel，主窗口和登录页拿它当画布。 */
    public static class Backdrop extends JPanel {
        private static final long serialVersionUID = 1L;

        public Backdrop(LayoutManager layout) {
            super(layout);
            setBackground(PAPER_BASE);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintBackdrop(g, getWidth(), getHeight());
            g.dispose();
        }

        @Override
        protected void paintChildren(Graphics graphics) {
            super.paintChildren(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            BrightnessManager.paintDim(g, getWidth(), getHeight());
            g.dispose();
        }
    }
}
