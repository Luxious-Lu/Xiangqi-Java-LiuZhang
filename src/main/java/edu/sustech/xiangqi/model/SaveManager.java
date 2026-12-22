package edu.sustech.xiangqi.model;  // 声明本类所在的包：模型层，负责存档数据读写

import java.io.BufferedReader;    // 缓冲字符读流，用来按行读取存档文件
import java.io.BufferedWriter;    // 缓冲字符写流，用来按行写入存档文件
import java.io.File;              // 文件对象，用来判断存档文件是否存在
import java.io.FileReader;        // 文件字符读取流
import java.io.FileWriter;        // 文件字符写入流
import java.io.IOException;       // IO异常，文件读写出错时抛出
import java.util.ArrayList;       // 动态数组，读档时临时存放解析出来的棋子
import java.util.List;            // List接口，声明临时棋子列表的类型

// 【保留自原版】存档管理类：负责把棋盘局面保存到文件、从文件恢复局面
// 存档文件名与用户名绑定（save_用户名.txt），保证每个用户只能读写自己的存档
// 【合并适配】棋子类型改用新的统一棋子类（Rook/Horse/Cannon/Elephant/Advisor/General/Soldier），
// 且棋子红黑由 Side 枚举区分，因此存档里同时记录“类型名 + 阵营”
public class SaveManager {                    // 定义存档管理类

    private static final String HEADER = "XIANGQI_SAVE_V1";  // 存档文件头标记，用来识别文件是不是本程序的存档

    // ===================== 保存存档 =====================
    // 把当前棋盘局面写入该用户自己的存档文件，写之前会先覆盖旧存档
    // 返回值：null表示保存成功；非null字符串表示失败原因
    public static String save(Board board, String username) {  // 公开静态方法：保存指定棋盘到指定用户的存档（默认文件名）
        return save(board, username, null);                    // 【新增】转交带模式的重载，保持旧调用不变
    }

    // 【新增】按对局模式存档：自由打谱写独立文件，与“与友对弈/人机对战”的存档彻底隔离
    public static String save(Board board, String username, String mode) {  // 公开静态方法：带模式存档
        // try-with-resources：括号里的流用完会自动关闭，不用手动close
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getSaveFileName(username, mode), false))) {  // false=覆盖写，实现“新存档覆盖旧存档”
            writer.write(HEADER);      // 写入第一行：存档标识头，读档时靠它识别文件格式
            writer.newLine();          // 换行，进入下一行
            writer.write("user:" + username);  // 写入第二行：存档所属用户名，读档时校验是不是本人存档
            writer.newLine();          // 换行
            writer.write("turn:" + (board.isRedTurn() ? "red" : "black"));  // 写入第三行：当前轮到谁走棋（red红方/black黑方）
            writer.newLine();          // 换行

            int checksum = board.isRedTurn() ? 1 : 0;  // 校验和初始值：回合信息也计入校验和，防止人为篡改回合

            for (int row = 0; row < Board.ROWS; row++) {          // 遍历棋盘的每一行
                for (int col = 0; col < Board.COLS; col++) {      // 遍历棋盘的每一列
                    Piece piece = board.getPieceAt(row, col);     // 取出该位置的棋子
                    if (piece == null) {                          // 空位不需要保存
                        continue;                                 // 跳过空位，继续检查下一个位置
                    }
                    String type = piece.getClass().getSimpleName();  // 拿到棋子的类名（如Rook/Horse/Cannon），读档时靠类名还原棋子对象
                    String sideName = piece.side().name();        // 拿到棋子的阵营名（RED/BLACK），区分红黑两个同名棋子
                    writer.write("piece:" + row + "," + col + "," + type + "," + sideName);  // 写入一个棋子：行,列,类型,阵营
                    writer.newLine();                                 // 换行
                    checksum += row * 100 + col * 10 + type.hashCode() + sideName.hashCode();  // 把该棋子的坐标、类型、阵营都累加进校验和
                }
            }

            writer.write("checksum:" + checksum);  // 最后一行写入校验和，读档时重新计算并对比，检测文件是否被人为破坏
            writer.newLine();                      // 换行
            writer.flush();                        // 把缓冲区里剩余的数据真正刷到磁盘文件中
            return null;                           // 返回null表示保存成功
        } catch (IOException e) {                  // 捕获文件写入过程中的一切IO异常
            return "存档失败：写入文件出错！";        // 返回失败原因，由界面弹窗提示，程序不会崩溃
        }
    }

    // ===================== 读取存档 =====================
    // 从该用户自己的存档文件恢复棋盘局面
    // 返回值：null表示读取成功；非null字符串表示失败原因（无存档/文件损坏/不是本人存档）
    public static String load(Board board, String username) {  // 公开静态方法：把指定用户的存档恢复到指定棋盘（默认文件名）
        return load(board, username, null);                    // 【新增】转交带模式的重载，保持旧调用不变
    }

    // 【新增】按对局模式读档：自由打谱只读自己的文件，绝不触碰对弈存档
    public static String load(Board board, String username, String mode) {  // 公开静态方法：带模式读档
        File file = new File(getSaveFileName(username, mode));  // 根据用户名与模式拼出对应存档文件
        if (!file.exists()) {                 // 如果文件不存在，说明这个用户从来没存过档
            return "当前用户还没有存档！";     // 返回提示信息，不报错不崩溃
        }

        List<String> lines = new ArrayList<>();  // 用列表存放读出来的每一行，方便整体校验后再修改棋盘
        // try-with-resources：读完自动关闭文件流
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {  // 打开存档文件开始读取
            String line;                                    // 临时存放当前读到的一行
            while ((line = reader.readLine()) != null) {    // 一行一行往下读，读到文件末尾readLine返回null
                line = line.trim();                         // 去掉首尾空白字符
                if (!line.isEmpty()) {                      // 跳过空行
                    lines.add(line);                        // 把有效行加入列表
                }
            }
        } catch (IOException e) {               // 捕获读取异常（如文件被占用）
            return "读档失败：读取文件出错！";   // 返回失败原因，程序不崩溃
        }

        // ---------- 第一步：整体格式校验，全部通过后才允许改动棋盘 ----------
        if (lines.size() < 3) {                       // 一份合法存档至少有：文件头、用户行、回合行
            return "存档文件已损坏（内容不完整）！";   // 行数太少，判定为损坏
        }
        if (!HEADER.equals(lines.get(0))) {           // 第一行必须等于存档标识头
            return "存档文件已损坏（文件头错误）！";   // 文件头不对，可能是别的文件或被篡改
        }

        String userLine = lines.get(1);                       // 取出第二行：用户行
        if (!userLine.startsWith("user:")) {                  // 必须以"user:"开头
            return "存档文件已损坏（用户信息格式错误）！";     // 格式不对判定损坏
        }
        String fileUser = userLine.substring(5);              // 截取出存档里记录的用户名
        if (!fileUser.equals(username)) {                     // 存档里的用户名必须等于当前登录用户
            return "该存档不属于当前用户，无法读取！";         // 保证“用户只能读取自己的存档”
        }

        String turnLine = lines.get(2);                       // 取出第三行：回合行
        if (!turnLine.startsWith("turn:")) {                  // 必须以"turn:"开头
            return "存档文件已损坏（回合信息格式错误）！";     // 格式不对判定损坏
        }
        String turnText = turnLine.substring(5);              // 截取出回合内容：red 或 black
        boolean redTurn;                                      // 准备保存解析出来的回合标记
        if ("red".equals(turnText)) {                         // 内容是red
            redTurn = true;                                   // 轮到红方
        } else if ("black".equals(turnText)) {                // 内容是black
            redTurn = false;                                  // 轮到黑方
        } else {                                              // 既不是red也不是black
            return "存档文件已损坏（回合信息非法）！";         // 回合内容被篡改，判定损坏
        }

        // ---------- 第二步：解析所有棋子行和校验和行，先放到临时列表 ----------
        List<int[]> positionList = new ArrayList<>();    // 临时存放每个棋子的行、列
        List<String> typeList = new ArrayList<>();       // 临时存放每个棋子的类型名
        List<String> sideList = new ArrayList<>();       // 【新增】临时存放每个棋子的阵营名
        int checksum = redTurn ? 1 : 0;                  // 按存档里的回合重新累加校验和，算法与保存时完全一致
        int fileChecksum = Integer.MIN_VALUE;            // 存档文件中记录的校验和，先给一个不可能出现的初始值
        boolean hasChecksumLine = false;                 // 标记文件中是否真的存在校验和行

        for (int i = 3; i < lines.size(); i++) {         // 从第4行开始，逐行解析棋子和校验和
            String line = lines.get(i);                  // 取出当前行
            if (line.startsWith("checksum:")) {          // 如果是校验和行
                try {                                                 // 数字解析可能失败，用try包住
                    fileChecksum = Integer.parseInt(line.substring(9));  // 截取出数字部分并转成整数
                    hasChecksumLine = true;                           // 标记找到了校验和行
                } catch (NumberFormatException e) {                   // 校验和不是数字，被篡改过
                    return "存档文件已损坏（校验和格式错误）！";       // 判定损坏
                }
                continue;                                 // 校验和行处理完，继续下一行
            }
            if (!line.startsWith("piece:")) {             // 既不是棋子行也不是校验和行
                return "存档文件已损坏（出现无法识别的内容）！";  // 有多余内容，判定损坏
            }
            String[] parts = line.substring(6).split(",");  // 去掉"piece:"前缀后按逗号切分：行,列,类型,阵营
            if (parts.length != 4) {                        // 【适配】必须恰好4段（原版3段，现在加阵营）
                return "存档文件已损坏（棋子信息格式错误）！"; // 段数不对，判定损坏
            }
            int row;                                        // 棋子行号
            int col;                                        // 棋子列号
            try {                                           // 数字解析可能失败，用try包住
                row = Integer.parseInt(parts[0].trim());    // 第1段转成行号整数
                col = Integer.parseInt(parts[1].trim());    // 第2段转成列号整数
            } catch (NumberFormatException e) {             // 行或列不是数字
                return "存档文件已损坏（棋子坐标不是数字）！"; // 判定损坏
            }
            if (row < 0 || row >= Board.ROWS || col < 0 || col >= Board.COLS) {  // 坐标必须在棋盘范围内
                return "存档文件已损坏（棋子坐标超出棋盘）！";  // 越界，判定损坏
            }
            String type = parts[2].trim();                  // 第3段是棋子类型名
            String sideName = parts[3].trim();              // 【适配】第4段是棋子阵营名
            if (createPieceByType(type, sideName) == null) {  // 类型名和阵营必须是程序认识的棋子（合并后新增阵营校验）
                return "存档文件已损坏（未知的棋子类型/阵营）！";  // 不认识的类型，判定损坏
            }
            for (int[] pos : positionList) {                // 遍历已解析出的棋子，检查坐标是否重复
                if (pos[0] == row && pos[1] == col) {       // 两个棋子不能占同一个格子
                    return "存档文件已损坏（棋子位置重复）！"; // 位置冲突，判定损坏
                }
            }
            positionList.add(new int[]{row, col});          // 校验通过，坐标加入临时列表
            typeList.add(type);                             // 类型名加入临时列表
            sideList.add(sideName);                         // 【新增】阵营名加入临时列表
            checksum += row * 100 + col * 10 + type.hashCode() + sideName.hashCode();  // 与保存时相同的算法累加校验和
        }

        // ---------- 第三步：校验和比对，发现人为篡改 ----------
        if (!hasChecksumLine) {                        // 文件里根本没有校验和行
            return "存档文件已损坏（缺少校验和）！";    // 判定损坏
        }
        if (fileChecksum != checksum) {                // 文件记录的校验和 ≠ 按内容重新算出的校验和
            return "存档文件已损坏（校验失败，内容可能被修改）！";  // 内容被人为改动过，判定损坏
        }

        // ---------- 第四步：全部校验通过，才真正修改棋盘 ----------
        board.clearPieces();                                        // 先清空棋盘上的所有旧棋子
        for (int i = 0; i < positionList.size(); i++) {             // 遍历临时列表里解析出的每个棋子
            int[] pos = positionList.get(i);                        // 取出坐标
            Piece piece = createPieceByType(typeList.get(i), sideList.get(i));  // 按类型名和阵营创建出真正的棋子对象
            board.setPieceAt(pos[0], pos[1], piece);                // 把棋子放到棋盘对应位置
        }
        board.setRedTurn(redTurn);                                  // 恢复存档时记录的回合（轮到谁走）
        board.markLoaded();                                         // 【新增】重置对局状态，保证从存档继续正常对局
        return null;                                                // 返回null表示读档成功
    }

    // ===================== 私有工具方法 =====================

    private static String getSaveFileName(String username) {  // 私有方法：根据用户名生成专属存档文件名（默认文件名）
        return getSaveFileName(username, null);               // 【新增】转交带模式的重载
    }

    // 【新增】按模式拼文件名：自由打谱写 save_用户名_study.txt，其它模式仍是 save_用户名.txt
    private static String getSaveFileName(String username, String mode) {  // 私有方法：用户名 + 模式 → 文件名
        if ("study".equals(mode)) {                           // 自由打谱用独立文件，绝不覆盖对弈存档
            return "save_" + username + "_study.txt";         // 文件名形如 save_张三_study.txt
        }
        return "save_" + username + ".txt";                   // 文件名形如 save_张三.txt，与友对弈/人机对战/旧存档沿用
    }

    private static Piece createPieceByType(String type, String sideName) {  // 私有方法：按“类型名+阵营”创建对应棋子（白名单方式，安全可靠）
        Side side;                                              // 准备一个阵营变量
        if ("RED".equals(sideName)) {                           // 阵营名是RED
            side = Side.RED;                                    // 设为红方
        } else if ("BLACK".equals(sideName)) {                  // 阵营名是BLACK
            side = Side.BLACK;                                  // 设为黑方
        } else {                                                // 阵营名既不是RED也不是BLACK
            return null;                                        // 无法识别，返回null由调用方判定损坏
        }
        switch (type) {                                         // 对类型名进行分支匹配
            case "Rook":                                        // 车
                return new Rook(side);                          // 创建指定阵营的车
            case "Horse":                                       // 马
                return new Horse(side);                         // 创建指定阵营的马
            case "Cannon":                                      // 炮
                return new Cannon(side);                        // 创建指定阵营的炮
            case "Elephant":                                    // 象/相
                return new Elephant(side);                      // 创建指定阵营的象
            case "Advisor":                                     // 士/仕
                return new Advisor(side);                       // 创建指定阵营的士
            case "General":                                     // 将/帅
                return new General(side);                       // 创建指定阵营的将
            case "Soldier":                                     // 兵/卒
                return new Soldier(side);                       // 创建指定阵营的兵
            default:                                            // 其他所有不认识的类型名
                return null;                                    // 返回null，由调用方判定存档损坏
        }
    }
}