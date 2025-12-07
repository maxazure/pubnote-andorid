# PubNote Android

PubNote 私有笔记系统的 Android 客户端应用。

## 功能特性

- 用户认证 (JWT Token)
- 笔记管理 (创建、编辑、删除、归档、置顶)
- 笔记本分类管理
- 标签系统
- 图片上传和管理
- 全文搜索
- Material Design 3 界面
- 支持深色模式

## 技术栈

- **Kotlin** - 编程语言
- **Jetpack Compose** - 现代声明式 UI 框架
- **Material 3** - 最新设计规范
- **Retrofit + OkHttp** - 网络请求
- **Kotlin Coroutines + Flow** - 异步处理
- **Hilt** - 依赖注入
- **Coil** - 图片加载
- **DataStore** - 本地存储
- **Navigation Compose** - 导航组件

## 项目结构

```
app/src/main/java/com/pubnote/
├── data/
│   ├── api/           # API 接口定义
│   ├── local/         # 本地存储
│   ├── model/         # 数据模型
│   └── repository/    # 数据仓库
├── di/                # 依赖注入模块
├── ui/
│   ├── auth/          # 登录界面
│   ├── notes/         # 笔记列表
│   ├── editor/        # 笔记编辑器
│   ├── notebooks/     # 笔记本管理
│   ├── search/        # 搜索功能
│   ├── settings/      # 设置页面
│   ├── components/    # 通用组件
│   └── theme/         # 主题定义
└── util/              # 工具类
```

## 构建要求

- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 17
- Android SDK 35
- Minimum SDK: 26 (Android 8.0)

## 开始使用

1. 克隆项目
2. 使用 Android Studio 打开项目
3. 同步 Gradle 依赖
4. 运行应用

## API 配置

默认 API 地址配置在 `app/build.gradle.kts`:

```kotlin
buildConfigField("String", "API_BASE_URL", "\"https://pubnote.u.jayliu.co.nz/api/\"")
```

## 登录信息

- 用户名: admin
- 密码: 37100456
