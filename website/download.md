# 下载

请前往 GitHub Releases 下载最新版本：

[打开 Releases](https://github.com/ludoven/QADB/releases)

## 推荐安装包

| 平台 | 推荐安装包 | 说明 |
| --- | --- | --- |
| Windows | `.msi` | 推荐普通用户使用 |
| Windows | `.exe` | 安装器（便携版请选择 ZIP） |
| Windows | `.zip` | 解压即用（便携包） |
| macOS | `.dmg` | 适用于 macOS 用户 |
| Linux | `.deb` | Debian / Ubuntu / Linux Mint 等发行版 |
| Linux | `.rpm` | Fedora / openSUSE / RHEL 系发行版 |
| Linux | `.tar.gz` | 解压即用（便携包） |

## macOS 打开提示

如果 macOS 提示“无法验证开发者”或“无法打开”，可以在「系统设置」->「隐私与安全性」中允许打开。

## Linux 提示

Linux 版本会优先使用内置 ADB。设备镜像依赖 `scrcpy`，如果安装包内没有对应的 Linux `scrcpy` 资源，请先通过系统包管理器安装 `scrcpy`，或通过 `SCRCPY_PATH` 环境变量指定可执行文件路径。

## 从源码构建

如果你想从源码运行桌面应用，可以在项目根目录执行：

```bash
./gradlew :composeApp:run
```

只验证桌面代码时可关闭 Android helper 子项目，使测试仅依赖 JDK：

```powershell
.\gradlew.bat :composeApp:desktopTest '-Pqadb.includeAndroidHelpers=false'
```

`qadb.includeAndroidHelpers` 默认为 `true`。正常运行和制作安装包时不要关闭；发布产物仍会同步图标与输入法 helper。

## Windows 发布构建

需要 JDK 17 或 21、Python 3.12、Android SDK 36 和 Build Tools 35.0.0。首次发布时，在 PowerShell 中初始化长期辅助 APK 签名，再构建：

```powershell
./scripts/Initialize-ReleaseSigning.ps1
./scripts/Build-WindowsRelease.ps1
```

后续构建只运行第二条命令。产物位于 `build/releases/2.1.3`，包含 MSI、EXE 安装器、ZIP 便携包及 `SHA256SUMS.txt`。构建脚本先执行桌面测试，再制作发行包。

签名材料保存在 `%USERPROFILE%/.qadb/signing`，不进入仓库。`helper-password.xml` 使用当前 Windows 用户的 DPAPI 加密，不能直接搬到另一台机器解密。首次公开发布前，请将 keystore 和解密后的密码备份至安全的密码保管库。后续版本必须复用同一签名，否则已安装的 Android 输入辅助 APK 无法直接升级。不要把密码、密钥或 Base64 内容提交到 Git。

GitHub Actions 需要配置以下 Repository Secrets：

- `QADB_HELPER_KEYSTORE_BASE64`：同一 keystore 的 Base64 内容。
- `QADB_HELPER_STORE_PASSWORD`：keystore 密码。
- `QADB_HELPER_KEY_PASSWORD`：同一密码（PKCS12）。
- `QADB_HELPER_KEY_ALIAS`：`qadb-helper`。

手动触发 Desktop Release Build 可验证各平台产物。推送与应用版本一致的 `v2.1.3` 标签时，工作流在测试和打包成功后创建带校验和的草稿 Release；检查各平台实际安装与启动结果后再公开发布。推送专用稳定发布分支（如 `release/v2.1.3`）会在版本、签名配置、测试、发行包和校验和检查通过后直接公开发布对应版本。Android 辅助 APK 签名不包含 Windows Authenticode 或 macOS 公证。

## 实验 Agent

AI Agent 默认关闭，需要自行配置模型。Artemis 引擎还需要独立准备运行环境和固定补丁，不随 2.1.3 安装包分发；基础 ADB 功能不需要它。真实设备和模型执行应在目标设备上验收，不以离线单元测试替代。

如果只是预览官网，可以执行：

```bash
npm run docs:dev
```
