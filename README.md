# 读首古诗

一个使用 Kotlin 和 Android 原生 View 开发的古诗词阅读 App。

## 项目简介

应用内置古诗词、作者简介和成就数据，支持登录注册、诗词浏览、分类筛选、收藏、感想、浏览历史、阅读统计、语音朗读、个人资料和成就系统。项目采用原生 Android View 和 XML 布局，不使用 WebView。

## 功能说明

### 账号

- 注册、登录、退出登录
- 记住密码
- 已登录时跳过后面的登录页
- 多用户支持，不同用户的资料、收藏、历史等数据按用户名隔离

### 诗词浏览

- 底部导航栏：发现、分类、收藏、个人
- 默认进入发现页
- 每日精选诗词
- 按文体分组的经典阅读列表，支持展开更多
- 分类页搜索
- 按文体、朝代、题材、选集筛选

### 诗词详情

- 标题、朝代、作者、正文
- 注释、译文、赏析、作者简介
- 阅读偏好记录
- 个人感想
- 收藏
- 语音朗读
- 作者页跳转

### 个人功能

- 个人资料展示
- 修改昵称、性别、故乡、生日、学校、年级、签名
- 展示偏好标签
- 已读诗词数量
- 收藏诗词数量
- 浅色 / 深色模式
- 浏览历史
- 个人摘录
- 每日阅读统计
- 成就系统

### 成就系统

- 共 17 条成就
- 按分类展示
- 锁定时显示条件和提示
- 解锁后显示评语
- 段位进度
- 成就完成提示卡，用户手动点击关闭

## 技术栈

- Kotlin
- Android View / XML
- ConstraintLayout
- RecyclerView
- MaterialCardView
- SharedPreferences
- SQLite（SQLiteOpenHelper）
- TextToSpeech
- assets JSON

## 数据存储

| 数据 | 存储位置 | 说明 |
|---|---|---|
| 诗词正文、作者简介、成就配置 | `assets` JSON | 随 APK 打包的只读资源 |
| 浏览历史 | SQLite `poem.db` 的 `history` 表 | 支持按用户查询、去重、按时间排序 |
| 账号、个人资料、收藏、感想 | SharedPreferences | 当前规模下的轻量用户数据 |
| 阅读篇数、阅读时长 | SharedPreferences | 按日期记录 |
| 偏好标签计数 | SharedPreferences | 记录朝代和题材的阅读次数 |
| 成就解锁状态 | SharedPreferences | 每个用户每个成就一个布尔值 |

SQLite 历史表结构：

```sql
CREATE TABLE history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL,
    poem_id TEXT NOT NULL,
    read_time TEXT NOT NULL
)
```

## 目录结构

```text
app/src/main/
├── assets/                         诗词、作者、成就 JSON
├── java/com/example/poem/
│   ├── AchievementActivity.kt      成就页
│   ├── AchievementCard.kt          成就完成提示卡
│   ├── AuthorActivity.kt           作者页
│   ├── DailyReadingActivity.kt     每日阅读统计
│   ├── EditProfileActivity.kt      编辑个人资料
│   ├── ExcerptActivity.kt          个人摘录
│   ├── HistoryActivity.kt          浏览历史
│   ├── HomeActivity.kt             主页面与底部导航
│   ├── MainActivity.kt             登录页
│   ├── PoemDetailActivity.kt       诗词详情
│   ├── RegisterActivity.kt         注册页
│   ├── adapter/                    列表适配器
│   ├── data/                       数据仓库、用户数据、成就管理、SQLite 数据库
│   ├── model/                      Poem、Achievement、HistoryRecord 等数据模型
│   └── ui/                         Fragment 页面和自定义 View
└── res/                            布局、图片、颜色、主题、字符串
```

## 运行方式

1. 使用 Android Studio 打开项目；
2. 等待 Gradle 同步完成；
3. 运行 `app` 模块；
4. 首次使用先注册账号，再登录。

## 环境说明

- 最低 Android 版本：Android 7.0（minSdk 24）
- 目标 SDK：API 37
- 开发语言：Kotlin
- 语音朗读使用系统 TextToSpeech，需要设备安装可用的中文语音引擎

## Git

本项目使用 Git 管理代码，并托管在 GitHub：

https://github.com/2680701977/Pomessssss
