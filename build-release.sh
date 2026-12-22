#!/usr/bin/env bash

set -euo pipefail

script_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
cd "$script_dir"

if [[ -z "${ANDROID_HOME:-}" && -z "${ANDROID_SDK_ROOT:-}" && ! -f "$script_dir/local.properties" && -n "${HOME:-}" ]]; then
    for sdk_dir in "$HOME/Android/Sdk" "$HOME/Library/Android/sdk"; do
        if [[ -d "$sdk_dir" ]]; then
            export ANDROID_HOME="$sdk_dir"
            break
        fi
    done
fi

./gradlew :app:assembleRelease "$@"

printf '\nRelease APK output directory: %s\n' "$script_dir/app/build/outputs/apk/release"
