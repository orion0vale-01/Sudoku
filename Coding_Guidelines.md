# Sudoku 2.0 编码指南

> 版本：1.0
> 创建日期：2026-02-09
> 最后更新：2026-02-09
> 基于蓝图版本：1.3
> 基于设计规格书版本：1.2
> 文档状态：初稿

---

## 目录

1. [文档引用规范](#1-文档引用规范)
2. [编码规范](#2-编码规范)
3. [实现阶段与顺序](#3-实现阶段与顺序)
4. [逐模块编码指引](#4-逐模块编码指引)
5. [资源文件定义](#5-资源文件定义)
6. [验收检查清单](#6-验收检查清单)

---

## 1. 文档引用规范

### 1.1 引用标记格式

在代码注释中使用以下标记引用项目文档：

| 标记前缀 | 对应文档 | 示例 |
|---------|---------|------|
| `[BP-x.x]` | Blueprint.md（项目蓝图） | `[BP-2.2]` |
| `[DS-x.x]` | Design_Specification.md（设计规格书） | `[DS-1.3.6]` |
| `[CG-x.x]` | Coding_Guidelines.md（本文档） | `[CG-4.3]` |

### 1.2 类头注释模板

每个 Java 类文件顶部必须包含以下格式的注释：

```java
/**
 * 类名 - 一句话职责描述
 *
 * 文档出处：[DS-x.x] 章节名称
 * 所属层级：xx层（包路径）
 */
```

**示例**：

```java
/**
 * GameManager - 游戏核心管理器，所有 Cell/Board 修改的唯一入口
 *
 * 文档出处：[DS-1.3.6] GameManager
 * 所属层级：业务逻辑层（com.example.sudoku.game）
 */
public class GameManager {
    // ...
}
```

### 1.3 关键逻辑注释

仅在以下场景添加行内注释，注释中标注文档出处：

- 实现了某个设计规格中定义的规则
- 处理了边界情况（对应 DS §8）
- 涉及性能相关的设计决策（对应 DS §9）

```java
// [DS-2.1] 状态转换：已有正式填数时，再输入将原值与新值一起转为候选数
if (cell.getValue() > 0) {
    cell.addNote(cell.getValue());
    cell.addNote(number);
    cell.setValue(0);
}
```

---

## 2. 编码规范

### 2.1 命名规则

| 类型 | 规则 | 示例 |
|------|------|------|
| 类名 | 大驼峰，名词/名词短语 | `GameManager`, `SudokuBoardView` |
| 方法名 | 小驼峰，动词开头 | `inputNumber()`, `getCell()`, `isGameComplete()` |
| 常量 | 全大写下划线分隔 | `BOARD_SIZE`, `MAX_UNDO_STEPS` |
| 成员变量 | 小驼峰 | `selectedRow`, `actionHistory` |
| 布局 ID | 小写下划线，`类型_描述` | `btn_new_game`, `tv_title`, `grid_number_pad` |
| 资源文件 | 小写下划线 | `activity_main.xml`, `button_primary.xml` |
| 颜色资源 | `color_用途` | `color_highlight_selected`, `color_number_fixed` |
| 尺寸资源 | `dimen_用途` | `dimen_board_line_thin`, `dimen_number_text_size` |
| 字符串资源 | `str_用途` | `str_dialog_success_title`, `str_btn_new_game` |

### 2.2 注释要求

- **不写**：getter/setter、含义自明的代码、DS 中已有的接口说明
- **要写**：文档出处标记（类头必须）、关键业务规则实现处、边界情况处理处
- **格式**：单行注释用 `//`，文档出处标记紧跟在 `//` 后

### 2.3 日志规范

```java
// 每个类定义 TAG 常量
private static final String TAG = "GameManager";

// 日志级别使用场景
Log.d(TAG, "...")   // 调试信息：方法调用、状态变化
Log.w(TAG, "...")   // 警告：可恢复的异常情况（如撤回栈为空时点击撤回）
Log.e(TAG, "...")   // 错误：不应发生的情况（如数组越界保护触发）
```

### 2.4 格式规范

- 使用 Android Studio 默认代码格式化（`Ctrl+Alt+L`）
- 缩进：4 空格
- 每行不超过 120 字符
- 方法之间空一行，逻辑块之间空一行

---

## 3. 实现阶段与顺序

### 3.1 总览

```
阶段1 数据模型层 ──→ 阶段2 核心算法层 ──→ 阶段3 业务逻辑层
                                                    │
阶段6 持久化集成 ←── 阶段5 UI集成层   ←── 阶段4 视图层
```

### 3.2 各阶段详情

#### 阶段 1：数据模型层

| 项目 | 内容 |
|------|------|
| **实现类** | `Cell` → `SudokuBoard` → `Action` → `GameState` → `DifficultyLevel` → `Constants` |
| **对应 DS** | §2.1 ~ §2.6 |
| **前置依赖** | 无 |
| **验证标准** | 可在 `main()` 或单元测试中：创建 Cell 并执行状态转换（空→填数→候选数→清除）；创建 SudokuBoard 并读写 Cell；创建 Action 并验证深拷贝正确性 |

#### 阶段 2：核心算法层

| 项目 | 内容 |
|------|------|
| **实现类** | `SudokuSolver` → `SudokuValidator` → `SudokuGenerator` |
| **对应 DS** | §3.1 ~ §3.3 |
| **前置依赖** | 阶段 1（需要 Cell, SudokuBoard, DifficultyLevel） |
| **验证标准** | SudokuSolver 能求解空棋盘并返回完整解；SudokuValidator 能正确判断唯一解/多解/无解；SudokuGenerator 能生成各难度谜题且通过唯一解验证 |

#### 阶段 3：业务逻辑层

| 项目 | 内容 |
|------|------|
| **实现类** | `ActionHistory` → `GameManager` |
| **对应 DS** | §1.3.6, §1.3.11 |
| **前置依赖** | 阶段 1 + 阶段 2 |
| **验证标准** | 通过代码调用完成完整游戏流程：newGame → inputNumber（含智能填数转换）→ undo → clearCell → checkErrors → isGameComplete → validateAnswer |

#### 阶段 4：视图层

| 项目 | 内容 |
|------|------|
| **实现类** | `SudokuBoardView` → `NumberPadView` |
| **对应 DS** | §5.1, §5.2, §1.3.4, §1.3.5 |
| **前置依赖** | 阶段 1（需要 Cell, SudokuBoard 进行渲染） |
| **验证标准** | SudokuBoardView 能渲染一个硬编码的棋盘数据，触摸选中格子后高亮正确；NumberPadView 的 9 个按钮能响应点击并触发回调 |

#### 阶段 5：UI 集成层

| 项目 | 内容 |
|------|------|
| **实现类** | `DialogHelper` → `GameUIController` → `MainActivity` |
| **对应 DS** | §1.3.1 ~ §1.3.3, §4（时序图） |
| **前置依赖** | 阶段 3 + 阶段 4 |
| **验证标准** | 在设备/模拟器上运行，能完成完整游戏流程：选格子 → 填数 → 看到高亮变化 → 撤回 → 检查 → 自动完成检测 → 弹窗显示 |

#### 阶段 6：持久化集成

| 项目 | 内容 |
|------|------|
| **实现类** | `GameStorage` + `MainActivity` 生命周期集成 |
| **对应 DS** | §6, §1.3.10 |
| **前置依赖** | 阶段 5 |
| **验证标准** | 游戏中途按 Home 键退出，重新打开应用后游戏进度完整恢复（棋盘状态、选中位置、操作历史） |

---

## 4. 逐模块编码指引

> 本章按实现顺序排列。每个模块的接口定义和方法签名请参照 DS 对应章节，此处仅提供实现步骤、实现要点和易错提醒。

### 4.1 Cell `[DS-2.1]`

**实现步骤**：

1. 定义私有字段：`value`, `isFixed`, `notes`(HashSet), `isConflict`
2. 实现两个构造方法（无参 + 指定初始值）
3. 实现状态查询方法：`isEmpty()`, `hasNotes()`, `isEditable()`
4. 实现候选数操作：`addNote()`, `removeNote()`, `clearNotes()`
5. 实现 `clear()` 方法（需检查 `isFixed` 保护）
6. 实现 `copy()` 深拷贝（notes 集合必须新建实例）

**易错提醒**：
- `[DS-8]` `addNote()` 需校验参数范围 1-9，超出范围静默忽略
- `[DS-2.1]` `clear()` 在 `isFixed=true` 时不执行任何操作
- `copy()` 中 `notes` 必须是 `new HashSet<>(this.notes)`，不能直接赋引用

### 4.2 SudokuBoard `[DS-2.2]`

**实现步骤**：

1. 定义字段：`cells[9][9]`, `solution[9][9]`, `difficulty`
2. 构造方法中初始化 81 个空 Cell
3. 实现 `getCell()`, `setCell()`（含越界保护）
4. 实现 `getSolution()`
5. 实现 `isAllFilled()`：遍历非固定格子，检查 `value > 0`
6. 实现 `countErrors()`：遍历非固定格子，比对 `value` 与 `solution`
7. 实现 `getRelatedPositions()`：返回同行 + 同列 + 同宫位置（去重）
8. 实现 `copy()` 深拷贝

**易错提醒**：
- `[DS-8]` `getCell()`/`setCell()` 的 row, col 需校验 0-8 范围
- `[DS-2.2]` `getRelatedPositions()` 同宫计算：`boxRow = (row/3)*3`, `boxCol = (col/3)*3`
- `isAllFilled()` 只检查 `value > 0`，候选数不计入 `[BP-2.2]`
- `copy()` 需逐格调用 `Cell.copy()`，不能浅拷贝数组

### 4.3 Action `[DS-2.4]`

**实现步骤**：

1. 定义字段：`row`, `col`, `previousValue`, `newValue`, `previousNotes`, `newNotes`, `type`, `relatedActions`
2. 定义 `ActionType` 枚举（可作为内部枚举或独立枚举）：`FILL`, `CLEAR`, `NOTE_CHANGE`, `NOTE_AUTO_CLEAR`
3. 构造方法接收所有字段
4. 提供 getter 方法

**易错提醒**：
- `[DS-2.4]` `previousNotes` 和 `newNotes` 在构造时必须深拷贝传入的 Set
- `relatedActions` 用于记录候选数自动清除产生的关联操作，初始为空 List

### 4.4 GameState `[DS-2.3]`

**实现步骤**：

1. 定义字段：`board`, `selectedRow`(-1), `selectedCol`(-1), `actionHistory`, `startTime`, `isCompleted`
2. 提供 getter/setter
3. 选中位置的默认值为 -1（表示未选中）

### 4.5 DifficultyLevel `[DS-2.5]`

**实现步骤**：

1. 定义枚举常量：`BEGINNER`, `EASY`, `MEDIUM`, `HARD`, `EXPERT`
2. 每个常量携带两个字段：`displayName`（中文名）、`emptyCount`（空格数范围的中间值）
3. 提供 `getMinEmpty()` 和 `getMaxEmpty()` 方法

```java
// [DS-2.5] 难度级别与空格数映射
public enum DifficultyLevel {
    BEGINNER("入门", 30, 35),
    EASY("简单", 40, 45),
    MEDIUM("中等", 46, 50),
    HARD("困难", 51, 55),
    EXPERT("专家", 56, 60);

    private final String displayName;
    private final int minEmpty;
    private final int maxEmpty;
    // 构造方法 + getter
}
```

### 4.6 Constants `[DS-2.6]`

**实现步骤**：

定义全局常量，集中管理魔法数字：

```java
public final class Constants {
    public static final int BOARD_SIZE = 9;
    public static final int BOX_SIZE = 3;
    public static final int EMPTY_VALUE = 0;
    public static final int NO_SELECTION = -1;
    public static final int MAX_UNDO_STEPS = 100;  // [DS-9] 操作历史上限

    private Constants() {}  // 禁止实例化
}
```

### 4.7 SudokuSolver `[DS-3.2, DS-1.3.8]`

**实现步骤**：

1. 实现 `solve(int[][] board)` → 返回是否有解，解直接填入 board
2. 实现 `countSolutions(int[][] board, int limit)` → 计数解的数量，达到 limit 即停止
3. 内部实现 `solveRecursive()` 回溯核心：
   - 找到下一个空格（`value == 0`）
   - 尝试 1-9，调用 `isValid()` 检查行/列/宫约束
   - 递归，失败则回溯置 0
4. 实现 `isValid(int[][] board, int row, int col, int num)` 约束检查

**易错提醒**：
- `[DS-3.2]` `countSolutions` 找到解后不要立即返回，要继续搜索直到达到 limit
- `[DS-9]` 操作的是 `int[][]` 而非 `Cell[][]`，保持求解器与数据模型解耦
- 回溯时必须将格子重置为 0，否则影响后续尝试

### 4.8 SudokuValidator `[DS-3.3, DS-1.3.9]`

**实现步骤**：

1. 实现 `hasUniqueSolution(int[][] board)`
2. 内部调用 `SudokuSolver.countSolutions(board, 2)`
3. 返回值 == 1 即为唯一解

**易错提醒**：
- `[DS-3.3]` 传入 `countSolutions` 的 board 必须是副本，避免被求解器修改
- limit 传 2 即可，无需完整计数所有解

### 4.9 SudokuGenerator `[DS-3.1, DS-1.3.7]`

**实现步骤**：

1. 实现 `generate(DifficultyLevel level)` → 返回 `SudokuBoard`
2. 步骤分解：
   - 调用 `fillComplete()` 生成完整解（回溯 + 随机化候选数字顺序）
   - 保存完整解到 `solution[][]`
   - 调用 `digHoles()` 按难度挖空
3. `fillComplete(int[][] board)` 实现：
   - 与 SudokuSolver 类似的回溯，但尝试数字的顺序随机打乱（`Collections.shuffle`）
4. `digHoles(int[][] board, DifficultyLevel level)` 实现：
   - 计算目标空格数（`level.getMinEmpty()` ~ `level.getMaxEmpty()` 之间随机）
   - 随机选位置，临时移除数字，调用 `SudokuValidator.hasUniqueSolution()`
   - 仍为唯一解则确认移除，否则恢复
   - 重复直到达到目标空格数

**易错提醒**：
- `[DS-3.1]` `fillComplete` 中数字顺序必须随机化，否则每次生成相同的棋盘
- `[DS-8]` 挖空过程可能陷入死循环（所有剩余位置都无法移除），需设置最大尝试次数
- `[DS-9]` 生成过程应在 200ms 内完成，若超时可降低目标空格数

### 4.10 ActionHistory `[DS-1.3.11]`

**实现步骤**：

1. 内部使用 `Stack<Action>` 存储
2. 实现 `push()`, `pop()`, `isEmpty()`, `clear()`
3. `push()` 时检查是否超过 `Constants.MAX_UNDO_STEPS`，超过则移除栈底元素

**易错提醒**：
- `[DS-9]` 栈大小限制为 `MAX_UNDO_STEPS`，防止内存无限增长
- `pop()` 在栈为空时返回 null，调用方需判空

### 4.11 GameManager `[DS-1.3.6, DS-3.3~3.7]`

**实现步骤**：

1. 定义持有的引用：`GameState`, `SudokuGenerator`, `SudokuValidator`, `GameStorage`
2. 按以下顺序实现方法：
   - `newGame(DifficultyLevel)` → 调用 Generator 生成新棋盘，重置 GameState
   - `restartCurrentGame()` → 清除所有非固定格子，清空历史
   - `getCell()`, `isCellFixed()`, `getGameState()` → 状态查询
   - `inputNumber(row, col, number)` → **核心方法，实现智能填数** `[DS-3.3]`
   - `clearCell(row, col)` → 清除指定格子
   - `undo()` → 从 ActionHistory 弹出并恢复 `[DS-3.5]`
   - `isGameComplete()` → 检查是否所有非固定格子都有正式填数
   - `validateAnswer()` → 比对所有填数与 solution
   - `checkErrors()` → 统计错误数量 `[DS-3.7]`
   - `getRelatedCells()`, `getSameNumberCells()`, `getConflictCells()` → 高亮辅助 `[DS-3.6]`
   - `saveGame()`, `loadGame()` → 委托 GameStorage

3. **`inputNumber` 智能填数逻辑**（核心，需严格按 DS §2.1 状态转换实现）：

```
inputNumber(row, col, number):
    if cell.isFixed → return                          // [DS-1.3.6] 固定格子保护
    记录操作前状态（用于创建 Action）

    if cell.value == 0 且 cell.notes 为空:
        cell.setValue(number)                          // [DS-2.1] 空格子 → 正式填数
        执行候选数自动清除 autoClearRelatedNotes()     // [DS-3.4]
    else if cell.value > 0:
        原value和新number一起加入notes                  // [DS-2.1] 正式填数 → 候选数
        cell.setValue(0)
    else:  // cell 处于候选数模式
        if number 已在 notes 中 → 移除                 // [DS-2.1] 取消标记
        else → 加入 notes                              // [DS-2.1] 添加候选数

    创建 Action 并 push 到 ActionHistory
    更新冲突状态
```

**易错提醒**：
- `[DS-1.3.6]` 所有对 Cell/Board 的修改必须通过 GameManager，不允许外部直接修改
- `[DS-8]` `undo()` 时需同时恢复关联的自动清除操作（Action.relatedActions）`[DS-3.5]`
- `[DS-8]` `inputNumber` 对固定格子静默忽略，不弹窗不提示
- `[DS-2.1]` 候选数模式下移除到只剩 1 个时，保持候选数状态，不自动转正式填数

### 4.12 SudokuBoardView `[DS-5.1, DS-1.3.4]`

**实现步骤**：

1. 继承 `View`，定义 Paint 对象（在构造方法中初始化，避免 onDraw 中创建）
2. 实现 `onMeasure()` → 强制正方形（取宽高最小值）`[DS-5.1, DS-10.1]`
3. 实现 `onDraw()` → 按以下顺序绘制 `[DS-5.1]`：
   - ① 背景色填充
   - ② 高亮层：选中格背景 → 关联区域（同行/列/宫）背景 → 相同数字背景
   - ③ 网格线：细线（小宫格）→ 粗线（大宫格边框）
   - ④ 数字：固定数字（深色）→ 用户填入（蓝色）→ 冲突数字（红色）
   - ⑤ 候选数：三个一行，字号为正式填数的 1/3
4. 实现 `onTouchEvent()` → 计算触摸坐标对应的 row/col，触发回调
5. 定义回调接口 `OnCellSelectedListener`
6. 提供 `setBoardData()` 和 `setHighlightData()` 方法供外部刷新

**关键计算公式**：

```java
// 格子尺寸
float cellSize = getWidth() / 9f;

// 触摸坐标 → 行列
int row = (int)(touchY / cellSize);
int col = (int)(touchX / cellSize);

// 候选数绘制位置（三个一行）
float noteX = col * cellSize + (noteIndex % 3) * (cellSize / 3f) + cellSize / 6f;
float noteY = row * cellSize + (noteIndex / 3) * (cellSize / 3f) + cellSize / 6f;
```

**易错提醒**：
- `[DS-9]` Paint 对象必须在构造方法或 `init()` 中创建，禁止在 `onDraw()` 中 new
- `[DS-5.1]` 绘制顺序不可调换，高亮必须在网格线之前（否则会被线覆盖）
- `[DS-8]` `onTouchEvent` 需校验计算出的 row/col 在 0-8 范围内
- `[DS-5.1.2]` 三层高亮使用不同颜色和透明度，避免视觉混淆

### 4.13 NumberPadView `[DS-5.2, DS-1.3.5]`

**实现步骤**：

1. 在 `activity_main.xml` 中使用 `GridLayout`（3 列）放置 9 个 `Button`
2. 在代码中（或 GameUIController 中）为每个按钮设置点击监听
3. 定义回调接口 `OnNumberInputListener`
4. 点击时调用 `listener.onNumberInput(number)`

**易错提醒**：
- `[DS-5.2, DS-10.1]` 使用 GridLayout + Button 而非自定义 ViewGroup
- 按钮文字为 1-9，布局为 3×3

### 4.14 DialogHelper `[DS-1.3.3]`

**实现步骤**：

1. 构造方法接收 `Context`
2. 使用 `AlertDialog.Builder` 实现三类弹窗：
   - `showSuccessDialog()` → 标题/内容/按钮文案见 `[BP-4.3]`
   - `showFailDialog()`
   - `showNewGameConfirmDialog()`
   - `showCheckResultDialog(int errorCount)` → errorCount==0 和 >0 两种文案

**易错提醒**：
- `[DS-8]` 弹窗显示前检查 Activity 是否处于 finishing 状态，避免 WindowManager 异常
- 弹窗文案统一从 `strings.xml` 读取，不硬编码

### 4.15 GameUIController `[DS-1.3.2]`

**实现步骤**：

1. `init(Activity)` 中完成：
   - `findViewById` 绑定所有视图组件
   - 创建 GameManager、DialogHelper 实例
   - 为 SudokuBoardView 设置 `OnCellSelectedListener`
   - 为 NumberPadView 的按钮设置点击监听
   - 为控制按钮（新游戏/重新开始/撤回/清除/检查）设置点击监听
   - 为难度按钮设置点击监听
   - 尝试 `loadGame()`，无存档则 `newGame(BEGINNER)` `[BP-2.2]`
2. 按 DS §4 时序图实现各事件处理方法：
   - `onCellSelected(row, col)` → 更新选中状态 → 计算高亮 → 刷新棋盘
   - `onNumberInput(number)` → 检查是否有选中格子 → 委托 GameManager → 检查是否完成 → 刷新
   - `onUndoClicked()` → 委托 GameManager.undo() → 刷新
   - `onClearClicked()` → 委托 GameManager.clearCell() → 刷新
   - `onCheckClicked()` → 获取错误数 → 弹窗显示
   - `onNewGameClicked()` → 有进行中游戏则弹确认框 → 确认后生成新游戏
   - `onDifficultySelected(level)` → 同新游戏逻辑
3. `refreshBoard()` → 将 GameState 数据传递给 SudokuBoardView 并 invalidate
4. `updateHighlights(row, col)` → 调用 GameManager 获取三类高亮位置集合 → 传递给 View

**易错提醒**：
- `[DS-4]` `onNumberInput` 在无选中格子时静默忽略
- `[DS-4]` 自动完成检测在每次 `inputNumber` 后执行，完成后自动弹窗
- `[DS-8]` 新游戏生成应考虑在后台线程执行（如果生成耗时超过 16ms 会卡 UI）

### 4.16 MainActivity `[DS-1.3.1]`

**实现步骤**：

1. `onCreate()` → `setContentView` → 创建 GameUIController 并调用 `init(this)`
2. `onPause()` → 调用 GameUIController 触发保存
3. `onResume()` → 调用 GameUIController 触发恢复（如需要）
4. `onKeyDown()` → 捕获数字键(1-9)、方向键、删除键、Ctrl+Z → 委托 GameUIController

**易错提醒**：
- `[DS-1.3.1]` MainActivity 不持有任何游戏逻辑，仅做生命周期和键盘事件的桥接
- `[DS-8]` `onKeyDown` 需过滤非游戏相关按键，返回 `super.onKeyDown()` 处理

### 4.17 GameStorage `[DS-6, DS-1.3.10]`

**实现步骤**：

1. 使用 `SharedPreferences` + `Gson` 实现
2. `saveGameState()` → `Gson.toJson(gameState)` → 写入 SharedPreferences
3. `loadGameState()` → 读取 JSON → `Gson.fromJson()` → 返回 GameState（无数据返回 null）
4. `clearSavedGame()` → 移除对应 key
5. `hasSavedGame()` → 检查 key 是否存在

**易错提醒**：
- `[DS-6]` Gson 序列化 `Set<Integer>` 和 `Stack<Action>` 需验证反序列化后类型正确
- `[DS-8]` `loadGameState()` 需 try-catch，JSON 格式损坏时返回 null 而非崩溃
- `[DS-6]` SharedPreferences 的 key 定义为常量：`private static final String KEY_GAME_STATE = "game_state"`

---

## 5. 资源文件定义

### 5.1 colors.xml `[DS-5.1.2]`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 棋盘背景 -->
    <color name="color_board_background">#FFFFFF</color>

    <!-- 网格线 -->
    <color name="color_line_thin">#CCCCCC</color>
    <color name="color_line_thick">#333333</color>

    <!-- 高亮层 -->
    <color name="color_highlight_selected">#4DC6E8FF</color>      <!-- 选中格：蓝色半透明 -->
    <color name="color_highlight_related">#26C6E8FF</color>       <!-- 关联区域：蓝色低透明 -->
    <color name="color_highlight_same_number">#4DFFEB3B</color>   <!-- 相同数字：黄色半透明 -->

    <!-- 数字颜色 -->
    <color name="color_number_fixed">#333333</color>              <!-- 固定数字：深灰 -->
    <color name="color_number_user">#1976D2</color>               <!-- 用户填入：蓝色 -->
    <color name="color_number_conflict">#D32F2F</color>           <!-- 冲突数字：红色 -->
    <color name="color_number_note">#757575</color>               <!-- 候选数：灰色 -->

    <!-- 按钮 -->
    <color name="color_btn_primary">#1976D2</color>
    <color name="color_btn_primary_text">#FFFFFF</color>
    <color name="color_btn_difficulty_selected">#1976D2</color>
    <color name="color_btn_difficulty_normal">#E0E0E0</color>
</resources>
```

### 5.2 dimens.xml `[DS-5.1]`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- 网格线宽度 -->
    <dimen name="dimen_line_thin">1dp</dimen>
    <dimen name="dimen_line_thick">3dp</dimen>

    <!-- 数字字号 -->
    <dimen name="dimen_number_text_size">20sp</dimen>
    <dimen name="dimen_note_text_size">8sp</dimen>

    <!-- 间距 -->
    <dimen name="dimen_board_margin">16dp</dimen>
    <dimen name="dimen_button_margin">8dp</dimen>
    <dimen name="dimen_section_spacing">12dp</dimen>

    <!-- 按钮 -->
    <dimen name="dimen_number_btn_size">56dp</dimen>
    <dimen name="dimen_control_btn_height">44dp</dimen>
</resources>
```

### 5.3 strings.xml `[BP-4.3]`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Sudoku 2.0</string>

    <!-- 难度名称 -->
    <string name="str_difficulty_beginner">入门</string>
    <string name="str_difficulty_easy">简单</string>
    <string name="str_difficulty_medium">中等</string>
    <string name="str_difficulty_hard">困难</string>
    <string name="str_difficulty_expert">专家</string>

    <!-- 控制按钮 -->
    <string name="str_btn_new_game">新游戏</string>
    <string name="str_btn_restart">重新开始</string>
    <string name="str_btn_undo">撤回</string>
    <string name="str_btn_clear">清除</string>
    <string name="str_btn_check">检查</string>

    <!-- 游戏完成弹窗 -->
    <string name="str_dialog_success_title">🎉 恭喜！</string>
    <string name="str_dialog_success_message">你成功完成了数独！\n难度：%s</string>
    <string name="str_dialog_success_new_game">再来一局</string>
    <string name="str_dialog_success_dismiss">返回</string>

    <!-- 答案错误弹窗 -->
    <string name="str_dialog_fail_title">❌ 答案有误</string>
    <string name="str_dialog_fail_message">请检查后重试</string>
    <!-- 通用按钮文案 -->
    <string name="str_dialog_confirm">确定</string>
    <string name="str_dialog_confirm_action">确认</string>  <!-- 新游戏确认弹窗的确认按钮 -->
    <string name="str_dialog_cancel">取消</string>

    <!-- 新游戏确认弹窗 -->
    <string name="str_dialog_new_game_title">开始新游戏？</string>
    <string name="str_dialog_new_game_message">当前游戏进度将会丢失</string>

    <!-- 手动检查结果弹窗 -->
    <string name="str_dialog_check_title_ok">✅ 检查结果</string>
    <string name="str_dialog_check_title_error">⚠️ 检查结果</string>
    <string name="str_dialog_check_no_error">没有问题，继续保持！</string>
    <string name="str_dialog_check_has_error">当前有 %d 处错误</string>
</resources>
```

### 5.4 activity_main.xml 布局结构 `[BP-4.1]`

```
ConstraintLayout（根布局）
├── TextView                    ← 标题 "Sudoku 2.0"
├── SudokuBoardView             ← 棋盘（宽度 match_parent，高度由 onMeasure 强制正方形）
├── LinearLayout (horizontal)   ← 难度选择行：5 个难度按钮
├── GridLayout (3 columns)      ← 数字键盘：9 个按钮
├── LinearLayout (horizontal)   ← 控制按钮第一行：新游戏 / 重新开始 / 撤回 / 清除
└── Button                      ← 控制按钮第二行：检查
```

---

## 6. 验收检查清单

> 对应 [BP-2.2] 功能详细说明，逐项验收。

### 6.1 核心功能（P0）

- [ ] **9×9 宫格棋盘**：棋盘正确渲染，3×3 宫格分区清晰可辨
- [ ] **唯一解验证**：每次生成的谜题通过 `SudokuValidator.hasUniqueSolution()` 验证
- [ ] **数字按钮 1-9**：3×3 布局，点击后数字填入选中格子
- [ ] **智能填数**：空格子输入 → 正式填数；已有填数再输入 → 转候选数；候选数模式下输入 → 添加/移除候选数
- [ ] **固定数字保护**：选中固定格子后点击数字，无任何反应
- [ ] **选中格高亮**：选中格子有明显背景色区分
- [ ] **关联区域高亮**：选中格子的同行/同列/同宫格子有浅色高亮
- [ ] **相同数字高亮**：选中格子有正式填数时，棋盘上所有相同数字高亮
- [ ] **候选数显示**：候选数三个一行，字号小于正式填数
- [ ] **自动验证**：所有非固定格子填满正式数字后自动验证
- [ ] **结果弹窗**：答案正确显示恭喜弹窗（含难度），错误显示提示弹窗
- [ ] **手动检查**：显示错误数量，0 错误显示"没有问题"
- [ ] **撤回**：撤销上一步操作，包括恢复被自动清除的候选数
- [ ] **新游戏**：有进行中游戏时弹确认框，确认后生成新谜题
- [ ] **清除**：清除当前选中格子的正式填数和候选数
- [ ] **难度选择**：5 个难度级别可切换，切换后生成对应难度新游戏

### 6.2 扩展功能（P1）

- [ ] **冲突提示**：填入数字后，冲突格子标红（基于数独规则，不依赖答案）
- [ ] **候选数自动清除**：填入正式数字后，同行/列/宫的同值候选数自动移除
- [ ] **重新开始**：清除所有用户输入，保留谜题重新开始
- [ ] **键盘输入**：支持数字键、方向键、删除键、Ctrl+Z
- [ ] **游戏进度自动保存**：退出或切后台时自动保存，重新打开时恢复
- [ ] **首次启动默认行为**：无存档时默认生成入门难度游戏

### 6.3 性能指标 `[DS-9]`

- [ ] 谜题生成耗时 < 200ms
- [ ] 棋盘绘制帧率 ≥ 60fps（onDraw 耗时 < 16ms）
- [ ] 操作响应延迟 < 50ms
- [ ] 存档读写耗时 < 100ms

---

**文档版本**：1.0
**创建日期**：2026-02-09
**文档状态**：初稿
**上一阶段**：[Design_Specification.md](Design_Specification.md) - 设计规格书 1.2
