package xiangqi.store;

import xiangqi.i18n.I18n;

/**
 * 商城中的一件可兑换商品。
 *
 * @param id       商品唯一 ID（同时是档案里记录的装备 ID）
 * @param category 商品分类
 * @param nameZh   中文名称
 * @param nameEn   英文名称
 * @param price    兑换所需积分，0 表示免费/初始拥有
 */
public record StoreItem(String id, StoreCategory category, String nameZh, String nameEn, int price) {

    /** 按当前界面语言取商品名。 */
    public String name() {
        return I18n.isEn() ? nameEn : nameZh;
    }

    /** 是否免费。 */
    public boolean isFree() {
        return price <= 0;
    }
}
