# BlocksTV

[简体中文](README.md)

BlocksTV is a falling-block game for Android TV with Simplified Chinese and English support. Play it as a standalone app or enable the **GenTV desktop extension**. Focus the BlocksTV icon on the GenTV home screen to resume a saved game or start at level 1 or 10 directly from a card.

The main menu pairs a dark gradient with a 3D block illustration. A bright highlight marks the focused button as you navigate the menu or level picker with a remote. During play, the board sits between the score, level and cleared-line counters on the left and the next-piece preview and controls on the right. The app icon, TV banner and GenTV cards share the same visual style.

![Redesigned BlocksTV main menu with a 3D block and a highlighted Play button](docs/screenshots/v0.0.2-home.png)

![Redesigned BlocksTV game with a centered board, score panel and control hints](docs/screenshots/v0.0.2-gameplay.png)

*The v0.0.2 interface in Simplified Chinese, captured on a DBX5S Pro running Android 11.*

## Enable in GenTV

1. Download the BlocksTV APK from the [GitHub release page](https://github.com/King0577/BlocksTV/releases/latest) and install it on your TV.
2. In GenTV, open **Desktop content → Gen Extensions → Installed → BlocksTV → Allow on Home**, then confirm.
3. Place the BlocksTV icon in the first row of the GenTV home screen. Focus it with the remote and press **Up** to enter the card area. Select a card and press **OK**. Pressing **OK** on the app icon opens the BlocksTV main menu.

The extension uses GenTV's **GHCP 1** protocol. GenTV displays a grid when the host supports it and a horizontal card row otherwise. [GenTV project](https://github.com/Elaine-Lynn/GenTV)

## Home screen cards

![New GenTV card art for resuming a game or starting at level 1 or 10](docs/screenshots/v0.0.2-gentv-cards.png)

*GenTV card artwork in v0.0.2.*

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

## Credits and license

King maintains this fork of BlocksTV, which adds Simplified Chinese localization and the GenTV desktop extension. The source code is available under the MIT License. [Original project](https://github.com/22pumba22/BlocksTV) · [License and upstream copyright notice](LICENSE) · [Simplified Chinese license translation](LICENSE.zh-CN.md)

[Changelog](CHANGELOG.md) · [Validation report](docs/VALIDATION.md) · [Asset notes](docs/ASSET_NOTES.md) · [F-Droid release preparation](docs/FDROID.md)

