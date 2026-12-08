#!/bin/sh
set -eu

sdk=$1
build_dir=$2
case "$sdk" in
    iphoneos|iphonesimulator) ;;
    *) echo "Unsupported iOS SDK: $sdk" >&2; exit 1 ;;
esac

# A Gradle daemon launched by Xcode may not have Homebrew on PATH.
PATH="$PATH:/opt/homebrew/bin:/usr/local/bin"
export PATH
if ! command -v cmake >/dev/null 2>&1; then
    echo "CMake 3.22.1 or later is required to build the Quick Maths audio core." >&2
    exit 1
fi

core_dir=$(cd "$(dirname "$0")/../core" && pwd)
sdk_path=$(xcrun --sdk "$sdk" --show-sdk-path)
unset SDKROOT ARCHS IPHONEOS_DEPLOYMENT_TARGET
cmake -S "$core_dir" -B "$build_dir" -G "Unix Makefiles" \
    -DCMAKE_SYSTEM_NAME=iOS \
    -DCMAKE_OSX_SYSROOT="$sdk_path" \
    -DCMAKE_OSX_ARCHITECTURES=arm64 \
    -DCMAKE_OSX_DEPLOYMENT_TARGET=15.0 \
    -DCMAKE_BUILD_TYPE=Release
cmake --build "$build_dir" --target quickmaths_audio --parallel
