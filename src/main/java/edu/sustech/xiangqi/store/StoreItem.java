package edu.sustech.xiangqi.store;  // 声明包：积分商城数据层

import edu.sustech.xiangqi.i18n.I18n;  // 导入国际化管理器，按当前语言取商品名

/**
 * 【新增】商品模型：商城里一件可兑换的装扮。
 *
 * @param id       商品唯一ID（同时是档案里记录的装备ID）
 * @param category 商品分类
 * @param nameZh   中文名称
 * @param nameEn   英文名称
 * @param price    兑换所需积分，0 表示初始赠送商品
 */
public record StoreItem(String id, StoreCategory category, String nameZh, String nameEn, int price) {  // 不可变商品记录

    /** 按当前界面语言取商品名。 */
    public String name() {  // 公开方法：商品名
        return I18n.isEn() ? nameEn : nameZh;  // 英文界面取英文名，否则取中文名
    }

    /** 是否免费（初始赠送商品）。 */
    public boolean isFree() {  // 公开方法：是否免费
        return price <= 0;     // 价格不大于0即免费
    }
}
