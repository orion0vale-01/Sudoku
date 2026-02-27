package com.example.sudoku.ui;

import android.content.Context;
import android.widget.Button;
import com.example.sudoku.R;
import com.example.sudoku.game.GameManager;
import com.example.sudoku.model.DifficultyLevel;
import com.example.sudoku.model.GameState;
import com.example.sudoku.utils.ActionHistory;
import com.example.sudoku.storage.GameStorage;
import com.example.sudoku.view.NumberPadView;
import com.example.sudoku.view.SudokuBoardView;

/**
 * GameUIController - UI 逻辑中枢，连接视图层与业务逻辑层
 *
 * 文档出处：[DS-1.3.4] GameUIController
 * 所属层级：UI 层（com.example.sudoku.ui）
 */
public class GameUIController {
    private Context context;
    private GameManager gameManager;
    private GameStorage gameStorage;

    private SudokuBoardView boardView;
    private NumberPadView numberPadView;

    private Button btnNewGame;
    private Button btnRestart;
    private Button btnUndo;
    private Button btnClear;
    private Button btnCheck;

    private Button btnDifficultyBeginner;
    private Button btnDifficultyEasy;
    private Button btnDifficultyMedium;
    private Button btnDifficultyHard;
    private Button btnDifficultyExpert;

    private DifficultyLevel currentDifficulty;

    public GameUIController(Context context) {
        this.context = context;
        this.gameManager = new GameManager();
        this.gameStorage = new GameStorage(context);
        this.currentDifficulty = DifficultyLevel.BEGINNER;
    }

    /**
     * 初始化视图引用
     */
    public void initViews(
            SudokuBoardView boardView,
            NumberPadView numberPadView,
            Button btnNewGame,
            Button btnRestart,
            Button btnUndo,
            Button btnClear,
            Button btnCheck,
            Button btnDifficultyBeginner,
            Button btnDifficultyEasy,
            Button btnDifficultyMedium,
            Button btnDifficultyHard,
            Button btnDifficultyExpert
    ) {
        this.boardView = boardView;
        this.numberPadView = numberPadView;
        this.btnNewGame = btnNewGame;
        this.btnRestart = btnRestart;
        this.btnUndo = btnUndo;
        this.btnClear = btnClear;
        this.btnCheck = btnCheck;
        this.btnDifficultyBeginner = btnDifficultyBeginner;
        this.btnDifficultyEasy = btnDifficultyEasy;
        this.btnDifficultyMedium = btnDifficultyMedium;
        this.btnDifficultyHard = btnDifficultyHard;
        this.btnDifficultyExpert = btnDifficultyExpert;

        setupListeners();
        updateDifficultyButtons();
    }

    /**
     * 设置监听器
     */
    private void setupListeners() {
        // 棋盘点击
        boardView.setOnCellSelectedListener((row, col) -> {
            gameManager.selectCell(row, col);
            updateBoard();
        });

        // 数字键盘点击
        numberPadView.setOnNumberSelectedListener(number -> {
            gameManager.inputNumber(number);
            updateBoard();
            checkAutoComplete();
        });

        // 新游戏按钮
        btnNewGame.setOnClickListener(v -> {
            if (gameManager.getGameState().getBoard().isFilled()) {
                startNewGame();
            } else {
                DialogHelper.showNewGameDialog(context, this::startNewGame);
            }
        });

        // 重新开始按钮
        btnRestart.setOnClickListener(v -> {
            gameManager.restartGame();
            updateBoard();
        });

        // 撤回按钮
        btnUndo.setOnClickListener(v -> {
            gameManager.undo();
            updateBoard();
        });

        // 清除按钮
        btnClear.setOnClickListener(v -> {
            gameManager.clearCell();
            updateBoard();
        });

        // 检查按钮
        btnCheck.setOnClickListener(v -> {
            int errorCount = gameManager.checkAnswer();
            DialogHelper.showCheckResultDialog(context, errorCount);
        });

        // 难度按钮
        btnDifficultyBeginner.setOnClickListener(v -> changeDifficulty(DifficultyLevel.BEGINNER));
        btnDifficultyEasy.setOnClickListener(v -> changeDifficulty(DifficultyLevel.EASY));
        btnDifficultyMedium.setOnClickListener(v -> changeDifficulty(DifficultyLevel.MEDIUM));
        btnDifficultyHard.setOnClickListener(v -> changeDifficulty(DifficultyLevel.HARD));
        btnDifficultyExpert.setOnClickListener(v -> changeDifficulty(DifficultyLevel.EXPERT));
    }

    /**
     * 开始新游戏
     */
    private void startNewGame() {
        gameManager.startNewGame(currentDifficulty);
        updateBoard();
        saveGame();
    }

    /**
     * 切换难度
     */
    private void changeDifficulty(DifficultyLevel difficulty) {
        if (currentDifficulty != difficulty) {
            currentDifficulty = difficulty;
            updateDifficultyButtons();
            DialogHelper.showNewGameDialog(context, this::startNewGame);
        }
    }

    /**
     * 更新难度按钮状态
     */
    private void updateDifficultyButtons() {
        btnDifficultyBeginner.setEnabled(currentDifficulty != DifficultyLevel.BEGINNER);
        btnDifficultyEasy.setEnabled(currentDifficulty != DifficultyLevel.EASY);
        btnDifficultyMedium.setEnabled(currentDifficulty != DifficultyLevel.MEDIUM);
        btnDifficultyHard.setEnabled(currentDifficulty != DifficultyLevel.HARD);
        btnDifficultyExpert.setEnabled(currentDifficulty != DifficultyLevel.EXPERT);
    }

    /**
     * 更新棋盘显示
     */
    private void updateBoard() {
        boardView.setBoard(gameManager.getGameState().getBoard());
        boardView.setHighlightCells(gameManager.getHighlightCells());
        boardView.setSelectedCell(
                gameManager.getGameState().getSelectedRow(),
                gameManager.getGameState().getSelectedCol()
        );
        boardView.invalidate();
    }

    /**
     * 检查是否自动完成
     */
    private void checkAutoComplete() {
        if (gameManager.getGameState().getBoard().isFilled()) {
            boolean isCorrect = gameManager.isGameComplete();
            if (isCorrect) {
                String difficulty = gameManager.getGameState().getDifficulty().getDisplayName();
                DialogHelper.showWinDialog(context, difficulty);
            } else {
                DialogHelper.showErrorDialog(context);
            }
        }
    }

    /**
     * 保存游戏
     */
    public void saveGame() {
        gameStorage.saveGameState(gameManager.getGameState());
        gameStorage.saveActionHistory(gameManager.getActionHistory());
    }

    /**
     * 加载游戏
     */
    public void loadGame() {
        if (gameStorage.hasSavedGame()) {
            GameState state = gameStorage.loadGameState();
            ActionHistory history = gameStorage.loadActionHistory();
            gameManager.setGameState(state);
            gameManager.setActionHistory(history);
            currentDifficulty = gameManager.getGameState().getDifficulty();
            updateDifficultyButtons();
            updateBoard();
        } else {
            // 首次启动，默认生成入门难度游戏
            startNewGame();
        }
    }

    /**
     * 处理数字输入（键盘）
     */
    public void handleNumberInput(int number) {
        gameManager.inputNumber(number);
        updateBoard();
        checkAutoComplete();
        saveGame();
    }

    /**
     * 处理清除（键盘）
     */
    public void handleClear() {
        gameManager.clearCell();
        updateBoard();
        saveGame();
    }

    /**
     * 处理撤回（键盘）
     */
    public void handleUndo() {
        gameManager.undo();
        updateBoard();
        saveGame();
    }

    /**
     * 处理方向键移动
     */
    public void handleArrowKey(int rowDelta, int colDelta) {
        int currentRow = gameManager.getGameState().getSelectedRow();
        int currentCol = gameManager.getGameState().getSelectedCol();

        // 如果没有选中格子，默认选中中心格子
        if (currentRow < 0 || currentCol < 0) {
            gameManager.selectCell(4, 4);
        } else {
            int newRow = Math.max(0, Math.min(8, currentRow + rowDelta));
            int newCol = Math.max(0, Math.min(8, currentCol + colDelta));
            gameManager.selectCell(newRow, newCol);
        }
        updateBoard();
    }

    public GameManager getGameManager() {
        return gameManager;
    }
}
