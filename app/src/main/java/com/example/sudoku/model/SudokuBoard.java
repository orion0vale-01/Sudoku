package com.example.sudoku.model;

/**
 * SudokuBoard - 数独棋盘数据模型
 *
 * 文档出处：[DS-2.2] SudokuBoard 类
 * 所属层级：数据模型层（com.example.sudoku.model）
 */
public class SudokuBoard {
    private Cell[][] cells;  // 9x9 格子数组

    public SudokuBoard() {
        cells = new Cell[9][9];
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                cells[row][col] = new Cell(row, col);
            }
        }
    }

    // 获取指定格子
    public Cell getCell(int row, int col) {
        if (row >= 0 && row < 9 && col >= 0 && col < 9) {
            return cells[row][col];
        }
        return null;
    }

    // 获取整行
    public Cell[] getRow(int row) {
        if (row >= 0 && row < 9) {
            return cells[row];
        }
        return new Cell[0];
    }

    // 获取整列
    public Cell[] getCol(int col) {
        if (col >= 0 && col < 9) {
            Cell[] column = new Cell[9];
            for (int row = 0; row < 9; row++) {
                column[row] = cells[row][col];
            }
            return column;
        }
        return new Cell[0];
    }

    // [DS-2.2] 获取指定宫格的所有格子
    public Cell[] getBox(int boxIndex) {
        if (boxIndex < 0 || boxIndex >= 9) {
            return new Cell[0];
        }
        Cell[] box = new Cell[9];
        int startRow = (boxIndex / 3) * 3;
        int startCol = (boxIndex % 3) * 3;
        int index = 0;
        for (int row = startRow; row < startRow + 3; row++) {
            for (int col = startCol; col < startCol + 3; col++) {
                box[index++] = cells[row][col];
            }
        }
        return box;
    }

    // 设置格子值
    public void setCellValue(int row, int col, int value) {
        Cell cell = getCell(row, col);
        if (cell != null) {
            cell.setValue(value);
        }
    }

    // 清空所有非固定格子
    public void clearUserInput() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (!cells[row][col].isFixed()) {
                    cells[row][col].clear();
                }
            }
        }
    }

    // 检查棋盘是否已填满（所有格子都有正式填数）
    public boolean isFilled() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (cells[row][col].getValue() == 0) {
                    return false;
                }
            }
        }
        return true;
    }

    // 深拷贝
    public SudokuBoard copy() {
        SudokuBoard board = new SudokuBoard();
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                board.cells[row][col] = this.cells[row][col].copy();
            }
        }
        return board;
    }

    // 转换为二维数组（用于算法处理）
    public int[][] toArray() {
        int[][] array = new int[9][9];
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                array[row][col] = cells[row][col].getValue();
            }
        }
        return array;
    }

    // 从二维数组加载
    public void fromArray(int[][] array) {
        if (array == null || array.length != 9) {
            return;
        }
        for (int row = 0; row < 9; row++) {
            if (array[row].length != 9) {
                continue;
            }
            for (int col = 0; col < 9; col++) {
                cells[row][col].setValue(array[row][col]);
            }
        }
    }
}
