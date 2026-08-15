# 效率管家（Efficiency）

一个基于 **Kotlin + Jetpack Compose** 的个人效率管理 App，按模块逐步迭代开发。

> **作者**：[bilibili@huxiao_QwQ](https://space.bilibili.com) · 软件内版权声明见"设置 → 关于"

## 功能特性

- ✅ **任务管理**：新建/编辑/完成/滑动删除、优先级（低/中/高）、截止时间
- ✅ **习惯打卡**：每日打卡/取消、每周目标（3/5/7 天）、坚持记录
- ✅ **自动日记**：任务与习惯操作自动生成每日时间线，可补充"今日回顾"与心情
- ✅ **统计激励**：近 7 天完成情况图表、周汇总、分级激励语（颜文字 + 夸奖）
- ✅ **多主题**：6 套主题配色（默认/澎湃蓝/小米橙/鸿蒙蓝/樱花粉/薄荷绿）× 深浅模式
- ✅ **激励通知**：完成任务/打卡即时鼓励，晚间定时总结提醒
- ✅ 本地数据 Room 持久化，无需联网；兼容 Android 8.0+（含 Android 12 及以下）

## 技术栈

| 类别 | 选型 |
| --- | --- |
| 语言 | Kotlin 2.0（AGP 8.7，JDK 21） |
| UI | Jetpack Compose + Material Design 3（含深色主题、Android 12+ 动态取色） |
| 架构 | MVVM 分层（UI / ViewModel / Repository / Data），当前为占位 UI 阶段 |
| 导航 | Navigation Compose 2.8 + 底部导航栏（5 个 Tab） |
| 本地数据库 | Room 2.6 + KSP（骨架已就绪，暂未接入业务） |
| 异步 | Kotlin Coroutines + StateFlow |

## 页面结构（5 Tab + 底部导航）

| Tab | 路由 | 说明 |
| --- | --- | --- |
| 首页 Home | `home` | 默认页：欢迎区 + 今日任务/打卡统计（真实数据）+ 快捷入口 |
| 任务 Tasks | `tasks` | 任务列表：新建/编辑/勾选完成/滑动删除，Room 持久化 |
| 习惯 Habits | `habits` | 习惯列表：每日打卡/取消打卡、新建、滑动删除，Room 持久化 |
| 日记 Diary | `diary` | 自动行为记录（任务/习惯操作时间线）+ 每日回顾补充 |
| 设置 Settings | `settings` | 6 套主题配色（默认/澎湃蓝/小米橙/鸿蒙蓝/樱花粉/薄荷绿）× 深浅模式、激励通知开关、晚间提醒时间、关于 |

统计页从首页快捷入口进入（非底部导航页）：近 7 天完成情况柱状图、周汇总、基于表现生成的分级激励语（颜文字 + 夸奖）。

## 包结构

```text
com.example.efficiency
├── EfficiencyApplication.kt      // Application：持有全局 Room 单例
├── MainActivity.kt               // 唯一 Activity，承载 Compose 界面
├── data                          // Room 骨架（数据库、实体、DAO、仓库接口）
└── ui
    ├── components                // 通用可复用组件（如 FeaturePlaceholder）
    ├── navigation                // Screen 定义 + AppNavigation（底部导航 + NavHost）
    ├── screens
    │   ├── home                  // 首页
    │   ├── tasks                 // 任务
    │   ├── habits                // 习惯
    │   ├── diary                 // 日记
    │   └── settings              // 设置
    └── theme                     // Material 3 主题（Color/Type/Theme）
```

## 架构约定

- **导航集中管理**：`ui/navigation/Screen.kt` 定义五个 Tab 的路由/标签/图标，`AppNavigation.kt` 承载底部导航栏与 NavHost；新增 Tab 只需追加枚举项并注册页面。
- **主题统一**：`EfficiencyTheme` 提供浅色/深色两套配色，Android 12+ 优先使用系统动态取色。
- **依赖方向**：UI → ViewModel → Repository 接口 → Room DAO（后续模块按此扩展）。

## 构建与运行

本机环境说明：Android Studio 已安装；SDK、Gradle 8.9、JDK 21 已放置在项目内（`.android-sdk/`、`.gradle-dist/`），`local.properties` 已指向项目内 SDK。

命令行编译（已通过验证）：

```powershell
$env:JAVA_HOME = "C:\...\android-kotlin-jetpack-compose-app-1-2\.gradle-dist\jdk21"
$env:GRADLE_USER_HOME = "C:\...\.gradle-user"
.\gradlew.bat assembleDebug
```

或直接：

1. 用 Android Studio 打开项目根目录，等待 Gradle 同步完成。
2. 点击 Run 运行 `:app`（默认启动页为首页）。
3. 底部导航栏可在五个页面间切换；系统切换深色模式后应用自动跟随。

## 开源协议

本项目基于 [MIT License](LICENSE) 开源，Copyright (c) 2026 huxiao_QwQ。
你可以自由使用、修改、分发，包括商用，但需保留版权声明。

## 参与贡献

欢迎提交 Issue 与 Pull Request：

- 报告 Bug：说明设备型号、Android 版本与复现步骤
- 功能建议：描述使用场景与期望效果
- 代码贡献：遵循现有 MVVM 分层与包结构，保持 Kotlin 风格一致

## 致谢

感谢使用与关注。如果喜欢这个项目，欢迎在 B 站关注 **huxiao_QwQ**，也欢迎 Star ⭐

## 阶段规划

- [x] 第一阶段：项目基础架构（Gradle、包结构、MainActivity、主题、Navigation）
- [x] 第二阶段：底部导航 + 五个页面框架
- [x] 第三阶段：任务清单模块（CRUD、优先级、截止时间、滑动删除、首页真实统计）
- [x] 第四阶段：习惯打卡模块（打卡/取消、每周目标、首页联动）
- [x] 第五阶段：日记模块（自动事件记录 + 每日回顾，首页联动）
- [x] 第六阶段：统计模块（7 天图表、周汇总、激励语）
- [x] 第七阶段：设置模块（主题切换、即时激励通知、晚间提醒）

## 兼容性

- `minSdk 26`（Android 8.0+），覆盖 Android 12 及以下全部版本
- 动态取色仅 Android 12+（API 31+）启用，低版本自动使用内置配色
- 通知运行时权限仅 Android 13+ 需要，12 及以下直接可用
