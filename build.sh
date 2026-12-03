#!/bin/bash
set -euo pipefail

project_dir=$(cd -- "$(dirname -- "$0")" && pwd -P)
bundle=${1:-/Applications/Charles.app}
charles_jar="$bundle/Contents/Java/charles.jar"
expected_hash=1be49047182a3040447dccb6ff51e318cce7d8dc89fc010d63bdaa9abc06b276

[[ -r "$charles_jar" ]] || { printf '找不到 Charles 安装包：%s\n' "$bundle" >&2; exit 1; }
installed_hash=$(/usr/bin/shasum -a 256 "$charles_jar")
[[ ${installed_hash%% *} == "$expected_hash" ]] || {
    printf '%s\n' '当前 Charles 安装包与已验证的 macOS 5.2.3 发行版不同。' >&2
    exit 1
}

# Prefer the tested Intel JDK 22 on Apple Silicon. A user-specified JDK takes priority.
build_jdk=${CHARLES_ZH_JDK:-}
if [[ -z "$build_jdk" && $(/usr/bin/uname -m) == arm64 ]]; then
    build_jdk=$(/usr/libexec/java_home -F -v 22 -a x86_64 2>/dev/null || true)
fi
if [[ -z "$build_jdk" ]]; then
    build_jdk=$(/usr/libexec/java_home -F 2>/dev/null || true)
fi
[[ -n "$build_jdk" && -x "$build_jdk/bin/javac" && -x "$build_jdk/bin/jar" ]] || {
    printf '%s\n' '找不到构建 JDK。请安装 JDK 22 或更新版本，或用 CHARLES_ZH_JDK 指定路径。' >&2
    exit 1
}

mkdir -p "$project_dir/build" "$project_dir/dist"
staging=$(/usr/bin/mktemp -d "$project_dir/build/staging.XXXXXX")
classes="$staging/classes"
overlay="$staging/overlay"
source_dir="$project_dir"
jvm_export=java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED
jar_name=Charles-5.2.3-zh-overlay.jar
launcher_name='启动 Charles 中文注入.command'

mkdir -p "$classes" "$overlay/com/charlesproxy/gui"
"$build_jdk/bin/javac" --add-exports "$jvm_export" -d "$classes" "$source_dir/InstallHook.java"
"$build_jdk/bin/java" --add-exports "$jvm_export" -cp "$classes" InstallHook "$charles_jar" "$overlay"
"$build_jdk/bin/javac" --release 17 -encoding UTF-8 -d "$overlay" "$source_dir/LocalChineseUi.java"
/bin/cp "$source_dir/charles-zh.tsv" "$overlay/com/charlesproxy/gui/"
"$build_jdk/bin/jar" --create --file "$staging/$jar_name" -C "$overlay" com
/usr/bin/unzip -tq "$staging/$jar_name"
/bin/mv "$staging/$jar_name" "$project_dir/dist/$jar_name"
/usr/bin/install -m 755 "$project_dir/$launcher_name" "$project_dir/dist/$launcher_name"
printf '构建完成：%s\n' "$project_dir/dist"
