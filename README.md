# Pomelo

一款面向 PICO OS 6 共享空间的本地番茄钟。1.2 提供黄葫芦、落日和脉冲三款表盘。

## 使用

- 点「开始专注」启动 25 分钟倒计时。右下角双箭头可收起为悬浮小表盘，点小表盘展开。移动和可见性由系统管理。
- 点左下角「···」换表盘、试听或关闭结束提示音，也可以重置计时。切换表盘和窗口大小都不打断计时。
- 一轮专注结束后，手动开始 5 分钟短休息。每四轮建议 15 分钟长休息。
- 「专注记录」按天展示近七天的有效时长、完成轮次和明细。暂停和休息不计入，提前结束只累计时长。

偏好和记录存储在应用私有目录，无需登录。计时采用单调时钟。提示音默认开启，播放受媒体音量、应用进程及系统调度影响。关闭或强制终止应用后不能保证准点提醒。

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

发布构建运行 `./gradlew assembleRelease`。签名密钥和上架素材不随源码分发。
