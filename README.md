# Charles Proxy 5.2.3 简体中文汉化（macOS）

非官方的 Charles Proxy 简体中文界面注入工具。汉化覆盖主菜单、子菜单、工具栏提示、请求表头、端口转发、序列视图设置和组合请求。部分诊断消息和内置帮助仍显示英文。

Unofficial Simplified Chinese localization for Charles Proxy 5.2.3 on macOS. Build the runtime overlay from your own Charles installation.

## 新手上手

1. 从 [Charles 官网](https://www.charlesproxy.com/download/) 安装 macOS 版 Charles 5.2.3，将原版放在「应用程序」。准备 JDK 22 或更新版本。Apple 芯片的 Mac 需要 Rosetta，本项目用 Intel 版 JDK 22 构建并验证。
2. 在本页点绿色 **Code → Download ZIP**。下载后双击 ZIP 解压。
3. 打开 Mac 的「终端」，输入 **cd** 再按一个空格，把解压后的项目文件夹拖进终端，按回车。
4. 输入 **bash build.sh** 并按回车。看到「构建完成」后，打开项目里的 **dist** 文件夹，里面有启动器和一个汉化 JAR。
5. 如果 Charles 正在运行，先保存会话，再按 ⌘Q 退出。双击 **启动 Charles 中文注入.command**。可以把 dist 里的两个文件一起复制到桌面。

### 常见问题

- 提示找不到汉化 JAR：把 JAR 和启动器放在同一个文件夹。
- 提示安装包版本不同：请核对 Charles 的版本和安装来源。构建器针对经过验证的 macOS Charles 5.2.3 发行版。
- 双击原版后仍是英文：请用构建生成的中文注入启动器打开。
- 有多个 JDK 时，可以用环境变量 CHARLES_ZH_JDK 指定构建所用的 JDK 安装目录。

### UDP 端口转发

打开「代理 → 端口转发…」，点 **+**，选择 **UDP**，填写本地监听端口、远程主机和远程端口。客户端需要把数据发到 Charles 所在主机的监听端口。

## 实现方法

1. **build.sh** 校验本机 charles.jar 的 SHA-256，确保版本与补丁适配。
2. **InstallHook.java** 读取工具栏构造类，在工具栏初始化完成后插入一次 LocalChineseUi.install() 调用。构建器把补丁类、汉化代码和词表放入独立的覆盖 JAR。
3. 启动器通过 JAVA_TOOL_OPTIONS 传入 --patch-module=com.charlesproxy=…，让 JVM 为本次 Charles 启动加载覆盖 JAR。启动器在 Apple 芯片上通过 Rosetta 运行。
4. **LocalChineseUi.java** 在 Swing 的事件派发线程上更新菜单、界面标签、工具提示和表头。工具栏先按原有键加载图标，随后翻译按钮提示；表头翻译保留原有列标识。TCP、UDP、GET 等标准选项保持原样。

## 参与翻译

修改 **charles-zh.tsv**。每行是一条英文标签和简体中文翻译，中间用制表符分隔。修改后重新构建并从启动器验证。提交 Issue 时可附上菜单路径、原文和译文建议，请遮盖抓包数据和授权信息。

## 许可证

本仓库的源码和词表采用 [MIT 许可证](LICENSE)。Charles Proxy 是 XK72 的独立软件，需要自行获取。覆盖 JAR 在本机生成。
