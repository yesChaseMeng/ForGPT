# VoiceChat Subtitle — Forge 1.20.1

纯客户端实时字幕原型：读取 Simple Voice Chat 客户端已经解码的远端玩家语音帧，在本地使用 Vosk 离线识别，并计划显示玩家名称与字幕。

## 目标环境

- Minecraft 1.20.1
- Minecraft Forge 47.4.0
- **JDK 17（64 位）**
- Simple Voice Chat Forge 1.20.1，API 2.6.x
- Vosk 中文模型 `vosk-model-small-cn-0.22`
- Gradle 8.8（由项目内启动脚本自动下载）

## Windows 构建

1. 安装 64 位 JDK 17（例如 Eclipse Temurin 17），设置 `JAVA_HOME` 指向 JDK 17 根目录，并把 `%JAVA_HOME%\\bin` 放在 `PATH` 前面。
2. 双击/在终端运行 `gradlew.bat --version`。项目脚本会先检查 Java 主版本必须为 17，然后从阿里云 Gradle 镜像下载 Gradle 8.8；镜像失败时回退到 Gradle 官方站点。下载后会按 Gradle 官方发布的 SHA-256 校验。
3. 执行 `gradlew.bat build`。
4. 构建产物位于 `build\\libs\\`。请优先检查带 `all` classifier 的 shadow jar（包含 Vosk 运行库）。

无需单独安装 Gradle。`gradlew.bat` 是本项目附带的 Windows 引导脚本，会下载并启动固定版本 Gradle；它不是官方生成的 `gradle-wrapper.jar` 启动器，因此项目不包含伪造的 wrapper JAR。

## 中国大陆下载源

- Gradle 分发包：`https://mirrors.aliyun.com/gradle/gradle-8.8-bin.zip`
- Gradle 官方备用源：`https://services.gradle.org/distributions/gradle-8.8-bin.zip`
- Maven Central 依赖：阿里云 `https://maven.aliyun.com/repository/central` 优先，Maven Central 官方仓库兜底。
- ForgeGradle / Forge 依赖仍使用 Forge 官方 Maven；Simple Voice Chat API 使用其作者 Maven 仓库。第三方仓库不保证所有依赖都能被国内镜像完整代理。

Gradle 8.8 的官方 SHA-256：
`a4b4158601f8636cdeeab09bd76afb640030bb5b144aafe261a5e8af027dc612`

## 音频设备：CABLE Input (VB-Audio Virtual Cable)

本模组的设计是从 Simple Voice Chat 的 `ClientReceiveSoundEvent.EntitySound` 读取游戏内收到的 PCM 数据，**不通过 Windows 的扬声器/播放设备做系统回环录音**。因此即使 Windows 输出设备设为 `CABLE Input (VB-Audio Virtual Cable)`，本模组也不需要打开或选择该设备；它不会改变音频路由，也不会把语音送到实体扬声器。

如果将来改用 Windows 系统回环作为备用输入，VB-CABLE 的方向是：播放端选择 `CABLE Input`，录音端选择 `CABLE Output`。但当前实现不使用这条路径，也不需要额外安装音频捕获驱动。

## 语音模型

下载 Vosk `vosk-model-small-cn-0.22` 并解压到：

`<游戏实例>\\config\\voicechat_subtitle\\vosk-model-small-cn-0.22\\`

模型下载页：https://alphacephei.com/vosk/models

模型在本地运行；不使用 AI 云端 API、不上传音频、不提供自动翻译。

## 当前状态与限制

这是早期原型源代码包，**尚未在真实 Forge 1.20.1 + Simple Voice Chat 客户端中编译和运行验证**。本次补充了 JDK 17 检查、Gradle 8.8 引导脚本、中国大陆优先下载源和 VB-CABLE 说明，但这不代表已经产出可安装 JAR。音频分帧结束检测、Vosk 识别质量、玩家名称映射、多人同时发言和 HUD 更新仍需实机测试。
