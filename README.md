# BlocksTV

[English](README.en.md)

BlocksTV 是一款支持简体中文和英文的 Android TV 落方块游戏，可独立游玩，也可接入 **GenTV 桌面扩展**。在 GenTV 桌面用遥控器聚焦 BlocksTV 图标，即可从卡片续玩，或直接从第 1 级、第 10 级开局。

首页采用深色渐变背景和立体方块插画，菜单和等级选择会高亮当前遥控器焦点。对局把棋盘放在中央，左侧显示分数、等级和消除行数，右侧显示下一个方块和按键提示。应用图标、电视横幅和 GenTV 卡片也采用同一套视觉风格。

![新版 BlocksTV 首页，显示立体方块和高亮的开始游戏按钮](docs/screenshots/v0.0.2-home.png)

![新版 BlocksTV 对局，棋盘居中，左右分别显示计分和操作提示](docs/screenshots/v0.0.2-gameplay.png)

*v0.0.2 界面实拍，设备为 DBX5S Pro（Android 11）。*

## 在 GenTV 中启用

1. 从 [GitHub 发布页](https://github.com/King0577/BlocksTV/releases/latest)下载 BlocksTV APK 并安装到电视。
2. 在 GenTV 打开 **桌面内容 → Gen 扩展 → 我的扩展 → BlocksTV → 允许在桌面显示**，确认授权。
3. 将 BlocksTV 图标放到 GenTV 桌面第一行。用遥控器聚焦图标后，按 **↑** 进入卡片区域，再选中卡片并按 **OK**。在应用图标上直接按 **OK** 会打开 BlocksTV 主菜单。

扩展使用 GenTV 的 **GHCP 1** 桌面内容协议。宿主支持网格时显示为网格，否则使用横向卡片行。[GenTV 项目](https://github.com/Elaine-Lynn/GenTV/blob/main/README.zh-CN.md)

## 桌面卡片

![新版 GenTV 卡片素材，依次为继续游戏、第 1 级和第 10 级](docs/screenshots/v0.0.2-gentv-cards.png)

*v0.0.2 的 GenTV 卡片素材预览。*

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

## 来源与许可证

本项目由 King 维护，基于原版 BlocksTV，加入了简体中文界面和 GenTV 桌面扩展。源码采用 MIT 许可证。[原项目](https://github.com/22pumba22/BlocksTV) · [许可证及上游版权声明](LICENSE) · [许可证中文译文](LICENSE.zh-CN.md)

[变更记录](CHANGELOG.zh-CN.md) · [验证报告](docs/VALIDATION.zh-CN.md) · [素材说明](docs/ASSET_NOTES.zh-CN.md) · [F-Droid 发布准备](docs/FDROID.zh-CN.md)

