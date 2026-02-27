package com.example.sudoku.ui;

import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.sudoku.R;
import com.example.sudoku.view.NumberPadView;
import com.example.sudoku.view.SudokuBoardView;

/**
 * MainActivity - Activity 生命周期管理、键盘事件捕获
 *
 * 文档出处：[DS-1.3.3] MainActivity
 * 所属层级：UI 层（com.example.sudoku.ui）
 */
public class MainActivity extends AppCompatActivity {
    private GameUIController uiController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化 UI 控制器
        uiController = new GameUIController(this);

        // 获取视图引用
        SudokuBoardView boardView = findViewById(R.id.sudoku_board);
        NumberPadView numberPadView = findViewById(R.id.number_pad);
        Button btnNewGame = findViewById(R.id.btn_new_game);
        Button btnRestart = findViewById(R.id.btn_restart);
        Button btnUndo = findViewById(R.id.btn_undo);
        Button btnClear = findViewById(R.id.btn_clear);
        Button btnCheck = findViewById(R.id.btn_check);
        Button btnDifficultyBeginner = findViewById(R.id.btn_difficulty_beginner);
        Button btnDifficultyEasy = findViewById(R.id.btn_difficulty_easy);
        Button btnDifficultyMedium = findViewById(R.id.btn_difficulty_medium);
        Button btnDifficultyHard = findViewById(R.id.btn_difficulty_hard);
        Button btnDifficultyExpert = findViewById(R.id.btn_difficulty_expert);

        // 初始化视图
        uiController.initViews(
                boardView,
                numberPadView,
                btnNewGame,
                btnRestart,
                btnUndo,
                btnClear,
                btnCheck,
                btnDifficultyBeginner,
                btnDifficultyEasy,
                btnDifficultyMedium,
                btnDifficultyHard,
                btnDifficultyExpert
        );

        // 加载或开始游戏
        uiController.loadGame();
    }

    /**
     * [DS-1.3.3] 键盘事件处理
     */
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // 数字键 1-9
        if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_9) {
            int number = keyCode - KeyEvent.KEYCODE_0;
            uiController.handleNumberInput(number);
            return true;
        }

        // 小键盘数字键
        if (keyCode >= KeyEvent.KEYCODE_NUMPAD_1 && keyCode <= KeyEvent.KEYCODE_NUMPAD_9) {
            int number = keyCode - KeyEvent.KEYCODE_NUMPAD_0;
            uiController.handleNumberInput(number);
            return true;
        }

        // 删除键
        if (keyCode == KeyEvent.KEYCODE_DEL || keyCode == KeyEvent.KEYCODE_FORWARD_DEL) {
            uiController.handleClear();
            return true;
        }

        // 方向键
        if (keyCode == KeyEvent.KEYCODE_DPAD_UP) {
            uiController.handleArrowKey(-1, 0);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
            uiController.handleArrowKey(1, 0);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            uiController.handleArrowKey(0, -1);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            uiController.handleArrowKey(0, 1);
            return true;
        }

        // Ctrl+Z 撤回
        if (keyCode == KeyEvent.KEYCODE_Z && event.isCtrlPressed()) {
            uiController.handleUndo();
            return true;
        }

        return super.onKeyDown(keyCode, event);
    }

    /**
     * [DS-1.3.3] 生命周期：暂停时保存游戏
     */
    @Override
    protected void onPause() {
        super.onPause();
        uiController.saveGame();
    }

    /**
     * [DS-1.3.3] 生命周期：恢复时加载游戏
     */
    @Override
    protected void onResume() {
        super.onResume();
        // 游戏已在 onCreate 中加载，这里不需要重复加载
    }
}
