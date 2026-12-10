#!/bin/bash
set -euo pipefail
package=com.sunantongsan.themestudio.wallpaper
if [[ $1 == 36 ]]; then
    # This emulator starts offline, so its first launch must use the embedded artwork.
    echo 'วิถีไทยเมื่อวันวาน' > /tmp/expected-label
    exit
fi
for attempt in $(seq 1 25); do adb shell run-as com.sunantongsan.themestudio.wallpaper cat shared_prefs/theme-content-v1.xml 2>/dev/null | grep -q revision && break; sleep 2; done
adb logcat -d -s BaanThemePatch
adb shell run-as com.sunantongsan.themestudio.wallpaper cat shared_prefs/theme-content-v1.xml | grep -q revision
adb shell run-as com.sunantongsan.themestudio.wallpaper cat shared_prefs/theme-content-v1.xml > /tmp/theme-state.xml
python3 -c 'import json, xml.etree.ElementTree as X; print(json.loads(X.parse("/tmp/theme-state.xml").find("string[@name=\"manifest\"]").text)["collections"][0]["subtitle"])' > /tmp/expected-label
