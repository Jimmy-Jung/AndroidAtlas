#!/bin/bash
# 정준영 · 2026-12-21
set -eu
cd "$(dirname "$0")"
out=${OUTPUT_DIR:?Set an absolute OUTPUT_DIR}
[[ $out = /* ]] || exit 2
mkdir -p "$out"
sources=(compare.cpp ../native/app/src/main/cpp/bounds.cpp)
common=(-std=c++17 -g -I../native/app/src/main/cpp)
rust=(--edition=2024 --crate-type=staticlib -C panic=abort -g bounds.rs)
case "${1:-host}" in
  host)
    rustc "${rust[@]}" -o "$out/libhost.a"
    clang++ "${common[@]}" -O0 "${sources[@]}" "$out/libhost.a" -o "$out/compare-host"
    ;;
  android)
    bin="${ANDROID_NDK_HOME:?}/toolchains/llvm/prebuilt/${NDK_HOST_TAG:-darwin-x86_64}/bin"
    rustc "${rust[@]}" -C opt-level=2 --target aarch64-linux-android -o "$out/libarm.a"
    "$bin/aarch64-linux-android24-clang++" "${common[@]}" -O2 -static-libstdc++ \
        "${sources[@]}" "$out/libarm.a" -ldl -llog -o "$out/compare-arm64"
    ;;
  *) echo 'use host or android' >&2; exit 2 ;;
esac
