# Nginx Lens

[English](README.md) | [中文](README.zh-CN.md)

Nginx Lens 是一个面向 JetBrains IDE 的 Nginx 配置文件编辑插件，提供语法高亮、检查、补全、文档、格式化、代码块插入和 `nginx -t` 校验能力。

## 插件信息

- 插件名称：`Nginx Lens`
- 插件 ID：`com.agomuseum.nginxlens`
- 作者 / Vendor：`CarlRenny`
- 支持文件：`.conf`、`nginx.conf`
- 设置位置：`Settings | Editor | Nginx Lens`

插件会关联 `.conf` 文件以提供 Nginx 语言能力，但文件图标使用 JetBrains IDE 的通用配置文件图标，不覆盖用户原本的 `.conf` 图标体验。插件图标为透明背景。

## 主要功能

- Nginx 配置语法高亮，包括指令、上下文、变量、字符串、注释、数字、正则、括号和分号。
- 常见配置问题检查，包括 `proxy_pass` URL、`root` / `alias` 误用、SSL 证书成对配置、upstream 引用和缺少分号。
- 基于 NGINX 官方指令索引补充指令，用于补全和悬浮文档。
- 缺少分号时支持 Quick Fix 一键添加。
- 指令、变量、MIME 类型和常用参数值补全。
- 指令和内置变量悬浮文档。
- 支持 IDE 原生格式化能力，也可以通过右键菜单执行格式化。
- 支持配置化 `nginx -t` 校验。
- 提供右键菜单代码块插入。
- 支持中文、英文和跟随 IDE 语言。

## 插件设置

打开：

```text
Settings | Editor | Nginx Lens
```

设置项分为：

- 检查
  - 启用语法检查
  - 规则级别
  - 忽略的检查规则
  - 完整配置文件或 include 片段的默认配置上下文
- `nginx -t` 校验
  - Nginx 可执行文件
  - 主配置文件路径
  - 配置根目录
  - 校验超时秒数
- 格式化与补全
  - 缩进大小
  - 格式化时使用 Tab
  - 左花括号位置
  - 多个空行压缩
  - 注释格式化策略
  - 连续 `location` / `server` / `upstream` 块排序
  - 补全常用参数值
- 语言
  - 插件设置语言 + 错误提示语言（文档语言）
  - 可选：自动、英文、中文

`自动` 会尽量跟随 IDE 当前语言环境。选择 `英文` 或 `中文` 后，设置页面、右键菜单、错误提示和文档文本会使用对应语言。

默认配置上下文可以保持为 `自动`。自动模式下，`nginx.conf` 会按完整配置文件解析；`conf.d`、`sites-enabled`、`sites-available`、`default.conf` 等常见片段会按 HTTP 级 include 解析。

## 右键菜单

在 Nginx 配置文件中右键，可以看到：

```text
Nginx Lens
  格式化 Nginx 文件
  使用 nginx -t 校验
  插入 server 块
  插入 location 块
  插入 upstream 块
  插入代理请求头
```

插件默认不绑定额外格式化快捷键，避免和 IDE 或系统已有快捷键冲突。推荐使用 JetBrains IDE 自带的重新格式化代码动作：

```text
Code | Reformat Code
```

Windows / Linux 默认通常是：

```text
Ctrl+Alt+L
```

## 示例配置

示例文件位于：

```text
sample-conf/
```

正常示例：

- `normal-basic-site.conf`
- `normal-cors-preflight.conf`
- `normal-custom-logs.conf`
- `normal-map-rewrite.conf`
- `normal-rate-limit.conf`
- `normal-reverse-proxy.conf`
- `normal-ssl-cache.conf`
- `normal-static-spa.conf`
- `normal-stream-tcp.conf`

异常示例：

- `invalid-argument-count.conf`
- `invalid-advanced-inspections.conf`
- `invalid-block-shape.conf`
- `invalid-context-and-args.conf`
- `invalid-context-misuse.conf`
- `invalid-duplicate-listen-server-name.conf`
- `invalid-include-upstream.conf`
- `invalid-missing-semicolon.conf`
- `invalid-proxy-upstream-reference.conf`
- `invalid-regex-and-quotes.conf`
- `invalid-security-warnings.conf`
- `invalid-unknown-directive.conf`
- `invalid-unmatched-braces.conf`

异常示例中使用中文注释说明错误位置和原因，适合调试语法检查、错误提示、格式化和文档语言切换。

## 编译

使用 Gradle wrapper 构建插件：

```powershell
.\gradlew.bat buildPlugin
```

构建产物位于：

```text
build/distributions/
```

## 本地安装

1. 执行 `.\gradlew.bat buildPlugin`。
2. 打开 JetBrains IDE。
3. 进入 `Settings | Plugins`。
4. 点击齿轮按钮。
5. 选择 `Install Plugin from Disk...`。
6. 选择 `build/distributions/` 下生成的 ZIP。
7. 重启 IDE。

## 运行与调试

启动 IDE 沙箱：

```powershell
.\gradlew.bat runIde
```

在 IntelliJ IDEA 中调试：

1. 打开本项目。
2. 等待 Gradle 导入完成。
3. 打开 Gradle 工具窗口。
4. 运行或调试 `Tasks | intellij platform | runIde`。

也可以启用远程调试：

```powershell
.\gradlew.bat runIde --debug-jvm
```

然后在 IDE 中连接：

```text
localhost:5005
```
