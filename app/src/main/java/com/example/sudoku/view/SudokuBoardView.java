package com.example.sudoku.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import androidx.core.content.ContextCompat;
import com.example.sudoku.R;
import com.example.sudoku.model.Cell;
import com.example.sudoku.model.SudokuBoard;
import java.util.Set;

/**
 * SudokuBoardView - 自定义 View，棋盘绘制与触摸事件
 *
 * 文档出处：[DS-5.1] SudokuBoardView
 * 所属层级：视图层（com.example.sudoku.view）
 */
public class SudokuBoardView extends View {
    private SudokuBoard board;
    private boolean[][] highlightCells;
    private int selectedRow = -1;
    private int selectedCol = -1;

    private float cellSize;
    private float boardLeft;
    private float boardTop;

    private Paint linePaintThin;
    private Paint linePaintThick;
    private Paint cellPaintSelected;
    private Paint cellPaintRelated;
    private Paint cellPaintSameNumber;
    private Paint cellPaintConflict;
    private Paint textPaintFixed;
    private Paint textPaintUser;
    private Paint textPaintNote;
    private Paint textPaintConflict;

    private OnCellSelectedListener listener;

    public interface OnCellSelectedListener {
        void onCellSelected(int row, int col);
    }

    public SudokuBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // 初始化画笔
        linePaintThin = new Paint();
        linePaintThin.setColor(ContextCompat.getColor(getContext(), R.color.board_line_thin));
        linePaintThin.setStrokeWidth(getResources().getDimension(R.dimen.board_line_thin));

        linePaintThick = new Paint();
        linePaintThick.setColor(ContextCompat.getColor(getContext(), R.color.board_line_thick));
        linePaintThick.setStrokeWidth(getResources().getDimension(R.dimen.board_line_thick));

        cellPaintSelected = new Paint();
        cellPaintSelected.setColor(ContextCompat.getColor(getContext(), R.color.cell_selected));

        cellPaintRelated = new Paint();
        cellPaintRelated.setColor(ContextCompat.getColor(getContext(), R.color.cell_related));

        cellPaintSameNumber = new Paint();
        cellPaintSameNumber.setColor(ContextCompat.getColor(getContext(), R.color.cell_same_number));

        cellPaintConflict = new Paint();
        cellPaintConflict.setColor(ContextCompat.getColor(getContext(), R.color.cell_conflict));

        textPaintFixed = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaintFixed.setColor(ContextCompat.getColor(getContext(), R.color.text_fixed));
        textPaintFixed.setTextSize(getResources().getDimension(R.dimen.text_size_cell));
        textPaintFixed.setTextAlign(Paint.Align.CENTER);

        textPaintUser = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaintUser.setColor(ContextCompat.getColor(getContext(), R.color.text_user));
        textPaintUser.setTextSize(getResources().getDimension(R.dimen.text_size_cell));
        textPaintUser.setTextAlign(Paint.Align.CENTER);

        textPaintNote = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaintNote.setColor(ContextCompat.getColor(getContext(), R.color.text_note));
        textPaintNote.setTextSize(getResources().getDimension(R.dimen.text_size_note));
        textPaintNote.setTextAlign(Paint.Align.CENTER);

        textPaintConflict = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaintConflict.setColor(ContextCompat.getColor(getContext(), R.color.text_conflict));
        textPaintConflict.setTextSize(getResources().getDimension(R.dimen.text_size_cell));
        textPaintConflict.setTextAlign(Paint.Align.CENTER);

        highlightCells = new boolean[9][9];
    }

    /**
     * [DS-5.1.1] 自定义 onMeasure 保证棋盘正方形
     */
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int size = Math.min(getMeasuredWidth(), getMeasuredHeight());
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float padding = getResources().getDimension(R.dimen.board_padding);
        float boardSize = Math.min(w, h) - 2 * padding;
        cellSize = boardSize / 9f;
        boardLeft = (w - boardSize) / 2f;
        boardTop = (h - boardSize) / 2f;
    }

    /**
     * [DS-5.1.2] 绘制棋盘
     */
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (board == null) {
            return;
        }

        // 1. 绘制背景高亮
        drawHighlights(canvas);

        // 2. 绘制网格线
        drawGrid(canvas);

        // 3. 绘制数字
        drawNumbers(canvas);
    }

    /**
     * 绘制高亮背景
     */
    private void drawHighlights(Canvas canvas) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                float left = boardLeft + col * cellSize;
                float top = boardTop + row * cellSize;

                // 选中格子
                if (row == selectedRow && col == selectedCol) {
                    canvas.drawRect(left, top, left + cellSize, top + cellSize, cellPaintSelected);
                }
                // 关联区域高亮
                else if (highlightCells[row][col]) {
                    canvas.drawRect(left, top, left + cellSize, top + cellSize, cellPaintRelated);
                }
            }
        }

        // 相同数字高亮
        if (selectedRow >= 0 && selectedCol >= 0) {
            Cell selectedCell = board.getCell(selectedRow, selectedCol);
            if (selectedCell != null && selectedCell.getValue() > 0) {
                int value = selectedCell.getValue();
                for (int row = 0; row < 9; row++) {
                    for (int col = 0; col < 9; col++) {
                        Cell cell = board.getCell(row, col);
                        if (cell != null && cell.getValue() == value) {
                            float left = boardLeft + col * cellSize;
                            float top = boardTop + row * cellSize;
                            canvas.drawRect(left, top, left + cellSize, top + cellSize, cellPaintSameNumber);
                        }
                    }
                }
            }
        }
    }

    /**
     * 绘制网格线
     */
    private void drawGrid(Canvas canvas) {
        for (int i = 0; i <= 9; i++) {
            Paint paint = (i % 3 == 0) ? linePaintThick : linePaintThin;

            // 垂直线
            float x = boardLeft + i * cellSize;
            canvas.drawLine(x, boardTop, x, boardTop + 9 * cellSize, paint);

            // 水平线
            float y = boardTop + i * cellSize;
            canvas.drawLine(boardLeft, y, boardLeft + 9 * cellSize, y, paint);
        }
    }

    /**
     * 绘制数字
     */
    private void drawNumbers(Canvas canvas) {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                Cell cell = board.getCell(row, col);
                if (cell == null) {
                    continue;
                }

                float centerX = boardLeft + col * cellSize + cellSize / 2f;
                float centerY = boardTop + row * cellSize + cellSize / 2f;

                // 绘制正式填数
                if (cell.getValue() > 0) {
                    Paint paint = cell.isFixed() ? textPaintFixed : textPaintUser;
                    Rect bounds = new Rect();
                    paint.getTextBounds(String.valueOf(cell.getValue()), 0, 1, bounds);
                    float textY = centerY + bounds.height() / 2f;
                    canvas.drawText(String.valueOf(cell.getValue()), centerX, textY, paint);
                }
                // 绘制候选数
                else {
                    Set<Integer> notes = cell.getNotes();
                    if (!notes.isEmpty()) {
                        drawNotes(canvas, notes, row, col);
                    }
                }
            }
        }
    }

    /**
     * [DS-5.1.3] 绘制候选数（三个一行）
     */
    private void drawNotes(Canvas canvas, Set<Integer> notes, int row, int col) {
        float left = boardLeft + col * cellSize;
        float top = boardTop + row * cellSize;
        float noteSize = cellSize / 3f;

        for (int note : notes) {
            int noteRow = (note - 1) / 3;
            int noteCol = (note - 1) % 3;
            float x = left + noteCol * noteSize + noteSize / 2f;
            float y = top + noteRow * noteSize + noteSize / 2f;

            Rect bounds = new Rect();
            textPaintNote.getTextBounds(String.valueOf(note), 0, 1, bounds);
            float textY = y + bounds.height() / 2f;
            canvas.drawText(String.valueOf(note), x, textY, textPaintNote);
        }
    }

    /**
     * [DS-5.1.4] 触摸事件处理
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            float x = event.getX();
            float y = event.getY();

            // 计算点击的格子
            int col = (int) ((x - boardLeft) / cellSize);
            int row = (int) ((y - boardTop) / cellSize);

            if (row >= 0 && row < 9 && col >= 0 && col < 9) {
                selectedRow = row;
                selectedCol = col;
                if (listener != null) {
                    listener.onCellSelected(row, col);
                }
                invalidate();
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    // Setters
    public void setBoard(SudokuBoard board) {
        this.board = board;
        invalidate();
    }

    public void setHighlightCells(boolean[][] highlightCells) {
        this.highlightCells = highlightCells;
        invalidate();
    }

    public void setSelectedCell(int row, int col) {
        this.selectedRow = row;
        this.selectedCol = col;
        invalidate();
    }

    public void setOnCellSelectedListener(OnCellSelectedListener listener) {
        this.listener = listener;
    }
}
