package com.example.sudoku.utils;

/**
 * Constants - 全局常量定义
 *
 * 文档出处：[DS-2.6] Constants 类
 * 所属层级：工具层（com.example.sudoku.utils）
 */
public class Constants {
    // 棋盘尺寸
    public static final int BOARD_SIZE = 9;
    public static final int BOX_SIZE = 3;

    // SharedPreferences 键名
    public static final String PREF_NAME = "sudoku_prefs";
    public static final String KEY_GAME_STATE = "game_state";
    public static final String KEY_ACTION_HISTORY = "action_history";

    // 操作历史限制
    public static final int MAX_HISTORY_SIZE = 100;

    // 性能约束 [DS-9]
    public static final int MAX_GENERATION_TIME_MS = 200;
    public static final int MAX_DRAW_TIME_MS = 16;
    public static final int MAX_RESPONSE_TIME_MS = 50;
    public static final int MAX_STORAGE_TIME_MS = 100;

    private Constants() {
        // 防止实例化
    }
}
