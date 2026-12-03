#!/bin/bash
set -eu

project_dir=$(cd -- "$(dirname -- "$0")" && pwd -P)

fail() {
    printf '%s\n' "$1" >&2
    if [[ -t 0 ]]; then read -r -p '按回车关闭窗口…' || true; fi
    exit 1
}

if /usr/bin/pgrep -x Charles >/dev/null; then
    fail 'Charles 正在运行。请先保存会话并按 ⌘Q 退出。'
fi

/bin/bash "$project_dir/build.sh" || fail '构建失败，请查看上方提示并检查 Charles 与 JDK 版本。'
exec "$project_dir/dist/启动 Charles 中文注入.command"
