package com.example.sudoku.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import androidx.core.content.ContextCompat;
import com.example.sudoku.R;

/**
 * NumberPadView - 数字键盘（GridLayout + 9 个 Button）
 *
 * 文档出处：[DS-5.2] NumberPadView
 * 所属层级：视图层（com.example.sudoku.view）
 */
public class NumberPadView extends GridLayout {
    private OnNumberSelectedListener listener;

    public interface OnNumberSelectedListener {
        void onNumberSelected(int number);
    }

    public NumberPadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // 设置 GridLayout 为 3x3
        setColumnCount(3);
        setRowCount(3);

        // 创建 9 个数字按钮
        for (int i = 1; i <= 9; i++) {
            Button button = createNumberButton(i);
            addView(button);
        }
    }

    /**
     * 创建数字按钮
     */
    private Button createNumberButton(int number) {
        Button button = new Button(getContext());
        button.setText(String.valueOf(number));
        button.setTextSize(getResources().getDimension(R.dimen.text_size_button) / getResources().getDisplayMetrics().scaledDensity);
        button.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.button_normal));

        // 设置布局参数
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = 0;
        params.height = (int) getResources().getDimension(R.dimen.button_height);
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        params.setMargins(
                (int) getResources().getDimension(R.dimen.margin_small),
                (int) getResources().getDimension(R.dimen.margin_small),
                (int) getResources().getDimension(R.dimen.margin_small),
                (int) getResources().getDimension(R.dimen.margin_small)
        );
        params.setGravity(Gravity.FILL);
        button.setLayoutParams(params);

        // 设置点击事件
        button.setOnClickListener(v -> {
            if (listener != null) {
                listener.onNumberSelected(number);
            }
        });

        return button;
    }

    /**
     * 设置数字选择监听器
     */
    public void setOnNumberSelectedListener(OnNumberSelectedListener listener) {
        this.listener = listener;
    }
}
