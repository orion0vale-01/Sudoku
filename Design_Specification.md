# Sudoku 2.0 设计规格书

> 版本：1.2
> 创建日期：2026-02-09
> 最后更新：2026-02-09
> 基于蓝图版本：1.3
> 文档状态：初稿

---

## 目录

1. [模块分解与职责](#1-模块分解与职责)
2. [数据模型详细设计](#2-数据模型详细设计)
3. [核心算法详细设计](#3-核心算法详细设计)
4. [关键流程时序图](#4-关键流程时序图)
5. [视图层设计](#5-视图层设计)
6. [持久化设计](#6-持久化设计)
7. [模块间依赖与接口契约](#7-模块间依赖与接口契约)
8. [异常处理与边界情况](#8-异常处理与边界情况)
9. [性能约束与保障策略](#9-性能约束与保障策略)
10. [技术选型决策](#10-技术选型决策)

---

## 1. 模块分解与职责

### 1.1 模块总览

```
┌─────────────────────────────────────────────────────────────────┐
│                         UI 层                                    │
│  MainActivity          GameUIController          DialogHelper    │
│  (生命周期+键盘)        (UI 逻辑中枢)             (弹窗管理)      │
└──────────┬──────────────────┬──────────────────────┬────────────┘
           │                  │                      │
           ▼                  ▼                      │
┌─────────────────────────────────────────┐          │
│              视图层                       │          │
│  SudokuBoardView        NumberPadView    │          │
│  (棋盘渲染+触摸)        (数字键盘)        │          │
└──────────┬──────────────────┬───────────┘          │
           │    回调接口       │                      │
           ▼                  ▼                      │
┌─────────────────────────────────────────────────────────────────┐
│                       业务逻辑层                                  │
│  GameManager    SudokuGenerator    SudokuSolver    SudokuValidator│
│  (游戏管理)     (谜题生成)          (求解器)        (唯一解验证)    │
└──────────┬──────────────────┬───────────────────────────────────┘
           │                  │
           ▼                  ▼
┌──────────────────┐  ┌──────────────────┐  ┌─────────────────────┐
│    数据模型层     │  │    持久化层       │  │      工具层          │
│ Cell SudokuBoard │  │  GameStorage     │  │ DifficultyLevel     │
│ GameState Action │  │  (进度保存恢复)   │  │ ActionHistory       │
└──────────────────┘  └──────────────────┘  │ Constants           │
                                            └─────────────────────┘
```

### 1.2 工程结构与包映射

**根包名**：`com.example.sudoku`
**源码根路径**：`app/src/main/java/com/example/sudoku/`

```
com.example.sudoku
├── ui/                          # UI 层
│   ├── MainActivity.java        # Activity 生命周期管理、键盘事件捕获
│   ├── GameUIController.java    # UI 逻辑中枢，连接视图层与业务逻辑层
│   └── DialogHelper.java        # 统一弹窗管理
│
├── view/                        # 视图层
│   ├── SudokuBoardView.java     # 自定义 View，棋盘绘制与触摸事件
│   └── NumberPadView.java       # 数字键盘（GridLayout + 9 个 Button）
│
├── game/                        # 业务逻辑层
│   ├── GameManager.java         # 游戏核心管理器，所有 Cell/Board 修改的唯一入口
│   ├── SudokuGenerator.java     # 数独谜题生成（保证唯一解）
│   ├── SudokuSolver.java        # 回溯求解器
│   └── SudokuValidator.java     # 唯一解验证
│
├── model/                       # 数据模型层
│   ├── Cell.java                # 单元格数据模型
│   ├── SudokuBoard.java         # 9×9 棋盘数据模型
│   ├── GameState.java           # 游戏状态快照
│   └── Action.java              # 操作记录（用于撤回）
│
├── storage/                     # 持久化层
│   └── GameStorage.java         # SharedPreferences + Gson 序列化
│
└── util/                        # 工具层
    ├── DifficultyLevel.java     # 难度级别枚举
    ├── ActionHistory.java       # 操作历史栈
    └── Constants.java           # 全局常量
```

**资源文件结构**：

```
app/src/main/res/
├── layout/
│   └── activity_main.xml        # 主界面布局（棋盘 + 控制按钮 + 数字键盘）
├── values/
│   ├── colors.xml               # 颜色定义（高亮色、数字颜色、背景色等）
│   ├── dimens.xml               # 尺寸定义（线宽、字号、间距等）
│   ├── strings.xml              # 文本资源（弹窗文案、按钮文案等）
│   └── themes.xml               # 主题样式
├── drawable/                    # 图形资源（按钮背景等）
└── mipmap-*/                    # 应用图标
```

**层级与包的对应关系**：

| 架构层级 | 包路径 | 包含模块 |
|---------|--------|---------|
| UI 层 | `com.example.sudoku.ui` | MainActivity, GameUIController, DialogHelper |
| 视图层 | `com.example.sudoku.view` | SudokuBoardView, NumberPadView |
| 业务逻辑层 | `com.example.sudoku.game` | GameManager, SudokuGenerator, SudokuSolver, SudokuValidator |
| 数据模型层 | `com.example.sudoku.model` | Cell, SudokuBoard, GameState, Action |
| 持久化层 | `com.example.sudoku.storage` | GameStorage |
| 工具层 | `com.example.sudoku.util` | DifficultyLevel, ActionHistory, Constants |

### 1.3 各模块详细职责与公开方法

#### 1.3.1 MainActivity

**职责**：Activity 生命周期管理、键盘事件捕获与分发、GameUIController 的初始化入口。

```java
public class MainActivity extends AppCompatActivity {
    // 生命周期
    void onCreate(Bundle savedInstanceState)   // 初始化 GameUIController
    void onPause()                             // 触发游戏进度保存
    void onResume()                            // 触发游戏进度恢复

    // 键盘事件
    boolean onKeyDown(int keyCode, KeyEvent event)  // 捕获物理/外接键盘输入，分发给 GameUIController
}
```

**设计要点**：
- MainActivity 不持有任何游戏逻辑，仅作为 Android 系统入口
- 键盘事件通过 `onKeyDown` 捕获后，统一委托给 `GameUIController.handleKeyInput()` 处理

#### 1.3.2 GameUIController

**职责**：UI 逻辑中枢，连接视图层和业务逻辑层，处理所有用户交互事件。

```java
public class GameUIController {
    // 初始化
    void init(Activity activity)               // 绑定视图组件，注册回调，初始化 GameManager

    // 用户交互响应
    void onCellSelected(int row, int col)      // 格子选中 → 更新高亮 → 刷新棋盘
    void onNumberInput(int number)             // 数字输入 → 委托 GameManager 处理智能填数
    void onUndoClicked()                       // 撤回按钮
    void onClearClicked()                      // 清除按钮
    void onCheckClicked()                      // 手动检查按钮
    void onNewGameClicked()                    // 新游戏按钮（含确认弹窗逻辑）
    void onRestartClicked()                    // 重新开始当前局
    void onDifficultySelected(DifficultyLevel level)  // 难度选择
    void handleKeyInput(int keyCode)           // 键盘输入分发

    // 视图刷新
    void refreshBoard()                        // 刷新棋盘视图
    void updateHighlights(int row, int col)    // 更新高亮状态
}
```

**设计要点**：
- 所有 UI 事件的第一接收者，负责判断是否需要弹窗确认（如新游戏）
- 不直接操作数据模型，通过 GameManager 间接操作
- 持有 GameManager、SudokuBoardView、NumberPadView、DialogHelper 的引用

#### 1.3.3 DialogHelper

**职责**：统一管理所有弹窗的创建和显示。

```java
public class DialogHelper {
    // 游戏完成弹窗
    void showSuccessDialog(DifficultyLevel level, Runnable onNewGame, Runnable onDismiss)
    void showFailDialog(Runnable onDismiss)

    // 新游戏确认弹窗
    void showNewGameConfirmDialog(Runnable onConfirm, Runnable onCancel)

    // 手动检查结果弹窗
    void showCheckResultDialog(int errorCount)  // errorCount=0 显示"没有问题"，>0 显示错误数量
}
```

#### 1.3.4 SudokuBoardView

**职责**：自定义 View，负责 9×9 棋盘的绘制、触摸事件处理、多层高亮渲染。

```java
public class SudokuBoardView extends View {
    // 数据设置
    void setBoardData(Cell[][] cells)                    // 设置棋盘数据
    void setSelectedCell(int row, int col)               // 设置选中格子
    void setHighlightedCells(Set<int[]> cells)           // 设置关联区域高亮
    void setSameNumberCells(Set<int[]> cells)            // 设置相同数字高亮
    void setConflictCells(Set<int[]> cells)              // 设置冲突高亮

    // 回调注册
    void setOnCellSelectedListener(OnCellSelectedListener listener)

    // 绘制（内部方法，不对外暴露，此处列出说明绘制层次）
    // Layer 1: 背景底色
    // Layer 2: 关联区域高亮（行/列/宫浅色填充）
    // Layer 3: 相同数字高亮（中等色填充）
    // Layer 4: 冲突高亮（红色/警告色填充）
    // Layer 5: 选中格子高亮（最深色填充）
    // Layer 6: 网格线（细线 + 3×3 宫粗线）
    // Layer 7: 数字绘制（固定数字黑色粗体 / 正式填数蓝色 / 候选数灰色小字）
}
```

**设计要点**：
- 候选数渲染规则：三个数字一行，排列在格子内，字号约为正式填数的 1/3
- 候选数布局：`{1,2,3}` 第一行、`{4,5,6}` 第二行、`{7,8,9}` 第三行，仅显示存在的数字
- 高亮层次有优先级：选中 > 冲突 > 相同数字 > 关联区域

#### 1.3.5 NumberPadView

**职责**：3×3 九宫格布局的数字输入键盘。

```java
public class NumberPadView extends ViewGroup {
    // 回调注册
    void setOnNumberInputListener(OnNumberInputListener listener)
}
```

**设计要点**：
- 9 个按钮按 3×3 排列，数字 1-9
- 按钮样式统一，点击时有视觉反馈

#### 1.3.6 GameManager

**职责**：核心业务逻辑管理器，协调所有游戏操作。

```java
public class GameManager {
    // 游戏生命周期
    void newGame(DifficultyLevel level)        // 生成新游戏
    void restartCurrentGame()                  // 重新开始当前局（清除用户输入，保留谜题）

    // 数字操作
    void inputNumber(int row, int col, int number)  // 智能填数入口
    void clearCell(int row, int col)                // 清除指定格子
    void undo()                                     // 撤回上一步

    // 验证与检查
    boolean isGameComplete()                   // 检查是否所有格子都填满正式数字
    boolean validateAnswer()                   // 验证答案是否正确
    int checkErrors()                          // 手动检查，返回错误数量

    // 高亮计算
    Set<int[]> getRelatedCells(int row, int col)     // 获取关联区域（行/列/宫）
    Set<int[]> getSameNumberCells(int number)         // 获取相同数字的格子
    Set<int[]> getConflictCells(int row, int col)     // 获取冲突格子

    // 状态查询
    GameState getGameState()                   // 获取当前游戏状态
    Cell getCell(int row, int col)             // 获取指定格子
    boolean isCellFixed(int row, int col)      // 判断是否为固定格子
    boolean hasOngoingGame()                   // 判断当前是否有未完成的游戏

    // 持久化
    void saveGame()                            // 保存游戏进度
    boolean loadGame()                         // 加载游戏进度，返回是否成功
}
```

**设计要点**：
- `inputNumber` 内部实现智能填数逻辑：判断格子当前状态决定是正式填数还是转为候选数
- 每次操作前创建 Action 记录压入历史栈，候选数自动清除产生的关联 Action 一并记录
- 所有对 Cell/Board 的修改都通过 GameManager，不允许外部直接修改数据模型

#### 1.3.7 SudokuGenerator

**职责**：生成保证唯一解的数独谜题。

```java
public class SudokuGenerator {
    // 生成谜题
    SudokuBoard generate(DifficultyLevel level)  // 根据难度生成谜题，返回包含谜题和答案的棋盘
}
```

#### 1.3.8 SudokuSolver

**职责**：数独求解器，使用回溯算法。

```java
public class SudokuSolver {
    // 求解
    boolean solve(int[][] board)                    // 求解数独，修改传入数组，返回是否有解
    int countSolutions(int[][] board, int limit)    // 计算解的数量，达到 limit 时提前终止
}
```

**设计要点**：
- `countSolutions` 用于唯一解验证，`limit=2` 即可——找到第 2 个解立即返回，无需遍历所有解

#### 1.3.9 SudokuValidator

**职责**：验证数独谜题是否具有唯一解。

```java
public class SudokuValidator {
    // 唯一解验证
    boolean hasUniqueSolution(int[][] board)    // 返回谜题是否恰好有唯一解
}
```

**设计要点**：
- 内部调用 `SudokuSolver.countSolutions(board, 2)`，若返回值恰好为 1 则为唯一解

#### 1.3.10 GameStorage

**职责**：游戏进度的序列化保存与反序列化恢复。

```java
public class GameStorage {
    // 保存与加载
    void saveGameState(Context context, GameState state)    // 保存游戏状态
    GameState loadGameState(Context context)                // 加载游戏状态，无存档返回 null
    void clearSavedGame(Context context)                    // 清除存档
    boolean hasSavedGame(Context context)                   // 是否有存档
}
```

#### 1.3.11 ActionHistory

**职责**：操作历史栈，支持撤回功能。

```java
public class ActionHistory {
    void push(Action action)          // 压入一个操作（可包含关联的自动清除操作）
    Action pop()                      // 弹出最近一个操作
    boolean isEmpty()                 // 是否为空
    void clear()                      // 清空历史
}
```

---

## 2. 数据模型详细设计

### 2.1 Cell（单元格）

```java
public class Cell {
    private int value;              // 正式填数值，0 表示空，1-9 为有效值
    private boolean isFixed;        // 是否为谜题初始固定数字
    private Set<Integer> notes;     // 候选数集合（value > 0 时此集合应为空）
    private boolean isConflict;     // 是否处于冲突状态

    // 构造
    Cell()                          // 默认空格子：value=0, isFixed=false, notes=空, isConflict=false
    Cell(int value, boolean isFixed)// 指定初始值

    // Getter / Setter（省略常规方法，仅列出关键逻辑）

    // 关键方法
    boolean isEmpty()               // value == 0 且 notes 为空
    boolean hasNotes()              // notes 不为空
    boolean isEditable()            // !isFixed
    void addNote(int number)        // 添加候选数（1-9 范围校验）
    void removeNote(int number)     // 移除候选数
    void clearNotes()               // 清空所有候选数
    void clear()                    // 清除 value 和 notes（isFixed 的格子不可调用）
    Cell copy()                     // 深拷贝，用于 Action 记录
}
```

**状态转换规则**：

```
┌──────────┐   输入第1个数字    ┌──────────────┐   输入第2个数字    ┌──────────────┐
│  空格子   │ ───────────────→ │  正式填数      │ ───────────────→ │  候选数模式    │
│ value=0  │                  │ value=N       │   原value转入     │ value=0       │
│ notes=空 │                  │ notes=空      │   notes，新数字   │ notes={N,M}   │
└──────────┘                  └──────────────┘   也加入notes     └──────────────┘
      ▲                             │                                    │
      │          清除操作            │          清除操作                   │
      └─────────────────────────────┘────────────────────────────────────┘

候选数模式下继续输入数字：
  - 若该数字已在 notes 中 → 从 notes 中移除（取消标记）
  - 若该数字不在 notes 中 → 加入 notes
  - 若移除后 notes 只剩 1 个数字 → 保持为候选数状态（不自动转为正式填数）
```

### 2.2 SudokuBoard（数独棋盘）

```java
public class SudokuBoard {
    private Cell[][] cells;             // 9×9 单元格数组
    private int[][] solution;           // 完整唯一解答案
    private DifficultyLevel difficulty; // 当前难度

    // 构造
    SudokuBoard(DifficultyLevel difficulty)

    // 棋盘操作
    Cell getCell(int row, int col)
    void setCell(int row, int col, Cell cell)
    int getSolution(int row, int col)           // 获取指定位置的正确答案

    // 查询
    boolean isAllFilled()                       // 所有非固定格子都有正式填数
    int countErrors()                           // 统计正式填数与答案不匹配的数量
    List<int[]> getRelatedPositions(int row, int col)  // 获取同行+同列+同宫的所有位置

    // 深拷贝
    SudokuBoard copy()
}
```

### 2.3 GameState（游戏状态）

```java
public class GameState {
    private SudokuBoard board;              // 当前棋盘
    private int selectedRow;                // 选中行，-1 表示未选中
    private int selectedCol;                // 选中列
    private ActionHistory actionHistory;    // 操作历史栈
    private long startTime;                 // 游戏开始时间戳
    private boolean isCompleted;            // 游戏是否已完成
}
```

### 2.4 Action（操作记录）

```java
public class Action {
    private int row;
    private int col;
    private int previousValue;
    private int newValue;
    private Set<Integer> previousNotes;     // 操作前的候选数快照
    private Set<Integer> newNotes;          // 操作后的候选数快照
    private ActionType type;
    private List<Action> relatedActions;    // 关联操作（候选数自动清除产生的）
}

public enum ActionType {
    FILL,               // 填入正式数字
    CLEAR,              // 清除格子
    NOTE_ADD,           // 正式数字转为候选数（输入第2个数字触发）
    NOTE_TOGGLE,        // 候选数模式下添加/移除候选数
    NOTE_AUTO_CLEAR     // 候选数自动清除（关联操作，不单独入栈）
}
```

**撤回机制**：
- 主操作（FILL / CLEAR / NOTE_ADD / NOTE_TOGGLE）压入历史栈
- 主操作的 `relatedActions` 列表记录所有因此触发的 NOTE_AUTO_CLEAR 操作
- 撤回时：先恢复 `relatedActions` 中的所有格子，再恢复主操作格子

### 2.5 DifficultyLevel（难度枚举）

```java
public enum DifficultyLevel {
    BEGINNER("入门", 30, 35),
    EASY("简单", 40, 45),
    MEDIUM("中等", 46, 50),
    HARD("困难", 51, 55),
    EXPERT("专家", 56, 60);

    private final String displayName;   // 显示名称
    private final int minBlanks;        // 最少空格数
    private final int maxBlanks;        // 最多空格数

    int getRandomBlankCount()           // 在 [minBlanks, maxBlanks] 范围内随机取值
}
```

### 2.6 Constants（全局常量）

```java
public final class Constants {
    public static final int BOARD_SIZE = 9;         // 棋盘尺寸
    public static final int BOX_SIZE = 3;           // 宫格尺寸
    public static final int EMPTY_VALUE = 0;        // 空格子的值
    public static final int NO_SELECTION = -1;      // 未选中状态
    public static final int MAX_UNDO_STEPS = 100;   // 操作历史上限

    private Constants() {}                          // 工具类，禁止实例化
}
```

**设计要点**：
- 集中管理所有魔法数字，避免硬编码散落在各模块中
- 私有构造方法防止实例化

---

## 3. 核心算法详细设计

### 3.1 数独生成算法

#### 3.1.1 整体流程

```
generate(DifficultyLevel level):
    1. 创建空 9×9 棋盘
    2. 调用 fillComplete(board) 生成一个完整的合法解
    3. 将完整解保存为 solution
    4. 计算目标空格数 = level.getRandomBlankCount()
    5. 调用 digHoles(board, targetBlanks) 挖洞生成谜题
    6. 将剩余数字标记为 isFixed = true
    7. 返回 SudokuBoard（含 cells 和 solution）
```

#### 3.1.2 完整解生成：fillComplete

```
fillComplete(board):
    pos = findNextEmpty(board)
    if pos == null:
        return true                     // 所有格子已填满

    numbers = shuffledArray(1..9)       // 随机打乱 1-9，保证每次生成不同的解
    for num in numbers:
        if isValid(board, pos.row, pos.col, num):
            board[pos.row][pos.col] = num
            if fillComplete(board):
                return true
            board[pos.row][pos.col] = 0  // 回溯
    return false
```

**关键点**：`shuffledArray(1..9)` 保证随机性，否则每次生成相同的解。

#### 3.1.3 挖洞算法：digHoles

```
digHoles(board, targetBlanks):
    positions = 所有 81 个位置的随机排列
    blanksCreated = 0
    attempts = 0
    maxAttempts = 81                    // 最多尝试所有位置

    for pos in positions:
        if blanksCreated >= targetBlanks:
            break
        if attempts >= maxAttempts:
            break

        backup = board[pos.row][pos.col]
        board[pos.row][pos.col] = 0
        attempts++

        if SudokuValidator.hasUniqueSolution(board):
            blanksCreated++             // 确认挖洞
        else:
            board[pos.row][pos.col] = backup  // 恢复，此位置不能挖
```

**设计决策**：
- 随机遍历所有位置而非随机选取，避免重复尝试同一位置
- 若遍历完所有位置仍未达到目标空格数，以实际挖出的数量为准（高难度下可能出现）
- 每次挖洞后都验证唯一解，保证谜题质量

### 3.2 唯一解验证算法

```
hasUniqueSolution(board):
    count = SudokuSolver.countSolutions(board, 2)
    return count == 1

countSolutions(board, limit):
    pos = findNextEmpty(board)
    if pos == null:
        return 1                        // 找到一个解

    count = 0
    for num in 1..9:
        if isValid(board, pos.row, pos.col, num):
            board[pos.row][pos.col] = num
            count += countSolutions(board, limit)
            board[pos.row][pos.col] = 0  // 回溯
            if count >= limit:
                return count            // 提前终止：已找到足够多的解
    return count
```

**性能优化**：
- `limit=2` 时，找到第 2 个解立即返回，避免遍历所有可能
- 在 `isValid` 中使用位运算或数组标记加速行/列/宫的重复检测

### 3.3 智能填数算法

```
inputNumber(row, col, number):
    cell = board.getCell(row, col)

    if cell.isFixed():
        return                          // 固定格子，静默忽略

    // 记录操作前状态
    previousValue = cell.getValue()
    previousNotes = cell.getNotes().copy()

    if cell.hasNotes():
        // 当前是候选数模式：切换候选数
        if cell.getNotes().contains(number):
            cell.removeNote(number)     // 已有则移除
        else:
            cell.addNote(number)        // 没有则添加
        action = new Action(row, col, previousValue, 0, previousNotes, cell.getNotes(), NOTE_TOGGLE)

    else if cell.getValue() == 0:
        // 当前是空格：填入正式数字
        cell.setValue(number)
        action = new Action(row, col, 0, number, previousNotes, emptySet, FILL)
        // 触发候选数自动清除
        relatedActions = autoClearNotes(row, col, number)
        action.setRelatedActions(relatedActions)

    else:
        // 当前有正式数字：转为候选数模式
        existingValue = cell.getValue()
        cell.setValue(0)
        cell.clearNotes()
        cell.addNote(existingValue)
        cell.addNote(number)
        action = new Action(row, col, existingValue, 0, emptySet, cell.getNotes(), NOTE_ADD)

    actionHistory.push(action)
```

### 3.4 候选数自动清除算法

```
autoClearNotes(row, col, value):
    relatedActions = []
    affectedPositions = board.getRelatedPositions(row, col)

    for pos in affectedPositions:
        cell = board.getCell(pos.row, pos.col)
        if cell.hasNotes() and cell.getNotes().contains(value):
            prevNotes = cell.getNotes().copy()
            cell.removeNote(value)
            relatedAction = new Action(pos.row, pos.col, 0, 0, prevNotes, cell.getNotes(), NOTE_AUTO_CLEAR)
            relatedActions.add(relatedAction)

    return relatedActions
```

### 3.5 撤回算法

```
undo():
    if actionHistory.isEmpty():
        return

    action = actionHistory.pop()

    // 1. 先恢复关联操作（候选数自动清除的逆操作）
    if action.getRelatedActions() != null:
        for related in action.getRelatedActions():
            cell = board.getCell(related.row, related.col)
            cell.setNotes(related.previousNotes)

    // 2. 再恢复主操作
    cell = board.getCell(action.row, action.col)
    cell.setValue(action.previousValue)
    cell.setNotes(action.previousNotes)
```

### 3.6 冲突检测算法

```
getConflictCells(row, col):
    cell = board.getCell(row, col)
    if cell.getValue() == 0:
        return emptySet

    value = cell.getValue()
    conflicts = new Set()
    relatedPositions = board.getRelatedPositions(row, col)

    for pos in relatedPositions:
        otherCell = board.getCell(pos.row, pos.col)
        if otherCell.getValue() == value:
            conflicts.add(pos)
            conflicts.add({row, col})   // 自身也标记为冲突

    return conflicts
```

**说明**：冲突检测基于数独规则（同行/列/宫不重复），不依赖正确答案。与手动检查（比对答案）是两个独立功能。

### 3.7 手动检查算法

```
checkErrors():
    errorCount = 0
    for row in 0..8:
        for col in 0..8:
            cell = board.getCell(row, col)
            if cell.isFixed():
                continue
            if cell.getValue() > 0 and cell.getValue() != board.getSolution(row, col):
                errorCount++
    return errorCount
```

### 3.8 isValid 辅助方法

```
isValid(board, row, col, num):
    // 检查行
    for c in 0..8:
        if board[row][c] == num: return false

    // 检查列
    for r in 0..8:
        if board[r][col] == num: return false

    // 检查 3×3 宫
    boxRow = (row / 3) * 3
    boxCol = (col / 3) * 3
    for r in boxRow..boxRow+2:
        for c in boxCol..boxCol+2:
            if board[r][c] == num: return false

    return true
```

---

## 4. 关键流程时序图

### 4.1 应用启动流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant MA as MainActivity
    participant GUC as GameUIController
    participant GM as GameManager
    participant GS as GameStorage
    participant SG as SudokuGenerator

    U->>MA: 启动应用
    MA->>GUC: init(activity)
    GUC->>GM: 初始化
    GM->>GS: hasSavedGame()
    alt 有存档
        GS-->>GM: true
        GM->>GS: loadGameState()
        GS-->>GM: GameState
        GM-->>GUC: 恢复成功
    else 无存档
        GS-->>GM: false
        GM->>SG: generate(BEGINNER)
        SG-->>GM: SudokuBoard
        GM-->>GUC: 新游戏就绪
    end
    GUC->>GUC: refreshBoard()
```

### 4.2 数字输入流程（智能填数）

```mermaid
sequenceDiagram
    participant U as 用户
    participant NPV as NumberPadView
    participant GUC as GameUIController
    participant GM as GameManager
    participant SBV as SudokuBoardView

    U->>NPV: 点击数字按钮 N
    NPV->>GUC: onNumberInput(N)
    GUC->>GM: isCellFixed(row, col)
    alt 固定格子
        GM-->>GUC: true
        Note over GUC: 静默忽略，不做任何操作
    else 可编辑格子
        GM-->>GUC: false
        GUC->>GM: inputNumber(row, col, N)
        Note over GM: 执行智能填数逻辑<br/>（空格→正式 / 有值→候选数）
        GM->>GM: autoClearNotes() [若为正式填数]
        GM->>GM: actionHistory.push(action)
        GM-->>GUC: 操作完成
        GUC->>GM: getConflictCells(row, col)
        GM-->>GUC: 冲突格子集合
        GUC->>SBV: 更新高亮和数据
        GUC->>GM: isGameComplete()
        alt 所有格子填满
            GM-->>GUC: true
            GUC->>GM: validateAnswer()
            alt 答案正确
                GM-->>GUC: true
                GUC->>GUC: DialogHelper.showSuccessDialog()
            else 答案错误
                GM-->>GUC: false
                GUC->>GUC: DialogHelper.showFailDialog()
            end
        end
    end
```

### 4.3 手动检查流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant GUC as GameUIController
    participant GM as GameManager
    participant DH as DialogHelper

    U->>GUC: onCheckClicked()
    GUC->>GM: checkErrors()
    GM-->>GUC: errorCount
    alt errorCount == 0
        GUC->>DH: showCheckResultDialog(0)
        DH->>U: "没有问题，继续保持！"
    else errorCount > 0
        GUC->>DH: showCheckResultDialog(errorCount)
        DH->>U: "当前有 X 处错误"
    end
```

### 4.4 新游戏流程（含确认）

```mermaid
sequenceDiagram
    participant U as 用户
    participant GUC as GameUIController
    participant GM as GameManager
    participant DH as DialogHelper
    participant SG as SudokuGenerator

    U->>GUC: onNewGameClicked()
    GUC->>GM: hasOngoingGame()
    alt 有未完成的游戏
        GM-->>GUC: true
        GUC->>DH: showNewGameConfirmDialog()
        DH->>U: "当前游戏进度将会丢失"
        alt 用户确认
            U->>DH: 点击确认
            DH->>GUC: onConfirm
            GUC->>GM: newGame(currentLevel)
            GM->>SG: generate(level)
            SG-->>GM: SudokuBoard
            GM-->>GUC: 新游戏就绪
            GUC->>GUC: refreshBoard()
        else 用户取消
            U->>DH: 点击取消
            Note over GUC: 不做任何操作
        end
    else 无进行中的游戏
        GM-->>GUC: false
        GUC->>GM: newGame(currentLevel)
        GM->>SG: generate(level)
        SG-->>GM: SudokuBoard
        GM-->>GUC: 新游戏就绪
        GUC->>GUC: refreshBoard()
    end
```

### 4.5 撤回操作流程

```mermaid
sequenceDiagram
    participant U as 用户
    participant GUC as GameUIController
    participant GM as GameManager
    participant AH as ActionHistory
    participant SBV as SudokuBoardView

    U->>GUC: onUndoClicked()
    GUC->>GM: undo()
    GM->>AH: pop()
    alt 历史栈非空
        AH-->>GM: Action
        Note over GM: 1. 恢复关联操作（候选数自动清除）
        Note over GM: 2. 恢复主操作格子状态
        GM-->>GUC: 撤回成功
        GUC->>SBV: refreshBoard()
    else 历史栈为空
        AH-->>GM: null
        Note over GUC: 无操作可撤回，静默忽略
    end
```

### 4.6 应用退出/切后台流程

```mermaid
sequenceDiagram
    participant OS as Android 系统
    participant MA as MainActivity
    participant GUC as GameUIController
    participant GM as GameManager
    participant GS as GameStorage

    OS->>MA: onPause()
    MA->>GUC: onPause()
    GUC->>GM: saveGame()
    GM->>GS: saveGameState(gameState)
    GS-->>GM: 保存完成
```

---

## 5. 视图层设计

### 5.1 SudokuBoardView 绘制架构

#### 5.1.1 绘制层次（由底到顶）

```
Layer 7  ─── 数字绘制（固定数字 / 正式填数 / 候选数）
Layer 6  ─── 网格线（细线 + 3×3 宫粗线）
Layer 5  ─── 选中格子高亮
Layer 4  ─── 冲突高亮
Layer 3  ─── 相同数字高亮
Layer 2  ─── 关联区域高亮（行/列/宫）
Layer 1  ─── 背景底色
```

每次 `onDraw(Canvas)` 按 Layer 1 → Layer 7 的顺序依次绘制。高亮层使用半透明颜色叠加，视觉上自然融合。

#### 5.1.2 高亮颜色体系

| 高亮类型 | 颜色建议 | 透明度 | 优先级 |
|---------|---------|--------|--------|
| 背景底色 | 白色 #FFFFFF | 100% | 最低 |
| 关联区域 | 浅蓝 #E3F2FD | 100% | 低 |
| 相同数字 | 中蓝 #BBDEFB | 100% | 中 |
| 冲突 | 浅红 #FFCDD2 | 100% | 高 |
| 选中格子 | 蓝色 #90CAF9 | 100% | 最高 |

> 当多种高亮重叠时，高优先级覆盖低优先级。例如选中格子同时处于冲突状态时，显示选中格子的颜色（蓝色），冲突色不叠加。

#### 5.1.3 数字绘制规则

| 数字类型 | 颜色 | 字体 | 大小 | 位置 |
|---------|------|------|------|------|
| 固定数字 | 黑色 #212121 | 粗体 | 格子高度的 60% | 格子正中 |
| 正式填数 | 蓝色 #1976D2 | 常规 | 格子高度的 60% | 格子正中 |
| 候选数 | 灰色 #757575 | 常规 | 格子高度的 20% | 九宫格布局 |

#### 5.1.4 候选数布局

每个格子内部划分为 3×3 的子区域，候选数按固定位置排列：

```
┌─────────────┐
│  1    2    3 │
│  4    5    6 │
│  7    8    9 │
└─────────────┘
```

- 仅绘制 `notes` 集合中存在的数字，不存在的位置留空
- 候选数字号约为正式填数的 1/3
- 当格子有正式填数（`value > 0`）时，不绘制候选数

#### 5.1.5 网格线规则

| 线条类型 | 宽度 | 颜色 |
|---------|------|------|
| 格子细线 | 1dp | 浅灰 #BDBDBD |
| 3×3 宫粗线 | 3dp | 深灰 #424242 |
| 棋盘外边框 | 3dp | 深灰 #424242 |

#### 5.1.6 触摸事件处理

```
onTouchEvent(MotionEvent event):
    if event.action == ACTION_DOWN:
        col = (int)(event.x / cellSize)
        row = (int)(event.y / cellSize)
        if row in 0..8 and col in 0..8:
            listener.onCellSelected(row, col)
        return true
    return false
```

### 5.2 NumberPadView 设计

#### 5.2.1 布局结构

使用 `GridLayout` 或自定义 `ViewGroup` 实现 3×3 排列：

```
┌─────┬─────┬─────┐
│  1  │  2  │  3  │
├─────┼─────┼─────┤
│  4  │  5  │  6  │
├─────┼─────┼─────┤
│  7  │  8  │  9  │
└─────┴─────┴─────┘
```

- 按钮间距：4dp
- 按钮圆角：8dp
- 点击反馈：Material ripple 效果

### 5.3 整体界面布局设计

```xml
<!-- activity_main.xml 结构概要 -->
<LinearLayout orientation="vertical">

    <!-- 标题栏 -->
    <TextView "Sudoku 2.0" />

    <!-- 数独棋盘（正方形，宽度撑满，高度等于宽度） -->
    <SudokuBoardView
        layout_width="match_parent"
        layout_height="wrap_content" />

    <!-- 难度选择按钮组 -->
    <HorizontalScrollView>
        <LinearLayout orientation="horizontal">
            <Button "入门" />
            <Button "简单" />
            <Button "中等" />
            <Button "困难" />
            <Button "专家" />
        </LinearLayout>
    </HorizontalScrollView>

    <!-- 数字键盘 -->
    <NumberPadView
        layout_width="wrap_content"
        layout_height="wrap_content"
        layout_gravity="center" />

    <!-- 控制按钮 -->
    <LinearLayout orientation="horizontal">
        <Button "新游戏" />
        <Button "重新开始" />
        <Button "撤回" />
        <Button "清除" />
    </LinearLayout>
    <LinearLayout orientation="horizontal">
        <Button "检查" />
    </LinearLayout>

</LinearLayout>
```

**SudokuBoardView 正方形约束**：在 `onMeasure` 中强制 `height = width`，确保棋盘始终为正方形。

---

## 6. 持久化设计

### 6.1 存储方案

使用 **SharedPreferences** 存储序列化后的游戏状态 JSON 字符串。

**选择理由**：
- 数据量小（一局游戏状态约 5-10KB）
- 无需复杂查询，只有"保存整体"和"读取整体"两个操作
- 不引入额外依赖（Room/SQLite 对此场景过重）

### 6.2 序列化结构

```json
{
  "version": 1,
  "difficulty": "MEDIUM",
  "selectedRow": 3,
  "selectedCol": 5,
  "startTime": 1707300000000,
  "isCompleted": false,
  "solution": [[5,3,4,...], ...],
  "cells": [
    [
      {"value": 5, "isFixed": true, "notes": [], "isConflict": false},
      {"value": 0, "isFixed": false, "notes": [1,3,7], "isConflict": false},
      ...
    ],
    ...
  ],
  "actionHistory": [
    {
      "row": 2, "col": 4,
      "previousValue": 0, "newValue": 7,
      "previousNotes": [], "newNotes": [],
      "type": "FILL",
      "relatedActions": [
        {"row": 2, "col": 8, "previousNotes": [3,7], "newNotes": [3], "type": "NOTE_AUTO_CLEAR"}
      ]
    }
  ]
}
```

### 6.3 保存与恢复时机

| 事件 | 操作 |
|------|------|
| `Activity.onPause()` | 保存当前 GameState |
| `Activity.onCreate()` → GameManager 初始化 | 尝试加载存档 |
| 游戏完成（答案正确） | 清除存档 |
| 开始新游戏 | 清除旧存档 |

### 6.4 版本兼容

JSON 中包含 `version` 字段。当存储格式变更时递增版本号，`loadGameState` 中检查版本：
- 版本匹配：正常加载
- 版本不匹配：丢弃存档，返回 null（按无存档处理）

---

## 7. 模块间依赖与接口契约

### 7.1 依赖关系图

```
MainActivity ──→ GameUIController ──→ GameManager ──→ SudokuGenerator
                       │                  │              SudokuSolver
                       │                  │              SudokuValidator
                       │                  │
                       ├──→ SudokuBoardView              GameStorage
                       ├──→ NumberPadView
                       └──→ DialogHelper
                                          │
                                          ▼
                                    Cell / SudokuBoard / GameState / Action
                                    DifficultyLevel / ActionHistory / Constants
```

**依赖规则**：
- 上层可以依赖下层，下层不可依赖上层
- 视图层通过回调接口向上通信，不直接引用 GameUIController
- GameManager 是业务逻辑的唯一入口，视图层和 UI 层不直接操作数据模型

### 7.2 回调接口定义

```java
// 格子选中回调
public interface OnCellSelectedListener {
    void onCellSelected(int row, int col);
}

// 数字输入回调
public interface OnNumberInputListener {
    void onNumberInput(int number);     // number: 1-9
}

// 游戏完成回调
public interface OnGameCompleteListener {
    void onGameComplete(boolean isCorrect);
}
```

### 7.3 接口实现关系

| 接口 | 触发方 | 实现方 |
|------|--------|--------|
| OnCellSelectedListener | SudokuBoardView | GameUIController |
| OnNumberInputListener | NumberPadView | GameUIController |
| OnGameCompleteListener | GameManager | GameUIController |

---

## 8. 异常处理与边界情况

### 8.1 边界情况清单

| 场景 | 处理方式 |
|------|---------|
| 点击固定格子后按数字 | 静默忽略，不做任何操作 |
| 未选中任何格子时按数字 | 静默忽略 |
| 历史栈为空时点击撤回 | 静默忽略 |
| 空格子点击清除 | 静默忽略（无需清除） |
| 候选数只剩 1 个时继续移除 | notes 变为空集，格子回到空状态（value=0, notes=空） |
| 候选数模式下输入已存在的数字 | 从 notes 中移除该数字（取消标记） |
| 高难度下挖洞未达到目标空格数 | 以实际挖出数量为准，不强制达标 |
| 存档数据损坏或格式异常 | 捕获异常，丢弃存档，按无存档处理 |
| 棋盘尺寸计算时屏幕过窄 | `onMeasure` 中以可用宽度为准，保证正方形 |

### 8.2 异常传播策略

- **数据层**：不抛出异常，方法返回值表示成功/失败（如 `loadGameState` 返回 null）
- **业务逻辑层**：内部捕获处理，不向 UI 层抛出异常
- **UI 层**：所有回调方法内部 try-catch，防止崩溃
- **持久化层**：JSON 解析异常内部捕获，返回 null

---

## 9. 性能约束与保障策略

### 9.1 蓝图性能指标

| 指标 | 目标值 | 保障策略 |
|------|--------|---------|
| 应用启动时间 | < 2 秒 | 有存档时直接恢复，无存档时生成入门难度（空格少，生成快） |
| 谜题生成时间 | < 3 秒 | 回溯算法优化 + 唯一解验证提前终止 |
| 内存占用 | < 50 MB | 数据结构紧凑，操作历史限制最大条数 |
| 触摸响应 | < 100 ms | 高亮计算在主线程完成（计算量小），棋盘重绘优化 |

### 9.2 具体优化措施

#### 数独生成优化
- `fillComplete` 中随机打乱数字顺序，但使用 Fisher-Yates 洗牌算法（O(n)）
- `countSolutions` 中 `limit=2` 提前终止，避免穷举
- 挖洞时按随机排列遍历，避免重复尝试

#### 视图绘制优化
- `onDraw` 中避免创建新对象（Paint、Rect 等在构造时预创建）
- 高亮格子集合使用 `boolean[9][9]` 数组而非 `Set<int[]>`，避免装箱和哈希计算
- 仅在数据变化时调用 `invalidate()`，不做无意义的重绘

#### 内存优化
- ActionHistory 限制最大容量为 200 步，超出时丢弃最早的记录
- Cell 的 notes 使用 `int` 位掩码代替 `Set<Integer>`（可选优化，1-9 恰好 9 位）

---

## 10. 技术选型决策

### 10.1 决策矩阵

| 决策点 | 选项 A | 选项 B | 最终选择 | 理由 |
|--------|--------|--------|---------|------|
| **持久化方案** | SharedPreferences + JSON | Room 数据库 | **SharedPreferences** | 数据量小，只需整体读写，Room 过重 |
| **JSON 序列化** | Gson | 手动拼接 | **Gson** | 类型安全，代码简洁，序列化/反序列化一行代码 |
| **候选数存储** | Set\<Integer\> | int 位掩码 | **Set\<Integer\>** | 可读性好，性能差异在此规模下可忽略（可选后续优化为位掩码） |
| **高亮数据结构** | Set\<int[]\> | boolean[9][9] | **boolean[9][9]** | 绘制时 O(1) 查询，避免哈希计算 |
| **操作历史** | Stack\<Action\> | LinkedList\<Action\> | **Stack\<Action\>** | 语义清晰，只需 push/pop 操作 |
| **棋盘正方形约束** | 自定义 onMeasure | ConstraintLayout ratio | **自定义 onMeasure** | SudokuBoardView 已是自定义 View，在内部处理更内聚 |
| **数字键盘实现** | 自定义 ViewGroup | GridLayout + 9 个 Button | **GridLayout + Button** | 实现简单，满足需求，无需自定义绘制 |

### 10.2 依赖库

```gradle
dependencies {
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'com.google.code.gson:gson:2.10.1'
}
```

仅引入 4 个依赖，保持项目轻量。Gson 是唯一的非 Android 官方库，用于游戏状态的 JSON 序列化。

---

**文档版本**：1.2
**创建日期**：2026-02-09
**文档状态**：初稿
**上一阶段**：[Blueprint.md](Blueprint.md) - 项目蓝图 1.3
**下一阶段**：[Coding_Guidelines.md](Coding_Guidelines.md) - 编码指南 1.0
