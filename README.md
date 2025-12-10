# Modern News App - Android 架构演示项目

这是一个用于教学和演示现代 Android 开发架构的完整项目。该应用展示了 Android 开发中的最佳实践和核心架构模式。

## 🎯 项目目标

演示以下现代 Android 架构技术:

1. **分层架构 (Layered Architecture)** - UI、Domain、Data 三层分离
2. **单向数据流 (Unidirectional Data Flow)** - 清晰的数据流向
3. **状态管理 (State Holders)** - ViewModel + StateFlow
4. **协程和 Flow (Coroutines & Flows)** - 异步编程和响应式数据流
5. **依赖注入 (Dependency Injection)** - Hilt 最佳实践

## 📱 应用功能

- 📰 新闻列表展示
- 📖 新闻详情查看
- ⭐ 收藏/取消收藏
- 🌓 支持深色/浅色主题
- 📡 离线缓存支持

## 🏗️ 架构概览

```
┌─────────────────────────────────────────────┐
│           UI Layer (Presentation)           │
│  - Jetpack Compose                          │
│  - ViewModels (StateFlow)                   │
│  - UI State & Events                        │
├─────────────────────────────────────────────┤
│           Domain Layer (Business)           │
│  - Use Cases                                │
│  - Domain Models                            │
│  - Repository Interfaces                    │
├─────────────────────────────────────────────┤
│            Data Layer (Data)                │
│  - Repository Implementations               │
│  - Data Sources (Remote + Local)            │
│  - Room Database                            │
│  - Retrofit API                             │
└─────────────────────────────────────────────┘
```

## 🔑 核心架构模式

### 1. 分层架构 (Layered Architecture)

项目严格遵循三层架构:

- **UI Layer**: 负责显示数据和处理用户交互
  - `ui/screens/` - Compose 屏幕
  - `ui/theme/` - 主题配置
  - ViewModels 管理 UI 状态

- **Domain Layer**: 包含业务逻辑
  - `domain/model/` - 纯粹的业务模型
  - `domain/usecase/` - 用例(业务操作)
  - `domain/repository/` - 仓库接口

- **Data Layer**: 负责数据获取和存储
  - `data/local/` - Room 本地数据库
  - `data/remote/` - Retrofit 网络请求
  - `data/repository/` - 仓库实现

### 2. 单向数据流 (UDF)

```
┌──────────┐      Event      ┌──────────────┐
│    UI    │ ───────────────> │  ViewModel   │
│          │                  │              │
│          │      State       │              │
│          │ <─────────────── │              │
└──────────┘                  └──────────────┘
                                     │
                                     │ Use Case
                                     ▼
                              ┌──────────────┐
                              │  Repository  │
                              └──────────────┘
```

**实现示例**:
- UI 发送 `NewsListEvent.Refresh` 事件
- ViewModel 处理事件,调用 Use Case
- Use Case 从 Repository 获取数据
- ViewModel 更新 `NewsListUiState`
- UI 观察状态变化并重组

### 3. 状态管理

使用 **StateFlow** 管理 UI 状态:

```kotlin
// ViewModel 中
private val _uiState = MutableStateFlow(NewsListUiState())
val uiState: StateFlow<NewsListUiState> = _uiState.asStateFlow()

// UI 中
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
```

**优势**:
- 不可变状态,线程安全
- 生命周期感知
- 自动触发 Compose 重组

### 4. 协程和 Flow

**协程 (Coroutines)**:
```kotlin
viewModelScope.launch {
    // 异步操作,自动管理生命周期
    val result = repository.getData()
}
```

**Flow**:
```kotlin
fun getNews(): Flow<Result<List<News>>> = flow {
    // 响应式数据流
    newsDao.getAllNews().collect { entities ->
        emit(Result.success(entities.map { it.toDomainModel() }))
    }
}
```

### 5. 依赖注入 (Hilt)

**模块化配置**:
- `DatabaseModule` - 提供 Room 数据库
- `NetworkModule` - 提供 Retrofit 和 OkHttp
- `RepositoryModule` - 绑定 Repository 接口和实现

**使用示例**:
```kotlin
@HiltViewModel
class NewsListViewModel @Inject constructor(
    private val getNewsUseCase: GetNewsUseCase
) : ViewModel()
```

## 📂 项目结构

```
app/src/main/java/com/example/modernnewsapp/
├── NewsApplication.kt              # Application 类 (@HiltAndroidApp)
├── MainActivity.kt                 # 主 Activity (@AndroidEntryPoint)
│
├── data/                          # 数据层
│   ├── local/                     # 本地数据源
│   │   ├── dao/                   # Room DAO
│   │   │   └── NewsDao.kt
│   │   ├── entity/                # Room Entity
│   │   │   └── NewsEntity.kt
│   │   └── NewsDatabase.kt        # Room 数据库
│   │
│   ├── remote/                    # 远程数据源
│   │   ├── api/                   # Retrofit API
│   │   │   └── NewsApiService.kt
│   │   └── dto/                   # 数据传输对象
│   │       └── NewsDto.kt
│   │
│   └── repository/                # Repository 实现
│       └── NewsRepositoryImpl.kt
│
├── domain/                        # 领域层
│   ├── model/                     # 领域模型
│   │   └── News.kt
│   ├── repository/                # Repository 接口
│   │   └── NewsRepository.kt
│   └── usecase/                   # 用例
│       ├── GetNewsUseCase.kt
│       └── ToggleFavoriteUseCase.kt
│
├── ui/                            # UI 层
│   ├── screens/                   # 屏幕
│   │   ├── newslist/
│   │   │   ├── NewsListScreen.kt
│   │   │   ├── NewsListViewModel.kt
│   │   │   └── NewsListUiState.kt
│   │   └── newsdetail/
│   │       ├── NewsDetailScreen.kt
│   │       ├── NewsDetailViewModel.kt
│   │       └── NewsDetailUiState.kt
│   │
│   ├── navigation/                # 导航
│   │   └── NavGraph.kt
│   │
│   └── theme/                     # 主题
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
│
└── di/                            # 依赖注入模块
    ├── DatabaseModule.kt
    ├── NetworkModule.kt
    └── RepositoryModule.kt
```

## 🛠️ 技术栈

| 技术 | 用途 | 版本 |
|------|------|------|
| **Kotlin** | 编程语言 | 1.9.20 |
| **Jetpack Compose** | UI 框架 | BOM 2023.10.01 |
| **Hilt** | 依赖注入 | 2.48 |
| **Room** | 本地数据库 | 2.6.1 |
| **Retrofit** | 网络请求 | 2.9.0 |
| **Moshi** | JSON 解析 | 1.15.0 |
| **Coroutines** | 异步编程 | 1.7.3 |
| **Flow** | 响应式流 | - |
| **Coil** | 图片加载 | 2.5.0 |
| **Navigation Compose** | 导航 | 2.7.5 |

## 🚀 开始使用

### 前置要求

- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 17
- Android SDK (minSdk 24, targetSdk 34)

### 配置 API Key

1. 注册 [NewsAPI](https://newsapi.org/) 获取免费 API Key
2. 在 `NewsRepositoryImpl.kt` 中替换 `API_KEY`:

```kotlin
companion object {
    private const val API_KEY = "your_api_key_here"
}
```

### 构建和运行

```bash
# 克隆项目
cd ModernNewsApp

# 使用 Android Studio 打开项目
# 或使用命令行构建
./gradlew assembleDebug

# 运行应用
./gradlew installDebug
```

## 📚 学习要点

### 1. 观察 UDF 实现

查看 `NewsListViewModel.kt`:
- 事件如何被处理
- 状态如何被更新
- UI 如何响应状态变化

### 2. 理解 Flow 的使用

查看 `NewsRepositoryImpl.kt`:
- 如何组合本地和远程数据源
- 离线优先策略的实现
- Flow 的转换和收集

### 3. 学习依赖注入

查看 `di/` 目录:
- 如何配置 Hilt 模块
- 不同作用域的使用
- 接口和实现的绑定

### 4. Compose 最佳实践

查看 `ui/screens/`:
- State hoisting
- 可组合函数的组织
- 生命周期感知的状态收集

## 🎓 教学建议

### 讲解顺序

1. **架构概览** - 从整体到局部介绍三层架构
2. **数据层** - 展示 Room 和 Retrofit 的集成
3. **领域层** - 解释 Use Case 的作用
4. **UI 层** - 演示 UDF 和状态管理
5. **依赖注入** - 展示 Hilt 如何连接各层

### 实践练习

1. 添加新的 Use Case (如搜索功能)
2. 实现下拉刷新
3. 添加分页加载
4. 实现主题切换功能
5. 添加单元测试

## 📖 参考资源

- [Android Architecture Guide](https://developer.android.com/topic/architecture)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Hilt Dependency Injection](https://developer.android.com/training/dependency-injection/hilt-android)
- [Room Database](https://developer.android.com/training/data-storage/room)

## 📝 注意事项

> [!IMPORTANT]
> 这是一个**教学演示项目**,代码中包含大量注释用于解释架构决策。生产环境中可以适当精简注释。

> [!NOTE]
> 项目使用 NewsAPI.org 作为数据源。免费版本有请求限制,建议用于学习和演示。

> [!WARNING]
> API Key 不应该硬编码在代码中。生产环境应使用 BuildConfig 或安全存储方案。

## 🤝 贡献

欢迎提出改进建议和问题!

## 📄 许可证

本项目仅用于教学和学习目的。
