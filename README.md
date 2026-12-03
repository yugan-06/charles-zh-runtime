# Charles Proxy 5.2.3 简体中文汉化（macOS）

非官方的 Charles Proxy 中文界面注入工具。启动器通过 JVM 模块路径加载汉化，直接运行本机安装的 Charles。翻译覆盖主菜单、子菜单、工具栏提示、请求表头，以及端口转发、序列视图设置和组合请求界面。部分诊断消息、提示和内置帮助仍为英文。

Unofficial Simplified Chinese localization for Charles Proxy 5.2.3 on macOS. Build the runtime overlay from your own Charles installation, then launch Charles with the localized interface.

## 新手上手

1. 从 [Charles 官网](https://www.charlesproxy.com/download/) 安装 macOS 版 Charles 5.2.3，将原版放在 `/Applications/Charles.app`。构建器会校验该发行版的 `charles.jar`。
2. 安装 JDK 22 或更新版本。Apple 芯片的 Mac 需要 Rosetta；本项目在 Apple 芯片上用 Intel 版 JDK 22 构建并验证。
3. 点击 GitHub 的 **Code → Download ZIP**，解压后打开项目文件夹。如果 `一键构建并启动.command` 可双击执行，双击即可构建并打开 Charles。
4. 如果下载的脚本没有执行权限，打开 Mac 的「终端」，输入 `cd `（最后有一个空格），把解压后的项目文件夹拖进去，按回车。再输入 `bash '一键构建并启动.command'` 并按回车。
5. 以后可以直接双击 `dist/启动 Charles 中文注入.command`。把 `dist/` 中的启动器和汉化 JAR 一起复制到桌面也可以。如果 Charles 已经在运行，先保存会话并按 `⌘Q` 退出。

只想生成文件时，在项目目录运行 `bash build.sh`，构建后的两个文件都在 `dist/`。

如果安装了多个 JDK，可以显式指定构建所用的 JDK：

```sh
CHARLES_ZH_JDK="/Library/Java/JavaVirtualMachines/jdk-22.jdk/Contents/Home" bash build.sh
```

## UDP 端口转发

打开「代理 → 端口转发…」，点 `+`，将协议设置为 `UDP`，再填写本地监听端口、远程主机和远程端口。用客户端向 Charles 所在主机的此监听端口发送数据。此处配置的是指定端口的 UDP 转发。

## 实现方法

1. `build.sh` 校验本机 `charles.jar` 的 SHA-256。工具栏构造代码与 Charles 的具体发行版有关，构建器用这个校验确认匹配版本。
2. `InstallHook.java` 从本机 JAR 读取工具栏构造类。补丁只在工具栏初始化完成后插入一次对 `LocalChineseUi.install()` 的调用，将该类与汉化代码、词表放入独立的覆盖 JAR。
3. 启动器通过 `JAVA_TOOL_OPTIONS` 给当前 Charles 进程传入 `--patch-module=com.charlesproxy=…`。JVM 从覆盖 JAR 加载中文补丁，默认从 `/Applications/Charles.app` 启动。
4. `LocalChineseUi.java` 在 Swing 的事件派发线程上处理已创建的窗口和菜单，按词表更新可见标签、提示和表头。工具栏先用原有键加载图标，随后翻译按钮提示；表头翻译时保留原有列标识。协议选项、输入值和授权逻辑仍由 Charles 自己处理。

直接从应用程序打开原版 Charles 时，不会加载覆盖 JAR。通过注入启动器打开时才应用翻译。

## 参与翻译

在 `charles-zh.tsv` 每行填写一个英文界面标签及其简体中文翻译，中间用制表符分隔。修改后运行 `bash build.sh` 并从启动器重新打开 Charles。提交 Issue 时可附上菜单路径、原文和译文建议，请先遮盖抓包数据和授权信息。

## 许可证

本仓库的源码和词表使用 [MIT 许可证](LICENSE)。Charles Proxy 是 XK72 的独立软件，需要自行获取。汉化 JAR 由构建器使用本机安装包生成。
