package com.example.sudoku.game;

import com.example.sudoku.model.DifficultyLevel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * SudokuGenerator - 数独谜题生成器（保证唯一解）
 *
 * 文档出处：[DS-3.3] SudokuGenerator
 * 所属层级：业务逻辑层（com.example.sudoku.game）
 */
public class SudokuGenerator {
    private SudokuSolver solver;
    private SudokuValidator validator;
    private Random random;

    public SudokuGenerator() {
        this.solver = new SudokuSolver();
        this.validator = new SudokuValidator();
        this.random = new Random();
    }

    /**
     * [DS-3.3.1] 生成指定难度的数独谜题
     * @param difficulty 难度级别
     * @return 包含谜题和答案的数组 [puzzle, solution]
     */
    public int[][][] generate(DifficultyLevel difficulty) {
        // 1. 生成完整的已解数独
        int[][] solution = generateFullBoard();

        // 2. 挖空生成谜题
        int[][] puzzle = createPuzzle(solution, difficulty.getHoles());

        return new int[][][] { puzzle, solution };
    }

    /**
     * [DS-3.3.2] 生成完整的已解数独
     */
    private int[][] generateFullBoard() {
        int[][] board = new int[9][9];

        // 填充对角线上的三个 3x3 宫格（它们互不影响）
        fillDiagonalBoxes(board);

        // 使用求解器填充剩余格子
        solver.solve(board);

        return board;
    }

    /**
     * 填充对角线上的三个 3x3 宫格
     */
    private void fillDiagonalBoxes(int[][] board) {
        for (int box = 0; box < 9; box += 3) {
            fillBox(board, box, box);
        }
    }

    /**
     * 填充指定的 3x3 宫格
     */
    private void fillBox(int[][] board, int startRow, int startCol) {
        List<Integer> numbers = new ArrayList<>();
        for (int i = 1; i <= 9; i++) {
            numbers.add(i);
        }
        Collections.shuffle(numbers, random);

        int index = 0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                board[startRow + row][startCol + col] = numbers.get(index++);
            }
        }
    }

    /**
     * [DS-3.3.3] 从完整数独中挖空生成谜题（保证唯一解）
     */
    private int[][] createPuzzle(int[][] solution, int holes) {
        int[][] puzzle = copyBoard(solution);

        // 创建所有位置的列表
        List<int[]> positions = new ArrayList<>();
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                positions.add(new int[] { row, col });
            }
        }
        Collections.shuffle(positions, random);

        // 尝试挖空
        int removed = 0;
        for (int[] pos : positions) {
            if (removed >= holes) {
                break;
            }

            int row = pos[0];
            int col = pos[1];
            int backup = puzzle[row][col];

            // 尝试移除这个数字
            puzzle[row][col] = 0;

            // 检查是否仍有唯一解
            if (!validator.hasUniqueSolution(puzzle)) {
                // 恢复数字
                puzzle[row][col] = backup;
            } else {
                removed++;
            }
        }

        return puzzle;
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
