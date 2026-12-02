# BlocksTV

[English](README.en.md)

BlocksTV 是一款适配 **GenTV 桌面扩展**的 Android TV 方块游戏。用遥控器聚焦桌面第一行的 BlocksTV 图标，就能从卡片续玩上次的对局，或直接从第 1 级、第 10 级开局。同一个 APK 也支持从普通 Android TV 桌面启动。

![GenTV 桌面上的 BlocksTV 继续游戏、01 和 10 卡片](docs/screenshots/gentv-extension.png)

*实机截图，使用 DBX5S Pro（Android 11）和 GenTV 3.7.23。*

## 在 GenTV 中启用

1. 在电视上安装本项目生成的 BlocksTV APK。见[构建与安装](#构建与安装)。
2. 在 GenTV 打开 **桌面内容 → Gen 扩展 → 我的扩展 → BlocksTV → 允许在桌面显示**，确认授权。
3. 将 BlocksTV 图标放到 GenTV 桌面第一行。用遥控器聚焦图标后，按 **↑** 进入卡片区域，再选中卡片并按 **OK**。在应用图标上直接按 **OK** 会打开 BlocksTV 主菜单。

扩展使用 GenTV 的 **GHCP 1** 桌面内容协议。宿主支持网格时显示为网格，否则使用横向卡片行。[GenTV 项目](https://github.com/Elaine-Lynn/GenTV/blob/main/README.zh-CN.md)

## 桌面卡片

| 卡片 | 按下确认键后的行为 |
| --- | --- |
| **继续游戏** | 有存档时以暂停状态恢复对局，再按 **OK** 继续。没有可用存档时打开起始等级选择。 |
| **01** | 以最低速度从第 1 级开局，覆盖上一次存档。 |
| **10** | 以最高速度从第 10 级开局，覆盖上一次存档。 |

从卡片开始对局后，按返回键并确认退出，游戏会保存未完成的对局并回到 GenTV。最高分保存在电视本地，游戏结束时可见。

## 独立游玩与按键

BlocksTV 支持遥控器、手柄和键盘。棋盘为 10×20，支持 10 个起始等级，默认从第 6 级开始。游戏界面和 GenTV 卡片都按系统主语言选择界面语言。主语言为英语时显示英文，其余情况显示简体中文。

| 按键 | 对局中的动作 |
| --- | --- |
| ← / → | 左右移动 |
| ↓ | 按住加速下落 |
| ↑ 或手柄 A / B / X / Y | 旋转 |
| OK / Enter / 方向键中央、播放/暂停键、手柄 Start / L2 | 暂停或继续 |
| 返回键、TCL 遥控器 EXIT、手柄 Select / R2 | 打开或关闭退出确认 |

在菜单中，用方向键或左摇杆选择，用 OK、Enter 或手柄 A / B / X / Y 确认。键盘也可用 WASD 控制方向，用 Esc 返回。[设备与手柄兼容性](docs/COMPATIBILITY_CHECKLIST.zh-CN.md)

![BlocksTV 中文对局画面](fastlane/metadata/android/zh-CN/images/tvScreenshots/2.png)

## 构建与安装

构建需要 **JDK 17** 和 **Android SDK 35**。电视需运行 **Android 6.0（API 23）或更高版本**。

在 Android Studio 中打开本项目，或在项目根目录运行以下命令。

```sh
./gradlew assembleDebug
```

Windows PowerShell 下运行以下命令。

```powershell
.\gradlew.bat assembleDebug
```

将生成的 `app/build/outputs/apk/debug/app-debug.apk` 安装到电视。应用 ID 为 `com.king.blockstv`。发布 APK 需要使用发布密钥签名。

## 来源与许可证

本项目由 King 维护，基于原版 BlocksTV，加入了简体中文界面和 GenTV 桌面扩展。源码采用 MIT 许可证。[原项目](https://github.com/22pumba22/BlocksTV) · [许可证及上游版权声明](LICENSE) · [许可证中文译文](LICENSE.zh-CN.md)

[变更记录](CHANGELOG.zh-CN.md) · [验证报告](docs/VALIDATION.zh-CN.md) · [素材说明](docs/ASSET_NOTES.zh-CN.md) · [F-Droid 发布准备](docs/FDROID.zh-CN.md)

