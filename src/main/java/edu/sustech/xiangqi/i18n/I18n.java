package edu.sustech.xiangqi.i18n;  // 声明包：国际化（多语言）支持层

import edu.sustech.xiangqi.model.GameStatus;  // 【新增】导入对局状态枚举，用于多语言胜负描述
import edu.sustech.xiangqi.model.Move;  // 导入一步棋记录，用于生成多语言棋谱文字
import edu.sustech.xiangqi.model.Side;  // 导入阵营枚举，用于红黑方名称翻译

import java.util.ArrayList;  // 列表实现，保存语言切换监听器
import java.util.HashMap;    // 哈希表，保存“文案键 → 中英文”映射
import java.util.List;       // 列表接口
import java.util.Map;        // 映射接口

/**
 * 【新增】全局国际化（i18n）管理器。
 *
 * <p>设计要点：</p>
 * <ul>
 *   <li>所有界面文字都通过 {@link #t(String)} 按“文案键”取，不直接写死中文；</li>
 *   <li>切换语言只改一个静态状态，然后通知所有注册过的窗口刷新文字（监听器模式）；</li>
 *   <li>登录页、游戏大厅、棋盘页、商城、设置页全部注册监听器，所以开关一拨全站生效。</li>
 * </ul>
 */
public final class I18n {  // 国际化管理器（工具类，不允许实例化）

    /** 当前语言，默认中文。 */
    private static Lang current = Lang.ZH;  // 全局当前语言状态

    /** 文案表：键 → {中文, 英文}，下标与 Lang 的序号一致。 */
    private static final Map<String, String[]> TEXT = new HashMap<>();  // 静态文案字典

    /** 语言切换监听器：语言变化后依次执行，用来刷新各个窗口的文字。 */
    private static final List<Runnable> LISTENERS = new ArrayList<>();  // 监听器列表

    /** 棋子中文名 → 英文名映射（红黑两套写法都收录）。 */
    private static final Map<String, String> PIECE_EN = new HashMap<>();  // 棋子名翻译表

    static {  // 静态初始化块：一次性装载全部文案
        // ---------------- 通用 ----------------
        put("app.title", "中国象棋", "Chinese Chess");                        // 程序名称
        put("btn.confirm", "确  认", "Confirm");                              // 通用确认按钮
        put("btn.cancel", "取消", "Cancel");                                  // 通用取消按钮
        put("btn.close", "关闭", "Close");                                    // 通用关闭按钮

        // ---------------- 登录页 ----------------
        put("login.title", "中国象棋 - 登录", "Chinese Chess - Login");        // 登录窗口标题
        put("login.heading", "中 国 象 棋", "CHINESE CHESS");                  // 登录页大标题
        put("login.subtitle", "登录 / 注册 / 游客模式，先选模式再确认", "Log in / Register / Guest — pick a mode first");  // 登录页副标题
        put("mode.login", "登 录", "Log in");                                  // 登录模式按钮
        put("mode.register", "注 册", "Register");                             // 注册模式按钮
        put("mode.guest", "游客模式", "Guest");                                // 游客模式按钮
        put("label.username", "用户名", "Username");                           // 用户名标签
        put("label.password", "密码", "Password");                             // 密码标签
        put("msg.selected.login", "已选中：登录，请输入账号密码后点确认", "Selected: Log in — enter account and confirm");  // 选登录提示
        put("msg.selected.register", "已选中：注册，请输入新的账号密码后点确认", "Selected: Register — enter a new account and confirm");  // 选注册提示
        put("msg.selected.guest", "已选中：游客模式，点确认直接进入（无法存档/读档）", "Selected: Guest — confirm to enter (no save/load)");  // 选游客提示
        put("msg.empty.account", "用户名和密码不能为空！", "Username and password cannot be empty!");  // 空账号提示
        put("msg.user.exists", "该用户名已存在，无法注册！", "This username already exists!");  // 重名提示
        put("msg.read.user.fail", "读取用户文件失败！", "Failed to read the user file!");  // 读用户文件失败
        put("msg.login.fail", "用户名或密码错误！", "Wrong username or password!");  // 登录失败
        put("msg.choose.mode", "请先选择模式：登录 / 注册 / 游客模式", "Please pick a mode first: Log in / Register / Guest");  // 未选模式
        put("msg.register.fail", "注册失败，写入文件出错！", "Registration failed: cannot write the user file!");  // 注册写文件失败
        put("msg.register.ok", "注册成功！", "Registration successful!");      // 注册成功
        put("msg.register.ok.detail", "注册成功！\n身份验证通过：%s\n用户类型：%s", "Registered!\nIdentity verified: %s\nUser type: %s");  // 注册成功详情
        put("msg.register.minor.block", "注册成功，但未成年人仅可在周五、周六、周日 20:00-21:00 登录！", "Registered, but minors may only log in on Fri/Sat/Sun 20:00-21:00!");  // 未成年注册后不能进入

        // ---------------- 身份验证 ----------------
        put("identity.title", "未成年身份验证", "Minor Identity Verification");  // 身份验证弹窗标题
        put("label.realname", "姓名：", "Name:");                              // 姓名标签
        put("label.idcard", "身份证号：", "ID number:");                        // 身份证标签
        put("msg.identity.empty", "姓名与身份证号都不能为空！", "Name and ID number cannot be empty!");  // 身份输入为空
        put("msg.id.format", "身份证号格式不正确，请重新注册！", "Invalid ID number format!");  // 身份证格式错误
        put("msg.id.mismatch", "姓名与身份信息不符", "Name and identity do not match");  // 姓名与身份证不匹配
        put("msg.identity.file.missing", "身份信息库文件（Identity.txt）缺失，无法完成身份验证！", "Identity file (Identity.txt) is missing!");  // 身份库缺失
        put("msg.minor.time.block", "未成年人仅可在周五、周六、周日 20:00-21:00 登录！", "Minors may only log in on Fri/Sat/Sun 20:00-21:00!");  // 未成年时段限制
        put("user.type.adult", "成年用户（任意时段均可登录）", "Adult (can log in anytime)");  // 成年用户类型
        put("user.type.minor", "未成年用户（仅周五、周六、周日 20:00-21:00 可登录）", "Minor (Fri/Sat/Sun 20:00-21:00 only)");  // 未成年用户类型

        // ---------------- 游戏大厅 ----------------
        put("hall.title", "游戏大厅", "Game Hall");                            // 大厅窗口标题
        put("hall.id", "ID：%s", "ID: %s");                                   // 用户ID
        put("hall.honor", "荣誉", "Honor");                                    // 荣誉标签
        put("hall.points", "积分", "Points");                                  // 积分标签
        put("hall.guest", "游客", "Guest");                                    // 游客显示名
        put("nav.home", "首页", "Home");                                       // 底部导航：首页
        put("nav.store", "积分商城", "Store");                                 // 底部导航：商城
        put("nav.settings", "设置", "Settings");                               // 底部导航：设置
        put("honor.novice", "新手上路", "Novice");                             // 荣誉：新手
        put("honor.apprentice", "象棋学徒", "Apprentice");                     // 荣誉：学徒
        put("honor.skilled", "棋坛新秀", "Rising Star");                       // 荣誉：新秀
        put("honor.master", "棋艺大师", "Master");                             // 荣誉：大师

        // ---------------- 首页四个模块 ----------------
        put("home.welcome", "欢迎回来，%s", "Welcome back, %s");                // 首页欢迎语
        put("home.tip", "选择一种模式开始对局", "Pick a mode to start");        // 首页提示
        put("home.pvp", "人机对战", "vs Computer");                            // 人机对战
        put("home.pvp.desc", "与电脑对弈，随时开局", "Play the computer anytime");  // 人机对战说明
        put("home.friend", "与友对弈", "vs Friend");                          // 与友对弈
        put("home.friend.desc", "同一台设备两人轮流走棋", "Two players on one device");  // 与友对弈说明
        put("home.study", "自由打谱", "Free Study");                           // 自由打谱
        put("home.study.desc", "随意摆棋，研究棋局变化", "Set up pieces and study");  // 自由打谱说明
        put("msg.coming.soon", "%s：功能开发中，先为你打开对局界面", "%s: under construction, opening the board for now");  // 占位提示

        // ---------------- 自由打谱（摆谱） ----------------
        put("setup.title", "自由打谱", "Free Study");                          // 【新增】摆谱窗口标题
        put("setup.clear", "清空棋盘", "Clear Board");                         // 【新增】清空棋盘按钮
        put("setup.back", "返回大厅", "Back to Hall");                         // 【新增】返回大厅按钮
        put("setup.count", "已摆放 %d 枚", "%d pieces placed");                // 【新增】已摆放棋子数量
        put("setup.hint", "点托盘里的棋子，再点棋盘交叉点放置；点棋盘上的棋子可以再移动", "Tap a piece in the tray, then tap a board point; tap a placed piece to move it");  // 【新增】操作提示
        put("setup.undo", "撤回", "Undo");                                     // 【新增】撤回按钮：回退上一步落子/移动
        put("setup.confirm", "确认", "Confirm");                               // 【新增】确认按钮：以当前局面开始对局
        put("setup.nothingToUndo", "没有可以撤回的操作了", "Nothing to undo");  // 【新增】撤回栈为空时的提示
        put("setup.needGenerals", "红黑双方的将/帅都要摆到棋盘上才能开始对局", "Both generals must be placed on the board before starting");  // 【新增】确认前校验提示
        put("setup.load", "王者归来", "Load Save");                            // 【新增】王者归来按钮：读自由打谱自己的存档

        // ---------------- 积分商城 ----------------
        put("store.title", "积分商城", "Points Store");                        // 商城标题
        put("store.balance", "我的积分：%d", "My points: %d");                  // 积分余额
        put("store.cat.board", "棋盘背景", "Board Themes");                    // 分类：棋盘背景
        put("store.cat.piece", "棋子皮肤", "Piece Skins");                     // 分类：棋子皮肤
        put("store.cat.bgm", "配乐", "Music");                                // 分类：配乐
        put("store.cat.sfx", "音效", "Sound Effects");                         // 分类：音效
        put("store.cat.avatar", "头像", "Avatars");                            // 分类：头像
        put("store.buy", "兑换", "Buy");                                      // 兑换按钮
        put("store.equip", "装备", "Equip");                                  // 装备按钮
        put("store.equipped", "已装备", "Equipped");                           // 已装备状态
        put("store.owned", "已拥有", "Owned");                                // 已拥有状态
        put("store.free", "免费", "Free");                                    // 免费商品价格
        put("store.price", "%d 积分", "%d pts");                              // 价格显示
        put("store.not.enough", "积分不足，无法兑换！", "Not enough points!");   // 积分不足
        put("store.buy.ok", "兑换成功：%s", "Purchased: %s");                  // 兑换成功
        put("store.guest.tip", "游客模式不保存积分与装扮，登录后可正常兑换", "Guest mode does not save points or items");  // 游客提示

        // ---------------- 设置 ----------------
        put("settings.title", "设置", "Settings");                            // 设置标题
        put("settings.brightness", "页面亮度", "Brightness");                  // 亮度
        put("settings.volume", "音效音量", "Volume");                          // 音量
        put("settings.logout", "退出登录", "Log out");                         // 退出登录
        put("settings.logout.confirm", "确定退出登录并返回登录页面吗？", "Log out and return to the login page?");  // 退出确认
        put("settings.logout.title", "退出登录", "Log out");                   // 退出确认标题
        put("settings.logout.done", "已退出登录", "Logged out");                // 退出完成
        put("settings.tip", "调整后立即生效并自动保存", "Changes apply immediately and are saved");  // 设置提示

        // ---------------- 棋盘页 ----------------
        put("chess.title", "中国象棋", "Chinese Chess");                       // 棋盘窗口标题
        put("btn.newGame", "新游戏", "New");                                   // 新游戏
        put("btn.resign", "认输", "Resign");                                   // 认输
        put("btn.draw", "和棋", "Draw");                                       // 和棋
        put("btn.save", "失陪一下", "Save");                                   // 存档
        put("btn.load", "王者归来", "Load");                                   // 读档
        put("btn.logout", "退出登录", "Log out");                              // 退出登录
        put("btn.hall", "大厅", "Hall");                                       // 返回大厅
        put("btn.settings", "设置", "Settings");                               // 设置
        put("label.user", "用户", "User");                                     // 侧栏用户框标题
        put("label.state", "状态", "Status");                                  // 侧栏状态框标题
        put("label.moveLog", "走棋记录", "Move Log");                          // 侧栏棋谱框标题
        put("label.mode", "对局模式：%s", "Mode: %s");                         // 【新增】侧栏状态框显示当前对局模式
        put("label.currentUser", "当前用户：%s", "User: %s");                   // 当前用户显示
        put("guest.no.feature", "游客模式无法使用此功能", "Guest mode: feature unavailable");  // 游客提示
        put("status.turn.red", "当前回合：红方", "Turn: Red");                   // 侧栏回合：红
        put("status.turn.black", "当前回合：黑方", "Turn: Black");               // 侧栏回合：黑
        put("status.playing", "对局进行中", "Game in progress");                // 对局进行中
        put("status.check", "被将军，必须应将", "In check — must respond");      // 被将军
        put("status.redWin", "红方获胜", "Red wins");                          // 【新增】红方获胜
        put("status.blackWin", "黑方获胜", "Black wins");                      // 【新增】黑方获胜
        put("status.draw", "双方和棋", "Draw");                                // 【新增】和棋
        put("turn.red", "● 轮到红方走棋", "● Red to move");                     // 顶部回合：红
        put("turn.black", "● 轮到黑方走棋", "● Black to move");                 // 顶部回合：黑
        put("turn.over", "● %s", "● %s");                                     // 顶部回合：终局结果
        put("turn.check", " · 将军！", " · Check!");                           // 将军后缀
        put("lastMove.none", "尚无走棋", "No moves yet");                      // 尚无走棋
        put("lastMove.loaded", "已读档", "Position loaded");                   // 读档完成
        put("hint.default", "点击棋子走棋；点击提示点落子", "Click a piece, then a highlighted point");  // 默认提示
        put("hint.illegal", "这一步不合法，试试其他落点", "Illegal move, try another point");  // 非法走法
        put("hint.cannotMove", "这枚棋子现在不能移动", "This piece cannot move now");  // 无法移动
        put("hint.selected", "已选中 %s%s，点击合法落点走棋", "Selected %s%s — click a legal point");  // 选中提示
        put("hint.aiThinking", "电脑思考中…", "Computer is thinking…");         // 【新增】人机模式电脑思考提示
        put("hint.saved", "已保存到你的专属存档", "Saved to your personal slot");  // 存档提示
        put("hint.loaded", "已从存档恢复棋局", "Position restored from save");   // 读档提示
        put("msg.newGame.confirm", "确定重新开始一局吗？当前进度会丢失。", "Start a new game? Current progress will be lost.");  // 新游戏确认
        put("msg.newGame.title", "新游戏", "New Game");                        // 新游戏标题
        put("msg.resign.confirm", "%s确定认输吗？", "%s — resign?");            // 认输确认
        put("msg.resign.title", "认输", "Resign");                             // 认输标题
        put("msg.resign.done", "%s认输，%s！", "%s resigned — %s!");            // 认输结果
        put("msg.gameOver.title", "对局结束", "Game Over");                    // 终局标题
        put("msg.draw.confirm", "双方是否都同意和棋？", "Do both sides agree to a draw?");  // 和棋确认
        put("msg.draw.title", "求和", "Draw");                                 // 和棋标题
        put("msg.draw.done", "双方同意和棋，本局判和。", "Agreed — the game is a draw.");  // 和棋结果
        put("msg.save.ok", "存档成功！旧存档已被覆盖。", "Saved! The previous save was overwritten.");  // 存档成功
        put("msg.save.title", "存档", "Save");                                 // 存档标题
        put("msg.save.fail", "存档失败", "Save Failed");                        // 存档失败标题
        put("msg.load.ok", "读档成功！", "Loaded!");                           // 读档成功
        put("msg.load.title", "读档", "Load");                                 // 读档标题
        put("msg.load.fail", "读档失败", "Load Failed");                        // 读档失败标题
        put("msg.guest.noSave", "游客模式无法存档，请先登录！", "Guest mode cannot save. Please log in.");  // 游客不能存档
        put("msg.guest.noLoad", "游客模式无法读档，请先登录！", "Guest mode cannot load. Please log in.");  // 游客不能读档
        put("msg.cannotSave", "无法存档", "Cannot Save");                       // 无法存档标题
        put("msg.cannotLoad", "无法读档", "Cannot Load");                       // 无法读档标题

        // ---------------- 阵营与棋子名 ----------------
        put("side.red", "红方", "Red");                                        // 红方
        put("side.black", "黑方", "Black");                                    // 黑方
        put("move.capture", "吃", "captures");                                 // 棋谱里的“吃”

        PIECE_EN.put("帅", "King");      // 红帅
        PIECE_EN.put("将", "King");      // 黑将
        PIECE_EN.put("仕", "Advisor");   // 红仕
        PIECE_EN.put("士", "Advisor");   // 黑士
        PIECE_EN.put("相", "Elephant");  // 红相
        PIECE_EN.put("象", "Elephant");  // 黑象
        PIECE_EN.put("马", "Horse");     // 马
        PIECE_EN.put("车", "Rook");      // 车
        PIECE_EN.put("炮", "Cannon");    // 红炮
        PIECE_EN.put("砲", "Cannon");    // 黑砲
        PIECE_EN.put("兵", "Soldier");   // 红兵
        PIECE_EN.put("卒", "Soldier");   // 黑卒
    }

    private I18n() {  // 私有构造：工具类禁止实例化
    }

    /** 内部方法：往文案表里放一条中英文对照。 */
    private static void put(String key, String zh, String en) {  // 私有静态方法：登记一条文案
        TEXT.put(key, new String[]{zh, en});  // 数组下标 0=中文、1=英文，与 Lang 序号对应
    }

    /** 当前语言。 */
    public static Lang lang() {  // 公开静态方法：读取当前语言
        return current;          // 返回当前语言枚举
    }

    /** 当前是否为英文（界面里判断语序时用）。 */
    public static boolean isEn() {  // 公开静态方法：是否英文
        return current == Lang.EN;  // 直接比较枚举
    }

    /** 设置语言；语言有变化时通知所有监听器刷新界面。 */
    public static void setLang(Lang lang) {  // 公开静态方法：切换语言
        if (lang == null || lang == current) {  // 语言为空或没变化
            return;                             // 什么都不做
        }
        current = lang;                         // 更新全局语言
        fire();                                 // 通知所有注册过的窗口刷新文字
    }

    /** 在中英文之间切换（语言开关点击时调用）。 */
    public static void toggle() {  // 公开静态方法：中英互切
        setLang(current.other());  // 切换到另一种语言
    }

    /** 取文案（无参数版本）。 */
    public static String t(String key) {  // 公开静态方法：按键取当前语言文案
        String[] pair = TEXT.get(key);    // 从文案表取出中英文对照
        if (pair == null) {               // 键不存在（拼写错误或还没登记）
            return key;                   // 直接返回键名，方便发现遗漏
        }
        return pair[current.ordinal()];   // 按当前语言序号取值
    }

    /** 取文案并格式化占位符（%s/%d）。 */
    public static String t(String key, Object... args) {  // 公开静态方法：带参数的文案
        return String.format(t(key), args);               // 先取模板再用参数填充
    }

    /** 阵营名称翻译。 */
    public static String sideName(Side side) {  // 公开静态方法：阵营名
        return side == Side.RED ? t("side.red") : t("side.black");  // 红方/Red、黑方/Black
    }

    /** 棋子名翻译：中文界面原样返回，英文界面查映射表。 */
    public static String pieceName(String chineseName) {  // 公开静态方法：棋子名
        if (!isEn()) {                                    // 中文界面
            return chineseName;                           // 直接用中文名
        }
        return PIECE_EN.getOrDefault(chineseName, chineseName);  // 英文界面查表，查不到就保留原名
    }

    /** 【新增】对局状态的多语言描述（不改动 GameStatus 里写死的中文，只在显示层翻译）。 */
    public static String statusText(GameStatus status) {  // 公开静态方法：状态描述
        return switch (status) {                          // 按枚举分支取文案
            case PLAYING -> t("status.playing");          // 对局进行中
            case RED_WIN -> t("status.redWin");           // 红方获胜
            case BLACK_WIN -> t("status.blackWin");       // 黑方获胜
            case DRAW -> t("status.draw");                // 双方和棋
        };
    }

    /** 生成一步棋的多语言棋谱文字，例如 “Red Rook (9,0)→(9,4) captures Black Horse”。 */
    public static String moveText(Move move) {  // 公开静态方法：棋谱文字
        String base = sideName(move.piece().side()) + " " + pieceName(move.piece().name())  // 阵营 + 棋子名
                + " (" + move.from().row() + "," + move.from().col() + ")"                   // 起点坐标
                + "→(" + move.to().row() + "," + move.to().col() + ")";                      // 终点坐标
        if (move.isCapture()) {                                                             // 这一步是吃子
            base += " " + t("move.capture") + " " + sideName(move.captured().side())         // 追加“吃”字
                    + " " + pieceName(move.captured().name());                               // 追加被吃棋子名
        }
        return base;                                                                        // 返回完整棋谱文字
    }

    /** 注册语言切换监听器（窗口创建时调用）。 */
    public static void addListener(Runnable listener) {  // 公开静态方法：添加监听器
        if (listener != null && !LISTENERS.contains(listener)) {  // 非空且没重复注册
            LISTENERS.add(listener);                              // 加入列表
        }
    }

    /** 注销语言切换监听器（窗口销毁时可调用，当前实现依赖窗口自身判断是否可见）。 */
    public static void removeListener(Runnable listener) {  // 公开静态方法：移除监听器
        LISTENERS.remove(listener);                         // 从列表移除
    }

    /** 依次执行所有监听器；复制一份避免刷新过程中增删导致并发异常。 */
    private static void fire() {  // 私有静态方法：广播语言变化
        for (Runnable listener : new ArrayList<>(LISTENERS)) {  // 遍历监听器快照
            try {                                               // 单个窗口刷新失败不应影响其他窗口
                listener.run();                                 // 执行刷新
            } catch (RuntimeException ignored) {                // 捕获异常
                // 忽略单个监听器的异常，保证其余窗口继续刷新
            }
        }
    }
}
