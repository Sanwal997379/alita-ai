#!/data/data/com.termux/files/usr/bin/bash
# ALiTA AI - Termux build helper
# Run from inside the ALiTA-AI folder:  bash termux-build.sh
set -e
pkg update -y && pkg install -y openjdk-17 gradle wget unzip
if [ ! -d "$HOME/android-sdk/platforms" ]; then
  echo "Android SDK ki zaroorat hai. Is script ke neeche wali steps follow karen:"
  echo "1) Termux mein: pkg install x11-repo; or install SDK command-line tools from https://developer.android.com/studio#command-tools"
  echo "2) Extract to \$HOME/android-sdk, then run:"
  echo "   \$HOME/android-sdk/cmdline-tools/bin/sdkmanager --sdk_root=\$HOME/android-sdk \"platforms;android-34\" \"build-tools;34.0.0\""
  exit 1
fi
export ANDROID_HOME="$HOME/android-sdk"
echo "sdk.dir=$ANDROID_HOME" > local.properties
gradle assembleDebug --no-daemon
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
