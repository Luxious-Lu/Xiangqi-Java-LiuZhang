package edu.sustech.xiangqi.i18n;  // 声明包：国际化（多语言）支持层

/**
 * 【新增】语言枚举：程序支持的全部界面语言。
 * <p>顺序与 {@link I18n} 文案表里的数组下标一一对应，新增语言时在末尾追加即可。</p>
 */
public enum Lang {  // 枚举类型：语言
    ZH("中文"),      // 中文
    EN("English");   // 英文

    private final String label;  // 语言自身的显示名称

    Lang(String label) {         // 构造方法：保存语言显示名称
        this.label = label;      // 赋值
    }

    public String label() {      // 公开方法：获取语言显示名称
        return label;            // 返回名称
    }

    /** 切换到另一种语言（只有两种语言时就是取反）。 */
    public Lang other() {        // 公开方法：返回另一种语言
        return this == ZH ? EN : ZH;  // 中文返回英文，英文返回中文
    }
}
