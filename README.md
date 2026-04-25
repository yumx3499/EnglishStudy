# 本地阅读营 (Local Reading Camp)

一款纯本地的Android应用，用户可以在App内上传音视频和绘本资源，存储在手机本地，支持播放阅读，无需服务器和网络。

## 功能特性

- **课程管理**：创建、编辑、删除课程
- **资源上传**：在App内上传音频、视频、绘本图片
- **本地存储**：所有资源存储在手机内部存储
- **播放阅读**：音频播放、视频播放、绘本翻页阅读
- **进度记录**：记录学习进度和播放位置
- **打卡功能**：每日打卡记录和连续天数

## 技术栈

| 类别 | 技术 |
|------|------|
| 语言 | Kotlin 1.9+ |
| UI框架 | Jetpack Compose |
| 架构模式 | MVVM |
| 数据库 | Room |
| 音频播放 | MediaPlayer |
| 视频播放 | ExoPlayer (Media3) |
| 图片加载 | Coil |
| 依赖注入 | Hilt |
| 异步处理 | Kotlin Coroutines + Flow |

## 环境要求

- Android Studio Hedgehog (2023.1.1) 或更新版本
- JDK 17
- Android SDK 34
- Gradle 8.2

## 构建运行

1. 用 Android Studio 打开项目
2. 等待 Gradle 同步完成
3. 连接 Android 设备或启动模拟器 (API 24+)
4. 点击 Run 运行

## 项目结构

```
app/src/main/java/com/localreading/app/
├── LocalReadingApp.kt           # Application类
├── MainActivity.kt              # 主Activity
├── data/                        # 数据层
│   ├── local/
│   │   ├── database/            # Room数据库
│   │   │   ├── AppDatabase.kt
│   │   │   ├── dao/             # 数据访问对象
│   │   │   └── entity/          # 数据库实体
│   │   └── repository/          # 数据仓库
│   └── model/                   # 数据模型
├── di/                          # 依赖注入模块
├── service/                     # 后台服务
├── ui/                          # UI层
│   ├── theme/                   # 主题
│   ├── navigation/              # 导航
│   ├── home/                    # 首页
│   ├── course/                  # 课程管理
│   ├── lesson/                  # 课时编辑
│   ├── player/                  # 播放页面
│   ├── record/                  # 学习记录
│   └── components/              # 公共组件
└── util/                        # 工具类
```

## 版本

- v1.0.0 - 初始版本
