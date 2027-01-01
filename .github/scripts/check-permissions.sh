#!/usr/bin/env bash
# #30 — fail CI when a built APK requests a permission that is not on the list.
#
# Adapted from Hesab (Abolfazlrwm/hesab, MIT): an app that promises a small
# permission surface should be unable to grow one by accident. A library's
# merged manifest or a copied <uses-permission> line would otherwise ship
# silently. If a change really needs a new permission, it is added here on
# purpose, in the same PR, with a reason.
#
# Usage: check-permissions.sh app/build/outputs/apk/release/*.apk
# Needs aapt2 from $ANDROID_HOME/build-tools (the newest installed one).
set -euo pipefail

if [ "$#" -eq 0 ]; then
  echo "usage: $0 <apk>..." >&2
  exit 2
fi

aapt2="$(ls -d "${ANDROID_HOME:?ANDROID_HOME is not set}"/build-tools/*/ | sort -V | tail -1)aapt2"

# Everything Tahdig requests, and nothing else. The app-defined
# DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION comes from androidx.core and carries
# the APK's own package name (.debug variants included), so it is appended per
# APK below instead of being listed here. INTERNET is intentionally on this
# list — recipes/shopping use it — and stays exactly one line: no new
# permission may join it unnoticed.
expected_android=(
  android.permission.ACCESS_NETWORK_STATE
  android.permission.CAMERA
  android.permission.INTERNET
  android.permission.POST_NOTIFICATIONS
  android.permission.READ_CALENDAR
  android.permission.RECEIVE_BOOT_COMPLETED
  android.permission.RECORD_AUDIO
  android.permission.SCHEDULE_EXACT_ALARM
  android.permission.WRITE_CALENDAR
)

failed=0
for apk in "$@"; do
  dump="$("$aapt2" dump permissions "$apk" | tr -d '\r')"
  package="$(sed -n 's/^package: //p' <<< "$dump")"
  if [ -z "$package" ]; then
    echo "::error::Could not read the package name of $apk"
    failed=1
    continue
  fi
  mapfile -t requested < <(sed -n "s/^uses-permission[^:]*: name='\([^']*\)'.*/\1/p" <<< "$dump" | sort)
  mapfile -t expected < <(printf '%s\n' "${expected_android[@]}" "$package.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" | sort)
  if ! diff -u <(printf '%s\n' "${expected[@]}") <(printf '%s\n' "${requested[@]}"); then
    echo "::error file=app/src/main/AndroidManifest.xml::The permissions of $apk have changed"
    failed=1
  else
    echo "$apk requests the expected permissions"
  fi
done
exit "$failed"
