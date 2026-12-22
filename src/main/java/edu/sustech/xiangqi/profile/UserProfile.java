package edu.sustech.xiangqi.profile;  // 声明包：用户档案（积分、荣誉、装扮、偏好设置）

import java.util.LinkedHashSet;  // 有序集合，保证“已拥有商品”保存顺序稳定
import java.util.Set;            // 集合接口

/**
 * 【新增】用户档案模型：一个登录用户在游戏大厅里的全部个人数据。
 *
 * <p>包含：显示ID、头像、积分、已拥有商品、当前装备（棋盘背景/棋子皮肤/配乐/音效）、
 * 页面亮度、音效音量。荣誉称号不落库，由积分实时推算，避免数据不一致。</p>
 */
public final class UserProfile {  // 用户档案类

    private final String username;              // 登录用户名（唯一键，存档文件按它命名）
    private final String userId;                // 对外显示的玩家ID，例如 U0421
    private String avatarId;                    // 当前使用的头像商品ID
    private int points;                         // 当前积分余额
    private final Set<String> owned;            // 已拥有的商品ID集合
    private String boardId;                     // 当前装备的棋盘背景ID
    private String pieceId;                     // 当前装备的棋子皮肤ID
    private String bgmId;                       // 当前装备的配乐ID
    private String sfxId;                       // 当前装备的音效ID
    private int brightness = 100;               // 页面亮度百分比：40~100
    private int volume = 70;                    // 音效音量百分比：0~100

    /** 完整构造：由 {@link ProfileManager} 读档或新建时使用。 */
    public UserProfile(String username, String userId, String avatarId, int points, Set<String> owned,  // 构造参数：账号与基础数据
                       String boardId, String pieceId, String bgmId, String sfxId,                       // 构造参数：四类当前装备
                       int brightness, int volume) {                                                   // 构造参数：亮度与音量
        this.username = username;                          // 保存用户名
        this.userId = userId;                              // 保存显示ID
        this.avatarId = avatarId;                          // 保存头像
        this.points = points;                              // 保存积分
        this.owned = new LinkedHashSet<>(owned);            // 复制已拥有集合，避免外部改动
        this.boardId = boardId;                            // 保存棋盘背景
        this.pieceId = pieceId;                            // 保存棋子皮肤
        this.bgmId = bgmId;                                // 保存配乐
        this.sfxId = sfxId;                                // 保存音效
        this.brightness = clamp(brightness, 40, 100);       // 亮度限制在 40~100
        this.volume = clamp(volume, 0, 100);                // 音量限制在 0~100
    }

    /** 内部工具：把数值限制在区间内。 */
    private static int clamp(int value, int min, int max) {  // 私有静态方法：区间裁剪
        return Math.max(min, Math.min(max, value));          // 先取上限再取下限
    }

    public String username() { return username; }            // 读取用户名

    public String userId() { return userId; }                // 读取显示ID

    public String avatarId() { return avatarId; }            // 读取当前头像ID

    public void setAvatarId(String avatarId) { this.avatarId = avatarId; }  // 设置当前头像

    public int points() { return points; }                   // 读取积分

    public void setPoints(int points) { this.points = Math.max(0, points); }  // 设置积分（不允许负数）

    /** 增加积分（对局奖励、签到等后续功能调用）。 */
    public void addPoints(int delta) {                       // 公开方法：积分增减
        this.points = Math.max(0, this.points + delta);      // 累加并防止扣成负数
    }

    public Set<String> owned() { return owned; }             // 读取已拥有集合（可直接遍历）

    public boolean owns(String itemId) { return owned.contains(itemId); }  // 判断是否已拥有某商品

    /** 记录一件新拥有的商品。 */
    public void addOwned(String itemId) { owned.add(itemId); }  // 公开方法：加入已拥有集合

    public String boardId() { return boardId; }              // 读取棋盘背景ID

    public void setBoardId(String boardId) { this.boardId = boardId; }  // 设置棋盘背景

    public String pieceId() { return pieceId; }              // 读取棋子皮肤ID

    public void setPieceId(String pieceId) { this.pieceId = pieceId; }  // 设置棋子皮肤

    public String bgmId() { return bgmId; }                  // 读取配乐ID

    public void setBgmId(String bgmId) { this.bgmId = bgmId; }  // 设置配乐

    public String sfxId() { return sfxId; }                  // 读取音效ID

    public void setSfxId(String sfxId) { this.sfxId = sfxId; }  // 设置音效

    public int brightness() { return brightness; }           // 读取亮度

    public void setBrightness(int brightness) { this.brightness = clamp(brightness, 40, 100); }  // 设置亮度

    public int volume() { return volume; }                   // 读取音量

    public void setVolume(int volume) { this.volume = clamp(volume, 0, 100); }  // 设置音量

    /** 按积分推算荣誉称号的文案键。 */
    public String honorKey() {                               // 公开方法：荣誉称号键
        if (points >= 5000) {                                // 5000 分以上
            return "honor.master";                           // 棋艺大师
        }
        if (points >= 2000) {                                // 2000~4999 分
            return "honor.skilled";                          // 棋坛新秀
        }
        if (points >= 500) {                                 // 500~1999 分
            return "honor.apprentice";                       // 象棋学徒
        }
        return "honor.novice";                               // 500 分以下：新手上路
    }
}
