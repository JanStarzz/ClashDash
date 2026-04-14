# ClashDash

Android 客户端，用于远程管理家庭网关上运行的 Clash 代理服务。灵感来自 [Zashboard](https://github.com/Zephyruso/zashboard)。

## 功能

- **概览面板** — 实时上传/下载速度、连接状态、内存占用、活跃连接数
- **代理模式切换** — 规则 / 全局 / 直连一键切换
- **代理节点管理** — 查看所有代理分组，展开选择节点，批量延迟测速，颜色标记延迟
- **连接管理** — 查看活跃连接详情（目标、链路、规则、流量），搜索、关闭单个或全部连接
- **规则查看** — 规则列表展示与搜索
- **实时日志** — 按级别（error/warning/info/debug）着色的实时日志流
- **服务器配置** — 支持自定义地址、端口、API Secret，支持 HTTPS，配置持久化

## 截图

| 概览 | 代理 | 连接 |
|------|------|------|
| 深色主题，Material 3 设计 | 分组折叠/展开，节点测速 | 实时连接列表 |

## 使用方法

1. 从 [Releases](../../releases) 下载最新 APK 安装到手机
2. 打开应用，进入「设置」页
3. 填入 Clash External Controller 信息：
   - **主机地址**: 网关 IP（如 `192.168.1.1`）
   - **端口**: External Controller 端口（默认 `9090`）
   - **密钥**: 如果设置了 `secret`，请一并填入
4. 保存后自动连接，即可在各页面查看和操控代理

## 技术栈

- **语言**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **网络**: Retrofit + OkHttp
- **架构**: MVVM (ViewModel + StateFlow)
- **持久化**: DataStore Preferences
- **最低 SDK**: Android 8.0 (API 26)

## 构建

```bash
# 确保已安装 JDK 17 和 Android SDK (API 34)
export ANDROID_HOME=/path/to/android-sdk
./gradlew assembleDebug
# APK 输出: app/build/outputs/apk/debug/app-debug.apk
```

## Clash API 兼容性

支持标准 Clash RESTful API，兼容以下内核：
- Clash Premium
- Clash Meta (mihomo)
- OpenClash (基于以上内核)

## License

MIT
