# Modern News App - 架构详解

本文档详细说明了 Modern News App 的架构设计和实现细节,适合深入学习现代 Android 开发架构。

## 目录

1. [架构原则](#架构原则)
2. [分层架构详解](#分层架构详解)
3. [单向数据流 (UDF)](#单向数据流-udf)
4. [状态管理](#状态管理)
5. [依赖注入](#依赖注入)
6. [协程和 Flow](#协程和-flow)
7. [最佳实践](#最佳实践)

## 架构原则

### 关注点分离 (Separation of Concerns)

每一层都有明确的职责:

- **UI Layer**: 只负责显示和用户交互
- **Domain Layer**: 只包含业务逻辑
- **Data Layer**: 只负责数据操作

### 依赖倒置 (Dependency Inversion)

高层模块不依赖低层模块,都依赖抽象:

```kotlin
// Domain Layer 定义接口
interface NewsRepository {
    fun getNews(): Flow<Result<List<News>>>
}

// Data Layer 实现接口
class NewsRepositoryImpl @Inject constructor(
    private val newsDao: NewsDao,
    private val newsApiService: NewsApiService
) : NewsRepository {
    // 实现细节
}

// UI Layer 依赖接口,不依赖实现
@HiltViewModel
class NewsListViewModel @Inject constructor(
    private val repository: NewsRepository // 依赖抽象
) : ViewModel()
```

### 单一职责 (Single Responsibility)

每个类只有一个改变的理由:

- `NewsEntity`: 只负责数据库映射
- `NewsDto`: 只负责网络数据传输
- `News`: 只表达业务概念
- `NewsDao`: 只负责数据库操作
- `NewsApiService`: 只负责网络请求
- `NewsRepository`: 只负责协调数据源

## 分层架构详解

### UI Layer (表现层)

#### 组成部分

1. **UI State (UI 状态)**
   ```kotlin
   data class NewsListUiState(
       val news: List<News> = emptyList(),
       val isLoading: Boolean = false,
       val error: String? = null
   )
   ```
   - 不可变 (immutable)
   - 包含所有 UI 需要的数据
   - 单一数据源

2. **UI Events (UI 事件)**
   ```kotlin
   sealed class NewsListEvent {
       data object Refresh : NewsListEvent()
       data class OnNewsClick(val newsId: String) : NewsListEvent()
   }
   ```
   - 使用 sealed class 保证类型安全
   - 表达用户意图

3. **ViewModel (视图模型)**
   ```kotlin
   @HiltViewModel
   class NewsListViewModel @Inject constructor(
       private val getNewsUseCase: GetNewsUseCase
   ) : ViewModel() {
       private val _uiState = MutableStateFlow(NewsListUiState())
       val uiState: StateFlow<NewsListUiState> = _uiState.asStateFlow()
       
       fun onEvent(event: NewsListEvent) { /* 处理事件 */ }
   }
   ```
   - 持有 UI 状态
   - 处理 UI 事件
   - 调用 Use Cases
   - 生命周期感知

4. **Composable Functions (可组合函数)**
   ```kotlin
   @Composable
   fun NewsListScreen(
       viewModel: NewsListViewModel = hiltViewModel()
   ) {
       val uiState by viewModel.uiState.collectAsStateWithLifecycle()
       // UI 渲染
   }
   ```
   - 无状态 (stateless)
   - 声明式 UI
   - 自动重组

#### 数据流

```
User Action → Event → ViewModel → Use Case → Repository
                ↓
            Update State
                ↓
            UI Recompose
```

### Domain Layer (领域层)

#### 组成部分

1. **Domain Models (领域模型)**
   ```kotlin
   data class News(
       val id: String,
       val title: String,
       // ... 纯粹的业务数据
   )
   ```
   - 不依赖任何框架
   - 表达核心业务概念
   - 易于测试

2. **Repository Interfaces (仓库接口)**
   ```kotlin
   interface NewsRepository {
       fun getNews(forceRefresh: Boolean): Flow<Result<List<News>>>
   }
   ```
   - 定义数据操作契约
   - 不关心实现细节

3. **Use Cases (用例)**
   ```kotlin
   class GetNewsUseCase @Inject constructor(
       private val repository: NewsRepository
   ) {
       operator fun invoke(forceRefresh: Boolean): Flow<Result<List<News>>> {
           return repository.getNews(forceRefresh)
       }
   }
   ```
   - 封装业务逻辑
   - 可复用
   - 单一职责

#### 为什么需要 Use Cases?

**简单场景**: 直接调用 Repository
```kotlin
// ViewModel 中
viewModelScope.launch {
    repository.getNews().collect { /* ... */ }
}
```

**复杂场景**: 使用 Use Case
```kotlin
// Use Case 可以组合多个操作
class SyncNewsUseCase @Inject constructor(
    private val newsRepository: NewsRepository,
    private val userRepository: UserRepository,
    private val analyticsRepository: AnalyticsRepository
) {
    suspend operator fun invoke() {
        // 1. 获取用户偏好
        val preferences = userRepository.getPreferences()
        
        // 2. 根据偏好获取新闻
        val news = newsRepository.getNews(preferences.category)
        
        // 3. 记录分析数据
        analyticsRepository.logSync(news.size)
    }
}
```

### Data Layer (数据层)

#### 组成部分

1. **Data Models**
   - **Entity**: Room 数据库实体
   - **DTO**: 网络数据传输对象

2. **Data Sources**
   - **Local**: Room DAO
   - **Remote**: Retrofit API Service

3. **Repository Implementation**
   ```kotlin
   @Singleton
   class NewsRepositoryImpl @Inject constructor(
       private val newsDao: NewsDao,
       private val newsApiService: NewsApiService
   ) : NewsRepository {
       override fun getNews(forceRefresh: Boolean): Flow<Result<List<News>>> = flow {
           // 1. 从本地数据库获取
           newsDao.getAllNews().collect { entities ->
               emit(Result.success(entities.map { it.toDomainModel() }))
               
               // 2. 根据需要从网络刷新
               if (shouldRefresh(forceRefresh, entities)) {
                   refreshFromNetwork()
               }
           }
       }
   }
   ```

#### 离线优先策略

```
┌─────────────────────────────────────┐
│  1. 立即返回本地缓存                │
│     (快速响应)                      │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│  2. 判断是否需要刷新                │
│     - 强制刷新?                     │
│     - 缓存为空?                     │
│     - 缓存过期?                     │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│  3. 从网络获取最新数据              │
│     (后台执行)                      │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│  4. 更新本地缓存                    │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│  5. Flow 自动发射新数据             │
│     UI 自动更新                     │
└─────────────────────────────────────┘
```

## 单向数据流 (UDF)

### 核心概念

数据只能单向流动,确保数据流向清晰可追踪。

### 完整流程

```
┌──────────────────────────────────────────────────────┐
│                    UI (Compose)                      │
│  - 显示 uiState                                      │
│  - 响应用户操作,发送 Event                          │
└────────────────────┬─────────────────────────────────┘
                     │
                     │ Event (用户意图)
                     ▼
┌──────────────────────────────────────────────────────┐
│                   ViewModel                          │
│  1. 接收 Event                                       │
│  2. 调用 Use Case                                    │
│  3. 处理结果                                         │
│  4. 更新 State                                       │
└────────────────────┬─────────────────────────────────┘
                     │
                     │ Use Case 调用
                     ▼
┌──────────────────────────────────────────────────────┐
│                   Use Case                           │
│  - 执行业务逻辑                                      │
│  - 调用 Repository                                   │
└────────────────────┬─────────────────────────────────┘
                     │
                     │ Repository 调用
                     ▼
┌──────────────────────────────────────────────────────┐
│                  Repository                          │
│  - 协调数据源                                        │
│  - 返回 Flow<Result<T>>                              │
└────────────────────┬─────────────────────────────────┘
                     │
                     │ State (数据)
                     ▼
┌──────────────────────────────────────────────────────┐
│                   ViewModel                          │
│  - 收集 Flow                                         │
│  - 更新 _uiState                                     │
└────────────────────┬─────────────────────────────────┘
                     │
                     │ StateFlow 发射
                     ▼
┌──────────────────────────────────────────────────────┐
│                    UI (Compose)                      │
│  - collectAsStateWithLifecycle()                     │
│  - 自动重组                                          │
└──────────────────────────────────────────────────────┘
```

### 代码示例

```kotlin
// 1. UI 发送事件
Button(onClick = {
    viewModel.onEvent(NewsListEvent.Refresh)
}) {
    Text("Refresh")
}

// 2. ViewModel 处理事件
fun onEvent(event: NewsListEvent) {
    when (event) {
        is NewsListEvent.Refresh -> loadNews(forceRefresh = true)
    }
}

// 3. ViewModel 更新状态
private fun loadNews(forceRefresh: Boolean) {
    viewModelScope.launch {
        getNewsUseCase(forceRefresh).collect { result ->
            _uiState.update { currentState ->
                currentState.copy(news = result.getOrNull() ?: emptyList())
            }
        }
    }
}

// 4. UI 观察状态
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
LazyColumn {
    items(uiState.news) { news ->
        NewsCard(news = news)
    }
}
```

## 状态管理

### StateFlow vs LiveData

| 特性 | StateFlow | LiveData |
|------|-----------|----------|
| 基础 | Kotlin Coroutines | Android Architecture Components |
| 初始值 | 必须提供 | 可选 |
| 操作符 | 丰富 (map, filter, combine 等) | 有限 |
| Compose 集成 | 原生支持 | 需要转换 |
| 生命周期 | 需要手动处理 | 自动处理 |
| 推荐场景 | 新项目,Compose | 传统 View 系统 |

### 最佳实践

1. **私有可变,公开只读**
   ```kotlin
   private val _uiState = MutableStateFlow(UiState())
   val uiState: StateFlow<UiState> = _uiState.asStateFlow()
   ```

2. **使用 update 函数**
   ```kotlin
   _uiState.update { currentState ->
       currentState.copy(isLoading = true)
   }
   ```

3. **生命周期感知收集**
   ```kotlin
   val uiState by viewModel.uiState.collectAsStateWithLifecycle()
   ```

## 依赖注入

### Hilt 组件层级

```
SingletonComponent (Application 生命周期)
    ↓
ActivityRetainedComponent (Activity 配置变化后保留)
    ↓
ViewModelComponent (ViewModel 生命周期)
    ↓
ActivityComponent (Activity 生命周期)
    ↓
FragmentComponent (Fragment 生命周期)
    ↓
ViewComponent (View 生命周期)
```

### 作用域选择

- **@Singleton**: 全局单例 (Database, Network)
- **@ViewModelScoped**: ViewModel 生命周期 (Use Cases)
- **@ActivityScoped**: Activity 生命周期

### 模块组织

```kotlin
// 1. 提供具体实例
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit { /* ... */ }
}

// 2. 绑定接口和实现
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindNewsRepository(
        impl: NewsRepositoryImpl
    ): NewsRepository
}
```

## 协程和 Flow

### 协程作用域

1. **viewModelScope**
   - ViewModel 销毁时自动取消
   - 适合 UI 相关操作

2. **lifecycleScope**
   - Activity/Fragment 生命周期
   - 适合一次性操作

### Flow 操作符

```kotlin
// 转换
newsDao.getAllNews()
    .map { entities -> entities.map { it.toDomainModel() } }
    .catch { emit(emptyList()) }
    .collect { news -> /* ... */ }

// 组合
combine(
    newsFlow,
    favoritesFlow
) { news, favorites ->
    news.map { it.copy(isFavorite = favorites.contains(it.id)) }
}

// 去重
newsFlow
    .distinctUntilChanged()
    .collect { /* ... */ }
```

### 错误处理

```kotlin
// 使用 Result 包装
fun getNews(): Flow<Result<List<News>>> = flow {
    try {
        val data = api.getNews()
        emit(Result.success(data))
    } catch (e: Exception) {
        emit(Result.failure(e))
    }
}

// 使用 catch 操作符
newsDao.getAllNews()
    .catch { e -> emit(emptyList()) }
    .collect { /* ... */ }
```

## 最佳实践

### 1. 模型分离

- **Entity**: 数据库模型
- **DTO**: 网络模型
- **Domain Model**: 业务模型
- **UI Model**: 显示模型 (如需要)

### 2. 错误处理

使用 `Result<T>` 包装:
```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
```

### 3. 资源管理

使用 `viewModelScope` 自动管理:
```kotlin
viewModelScope.launch {
    // 协程会在 ViewModel 清除时自动取消
}
```

### 4. 测试策略

- **Unit Tests**: Domain Layer (Use Cases, Models)
- **Integration Tests**: Data Layer (Repository)
- **UI Tests**: UI Layer (Compose Tests)

### 5. 性能优化

- 使用 `LazyColumn` 而不是 `Column`
- 使用 `key` 参数优化列表性能
- 避免在 Composable 中执行耗时操作
- 使用 `remember` 缓存计算结果

## 总结

这个架构的核心优势:

1. **可维护性**: 清晰的分层,易于理解和修改
2. **可测试性**: 每层都可以独立测试
3. **可扩展性**: 新功能可以轻松添加
4. **可复用性**: Use Cases 和 Repository 可以复用
5. **类型安全**: Kotlin 和 Compose 提供编译时检查

通过遵循这些架构原则和最佳实践,可以构建出高质量、易维护的 Android 应用。
