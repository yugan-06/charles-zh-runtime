#!/bin/bash
set -euo pipefail

bundle='/Applications/Charles.app'
launcher_dir=$(cd -- "$(dirname -- "$0")" && pwd -P)
overlay="$launcher_dir/Charles-5.2.3-zh-overlay.jar"

fail() {
    printf '%s\n' "$1" >&2
    if [[ -t 0 ]]; then read -r -p '按回车关闭窗口…' || true; fi
    exit 1
}

[[ -r "$overlay" ]] || fail '找不到中文汉化文件。请把启动器和汉化 JAR 放在同一目录。'
[[ -r "$bundle/Contents/Java/charles.jar" ]] || fail '请先将原版 Charles 安装到「应用程序」。'

installed_hash=$(/usr/bin/shasum -a 256 "$bundle/Contents/Java/charles.jar")
[[ ${installed_hash%% *} == 1be49047182a3040447dccb6ff51e318cce7d8dc89fc010d63bdaa9abc06b276 ]] ||
    fail '此汉化适配本机的原版 Charles 5.2.3。当前安装包与测试版本不同。'

if /usr/bin/pgrep -x Charles >/dev/null; then
    fail 'Charles 已经运行。请先保存需要的会话并按 ⌘Q 退出，再运行此启动器。'
fi

/usr/bin/open --arch x86_64 \
    --env "JAVA_TOOL_OPTIONS=--patch-module=com.charlesproxy=\"$overlay\"" \
    "$bundle" || fail 'Charles 启动失败。请确认 Rosetta 可以运行。'
