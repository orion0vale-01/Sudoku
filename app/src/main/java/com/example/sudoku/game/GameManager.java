package com.example.sudoku.game;

import com.example.sudoku.model.*;
import com.example.sudoku.utils.ActionHistory;
import java.util.Set;

/**
 * GameManager - 游戏核心管理器，所有 Cell/Board 修改的唯一入口
 *
 * 文档出处：[DS-1.3.6] GameManager
 * 所属层级：业务逻辑层（com.example.sudoku.game）
 */
public class GameManager {
    private GameState gameState;
    private ActionHistory actionHistory;
    private SudokuGenerator generator;
    private SudokuValidator validator;
    private boolean[][] highlightCells;  // 高亮标记 [DS-5.2.3]

    public GameManager() {
        this.gameState = new GameState();
        this.actionHistory = new ActionHistory();
        this.generator = new SudokuGenerator();
        this.validator = new SudokuValidator();
        this.highlightCells = new boolean[9][9];
    }

    /**
     * [DS-1.3.6] 开始新游戏
     */
    public void startNewGame(DifficultyLevel difficulty) {
        // 生成新谜题
        int[][][] result = generator.generate(difficulty);
        int[][] puzzle = result[0];
        int[][] solution = result[1];

        // 创建新游戏状态
        gameState = new GameState();
        gameState.setDifficulty(difficulty);
        gameState.setStartTime(System.currentTimeMillis());

        // 加载谜题
        SudokuBoard board = gameState.getBoard();
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                Cell cell = board.getCell(row, col);
                if (puzzle[row][col] != 0) {
                    cell.setValue(puzzle[row][col]);
                    cell.setFixed(true);
                }
            }
        }

        // 加载答案
        gameState.getSolution().fromArray(solution);

        // 清空历史记录
        actionHistory.clear();

        // 清空高亮
        clearHighlight();
    }

    /**
     * [DS-1.3.6] 重新开始当前游戏
     */
    public void restartGame() {
        gameState.getBoard().clearUserInput();
        actionHistory.clear();
        gameState.clearSelection();
        clearHighlight();
    }

    /**
     * [DS-1.3.6] 选中格子
     */
    public void selectCell(int row, int col) {
        if (row >= 0 && row < 9 && col >= 0 && col < 9) {
            gameState.setSelectedCell(row, col);
            updateHighlight();
        }
    }

    /**
     * [DS-1.3.6] 取消选中
     */
    public void clearSelection() {
        gameState.clearSelection();
        clearHighlight();
    }

    /**
     * [DS-2.1] 智能填数：输入数字到选中格子
     * - 空格 + 输入数字 → 正式填数
     * - 已有正式填数 + 输入相同数字 → 清空
     * - 已有正式填数 + 输入不同数字 → 两个数字都变为候选数
     * - 已有候选数 + 输入数字 → 添加/移除候选数
     */
    public void inputNumber(int number) {
        if (!gameState.hasSelection() || number < 1 || number > 9) {
            return;
        }

        Cell cell = gameState.getSelectedCell();
        if (cell == null || cell.isFixed()) {
            return;  // 固定格子不可修改
        }

        int row = cell.getRow();
        int col = cell.getCol();

        // 情况 1：空格 + 输入数字 → 正式填数
        if (cell.getValue() == 0 && cell.getNotes().isEmpty()) {
            Action action = Action.setValue(row, col, 0, number);
            actionHistory.push(action);
            cell.setValue(number);
            autoRemoveNotes(row, col, number);  // [P1] 自动清除候选数
        }
        // 情况 2：已有正式填数 + 输入相同数字 → 清空
        else if (cell.getValue() == number) {
            Action action = Action.clearCell(row, col, cell.getValue(), cell.getNotes());
            actionHistory.push(action);
            cell.clear();
        }
        // 情况 3：已有正式填数 + 输入不同数字 → 两个数字都变为候选数
        else if (cell.getValue() > 0) {
            Set<Integer> oldNotes = cell.getNotes();
            Action action = Action.setValue(row, col, cell.getValue(), 0);
            actionHistory.push(action);

            int oldValue = cell.getValue();
            cell.setValue(0);
            cell.addNote(oldValue);
            cell.addNote(number);
        }
        // 情况 4：已有候选数 + 输入数字 → 添加/移除候选数
        else if (cell.getValue() == 0 && !cell.getNotes().isEmpty()) {
            if (cell.hasNote(number)) {
                Action action = Action.removeNote(row, col, number, cell.getNotes());
                actionHistory.push(action);
                cell.removeNote(number);

                // 如果只剩一个候选数，自动转为正式填数
                if (cell.getNotes().size() == 1) {
                    int lastNote = cell.getNotes().iterator().next();
                    cell.clearNotes();
                    cell.setValue(lastNote);
                    autoRemoveNotes(row, col, lastNote);
                }
            } else {
                Action action = Action.addNote(row, col, number, cell.getNotes());
                actionHistory.push(action);
                cell.addNote(number);
            }
        }

        updateHighlight();
    }

    /**
     * [P1] 自动清除候选数：填入正式数字后，同行/列/宫的同值候选数自动移除
     */
    private void autoRemoveNotes(int row, int col, int number) {
        SudokuBoard board = gameState.getBoard();

        // 清除同行
        for (int c = 0; c < 9; c++) {
            if (c != col) {
                board.getCell(row, c).removeNote(number);
            }
        }

        // 清除同列
        for (int r = 0; r < 9; r++) {
            if (r != row) {
                board.getCell(r, col).removeNote(number);
            }
        }

        // 清除同宫
        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                if (r != row || c != col) {
                    board.getCell(r, c).removeNote(number);
                }
            }
        }
    }

    /**
     * [DS-1.3.6] 清除选中格子
     */
    public void clearCell() {
        if (!gameState.hasSelection()) {
            return;
        }

        Cell cell = gameState.getSelectedCell();
        if (cell == null || cell.isFixed()) {
            return;
        }

        Action action = Action.clearCell(cell.getRow(), cell.getCol(), cell.getValue(), cell.getNotes());
        actionHistory.push(action);
        cell.clear();
        updateHighlight();
    }

    /**
     * [DS-1.3.6] 撤回操作
     */
    public void undo() {
        Action action = actionHistory.pop();
        if (action == null) {
            return;
        }

        Cell cell = gameState.getBoard().getCell(action.getRow(), action.getCol());
        if (cell == null || cell.isFixed()) {
            return;
        }

        switch (action.getType()) {
            case SET_VALUE:
                cell.setValue(action.getOldValue());
                break;
            case ADD_NOTE:
                cell.clearNotes();
                for (int note : action.getOldNotes()) {
                    cell.addNote(note);
                }
                break;
            case REMOVE_NOTE:
                cell.clearNotes();
                for (int note : action.getOldNotes()) {
                    cell.addNote(note);
                }
                break;
            case CLEAR_CELL:
                cell.setValue(action.getOldValue());
                cell.clearNotes();
                for (int note : action.getOldNotes()) {
                    cell.addNote(note);
                }
                break;
        }

        updateHighlight();
    }

    /**
     * [DS-1.3.6] 检查答案
     * @return 错误数量
     */
    public int checkAnswer() {
        int[][] board = gameState.getBoard().toArray();
        int[][] solution = gameState.getSolution().toArray();
        return validator.countErrors(board, solution);
    }

    /**
     * [DS-1.3.6] 检查是否完成游戏
     */
    public boolean isGameComplete() {
        if (!gameState.getBoard().isFilled()) {
            return false;
        }
        return checkAnswer() == 0;
    }

    /**
     * [DS-5.2.3] 更新高亮状态
     */
    private void updateHighlight() {
        clearHighlight();

        if (!gameState.hasSelection()) {
            return;
        }

        int selectedRow = gameState.getSelectedRow();
        int selectedCol = gameState.getSelectedCol();
        Cell selectedCell = gameState.getSelectedCell();

        if (selectedCell == null) {
            return;
        }

        // 高亮同行、同列、同宫
        for (int i = 0; i < 9; i++) {
            highlightCells[selectedRow][i] = true;  // 同行
            highlightCells[i][selectedCol] = true;  // 同列
        }

        // 同宫
        int boxRow = (selectedRow / 3) * 3;
        int boxCol = (selectedCol / 3) * 3;
        for (int r = boxRow; r < boxRow + 3; r++) {
            for (int c = boxCol; c < boxCol + 3; c++) {
                highlightCells[r][c] = true;
            }
        }
    }

    /**
     * 清空高亮
     */
    private void clearHighlight() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                highlightCells[row][col] = false;
            }
        }
    }

    // Getters
    public GameState getGameState() {
        return gameState;
    }

    public ActionHistory getActionHistory() {
        return actionHistory;
    }

    public boolean[][] getHighlightCells() {
        return highlightCells;
    }

    public boolean canUndo() {
        return actionHistory.canUndo();
    }

    // Setters (用于恢复游戏状态)
    public void setGameState(GameState gameState) {
        this.gameState = gameState;
        updateHighlight();
    }

    public void setActionHistory(ActionHistory actionHistory) {
        this.actionHistory = actionHistory;
    }
}
