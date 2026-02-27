package com.example.sudoku.utils;

import com.example.sudoku.model.Action;
import java.util.Stack;

/**
 * ActionHistory - 操作历史管理
 *
 * 文档出处：[DS-2.7] ActionHistory 类
 * 所属层级：工具层（com.example.sudoku.utils）
 */
public class ActionHistory {
    private Stack<Action> history;

    public ActionHistory() {
        this.history = new Stack<>();
    }

    // 添加操作记录
    public void push(Action action) {
        if (action != null) {
            history.push(action);
            // [DS-9.3] 限制历史记录数量，防止内存占用过大
            if (history.size() > Constants.MAX_HISTORY_SIZE) {
                history.remove(0);
            }
        }
    }

    // 弹出最近一次操作
    public Action pop() {
        if (!history.isEmpty()) {
            return history.pop();
        }
        return null;
    }

    // 检查是否有可撤回的操作
    public boolean canUndo() {
        return !history.isEmpty();
    }

    // 清空历史记录
    public void clear() {
        history.clear();
    }

    // 获取历史记录数量
    public int size() {
        return history.size();
    }

    // 获取历史记录栈（用于序列化）
    public Stack<Action> getHistory() {
        return history;
    }

    // 设置历史记录栈（用于反序列化）
    public void setHistory(Stack<Action> history) {
        this.history = history != null ? history : new Stack<>();
    }
}
