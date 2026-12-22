package xiangqi.skin;

/**
 * untitled5 的三套整体视觉皮肤。
 * <p>商品 ID、档案里保存的皮肤 ID 和 PosterStyle 使用的 ID 都来自这里，
 * 避免商城和绘制层各写一份字符串。</p>
 */
public enum Skin {
    MINIMAL("skin_minimal", "基础极简", "Minimal"),
    JOURNAL("skin_journal", "手帐拼贴", "Journal"),
    VINTAGE("skin_vintage", "红白复古", "Vintage");

    private final String id;
    private final String nameZh;
    private final String nameEn;

    Skin(String id, String nameZh, String nameEn) {
        this.id = id;
        this.nameZh = nameZh;
        this.nameEn = nameEn;
    }

    public String id() {
        return id;
    }

    public String nameZh() {
        return nameZh;
    }

    public String nameEn() {
        return nameEn;
    }

    /** 按 ID 查找；未知 ID 一律回退到基础极简。 */
    public static Skin fromId(String id) {
        if (id != null) {
            for (Skin skin : values()) {
                if (skin.id.equals(id)) {
                    return skin;
                }
            }
        }
        return MINIMAL;
    }
}
