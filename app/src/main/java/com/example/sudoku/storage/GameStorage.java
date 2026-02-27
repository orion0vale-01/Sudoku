package com.example.sudoku.storage;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.sudoku.model.GameState;
import com.example.sudoku.utils.ActionHistory;
import com.example.sudoku.utils.Constants;
import com.google.gson.Gson;

/**
 * GameStorage - 游戏状态持久化（SharedPreferences + Gson）
 *
 * 文档出处：[DS-6] 持久化设计
 * 所属层级：持久化层（com.example.sudoku.storage）
 */
public class GameStorage {
    private SharedPreferences prefs;
    private Gson gson;

    public GameStorage(Context context) {
        this.prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }

    /**
     * [DS-6.2] 保存游戏状态
     */
    public boolean saveGameState(GameState gameState) {
        try {
            String json = gson.toJson(gameState);
            return prefs.edit()
                    .putString(Constants.KEY_GAME_STATE, json)
                    .commit();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * [DS-6.2] 加载游戏状态
     */
    public GameState loadGameState() {
        try {
            String json = prefs.getString(Constants.KEY_GAME_STATE, null);
            if (json != null) {
                return gson.fromJson(json, GameState.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * [DS-6.2] 保存操作历史
     */
    public boolean saveActionHistory(ActionHistory history) {
        try {
            String json = gson.toJson(history);
            return prefs.edit()
                    .putString(Constants.KEY_ACTION_HISTORY, json)
                    .commit();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * [DS-6.2] 加载操作历史
     */
    public ActionHistory loadActionHistory() {
        try {
            String json = prefs.getString(Constants.KEY_ACTION_HISTORY, null);
            if (json != null) {
                return gson.fromJson(json, ActionHistory.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ActionHistory();
    }

    /**
     * [DS-6.2] 检查是否有存档
     */
    public boolean hasSavedGame() {
        return prefs.contains(Constants.KEY_GAME_STATE);
    }

    /**
     * [DS-6.2] 清除所有存档
     */
    public boolean clearAll() {
        return prefs.edit().clear().commit();
    }
}
