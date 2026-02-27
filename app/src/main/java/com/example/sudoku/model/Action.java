package com.example.sudoku.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Action - 操作记录，用于撤回功能
 *
 * 文档出处：[DS-2.4] Action 类
 * 所属层级：数据模型层（com.example.sudoku.model）
 */
public class Action {
    public enum Type {
        SET_VALUE,      // 设置正式填数
        ADD_NOTE,       // 添加候选数
        REMOVE_NOTE,    // 移除候选数
        CLEAR_CELL      // 清空格子
    }

    private Type type;
    private int row;
    private int col;
    private int oldValue;
    private int newValue;
    private Set<Integer> oldNotes;
    private Set<Integer> newNotes;

    // 构造函数：设置正式填数
    public static Action setValue(int row, int col, int oldValue, int newValue) {
        Action action = new Action();
        action.type = Type.SET_VALUE;
        action.row = row;
        action.col = col;
        action.oldValue = oldValue;
        action.newValue = newValue;
        return action;
    }

    // 构造函数：添加候选数
    public static Action addNote(int row, int col, int note, Set<Integer> oldNotes) {
        Action action = new Action();
        action.type = Type.ADD_NOTE;
        action.row = row;
        action.col = col;
        action.newValue = note;
        action.oldNotes = new HashSet<>(oldNotes);
        return action;
    }

    // 构造函数：移除候选数
    public static Action removeNote(int row, int col, int note, Set<Integer> oldNotes) {
        Action action = new Action();
        action.type = Type.REMOVE_NOTE;
        action.row = row;
        action.col = col;
        action.newValue = note;
        action.oldNotes = new HashSet<>(oldNotes);
        return action;
    }

    // 构造函数：清空格子
    public static Action clearCell(int row, int col, int oldValue, Set<Integer> oldNotes) {
        Action action = new Action();
        action.type = Type.CLEAR_CELL;
        action.row = row;
        action.col = col;
        action.oldValue = oldValue;
        action.oldNotes = new HashSet<>(oldNotes);
        return action;
    }

    // Getters
    public Type getType() {
        return type;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getOldValue() {
        return oldValue;
    }

    public int getNewValue() {
        return newValue;
    }

    public Set<Integer> getOldNotes() {
        return oldNotes != null ? new HashSet<>(oldNotes) : new HashSet<>();
    }

    public Set<Integer> getNewNotes() {
        return newNotes != null ? new HashSet<>(newNotes) : new HashSet<>();
    }
}
