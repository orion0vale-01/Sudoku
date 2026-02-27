package com.example.sudoku.model;

import java.util.HashSet;
import java.util.Set;

/**
 * Cell - 数独格子数据模型
 *
 * 文档出处：[DS-2.1] Cell 类
 * 所属层级：数据模型层（com.example.sudoku.model）
 */
public class Cell {
    private int row;              // 行索引 [0-8]
    private int col;              // 列索引 [0-8]
    private int value;            // 正式填数 [0-9]，0 表示空
    private Set<Integer> notes;   // 候选数集合 [1-9]
    private boolean isFixed;      // 是否为谜题初始固定数字

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
        this.value = 0;
        this.notes = new HashSet<>();
        this.isFixed = false;
    }

    // Getters
    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getValue() {
        return value;
    }

    public Set<Integer> getNotes() {
        return new HashSet<>(notes);
    }

    public boolean isFixed() {
        return isFixed;
    }

    // Setters
    public void setValue(int value) {
        if (!isFixed && value >= 0 && value <= 9) {
            this.value = value;
        }
    }

    public void setFixed(boolean fixed) {
        this.isFixed = fixed;
    }

    // [DS-2.1] 候选数操作
    public void addNote(int number) {
        if (!isFixed && number >= 1 && number <= 9) {
            notes.add(number);
        }
    }

    public void removeNote(int number) {
        if (!isFixed) {
            notes.remove(number);
        }
    }

    public void clearNotes() {
        if (!isFixed) {
            notes.clear();
        }
    }

    public boolean hasNote(int number) {
        return notes.contains(number);
    }

    // [DS-2.1] 清空格子（保留固定属性）
    public void clear() {
        if (!isFixed) {
            this.value = 0;
            this.notes.clear();
        }
    }

    // 获取宫格索引 [0-8]
    public int getBox() {
        return (row / 3) * 3 + (col / 3);
    }

    // 深拷贝
    public Cell copy() {
        Cell cell = new Cell(row, col);
        cell.value = this.value;
        cell.notes = new HashSet<>(this.notes);
        cell.isFixed = this.isFixed;
        return cell;
    }
}
