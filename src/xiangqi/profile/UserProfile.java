package xiangqi.profile;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 用户档案：大厅里展示和商城使用的个人数据。
 * <p>untitled5 用一套整体皮肤代替 untitled8 的棋盘/棋子/音效等拆分装扮，
 * 因此这里只保留头像、积分、已拥有商品、当前皮肤和当前配乐。</p>
 */
public final class UserProfile {

    private final String username;
    private final String userId;
    private String avatarId;
    private int points;
    private final Set<String> owned;
    private String skinId;
    private String bgmId;
    private int brightness = 100;
    private int volume = 70;

    public UserProfile(String username, String userId, String avatarId, int points,
                       Set<String> owned, String skinId, String bgmId,
                       int brightness, int volume) {
        this.username = username;
        this.userId = userId;
        this.avatarId = avatarId;
        this.points = Math.max(0, points);
        this.owned = new LinkedHashSet<>(owned);
        this.skinId = skinId;
        this.bgmId = bgmId;
        this.brightness = clamp(brightness, 40, 100);
        this.volume = clamp(volume, 0, 100);
    }

    public String username() {
        return username;
    }

    public String userId() {
        return userId;
    }

    public String avatarId() {
        return avatarId;
    }

    public void setAvatarId(String avatarId) {
        this.avatarId = avatarId;
    }

    public int points() {
        return points;
    }

    public void setPoints(int points) {
        this.points = Math.max(0, points);
    }

    public void addPoints(int delta) {
        this.points = Math.max(0, points + delta);
    }

    public Set<String> owned() {
        return owned;
    }

    public boolean owns(String itemId) {
        return owned.contains(itemId);
    }

    public void addOwned(String itemId) {
        owned.add(itemId);
    }

    public String skinId() {
        return skinId;
    }

    public void setSkinId(String skinId) {
        this.skinId = skinId;
    }

    public String bgmId() {
        return bgmId;
    }

    public void setBgmId(String bgmId) {
        this.bgmId = bgmId;
    }

    public int brightness() {
        return brightness;
    }

    public void setBrightness(int brightness) {
        this.brightness = clamp(brightness, 40, 100);
    }

    public int volume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = clamp(volume, 0, 100);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
