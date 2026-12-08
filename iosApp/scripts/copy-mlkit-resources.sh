#!/bin/sh
set -eu

# Keep the version and asset SHA-256 values aligned with the SwiftPM release in iosApp.xcodeproj.
release=https://github.com/d-date/google-mlkit-swiftpm/releases/download/9.0.4
cache="$DERIVED_FILE_DIR/mlkit-9.0.4"
destination="$TARGET_BUILD_DIR/$UNLOCALIZED_RESOURCES_FOLDER_PATH"
mkdir -p "$cache" "$destination"
scratch="$(mktemp -d "$cache/download.XXXXXX")"
trap 'rm -rf "$scratch"' EXIT

verify() {
    printf '%s  %s\n' "$1" "$2" | /usr/bin/shasum -a 256 -c - >/dev/null
}

copy_bundle() {
    bundle="$1"
    checksum="$2"
    archive="$cache/$bundle.zip"
    if [ ! -f "$archive" ] || ! verify "$checksum" "$archive"; then
        /usr/bin/curl --fail --silent --show-error --location --connect-timeout 15 --max-time 120 \
            --output "$scratch/$bundle.zip" "$release/$bundle.zip"
        if ! verify "$checksum" "$scratch/$bundle.zip"; then
            printf 'error: ML Kit resource checksum mismatch for %s\n' "$bundle" >&2
            exit 1
        fi
        mv "$scratch/$bundle.zip" "$archive"
    fi
    /usr/bin/ditto -x -k "$archive" "$scratch"
    /usr/bin/ditto "$scratch/$bundle" "$destination/$bundle"
}

copy_bundle MLKitDigitalInkRecognition_resource.bundle bc3039ec8dd52983c5bfef77d8dfbfee9213acc197b40ff668da3b2f268a7e87
copy_bundle SSZipArchive.bundle a1af63eba30c85cdc900988e6a8310262a74036c277bd53adb061366c3803ebf
copy_bundle GoogleToolboxForMac_Privacy.bundle d8e3c57827621625da8e72b19a10382e1969801452d2df383b9f7582444e24ef
copy_bundle GoogleToolboxForMac_Logger_Privacy.bundle 4e6419452b9d492d3eb15f7422ed874472694165d61206ad7c5ee0d42da3f18a
