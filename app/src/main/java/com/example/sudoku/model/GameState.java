package com.example.sudoku.model;

/**
 * GameState - 游戏状态数据模型
 *
 * 文档出处：[DS-2.3] GameState 类
 * 所属层级：数据模型层（com.example.sudoku.model）
 */
public class GameState {
    private SudokuBoard board;           // 当前棋盘状态
    private SudokuBoard solution;        // 答案棋盘
    private DifficultyLevel difficulty;  // 难度级别
    private long startTime;              // 游戏开始时间戳
    private int selectedRow;             // 当前选中格子行 [-1 表示未选中]
    private int selectedCol;             // 当前选中格子列 [-1 表示未选中]

    public GameState() {
        this.board = new SudokuBoard();
        this.solution = new SudokuBoard();
        this.difficulty = DifficultyLevel.BEGINNER;
        this.startTime = System.currentTimeMillis();
        this.selectedRow = -1;
        this.selectedCol = -1;
    }

    // Getters
    public SudokuBoard getBoard() {
        return board;
    }

    public SudokuBoard getSolution() {
        return solution;
    }

    public DifficultyLevel getDifficulty() {
        return difficulty;
    }

    public long getStartTime() {
        return startTime;
    }

    public int getSelectedRow() {
        return selectedRow;
    }

    public int getSelectedCol() {
        return selectedCol;
    }

    // Setters
    public void setBoard(SudokuBoard board) {
        this.board = board;
    }

    public void setSolution(SudokuBoard solution) {
        this.solution = solution;
    }

    public void setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setSelectedCell(int row, int col) {
        this.selectedRow = row;
        this.selectedCol = col;
    }

    public void clearSelection() {
        this.selectedRow = -1;
        this.selectedCol = -1;
    }

    // 检查是否有选中格子
    public boolean hasSelection() {
        return selectedRow >= 0 && selectedRow < 9 && selectedCol >= 0 && selectedCol < 9;
    }

    // 获取当前选中的格子
    public Cell getSelectedCell() {
        if (hasSelection()) {
            return board.getCell(selectedRow, selectedCol);
        }
        return null;
    }
}
