# 开源项目热门榜单 · Android

把「开源榜单书签导航」网页封装成的安卓 App（WebView 壳）。深色主题、内置离线资源、支持启动页与一键检查更新。

作者 GitHub：[github.com/Znansndn164676](https://github.com/Znansndn164676) · 联系邮箱：2378723591@qq.com

## 下载

在 [Releases](../../releases) 页面下载最新 APK：`开源项目热门榜单-v1.3.apk`

- 支持 Android 7.0+（minSdk 24 / targetSdk 34）
- 仅申请 `INTERNET` 权限
- 安装需允许「未知来源应用」

## 功能

| 功能 | 说明 |
|------|------|
| 内置导航页 | `assets/index.html`，7 个分类 20 个站点，离线也能打开 |
| 每日数据 | 从 `Znansndn164676/oss-rankings` 的 `data.json` 拉取 GitHub Actions 每日更新的榜单变化 |
| 在线抓取 | 页面内每 30 分钟自动抓一次 GitHub Search API（近 7 天新建高星项目） |
| 启动页 | 原生渐变背景 + 图标 + 标题，加载完成后淡出（最少 1.1 秒） |
| 检查更新 | 右下角悬浮按钮：重新加载云端数据并强制抓取一次最新榜单，完成后 Toast 显示状态 |
| 外链处理 | 点击卡片在系统浏览器打开；返回键优先网页后退 |

## 目录结构

```
.
├── android/                    # 安卓工程源码（无 Gradle）
│   ├── AndroidManifest.xml
│   ├── assets/index.html       # 内嵌的导航页
│   ├── assets/update-data.js
│   ├── res/layout/activity_main.xml
│   ├── res/drawable/           # splash_bg / btn_refresh
│   ├── res/mipmap-*/           # 各密度图标
│   ├── res/values/             # 应用名、主题
│   ├── src/com/ossrank/nav/MainActivity.java
│   └── build.sh                # 一键构建脚本
└── release/
    └── 开源项目热门榜单-v1.3.apk
```

## 构建

需要 Android SDK（build-tools 34.0.0、platform android-34）与 JDK 17+：

```bash
ANDROID_HOME=/path/to/android-sdk bash android/build.sh
```

脚本步骤：`aapt2 compile/link` → `javac` → `d8` → 合并 `classes.dex` → `zipalign` → `apksigner`（调试签名）。

## 说明

- 当前使用调试签名（debug keystore），适合个人安装；上架需换发布密钥重新签名。
- 页面数据源为 [Znansndn164676/oss-rankings](https://github.com/Znansndn164676/oss-rankings) 的公开仓库，Actions 每天北京时间 08:00 / 20:00 更新。
