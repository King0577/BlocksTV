# BlocksTV

[简体中文](README.md)

BlocksTV is an Android TV falling-block game with a **GenTV desktop extension**. Focus the BlocksTV icon in the first row of the GenTV home screen to resume a saved game or start at level 1 or 10. The same APK also launches as a standalone Android TV app.

![BlocksTV resume, level 1 and level 10 cards on the GenTV home screen](docs/screenshots/gentv-extension.png)

*The Simplified Chinese home screen on a DBX5S Pro running Android 11 and GenTV 3.7.23.*

## Enable in GenTV

1. Install the BlocksTV APK built from this project on your TV. See [Build and install](#build-and-install).
2. In GenTV, open **Desktop content → Gen Extensions → Installed → BlocksTV → Allow on Home**, then confirm.
3. Place the BlocksTV icon in the first row of the GenTV home screen. Focus it with the remote and press **Up** to enter the card area. Select a card and press **OK**. Pressing **OK** on the app icon opens the BlocksTV main menu.

The extension uses GenTV's **GHCP 1** protocol. GenTV displays a grid when the host supports it and a horizontal card row otherwise. [GenTV project](https://github.com/Elaine-Lynn/GenTV)

## Home screen cards

| Card | What happens when you press OK |
| --- | --- |
| **Resume game** | Restores the saved game in a paused state. Press **OK** again to resume. If no save is available, the card opens the starting-level picker. |
| **01** | Starts a game at level 1, the slowest speed, and replaces the previous save. |
| **10** | Starts a game at level 10, the fastest speed, and replaces the previous save. |

If you open a game from a card, press Back and confirm to save the unfinished game and return to GenTV. The high score stays on the TV and appears on the game-over screen.

## Standalone play and controls

BlocksTV supports TV remotes, gamepads and keyboards. It has a 10×20 board and 10 starting levels, with level 6 selected by default. The game and GenTV cards use English when it is the system's primary language and Simplified Chinese otherwise.

| Input | During a game |
| --- | --- |
| Left / Right | Move |
| Down | Soft drop while held |
| Up or gamepad A / B / X / Y | Rotate |
| OK / Enter / D-pad center, Play/Pause, or gamepad Start / L2 | Pause or resume |
| Back, TCL EXIT, or gamepad Select / R2 | Open or close the exit prompt |

Navigate menus with the D-pad or left stick. Confirm with OK, Enter or gamepad A / B / X / Y. Keyboard players can also use WASD for directions and Esc to go back. [Device and controller compatibility](docs/COMPATIBILITY_CHECKLIST.md)

![BlocksTV gameplay in English](fastlane/metadata/android/en-US/images/tvScreenshots/2.png)

## Build and install

Building requires **JDK 17** and **Android SDK 35**. The TV must run **Android 6.0 (API 23) or later**.

Open the project in Android Studio or run the following command from the project root.

```sh
./gradlew assembleDebug
```

In Windows PowerShell, run the following command.

```powershell
.\gradlew.bat assembleDebug
```

Install the generated `app/build/outputs/apk/debug/app-debug.apk` on the TV. The application ID is `com.king.blockstv`. Release APKs require a release signing key.

## Credits and license

King maintains this fork of BlocksTV, which adds Simplified Chinese localization and the GenTV desktop extension. The source code is available under the MIT License. [Original project](https://github.com/22pumba22/BlocksTV) · [License and upstream copyright notice](LICENSE) · [Simplified Chinese license translation](LICENSE.zh-CN.md)

[Changelog](CHANGELOG.md) · [Validation report](docs/VALIDATION.md) · [Asset notes](docs/ASSET_NOTES.md) · [F-Droid release preparation](docs/FDROID.md)

