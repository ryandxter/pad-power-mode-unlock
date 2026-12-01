# Pad Power Mode Unlock（平板电池模式解锁）

[English](README.md) | **中文** | [Bahasa Indonesia](README.id.md)

一个 LSPosed 模块，让小米平板电池页面里被藏起来的 **性能模式** 和 **超级省电（Ultra battery saver）** 选项重新出现——这些模式在系统里本来就完整存在，只是小米故意不给按钮。

![图标](docs/icon.png)

## 为什么会有这个模块？

在小米手机上，电池页面有完整的模式选择：*性能模式 / 均衡 / 省电模式 / 超级省电*。

但在运行稳定版 HyperOS/MIUI 的平板上，选择器里只剩下 **均衡** 和 **省电模式**。通过逆向目标设备上的安全中心（SecurityCenter）应用可以确认原因：性能模式选项只有在内部检查 `PowerSaverUtils.isSupportPerformanceMode` 通过时才会加入，而这个检查被硬编码为——只要设备是平板**且**系统是稳定版，就必然失败：

```
SDK > 28 && (!Build.IS_TABLET || buildType != "stable") && miuiVersion > 10
            && persist.sys.power.default.powermode != "unSupported"
```

超级省电选项也被另一个设备支持检查挡住。设备没有任何损坏——只是按钮被收走了。模式本身在系统层面完全可用。

本模块在 `com.miui.securitycenter` 进程内，把这两个真实的支持检查强制返回 `true`，于是小米**原生的**选项——真实的标题、真实的预估续航时间、真实的模式切换动作——会重新出现在选择器里。没有伪造选项，没有重新实现。

## 效果

电池页面的模式选择器将变为：

1. **性能模式** — 系统的高性能配置（`power_mode = high`）
2. **均衡** — 默认模式（`power_mode = middle`）
3. **省电模式** — 标准省电
4. **超级省电** — 小米的 Ultra battery saver

## 已测试设备

- **小米平板 6S Pro**（代号 **sheng**），HyperOS 1.0 `V816.0.8.0.UNXIDXM`，Android 14
- 安全中心 `8.9.1-240321.1.1.pad`（versionCode 100891）
- LSPosed（同时兼容 Vector —— 目前维护中的 LSPosed 分支，两者都使用经典 Xposed API）

> ⚠️ Hook 目标是上述安全中心版本中的混淆类名（`cc.e`、`ke.i`）。安全中心/HyperOS 更新后类名可能改变，模块会静默失效（只记录日志，绝不会让应用崩溃）。欢迎反馈其他设备/版本的情况。

## 要求

- 运行 MIUI/HyperOS 的小米平板（或选项被隐藏的手机）
- Android 14（本构建 minSdk 34）
- 可用的 Xposed 框架：LSPosed 或 Vector
- 作用域：`com.miui.securitycenter`（模块已预先声明）

## 安装

1. 从 [Releases](../../releases) 下载 APK。
2. 安装。
3. 打开 LSPosed/Vector 管理器 → 模块 → 启用 **Pad Power Mode Unlock**（作用域 `com.miui.securitycenter` 应已自动勾选）。
4. 强行停止安全中心（或直接重新打开电池页面）。
5. 打开 设置 → 电池，完整的模式选择器就回来了。

## 工作原理

两个 Hook，均已对照目标安全中心版本的反编译代码与资源文件核实：

| Hook | 真实方法 | 作用 |
| --- | --- | --- |
| `cc.e.f()` | `PowerSaverUtils.isSupportPerformanceMode()` | 加入 *性能模式* 选项（`string/pc_hidemode_performance_title`） |
| `ke.i.C(Context)` | 超级省电支持检查 | 加入 *超级省电* 选项（`string/power_center_super_save_title_text`） |

选择器本身由安全中心的 `com.miui.powercenter.batteryhistory.y`（PowerFeatureViewHolder）构建——本模块只翻转两个支持开关，其余全部交给小米自己的界面完成。

## 构建

无需 Gradle —— 项目用一个 shell 脚本配合 Android SDK 命令行工具即可构建：

```bash
./build.sh
```

脚本会在缺失时下载 Xposed API jar（仅编译期），用 `aapt2` 编译资源，编译并 dex 化 Java 源码，最后用本地生成的密钥库（`tools/release.keystore`，首次运行时创建——请妥善保管，已被 git 忽略）对 APK 进行 zipalign 和签名。

## 许可证

MIT —— 见 [LICENSE](LICENSE)。

## 作者

由 [rvmeur](https://github.com/ryandxter) 制作——起因是某天发现自己的平板电池页面居然只有两个模式。
