# 宝宝学名字 (Baby Learns Names)

一款面向 3-6 岁儿童的中文汉字启蒙学习应用，支持名字设置、汉字认知游戏和笔顺描红练习。

## 功能特性

### 第一阶段：认识汉字
- 听音辨字游戏 — 系统朗读汉字，玩家从多个选项中选出正确汉字
- 汉字展示 — 显示拼音和释义，支持 TTS 语音朗读
- 得分统计与游戏重玩

### 第二阶段：书写练习
- 笔顺动画 — 基于 HanziWriter.js 播放标准笔顺动画
- 田字格描红 — 触控手指在田字格中描红练习
- 竖屏/横屏双模式适配

### 自定义字符管理
- 添加自定义汉字（拼音/释义可自定义）
- 自定义字符优先于内置数据库显示
- 可覆盖数据库中的错误拼音和释义
- 浏览和删除已添加的自定义字符

### 数据库
- 内置 11,000+ 汉字的 SQLite 数据库
- 支持 2-6 个汉字的名字长度
- 自动处理数据库中缺失的汉字（回退显示字符本身）

### TTS 语音
- 支持系统级中文 TTS（小米、OPPO 等主流 Android 设备）
- 开心语调（语速/音调调节）
- 自动发现并使用系统 TTS 引擎

## 项目结构

```
app/src/main/
├── java/com/example/myapplication/
│   ├── MainActivity.kt          # 应用入口
│   ├── MainScreen.kt            # 主导航（状态机 + 主菜单）
│   ├── NameSetupScreen.kt       # 名字设置页面
│   ├── StageOneScreen.kt        # 第一阶段（intro + game）
│   ├── StageTwoScreen.kt        # 第二阶段（intro + practice + hanzi writer）
│   ├── HanziWebView.kt          # HanziWriter.js WebView 封装
│   ├── CustomCharManageScreen.kt # 自定义字符管理页面
│   ├── data/
│   │   └── CharacterDatabaseHelper.kt  # SQLite 数据库操作
│   ├── util/
│   │   ├── TextToSpeechHelper.kt       # TTS 封装
│   │   └── UserPreferences.kt         # SharedPreferences 存储
│   └── ui/theme/
│       ├── Theme.kt  # Compose Theme
│       ├── Color.kt  # 颜色定义
│       └── Type.kt   # 字体定义
├── assets/
│   ├── characters.db          # SQLite 汉字数据库（11,014 字符）
│   ├── hanzi_writer.html     # HanziWriter.js 加载页
│   └── hanzi-writer.min.js   # HanziWriter.js 库
├── res/
│   ├── drawable/              # 图标资源
│   ├── mipmap-*/             # 应用图标
│   ├── values/               # 字符串/主题/颜色
│   └── xml/                  # 备份规则
└── AndroidManifest.xml        # 应用清单（含 TTS queries）
```

## 技术栈

- **语言**: Kotlin
- **UI**: Jetpack Compose (Material Design 3)
- **数据库**: SQLite（内置 11,014 汉字）
- **动画**: HanziWriter.js（内嵌 WebView）
- **语音**: Android TextToSpeech API
- **构建**: Gradle + Kotlin DSL

## 构建要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- Android SDK API 34
- Kotlin 1.9.x
- Gradle 9.x

## 构建命令

```bash
# Debug 构建
./gradlew assembleDebug

# Release 构建（需签名配置）
./gradlew assembleRelease
```

## 应用截图

主要界面包括欢迎/名字设置页、主菜单、第一阶段intro/游戏、第二阶段intro/练习（竖屏/横屏）、自定义字符管理页。

## 开源协议

本项目基于 [MIT License](LICENSE.txt) 开源。