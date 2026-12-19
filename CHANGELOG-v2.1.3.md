# QADB 2.1.3

## Highlights

- Switching devices now stops the old terminal session. Shortcuts use the selected device. Explicit raw adb commands keep their original arguments.
- Streaming Logcat no longer stops after two minutes. Terminal output stays bounded and follows new lines even after 5,000 lines.
- New installations follow the system language for Chinese and use English otherwise. Saved preferences take priority. Switch languages in Settings without restarting.
- Improved translations in Commands, app details, file shortcuts, diagnostics, ADB setup, terminal help and Agent confirmations.
- The updater checks the installer architecture. Release checks now cover SQLite, bundled helpers and both language catalogs.

Choose the Windows ZIP for portable use, or MSI/EXE to install. Choose the macOS DMG for your processor. On Linux, use DEB, RPM or tar.gz. Linux mirroring requires scrcpy. Windows installers lack an Authenticode signature. macOS builds are not notarized.

## 中文说明

- 终端跟随选中的设备，切换时停止旧会话。快捷命令使用选中设备，手动输入的原始 adb 命令保留原参数。
- 修复持续运行的 Logcat 两分钟后停止的问题。终端限制输出缓存，达到 5,000 行后仍可跟随最新输出。
- 首次启动时，中文系统默认使用中文，其他系统使用英文。已保存的语言偏好优先，可在设置中切换。
- 补齐命令中心、应用详情、文件快捷路径、诊断、ADB 环境、终端帮助和智能体确认提示的中英文文案。
- 更新器按 CPU 架构匹配安装包。发布检查覆盖 SQLite、内置辅助程序和中英文资源。

Windows 便携版请选择 ZIP，安装版请选择 MSI 或 EXE。macOS 请按芯片选择 DMG。Linux 提供 DEB、RPM 和 tar.gz，镜像功能需要安装 scrcpy。Windows 安装包未使用 Authenticode 签名，macOS 安装包未经公证。

AI Agent 仍为默认关闭的实验功能。Artemis 运行环境单独安装，基础 ADB 功能不依赖它。
