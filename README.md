# FocusTimer - 专注时光

一款基于 Jetpack Compose + Material 3 + Room + Retrofit + DataStore 的 Android 番茄钟/专注计时应用。

## 核心功能

- 番茄钟计时:自由选择专注时长(15-90分钟),实时显示圆形进度
- 专注记录:自动保存每一次完成的专注会话
- 名言警句:启动时自动从网络获取励志名言
- 历史统计:查看总专注次数、总时长、分类统计排行
- 自定义分类:创建个人化的任务分类(学习/工作/运动/阅读等)
- 主题切换:支持跟随系统/浅色/深色三种模式
- 偏好设置:使用 DataStore 保存默认时长、主题等用户偏好
- 备注功能:为每次专注记录添加个人感想

## 技术栈

- **UI**: Jetpack Compose + Material 3
- **数据持久化**: Room (2张表: focus_sessions, categories)
- **用户偏好**: DataStore Preferences
- **网络**: Retrofit + OkHttp + Moshi (API: api.quotable.io)
- **异步**: Kotlin Coroutines
- **架构**: MVVM + Repository + StateFlow
- **导航**: Navigation Compose
- **主题**: 自定义颜色/字体/形状 + 动态取色 + 浅深色模式

## 运行环境

- 最低 Android 版本: API 24 (Android 7.0)
- 推荐 Android 版本: API 34 (Android 14)
- 开发工具: Android Studio Hedgehog (2023.1.1) 或更高
- Kotlin 2.0+, JDK 17

## 运行步骤

1. 克隆仓库:`git clone <仓库地址>`
2. 用 Android Studio 打开项目根目录
3. 等待 Gradle 同步完成
4. 连接模拟器或真机,点击 Run

## 项目结构

```
app/src/main/java/com/example/focustimer/
├── MainActivity.kt
├── FocusTimerApp.kt          # Application - 依赖容器
├── data/
│   ├── network/              # 网络层: Retrofit、API Service、DTO
│   ├── entity/               # Room Entity
│   ├── dao/                  # Room DAO
│   ├── database/             # Room Database
│   └── repository/           # 仓库
├── datastore/                # DataStore
├── navigation/               # Compose Navigation
├── ui/
│   ├── screens/              # 屏幕组件: Home/History/Settings/Detail
│   ├── components/           # 通用组件
│   └── theme/                # 主题: Color/Typography/Shape
├── util/                     # 工具类
└── viewmodel/                # ViewModel + UiState
```
