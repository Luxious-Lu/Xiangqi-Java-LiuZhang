package xiangqi.i18n;

/**
 * 语言枚举：程序支持的全部界面语言。
 * <p>顺序与 {@link I18n} 文案表里的数组下标一一对应，新增语言时在末尾追加即可。</p>
 */
public enum Lang {
    ZH("中文"),
    EN("English");

    private final String label;

    Lang(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** 切换到另一种语言（只有两种语言时就是取反）。 */
    public Lang other() {
        return this == ZH ? EN : ZH;
    }
}
