#!/usr/bin/env bash
# Captures the Play Store screenshots in English and French on the connected device.
# Usage: capture.sh [output dir] (default: build/store-screenshots)
# The app is reset first: its local data is lost. Maestro's output, with the uncropped
# screenshots, stays in <output dir>/raw.
set -euo pipefail

readonly APP_ID="${APP_ID:-com.cyrillrx.rpg}"
readonly FLOW="$(dirname "$0")/store-screenshots.yaml"
readonly OUTPUT_DIR="${1:-build/store-screenshots}"
readonly STATUS_BAR_HEIGHT="${STATUS_BAR_HEIGHT:-160}"
# Height:width of the cropped screenshots: 2:1 for a portrait phone, 9:16 for a landscape tablet.
readonly CROP_RATIO="${CROP_RATIO:-2:1}"
readonly CROP_HEIGHT_PART="${CROP_RATIO%:*}"
readonly CROP_WIDTH_PART="${CROP_RATIO#*:}"
if [[ ! $CROP_RATIO =~ ^[1-9][0-9]*:[1-9][0-9]*$ || ! $STATUS_BAR_HEIGHT =~ ^[0-9]+$ ]]; then
    echo "CROP_RATIO must be height:width (e.g. 9:16) and STATUS_BAR_HEIGHT a pixel count" >&2
    exit 1
fi

device="$(adb get-serialno)"
readonly device
export ANDROID_SERIAL="$device"
stay_on_setting="$(adb shell settings get global stay_on_while_plugged_in)"
readonly stay_on_setting

restore_device() {
    adb shell settings put global stay_on_while_plugged_in "$stay_on_setting"
    adb shell cmd locale set-app-locales "$APP_ID" --locales "''"
}
trap restore_device EXIT

capture_locale() {
    local locale="$1" prefix="$2" unit="$3" spell="$4" monster="$5"
    adb shell pm clear "$APP_ID" >/dev/null
    adb shell cmd locale set-app-locales "$APP_ID" --locales "$locale"
    rm -rf "$OUTPUT_DIR/raw/$prefix"
    rm -f "$OUTPUT_DIR/$prefix-"*.png
    maestro --device "$device" test --test-output-dir="$OUTPUT_DIR/raw/$prefix" \
        -e APP_ID="$APP_ID" -e DISTANCE_UNIT="$unit" -e SPELL_QUERY="$spell" -e MONSTER_QUERY="$monster" "$FLOW"
    find "$OUTPUT_DIR/raw/$prefix" -path '*takeScreenshot*' -name '*.png' | while read -r screenshot; do
        crop_for_play "$screenshot" "$OUTPUT_DIR/$prefix-$(basename "$screenshot")"
    done
    ls "$OUTPUT_DIR/$prefix-"*.png >/dev/null
}

# Keep the top of the app, below the status bar.
crop_for_play() {
    local width height crop_height
    width="$(sips -g pixelWidth "$1" | awk '/pixelWidth/ { print $2 }')"
    height="$(sips -g pixelHeight "$1" | awk '/pixelHeight/ { print $2 }')"
    crop_height=$((width * CROP_HEIGHT_PART / CROP_WIDTH_PART))
    if ((height < crop_height + STATUS_BAR_HEIGHT)); then
        echo "$1 is ${width}x${height}: too short to crop to $CROP_RATIO below the status bar" >&2
        exit 1
    fi

    sips -c "$crop_height" "$width" --cropOffset "$STATUS_BAR_HEIGHT" 0 "$1" --out "$2" >/dev/null
}

mkdir -p "$OUTPUT_DIR"
adb shell svc power stayon true
capture_locale en-US en "Feet" "Fireball" "red dragon"
capture_locale fr-FR fr "Mètres" "Boule de feu" "dragon rouge"
echo "Screenshots written to $OUTPUT_DIR"
