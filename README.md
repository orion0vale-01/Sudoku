# Sudoku 2.0 - Android 数独游戏

## 项目概述

Sudoku 2.0 是一个功能完整的 Android 数独游戏应用，基于完整的项目文档（蓝图、设计规格书、编码指南）开发。

## 项目结构

```
Sudoku2.0/
├── app/
│   ├── build.gradle                    # 应用级 Gradle 配置
│   ├── proguard-rules.pro              # ProGuard 混淆规则
│   └── src/main/
│       ├── AndroidManifest.xml         # 应用清单文件
│       ├── java/com/example/sudoku/
│       │   ├── game/                   # 业务逻辑层
│       │   │   ├── GameManager.java    # 游戏核心管理器
│       │   │   ├── SudokuGenerator.java # 数独生成器
│       │   │   ├── SudokuSolver.java   # 数独求解器
│       │   │   └── SudokuValidator.java # 唯一解验证器
│       │   ├── model/                  # 数据模型层
│       │   │   ├── Action.java         # 操作记录
│       │   │   ├── Cell.java           # 格子模型
│       │   │   ├── DifficultyLevel.java # 难度级别
│       │   │   ├── GameState.java      # 游戏状态
│       │   │   └── SudokuBoard.java    # 棋盘模型
│       │   ├── storage/                # 持久化层
│       │   │   └── GameStorage.java    # 游戏存储
│       │   ├── ui/                     # UI 层
│       │   │   ├── DialogHelper.java   # 弹窗管理
│       │   │   ├── GameUIController.java # UI 控制器
│       │   │   └── MainActivity.java   # 主 Activity
│       │   ├── utils/                  # 工具层
│       │   │   ├── ActionHistory.java  # 操作历史
│       │   │   └── Constants.java      # 常量定义
│       │   └── view/                   # 视图层
│       │       ├── NumberPadView.java  # 数字键盘
│       │       └── SudokuBoardView.java # 棋盘视图
│       └── res/                        # 资源文件
│           ├── layout/
│           │   └── activity_main.xml   # 主界面布局
│           └── values/
│               ├── colors.xml          # 颜色定义
│               ├── dimens.xml          # 尺寸定义
│               ├── strings.xml         # 字符串资源
│               └── themes.xml          # 主题定义
├── gradle/wrapper/                     # Gradle Wrapper
│   └── gradle-wrapper.properties
├── build.gradle                        # 项目级 Gradle 配置
├── settings.gradle                     # Gradle 设置
├── Blueprint.md                        # 项目蓝图
├── Design_Specification.md             # 设计规格书
└── Coding_Guidelines.md                # 编码指南
```

## 核心功能

### P0 功能（已实现）

- ✅ **9×9 数独棋盘**：标准数独棋盘，支持触摸选择
- ✅ **唯一解验证**：每个生成的谜题保证有唯一解
- ✅ **智能填数机制**：
  - 空格 + 输入数字 → 正式填数
  - 已有正式填数 + 输入相同数字 → 清空
  - 已有正式填数 + 输入不同数字 → 两个数字都变为候选数
  - 已有候选数 + 输入数字 → 添加/移除候选数
- ✅ **固定数字保护**：谜题初始数字不可编辑
- ✅ **选中格高亮**：选中格子有明显背景色
- ✅ **关联区域高亮**：同行/列/宫格子浅色高亮
- ✅ **相同数字高亮**：相同数字高亮显示
- ✅ **候选数显示**：候选数三个一行，字号小于正式填数
- ✅ **自动验证**：填满后自动验证答案
- ✅ **手动检查**：显示错误数量
- ✅ **撤回功能**：撤销上一步操作
- ✅ **清除功能**：清除选中格子内容
- ✅ **新游戏**：生成新谜题（有确认弹窗）
- ✅ **难度选择**：5 个难度级别（入门/简单/中等/困难/专家）

### P1 功能（已实现）

- ✅ **候选数自动清除**：填入正式数字后，同行/列/宫的同值候选数自动移除
- ✅ **重新开始**：清除所有用户输入，保留谜题
- ✅ **键盘输入**：支持数字键、方向键、删除键、Ctrl+Z
- ✅ **游戏进度自动保存**：退出或切后台时自动保存
- ✅ **首次启动默认行为**：无存档时默认生成入门难度游戏

## 技术栈

- **语言**：Java
- **构建工具**：Gradle 8.2.0
- **最低 SDK**：API 24 (Android 7.0)
- **目标 SDK**：API 34 (Android 14)
- **依赖库**：
  - androidx.appcompat:appcompat:1.6.1
  - com.google.android.material:material:1.11.0
  - androidx.constraintlayout:constraintlayout:2.1.4
  - com.google.code.gson:gson:2.10.1

## 架构设计

项目采用分层架构：

1. **UI 层**：MainActivity、GameUIController、DialogHelper
2. **视图层**：SudokuBoardView、NumberPadView
3. **业务逻辑层**：GameManager、SudokuGenerator、SudokuSolver、SudokuValidator
4. **数据模型层**：Cell、SudokuBoard、GameState、Action、DifficultyLevel
5. **持久化层**：GameStorage（SharedPreferences + Gson）
6. **工具层**：ActionHistory、Constants

## 构建说明

### 前置要求

- Android Studio Arctic Fox 或更高版本
- JDK 8 或更高版本
- Android SDK API 34

### 构建步骤

1. 克隆或下载项目到本地
2. 使用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 连接 Android 设备或启动模拟器
5. 点击 Run 按钮或使用命令：`./gradlew installDebug`

## 文档参考

- **Blueprint.md**：项目蓝图，定义项目目标和功能需求
- **Design_Specification.md**：设计规格书，详细的技术设计文档
- **Coding_Guidelines.md**：编码指南，实现阶段和验收标准

## 开发规范

所有代码严格遵循以下规范：

- 类头注释标注文档出处（[DS-x.x]、[BP-x.x]、[CG-x.x]）
- 关键逻辑添加行内注释说明设计决策
- 遵循单一职责原则，GameManager 是所有状态修改的唯一入口
- 使用 Gson 进行 JSON 序列化/反序列化
- 使用 SharedPreferences 进行游戏状态持久化

## 性能指标

- 谜题生成耗时 < 200ms
- 棋盘绘制帧率 ≥ 60fps
- 操作响应延迟 < 50ms
- 存档读写耗时 < 100ms

## 许可证

本项目仅用于学习和研究目的。

## 版本历史

- **v1.0** (2026-02-09)：初始版本，实现所有 P0 和 P1 功能

---

**开发完成日期**：2026-02-09
**文档版本**：基于 Blueprint 1.3、Design Specification 1.2、Coding Guidelines 1.0
