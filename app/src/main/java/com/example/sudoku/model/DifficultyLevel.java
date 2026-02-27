package com.example.sudoku.model;

/**
 * DifficultyLevel - 难度级别枚举
 *
 * 文档出处：[DS-2.5] DifficultyLevel 枚举
 * 所属层级：工具层（com.example.sudoku.model）
 */
public enum DifficultyLevel {
    BEGINNER("入门", 40),    // 40 个挖空
    EASY("简单", 45),        // 45 个挖空
    MEDIUM("中等", 50),      // 50 个挖空
    HARD("困难", 55),        // 55 个挖空
    EXPERT("专家", 60);      // 60 个挖空

    private final String displayName;
    private final int holes;

    DifficultyLevel(String displayName, int holes) {
        this.displayName = displayName;
        this.holes = holes;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getHoles() {
        return holes;
    }

    // 根据显示名称获取难度级别
    public static DifficultyLevel fromDisplayName(String displayName) {
        for (DifficultyLevel level : values()) {
            if (level.displayName.equals(displayName)) {
                return level;
            }
        }
        return BEGINNER;
    }
}
