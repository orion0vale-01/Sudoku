package com.example.sudoku.game;

/**
 * SudokuSolver - 数独求解器（回溯算法）
 *
 * 文档出处：[DS-3.1] SudokuSolver
 * 所属层级：业务逻辑层（com.example.sudoku.game）
 */
public class SudokuSolver {

    /**
     * 求解数独谜题
     * @param board 9x9 数独数组，0 表示空格
     * @return 是否成功求解
     */
    public boolean solve(int[][] board) {
        return solveBacktrack(board);
    }

    /**
     * [DS-3.1.1] 回溯算法求解
     */
    private boolean solveBacktrack(int[][] board) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (board[row][col] == 0) {
                    // 尝试填入 1-9
                    for (int num = 1; num <= 9; num++) {
                        if (isValid(board, row, col, num)) {
                            board[row][col] = num;

                            // 递归求解
                            if (solveBacktrack(board)) {
                                return true;
                            }

                            // 回溯
                            board[row][col] = 0;
                        }
                    }
                    return false;  // 无解
                }
            }
        }
        return true;  // 所有格子都已填满
    }

    /**
     * [DS-3.1.2] 检查在指定位置填入数字是否合法
     */
    public boolean isValid(int[][] board, int row, int col, int num) {
        // 检查行
        for (int c = 0; c < 9; c++) {
            if (board[row][c] == num) {
                return false;
            }
        }

        // 检查列
        for (int r = 0; r < 9; r++) {
            if (board[r][col] == num) {
                return false;
            }
        }

        // 检查 3x3 宫格
        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                if (board[r][c] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * 获取数独的一个解（如果存在）
     * @param board 原始数独数组
     * @return 解的副本，如果无解返回 null
     */
    public int[][] getSolution(int[][] board) {
        int[][] copy = copyBoard(board);
        if (solve(copy)) {
            return copy;
        }
        return null;
    }

    /**
     * 复制棋盘
     */
    private int[][] copyBoard(int[][] board) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(board[i], 0, copy[i], 0, 9);
        }
        return copy;
    }
}
