package xiangqi.i18n;

import xiangqi.model.GameStatus;
import xiangqi.model.Move;
import xiangqi.model.Side;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 全局国际化（i18n）管理器。
 *
 * <p>界面文字统一通过 {@link #t(String)} 按文案键读取；切换语言时只修改一个静态状态，
 * 然后通知所有注册过的窗口刷新文字。中英文案表与 untitled8 保持同一套键名，
 * 并补充了 untitled5 复古海报风格里独有的按钮、弹窗和提示语。</p>
 */
public final class I18n {

    /** 当前语言，默认中文。 */
    private static Lang current = Lang.ZH;

    /** 文案表：键 → {中文, 英文}，下标与 Lang 的序号一致。 */
    private static final Map<String, String[]> TEXT = new HashMap<>();

    /** 语言切换监听器：语言变化后依次执行，用来刷新各个窗口的文字。 */
    private static final List<Runnable> LISTENERS = new ArrayList<>();

    /** 棋子中文名 → 英文名映射（红黑两套写法都收录）。 */
    private static final Map<String, String> PIECE_EN = new HashMap<>();

    static {
        // ---------------- 通用 ----------------
        put("app.title", "中国象棋 · 文艺复兴", "Chinese Chess · Renaissance");
        put("btn.confirm", "确  认", "Confirm");
        put("btn.cancel", "取消", "Cancel");
        put("btn.ok", "确定", "OK");
        put("btn.gotit", "知道了", "Got it");
        put("btn.show", "显示", "Show");
        put("btn.hide", "隐藏", "Hide");
        put("btn.hall", "大厅", "Hall");
        put("lang.tooltip", "切换中文 / English", "Switch 中文 / English");

        // ---------------- 登录页 ----------------
        put("login.title", "中国象棋 · 文艺复兴", "Chinese Chess · Renaissance");
        put("login.heading", "中国象棋", "CHINESE CHESS");
        put("login.subtitle", "文艺复兴复古版 · 登录 / 注册 / 游客",
                "Renaissance Retro · Log in / Register / Guest");
        put("login.mode.label", "选择模式", "Select Mode");
        put("mode.login", "登 录", "Log in");
        put("mode.register", "注 册", "Register");
        put("mode.guest", "游客模式", "Guest");
        put("login.mode.hint", "先选一个模式，再点下面的确认",
                "Pick a mode first, then press Confirm");
        put("label.username", "用户名", "Username");
        put("label.password", "密码", "Password");
        put("login.tip", "游客不用填账号密码，选好模式就能进",
                "Guest needs no account — pick Guest and press Confirm");
        put("login.hint.login", "登录模式：输入账号密码，再点确认",
                "Log in: enter your account and password, then Confirm");
        put("login.hint.register", "注册模式：想一个新的用户名，再点确认",
                "Register: choose a new username, then Confirm");
        put("login.hint.guest", "游客模式：点确认直接进去，不能存档/读档",
                "Guest: press Confirm to enter — no save/load");

        // ---------------- 登录弹窗 ----------------
        put("msg.empty.account", "用户名和密码不能为空！", "Username and password cannot be empty!");
        put("msg.user.exists", "该用户名已存在，无法注册！", "This username already exists!");
        put("msg.read.user.fail", "读取用户文件失败！", "Failed to read the user file!");
        put("msg.login.fail", "用户名或密码错误！", "Wrong username or password!");
        put("msg.choose.mode", "请先选择模式：登录 / 注册 / 游客模式",
                "Please pick a mode first: Log in / Register / Guest");
        put("msg.register.fail", "注册失败，写入文件出错！",
                "Registration failed: cannot write the user file!");
        put("msg.register.ok", "注册成功！", "Registration successful!");

        // ---------------- 弹窗自身的标题与按钮 ----------------
        put("dlg.notice", "提示", "Notice");
        put("dlg.warning", "注意", "Warning");
        put("dlg.confirm.title", "确认一下", "Confirm");
        put("dlg.register.title", "注册", "Register");
        put("dlg.register.fail.title", "注册失败", "Registration Failed");
        put("dlg.login.fail.title", "登录失败", "Login Failed");

        // ---------------- 游戏大厅 ----------------
        put("hall.title", "游戏大厅", "Game Hall");
        put("hall.id", "ID：%s", "ID: %s");
        put("hall.points", "积分", "Points");
        put("hall.guest", "游客", "Guest");
        put("nav.home", "首页", "Home");
        put("nav.store", "积分商城", "Store");
        put("nav.settings", "设置", "Settings");

        // ---------------- 大厅首页 ----------------
        put("home.welcome", "欢迎回来，%s", "Welcome back, %s");
        put("home.tip", "选择一种模式开始对局；人机对战可赚取积分",
                "Pick a mode to start; beat the computer to earn points");
        put("home.pvp", "人机对战", "vs Computer");
        put("home.pvp.desc", "与电脑对弈，随时开局", "Play the computer anytime");
        put("home.friend", "与友对弈", "vs Friend");
        put("home.friend.desc", "同一台设备两人轮流走棋", "Two players on one device");
        put("home.study", "自由打谱", "Free Study");
        put("home.study.desc", "随意摆棋，研究棋局变化", "Set up pieces and study");
        put("home.enter", "点击卡片开始", "Click the card to start");
        put("home.skinTitle", "当前皮肤", "Current Skin");
        put("home.skinHint", "在积分商城可解锁更多整体风格",
                "Unlock more overall styles in the store");

        // ---------------- 自由打谱（摆谱） ----------------
        put("setup.title", "自由打谱", "Free Study");
        put("setup.clear", "清空棋盘", "Clear Board");
        put("setup.back", "返回大厅", "Back to Hall");
        put("setup.count", "已摆放 %d 枚", "%d pieces placed");
        put("setup.hint", "点托盘里的棋子，再点棋盘交叉点放置；点棋盘上的棋子可以再移动",
                "Tap a piece in the tray, then tap a board point; tap a placed piece to move it");
        put("setup.undo", "撤回", "Undo");
        put("setup.confirm", "确认", "Confirm");
        put("setup.nothingToUndo", "没有可以撤回的操作了", "Nothing to undo");
        put("setup.needGenerals", "红黑双方的将/帅都要摆到棋盘上才能开始对局",
                "Both generals must be placed on the board before starting");
        put("setup.load", "王者归来", "Load Save");

        // ---------------- 积分商城 ----------------
        put("store.title", "积分商城", "Points Store");
        put("store.balance", "我的积分：%d", "My points: %d");
        put("store.cat.skin", "皮肤", "Skins");
        put("store.cat.bgm", "配乐", "Music");
        put("store.cat.avatar", "头像", "Avatars");
        put("store.buy", "兑换", "Buy");
        put("store.equip", "装备", "Equip");
        put("store.equipped", "已装备", "Equipped");
        put("store.free", "免费", "Free");
        put("store.price", "%d 积分", "%d pts");
        put("store.not.enough", "积分不足，无法兑换！", "Not enough points!");
        put("store.buy.ok", "兑换成功：%s", "Purchased: %s");
        put("store.guest.tip", "游客模式不保存积分与装扮，登录后可正常兑换",
                "Guest mode does not save points or items");
        put("points.rule", "积分规则：人机对战 胜 +100 / 和 +40 / 负 +20；与友对弈、自由打谱不计积分",
                "Points: vs Computer win +100 / draw +40 / loss +20; Friend and Study games earn none");
        put("points.win", "胜局奖励 +%d 积分（当前 %d）", "Victory reward +%d pts (now %d)");
        put("points.draw", "和棋奖励 +%d 积分（当前 %d）", "Draw reward +%d pts (now %d)");
        put("points.loss", "败局安慰 +%d 积分（当前 %d）", "Consolation +%d pts (now %d)");
        put("points.none.friend", "本局为友谊赛，不计积分", "Friendly game — no points awarded");
        put("points.none.study", "自由打谱不计积分", "Free Study — no points awarded");

        // ---------------- 设置 ----------------
        put("settings.title", "设置", "Settings");
        put("settings.brightnessValue", "页面亮度：%d%%", "Brightness: %d%%");
        put("settings.volumeValue", "音效音量：%d%%", "Volume: %d%%");
        put("settings.tip", "调整后立即生效并自动保存", "Changes apply immediately and are saved");
        put("settings.logout.confirm", "确定退出登录并返回登录页面吗？",
                "Log out and return to the login page?");

        // ---------------- 棋盘窗口的静态文案 ----------------
        put("chess.title", "中国象棋 · 文艺复兴", "Chinese Chess · Renaissance");
        put("art.title", "中国象棋", "CHINESE CHESS");
        put("btn.newGame", "新游戏", "New");
        put("btn.resign", "认输", "Resign");
        put("btn.draw", "和棋", "Draw");
        put("btn.save", "失陪一下", "Save");
        put("btn.load", "王者归来", "Load");
        put("btn.logout", "退出登录", "Logout");
        put("label.user", "用户", "User");
        put("label.state", "状态", "Status");
        put("label.moveLog", "走棋记录", "Move Log");
        put("label.captured", "被吃子", "Captured");
        put("tab.moves", "走棋记录", "Moves");
        put("tab.captured", "被吃子", "Taken");
        put("tip.moves", "显示走棋记录", "Show move log");
        put("tip.captured", "查看双方被吃掉的棋子", "View captured pieces");
        put("label.currentUser", "当前用户：%s", "User: %s");
        put("label.guestNoSave", "游客模式 · 不能存档/读档", "Guest · Save/Load disabled");
        put("lastMove.prefix", "上一步：%s", "Last move: %s");
        put("lastMove.none", "尚无走棋", "No moves yet");

        // ---------------- 对局状态与提示 ----------------
        put("status.turn.red", "当前回合：红方", "Turn: Red");
        put("status.turn.black", "当前回合：黑方", "Turn: Black");
        put("status.playing", "对局进行中", "Game in progress");
        put("status.check", "被将军，必须应将", "In check — must respond");
        put("status.redWin", "红方获胜", "Red wins");
        put("status.blackWin", "黑方获胜", "Black wins");
        put("status.draw", "双方和棋", "Draw");
        put("turn.red", "● 轮到红方走棋", "● Red to move");
        put("turn.black", "● 轮到黑方走棋", "● Black to move");
        put("turn.over", "● %s", "● %s");
        put("turn.check", " · 将军！", " · Check!");
        put("hint.default", "点击棋子走棋；点击提示点落子",
                "Click a piece, then a highlighted point");
        put("hint.illegal", "这一步不合法，试试其他落点", "Illegal move — try another point");
        put("hint.cannotMove", "这枚棋子现在不能移动", "This piece cannot move now");
        put("hint.selected", "已选中 %s%s，点击合法落点走棋", "Selected %s %s — click a legal point");
        put("hint.saved", "已保存到你的专属存档", "Saved to your personal slot");
        put("hint.loaded", "已从存档恢复棋局", "Position restored from save");
        put("hint.aiThinking", "电脑思考中…", "Computer is thinking…");

        // ---------------- 对局弹窗 ----------------
        put("msg.newGame.confirm", "确定重新开始一局吗？当前进度会丢失。",
                "Start a new game? Current progress will be lost.");
        put("msg.newGame.title", "新游戏", "New Game");
        put("msg.resign.confirm", "%s确定认输吗？", "%s — resign?");
        put("msg.resign.title", "认输", "Resign");
        put("msg.resign.done", "%s认输，%s！", "%s resigned — %s!");
        put("msg.gameOver.title", "对局结束", "Game Over");
        put("msg.draw.confirm", "双方是否都同意和棋？", "Do both sides agree to a draw?");
        put("msg.draw.title", "求和", "Draw");
        put("msg.draw.done", "双方同意和棋，本局判和。", "Agreed — the game is a draw.");
        put("msg.save.ok", "存档成功！旧存档已被覆盖。", "Saved! The previous save was overwritten.");
        put("msg.save.title", "存档", "Save");
        put("msg.save.fail", "存档失败", "Save Failed");
        put("msg.load.ok", "读档成功！", "Loaded!");
        put("msg.load.title", "读档", "Load");
        put("msg.load.fail", "读档失败", "Load Failed");
        put("msg.guest.noSave", "游客模式无法存档，请先登录！",
                "Guest mode cannot save. Please log in.");
        put("msg.guest.noLoad", "游客模式无法读档，请先登录！",
                "Guest mode cannot load. Please log in.");
        put("msg.cannotSave", "无法存档", "Cannot Save");
        put("msg.cannotLoad", "无法读档", "Cannot Load");
        put("msg.logout.done", "已退出登录，下次启动需要重新登录。",
                "Logged out. You will need to log in again next time.");
        put("gameover.newGame", "点击「新游戏」再来一局", "Click \"New\" to play again");

        // ---------------- 被吃子面板 ----------------
        put("captured.empty", "还没有棋子被吃", "No pieces captured yet");
        put("captured.empty.tip", "吃子之后，棋子的图章会收在这里",
                "Captured pieces will be filed here");
        put("captured.red", "红方被吃", "Red lost");
        put("captured.black", "黑方被吃", "Black lost");
        put("captured.none", "暂无", "None");

        // ---------------- 阵营与棋子名 ----------------
        put("side.red", "红方", "Red");
        put("side.black", "黑方", "Black");
        put("side.red.short", "红", "Red");
        put("side.black.short", "黑", "Black");
        put("move.capture", "吃", "captures");
        put("effect.check", "将军！", "Check!");

        // ---------------- 存档错误 ----------------
        put("save.error.write", "存档失败：写入文件出错！",
                "Save failed: could not write the file!");
        put("load.error.none", "当前用户还没有存档！", "No save found for this user!");
        put("load.error.read", "读档失败：读取文件出错！",
                "Load failed: could not read the file!");
        put("load.error.incomplete", "存档文件已损坏（内容不完整）！",
                "Save file is corrupted (incomplete)!");
        put("load.error.header", "存档文件已损坏（文件头错误）！",
                "Save file is corrupted (bad header)!");
        put("load.error.userformat", "存档文件已损坏（用户信息格式错误）！",
                "Save file is corrupted (bad user line)!");
        put("load.error.wronguser", "该存档不属于当前用户，无法读取！",
                "This save belongs to another user!");
        put("load.error.turnformat", "存档文件已损坏（回合信息格式错误）！",
                "Save file is corrupted (bad turn line)!");
        put("load.error.turnvalue", "存档文件已损坏（回合信息非法）！",
                "Save file is corrupted (invalid turn value)!");
        put("load.error.checksumformat", "存档文件已损坏（校验和格式错误）！",
                "Save file is corrupted (bad checksum format)!");
        put("load.error.unknown", "存档文件已损坏（出现无法识别的内容）！",
                "Save file is corrupted (unrecognized content)!");
        put("load.error.pieceformat", "存档文件已损坏（棋子信息格式错误）！",
                "Save file is corrupted (bad piece record)!");
        put("load.error.coords", "存档文件已损坏（棋子坐标不是数字）！",
                "Save file is corrupted (non-numeric coordinates)!");
        put("load.error.range", "存档文件已损坏（棋子坐标超出棋盘）！",
                "Save file is corrupted (coordinates out of range)!");
        put("load.error.piecetype", "存档文件已损坏（未知的棋子类型/阵营）！",
                "Save file is corrupted (unknown piece type/side)!");
        put("load.error.duplicate", "存档文件已损坏（棋子位置重复）！",
                "Save file is corrupted (duplicate piece position)!");
        put("load.error.missingchecksum", "存档文件已损坏（缺少校验和）！",
                "Save file is corrupted (missing checksum)!");
        put("load.error.checksum", "存档文件已损坏（校验失败，内容可能被修改）！",
                "Save file is corrupted (checksum mismatch)!");

        PIECE_EN.put("帅", "King");
        PIECE_EN.put("将", "King");
        PIECE_EN.put("仕", "Advisor");
        PIECE_EN.put("士", "Advisor");
        PIECE_EN.put("相", "Elephant");
        PIECE_EN.put("象", "Elephant");
        PIECE_EN.put("马", "Horse");
        PIECE_EN.put("车", "Rook");
        PIECE_EN.put("炮", "Cannon");
        PIECE_EN.put("砲", "Cannon");
        PIECE_EN.put("兵", "Soldier");
        PIECE_EN.put("卒", "Soldier");
    }

    private I18n() {
    }

    private static void put(String key, String zh, String en) {
        TEXT.put(key, new String[]{zh, en});
    }

    /** 当前语言。 */
    public static Lang lang() {
        return current;
    }

    /** 当前是否为英文。 */
    public static boolean isEn() {
        return current == Lang.EN;
    }

    /** 设置语言；语言有变化时通知所有监听器刷新界面。 */
    public static void setLang(Lang lang) {
        if (lang == null || lang == current) {
            return;
        }
        current = lang;
        fire();
    }

    /** 在中英文之间切换。 */
    public static void toggle() {
        setLang(current.other());
    }

    /** 取文案（无参数版本）。 */
    public static String t(String key) {
        String[] pair = TEXT.get(key);
        if (pair == null) {
            return key;
        }
        return pair[current.ordinal()];
    }

    /** 取文案并格式化占位符（%s/%d）。 */
    public static String t(String key, Object... args) {
        return String.format(t(key), args);
    }

    /** 阵营名称（红方 / Red）。 */
    public static String sideName(Side side) {
        return side == Side.RED ? t("side.red") : t("side.black");
    }

    /** 阵营简称（红 / Red），用于棋谱和选中提示，保持 untitled5 原有格式。 */
    public static String sideShort(Side side) {
        return side == Side.RED ? t("side.red.short") : t("side.black.short");
    }

    /** 棋子名翻译：中文界面原样返回，英文界面查映射表。 */
    public static String pieceName(String chineseName) {
        if (!isEn()) {
            return chineseName;
        }
        return PIECE_EN.getOrDefault(chineseName, chineseName);
    }

    /** 对局状态的多语言描述。 */
    public static String statusText(GameStatus status) {
        return switch (status) {
            case PLAYING -> t("status.playing");
            case RED_WIN -> t("status.redWin");
            case BLACK_WIN -> t("status.blackWin");
            case DRAW -> t("status.draw");
        };
    }

    /**
     * 生成一步棋的多语言棋谱文字。
     * 中文保持 untitled5 的格式：“红 车 (9,0)→(9,4) 吃 黑 马”；
     * 英文为 “Red Rook (9,0)→(9,4) captures Black Horse”。
     */
    public static String moveText(Move move) {
        String base = sideShort(move.piece().side()) + " " + pieceName(move.piece().name())
                + " (" + move.from().row() + "," + move.from().col() + ")"
                + "→(" + move.to().row() + "," + move.to().col() + ")";
        if (move.isCapture()) {
            base += " " + t("move.capture") + " " + sideShort(move.captured().side())
                    + " " + pieceName(move.captured().name());
        }
        return base;
    }

    /** 注册语言切换监听器（窗口创建时调用）。 */
    public static void addListener(Runnable listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    /** 注销语言切换监听器。 */
    public static void removeListener(Runnable listener) {
        LISTENERS.remove(listener);
    }

    /** 依次执行所有监听器；复制一份避免刷新过程中增删导致并发异常。 */
    private static void fire() {
        for (Runnable listener : new ArrayList<>(LISTENERS)) {
            try {
                listener.run();
            } catch (RuntimeException ignored) {
                // 单个窗口刷新失败不应影响其他窗口
            }
        }
    }
}
