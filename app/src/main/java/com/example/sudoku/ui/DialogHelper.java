package com.example.sudoku.ui;

import android.app.AlertDialog;
import android.content.Context;
import com.example.sudoku.R;

/**
 * DialogHelper - 统一弹窗管理
 *
 * 文档出处：[DS-1.3.5] DialogHelper
 * 所属层级：UI 层（com.example.sudoku.ui）
 */
public class DialogHelper {

    /**
     * 显示新游戏确认对话框
     */
    public static void showNewGameDialog(Context context, Runnable onConfirm) {
        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.dialog_new_game_title))
                .setMessage(context.getString(R.string.dialog_new_game_message))
                .setPositiveButton(context.getString(R.string.dialog_confirm), (dialog, which) -> {
                    if (onConfirm != null) {
                        onConfirm.run();
                    }
                })
                .setNegativeButton(context.getString(R.string.dialog_cancel), null)
                .show();
    }

    /**
     * 显示胜利对话框
     */
    public static void showWinDialog(Context context, String difficulty) {
        String message = String.format(context.getString(R.string.dialog_win_message), difficulty);
        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.dialog_win_title))
                .setMessage(message)
                .setPositiveButton(context.getString(R.string.dialog_confirm), null)
                .show();
    }

    /**
     * 显示错误提示对话框
     */
    public static void showErrorDialog(Context context) {
        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.dialog_error_title))
                .setMessage(context.getString(R.string.dialog_error_message))
                .setPositiveButton(context.getString(R.string.dialog_confirm), null)
                .show();
    }

    /**
     * 显示检查结果对话框
     */
    public static void showCheckResultDialog(Context context, int errorCount) {
        String message;
        if (errorCount == 0) {
            message = context.getString(R.string.dialog_check_no_error);
        } else {
            message = String.format(context.getString(R.string.dialog_check_has_error), errorCount);
        }

        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.dialog_check_title))
                .setMessage(message)
                .setPositiveButton(context.getString(R.string.dialog_confirm), null)
                .show();
    }
}
