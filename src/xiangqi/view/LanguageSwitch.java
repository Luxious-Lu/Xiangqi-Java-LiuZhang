package xiangqi.view;

import xiangqi.i18n.I18n;

/**
 * 中英文切换按钮。
 *
 * <p>外观直接复用 untitled5 的 {@link PosterStyle.PosterButton}：
 * 手帐背景下是剪报纸片字，红白复古背景下是描边按钮，不会破坏原有海报风格。
 * 中文界面显示“EN”，点击切到英文；英文界面显示“中文”，点击切回中文。</p>
 */
public final class LanguageSwitch extends PosterStyle.PosterButton {

    private static final long serialVersionUID = 1L;

    private final Runnable languageListener = this::refreshLanguage;

    public LanguageSwitch(int width, int height) {
        super(targetLabel(), PosterStyle.PAPER_TINT, width, height);
        setToolTipText(I18n.t("lang.tooltip"));
        addActionListener(e -> I18n.toggle());
        I18n.addListener(languageListener);
    }

    private static String targetLabel() {
        return I18n.isEn() ? "中文" : "EN";
    }

    private void refreshLanguage() {
        setText(targetLabel());
        setToolTipText(I18n.t("lang.tooltip"));
    }

    @Override
    public void removeNotify() {
        I18n.removeListener(languageListener);
        super.removeNotify();
    }
}
