# Pomelo

Pomelo 是一款面向 PICO OS 6 的空间番茄钟。在共享空间里开启 25 分钟专注，收起成圆形小表盘，抬眼就能看到剩余时间。

## 使用

- 点击「开始专注」启动计时。可以随时暂停、继续或重置。
- 点右下角的双箭头收起面板，点小表盘展开。计时继续，暂停状态也会保留。窗口的移动与可见性由系统管理。
- 珊瑚橙表示专注，薄荷青表示短休息，蓝紫色表示长休息。
- 每完成一轮专注，点击「开始休息」进入 5 分钟短休息。每完成 4 轮，下一次休息延长到 15 分钟。
- 也可以直接切换模式。切换会重置当前倒计时，保留本次会话的已完成轮数。
- 本地计时使用单调时钟。退出应用后不保留进度。

## 本地构建

使用 JDK 21、Android SDK 35、Gradle Wrapper 和 PICO Spatial SDK 6.3.4。将 ANDROID_HOME 指向 Android SDK 目录。

```sh
./gradlew testDebugUnitTest assembleDebug
```

启动 PICO Emulator 6.3 后使用 PICO CLI 安装并运行。若有多个设备，请用 --device 指定目标模拟器。

```sh
pico-cli app install app/build/outputs/apk/debug/app-debug.apk --replace
pico-cli app launch studio.pomelo.timer
```

发布构建运行 `./gradlew assembleRelease`。签名密钥不随源码分发。
