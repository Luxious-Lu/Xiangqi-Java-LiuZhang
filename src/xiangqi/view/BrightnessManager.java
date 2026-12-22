package xiangqi.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Window;

/**
 * 页面亮度管理器。
 * <p>通过在所有使用 PosterStyle.Backdrop 的窗口内容上叠一层半透明黑色实现，
 * 不改动对局窗口已用于吃子/将军特效的 glassPane，因此两者可以同时工作。</p>
 */
public final class BrightnessManager {

    private static int brightness = 100;

    private BrightnessManager() {
    }

    /** 设置亮度（40~100）；100 表示不遮罩。 */
    public static void setBrightness(int value) {
        brightness = Math.max(40, Math.min(100, value));
        for (Window window : Window.getWindows()) {
            window.repaint();
        }
    }

    public static int getBrightness() {
        return brightness;
    }

    /** 由 PosterStyle.Backdrop 在所有子组件绘制完后调用。 */
    public static void paintDim(Graphics2D g, int width, int height) {
        if (brightness >= 100 || width <= 0 || height <= 0) {
            return;
        }
        float alpha = (100 - brightness) / 100f * 0.65f;
        g.setColor(new Color(0f, 0f, 0f, Math.min(0.75f, alpha)));
        g.fillRect(0, 0, width, height);
    }
}
