# F-Droid 发布准备

[English](FDROID.md)

`fastlane/metadata/android` 中提供英文、简体中文和原项目意大利文的商店文案及历史变更记录。意大利文商店页面使用简体中文截图，与意大利语系统上的游戏界面一致。各语言共用图标和电视横幅。构建应用无需安装 Fastlane。

当前工作区的 Gradle Wrapper 为 8.9。使用 JDK 17 和 Android SDK 35 构建发行版。

```sh
sh gradlew assembleRelease
```

未签名 APK 输出到 `app/build/outputs/apk/release/`。F-Droid 可以自行构建和签名。原项目 GitHub 上的调试 APK 不能用作可复现构建的参考文件，因此原发布方案的配方没有将其配置为 `Binaries`。

提交构建配方时应填写包含商店资料的完整提交哈希。上游历史上的 `v0.9` 标签早于商店资料，原配方仍可指定版本名为 `0.9`、版本代码为 `9` 的具体提交。收录预发布版本及选择初始构建提交由 F-Droid 维护者决定。

发布稳定版本时，更新版本名和版本代码，并更新各语言对应的变更记录。稳定标签可以使用 `vX.Y`，测试标签可以使用 `vX.Y-beta1` 以便标签规则筛选。GitHub 的预发布标记不会更改 Git 标签本身。

游戏使用电视遥控器或手柄，无触控操作。原项目在准备发布时未声明广告或追踪库、网络权限、原生代码、专有 SDK、私有 Maven 仓库或 API 密钥。构建仍需要按 F-Droid 流程审查 Kotlin、Android 构建插件和 Kotlin 运行库。提交收录时应说明图标、电视横幅与截图的来源和授权。

- [F-Droid 提交入门](https://f-droid.org/en/docs/Submitting_to_F-Droid_Quick_Start_Guide/)
- [商店介绍、美术资源和截图](https://f-droid.org/en/docs/All_About_Descriptions_Graphics_and_Screenshots/)
- [收录政策](https://f-droid.org/en/docs/Inclusion_Policy/)
