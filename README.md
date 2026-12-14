# EasyStudy（五年级错题集 · Android / Kotlin）

原生 Android 应用：Kotlin + Jetpack Compose + Room。支持错题录入（拍照/相册/打字）、今日/本周复习、AI 识题与举一反三。

可用 **Android Studio** 直接打开本仓库根目录 `E:\EasyStudy`。

## 本机运行

1. 安装 [Android Studio](https://developer.android.com/studio)（含 Android SDK、JDK 17）。
2. Open → 选择本仓库根目录。
3. 等待 Gradle Sync，点击 Run。

命令行：

```bat
cd E:\EasyStudy
gradlew.bat assembleDebug
gradlew.bat assembleRelease
```

Release APK 路径：

`app\build\outputs\apk\release\app-release.apk`

未配置 `keystore.properties` 时，release 使用 debug 签名，便于本机与 Jenkins 出包。

可选 `keystore.properties`（勿提交）：

```properties
storeFile=path/to/release.jks
storePassword=***
keyAlias=***
keyPassword=***
```

## Jenkins 构建（本机已部署）

- Jenkins：**http://localhost:8080**
- 任务：**EasyStudy**（工作目录 `E:\EasyStudy`）
- 启动/停止：`E:\Jenkins\start-jenkins.bat` / `stop-jenkins.bat`
- 点击 **Build Now** → 成功后在构建页 **Artifacts** 下载 `app-release.apk`

节点环境：JDK 17、`ANDROID_HOME=D:\Android\Sdk`、Gradle Wrapper 8.9。  
仓库内另有 [`Jenkinsfile`](Jenkinsfile)，可在装好 Pipeline 插件后改为 Pipeline 任务。

## 配置 AI（设置页）

| 项 | 说明 |
|----|------|
| API Base URL | OpenAI 兼容地址 |
| API Key | 加密保存在本机 |
| 视觉 / 文本模型 | 识题与出题批改 |
| 自动识题 | 拍照/选图后自动抽取题干 |

无 Key / 无网络仍可打字录入与本地复习。

## 工程结构

```
app/src/main/java/com/easystudy/app/
  data/          # Room、Repository、图片存储
  ai/            # OpenAI 兼容 client
  domain/        # 模型与掌握度逻辑
  ui/            # Compose 界面与导航
_legacy_expo/    # 原 Expo/TypeScript 对照代码（不参与构建）
Jenkinsfile
```

## 包名

`applicationId`：`com.easystudy.app`
