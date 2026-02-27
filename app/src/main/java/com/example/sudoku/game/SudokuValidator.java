package com.example.sudoku.game;

/**
 * SudokuValidator - 数独唯一解验证器
 *
 * 文档出处：[DS-3.2] SudokuValidator
 * 所属层级：业务逻辑层（com.example.sudoku.game）
 */
public class SudokuValidator {
    private SudokuSolver solver;
    private int solutionCount;

    public SudokuValidator() {
        this.solver = new SudokuSolver();
    }

    /**
     * [DS-3.2.1] 验证数独是否有唯一解
     * @param board 9x9 数独数组
     * @return true 表示有唯一解，false 表示无解或多解
     */
    public boolean hasUniqueSolution(int[][] board) {
        solutionCount = 0;
        int[][] copy = copyBoard(board);
        countSolutions(copy, 2);  // 只需要找到 2 个解即可判断
        return solutionCount == 1;
    }

    /**
     * [DS-3.2.2] 计算解的数量（限制最大搜索数量）
     */
    private void countSolutions(int[][] board, int maxCount) {
        if (solutionCount >= maxCount) {
            return;  // 已找到足够多的解，提前终止
        }

        // 找到第一个空格
        int row = -1, col = -1;
        boolean found = false;
        for (int r = 0; r < 9 && !found; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    row = r;
                    col = c;
                    found = true;
                    break;
                }
            }
        }

        // 如果没有空格，说明找到一个解
        if (!found) {
            solutionCount++;
            return;
        }

        // 尝试填入 1-9
        for (int num = 1; num <= 9; num++) {
            if (solver.isValid(board, row, col, num)) {
                board[row][col] = num;
                countSolutions(board, maxCount);
                board[row][col] = 0;  // 回溯

                if (solutionCount >= maxCount) {
                    return;  // 提前终止
                }
            }
        }
    }

    /**
     * 检查当前棋盘是否正确（与答案对比）
     * @param board 当前棋盘
     * @param solution 答案棋盘
     * @return 错误数量
     */
    public int countErrors(int[][] board, int[][] solution) {
        int errors = 0;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (board[row][col] != 0 && board[row][col] != solution[row][col]) {
                    errors++;
                }
            }
        }
        return errors;
    }

    /**
     * 检查棋盘是否完全正确
     */
    public boolean isCorrect(int[][] board, int[][] solution) {
        return countErrors(board, solution) == 0;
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
