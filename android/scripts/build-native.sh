#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../.." && pwd)"

cd "$REPO_ROOT"

if [ "$#" -gt 0 ]; then
  ABIS=("$@")
else
  ABIS=(arm64-v8a armeabi-v7a x86_64)
fi

TARGET_ARGS=()
for abi in "${ABIS[@]}"; do
  TARGET_ARGS+=(-t "$abi")
done

cargo ndk \
  -P 26 \
  "${TARGET_ARGS[@]}" \
  -o android/app/src/main/jniLibs \
  build -p dpi-mobile-android --release --locked
