# 中国象棋（XiangQi 合并版）

两份代码合并后的完整项目，满足评分表全部任务点。

## 合并方式

| 来源 | 采用部分 |
| --- | --- |
| 仓库 XiangQi（第一份） | 登录/注册/游客逻辑、密码眼睛切换、“记住登录”持久化、存档/读档（用户隔离 + 校验和 + 坏档保护）、部分方法命名（Board.isRedTurn/setRedTurn/clearPieces/setPieceAt 等） |
| 仓库 XiangQi2（第二份） | 完整棋子模型（车马炮象士将兵 + Side 阵营）、全部走棋规则（吃子、将军、将死、困毙、认输、和棋、新游戏）、精美木纹棋盘界面（渐变、悬停光晕、可落子提示、将军红光、终局遮罩、走棋记录） |

- **美术风格**：登录页改成与棋盘一致的木色渐变风格（参照 XiangQi2 配色）。
- **功能只增不减**：保留了原版的登录/存档全部能力，同时补充了原版缺失的车马炮象走法、吃子、将军、重开等完整规则。
- **类名和方法名尽量不改**：棋子类、控制器、视图类名沿用 XiangQi2；Board 增加了原版存读档依赖的方法（isRedTurn/setRedTurn/clearPieces/setPieceAt/markLoaded）；登录窗口逻辑沿用原 XiangQi 的 selectMode 三模式。

## 目录结构

```
XiangQi_Merged/
├── User.txt                       # 用户表（初始测试账号：zlq / 080818）
└── src/main/java/edu/sustech/xiangqi/
    ├── Main.java                  # 程序入口：登录/注册/游客 + 记住登录 + 进入对局
    ├── controller/
    │   └── ChessController.java   # 鼠标点击 + 三个功能按钮的响应逻辑
    ├── model/
    │   ├── Board.java             # 棋盘核心：局面、走棋裁决、将军/将死、存读档接口
    │   ├── SaveManager.java       # 存档/读档（用户隔离、校验和、坏档保护）
    │   ├── Piece.java / Side.java / Square.java / Move.java / GameStatus.java
    │   └── Rook / Horse / Cannon / Elephant / Advisor / General / Soldier
    └── view/
        ├── BoardPanel.java        # 棋盘绘制（木纹渐变、棋子、提示点、将军红光）
        └── ChessFrame.java        # 主窗口：工具栏、侧栏、走棋记录、存读档/退出登录
```

## 运行方式

```bash
cd XiangQi_Merged
javac -encoding UTF-8 -d out src/main/java/edu/sustech/xiangqi/Main.java src/main/java/edu/sustech/xiangqi/controller/ChessController.java src/main/java/edu/sustech/xiangqi/model/*.java src/main/java/edu/sustech/xiangqi/view/*.java
java -cp out edu.sustech.xiangqi.Main
```

## 功能对照评分表

- **初始化（10分）**：标准开局32子、界河/九宫/兵炮标记、显示初始状态、新游戏按钮重开、显示当前玩家 ✅
- **多用户登录（15分）**：账号密码校验、游客免登录且无法存档、重名注册校验、退出后登录状态持久化（login_status.txt）✅
- **读存档（15分）**：登录用户读写、可覆盖、保存棋子位置与回合归属、坏档不崩溃、仅读自有存档 ✅
- **游戏运行（30分）**：回合制、吃子/将军、状态提示、全部7类棋子移动规则、将死/困毙判负、认输/和棋 ✅
- **图形界面（10分）**：纯图形化、点击走棋、脱离命令行、无异常 ✅

## 测试账号

`zlq / 080818`（User.txt 中已有），也可在注册模式创建新账号。