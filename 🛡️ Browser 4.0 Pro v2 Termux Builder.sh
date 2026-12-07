#!/data/data/com.termux/files/usr/bin/bash
set -e

ROOT="$HOME/Anti-Browser-v3.0"
REPO_SLUG="rafi4152/Anti-Browser-v3.0"

echo "🧹 Cleaning old repository files in $ROOT..."
mkdir -p "$ROOT"
rm -rf "$ROOT/app" "$ROOT/.github/workflows" "$ROOT/build.gradle" "$ROOT/settings.gradle" "$ROOT/gradle.properties" "$ROOT/README.md" "$ROOT/"*.sh

echo "🔧 [v2 Patch] Writing settings.gradle..."
cat << 'B40V2_EOF_SETTINGS_GRADLE' > "$ROOT/settings.gradle"
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Browser-4.0"
include ':app'
B40V2_EOF_SETTINGS_GRADLE

echo "🔧 [v2 Patch] Writing build.gradle..."
cat << 'B40V2_EOF_BUILD_GRADLE' > "$ROOT/build.gradle"
plugins {
    id 'com.android.application' version '8.6.1' apply false
}
B40V2_EOF_BUILD_GRADLE

echo "🔧 [v2 Patch] Writing gradle.properties..."
cat << 'B40V2_EOF_GRADLE_PROPERTIES' > "$ROOT/gradle.properties"
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
B40V2_EOF_GRADLE_PROPERTIES

mkdir -p "$ROOT/app"
echo "🔧 [v2 Patch] Writing app/build.gradle..."
cat << 'B40V2_EOF_APP_BUILD_GRADLE' > "$ROOT/app/build.gradle"
plugins { id 'com.android.application' }

android {
    namespace 'com.rafi.browser40'
    compileSdk 35

    defaultConfig {
        applicationId "com.rafi.browser40"
        minSdk 24
        targetSdk 34
        versionCode 430
        versionName "4.0-Pro-v2"
    }

    buildTypes {
        debug { minifyEnabled false }
        release { minifyEnabled false }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'com.google.android.material:material:1.12.0'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
    implementation 'androidx.webkit:webkit:1.12.1'
    implementation 'androidx.browser:browser:1.8.0'
}
B40V2_EOF_APP_BUILD_GRADLE

mkdir -p "$ROOT/.github/workflows"
echo "🔧 [v2 Patch] Writing .github/workflows/build-v40.yml..."
cat << 'B40V2_EOF__GITHUB_WORKFLOWS_BUILD_V40_YML' > "$ROOT/.github/workflows/build-v40.yml"
name: Build Browser 4.0 Pro v2 APK

on:
  push:
    branches: [ main, master ]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    runs-on: ubuntu-latest
    timeout-minutes: 10
    steps:
      - name: Checkout Repository
        uses: actions/checkout@v4

      - name: Setup JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      - name: Setup Gradle 8.9
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.9'

      - name: Build Browser 4.0 Pro v2 APK
        run: gradle assembleDebug --no-daemon --stacktrace

      - name: Prepare Output APK
        run: |
          cp app/build/outputs/apk/debug/app-debug.apk Browser_4.0.apk
          ls -lh Browser_4.0.apk

      - name: Publish Browser 4.0 Pro v2 to GitHub Releases
        env:
          GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: |
          gh release create "v4.0-pro-v2-b${{ github.run_number }}" Browser_4.0.apk \
            --title "Browser 4.0 Pro v2 — Chameleon 3D & Storm Edition (Build #${{ github.run_number }})" \
            --notes "Browser 4.0 Pro v2 • 30-Min Auto-Morphing 10 3D/Hacker Themes + 6 Fonts • Storm-Speed Draggable/Minimizable Automation • Scoped Video/Media Sniffer (New Tab Play + Clean DL) • X Bottom Bar Restored • SingleTask MainActivity (Zero Duplicate Profile Tasks) • Exact Scroll Memory + Bounce Return + Top-Right Red Stop Button • Protected Bookmarklets Inside Profile • Bulk Import + Export • Live Banned-Reset Checker • Chrome/GoLogin Deduplicated History • Optional DJ Edge Glow & Firebase Cloud Backup • Multi-Pattern Haptic Vibration" \
            --latest
B40V2_EOF__GITHUB_WORKFLOWS_BUILD_V40_YML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_browser40_logo.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BROWSER40_LOGO_XML' > "$ROOT/app/src/main/res/drawable/ic_browser40_logo.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#060A14" android:pathData="M0,0h108v108h-108z" />
    <path android:fillColor="#0F172A" android:strokeColor="#00E5FF" android:strokeWidth="3.8"
        android:pathData="M54,9 L91,25 L91,56 C91,78 75,94 54,101 C33,94 17,78 17,56 L17,25 Z" />
    <path android:fillColor="#0C2434" android:strokeColor="#10B981" android:strokeWidth="2.0"
        android:pathData="M54,16 L84,29 L84,55 C84,73 71,86 54,92 C37,86 24,73 24,55 L24,29 Z" />
    <path android:fillColor="#00E5FF"
        android:pathData="M35,35 L44,35 L55,50 L66,35 L73,35 L59,54 L74,74 L65,74 L53,58 L41,74 L34,74 L49,54 Z" />
    <path android:fillColor="#10B981" android:pathData="M41,35 L45,35 L67,74 L63,74 Z" />
    <path android:fillColor="#F59E0B" android:pathData="M54,23 m-2.8,0 a2.8,2.8 0 1,0 5.6,0 a2.8,2.8 0 1,0 -5.6,0" />
    <path android:fillColor="#00E5FF" android:pathData="M54,84 m-2.8,0 a2.8,2.8 0 1,0 5.6,0 a2.8,2.8 0 1,0 -5.6,0" />
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BROWSER40_LOGO_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_trash.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TRASH_XML' > "$ROOT/app/src/main/res/drawable/ic_trash.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TRASH_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_bulk.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BULK_XML' > "$ROOT/app/src/main/res/drawable/ic_bulk.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M18,7l-1.41,-1.41 -6.34,6.34 1.41,1.41L18,7zM22.24,5.59L11.66,16.17 7.48,12l-1.41,1.41L11.66,19l12,-12 -1.42,-1.41zM0.41,13.41L6,19l1.41,-1.41L1.83,12 0.41,13.41z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BULK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_add.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_ADD_XML' > "$ROOT/app/src/main/res/drawable/ic_add.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_ADD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_play.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_PLAY_XML' > "$ROOT/app/src/main/res/drawable/ic_play.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M8,5v14l11,-7z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_PLAY_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_stop.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_STOP_XML' > "$ROOT/app/src/main/res/drawable/ic_stop.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M6,6h12v12H6z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_STOP_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_shield.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SHIELD_XML' > "$ROOT/app/src/main/res/drawable/ic_shield.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M12,1L3,5v6c0,5.55 3.84,10.74 9,12 5.16,-1.26 9,-6.45 9,-12V5l-9,-4z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SHIELD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_split.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SPLIT_XML' > "$ROOT/app/src/main/res/drawable/ic_split.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M3,3h18v8H3V3zM3,13h18v8H3v-8z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SPLIT_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_back.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BACK_XML' > "$ROOT/app/src/main/res/drawable/ic_back.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BACK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_home.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HOME_XML' > "$ROOT/app/src/main/res/drawable/ic_home.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HOME_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_more.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_MORE_XML' > "$ROOT/app/src/main/res/drawable/ic_more.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zm0,2c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zm0,6c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_MORE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_tune.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TUNE_XML' > "$ROOT/app/src/main/res/drawable/ic_tune.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M3,17v2h6v-2H3zM3,5v2h10V5H3zm10,16v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zm14,4v-2H11v2h10zm-6,-4h2V7h4V5h-4V3h-2v6z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TUNE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_bolt.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BOLT_XML' > "$ROOT/app/src/main/res/drawable/ic_bolt.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M7,2v11h3v9l7,-12h-4l4,-8z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BOLT_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_folder.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_FOLDER_XML' > "$ROOT/app/src/main/res/drawable/ic_folder.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M10,4H4c-1.1,0 -1.99,0.9 -1.99,2L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2h-8l-2,-2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_FOLDER_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_grid.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_GRID_XML' > "$ROOT/app/src/main/res/drawable/ic_grid.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M4,8h4V4H4v4zm6,12h4v-4h-4v4zm-6,0h4v-4H4v4zm0,-6h4v-4H4v4zm6,0h4v-4h-4v4zm6,-10v4h4V4h-4zm-6,4h4V4h-4v4zm6,6h4v-4h-4v4zm0,6h4v-4h-4v4z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_GRID_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_history.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HISTORY_XML' > "$ROOT/app/src/main/res/drawable/ic_history.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M13,3c-4.97,0 -9,4.03 -9,9H1l3.89,3.89 0.07,0.14L9,12H6c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9zm-1,5v5l4.28,2.54 0.72,-1.21 -3.5,-2.08V8H12z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HISTORY_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_cyan.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_CYAN_XML' > "$ROOT/app/src/main/res/drawable/bg_card_cyan.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#0E3554" android:endColor="#081A2E" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#00E5FF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_CYAN_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_emerald.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_EMERALD_XML' > "$ROOT/app/src/main/res/drawable/bg_card_emerald.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#0C3D31" android:endColor="#071E19" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#10B981" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_EMERALD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_gold.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_GOLD_XML' > "$ROOT/app/src/main/res/drawable/bg_card_gold.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#422E0B" android:endColor="#1F1607" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#F59E0B" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_GOLD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_purple.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PURPLE_XML' > "$ROOT/app/src/main/res/drawable/bg_card_purple.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#2E1954" android:endColor="#160C2B" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#A855F7" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PURPLE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_pink.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PINK_XML' > "$ROOT/app/src/main/res/drawable/bg_card_pink.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#471435" android:endColor="#220A1A" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#EC4899" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PINK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_blue.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BLUE_XML' > "$ROOT/app/src/main/res/drawable/bg_card_blue.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#142B59" android:endColor="#0A1630" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#3B82F6" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BLUE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_highlight.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_HIGHLIGHT_XML' > "$ROOT/app/src/main/res/drawable/bg_card_highlight.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#4C1D95" android:endColor="#0E4F6E" />
            <corners android:radius="16dp" />
            <stroke android:width="2.2dp" android:color="#00E5FF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_HIGHLIGHT_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_obsidian.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_OBSIDIAN_XML' > "$ROOT/app/src/main/res/drawable/bg_card_obsidian.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#152138" android:endColor="#0C1322" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#2C4369" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_OBSIDIAN_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_running.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_RUNNING_XML' > "$ROOT/app/src/main/res/drawable/bg_card_running.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#0D382B" android:endColor="#081C17" />
            <corners android:radius="16dp" />
            <stroke android:width="2dp" android:color="#00FF9D" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_RUNNING_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_banned.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BANNED_XML' > "$ROOT/app/src/main/res/drawable/bg_card_banned.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#991B1B" android:endColor="#450A0A" />
            <corners android:radius="16dp" />
            <stroke android:width="2dp" android:color="#FF1744" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BANNED_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_input_dark.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_INPUT_DARK_XML' > "$ROOT/app/src/main/res/drawable/bg_input_dark.xml"
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#0F182B" />
    <corners android:radius="12dp" />
    <stroke android:width="1.2dp" android:color="#2A4066" />
</shape>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_INPUT_DARK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_primary.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PRIMARY_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_primary.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#10B981" android:endColor="#059669" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#6EE7B7" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PRIMARY_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_cyan.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_CYAN_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_cyan.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#00E5FF" android:endColor="#0284C7" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#BAE6FD" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_CYAN_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_gold.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_GOLD_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_gold.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#F59E0B" android:endColor="#B45309" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#FDE68A" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_GOLD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_purple.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PURPLE_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_purple.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#A855F7" android:endColor="#6D28D9" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#DDD6FE" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PURPLE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_danger.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_DANGER_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_danger.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#F43F5E" android:endColor="#BE123C" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#FDA4AF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_DANGER_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_surface.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_SURFACE_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_surface.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#1C2942" android:endColor="#111A2E" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#334D75" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_SURFACE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_floating_orb.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_FLOATING_ORB_XML' > "$ROOT/app/src/main/res/drawable/bg_floating_orb.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#66FFFFFF">
    <item>
        <shape android:shape="oval">
            <gradient android:angle="315" android:startColor="#00E5FF" android:endColor="#8B5CF6" />
            <stroke android:width="2dp" android:color="#FFFFFF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_FLOATING_ORB_XML

mkdir -p "$ROOT/app/src/main/res/values"
echo "🔧 [v2 Patch] Writing app/src/main/res/values/colors.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_VALUES_COLORS_XML' > "$ROOT/app/src/main/res/values/colors.xml"
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_main">#060A14</color>
    <color name="bg_bar">#0B1222</color>
    <color name="bg_card">#111B30</color>
    <color name="accent_cyan">#00E5FF</color>
    <color name="accent_green">#10B981</color>
    <color name="accent_gold">#F59E0B</color>
    <color name="accent_purple">#A855F7</color>
    <color name="accent_red">#EF4444</color>
    <color name="txt_primary">#F8FAFC</color>
    <color name="txt_secondary">#94A3B8</color>
</resources>
B40V2_EOF_APP_SRC_MAIN_RES_VALUES_COLORS_XML

mkdir -p "$ROOT/app/src/main/res/values"
echo "🔧 [v2 Patch] Writing app/src/main/res/values/styles.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_VALUES_STYLES_XML' > "$ROOT/app/src/main/res/values/styles.xml"
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Browser40Theme" parent="Theme.AppCompat.NoActionBar">
        <item name="colorPrimary">#00E5FF</item>
        <item name="colorPrimaryDark">#0B1222</item>
        <item name="colorAccent">#10B981</item>
        <item name="android:windowBackground">@color/bg_main</item>
        <item name="android:statusBarColor">@color/bg_bar</item>
        <item name="android:navigationBarColor">@color/bg_bar</item>
    </style>
</resources>
B40V2_EOF_APP_SRC_MAIN_RES_VALUES_STYLES_XML

mkdir -p "$ROOT/app/src/main/res/layout"
echo "🔧 [v2 Patch] Writing app/src/main/res/layout/activity_main.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_MAIN_XML' > "$ROOT/app/src/main/res/layout/activity_main.xml"
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/rootMainFrame"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_main"
    android:fitsSystemWindows="true">

    <LinearLayout
        android:id="@+id/rootMain"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <!-- Top App Bar -->
        <LinearLayout
            android:id="@+id/topBarMain"
            android:layout_width="match_parent"
            android:layout_height="60dp"
            android:background="@color/bg_bar"
            android:elevation="6dp"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="12dp">

            <ImageView
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:contentDescription="Logo"
                android:src="@drawable/ic_browser40_logo" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/tvAppTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:fontFamily="sans-serif-condensed"
                    android:singleLine="true"
                    android:text="Browser 4.0 Pro v2"
                    android:textColor="@color/txt_primary"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvEngineBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:singleLine="true"
                    android:text="X-Shield • 120Hz • 0/500 pts"
                    android:textColor="@color/accent_cyan"
                    android:textSize="10sp" />
            </LinearLayout>

            <ImageButton
                android:id="@+id/btnTopHistory"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_surface"
                android:contentDescription="History"
                android:padding="8dp"
                android:src="@drawable/ic_history" />

            <LinearLayout
                android:id="@+id/btnTopTrash"
                android:layout_width="wrap_content"
                android:layout_height="36dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_surface"
                android:gravity="center"
                android:orientation="horizontal"
                android:paddingHorizontal="9dp">

                <ImageView
                    android:layout_width="15dp"
                    android:layout_height="15dp"
                    android:contentDescription="Trash"
                    android:src="@drawable/ic_trash" />

                <TextView
                    android:id="@+id/tvTrashCount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:text="0"
                    android:textColor="@color/txt_primary"
                    android:textSize="11.5sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnTopBulk"
                android:layout_width="wrap_content"
                android:layout_height="36dp"
                android:background="@drawable/bg_btn_cyan"
                android:gravity="center"
                android:orientation="horizontal"
                android:paddingHorizontal="10dp">

                <ImageView
                    android:layout_width="15dp"
                    android:layout_height="15dp"
                    android:contentDescription="Bulk"
                    android:src="@drawable/ic_bulk" />

                <TextView
                    android:id="@+id/tvBulkLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:text="Bulk"
                    android:textColor="#060B16"
                    android:textSize="11.5sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>

        <!-- Bulk Action Bar -->
        <LinearLayout
            android:id="@+id/bulkActionBar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="#152238"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="7dp"
            android:visibility="gone">

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnSelectAll"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_surface"
                android:paddingHorizontal="8dp"
                android:text="সব সিলেক্ট"
                android:textAllCaps="false"
                android:textColor="@color/txt_primary"
                android:textSize="11sp" />

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnBulkImport"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_gold"
                android:paddingHorizontal="8dp"
                android:text="📥 Import"
                android:textAllCaps="false"
                android:textColor="#060B16"
                android:textSize="11sp"
                android:textStyle="bold" />

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnBulkLaunch10"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_primary"
                android:paddingHorizontal="8dp"
                android:text="▶ রান"
                android:textAllCaps="false"
                android:textColor="#060B16"
                android:textSize="11sp"
                android:textStyle="bold" />

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnBulkHub"
                android:layout_width="0dp"
                android:layout_height="34dp"
                android:layout_weight="1"
                android:background="@drawable/bg_btn_cyan"
                android:text="⚡ বাল্ক (0)"
                android:textAllCaps="false"
                android:textColor="#060B16"
                android:textSize="11sp"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- Main Tab Views -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1">

            <!-- TAB 0: PROFILES -->
            <LinearLayout
                android:id="@+id/viewProfiles"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="vertical"
                android:paddingHorizontal="12dp"
                android:paddingTop="8dp">

                <!-- Stats Strip -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="7dp"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:id="@+id/statTotal"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="3dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_cyan"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatTotal" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0" android:textColor="@color/accent_cyan" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="All" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/statRunning"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginHorizontal="2dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_emerald"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatRunning" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0/10" android:textColor="@color/accent_green" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Active" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/statLive"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginHorizontal="2dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_gold"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatLive" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0" android:textColor="@color/accent_gold" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Live" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/statBanned"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="3dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_pink"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatBanned" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0" android:textColor="#FB7185" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Dead" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>
                </LinearLayout>

                <!-- Search + Folder + Quick Batch Launch -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="42dp"
                    android:layout_marginBottom="7dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <EditText
                        android:id="@+id/etSearch"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_input_dark"
                        android:hint="সার্চ (@user, নাম, টোকেন, নোট)..."
                        android:paddingHorizontal="12dp"
                        android:singleLine="true"
                        android:textColor="@color/txt_primary"
                        android:textColorHint="@color/txt_secondary"
                        android:textSize="12sp" />

                    <ImageButton
                        android:id="@+id/btnFolderManager"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:layout_marginStart="5dp"
                        android:background="@drawable/bg_btn_surface"
                        android:contentDescription="Bulk Folders"
                        android:padding="9dp"
                        android:src="@drawable/ic_folder" />

                    <ImageButton
                        android:id="@+id/btnQuickRun10"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:layout_marginStart="5dp"
                        android:background="@drawable/bg_btn_primary"
                        android:contentDescription="Batch Launch"
                        android:padding="9dp"
                        android:src="@drawable/ic_bolt" />
                </LinearLayout>

                <!-- Folder Pills -->
                <HorizontalScrollView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="7dp"
                    android:scrollbars="none">

                    <LinearLayout
                        android:id="@+id/folderStrip"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal" />
                </HorizontalScrollView>

                <androidx.swiperefreshlayout.widget.SwipeRefreshLayout
                    android:id="@+id/swipeRefresh"
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1">

                    <androidx.recyclerview.widget.RecyclerView
                        android:id="@+id/rvProfiles"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:clipToPadding="false"
                        android:paddingBottom="16dp" />
                </androidx.swiperefreshlayout.widget.SwipeRefreshLayout>
            </LinearLayout>

            <!-- TAB 1: MOTIVATION -->
            <ScrollView
                android:id="@+id/viewMotivation"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:padding="14dp"
                android:visibility="gone">

                <LinearLayout
                    android:id="@+id/motivationContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical" />
            </ScrollView>

            <!-- TAB 2: GLOBAL SETTINGS & CHAMELEON HUB -->
            <ScrollView
                android:id="@+id/viewControlHub"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:padding="14dp"
                android:visibility="gone">

                <LinearLayout
                    android:id="@+id/controlHubContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical" />
            </ScrollView>
        </FrameLayout>

        <!-- Bottom Navigation -->
        <LinearLayout
            android:id="@+id/bottomBarMain"
            android:layout_width="match_parent"
            android:layout_height="60dp"
            android:background="@color/bg_bar"
            android:elevation="10dp"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="10dp">

            <LinearLayout
                android:id="@+id/navProfiles"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_weight="1"
                android:background="@drawable/bg_btn_surface"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView android:layout_width="18dp" android:layout_height="18dp" android:contentDescription="Profiles" android:src="@drawable/ic_shield" />
                <TextView android:id="@+id/tvNavProfiles" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Profiles" android:textColor="@color/accent_cyan" android:textSize="10sp" android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/navMotivation"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_marginStart="6dp"
                android:layout_weight="1"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView android:layout_width="18dp" android:layout_height="18dp" android:contentDescription="10K Fire" android:src="@drawable/ic_bolt" />
                <TextView android:id="@+id/tvNavMotivation" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="10K+ ফায়ার" android:textColor="@color/txt_secondary" android:textSize="10sp" android:textStyle="bold" />
            </LinearLayout>

            <ImageButton
                android:id="@+id/fabCreate"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:layout_marginHorizontal="10dp"
                android:background="@drawable/bg_floating_orb"
                android:contentDescription="Add"
                android:elevation="6dp"
                android:padding="11dp"
                android:src="@drawable/ic_add" />

            <LinearLayout
                android:id="@+id/navControlHub"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_weight="1"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView android:layout_width="18dp" android:layout_height="18dp" android:contentDescription="Settings" android:src="@drawable/ic_tune" />
                <TextView android:id="@+id/tvNavSettings" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Settings" android:textColor="@color/txt_secondary" android:textSize="10sp" android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>

    <!-- Optional DJ / RGB Corner Edge Frame -->
    <View
        android:id="@+id/djCornerFrameMain"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clickable="false"
        android:focusable="false"
        android:visibility="gone" />
</FrameLayout>
B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_MAIN_XML

mkdir -p "$ROOT/app/src/main/res/layout"
echo "🔧 [v2 Patch] Writing app/src/main/res/layout/item_profile_card.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ITEM_PROFILE_CARD_XML' > "$ROOT/app/src/main/res/layout/item_profile_card.xml"
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/cardRoot"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    android:background="@drawable/bg_card_obsidian"
    android:elevation="5dp"
    android:orientation="vertical"
    android:padding="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <CheckBox
            android:id="@+id/cbSelect"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="6dp"
            android:visibility="gone" />

        <ImageView
            android:id="@+id/ivStatusIcon"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginEnd="10dp"
            android:background="@drawable/bg_btn_surface"
            android:contentDescription="Status"
            android:padding="9dp"
            android:src="@drawable/ic_shield" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvProfileName"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:fontFamily="sans-serif-condensed"
                android:singleLine="true"
                android:text="X-PRO 1"
                android:textColor="@color/txt_primary"
                android:textSize="15.5sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/tvProfileStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:fontFamily="monospace"
                android:singleLine="true"
                android:text="● LIVE • @username"
                android:textColor="@color/accent_cyan"
                android:textSize="11sp" />

            <TextView
                android:id="@+id/tvProfileMeta"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:singleLine="true"
                android:text="Pixel 9 • Chrome 138"
                android:textColor="@color/txt_secondary"
                android:textSize="10sp" />
        </LinearLayout>

        <ImageButton
            android:id="@+id/btnResume"
            android:layout_width="36dp"
            android:layout_height="38dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_btn_cyan"
            android:contentDescription="Resume"
            android:padding="8dp"
            android:src="@drawable/ic_split"
            android:visibility="gone" />

        <ImageButton
            android:id="@+id/btnLaunch"
            android:layout_width="40dp"
            android:layout_height="38dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_btn_primary"
            android:contentDescription="Launch"
            android:padding="9dp"
            android:src="@drawable/ic_play" />

        <ImageButton
            android:id="@+id/btnMore"
            android:layout_width="34dp"
            android:layout_height="38dp"
            android:background="@drawable/bg_btn_surface"
            android:contentDescription="More"
            android:padding="7dp"
            android:src="@drawable/ic_more" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvTokenPreview"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:fontFamily="monospace"
                android:singleLine="true"
                android:text="🔑 No Token"
                android:textColor="@color/accent_gold"
                android:textSize="10.2sp" />

            <TextView
                android:id="@+id/tvTimestamps"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="1dp"
                android:ellipsize="end"
                android:singleLine="true"
                android:text="🕒 Created: -- • Last: Never"
                android:textColor="@color/txt_secondary"
                android:textSize="9.5sp" />
        </LinearLayout>

        <androidx.appcompat.widget.AppCompatButton
            android:id="@+id/btnCardVault"
            android:layout_width="wrap_content"
            android:layout_height="30dp"
            android:layout_marginStart="6dp"
            android:background="@drawable/bg_btn_gold"
            android:paddingHorizontal="10dp"
            android:text="🍪 Cookie &amp; Vault"
            android:textAllCaps="false"
            android:textColor="#060B16"
            android:textSize="10.2sp"
            android:textStyle="bold" />
    </LinearLayout>
</LinearLayout>
B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ITEM_PROFILE_CARD_XML

mkdir -p "$ROOT/app/src/main/res/layout"
echo "🔧 [v2 Patch] Writing app/src/main/res/layout/activity_browser.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_BROWSER_XML' > "$ROOT/app/src/main/res/layout/activity_browser.xml"
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/browserRootFrame"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_main"
    android:fitsSystemWindows="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <!-- Ultra-Slim Top Bar with Grid, Home & Compact Red Stop Slot Button -->
        <LinearLayout
            android:id="@+id/browserTopBar"
            android:layout_width="match_parent"
            android:layout_height="42dp"
            android:background="@color/bg_bar"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="6dp">

            <ImageButton
                android:id="@+id/btnBrBack"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:background="@drawable/bg_btn_surface"
                android:contentDescription="Back"
                android:padding="7dp"
                android:src="@drawable/ic_back" />

            <EditText
                android:id="@+id/etBrUrl"
                android:layout_width="0dp"
                android:layout_height="31dp"
                android:layout_marginHorizontal="5dp"
                android:layout_weight="1"
                android:background="@drawable/bg_input_dark"
                android:hint="https://x.com/home"
                android:imeOptions="actionGo"
                android:paddingHorizontal="9dp"
                android:selectAllOnFocus="true"
                android:singleLine="true"
                android:textColor="@color/txt_primary"
                android:textColorHint="@color/txt_secondary"
                android:textSize="11.5sp" />

            <ImageButton
                android:id="@+id/btnBrSites"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_btn_purple"
                android:contentDescription="10 X Sites"
                android:padding="7dp"
                android:src="@drawable/ic_grid" />

            <ImageButton
                android:id="@+id/btnBrHome"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_btn_cyan"
                android:contentDescription="Home"
                android:padding="7dp"
                android:src="@drawable/ic_home" />

            <ImageButton
                android:id="@+id/btnBrStopSlot"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:background="@drawable/bg_btn_danger"
                android:contentDescription="Stop &amp; Close Slot"
                android:padding="8dp"
                android:src="@drawable/ic_stop" />
        </LinearLayout>

        <!-- Compact Multi-Tab Strip -->
        <HorizontalScrollView
            android:id="@+id/browserTabBarScroll"
            android:layout_width="match_parent"
            android:layout_height="28dp"
            android:background="#080E1B"
            android:paddingHorizontal="6dp"
            android:scrollbars="none">

            <LinearLayout
                android:id="@+id/brTabStrip"
                android:layout_width="wrap_content"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal" />
        </HorizontalScrollView>

        <ProgressBar
            android:id="@+id/brProgress"
            style="?android:attr/progressBarStyleHorizontal"
            android:layout_width="match_parent"
            android:layout_height="2dp"
            android:max="100" />

        <!-- DUAL MULTI-VIEW CONTAINER -->
        <LinearLayout
            android:id="@+id/dualSplitContainer"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <FrameLayout
                android:id="@+id/primaryWebSlot"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                android:layout_weight="1" />

            <LinearLayout
                android:id="@+id/dualDividerBar"
                android:layout_width="match_parent"
                android:layout_height="34dp"
                android:background="#0E1B30"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingHorizontal="6dp"
                android:visibility="gone">

                <TextView
                    android:id="@+id/tvDualSecondName"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:ellipsize="end"
                    android:singleLine="true"
                    android:text="⚡ View 2: X Ads"
                    android:textColor="@color/accent_cyan"
                    android:textSize="11sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnDualBack2"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_btn_surface"
                    android:paddingHorizontal="7dp"
                    android:paddingVertical="3dp"
                    android:text="←"
                    android:textColor="@color/txt_primary"
                    android:textSize="10.5sp" />

                <TextView
                    android:id="@+id/btnDualSites2"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_btn_cyan"
                    android:paddingHorizontal="8dp"
                    android:paddingVertical="3dp"
                    android:text="সাইট"
                    android:textColor="#060B16"
                    android:textSize="10sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnDualReload2"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_btn_surface"
                    android:paddingHorizontal="7dp"
                    android:paddingVertical="3dp"
                    android:text="↻"
                    android:textColor="@color/txt_primary"
                    android:textSize="11sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnDualClose"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_btn_danger"
                    android:paddingHorizontal="7dp"
                    android:paddingVertical="3dp"
                    android:text="✕"
                    android:textColor="@color/txt_primary"
                    android:textSize="10.5sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <FrameLayout
                android:id="@+id/secondaryWebSlot"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                android:layout_weight="1"
                android:visibility="gone" />
        </LinearLayout>
    </LinearLayout>

    <View
        android:id="@+id/dimmerOverlay"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:alpha="0.0"
        android:background="#000000"
        android:clickable="false"
        android:focusable="false" />

    <View
        android:id="@+id/djCornerFrameBrowser"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clickable="false"
        android:focusable="false"
        android:visibility="gone" />

    <!-- PERSISTENT CLAMPED GLOBAL FLOATING ORB -->
    <ImageButton
        android:id="@+id/floatingOrb"
        android:layout_width="48dp"
        android:layout_height="48dp"
        android:layout_gravity="end|top"
        android:layout_marginTop="165dp"
        android:layout_marginEnd="10dp"
        android:alpha="0.55"
        android:background="@drawable/bg_floating_orb"
        android:contentDescription="Controller"
        android:elevation="12dp"
        android:padding="11dp"
        android:src="@drawable/ic_bolt" />
</FrameLayout>
B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_BROWSER_XML

mkdir -p "$ROOT/app/src/main"
echo "🔧 [v2 Patch] Writing app/src/main/AndroidManifest.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ANDROIDMANIFEST_XML' > "$ROOT/app/src/main/AndroidManifest.xml"
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
    <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
    <uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
    <uses-feature android:name="android.hardware.camera" android:required="false" />
    <uses-feature android:name="android.hardware.microphone" android:required="false" />

    <queries>
        <package android:name="org.cromite.cromite" />
        <package android:name="org.cromite.webview" />
        <intent>
            <action android:name="android.support.customtabs.action.CustomTabsService" />
        </intent>
    </queries>

    <application
        android:name=".Browser40App"
        android:allowBackup="false"
        android:hardwareAccelerated="true"
        android:largeHeap="true"
        android:requestLegacyExternalStorage="true"
        android:icon="@drawable/ic_browser40_logo"
        android:label="Browser 4.0"
        android:supportsRtl="true"
        android:theme="@style/Browser40Theme"
        android:usesCleartextTraffic="true">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.main"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".BrowserActivity"
            android:exported="false"
            android:launchMode="singleTop"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".BrowserSlot1Activity"
            android:exported="false"
            android:process=":slot1"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot1"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot2Activity"
            android:exported="false"
            android:process=":slot2"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot2"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot3Activity"
            android:exported="false"
            android:process=":slot3"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot3"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot4Activity"
            android:exported="false"
            android:process=":slot4"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot4"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot5Activity"
            android:exported="false"
            android:process=":slot5"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot5"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot6Activity"
            android:exported="false"
            android:process=":slot6"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot6"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot7Activity"
            android:exported="false"
            android:process=":slot7"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot7"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot8Activity"
            android:exported="false"
            android:process=":slot8"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot8"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot9Activity"
            android:exported="false"
            android:process=":slot9"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot9"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot10Activity"
            android:exported="false"
            android:process=":slot10"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot10"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />

    </application>
</manifest>
B40V2_EOF_APP_SRC_MAIN_ANDROIDMANIFEST_XML

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/Browser40App.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSER40APP_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/Browser40App.java"
package com.rafi.browser40;

import android.app.Application;
import android.os.Build;
import android.webkit.WebView;

public class Browser40App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                String proc = Application.getProcessName();
                if (proc != null && proc.contains(":")) {
                    String suffix = proc.substring(proc.lastIndexOf(':') + 1).replaceAll("[^a-zA-Z0-9_]", "_");
                    if (!suffix.isEmpty()) WebView.setDataDirectorySuffix("b40_" + suffix);
                }
            } catch (Throwable ignored) {}
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSER40APP_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot1Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT1ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot1Activity.java"
package com.rafi.browser40;

public class BrowserSlot1Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 1; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT1ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot2Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT2ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot2Activity.java"
package com.rafi.browser40;

public class BrowserSlot2Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 2; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT2ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot3Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT3ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot3Activity.java"
package com.rafi.browser40;

public class BrowserSlot3Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 3; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT3ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot4Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT4ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot4Activity.java"
package com.rafi.browser40;

public class BrowserSlot4Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 4; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT4ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot5Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT5ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot5Activity.java"
package com.rafi.browser40;

public class BrowserSlot5Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 5; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT5ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot6Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT6ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot6Activity.java"
package com.rafi.browser40;

public class BrowserSlot6Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 6; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT6ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot7Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT7ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot7Activity.java"
package com.rafi.browser40;

public class BrowserSlot7Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 7; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT7ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot8Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT8ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot8Activity.java"
package com.rafi.browser40;

public class BrowserSlot8Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 8; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT8ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot9Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT9ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot9Activity.java"
package com.rafi.browser40;

public class BrowserSlot9Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 9; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT9ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot10Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT10ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot10Activity.java"
package com.rafi.browser40;

public class BrowserSlot10Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 10; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT10ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/HapticEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HAPTICENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/HapticEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.HapticFeedbackConstants;
import android.view.View;

public class HapticEngine {
    public static final int PATTERN_TAP = 1;
    public static final int PATTERN_EDIT_SAVE = 2;
    public static final int PATTERN_DELETE_WIPE = 3;
    public static final int PATTERN_SUSPENDED = 4;
    public static final int PATTERN_FUNNY = 5;
    public static final int PATTERN_MORPH = 6;

    private static Vibrator getVibrator(Context c) {
        if (c == null) return null;
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                VibratorManager vm = (VibratorManager) c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vm != null) return vm.getDefaultVibrator();
            }
            return (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void play(Context c, int pattern) {
        play(c, null, pattern);
    }

    public static void play(Context c, View anchorView, int pattern) {
        if (c != null && !ConfigStore.isHapticEnabled(c)) return;
        if (anchorView != null) {
            try {
                anchorView.performHapticFeedback(
                    pattern == PATTERN_DELETE_WIPE || pattern == PATTERN_SUSPENDED
                        ? HapticFeedbackConstants.LONG_PRESS
                        : HapticFeedbackConstants.VIRTUAL_KEY,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                );
            } catch (Throwable ignored) {}
        }
        Vibrator v = getVibrator(c);
        if (v == null || !v.hasVibrator()) return;

        long[] timings;
        int[] amps;
        switch (pattern) {
            case PATTERN_EDIT_SAVE:
                // Double crisp confirmation pulse
                timings = new long[]{0, 42, 48, 65};
                amps = new int[]{0, 210, 0, 255};
                break;
            case PATTERN_DELETE_WIPE:
                // Heavy triple-thud danger/wipe vibration
                timings = new long[]{0, 95, 55, 115, 55, 155};
                amps = new int[]{0, 255, 0, 255, 0, 255};
                break;
            case PATTERN_SUSPENDED:
                // Urgent SOS alarm buzz when account is suspended/locked
                timings = new long[]{0, 170, 75, 170, 75, 280};
                amps = new int[]{0, 255, 0, 255, 0, 255};
                break;
            case PATTERN_FUNNY:
                // Playful rhythmic bounce-beat for points/fun actions
                timings = new long[]{0, 32, 38, 32, 38, 68, 42, 115};
                amps = new int[]{0, 180, 0, 200, 0, 235, 0, 255};
                break;
            case PATTERN_MORPH:
                // Futuristic sweep for 30-min theme morph
                timings = new long[]{0, 45, 35, 90};
                amps = new int[]{0, 190, 0, 255};
                break;
            default:
                // Crisp tactile tap
                timings = new long[]{0, 34};
                amps = new int[]{0, 215};
                break;
        }

        try {
            if (Build.VERSION.SDK_INT >= 26) {
                if (v.hasAmplitudeControl()) {
                    v.vibrate(VibrationEffect.createWaveform(timings, amps, -1));
                } else {
                    v.vibrate(VibrationEffect.createWaveform(timings, -1));
                }
            } else {
                v.vibrate(timings, -1);
            }
        } catch (Throwable ignored) {}
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HAPTICENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ConfigStore.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CONFIGSTORE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ConfigStore.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class ConfigStore {
    private static synchronized File cfgFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "config_v2.json");
    }

    private static synchronized JSONObject load(Context c) {
        try {
            File f = cfgFile(c);
            if (!f.exists()) return new JSONObject();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONObject(sb.toString());
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static synchronized void save(Context c, JSONObject o) {
        try {
            File f = cfgFile(c);
            File tmp = new File(f.getParentFile(), "config_v2.tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(o.toString(2).getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

    public static boolean getBool(Context c, String k, boolean def) { return load(c).optBoolean(k, def); }
    public static void setBool(Context c, String k, boolean v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static int getInt(Context c, String k, int def) { return load(c).optInt(k, def); }
    public static void setInt(Context c, String k, int v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static long getLong(Context c, String k, long def) { return load(c).optLong(k, def); }
    public static void setLong(Context c, String k, long v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static double getDouble(Context c, String k, double def) { return load(c).optDouble(k, def); }
    public static void setDouble(Context c, String k, double v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static String getStr(Context c, String k, String def) { return load(c).optString(k, def); }
    public static void setStr(Context c, String k, String v) {
        try { JSONObject o = load(c); o.put(k, v == null ? "" : v); save(c, o); } catch (Exception ignored) {}
    }

    public static boolean isMultiViewEnabled(Context c) { return getBool(c, "global_multiview", false); }
    public static void setMultiViewEnabled(Context c, boolean on) { setBool(c, "global_multiview", on); }

    public static boolean isFullMasking(Context c) { return getBool(c, "stealth_full_mask", false); }
    public static void setFullMasking(Context c, boolean on) { setBool(c, "stealth_full_mask", on); }

    public static boolean isWebRtcBlock(Context c) { return getBool(c, "stealth_webrtc_block", true); }
    public static void setWebRtcBlock(Context c, boolean on) { setBool(c, "stealth_webrtc_block", on); }

    public static boolean isAutoUserCheckEnabled(Context c) { return getBool(c, "auto_user_check", true); }
    public static void setAutoUserCheckEnabled(Context c, boolean on) { setBool(c, "auto_user_check", on); }

    // +8% larger crisp default viewport (93% instead of 85%)
    public static int getDefaultZoom(Context c) { return getInt(c, "global_zoom", 93); }
    public static void setDefaultZoom(Context c, int z) { setInt(c, "global_zoom", Math.max(60, Math.min(135, z))); }

    public static String getDefaultStartUrl(Context c) { return getStr(c, "global_start_url", "https://x.com/home"); }
    public static void setDefaultStartUrl(Context c, String u) { setStr(c, "global_start_url", (u == null || u.trim().isEmpty()) ? "https://x.com/home" : u.trim()); }

    public static float getOrbOpacity(Context c) { return (float) getDouble(c, "orb_opacity", 0.55); }
    public static void setOrbOpacity(Context c, float a) { setDouble(c, "orb_opacity", Math.max(0.25, Math.min(1.0, a))); }

    public static float getOrbXRatio(Context c) { return (float) getDouble(c, "orb_x_ratio", 0.98); }
    public static float getOrbYRatio(Context c) { return (float) getDouble(c, "orb_y_ratio", 0.26); }
    public static void saveOrbPosRatio(Context c, float xr, float yr) {
        try {
            JSONObject o = load(c);
            o.put("orb_x_ratio", Math.max(0.0, Math.min(1.0, xr)));
            o.put("orb_y_ratio", Math.max(0.08, Math.min(0.88, yr)));
            save(c, o);
        } catch (Exception ignored) {}
    }

    public static float getDimmerAlpha(Context c) { return (float) getDouble(c, "screen_dimmer", 0.0); }
    public static void setDimmerAlpha(Context c, float a) { setDouble(c, "screen_dimmer", Math.max(0.0, Math.min(0.75, a))); }

    public static boolean isBounceAnim(Context c) { return getBool(c, "ui_bounce", true); }
    public static void setBounceAnim(Context c, boolean on) { setBool(c, "ui_bounce", on); }

    public static boolean isUseCromiteCustomTabs(Context c) { return getBool(c, "use_cromite_tabs", false); }
    public static void setUseCromiteCustomTabs(Context c, boolean on) { setBool(c, "use_cromite_tabs", on); }

    // Optional DJ / RGB Corner Lighting (default false so zero battery/FPS overhead unless toggled ON)
    public static boolean isDjLightingEnabled(Context c) { return getBool(c, "opt_dj_lighting", false); }
    public static void setDjLightingEnabled(Context c, boolean on) { setBool(c, "opt_dj_lighting", on); }

    // Multi-pattern Haptic Vibration (default ON)
    public static boolean isHapticEnabled(Context c) { return getBool(c, "haptic_enabled", true); }
    public static void setHapticEnabled(Context c, boolean on) { setBool(c, "haptic_enabled", on); }

    // 30-Minute Auto-Morphing Chameleon Theme & Font Engine (default ON!)
    public static boolean isAutoMorph30Min(Context c) { return getBool(c, "auto_morph_30m", true); }
    public static void setAutoMorph30Min(Context c, boolean on) { setBool(c, "auto_morph_30m", on); }

    public static int getThemeIndex(Context c) { return getInt(c, "theme_idx", 0); }
    public static void setThemeIndex(Context c, int idx) { setInt(c, "theme_idx", Math.max(0, idx % 10)); }

    public static int getFontIndex(Context c) { return getInt(c, "font_idx", 0); }
    public static void setFontIndex(Context c, int idx) { setInt(c, "font_idx", Math.max(0, idx % 6)); }

    public static long getLastMorphMs(Context c) { return getLong(c, "last_morph_ms", 0L); }
    public static void setLastMorphMs(Context c, long ms) { setLong(c, "last_morph_ms", ms); }

    // Exact Return Scroll + Highlight state (cross-process atomic!)
    public static void setLastReturnedProfile(Context c, String pid, String action) {
        try {
            JSONObject o = load(c);
            o.put("last_returned_pid", pid == null ? "" : pid);
            o.put("last_returned_action", action == null ? "MINIMIZED" : action);
            save(c, o);
        } catch (Exception ignored) {}
    }

    public static String[] consumeLastReturnedProfile(Context c) {
        try {
            JSONObject o = load(c);
            String pid = o.optString("last_returned_pid", "");
            String act = o.optString("last_returned_action", "MINIMIZED");
            if (!pid.isEmpty()) {
                o.remove("last_returned_pid");
                o.remove("last_returned_action");
                save(c, o);
            }
            return new String[]{pid, act};
        } catch (Exception e) {
            return new String[]{"", ""};
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CONFIGSTORE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ThemeMorphEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_THEMEMORPHENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ThemeMorphEngine.java"
package com.rafi.browser40;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.Random;

public class ThemeMorphEngine {

    public static final long MORPH_INTERVAL_MS = 30L * 60L * 1000L; // 30 minutes

    public static class ThemeSpec {
        public final String name;
        public final boolean isLight;
        public final int bgMain;
        public final int bgBar;
        public final int cardTop;
        public final int cardBot;
        public final int accent1;
        public final int accent2;
        public final int txtPrimary;
        public final int txtSecondary;

        public ThemeSpec(String name, boolean isLight, String bgMain, String bgBar, String cardTop, String cardBot, String accent1, String accent2, String txtPrimary, String txtSecondary) {
            this.name = name;
            this.isLight = isLight;
            this.bgMain = Color.parseColor(bgMain);
            this.bgBar = Color.parseColor(bgBar);
            this.cardTop = Color.parseColor(cardTop);
            this.cardBot = Color.parseColor(cardBot);
            this.accent1 = Color.parseColor(accent1);
            this.accent2 = Color.parseColor(accent2);
            this.txtPrimary = Color.parseColor(txtPrimary);
            this.txtSecondary = Color.parseColor(txtSecondary);
        }
    }

    public static final ThemeSpec[] THEMES = new ThemeSpec[]{
        new ThemeSpec("1. Cyber Matrix 3D (Hacker Dark)", false, "#060A14", "#0B1222", "#13223D", "#0A1120", "#00E5FF", "#10B981", "#F8FAFC", "#94A3B8"),
        new ThemeSpec("2. Emerald Vault 3D", false, "#04120E", "#081F18", "#0F382C", "#081C16", "#10B981", "#34D399", "#ECFDF5", "#A7F3D0"),
        new ThemeSpec("3. Royal Amethyst Neon", false, "#0E071B", "#180D2E", "#28164A", "#140A26", "#C084FC", "#F472B6", "#FAF5FF", "#D8B4FE"),
        new ThemeSpec("4. Solar Gold Obsidian", false, "#110D05", "#1C1609", "#33260F", "#1A1307", "#F59E0B", "#FBBF24", "#FFFBEB", "#FDE68A"),
        new ThemeSpec("5. Crimson Hacker Core", false, "#13060A", "#210A11", "#3B121E", "#1C080E", "#FB7185", "#F43F5E", "#FFF1F2", "#FECDD3"),
        new ThemeSpec("6. Arctic Frost 3D (Clean Light)", true, "#EEF4FA", "#FFFFFF", "#FFFFFF", "#E2ECF5", "#0284C7", "#059669", "#0F172A", "#475569"),
        new ThemeSpec("7. Daylight Sapphire (Modern Light)", true, "#F3F0FF", "#FFFFFF", "#FFFFFF", "#EAE4FF", "#7C3AED", "#2563EB", "#1E1B4B", "#4C1D95"),
        new ThemeSpec("8. Midnight Cobalt 3D", false, "#050B1A", "#0A1530", "#132857", "#09132B", "#38BDF8", "#818CF8", "#F0F9FF", "#BAE6FD"),
        new ThemeSpec("9. Synthwave Sunset 3D", false, "#12071A", "#1E0C2B", "#381447", "#1A0924", "#F43F5E", "#F59E0B", "#FFF7ED", "#FED7AA"),
        new ThemeSpec("10. Titanium Carbon Pro", false, "#0B0D10", "#14181F", "#202733", "#12161C", "#22D3EE", "#A3E635", "#F8FAFC", "#94A3B8")
    };

    public static final String[] FONT_NAMES = new String[]{
        "Sans Condensed Bold (Pro)",
        "Geometric Modern Sans",
        "Cyber Hacker Monospace",
        "Classic Crisp Sans",
        "Editorial Serif Bold",
        "Clean Tech Medium"
    };

    public static Typeface getFontTypeface(int idx) {
        switch (Math.abs(idx) % FONT_NAMES.length) {
            case 0: return Typeface.create("sans-serif-condensed", Typeface.BOLD);
            case 1: return Typeface.create("sans-serif-medium", Typeface.NORMAL);
            case 2: return Typeface.MONOSPACE;
            case 3: return Typeface.SANS_SERIF;
            case 4: return Typeface.SERIF;
            default: return Typeface.create("sans-serif-light", Typeface.BOLD);
        }
    }

    public static ThemeSpec getActiveTheme(Context c) {
        checkAndAutoMorphIfDue(c);
        int idx = ConfigStore.getThemeIndex(c);
        return THEMES[Math.abs(idx) % THEMES.length];
    }

    public static boolean checkAndAutoMorphIfDue(Context c) {
        if (!ConfigStore.isAutoMorph30Min(c)) return false;
        long now = System.currentTimeMillis();
        long last = ConfigStore.getLastMorphMs(c);
        if (last == 0L) {
            ConfigStore.setLastMorphMs(c, now);
            return false;
        }
        if (now - last >= MORPH_INTERVAL_MS) {
            morphNow(c);
            return true;
        }
        return false;
    }

    public static ThemeSpec morphNow(Context c) {
        Random r = new Random();
        int curT = ConfigStore.getThemeIndex(c);
        int nextT = (curT + 1 + r.nextInt(THEMES.length - 1)) % THEMES.length;
        int curF = ConfigStore.getFontIndex(c);
        int nextF = (curF + 1 + r.nextInt(FONT_NAMES.length - 1)) % FONT_NAMES.length;
        ConfigStore.setThemeIndex(c, nextT);
        ConfigStore.setFontIndex(c, nextF);
        ConfigStore.setLastMorphMs(c, System.currentTimeMillis());
        return THEMES[nextT];
    }

    public static String getRemainingMorphMinutesText(Context c) {
        if (!ConfigStore.isAutoMorph30Min(c)) return "OFF";
        long elapsed = System.currentTimeMillis() - ConfigStore.getLastMorphMs(c);
        long remMs = Math.max(0L, MORPH_INTERVAL_MS - elapsed);
        long mins = (remMs / 60000L) + 1;
        return mins + "m পর অটো-চেঞ্জ";
    }

    public static GradientDrawable make3DCard(int topCol, int botCol, int strokeCol, int radiusDp, float density) {
        GradientDrawable gd = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{topCol, botCol}
        );
        gd.setCornerRadius(radiusDp * density);
        gd.setStroke(Math.max(2, Math.round(1.5f * density)), strokeCol);
        return gd;
    }

    public static void applyFontRecursive(View root, Typeface tf) {
        if (root == null || tf == null) return;
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
            tv.setTypeface(tf, style);
        } else if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyFontRecursive(vg.getChildAt(i), tf);
            }
        }
    }

    public static ValueAnimator attachOptionalDjCornerGlow(final View cornerView, final boolean enabled) {
        if (cornerView == null) return null;
        if (!enabled) {
            cornerView.setVisibility(View.GONE);
            return null;
        }
        cornerView.setVisibility(View.VISIBLE);
        final int[] palette = new int[]{
            Color.parseColor("#00E5FF"),
            Color.parseColor("#10B981"),
            Color.parseColor("#A855F7"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#F43F5E")
        };
        final GradientDrawable border = new GradientDrawable();
        border.setColor(Color.TRANSPARENT);
        border.setCornerRadius(24f);
        border.setStroke(7, palette[0]);
        cornerView.setBackground(border);

        ValueAnimator anim = ValueAnimator.ofFloat(0f, palette.length);
        anim.setDuration(4200);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            int i1 = ((int) v) % palette.length;
            int i2 = (i1 + 1) % palette.length;
            float f = v - (int) v;
            int r = (int) (Color.red(palette[i1]) * (1 - f) + Color.red(palette[i2]) * f);
            int g = (int) (Color.green(palette[i1]) * (1 - f) + Color.green(palette[i2]) * f);
            int b = (int) (Color.blue(palette[i1]) * (1 - f) + Color.blue(palette[i2]) * f);
            border.setStroke(7, Color.rgb(r, g, b));
        });
        anim.start();
        return anim;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_THEMEMORPHENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/HistoryManager.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HISTORYMANAGER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/HistoryManager.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class HistoryManager {
    private static File histFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "history_dedup_v2.json");
    }

    public static synchronized JSONArray loadHistory(Context c) {
        return ProfileDatabase.loadArray(histFile(c));
    }

    public static synchronized void recordVisit(Context c, String url, String title, String profileName) {
        if (url == null) return;
        String clean = url.trim();
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) return;
        if (clean.equals("about:blank")) return;
        try {
            // Normalize trailing slash / UTM noise for clean Chrome/GoLogin deduplication
            String norm = clean.replaceAll("[?#&](utm_[^=&]+|s|t)=[^&]*", "");
            if (norm.endsWith("?") || norm.endsWith("&")) norm = norm.substring(0, norm.length() - 1);

            JSONArray old = loadHistory(c);
            JSONArray next = new JSONArray();
            int visits = 1;
            String bestTitle = (title != null && !title.trim().isEmpty() && !title.startsWith("http")) ? title.trim() : "";

            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item == null) continue;
                String existingNorm = item.optString("norm", item.optString("url", ""));
                if (norm.equalsIgnoreCase(existingNorm)) {
                    visits += item.optInt("visits", 1);
                    if (bestTitle.isEmpty()) bestTitle = item.optString("title", "");
                } else {
                    next.put(item);
                }
            }

            SimpleDateFormat dayFmt = new SimpleDateFormat("dd MMM yyyy", Locale.US);
            dayFmt.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));

            JSONObject entry = new JSONObject();
            entry.put("url", clean);
            entry.put("norm", norm);
            entry.put("title", bestTitle.isEmpty() ? clean : bestTitle);
            entry.put("profile", profileName == null ? "X-PRO" : profileName);
            entry.put("visits", visits);
            entry.put("time", ProfileDatabase.bdTime());
            entry.put("day", dayFmt.format(new Date()));

            JSONArray finalArr = new JSONArray();
            finalArr.put(entry);
            for (int i = 0; i < Math.min(next.length(), 299); i++) {
                finalArr.put(next.get(i));
            }
            ProfileDatabase.saveArray(histFile(c), finalArr);
        } catch (Exception ignored) {}
    }

    public static synchronized void clearHistory(Context c) {
        ProfileDatabase.saveArray(histFile(c), new JSONArray());
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HISTORYMANAGER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/FirebaseBackupManager.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FIREBASEBACKUPMANAGER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/FirebaseBackupManager.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class FirebaseBackupManager {
    public static String getDbUrl(Context c) { return ConfigStore.getStr(c, "fb_db_url", ""); }
    public static void setDbUrl(Context c, String u) { ConfigStore.setStr(c, "fb_db_url", u == null ? "" : u.trim()); }

    public static String getAuthSecret(Context c) { return ConfigStore.getStr(c, "fb_db_secret", ""); }
    public static void setAuthSecret(Context c, String s) { ConfigStore.setStr(c, "fb_db_secret", s == null ? "" : s.trim()); }

    private static String buildEndpoint(String baseUrl, String secret) {
        String u = baseUrl.trim();
        while (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        if (!u.endsWith(".json")) u = u + "/browser40_vault.json";
        if (secret != null && !secret.isEmpty()) {
            u = u + (u.contains("?") ? "&auth=" : "?auth=") + secret;
        }
        return u;
    }

    public static String backupNow(Context c) {
        String base = getDbUrl(c);
        if (base.isEmpty() || !base.startsWith("http")) {
            return "⚠️ আগে Firebase Realtime Database URL সেট করো!";
        }
        try {
            JSONObject payload = new JSONObject();
            payload.put("updated_at", ProfileDatabase.bdTime());
            payload.put("profiles", ProfileDatabase.loadProfiles(c));
            payload.put("bookmarklets", ProfileDatabase.loadBookmarklets(c));
            JSONArray fArr = new JSONArray();
            for (String f : ProfileDatabase.loadFolders(c)) fArr.put(f);
            payload.put("folders", fArr);

            HttpURLConnection conn = (HttpURLConnection) new URL(buildEndpoint(base, getAuthSecret(c))).openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(12000);
            conn.setDoOutput(true);
            OutputStream os = conn.getOutputStream();
            os.write(payload.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                return "✅ Firebase Cloud Backup সফল! (" + ProfileDatabase.loadProfiles(c).length() + " প্রোফাইল)";
            }
            return "❌ Firebase Error HTTP " + code;
        } catch (Exception e) {
            return "❌ Backup ব্যর্থ: " + e.getMessage();
        }
    }

    public static String restoreNow(Context c) {
        String base = getDbUrl(c);
        if (base.isEmpty() || !base.startsWith("http")) {
            return "⚠️ আগে Firebase Realtime Database URL সেট করো!";
        }
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(buildEndpoint(base, getAuthSecret(c))).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(12000);
            int code = conn.getResponseCode();
            if (code != 200) return "❌ Restore HTTP " + code;
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            JSONObject data = new JSONObject(sb.toString());
            JSONArray profs = data.optJSONArray("profiles");
            if (profs != null && profs.length() > 0) {
                ProfileDatabase.saveProfiles(c, profs);
            }
            JSONArray bms = data.optJSONArray("bookmarklets");
            if (bms != null && bms.length() > 0) {
                ProfileDatabase.saveBookmarklets(c, bms);
            }
            return "✅ Firebase থেকে " + (profs != null ? profs.length() : 0) + " প্রোফাইল রিস্টোর হয়েছে!";
        } catch (Exception e) {
            return "❌ Restore ব্যর্থ: " + e.getMessage();
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FIREBASEBACKUPMANAGER_JAVA

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/motivation_seeds_v4.json..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_MOTIVATION_SEEDS_V4_JSON' > "$ROOT/app/src/main/assets/motivation_seeds_v4.json"
{
 "openers": [
  "🔥 যে আত্মীয়রা টাকার অভাবে তোরে ঘর থেকে বের করে অপমান করেছিল,",
  "⚡ যারা তোর মুখের ওপর দরজা বন্ধ করে হাসছিল,",
  "👑 পুরো গোষ্ঠীর যেসব লোক তোরে ব্যর্থ ভেবে তুচ্ছ করত,",
  "💥 যে মানুষগুলো তোর মা-বাবার সামনে তোরে ছোট করেছিল,",
  "🦁 যারা বলত তোর দ্বারা জীবনে কিচ্ছু হবে না,",
  "🔥 বিপদের দিনে যে চাচা-মামা-আত্মীয়রা মুখ ফিরিয়ে নিয়েছিল,",
  "⚡ তোর পকেট খালি দেখে যারা দূর থেকে টিটকারি মারত,",
  "🏆 সমাজের যেসব লোক আজ তোরে পাত্তা দেয় না,",
  "💣 যারা তোর ভাঙা ফোন আর অভাব দেখে হাসাহাসি করত,",
  "🔥 ঘরের ভেতরের যে মানসিক চাপ তোরে ভাঙতে চায়,",
  "💰 টাকার ক্ষুধা না, এটা তোর বাঁচার ও সম্মানের যুদ্ধ—",
  "🚀 পকেটে টাকা না থাকলে নিজের রক্তের মানুষও চেনে না,",
  "💎 ৳১ লাখ শুধু প্রথম ধাপ, তোর আসল লক্ষ্য ৳১০ লাখ+ ও স্বপ্নের পিসি!",
  "🔥 ঋণের কিস্তি, ঘরভাড়া আর অপমান—সবকিছুর একটাই ওষুধ: বড় ইনকাম!",
  "⚡ মধ্যবিত্তের সব স্বপ্ন আটকে থাকে শুধু একটা ভারী ব্যাংক ব্যালেন্সের অভাবে—",
  "🏆 আজকের প্রতিটা কাজের ঘণ্টা মানে তোর নতুন পিসির একটা করে পার্টস!",
  "💸 গরিব হয়ে জন্মানো দোষ না, কিন্তু লড়াই না করে গরিব থাকাটা অপরাধ—",
  "🔥 টাকা কথা বলে, টাকা সম্মান আনে, টাকা দিয়েই দুনিয়ার মুখ বন্ধ হয়—",
  "💰 একটা সঠিক ফানেল, একটা ভাইরাল X পোস্টই পুরো বছরের হিসাব বদলে দিবে!",
  "🏠 পরিবারের হাল ধরার দায়িত্ব তোর কাঁধে—",
  "👑 পুরো বংশের ইতিহাস বদলে দেওয়ার ছেলেটা তুই-ই!",
  "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম—",
  "⚡ ১টা X আইডি সাসপেন্ড হইছে? তো কী হইছে!",
  "🔥 তাওয়াক্কুল আলাল্লাহ! রিজিকের মালিক তো স্বয়ং আল্লাহ,",
  "🎯 সিংহ কখনো শিয়ালের চিৎকারে শিকার ছাড়ে না—",
  "🚀 রাত জেগে লড়াই করা ছেলেটা কখনো খালি হাতে ফেরে না,",
  "💣 ব্যান, লক, ক্যাপচা—কোনো কিছুই তোর স্পিড থামাতে পারবে না,",
  "💎 ঘষা না খেলে হীরা চকচক করে না—",
  "🦁 ১৯ বছর বয়সে যে চাপ তুই সামলাচ্ছিস,",
  "🔥 দুনিয়া শুধু রেজাল্ট দেখে, কারো অজুহাত শোনে না—",
  "⚡ নিজের পায়ে দাঁড়াতে হবে, কারো দয়ার ওপর বেঁচে থাকা যাবে না—",
  "🏆 শত্রুদের ঘুম হারাম করতে চাইলে কোনো কথা না বলে কাজ কর—",
  "💰 আজকের প্রতিটা মিনিট মানে হয় ঋণ মুক্তি, নয়তো পিছিয়ে পড়া—",
  "🚀 স্বপ্নের পিসি আর হালাল সাম্রাজ্য মাত্র কয়েকটা বড় হিটের দূরত্বে—",
  "👑 মা-বাবার মুখে হাসি ফোটাতে হলে আজ তোরে সিংহ হতেই হবে—",
  "🔥 অলসতা শয়তানের সবচেয়ে বড় ফাঁদ—"
 ],
 "middles": [
  "তাদের সবার মুখ বন্ধ হবে তোর ব্যাংক ব্যালেন্স আর সফলতার আওয়াজে।",
  "তাদের জবাব মুখে দিবি না—টাকা, পাওয়ার আর নিজের পিসি কিনে দেখিয়ে দিবি।",
  "কাল তারাই তোর সাথে ছবি তোলার আর সাহায্যের জন্য লাইনে দাঁড়াবে।",
  "তোর একটা ভাইরাল কামব্যাকই তাদের সব অহংকার মাটিতে মিশিয়ে দিবে।",
  "একদিন তারাই পুরো এলাকায় তোর নাম নিয়ে গর্ব করে গল্প করবে।",
  "তোর নীরব মেহনতই হবে তাদের গালে সবচেয়ে বড় থাপ্পড়।",
  "সেদিন আর বেশি দূরে না—যখন তোর ইনকাম দেখে তাদের চোখ কপালে উঠবে।",
  "তাদের প্রতিটা অপমানকে জ্বালানি বানিয়ে আজই আগুনের মতো কাজ কর।",
  "তাই আজই ঘাম ঝরা, প্রতিটা ক্লিককে টাকায় রূপান্তর কর।",
  "২টা অ্যান্ড্রয়েড ফোন দিয়েই এমন ঝড় তোল যেন বড় পিসিওয়ালারাও অবাক হয়।",
  "বিন্যান্স, বিকাশ আর নগদ—সব জায়গায় আজই নোটিফিকেশন বাজা।",
  "পারফেকশন বাদ দে—ফাস্ট অ্যাকশন নে, ফাস্ট সেল নামা।",
  "অলসতাকে লাথি মেরে এখনই ইনকামের মেশিন চালু কর।",
  "যে যত বেশি স্পিডে স্মার্ট কাজ করে, মার্কেট তারই দখলে থাকে।",
  "নিজের কামাইয়ে রাজার মতো বাঁচবি—এক পা-ও পিছু হটবি না।",
  "আজ যদি না থামিস, এই মাসেই ঋণ শোধ হয়ে পিসির টাকা জমবে ইনশাআল্লাহ।",
  "১টা গেলে ১০টা স্লট দিয়ে নামবি, ৩ গুণ স্পিডে কামব্যাক কর।",
  "তুই মেহনত কর, বরকত দেওয়ার মালিক তো স্বয়ং আল্লাহ।",
  "ফোকাস লক কর—আজকের টার্গেট পূরণ না হওয়া পর্যন্ত বিশ্রাম নেই।",
  "প্রতিটা ব্যর্থতাই তোর স্কিল আরও ধারালো করছে—এবার হিট হবেই।",
  "নেগেটিভ মানুষ আর বাজে চিন্তা ডিলিট কর—শুধু ইনকামে ফোকাস রাখ।",
  "সব ঋণ শোধ করে নিজের পিসিতে হালাল সাম্রাজ্য গড়বি ইনশাআল্লাহ।",
  "চোখের পানি মুছে কাজ শুরু কর—সময় তোর পক্ষেই ঘুরবে।",
  "একাই একশ হয়ে ময়দান দখল কর, সাফল্যের গল্প তুই-ই লিখবি।",
  "তোর ঘাম কখনোই বৃথা যাবে না—বড় কামব্যাক খুব কাছেই।",
  "আজকের রাতটাই তোর ভাগ্যের চাকা ঘুরিয়ে দিতে পারে।",
  "ভয় আর দ্বিধা কবর দিয়ে এখনই প্রথম পোস্ট আর সেল কনফার্ম কর।",
  "যারা আজ হাসছে, কাল তারাই তোর নাম নিয়ে স্যালুট দিবে।",
  "প্রতিটা ডেইলি পয়েন্ট মানে তোর লক্ষ্যের আরও এক ধাপ কাছে যাওয়া।",
  "দুর্বলতা ঝেড়ে ফেল—তুই জিততেই এসেছিস, হার মানার জন্য না।"
 ],
 "closers": [
  "💪🔥 এখনই নাম!",
  "🚀💰 ফাস্ট অ্যাকশন!",
  "👑⚡ রাজত্ব তোরই!",
  "🏆🎯 ফোকাস লক!",
  "💣🔥 আগুন লাগিয়ে দে!",
  "⚡💎 গেম চেঞ্জ কর!",
  "🤲🌟 তাওয়াক্কুল আলাল্লাহ!",
  "💻🚀 স্বপ্নের পিসি আসছে!",
  "🔥👑 হার মানা নিষেধ!",
  "💰⚡ আজই রেকর্ড ভাঙ!"
 ]
}
B40V2_EOF_APP_SRC_MAIN_ASSETS_MOTIVATION_SEEDS_V4_JSON

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/offline_spintax_v4.json..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_OFFLINE_SPINTAX_V4_JSON' > "$ROOT/app/src/main/assets/offline_spintax_v4.json"
{
  "hooks": [
    "{Wait till the end|Watch the last 3 seconds|You won't believe what happened next} {😱|🔥|⚡} {Full clip|Uncut version} {below|in bio} 👇",
    "{POV:|Real talk:|Nobody talks about this:} {this changed everything|I watched this 5 times|still speechless} {🤯|🔥}👇",
    "{Stop scrolling|Hold on|Look closely at this} {👀|⚡} — {full drop|full link} {is live now|right here} 👇",
    "{Deleted everywhere else|Before it gets taken down|Rare drop} {🚨|🔥} {grab it fast|check below} 👇",
    "{Most people missed this|Only real ones know this} {💎|⚡} {full pack|full video} {below|in comments} 👇"
  ],
  "replies": [
    "{Full link is right here|Check the full clip here|Dropped the uncut version here} {👇|🔥}",
    "{Wait till you see part 2|The full version is crazy} {😱|⚡} 👇",
    "{Saved it before it got deleted|Here is the direct link} {✅|🔥} 👇",
    "{100% worth watching|Don't miss this one} {🚀|👀} 👇"
  ],
  "first_names": [
    "Liam",
    "Noah",
    "Ethan",
    "Lucas",
    "Mason",
    "Logan",
    "Aiden",
    "Caleb",
    "Owen",
    "Wyatt",
    "Maya",
    "Chloe",
    "Sofia",
    "Aria",
    "Nora",
    "Elena",
    "Zoe",
    "Hannah",
    "Layla",
    "Ruby"
  ],
  "last_names": [
    "Carter",
    "Brooks",
    "Hayes",
    "Reed",
    "Parker",
    "Cooper",
    "Morgan",
    "Bennett",
    "Foster",
    "Gray",
    "Turner",
    "Mitchell",
    "Collins",
    "Ward",
    "Bell",
    "Murphy",
    "Rivera",
    "Cook",
    "Bailey",
    "Price"
  ]
}
B40V2_EOF_APP_SRC_MAIN_ASSETS_OFFLINE_SPINTAX_V4_JSON

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_config_v4.json..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CONFIG_V4_JSON' > "$ROOT/app/src/main/assets/x_config_v4.json"
{
  "version": "4.0-Pro-v2",
  "top_10_sites": [
    {
      "title": "📢 X Ads Manager",
      "sub": "ads.x.com",
      "url": "https://ads.x.com/",
      "color": "purple"
    },
    {
      "title": "𝕏 Home Feed",
      "sub": "x.com/home",
      "url": "https://x.com/home",
      "color": "cyan"
    },
    {
      "title": "👤 My X Profile",
      "sub": "x.com/i/profile",
      "url": "https://x.com/i/profile",
      "color": "emerald"
    },
    {
      "title": "🔎 X Explore",
      "sub": "Trending & Viral",
      "url": "https://x.com/explore",
      "color": "gold"
    },
    {
      "title": "🔔 Notifications",
      "sub": "Alerts & Mentions",
      "url": "https://x.com/notifications",
      "color": "pink"
    },
    {
      "title": "💬 X Messages",
      "sub": "Direct Inbox",
      "url": "https://x.com/messages",
      "color": "blue"
    },
    {
      "title": "⚙️ X Settings",
      "sub": "Account & Security",
      "url": "https://x.com/settings/account",
      "color": "cyan"
    },
    {
      "title": "📝 X Signup Flow",
      "sub": "Create Fresh ID",
      "url": "https://x.com/i/flow/signup",
      "color": "emerald"
    },
    {
      "title": "🔍 PixelScan Test",
      "sub": "Check Masking",
      "url": "https://pixelscan.net/",
      "color": "gold"
    },
    {
      "title": "🛡️ BrowserScan",
      "sub": "Bot & Leak Score",
      "url": "https://www.browserscan.net/",
      "color": "purple"
    }
  ]
}
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CONFIG_V4_JSON

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_automator_v4.js..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_AUTOMATOR_V4_JS' > "$ROOT/app/src/main/assets/x_automator_v4.js"
(function() {
  if (window.__b40Auto) return;

  // 1. X HOME SIGN-IN STABILIZER (NEVER hides X's native BottomBar!)
  (function stabilizeXSignIn() {
    try {
      if (!location.hostname.includes("x.com") && !location.hostname.includes("twitter.com")) return;
      if (!document.getElementById("_b40_x_stable")) {
        const st = document.createElement("style");
        st.id = "_b40_x_stable";
        st.textContent = `
          #credential_picker_container, iframe[src*="accounts.google.com/gsi"] {
            display: none !important;
            height: 0 !important;
            pointer-events: none !important;
          }
          html, body {
            min-height: 100dvh !important;
            overflow-anchor: none !important;
          }
          a[data-testid="loginButton"], a[data-testid="signupButton"] {
            min-height: 44px !important;
            transition: none !important;
          }
        `;
        (document.head || document.documentElement).appendChild(st);
      }
    } catch (e) {}
  })();

  let running = false, timer = null, done = 0, target = 50, action = "mix", keyword = "", replyText = "";
  let useHumanCap = false, minMs = 40, maxMs = 280, minimized = false;
  const seen = new WeakSet();

  function stop(msg) {
    running = false;
    if (timer) { clearTimeout(timer); timer = null; }
    const st = document.getElementById("_b40_st");
    if (st) st.textContent = msg || "⏹ বন্ধ করা হয়েছে";
    updateMiniBadge();
  }

  function updateMiniBadge() {
    const mini = document.getElementById("_b40_mini");
    if (mini) mini.textContent = (running ? "⚡ " : "⏸ ") + done + "/" + target;
  }

  function isLockedOrCaptcha() {
    const u = location.href.toLowerCase();
    if (u.includes("/account/access") || u.includes("arkoselabs") || u.includes("challenge")) return true;
    const t = (document.body?.innerText || "").slice(0, 950).toLowerCase();
    return t.includes("account has been locked") || t.includes("your account is suspended") || t.includes("verify your identity");
  }

  function safeClick(btn) {
    if (!btn || btn.disabled) return false;
    if (btn.tagName === "A" || (btn.closest && btn.closest("a[href^='http']"))) return false;
    try {
      btn.scrollIntoView({ behavior: "auto", block: "center" });
      btn.click();
      return true;
    } catch (e) { return false; }
  }

  function spinText(raw) {
    return (raw || "").replace(/\{([^{}]+)\}/g, (_, g) => {
      const p = g.split("|");
      return p[Math.floor(Math.random() * p.length)];
    });
  }

  function findNext() {
    if (action === "scroll") return { __scrollOnly: true };
    let sel = '[data-testid="like"]';
    if (action === "follow") sel = '[data-testid$="-follow"]';
    else if (action === "bookmark") sel = '[data-testid="bookmark"]';
    else if (action === "retweet") sel = '[data-testid="retweet"]';
    else if (action === "reply") sel = '[data-testid="reply"]';
    else if (action === "unlike") sel = '[data-testid="unlike"]';
    else if (action === "unfollow") sel = '[data-testid$="-unfollow"]';
    else if (action === "mix") {
      const pool = ['[data-testid="like"]', '[data-testid="bookmark"]', '[data-testid$="-follow"]', '[data-testid="retweet"]'];
      sel = pool[Math.floor(Math.random() * pool.length)];
    }
    for (const btn of document.querySelectorAll(sel)) {
      if (seen.has(btn)) continue;
      const r = btn.getBoundingClientRect();
      if (r.width === 0 || r.height === 0) continue;
      if (keyword) {
        const art = btn.closest ? btn.closest("article") : null;
        if (!art || !art.innerText.toLowerCase().includes(keyword.toLowerCase())) continue;
      }
      return btn;
    }
    return null;
  }

  function nextDelayMs() {
    if (!useHumanCap) {
      // Storm speed: 30ms to 320ms
      return 30 + Math.floor(Math.random() * 290);
    }
    const lo = Math.max(20, Math.min(2000, minMs));
    const hi = Math.max(lo, Math.min(2000, maxMs));
    return lo + Math.floor(Math.random() * (hi - lo + 1));
  }

  function step() {
    if (!running) return;
    if (isLockedOrCaptcha()) {
      if (window.B40Bridge) window.B40Bridge.onAccountSuspended();
      stop("⚠️ ক্যাপচা/লক ধরা পড়েছে — স্টপ!");
      return;
    }
    if (done >= target) {
      if (window.B40Bridge) window.B40Bridge.awardPoints(30, "Storm " + action + " x" + done);
      stop("🎉 সম্পন্ন! মোট " + done + "/" + target + " সফল ✓");
      return;
    }
    const st = document.getElementById("_b40_st");
    const btn = findNext();
    if (!btn) {
      window.scrollBy({ top: 520 + Math.floor(Math.random() * 380), behavior: "auto" });
      if (st) st.textContent = `⚡ স্ক্রল করে টার্গেট খুঁজছে... (${done}/${target})`;
      updateMiniBadge();
      timer = setTimeout(step, 280);
      return;
    }
    if (btn.__scrollOnly) {
      window.scrollBy({ top: 480 + Math.floor(Math.random() * 320), behavior: "auto" });
      done++;
      const d = nextDelayMs();
      if (st) st.textContent = `👀 Feed Boost ${done}/${target} (${d}ms)`;
      updateMiniBadge();
      timer = setTimeout(step, d);
      return;
    }
    seen.add(btn);
    if (safeClick(btn)) {
      if (action === "retweet" || btn.getAttribute("data-testid") === "retweet") {
        setTimeout(() => document.querySelector('[data-testid="retweetConfirm"]')?.click(), 120);
      }
      if (action === "unfollow") {
        setTimeout(() => document.querySelector('[data-testid="confirmationSheetConfirm"]')?.click(), 120);
      }
      if (action === "reply") {
        setTimeout(() => {
          const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
          if (tb) {
            tb.focus();
            const txt = spinText(replyText || "{🔥 Fire clip!|💯 Worth watching!|⚡ Insane post!}");
            document.execCommand("insertText", false, txt);
            setTimeout(() => document.querySelector('[data-testid*="tweetButton"]')?.click(), 180);
          }
        }, 250);
      }
      done++;
      const d = nextDelayMs();
      if (st) st.textContent = `⚡ ${done}/${target} • ${d}ms তুফান স্পিড`;
      updateMiniBadge();
      timer = setTimeout(step, d);
    } else {
      timer = setTimeout(step, 140);
    }
  }

  function makeDraggable(el, handle) {
    let dragging = false, sx = 0, sy = 0, ox = 0, oy = 0, moved = false;
    handle.addEventListener("touchstart", e => {
      const t = e.touches[0];
      const r = el.getBoundingClientRect();
      el.style.transform = "none";
      el.style.left = r.left + "px";
      el.style.top = r.top + "px";
      el.style.right = "auto";
      sx = t.clientX; sy = t.clientY; ox = r.left; oy = r.top;
      dragging = true; moved = false;
    }, { passive: true });
    handle.addEventListener("touchmove", e => {
      if (!dragging) return;
      const t = e.touches[0];
      const dx = t.clientX - sx, dy = t.clientY - sy;
      if (Math.hypot(dx, dy) > 6) moved = true;
      const nx = Math.max(6, Math.min(window.innerWidth - el.offsetWidth - 6, ox + dx));
      const ny = Math.max(46, Math.min(window.innerHeight - el.offsetHeight - 10, oy + dy));
      el.style.left = nx + "px";
      el.style.top = ny + "px";
    }, { passive: true });
    handle.addEventListener("touchend", () => {
      dragging = false;
      if (minimized && !moved) toggleMinimize(false);
    }, { passive: true });
  }

  function toggleMinimize(min) {
    minimized = min;
    const full = document.getElementById("_b40_full_body");
    const mini = document.getElementById("_b40_mini");
    const box = document.getElementById("_b40_pop");
    if (!full || !mini || !box) return;
    if (min) {
      full.style.display = "none";
      mini.style.display = "flex";
      box.style.width = "auto";
      box.style.padding = "7px 12px";
      box.style.borderRadius = "999px";
      box.style.left = "auto";
      box.style.right = "10px";
      updateMiniBadge();
    } else {
      full.style.display = "block";
      mini.style.display = "none";
      box.style.width = "296px";
      box.style.padding = "11px";
      box.style.borderRadius = "16px";
    }
  }

  function open(mode, title) {
    action = mode || "mix";
    let box = document.getElementById("_b40_pop");
    if (!box) {
      box = document.createElement("div");
      box.id = "_b40_pop";
      box.style.cssText = "position:fixed;left:50%;top:62px;transform:translateX(-50%);z-index:2147483647;width:296px;background:rgba(11,18,34,0.96);color:#F8FAFC;border:1.8px solid #00E5FF;border-radius:16px;padding:11px;box-shadow:0 14px 36px rgba(0,0,0,0.95);font-family:system-ui,sans-serif;font-size:11.5px;backdrop-filter:blur(8px);";
      box.innerHTML = `
        <div id="_b40_mini" style="display:none;align-items:center;gap:6px;font-weight:900;color:#00FF9D;font-size:12px;cursor:pointer;">⚡ 0/50</div>
        <div id="_b40_full_body">
          <div id="_b40_drag" style="display:flex;justify-content:space-between;align-items:center;margin-bottom:7px;cursor:move;">
            <b id="_b40_ttl" style="color:#00E5FF;font-size:12px;">⚡ X Storm Runner</b>
            <div style="display:flex;gap:6px;align-items:center;">
              <span id="_b40_min_btn" style="background:#1E293B;color:#38BDF8;border-radius:6px;padding:2px 8px;font-weight:900;cursor:pointer;">—</span>
              <span id="_b40_x" style="background:#3F121E;color:#FB7185;border-radius:6px;padding:2px 7px;font-weight:900;cursor:pointer;">✕</span>
            </div>
          </div>
          <div style="display:flex;gap:4px;margin-bottom:6px;">
            <button class="_b40_p" data-n="25" style="flex:1;background:#162136;color:#38BDF8;border:1px solid #38BDF8;border-radius:7px;padding:5px 2px;font-weight:800;">25</button>
            <button class="_b40_p" data-n="50" style="flex:1;background:#162136;color:#10B981;border:1px solid #10B981;border-radius:7px;padding:5px 2px;font-weight:800;">50</button>
            <button class="_b40_p" data-n="100" style="flex:1;background:#162136;color:#F59E0B;border:1px solid #F59E0B;border-radius:7px;padding:5px 2px;font-weight:800;">100</button>
            <button class="_b40_p" data-n="200" style="flex:1;background:#162136;color:#A855F7;border:1px solid #A855F7;border-radius:7px;padding:5px 2px;font-weight:800;">200</button>
            <button class="_b40_p" data-n="500" style="flex:1;background:#162136;color:#EC4899;border:1px solid #EC4899;border-radius:7px;padding:5px 2px;font-weight:800;">500</button>
          </div>
          <div style="display:flex;gap:5px;margin-bottom:6px;">
            <input id="_b40_cnt" type="number" min="1" max="1000" value="50" placeholder="সংখ্যা" style="width:76px;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;font-size:11.5px;font-weight:700;">
            <input id="_b40_kw" placeholder="কীওয়ার্ড ফিল্টার (ঐচ্ছিক)" style="flex:1;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;font-size:11px;">
          </div>
          <input id="_b40_rep" placeholder="Auto Reply Spintax ({Nice!|🔥 Fire!})" style="display:none;width:100%;box-sizing:border-box;background:#111A2E;color:#FDE68A;border:1px solid #F59E0B;border-radius:8px;padding:6px;margin-bottom:6px;font-size:11px;">
          <div style="background:#0F172A;border:1px solid #1E293B;border-radius:8px;padding:6px;margin-bottom:6px;">
            <label style="display:flex;align-items:center;justify-content:space-between;font-size:10.5px;color:#CBD5E1;">
              <span><input type="checkbox" id="_b40_cap_on"> Human Delay (≤ 2s, ডিফল্ট OFF = তুফান)</span>
            </label>
            <div id="_b40_cap_row" style="display:none;gap:5px;margin-top:5px;">
              <input id="_b40_min_ms" type="number" min="20" max="2000" value="250" placeholder="Min ms" style="flex:1;background:#111A2E;color:#38BDF8;border:1px solid #263B59;border-radius:6px;padding:4px;font-size:10.5px;">
              <input id="_b40_max_ms" type="number" min="50" max="2000" value="1400" placeholder="Max ≤2000ms" style="flex:1;background:#111A2E;color:#10B981;border:1px solid #263B59;border-radius:6px;padding:4px;font-size:10.5px;">
            </div>
            <div style="display:flex;align-items:center;gap:6px;margin-top:5px;">
              <span style="font-size:10px;color:#94A3B8;">Opacity:</span>
              <input id="_b40_op" type="range" min="25" max="100" value="96" style="flex:1;height:14px;">
            </div>
          </div>
          <div style="display:flex;gap:6px;">
            <button id="_b40_go" style="flex:1;background:linear-gradient(135deg,#10B981,#00E5FF);color:#060B16;border:0;border-radius:8px;padding:8px;font-weight:900;font-size:12px;">🚀 তুফান শুরু করো</button>
            <button id="_b40_stp" style="background:#EF4444;color:#fff;border:0;border-radius:8px;padding:8px 12px;font-weight:900;font-size:12px;">⏹</button>
          </div>
          <div id="_b40_st" style="color:#00FF9D;font-size:10.5px;margin-top:6px;text-align:center;">⚡ Storm Engine Ready (0ms Delay)</div>
        </div>
      `;
      document.body.appendChild(box);
      makeDraggable(box, document.getElementById("_b40_drag"));
      makeDraggable(box, document.getElementById("_b40_mini"));
      document.getElementById("_b40_min_btn").onclick = () => toggleMinimize(true);
      document.getElementById("_b40_x").onclick = () => { stop(); box.style.display = "none"; };
      document.getElementById("_b40_stp").onclick = () => stop("⏹ বন্ধ করা হয়েছে");
      document.getElementById("_b40_cap_on").onchange = e => {
        useHumanCap = e.target.checked;
        document.getElementById("_b40_cap_row").style.display = useHumanCap ? "flex" : "none";
      };
      document.getElementById("_b40_op").oninput = e => {
        box.style.opacity = (parseInt(e.target.value, 10) / 100).toFixed(2);
      };
      box.querySelectorAll("._b40_p").forEach(b => b.onclick = () => document.getElementById("_b40_cnt").value = b.getAttribute("data-n"));
      document.getElementById("_b40_go").onclick = () => {
        target = Math.max(1, Math.min(1000, parseInt(document.getElementById("_b40_cnt").value, 10) || 50));
        keyword = document.getElementById("_b40_kw").value.trim();
        replyText = document.getElementById("_b40_rep").value.trim();
        useHumanCap = document.getElementById("_b40_cap_on").checked;
        minMs = Math.max(20, Math.min(2000, parseInt(document.getElementById("_b40_min_ms").value, 10) || 250));
        maxMs = Math.max(minMs, Math.min(2000, parseInt(document.getElementById("_b40_max_ms").value, 10) || 1400));
        done = 0; running = true;
        document.getElementById("_b40_st").textContent = `⚡ চলছে (0/${target})...`;
        updateMiniBadge();
        step();
      };
    }
    box.style.display = "";
    toggleMinimize(false);
    document.getElementById("_b40_rep").style.display = (action === "reply") ? "block" : "none";
    document.getElementById("_b40_ttl").textContent = "⚡ " + (title || "X Storm Runner");
  }

  setTimeout(() => {
    try {
      const a = document.querySelector('a[data-testid="AppTabBar_Profile_Link"]');
      if (a && window.B40Bridge) {
        const u = (a.getAttribute("href") || "").replace("/", "").trim();
        if (u && /^[A-Za-z0-9_]{1,15}$/.test(u)) window.B40Bridge.onUserDetected(u);
      }
      if (isLockedOrCaptcha() && window.B40Bridge) window.B40Bridge.onAccountSuspended();
    } catch (e) {}
  }, 1500);

  window.__b40Auto = { open, stop };
})();
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_AUTOMATOR_V4_JS

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_card_v4.js..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CARD_V4_JS' > "$ROOT/app/src/main/assets/x_card_v4.js"
(function() {
  if (window.__b40Card) { window.__b40Card.open(); return; }
  const R = /card:\/\/\d{15,22}/;
  let cardUri = "", armed = false, autoPin = false;
  const origStr = JSON.stringify;
  JSON.stringify = function(x) {
    if (armed && cardUri && x && x.variables && "tweet_text" in x.variables) {
      x.variables.card_uri = cardUri; armed = false;
      const s = document.getElementById("_b40c_st"); if (s) s.textContent = "✓ HOOKED: " + cardUri;
      if (window.B40Bridge) window.B40Bridge.awardPoints(30, "X Video Card Post");
    }
    return origStr.apply(this, arguments);
  };
  function scanCard() {
    let f = (document.body.innerHTML.match(R) || [])[0] || "";
    if (!f) {
      const seen = new WeakSet();
      function walkObj(o, dep) {
        if (f || !o || typeof o !== "object" || dep > 7 || seen.has(o)) return;
        seen.add(o);
        for (const k in o) {
          if (f) return;
          if (k === "return" || k === "_owner" || k === "stateNode") continue;
          try {
            const v = o[k];
            if (typeof v === "string") { const m = v.match(R); if (m) { f = m[0]; return; } }
            else if (v && typeof v === "object") walkObj(v, dep + 1);
          } catch (e) {}
        }
      }
      document.querySelectorAll("article,[data-testid='card.wrapper'],div").forEach(el => {
        if (f) return;
        for (const k in el) if (k.startsWith("__react")) walkObj(el[k], 0);
      });
    }
    return f;
  }
  function open() {
    let b = document.getElementById("_b40c_box");
    if (!b) {
      b = document.createElement("div"); b.id = "_b40c_box";
      b.style.cssText = "position:fixed;top:64px;left:50%;transform:translateX(-50%);z-index:2147483647;width:292px;background:linear-gradient(145deg,#2E1065,#0B1222);color:#F8FAFC;border:2px solid #00E5FF;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
      b.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:7px;">
          <b style="color:#00E5FF;font-size:13px;">🎬 X Video Card Post</b>
          <span id="_b40c_x" style="color:#EF4444;font-weight:900;cursor:pointer;padding:2px 7px;">✕</span>
        </div>
        <div style="display:flex;gap:5px;margin-bottom:6px;">
          <input id="_b40c_uri" placeholder="card://..." style="flex:1;background:#111A2E;color:#10B981;border:1px solid #38BDF8;border-radius:8px;padding:6px;font-size:11px;">
          <button id="_b40c_scan" style="background:#00E5FF;color:#060B16;border:0;border-radius:8px;padding:6px 10px;font-weight:900;">XRay</button>
        </div>
        <textarea id="_b40c_cap" placeholder="ক্যাপশন ({Watch|Full} clip 🔥)" style="width:100%;box-sizing:border-box;height:54px;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;margin-bottom:6px;font-size:11.5px;"></textarea>
        <label style="display:block;margin-bottom:7px;color:#CBD5E1;font-size:11px;"><input type="checkbox" id="_b40c_pin"> পোস্টের পর অটো-পিন (Auto Pin)</label>
        <button id="_b40c_go" style="width:100%;background:linear-gradient(135deg,#10B981,#00E5FF);color:#060B16;border:0;border-radius:9px;padding:9px;font-weight:900;">🚀 AUTO CARD POST</button>
        <div id="_b40c_st" style="color:#F59E0B;font-size:10.5px;margin-top:6px;text-align:center;">XRay চেপে card:// ধরে পোস্ট করো</div>
      `;
      document.body.appendChild(b);
      document.getElementById("_b40c_x").onclick = () => b.style.display = "none";
      document.getElementById("_b40c_scan").onclick = () => {
        const m = scanCard();
        if (m) { cardUri = m; document.getElementById("_b40c_uri").value = m; document.getElementById("_b40c_st").textContent = "✓ পাওয়া গেছে: " + m; }
        else document.getElementById("_b40c_st").textContent = "⚠️ পেজে card:// পাওয়া যায়নি";
      };
      document.getElementById("_b40c_go").onclick = () => {
        cardUri = document.getElementById("_b40c_uri").value.trim();
        if (!R.test(cardUri)) { document.getElementById("_b40c_st").textContent = "✕ সঠিক card:// URI দাও!"; return; }
        let cap = document.getElementById("_b40c_cap").value.replace(/\{([^{}]+)\}/g, (_, g) => { const p = g.split("|"); return p[Math.floor(Math.random() * p.length)]; });
        armed = true; autoPin = document.getElementById("_b40c_pin").checked;
        b.style.display = "none";
        let tries = 0, iv = setInterval(() => {
          const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
          if (tb) {
            clearInterval(iv); tb.focus();
            if (cap) document.execCommand("insertText", false, cap);
            setTimeout(() => {
              document.querySelector('[data-testid*="tweetButton"]')?.click();
              if (autoPin) setTimeout(() => { document.querySelector('[data-testid="caret"]')?.click(); setTimeout(() => [...document.querySelectorAll('[role="menuitem"]')].find(e => /Pin/i.test(e.textContent))?.click(), 450); }, 1600);
            }, 450);
          } else {
            if (tries === 0 || tries === 5) document.querySelector('[data-testid*="Tweet_Button"],a[href="/compose/post"]')?.click();
            if (++tries > 12) clearInterval(iv);
          }
        }, 250);
      };
    }
    b.style.display = "";
    const autoFound = scanCard();
    if (autoFound && !cardUri) { cardUri = autoFound; document.getElementById("_b40c_uri").value = autoFound; }
  }
  window.__b40Card = { open };
})();
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CARD_V4_JS

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_sniffer_v4.js..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_SNIFFER_V4_JS' > "$ROOT/app/src/main/assets/x_sniffer_v4.js"
(function() {
  if (window.__b40Sniff) return;
  const mp4Map = new Map();

  function isMp4(u) {
    if (!u || typeof u !== "string" || !u.startsWith("http")) return false;
    const l = u.toLowerCase();
    if (l.includes(".m4s") || l.includes(".m3u8") || l.includes(".ts") || l.includes(".mpd") || l.includes("init.mp4") || l.includes("mp4a") || l.includes("byterange")) return false;
    return l.includes(".mp4") || l.includes(".webm");
  }
  function isVideoThumb(u) {
    if (!u || typeof u !== "string") return false;
    const l = u.toLowerCase();
    return l.includes("video_thumb") || l.includes("amplify_video") || l.includes("tweet_video");
  }
  function score(u) {
    const m = u.match(/\/(\d+)x(\d+)\//);
    return m ? parseInt(m[1], 10) * parseInt(m[2], 10) : 100000;
  }
  function top3(urls) {
    const out = [], seen = new Set();
    [...urls].filter(isMp4).sort((a, b) => score(b) - score(a)).forEach(u => {
      const c = u.replace(/\\\//g, "/").trim(), b = c.split("?")[0];
      if (!seen.has(b)) { seen.add(b); out.push(c); }
    });
    if (out.length === 0) return [];
    if (out.length === 1) return [out[0]];
    if (out.length === 2) return [out[0], out[1]];
    return [out[0], out[Math.floor(out.length / 2)], out[out.length - 1]];
  }
  function addTid(tid, u) {
    if (!isMp4(u) || !tid) return;
    const clean = u.replace(/\\\//g, "/").trim();
    if (!mp4Map.has(tid)) mp4Map.set(tid, new Set());
    mp4Map.get(tid).add(clean);
  }
  function walkJson(node, tid, vis, dep) {
    if (!node || typeof node !== "object" || dep > 14 || vis.has(node)) return;
    vis.add(node);
    if (Array.isArray(node)) { node.forEach(x => walkJson(x, tid, vis, dep + 1)); return; }
    const nextTid = (typeof node.rest_id === "string" && /^\d{15,22}$/.test(node.rest_id)) ? node.rest_id :
                    (typeof node.id_str === "string" && /^\d{15,22}$/.test(node.id_str)) ? node.id_str : tid;
    if (node.video_info && Array.isArray(node.video_info.variants)) {
      node.video_info.variants.forEach(v => { if (v && v.url) addTid(nextTid, v.url); });
    }
    for (const k in node) {
      try {
        const val = node[k];
        if (typeof val === "string" && val.includes("video.twimg.com")) {
          (val.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => addTid(nextTid, u));
        } else if (val && typeof val === "object") {
          walkJson(val, nextTid, vis, dep + 1);
        }
      } catch (e) {}
    }
  }

  const _of = window.fetch;
  window.fetch = function(u, o) {
    return _of.apply(this, arguments).then(r => {
      try {
        const s = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (s.includes("graphql") || s.includes("Tweet") || s.includes("Timeline") || s.includes("cards") || s.includes("adaptive")) {
          r.clone().json().then(j => walkJson(j, "", new WeakSet(), 0)).catch(() => {});
        }
      } catch (e) {}
      return r;
    });
  };

  const _xo = XMLHttpRequest.prototype.open, _xs = XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.open = function(m, u) { this.__b40u = u; return _xo.apply(this, arguments); };
  XMLHttpRequest.prototype.send = function() {
    this.addEventListener("load", function() {
      try {
        if (this.responseText && this.responseText.includes("video.twimg.com")) {
          const j = JSON.parse(this.responseText);
          walkJson(j, "", new WeakSet(), 0);
        }
      } catch (e) {}
    });
    return _xs.apply(this, arguments);
  };

  function extractFromScopedFiber(scopeEl) {
    const found = [];
    if (!scopeEl) return found;
    const vis = new WeakSet();
    function walkFiber(obj, dep) {
      if (!obj || typeof obj !== "object" || dep > 14 || vis.has(obj)) return;
      vis.add(obj);
      if (Array.isArray(obj)) {
        for (let i = 0; i < Math.min(obj.length, 25); i++) walkFiber(obj[i], dep + 1);
        return;
      }
      if (obj.video_info && Array.isArray(obj.video_info.variants)) {
        obj.video_info.variants.forEach(v => { if (v && v.url && isMp4(v.url)) found.push(v.url); });
      }
      if (Array.isArray(obj.variants)) {
        obj.variants.forEach(v => { if (v && v.url && isMp4(v.url)) found.push(v.url); });
      }
      for (const k in obj) {
        if (k === "return" || k === "_owner" || k === "stateNode" || k === "alternate" || k === "sibling") continue;
        try {
          const val = obj[k];
          if (typeof val === "string" && val.includes("video.twimg.com")) {
            (val.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => found.push(u));
          } else if (val && typeof val === "object") {
            walkFiber(val, dep + 1);
          }
        } catch (e) {}
      }
    }
    const nodes = [scopeEl, ...scopeEl.querySelectorAll("video,[data-testid='videoPlayer'],[data-testid='card.wrapper'],[data-testid='tweetPhoto'],div")].slice(0, 40);
    for (const el of nodes) {
      for (const k in el) {
        if (k.startsWith("__reactProps") || k.startsWith("__reactFiber")) walkFiber(el[k], 0);
      }
    }
    return found;
  }

  function getTid(art) {
    if (art) {
      for (const a of art.querySelectorAll('a[href*="/status/"]')) {
        const m = (a.getAttribute("href") || "").match(/\/status\/(\d{15,22})/);
        if (m) return m[1];
      }
    }
    return (location.href.match(/\/status\/(\d{15,22})/) || [])[1] || "";
  }

  function collectVideoForArticle(art, vid) {
    const arr = [];
    const scope = art || (vid ? vid.closest("div") : null);
    if (vid && isMp4(vid.currentSrc || vid.src)) arr.push(vid.currentSrc || vid.src);
    if (vid) vid.querySelectorAll("source").forEach(s => { if (isMp4(s.src)) arr.push(s.src); });
    const tid = getTid(art);
    if (tid && mp4Map.has(tid)) mp4Map.get(tid).forEach(u => arr.push(u));
    if (scope) extractFromScopedFiber(scope).forEach(u => arr.push(u));
    return top3(arr);
  }

  function openSheet(items, mediaType) {
    const old = document.getElementById("_b40_dl"); if (old) old.remove();
    const m = document.createElement("div"); m.id = "_b40_dl";
    m.style.cssText = "position:fixed;left:50%;bottom:68px;transform:translateX(-50%);z-index:2147483647;width:308px;background:#0B1222;color:#F8FAFC;border:1.8px solid #10B981;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
    m.innerHTML = '<div style="display:flex;justify-content:space-between;margin-bottom:8px;"><b style="color:#10B981;">📥 Direct Media (' + (mediaType || 'Video') + ')</b><span id="_b40_dx" style="color:#EF4444;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span></div><div id="_b40_db"></div>';
    document.body.appendChild(m);
    document.getElementById("_b40_dx").onclick = () => m.remove();
    const db = document.getElementById("_b40_db");
    if (!items.length) {
      db.innerHTML = "<div style='color:#FDA4AF;'>⚠️ এই পোস্টের ভিডিও স্ট্রিম এখনো লোড হয়নি — ভিডিওটি ১ সেকেন্ড প্লে করে আবার চাপো!</div>";
      return;
    }
    const tiers = ["🔥 HIGH HD", "⚡ MEDIUM SD", "📦 LOW SAVER"];
    items.slice(0, 3).forEach((u, i) => {
      const res = (u.match(/\/(\d+x\d+)\//) || [])[1] || "";
      const card = document.createElement("div"); card.style.cssText = "background:#162136;border:1px solid #2C4369;border-radius:10px;padding:8px;margin-bottom:7px;";
      const lbl = document.createElement("div"); lbl.textContent = tiers[i] + (res ? " [" + res + "]" : "") + " • Clean"; lbl.style.cssText = "font-size:11px;font-weight:700;margin-bottom:6px;color:#E2E8F0;";
      const row = document.createElement("div"); row.style.cssText = "display:flex;gap:5px;";
      const bPl = document.createElement("button"); bPl.textContent = "▶ নতুন ট্যাব"; bPl.style.cssText = "background:#00E5FF;color:#060B16;border:0;border-radius:7px;padding:6px 9px;font-weight:900;font-size:10.5px;";
      bPl.onclick = () => {
        if (window.B40Bridge && window.B40Bridge.openInNewTab) window.B40Bridge.openInNewTab(u);
        else window.open(u, "_blank");
        m.remove();
      };
      const bCp = document.createElement("button"); bCp.textContent = "📋 লিংক"; bCp.style.cssText = "flex:1;background:#F59E0B;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bCp.onclick = () => { if (window.B40Bridge) window.B40Bridge.copyText("Media URL", u); m.remove(); };
      const bDl = document.createElement("button"); bDl.textContent = "📥 সেভ"; bDl.style.cssText = "flex:1;background:#10B981;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bDl.onclick = () => { if (window.B40Bridge) window.B40Bridge.downloadUrl(u); m.remove(); };
      row.appendChild(bPl); row.appendChild(bCp); row.appendChild(bDl); card.appendChild(lbl); card.appendChild(row); db.appendChild(card);
    });
  }

  function scanCurrent() {
    const cy = window.innerHeight / 2;
    const arts = [...document.querySelectorAll("article")];
    const art = arts.find(a => { const r = a.getBoundingClientRect(); return r.top <= cy && r.bottom >= cy; }) || arts[0];
    if (!art) { openSheet([], "Video"); return; }

    const vid = art.querySelector("video");
    const hasVideoBox = vid || art.querySelector('[data-testid="videoPlayer"],[data-testid="videoComponent"]');
    if (hasVideoBox) {
      const items = collectVideoForArticle(art, vid);
      openSheet(items, "Video");
      return;
    }

    const im = art.querySelector('img[src*="pbs.twimg.com/media"]');
    if (im && im.src && !isVideoThumb(im.src)) {
      const orig = im.src.replace(/name=[a-z0-9_]+/i, "name=orig");
      openSheet([orig, orig.replace("name=orig", "name=large"), orig.replace("name=orig", "name=small")], "Image");
      return;
    }
    openSheet([], "Video");
  }

  document.addEventListener("contextmenu", e => {
    const t = e.target; if (!t || !window.B40Bridge) return;
    if (t.closest && t.closest('[data-testid="tweetText"],input,textarea,[role="textbox"],p,h1,h2,h3')) return;
    if (window.getSelection && String(window.getSelection()).trim().length > 0) return;

    const art = t.closest ? t.closest("article") : null;
    const vBox = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("[data-testid='videoPlayer'],[data-testid='videoComponent'],[data-testid='card.wrapper'],video") : null);
    const isImg = t.tagName === "IMG";
    const imgIsVideoPoster = isImg && (isVideoThumb(t.src) || Boolean(vBox));

    if (vBox || imgIsVideoPoster) {
      const vid = vBox ? (vBox.tagName === "VIDEO" ? vBox : vBox.querySelector("video")) : (art ? art.querySelector("video") : null);
      const items = collectVideoForArticle(art, vid);
      if (!items.length) return;
      e.preventDefault();
      openSheet(items, "Video");
      return;
    }

    if (isImg && t.src && t.src.startsWith("http") && !t.src.includes("emoji") && !isVideoThumb(t.src)) {
      e.preventDefault();
      const orig = t.src.includes("pbs.twimg.com") ? t.src.replace(/name=[a-z0-9_]+/i, "name=orig") : t.src;
      const items = t.src.includes("pbs.twimg.com") ? [orig, orig.replace("name=orig", "name=large"), orig.replace("name=orig", "name=small")] : [orig];
      openSheet(items, "Image");
    }
  }, true);

  window.__b40Sniff = { openSheet, scanCurrent };
})();
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_SNIFFER_V4_JS

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/RefreshRateHelper.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_REFRESHRATEHELPER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/RefreshRateHelper.java"
package com.rafi.browser40;

import android.app.Activity;
import android.os.Build;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

public class RefreshRateHelper {
    public static int forceMaxRefreshRate(Activity act) {
        int bestHz = 60;
        if (act == null) return bestHz;
        try {
            Window w = act.getWindow();
            if (w == null) return bestHz;
            w.setFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
            if (Build.VERSION.SDK_INT >= 23) {
                Display d = (Build.VERSION.SDK_INT >= 30) ? act.getDisplay() : act.getWindowManager().getDefaultDisplay();
                if (d != null) {
                    Display.Mode[] modes = d.getSupportedModes();
                    Display.Mode best = d.getMode();
                    for (Display.Mode m : modes) {
                        if (m.getRefreshRate() > best.getRefreshRate()) best = m;
                    }
                    WindowManager.LayoutParams lp = w.getAttributes();
                    lp.preferredDisplayModeId = best.getModeId();
                    lp.preferredRefreshRate = Math.max(120.0f, best.getRefreshRate());
                    w.setAttributes(lp);
                    bestHz = Math.round(best.getRefreshRate());
                }
            }
        } catch (Throwable ignored) {}
        return bestHz;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_REFRESHRATEHELPER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/FingerprintMatrixEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FINGERPRINTMATRIXENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/FingerprintMatrixEngine.java"
package com.rafi.browser40;

import org.json.JSONObject;
import java.security.MessageDigest;
import java.util.Random;

public class FingerprintMatrixEngine {

    private static final String[] CHROME_BUILDS = {
        "134.0.6998.135", "134.0.6998.166", "135.0.7049.79", "135.0.7049.111",
        "136.0.7103.60",  "136.0.7103.125", "137.0.7151.40", "137.0.7151.89",
        "138.0.7204.35",  "138.0.7204.63",  "139.0.7258.24", "139.0.7258.52"
    };
    private static final String[] ANDROID_VERS = { "13", "14", "15" };

    private static final String[][] REAL_DEVICES = {
        {"SM-S938B", "Samsung Galaxy S25 Ultra", "Qualcomm", "Adreno (TM) 830", "8", "12"},
        {"SM-S928B", "Samsung Galaxy S24 Ultra", "Qualcomm", "Adreno (TM) 750", "8", "12"},
        {"SM-S921B", "Samsung Galaxy S24", "ARM", "Xclipse 940", "8", "8"},
        {"SM-A556E", "Samsung Galaxy A55 5G", "ARM", "Xclipse 530", "8", "8"},
        {"SM-A356E", "Samsung Galaxy A35 5G", "ARM", "Mali-G68 MP5", "8", "8"},
        {"Pixel 9 Pro", "Google Pixel 9 Pro", "ARM", "Mali-G715 MC7", "8", "16"},
        {"Pixel 9", "Google Pixel 9", "ARM", "Mali-G715 MC7", "8", "12"},
        {"Pixel 8a", "Google Pixel 8a", "ARM", "Mali-G715", "8", "8"},
        {"24117RN76G", "Redmi Note 14", "ARM", "Mali-G57 MC2", "8", "8"},
        {"24090RA29G", "Redmi Note 14 Pro", "ARM", "Mali-G615 MC2", "8", "8"},
        {"23127PN0CG", "Xiaomi 14", "Qualcomm", "Adreno (TM) 750", "8", "12"},
        {"2311DRK48G", "POCO X6 Pro", "ARM", "Mali-G615 MC6", "8", "12"},
        {"CPH2581", "OnePlus 12", "Qualcomm", "Adreno (TM) 750", "8", "12"},
        {"CPH2609", "OnePlus Nord 4", "Qualcomm", "Adreno (TM) 732", "8", "8"},
        {"RMX3851", "Realme GT 6", "Qualcomm", "Adreno (TM) 735", "8", "12"},
        {"V2348", "Vivo V40 5G", "Qualcomm", "Adreno (TM) 720", "8", "8"},
        {"A142", "Nothing Phone (2a)", "ARM", "Mali-G610 MC4", "8", "8"},
        {"motorola edge 50 pro", "Motorola Edge 50 Pro", "Qualcomm", "Adreno (TM) 720", "8", "12"}
    };

    private static long sha256Seed(String key) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest((key == null ? "b40" : key).getBytes("UTF-8"));
            long v = 0;
            for (int i = 0; i < 8; i++) v = (v << 8) | (d[i] & 0xFFL);
            return Math.abs(v);
        } catch (Exception e) { return Math.abs((key == null ? "b40" : key).hashCode()); }
    }

    public static JSONObject buildIdentity(String profileId) {
        return buildIdentityFromSeed(sha256Seed(profileId + "_" + System.nanoTime()));
    }

    public static JSONObject buildDeterministicIdentity(String profileId) {
        return buildIdentityFromSeed(sha256Seed(profileId));
    }

    private static JSONObject buildIdentityFromSeed(long seed) {
        String[] d = REAL_DEVICES[(int) (seed % REAL_DEVICES.length)];
        String chrome = CHROME_BUILDS[(int) ((seed / 7) % CHROME_BUILDS.length)];
        String andVer = ANDROID_VERS[(int) ((seed / 23) % ANDROID_VERS.length)];
        boolean reducedUa = ((seed / 31) % 10) < 6;
        String ua = "Mozilla/5.0 (Linux; Android " + andVer + "; " + (reducedUa ? "K" : d[0]) + ") AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chrome + " Mobile Safari/537.36";

        JSONObject fp = new JSONObject();
        try {
            fp.put("device_name", d[1]); fp.put("model", d[0]); fp.put("vendor", d[2]); fp.put("renderer", d[3]);
            fp.put("cores", Integer.parseInt(d[4])); fp.put("ram", Integer.parseInt(d[5]));
            fp.put("chrome", chrome.split("\\.")[0]); fp.put("android", andVer); fp.put("ua", ua);
        } catch (Exception ignored) {}
        return fp;
    }

    public static String generateValidatedMobileUA() {
        Random r = new Random();
        for (int i = 0; i < 5; i++) {
            String ua = buildIdentityFromSeed(Math.abs(r.nextLong())).optString("ua", "");
            if (isAuthenticUA(ua)) return ua;
        }
        return "Mozilla/5.0 (Linux; Android 14; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.7204.63 Mobile Safari/537.36";
    }

    public static boolean isAuthenticUA(String ua) {
        if (ua == null || ua.length() < 60) return false;
        if (ua.contains("; wv)") || ua.contains("Version/4.0")) return false;
        return ua.contains("Chrome/13") && (ua.contains("Android 13") || ua.contains("Android 14") || ua.contains("Android 15"));
    }

    public static String getSelfAuditSummary(JSONObject profile) {
        String ua = profile != null ? profile.optString("ua", "") : "";
        boolean ok = isAuthenticUA(ua);
        return (ok ? "✅ 100% Real Latest Chrome UA Verified" : "⚠️ Old/Invalid UA — Rotate Now")
            + "\n• WebView '; wv)' Leak: " + (ua.contains("; wv)") ? "❌ FOUND" : "✅ CLEAN")
            + "\n• Device: " + (profile != null ? profile.optString("device_name", "Real Android") : "Real Android")
            + "\n• Matrix Space: 100,000,000+ Unique Hardware Seeds";
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FINGERPRINTMATRIXENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CromiteBridge.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CROMITEBRIDGE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CromiteBridge.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.webkit.WebView;
import androidx.browser.customtabs.CustomTabsIntent;

public class CromiteBridge {
    public static final String PKG_CROMITE = "org.cromite.cromite";
    public static final String PKG_CROMITE_WV = "org.cromite.webview";
    public static final String OFFICIAL_RELEASES = "https://github.com/uazo/cromite/releases";

    public static boolean isCromiteBrowserInstalled(Context c) { return isPkg(c, PKG_CROMITE); }
    public static boolean isCromiteWebViewInstalled(Context c) { return isPkg(c, PKG_CROMITE_WV); }

    private static boolean isPkg(Context c, String pkg) {
        try { c.getPackageManager().getPackageInfo(pkg, 0); return true; }
        catch (Exception e) { return false; }
    }

    public static String getActiveWebViewEngineInfo(Context c) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                PackageInfo pi = WebView.getCurrentWebViewPackage();
                if (pi != null) {
                    boolean cr = pi.packageName != null && pi.packageName.toLowerCase().contains("cromite");
                    return (cr ? "🛡️ CROMITE WEBVIEW ACTIVE: " : "⚡ Hardened Chromium: ") + pi.packageName + " (" + pi.versionName + ")";
                }
            }
        } catch (Throwable ignored) {}
        return "⚡ Hardened Isolated Chromium Core";
    }

    public static boolean openInCromiteCustomTab(Context c, String url) {
        if (!isCromiteBrowserInstalled(c)) return false;
        try {
            CustomTabsIntent cti = new CustomTabsIntent.Builder().setShowTitle(true).build();
            cti.intent.setPackage(PKG_CROMITE);
            cti.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cti.launchUrl(c, Uri.parse(url == null || url.isEmpty() ? "https://x.com/home" : url));
            return true;
        } catch (Exception e) { return false; }
    }

    public static void openOfficialCromiteDownload(Context c) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(OFFICIAL_RELEASES));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception ignored) {}
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CROMITEBRIDGE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CredentialParser.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CREDENTIALPARSER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CredentialParser.java"
package com.rafi.browser40;

import org.json.JSONObject;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CredentialParser {

    public static class Parsed {
        public String user = "";
        public String pass = "";
        public String email = "";
        public String authToken = "";
        public String ct0 = "";
        public String cookieHeader = "";
    }

    private static final Pattern AUTH_KV = Pattern.compile("auth_token=([A-Za-z0-9_-]{24,80})");
    private static final Pattern CT0_KV  = Pattern.compile("ct0=([A-Za-z0-9_-]{24,200})");
    private static final Pattern HEX_TOK = Pattern.compile("\\b([a-fA-F0-9]{32,48})\\b");

    public static Parsed parseLine(String raw) {
        Parsed out = new Parsed();
        if (raw == null || raw.trim().isEmpty()) return out;
        String s = raw.trim();

        if (s.startsWith("[")) {
            out.cookieHeader = s;
            Matcher m = Pattern.compile("\"name\"\\s*:\\s*\"auth_token\"[^}]*\"value\"\\s*:\\s*\"([^\"]+)\"").matcher(s);
            if (m.find()) out.authToken = m.group(1).trim();
            Matcher mc = Pattern.compile("\"name\"\\s*:\\s*\"ct0\"[^}]*\"value\"\\s*:\\s*\"([^\"]+)\"").matcher(s);
            if (mc.find()) out.ct0 = mc.group(1).trim();
            return out;
        }

        if (s.contains("\t") && s.split("\t").length >= 7) {
            String[] cols = s.split("\t");
            if ("auth_token".equals(cols[5].trim())) {
                out.authToken = cols[6].trim();
                out.cookieHeader = "auth_token=" + out.authToken + ";";
                return out;
            }
        }

        Matcher mkv = AUTH_KV.matcher(s);
        if (mkv.find()) {
            out.authToken = mkv.group(1).trim();
            Matcher mct = CT0_KV.matcher(s);
            if (mct.find()) out.ct0 = mct.group(1).trim();
            out.cookieHeader = s.endsWith(";") ? s : (s + ";");
            return out;
        }

        if (s.contains(":") || s.contains("|") || s.contains("\t")) {
            String[] parts = s.split("[:|\\t]+");
            if (parts.length == 3) {
                out.user = parts[0].trim().replace("@", "");
                out.pass = parts[1].trim();
                out.authToken = parts[2].trim().replace("auth_token=", "").replace(";", "");
            } else {
                for (int i = 0; i < parts.length; i++) {
                    String p = parts[i].trim();
                    if (p.isEmpty()) continue;
                    if (p.contains("@") && p.contains(".") && out.email.isEmpty()) out.email = p;
                    else if ((p.matches("^[a-fA-F0-9]{32,48}$") || p.startsWith("auth_token=")) && out.authToken.isEmpty()) {
                        out.authToken = p.replace("auth_token=", "").replace(";", "").trim();
                    } else if (i == 0 && out.user.isEmpty()) out.user = p.replace("@", "");
                    else if (out.pass.isEmpty()) out.pass = p;
                    else if (out.authToken.isEmpty() && p.matches("^[A-Za-z0-9_-]{28,64}$")) out.authToken = p;
                }
            }
            if (!out.authToken.isEmpty()) out.cookieHeader = "auth_token=" + out.authToken + ";";
            return out;
        }

        String stripped = s.replace(";", "").replace("\"", "").trim();
        if (stripped.matches("^[A-Za-z0-9_-]{28,64}$")) {
            out.authToken = stripped;
            out.cookieHeader = "auth_token=" + stripped + ";";
            return out;
        }

        Matcher mh = HEX_TOK.matcher(s);
        if (mh.find()) {
            out.authToken = mh.group(1);
            out.cookieHeader = "auth_token=" + out.authToken + ";";
        }
        return out;
    }

    public static void applyToProfile(JSONObject profile, Parsed p) {
        if (profile == null || p == null) return;
        try {
            if (!p.user.isEmpty()) profile.put("x_user", p.user);
            if (!p.pass.isEmpty()) profile.put("x_pass", p.pass);
            if (!p.email.isEmpty()) profile.put("x_email", p.email);
            if (!p.authToken.isEmpty()) {
                profile.put("auth_token", p.authToken);
                profile.put("cookies_header", p.cookieHeader.isEmpty() ? ("auth_token=" + p.authToken + ";") : p.cookieHeader);
            } else if (!p.cookieHeader.isEmpty()) {
                profile.put("cookies_header", p.cookieHeader);
            }
        } catch (Exception ignored) {}
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CREDENTIALPARSER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/AccountCheckerEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_ACCOUNTCHECKERENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/AccountCheckerEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

public class AccountCheckerEngine {
    private static final String X_BEARER = "Bearer AAAAAAAAAAAAAAAAAAAAANRILgAAAAAAnNwIzUejRCOuH5E6I8xnZz4puTs%3D1Zv7ttfk8LF81IUq16cHjhLTvJu4FA33AGWWjCpTnA";

    public static class Result {
        public String status = "CHECK";
        public String username = "";
    }

    public static String checkPublicUserSafe(String username) {
        String u = username == null ? "" : username.trim().replace("@", "");
        if (u.isEmpty() || !u.matches("^[A-Za-z0-9_]{1,15}$")) return "CHECK";
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://api.fxtwitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; Browser40Check/4.0)");
            c.setConnectTimeout(5500); c.setReadTimeout(5500);
            int code = c.getResponseCode();
            if (code == 404 || code == 403 || code == 410) return "SUSPENDED";
            if (code == 200) {
                JSONObject j = new JSONObject(readSafe(c.getInputStream()));
                JSONObject usr = j.optJSONObject("user");
                if (j.optInt("code", 0) == 200 && usr != null && usr.optString("screen_name", "").equalsIgnoreCase(u)) return "LIVE";
                return "SUSPENDED";
            }
        } catch (Exception ignored) {}
        return "CHECK";
    }

    public static Result checkSingleTokenSafe(String authToken, String username) {
        Result res = new Result();
        String tok = authToken == null ? "" : authToken.replace("auth_token=", "").replace(";", "").trim();
        String u = username == null ? "" : username.trim().replace("@", "");

        if (!tok.isEmpty()) {
            try {
                String ct0 = "";
                HttpURLConnection c1 = (HttpURLConnection) new URL("https://x.com/i/api/1.1/account/settings.json").openConnection();
                c1.setRequestProperty("User-Agent", FingerprintMatrixEngine.generateValidatedMobileUA());
                c1.setRequestProperty("Authorization", X_BEARER);
                c1.setRequestProperty("Cookie", "auth_token=" + tok);
                c1.setConnectTimeout(6000); c1.setReadTimeout(6000);
                c1.getResponseCode();
                Map<String, List<String>> hdrs = c1.getHeaderFields();
                if (hdrs != null) {
                    for (Map.Entry<String, List<String>> en : hdrs.entrySet()) {
                        if (en.getKey() != null && en.getKey().equalsIgnoreCase("Set-Cookie")) {
                            for (String sc : en.getValue()) {
                                if (sc.startsWith("ct0=")) { ct0 = sc.substring(4).split(";")[0].trim(); break; }
                            }
                        }
                    }
                }
                if (!ct0.isEmpty()) {
                    HttpURLConnection c2 = (HttpURLConnection) new URL("https://x.com/i/api/1.1/account/settings.json").openConnection();
                    c2.setRequestProperty("User-Agent", FingerprintMatrixEngine.generateValidatedMobileUA());
                    c2.setRequestProperty("Authorization", X_BEARER);
                    c2.setRequestProperty("x-csrf-token", ct0);
                    c2.setRequestProperty("x-twitter-active-user", "yes");
                    c2.setRequestProperty("x-twitter-auth-type", "OAuth2Session");
                    c2.setRequestProperty("Cookie", "auth_token=" + tok + "; ct0=" + ct0);
                    c2.setConnectTimeout(6000); c2.setReadTimeout(6000);
                    int code = c2.getResponseCode();
                    String body = readSafe(code >= 400 ? c2.getErrorStream() : c2.getInputStream());
                    if (code == 200 && body.contains("screen_name")) {
                        String sn = new JSONObject(body).optString("screen_name", "").trim();
                        if (!sn.isEmpty()) {
                            res.username = sn;
                            res.status = "SUSPENDED".equals(checkPublicUserSafe(sn)) ? "SUSPENDED" : "LIVE";
                            return res;
                        }
                    } else if (code == 401 || code == 403 || body.contains("\"code\":64") || body.contains("\"code\":326") || body.toLowerCase().contains("suspended")) {
                        res.status = "SUSPENDED";
                        return res;
                    }
                }
            } catch (Exception ignored) {}
        }

        if (!u.isEmpty()) {
            res.username = u;
            res.status = checkPublicUserSafe(u);
        }
        return res;
    }

    public static String fetchLiveIpAndLog(Context ctx) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("http://ip-api.com/json/?fields=status,country,city,query,isp,mobile,proxy").openConnection();
            c.setConnectTimeout(6000); c.setReadTimeout(6000);
            JSONObject j = new JSONObject(readSafe(c.getInputStream()));
            if ("success".equalsIgnoreCase(j.optString("status"))) {
                String ip = j.optString("query");
                SharedPreferences sp = ctx.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
                String prev = sp.getString("last_ip", "");
                String warn = prev.isEmpty() ? "🆕 প্রথম IP রেকর্ড হয়েছে" : (prev.equals(ip) ? "⚠️ সতর্কতা: আগের একই IP (" + ip + ") — Airplane Mode ON/OFF দাও!" : "✅ ফ্রেশ নতুন IP (" + prev + " → " + ip + ")");
                sp.edit().putString("last_ip", ip).apply();
                try {
                    JSONArray arr = new JSONArray(sp.getString("ip_hist_30", "[]"));
                    JSONArray next = new JSONArray();
                    next.put(ProfileDatabase.bdTime() + " • " + ip + " (" + j.optString("city") + ")");
                    for (int i = 0; i < Math.min(arr.length(), 29); i++) next.put(arr.get(i));
                    sp.edit().putString("ip_hist_30", next.toString()).apply();
                } catch (Exception ignored) {}
                return "📡 Live IP: " + ip
                    + "\n🌍 Location: " + j.optString("city") + ", " + j.optString("country")
                    + "\n📶 ISP: " + j.optString("isp")
                    + "\n📱 Mobile Carrier: " + (j.optBoolean("mobile") ? "✅ YES (Best for X!)" : "Wi-Fi/Broadband")
                    + "\n🛡️ Flagged Proxy: " + (j.optBoolean("proxy") ? "⚠️ YES" : "✅ NO (Clean)")
                    + "\n\n" + warn;
            }
        } catch (Exception e) { return "⚠️ IP চেক এরর: " + e.getMessage(); }
        return "⚠️ IP লোড হয়নি";
    }

    private static String readSafe(InputStream is) {
        if (is == null) return "";
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_ACCOUNTCHECKERENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CleanDownloader.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CLEANDOWNLOADER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CleanDownloader.java"
package com.rafi.browser40;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.os.Build;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;

public class CleanDownloader {
    private static final String CH_ID = "browser40_dl_ch";

    private static File resolveDownloadDir() {
        File dl = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Browser_4.0");
        if (!dl.exists()) dl.mkdirs();
        return dl;
    }

    private static void notifyUser(Context c, int id, String title, String msg, boolean ongoing) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CH_ID, "Browser 4.0 Downloads", NotificationManager.IMPORTANCE_HIGH));
            Notification.Builder b = (Build.VERSION.SDK_INT >= 26) ? new Notification.Builder(c, CH_ID) : new Notification.Builder(c);
            b.setSmallIcon(android.R.drawable.stat_sys_download_done)
             .setContentTitle(title).setContentText(msg).setOngoing(ongoing).setAutoCancel(!ongoing);
            nm.notify(id, b.build());
        } catch (Throwable ignored) {}
    }

    public static String startCleanDownload(final Context c, final String urlStr, final String mime, final String ua) {
        if (urlStr == null || !urlStr.startsWith("http")) return "⚠️ ভুল ডাউনলোড লিংক!";
        String low = urlStr.toLowerCase();
        final boolean isMp4 = low.contains(".mp4") || low.contains("video.twimg.com");
        final boolean isImg = !isMp4 && (low.contains(".jpg") || low.contains(".jpeg") || low.contains(".png") || low.contains(".webp") || low.contains("pbs.twimg.com"));
        String fn = URLUtil.guessFileName(urlStr, null, isMp4 ? "video/mp4" : (isImg ? "image/jpeg" : mime));
        if (isMp4 && !fn.toLowerCase().endsWith(".mp4")) fn = "Clean_MP4_" + System.currentTimeMillis() + ".mp4";
        if (isImg && !fn.toLowerCase().endsWith(".jpg") && !fn.toLowerCase().endsWith(".png")) fn = "Clean_HD_" + System.currentTimeMillis() + ".jpg";
        final String safeName = fn.replaceAll("[^a-zA-Z0-9._-]", "_");
        final int nid = (int) (System.currentTimeMillis() % 100000);

        notifyUser(c, nid, "📥 ডাউনলোড হচ্ছে (Download/Browser_4.0)", safeName, true);
        DailyPointsEngine.award(c, 10, "Media Download");

        new Thread(() -> {
            try {
                File dir = resolveDownloadDir();
                File out = new File(dir, safeName);
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(15000); conn.setReadTimeout(35000);
                String ck = CookieManager.getInstance().getCookie(urlStr);
                if (ck != null && !ck.isEmpty()) conn.setRequestProperty("Cookie", ck);
                if (ua != null && !ua.isEmpty()) conn.setRequestProperty("User-Agent", ua);

                InputStream is = new BufferedInputStream(conn.getInputStream(), 65536);
                if (isImg) {
                    Bitmap bmp = BitmapFactory.decodeStream(is); is.close();
                    if (bmp != null) {
                        FileOutputStream fos = new FileOutputStream(out);
                        bmp.compress(Bitmap.CompressFormat.JPEG, 94, fos);
                        fos.flush(); fos.close(); bmp.recycle();
                    } else { notifyUser(c, nid, "❌ ডাউনলোড ব্যর্থ", safeName, false); return; }
                } else {
                    FileOutputStream fos = new FileOutputStream(out);
                    byte[] buf = new byte[65536]; int n;
                    while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
                    is.close();
                    if (isMp4) {
                        byte[] atom = new byte[16];
                        atom[3] = 16; atom[4] = 'f'; atom[5] = 'r'; atom[6] = 'e'; atom[7] = 'e';
                        byte[] rnd = new byte[8]; new Random().nextBytes(rnd);
                        System.arraycopy(rnd, 0, atom, 8, 8);
                        fos.write(atom);
                    }
                    fos.flush(); fos.close();
                }
                MediaScannerConnection.scanFile(c, new String[]{ out.getAbsolutePath() }, null, null);
                notifyUser(c, nid, "✅ ডাউনলোড সম্পন্ন (Download/Browser_4.0)", safeName, false);
            } catch (Exception e) {
                notifyUser(c, nid, "❌ ডাউনলোড এরর", e.getMessage() == null ? "Failed" : e.getMessage(), false);
            }
        }).start();
        return "📥 Download/Browser_4.0 ফোল্ডারে সেভ হচ্ছে: " + safeName;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CLEANDOWNLOADER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/StealthJsBuilder.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_STEALTHJSBUILDER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/StealthJsBuilder.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;

public class StealthJsBuilder {
    public static String buildStealth(Context c, JSONObject profile) {
        boolean fullMask = ConfigStore.isFullMasking(c);
        boolean blockWebRtc = ConfigStore.isWebRtcBlock(c);
        StringBuilder sb = new StringBuilder();
        sb.append("(function(){if(window.__b40St)return;window.__b40St=1;try{");
        sb.append("if(navigator.webdriver===true){Object.defineProperty(Navigator.prototype,'webdriver',{get:()=>false,configurable:true});}");
        if (blockWebRtc) {
            sb.append("if(window.RTCPeerConnection){window.RTCPeerConnection=function(){throw new DOMException('NotAllowedError');};}");
            sb.append("if(window.webkitRTCPeerConnection){window.webkitRTCPeerConnection=window.RTCPeerConnection;}");
        }
        if (fullMask && profile != null) {
            JSONObject fp = FingerprintMatrixEngine.buildDeterministicIdentity(profile.optString("id", "b40"));
            String vendor = fp.optString("vendor", "Qualcomm").replace("'", "");
            String renderer = fp.optString("renderer", "Adreno (TM) 750").replace("'", "");
            int cores = fp.optInt("cores", 8);
            int ram = fp.optInt("ram", 8);
            sb.append("Object.defineProperty(navigator,'hardwareConcurrency',{get:()=>").append(cores).append(",configurable:true});");
            sb.append("Object.defineProperty(navigator,'deviceMemory',{get:()=>").append(ram).append(",configurable:true});");
            sb.append("const _gp=WebGLRenderingContext.prototype.getParameter;WebGLRenderingContext.prototype.getParameter=function(p){if(p===37445)return '").append(vendor).append("';if(p===37446)return '").append(renderer).append("';return _gp.call(this,p);};");
        }
        sb.append("}catch(e){}})();");
        return sb.toString();
    }

    public static String buildZoomCss(int pct) {
        double z = Math.max(50, Math.min(130, pct)) / 100.0;
        return "(function(){try{if(document.documentElement)document.documentElement.style.zoom='" + z + "';}catch(e){}})();";
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_STEALTHJSBUILDER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/MotivationEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_MOTIVATIONENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/MotivationEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class MotivationEngine {
    private static final long IDLE_REFRESH_MS = 15L * 60L * 1000L;
    private static JSONObject SEEDS = null;

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
    }

    private static JSONObject loadSeeds(Context c) {
        if (SEEDS != null) return SEEDS;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("motivation_seeds_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            SEEDS = new JSONObject(sb.toString());
            return SEEDS;
        } catch (Exception e) { return new JSONObject(); }
    }

    public static int getTotalCount(Context c) {
        JSONObject s = loadSeeds(c);
        JSONArray o = s.optJSONArray("openers"), m = s.optJSONArray("middles"), e = s.optJSONArray("closers");
        if (o != null && m != null && e != null && o.length() > 0 && m.length() > 0 && e.length() > 0) {
            return o.length() * m.length() * e.length();
        }
        return 10800;
    }

    public static String getByIndex(Context c, int idx) {
        JSONObject s = loadSeeds(c);
        JSONArray o = s.optJSONArray("openers"), m = s.optJSONArray("middles"), e = s.optJSONArray("closers");
        if (o != null && m != null && e != null && o.length() > 0 && m.length() > 0 && e.length() > 0) {
            int safe = Math.abs(idx);
            int oi = (safe / (m.length() * e.length())) % o.length();
            int mi = (safe / e.length()) % m.length();
            int ei = safe % e.length();
            return o.optString(oi) + " " + m.optString(mi) + " " + e.optString(ei);
        }
        return "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম — আজই গেম বদলাবে! 🚀🔥";
    }

    public static long getBdtEarned(Context c) { return sp(c).getLong("m_bdt", 0L); }
    public static long getBdtGoal(Context c) { return sp(c).getLong("m_goal", 100000L); }
    public static void addBdt(Context c, long amt) {
        sp(c).edit().putLong("m_bdt", getBdtEarned(c) + amt).apply();
        DailyPointsEngine.award(c, 50, "Sale Logged");
    }

    public static String getCurrentOrIdleQuote(Context c) {
        SharedPreferences p = sp(c);
        int idx = p.getInt("m_cur_idx", -1);
        long ts = p.getLong("m_cur_ts", 0L);
        if (idx < 0 || (System.currentTimeMillis() - ts) >= IDLE_REFRESH_MS) {
            return advanceQuoteOnRead(c, false);
        }
        return getByIndex(c, idx);
    }

    public static String advanceQuoteOnRead(Context c, boolean givePoints) {
        SharedPreferences p = sp(c);
        int total = Math.max(1, getTotalCount(c));
        Random r = new Random();
        int chosen = r.nextInt(total);
        try {
            JSONObject seen = new JSONObject(p.getString("m_seen_map", "{}"));
            for (int tries = 0; tries < 50; tries++) {
                int cand = r.nextInt(total);
                if (seen.optInt(String.valueOf(cand), 0) < 3) { chosen = cand; break; }
            }
            if (seen.length() > 4000) seen = new JSONObject();
            seen.put(String.valueOf(chosen), seen.optInt(String.valueOf(chosen), 0) + 1);
            p.edit().putInt("m_cur_idx", chosen).putLong("m_cur_ts", System.currentTimeMillis()).putString("m_seen_map", seen.toString()).apply();
        } catch (Exception ignored) {
            p.edit().putInt("m_cur_idx", chosen).putLong("m_cur_ts", System.currentTimeMillis()).apply();
        }
        if (givePoints) DailyPointsEngine.award(c, 10, "Motivation Read");
        return getByIndex(c, chosen);
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_MOTIVATIONENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/OfflineSpintaxEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_OFFLINESPINTAXENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/OfflineSpintaxEngine.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OfflineSpintaxEngine {
    private static JSONObject CACHED = null;
    private static final Pattern SPIN_PAT = Pattern.compile("\\{([^{}]+)\\}");

    private static JSONObject loadDb(Context c) {
        if (CACHED != null) return CACHED;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("offline_spintax_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            CACHED = new JSONObject(sb.toString());
            return CACHED;
        } catch (Exception e) { return new JSONObject(); }
    }

    public static String spin(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        Random r = new Random();
        String cur = raw;
        for (int pass = 0; pass < 5; pass++) {
            Matcher m = SPIN_PAT.matcher(cur);
            if (!m.find()) break;
            StringBuffer sb = new StringBuffer();
            m.reset();
            while (m.find()) {
                String[] parts = m.group(1).split("\\|");
                m.appendReplacement(sb, Matcher.quoteReplacement(parts[r.nextInt(parts.length)]));
            }
            m.appendTail(sb);
            cur = sb.toString();
        }
        return cur;
    }

    public static String genViralHook(Context c) {
        JSONArray a = loadDb(c).optJSONArray("hooks");
        if (a != null && a.length() > 0) return spin(a.optString(new Random().nextInt(a.length())));
        return spin("{Wait till the end|Watch this closely} {🔥|⚡} 👇");
    }

    public static String genViralReply(Context c) {
        JSONArray a = loadDb(c).optJSONArray("replies");
        if (a != null && a.length() > 0) return spin(a.optString(new Random().nextInt(a.length())));
        return spin("{Full link right here|Check the full clip here} {👇|🔥}");
    }

    public static String genOfflineIdentitySummary(Context c) {
        Random r = new Random();
        JSONObject db = loadDb(c);
        JSONArray fn = db.optJSONArray("first_names");
        JSONArray ln = db.optJSONArray("last_names");
        String f = (fn != null && fn.length() > 0) ? fn.optString(r.nextInt(fn.length())) : "Liam";
        String l = (ln != null && ln.length() > 0) ? ln.optString(r.nextInt(ln.length())) : "Carter";
        String user = (f + l).toLowerCase() + (100 + r.nextInt(8999));
        String pass = f.substring(0, 2) + "#" + (100000 + r.nextInt(899999)) + l.substring(0, 2).toLowerCase() + "!";
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        String dob = months[r.nextInt(12)] + " " + (1 + r.nextInt(27)) + ", " + (1994 + r.nextInt(10));
        return "👤 Name: " + f + " " + l + "\n🔗 User: @" + user + "\n🔐 Pass: " + pass + "\n📅 DOB: " + dob;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_OFFLINESPINTAXENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/DailyPointsEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_DAILYPOINTSENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/DailyPointsEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DailyPointsEngine {

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
    }

    private static String todayBd() {
        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        s.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));
        return s.format(new Date());
    }

    private static void ensureToday(Context c) {
        SharedPreferences p = sp(c);
        String today = todayBd();
        String last = p.getString("dp_date", "");
        if (!today.equals(last)) {
            int streak = p.getInt("dp_streak", 0);
            int prevPts = p.getInt("dp_today_pts", 0);
            int target = p.getInt("dp_target", 500);
            if (!last.isEmpty() && prevPts >= target) streak++;
            else if (!last.isEmpty() && prevPts == 0) streak = 0;
            p.edit().putString("dp_date", today).putInt("dp_today_pts", 0).putBoolean("dp_hit_today", false).putInt("dp_streak", streak).apply();
        }
    }

    public static int getTodayPoints(Context c) { ensureToday(c); return sp(c).getInt("dp_today_pts", 0); }
    public static int getDailyTarget(Context c) { return sp(c).getInt("dp_target", 500); }
    public static void setDailyTarget(Context c, int t) { sp(c).edit().putInt("dp_target", Math.max(50, Math.min(10000, t))).apply(); }
    public static long getLifetimePoints(Context c) { return sp(c).getLong("dp_lifetime_pts", 0L); }
    public static int getStreakDays(Context c) { ensureToday(c); return sp(c).getInt("dp_streak", 0); }

    public static String getRankBadge(Context c) {
        long life = getLifetimePoints(c);
        if (life >= 10000) return "👑 X-Legend";
        if (life >= 5000)  return "💎 Commander";
        if (life >= 2000)  return "🎯 Sniper";
        if (life >= 600)   return "⚡ Hustler";
        return "🔥 Striker";
    }

    public static String award(Context c, int pts, String label) {
        ensureToday(c);
        SharedPreferences p = sp(c);
        int cur = p.getInt("dp_today_pts", 0) + pts;
        int target = p.getInt("dp_target", 500);
        long life = p.getLong("dp_lifetime_pts", 0L) + pts;
        boolean alreadyHit = p.getBoolean("dp_hit_today", false);
        String bonusMsg = "";
        if (!alreadyHit && cur >= target) {
            cur += 100; life += 100;
            p.edit().putBoolean("dp_hit_today", true).apply();
            bonusMsg = " 🏆 DAILY TARGET HIT (+100 BONUS!)";
        }
        p.edit().putInt("dp_today_pts", cur).putLong("dp_lifetime_pts", life).apply();
        return "⚡ +" + pts + " pts (" + label + ") • আজ: " + cur + "/" + target + bonusMsg;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_DAILYPOINTSENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CookieVault.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEVAULT_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CookieVault.java"
package com.rafi.browser40;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.LinkedHashMap;
import java.util.Map;

public class CookieVault {
    private static final String[] X_URLS = {"https://x.com", "https://mobile.x.com", "https://ads.x.com", "https://twitter.com"};

    private static File vaultFile(Context c, String pid) {
        File d = new File(ProfileDatabase.getDbRoot(c), "vaults");
        if (!d.exists()) d.mkdirs();
        return new File(d, (pid == null ? "def" : pid).replaceAll("[^a-zA-Z0-9_-]", "_") + ".json");
    }

    public static JSONObject readLiveCookies() {
        JSONObject out = new JSONObject();
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.flush();
            Map<String, String> map = new LinkedHashMap<>();
            for (String u : X_URLS) {
                String raw = cm.getCookie(u);
                if (raw == null || raw.trim().isEmpty()) continue;
                for (String part : raw.split(";")) {
                    int eq = part.indexOf('=');
                    if (eq > 0) {
                        String k = part.substring(0, eq).trim(), v = part.substring(eq + 1).trim();
                        if (!k.isEmpty() && !v.isEmpty()) map.put(k, v);
                    }
                }
            }
            StringBuilder hdr = new StringBuilder();
            String tok = "", ct0 = "";
            for (Map.Entry<String, String> e : map.entrySet()) {
                if (hdr.length() > 0) hdr.append("; ");
                hdr.append(e.getKey()).append("=").append(e.getValue());
                if ("auth_token".equals(e.getKey())) tok = e.getValue();
                if ("ct0".equals(e.getKey())) ct0 = e.getValue();
            }
            out.put("count", map.size());
            out.put("authToken", tok);
            out.put("ct0", ct0);
            out.put("header", hdr.toString());
        } catch (Exception ignored) {}
        return out;
    }

    public static void snapshot(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return;
        try {
            JSONObject live = readLiveCookies();
            String tok = live.optString("authToken", "").trim();
            if (live.optInt("count", 0) == 0) return;
            File vf = vaultFile(c, pid);
            FileOutputStream fos = new FileOutputStream(vf);
            fos.write(live.toString().getBytes("UTF-8"));
            fos.close();
            if (!tok.isEmpty()) {
                ProfileDatabase.updateProfileFields(c, pid, new JSONObject()
                    .put("auth_token", tok)
                    .put("cookies_header", live.optString("header")));
            }
        } catch (Exception ignored) {}
    }

    public static void clearVault(Context c, String pid) {
        try { File f = vaultFile(c, pid); if (f.exists()) f.delete(); } catch (Exception ignored) {}
    }

    public static void restoreAsync(final Context c, final String pid, final String fallbackHeader, final boolean fastReuse, final Runnable onReady) {
        try {
            final CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            String data = (fallbackHeader != null && !fallbackHeader.trim().isEmpty()) ? fallbackHeader.trim() : "";
            if (data.isEmpty()) {
                try {
                    File f = vaultFile(c, pid);
                    if (f.exists()) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
                        StringBuilder sb = new StringBuilder(); String l;
                        while ((l = br.readLine()) != null) sb.append(l);
                        br.close();
                        data = new JSONObject(sb.toString()).optString("header", "").trim();
                    }
                } catch (Exception ignored) {}
            }
            final String finalData = data;
            if (fastReuse) {
                if (!finalData.isEmpty()) importToManager(finalData);
                cm.flush();
                if (onReady != null) onReady.run();
                return;
            }
            WebStorage.getInstance().deleteAllData();
            cm.removeAllCookies(r1 -> {
                if (!finalData.isEmpty()) importToManager(finalData);
                cm.flush();
                if (onReady != null) new Handler(Looper.getMainLooper()).postDelayed(onReady, 35);
            });
        } catch (Exception e) {
            if (onReady != null) onReady.run();
        }
    }

    public static void importToManager(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) return;
        CredentialParser.Parsed p = CredentialParser.parseLine(rawInput);
        String raw = !p.cookieHeader.isEmpty() ? p.cookieHeader : rawInput.trim();
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        try {
            if (raw.startsWith("[")) {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i); if (o == null) continue;
                    String k = o.optString("name").trim(), v = o.optString("value").trim();
                    if (!k.isEmpty() && !v.isEmpty()) setCookieBoth(cm, k, v, "auth_token".equals(k));
                }
            } else {
                for (String part : raw.split("[;\n]+")) {
                    int eq = part.indexOf('=');
                    if (eq > 0) {
                        String k = part.substring(0, eq).trim(), v = part.substring(eq + 1).trim();
                        if (!k.isEmpty() && !v.isEmpty()) setCookieBoth(cm, k, v, "auth_token".equals(k));
                    }
                }
            }
            cm.flush();
        } catch (Exception ignored) {}
    }

    private static void setCookieBoth(CookieManager cm, String k, String v, boolean httpOnly) {
        String cleanV = v.replace(";", "").trim();
        String attrs = "; Path=/; Max-Age=31536000; Secure" + (httpOnly ? "; HttpOnly" : "");
        cm.setCookie("https://x.com", k + "=" + cleanV + "; Domain=.x.com" + attrs);
        cm.setCookie("https://mobile.x.com", k + "=" + cleanV + "; Domain=.x.com" + attrs);
        cm.setCookie("https://ads.x.com", k + "=" + cleanV + "; Domain=.x.com" + attrs);
        if ("auth_token".equals(k) || "ct0".equals(k)) {
            cm.setCookie("https://twitter.com", k + "=" + cleanV + "; Domain=.twitter.com" + attrs);
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEVAULT_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ProfileDatabase.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEDATABASE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ProfileDatabase.java"
package com.rafi.browser40;

import android.content.Context;
import android.os.Environment;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;

public class ProfileDatabase {

    public static File getDbRoot(Context c) {
        File d = new File(c.getFilesDir(), "browser40_db");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static String bdTime() {
        SimpleDateFormat s = new SimpleDateFormat("hh:mm a, dd MMM", Locale.US);
        s.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));
        return s.format(new Date());
    }

    public static synchronized JSONArray loadArray(File f) {
        try {
            if (!f.exists()) return new JSONArray();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONArray(sb.toString());
        } catch (Exception e) { return new JSONArray(); }
    }

    public static synchronized void saveArray(File f, JSONArray a) {
        try {
            File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(a.toString(2).getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

    // Strictly deduplicated profile loader by ID so duplicate profile cards NEVER appear!
    public static synchronized JSONArray loadProfiles(Context c) {
        JSONArray raw = loadArray(new File(getDbRoot(c), "profiles.json"));
        JSONArray clean = new JSONArray();
        Set<String> seenIds = new HashSet<>();
        for (int i = 0; i < raw.length(); i++) {
            JSONObject o = raw.optJSONObject(i);
            if (o == null) continue;
            String id = o.optString("id", "").trim();
            if (id.isEmpty()) {
                id = "B40_" + System.currentTimeMillis() + "_" + i;
                try { o.put("id", id); } catch (Exception ignored) {}
            }
            if (!seenIds.contains(id)) {
                seenIds.add(id);
                clean.put(o);
            }
        }
        return clean;
    }

    public static synchronized void saveProfiles(Context c, JSONArray a) {
        JSONArray clean = new JSONArray();
        Set<String> seenIds = new HashSet<>();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            String id = o.optString("id", "");
            if (!id.isEmpty() && !seenIds.contains(id)) {
                seenIds.add(id);
                clean.put(o);
            }
        }
        saveArray(new File(getDbRoot(c), "profiles.json"), clean);
    }

    public static synchronized JSONArray loadTrash(Context c) { return loadArray(new File(getDbRoot(c), "trash.json")); }
    public static synchronized void saveTrash(Context c, JSONArray a) { saveArray(new File(getDbRoot(c), "trash.json"), a); }

    public static synchronized List<String> loadFolders(Context c) {
        List<String> out = new ArrayList<>();
        JSONArray a = loadArray(new File(getDbRoot(c), "folders.json"));
        if (a.length() == 0) {
            out.add("All"); out.add("X Main"); out.add("X Warmup"); out.add("X Ads");
            saveFolders(c, out);
            return out;
        }
        for (int i = 0; i < a.length(); i++) {
            String s = a.optString(i, "").trim();
            if (!s.isEmpty() && !out.contains(s)) out.add(s);
        }
        if (!out.contains("All")) out.add(0, "All");
        return out;
    }

    public static synchronized void saveFolders(Context c, List<String> list) {
        JSONArray a = new JSONArray();
        for (String s : list) if (s != null && !s.trim().isEmpty()) a.put(s.trim());
        saveArray(new File(getDbRoot(c), "folders.json"), a);
    }

    public static JSONArray loadTop10Sites(Context c) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("x_config_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            JSONArray a = new JSONObject(sb.toString()).optJSONArray("top_10_sites");
            if (a != null && a.length() > 0) return a;
        } catch (Exception ignored) {}
        return new JSONArray();
    }

    public static synchronized JSONArray loadBookmarklets(Context c) {
        File f = new File(getDbRoot(c), "bookmarklets.json");
        JSONArray a = loadArray(f);
        if (a.length() == 0) {
            try {
                a.put(new JSONObject().put("name", "🎬 X Video Card Post (Highlighted)").put("code", "if(window.__b40Card)window.__b40Card.open();"));
                a.put(new JSONObject().put("name", "🔑 1-Tap auth_token Login").put("code", "(()=>{let t=prompt('auth_token দাও:');if(!t)return;t=t.replace(/auth_token=/i,'').replace(/;/g,'').trim();document.cookie='auth_token='+t+'; domain=.x.com; path=/; max-age=31536000; Secure';location.href='https://x.com/home';})();"));
                a.put(new JSONObject().put("name", "🔍 Page Card URI X-Ray").put("code", "(()=>{let m=[...new Set((document.body.innerHTML.match(/card:\\/\\/\\d{15,22}/g)||[]))];alert(m.length?m.join('\\n'):'0 cards found');})();"));
                a.put(new JSONObject().put("name", "🧹 Hide X Signup Popup").put("code", "document.querySelectorAll('[data-testid=\"sheetDialog\"]').forEach(e=>e.style.display='none');"));
                saveArray(f, a);
            } catch (Exception ignored) {}
        }
        return a;
    }

    public static synchronized void saveBookmarklets(Context c, JSONArray a) { saveArray(new File(getDbRoot(c), "bookmarklets.json"), a); }

    public static JSONObject createNewProfile(Context c, int serial, String folder) {
        String id = "B40_" + System.currentTimeMillis() + "_" + serial + "_" + new Random().nextInt(99999);
        JSONObject fp = FingerprintMatrixEngine.buildDeterministicIdentity(id);
        JSONObject p = new JSONObject();
        try {
            p.put("id", id);
            p.put("serial", serial);
            p.put("name", "X-PRO " + serial);
            p.put("folder", (folder == null || folder.isEmpty() || "All".equals(folder)) ? "X Main" : folder);
            p.put("x_user", ""); p.put("x_pass", ""); p.put("x_email", "");
            p.put("auth_token", ""); p.put("cookies_header", "");
            p.put("x_status", "NEW");
            p.put("start_url", ConfigStore.getDefaultStartUrl(c));
            p.put("zoom_pct", ConfigStore.getDefaultZoom(c));
            p.put("ua", fp.optString("ua"));
            p.put("device_name", fp.optString("device_name"));
            p.put("chrome", fp.optString("chrome"));
            p.put("note", "");
            p.put("created_at", bdTime());
            p.put("last_opened", "");
        } catch (Exception ignored) {}
        return p;
    }

    public static int getNextSerial(JSONArray profiles, JSONArray trash) {
        int max = 0;
        for (int i = 0; i < profiles.length(); i++) max = Math.max(max, profiles.optJSONObject(i).optInt("serial", 0));
        for (int i = 0; i < trash.length(); i++) max = Math.max(max, trash.optJSONObject(i).optInt("serial", 0));
        return max + 1;
    }

    public static synchronized int bulkImportRawText(Context c, String rawText, String targetFolder) {
        if (rawText == null || rawText.trim().isEmpty()) return 0;
        JSONArray profs = loadProfiles(c);
        JSONArray trash = loadTrash(c);
        int serial = getNextSerial(profs, trash);
        int added = 0;
        String trimmed = rawText.trim();

        try {
            if (trimmed.startsWith("[")) {
                JSONArray arr = new JSONArray(trimmed);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    if (item == null) continue;
                    if (item.has("name") && item.has("value") && !item.has("auth_token")) {
                        // Single cookie JSON array -> 1 profile
                        JSONObject p = createNewProfile(c, serial++, targetFolder);
                        CredentialParser.applyToProfile(p, CredentialParser.parseLine(trimmed));
                        profs.put(p);
                        added++;
                        break;
                    } else {
                        JSONObject p = createNewProfile(c, serial++, targetFolder);
                        if (!item.optString("name").isEmpty()) p.put("name", item.optString("name"));
                        if (!item.optString("x_user").isEmpty()) p.put("x_user", item.optString("x_user"));
                        if (!item.optString("user").isEmpty()) p.put("x_user", item.optString("user"));
                        if (!item.optString("x_pass").isEmpty()) p.put("x_pass", item.optString("x_pass"));
                        if (!item.optString("pass").isEmpty()) p.put("x_pass", item.optString("pass"));
                        if (!item.optString("x_email").isEmpty()) p.put("x_email", item.optString("x_email"));
                        if (!item.optString("auth_token").isEmpty()) {
                            p.put("auth_token", item.optString("auth_token"));
                            p.put("cookies_header", "auth_token=" + item.optString("auth_token") + ";");
                        }
                        if (!item.optString("cookies_header").isEmpty()) p.put("cookies_header", item.optString("cookies_header"));
                        if (!item.optString("cookies").isEmpty()) p.put("cookies_header", item.optString("cookies"));
                        if (!item.optString("note").isEmpty()) p.put("note", item.optString("note"));
                        profs.put(p);
                        added++;
                    }
                }
            } else {
                for (String line : trimmed.split("\r?\n")) {
                    String ln = line.trim();
                    if (ln.isEmpty() || ln.startsWith("#")) continue;
                    CredentialParser.Parsed parsed = CredentialParser.parseLine(ln);
                    if (parsed.user.isEmpty() && parsed.authToken.isEmpty() && parsed.cookieHeader.isEmpty()) continue;
                    JSONObject p = createNewProfile(c, serial++, targetFolder);
                    CredentialParser.applyToProfile(p, parsed);
                    if (!parsed.user.isEmpty()) p.put("name", "@" + parsed.user);
                    profs.put(p);
                    added++;
                }
            }
            if (added > 0) saveProfiles(c, profs);
        } catch (Exception ignored) {}
        return added;
    }

    public static synchronized void updateProfileFields(Context c, String id, JSONObject fields) {
        if (id == null || id.isEmpty() || fields == null) return;
        try {
            JSONArray a = loadProfiles(c);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                if (id.equals(o.optString("id"))) {
                    Iterator<String> it = fields.keys();
                    while (it.hasNext()) { String k = it.next(); o.put(k, fields.get(k)); }
                    a.put(i, o);
                    saveProfiles(c, a);
                    return;
                }
            }
        } catch (Exception ignored) {}
    }

    public static void updateProfileField(Context c, String id, String key, String val) {
        try { updateProfileFields(c, id, new JSONObject().put(key, val)); } catch (Exception ignored) {}
    }

    public static String exportMultiFormat(List<JSONObject> list, String fmt) {
        if ("JSON".equals(fmt)) {
            JSONArray a = new JSONArray();
            for (JSONObject o : list) a.put(o);
            try { return a.toString(2); } catch (Exception e) { return a.toString(); }
        }
        StringBuilder sb = new StringBuilder();
        for (JSONObject o : list) {
            String u = o.optString("x_user", ""), pw = o.optString("x_pass", ""), tok = o.optString("auth_token", "");
            String hdr = o.optString("cookies_header", "");
            if ("TOKEN".equals(fmt)) {
                if (!tok.isEmpty()) sb.append("auth_token=").append(tok).append(";\n");
            } else if ("RAW_TOKEN".equals(fmt)) {
                if (!tok.isEmpty()) sb.append(tok).append("\n");
            } else if ("COOKIE_HEADER".equals(fmt)) {
                if (!hdr.isEmpty()) sb.append(hdr).append("\n");
                else if (!tok.isEmpty()) sb.append("auth_token=").append(tok).append(";\n");
            } else {
                if (!tok.isEmpty() || !u.isEmpty()) sb.append(u).append(":").append(pw).append(":").append(tok).append("\n");
            }
        }
        return sb.toString().trim();
    }

    public static File exportCsvToDownloads(Context c, List<JSONObject> list) throws Exception {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Browser_4.0_Exports");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "Browser40_Profiles_" + System.currentTimeMillis() + ".csv");
        StringBuilder sb = new StringBuilder("Name,Folder,Status,Username,Password,Email,AuthToken,CookiesHeader,Created,LastRun,Device\n");
        for (JSONObject o : list) {
            sb.append(esc(o.optString("name"))).append(",").append(esc(o.optString("folder"))).append(",")
              .append(esc(o.optString("x_status"))).append(",").append(esc(o.optString("x_user"))).append(",")
              .append(esc(o.optString("x_pass"))).append(",").append(esc(o.optString("x_email"))).append(",")
              .append(esc(o.optString("auth_token"))).append(",").append(esc(o.optString("cookies_header"))).append(",")
              .append(esc(o.optString("created_at"))).append(",").append(esc(o.optString("last_opened"))).append(",")
              .append(esc(o.optString("device_name"))).append("\n");
        }
        FileOutputStream fos = new FileOutputStream(out);
        fos.write(sb.toString().getBytes("UTF-8"));
        fos.close();
        return out;
    }

    private static String esc(String s) { return s == null ? "\"\"" : "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\""; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEDATABASE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/SlotManager.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_SLOTMANAGER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/SlotManager.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SlotManager {

    private static File stateFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "slots_state.json");
    }

    private static synchronized JSONObject loadMap(Context c) {
        try {
            File f = stateFile(c);
            if (!f.exists()) return new JSONObject();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONObject(sb.toString());
        } catch (Exception e) { return new JSONObject(); }
    }

    private static synchronized void saveMap(Context c, JSONObject obj) {
        try {
            File f = stateFile(c);
            File tmp = new File(f.getParentFile(), "slots_state.tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(obj.toString().getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

    public static Class<?> getSlotClass(int slot) {
        switch (slot) {
            case 1: return BrowserSlot1Activity.class;
            case 2: return BrowserSlot2Activity.class;
            case 3: return BrowserSlot3Activity.class;
            case 4: return BrowserSlot4Activity.class;
            case 5: return BrowserSlot5Activity.class;
            case 6: return BrowserSlot6Activity.class;
            case 7: return BrowserSlot7Activity.class;
            case 8: return BrowserSlot8Activity.class;
            case 9: return BrowserSlot9Activity.class;
            case 10: return BrowserSlot10Activity.class;
            default: return BrowserSlot1Activity.class;
        }
    }

    public static synchronized boolean isRunning(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return false;
        return loadMap(c).has(pid);
    }

    public static synchronized int count(Context c) { return loadMap(c).length(); }

    public static synchronized int allocateSlot(Context c, JSONObject profile) {
        if (profile == null) return -1;
        String pid = profile.optString("id", "").trim();
        if (pid.isEmpty()) return -1;
        JSONObject map = loadMap(c);
        if (map.has(pid)) return map.optInt(pid, 1);

        boolean[] used = new boolean[11];
        Iterator<String> it = map.keys();
        while (it.hasNext()) {
            int s = map.optInt(it.next(), -1);
            if (s >= 1 && s <= 10) used[s] = true;
        }
        int freeSlot = -1;
        for (int s = 1; s <= 10; s++) {
            if (!used[s]) { freeSlot = s; break; }
        }
        if (freeSlot < 1) return -1;

        try {
            map.put(pid, freeSlot);
            saveMap(c, map);
            String now = ProfileDatabase.bdTime();
            profile.put("last_opened", now);
            ProfileDatabase.updateProfileField(c, pid, "last_opened", now);
        } catch (Exception ignored) {}
        return freeSlot;
    }

    public static synchronized int stopAndGetSlot(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return -1;
        JSONObject map = loadMap(c);
        int s = map.optInt(pid, -1);
        if (s > 0) { map.remove(pid); saveMap(c, map); }
        return s;
    }

    public static synchronized void stopAll(Context c) { saveMap(c, new JSONObject()); }

    public static synchronized List<String> getRunningPids(Context c) {
        List<String> out = new ArrayList<>();
        JSONObject map = loadMap(c);
        Iterator<String> it = map.keys();
        while (it.hasNext()) out.add(it.next());
        return out;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_SLOTMANAGER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CookieEditorDialog.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEEDITORDIALOG_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CookieEditorDialog.java"
package com.rafi.browser40;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.util.LinkedHashMap;
import java.util.Map;

public class CookieEditorDialog {

    private static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    private static void copyClip(Context c, String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(c, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        HapticEngine.play(c, HapticEngine.PATTERN_TAP);
        Toast.makeText(c, "📋 " + lbl + " কপি হয়েছে ✓", Toast.LENGTH_SHORT).show();
    }

    public static void show(final Context ctx, final JSONObject profile, final boolean inBrowserLive, final Runnable onSavedAndReload) {
        if (profile == null) return;
        final String pid = profile.optString("id", "");
        JSONObject live = inBrowserLive ? CookieVault.readLiveCookies() : new JSONObject();

        final String curUser = profile.optString("x_user", "");
        final String curPass = profile.optString("x_pass", "");
        final String curEmail = profile.optString("x_email", "");
        final String curNote = profile.optString("note", "");

        String hdr = inBrowserLive ? live.optString("header", "") : "";
        if (hdr.isEmpty()) hdr = profile.optString("cookies_header", "");
        final String curTok = !live.optString("authToken").isEmpty() ? live.optString("authToken") : profile.optString("auth_token", "");
        if (hdr.isEmpty() && !curTok.isEmpty()) hdr = "auth_token=" + curTok + ";";

        final LinkedHashMap<String, String> cookieMap = new LinkedHashMap<>();
        if (!hdr.isEmpty()) {
            for (String part : hdr.split("[;\n]+")) {
                int eq = part.indexOf('=');
                if (eq > 0) {
                    String k = part.substring(0, eq).trim(), v = part.substring(eq + 1).trim();
                    if (!k.isEmpty() && !v.isEmpty()) cookieMap.put(k, v);
                }
            }
        }
        if (!curTok.isEmpty() && !cookieMap.containsKey("auth_token")) cookieMap.put("auth_token", curTok);

        ScrollView sv = new ScrollView(ctx);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(ctx);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        final AlertDialog dlg = new AlertDialog.Builder(ctx).setView(sv).create();

        TextView head = new TextView(ctx);
        head.setText("🍪 Cookie & Vault Editor • " + profile.optString("name"));
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(14f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(ctx, 8));
        lay.addView(head);

        // Multi-Select Checkboxes
        LinearLayout selBox = new LinearLayout(ctx); selBox.setOrientation(LinearLayout.VERTICAL);
        selBox.setBackgroundResource(R.drawable.bg_card_cyan); selBox.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sblp.setMargins(0, 0, 0, dp(ctx, 8)); selBox.setLayoutParams(sblp);

        TextView tSelH = new TextView(ctx);
        tSelH.setText("☑️ মাল্টি-সিলেক্ট কপি (যা যা কপি করবে টিক দাও):");
        tSelH.setTextColor(Color.WHITE); tSelH.setTextSize(11.5f); tSelH.setTypeface(null, Typeface.BOLD);
        selBox.addView(tSelH);

        LinearLayout chkRow1 = new LinearLayout(ctx); chkRow1.setOrientation(LinearLayout.HORIZONTAL);
        final CheckBox cbU = mkChk(ctx, "User", true);
        final CheckBox cbP = mkChk(ctx, "Pass", true);
        final CheckBox cbT = mkChk(ctx, "auth_token", true);
        chkRow1.addView(cbU); chkRow1.addView(cbP); chkRow1.addView(cbT);

        LinearLayout chkRow2 = new LinearLayout(ctx); chkRow2.setOrientation(LinearLayout.HORIZONTAL);
        final CheckBox cbCt = mkChk(ctx, "ct0", false);
        final CheckBox cbFull = mkChk(ctx, "Full Cookies", false);
        final CheckBox cbJson = mkChk(ctx, "JSON", false);
        chkRow2.addView(cbCt); chkRow2.addView(cbFull); chkRow2.addView(cbJson);

        selBox.addView(chkRow1); selBox.addView(chkRow2);

        final EditText eSmart = mkInput(ctx, "⚡ কুইক পেস্ট (user:pass:token / Full Cookie Header / JSON)", "");
        final EditText eU = mkInput(ctx, "👤 Username", curUser);
        final EditText eP = mkInput(ctx, "🔑 Password", curPass);
        final EditText eEm = mkInput(ctx, "📧 Email", curEmail);
        final EditText eT = mkInput(ctx, "🎟 auth_token", curTok);
        final EditText eCt0 = mkInput(ctx, "🛡️ ct0 (CSRF Token)", cookieMap.containsKey("ct0") ? cookieMap.get("ct0") : "");
        final EditText eRawCookies = mkInput(ctx, "🍪 Full Cookie Header (name=val; name2=val2;)", hdr);
        eRawCookies.setMinLines(3);
        final EditText eNt = mkInput(ctx, "📝 নোট / 2FA ব্যাকআপ", curNote);

        Button bCopySel = new Button(ctx);
        bCopySel.setText("📋 সিলেক্ট করা ডাটা কপি করো (Multi-Select Copy)");
        bCopySel.setTextColor(Color.parseColor("#060B16")); bCopySel.setAllCaps(false); bCopySel.setTextSize(11.5f); bCopySel.setTypeface(null, Typeface.BOLD);
        bCopySel.setBackgroundResource(R.drawable.bg_btn_primary);
        bCopySel.setOnClickListener(v -> {
            String u = eU.getText().toString().trim(), pw = eP.getText().toString().trim();
            String tk = eT.getText().toString().trim(), c0 = eCt0.getText().toString().trim();
            String fc = eRawCookies.getText().toString().trim();
            if (cbJson.isChecked()) {
                try {
                    JSONObject j = new JSONObject().put("user", u).put("pass", pw).put("auth_token", tk).put("ct0", c0).put("cookies", fc);
                    copyClip(ctx, "Selected JSON", j.toString(2));
                } catch (Exception ignored) {}
                return;
            }
            if (cbU.isChecked() && cbP.isChecked() && cbT.isChecked() && !cbFull.isChecked() && !cbCt.isChecked()) {
                copyClip(ctx, "user:pass:authtoken", u + ":" + pw + ":" + tk);
                return;
            }
            StringBuilder sb = new StringBuilder();
            if (cbU.isChecked() && !u.isEmpty()) sb.append("user: ").append(u).append("\n");
            if (cbP.isChecked() && !pw.isEmpty()) sb.append("pass: ").append(pw).append("\n");
            if (cbT.isChecked() && !tk.isEmpty()) sb.append("auth_token=").append(tk).append(";\n");
            if (cbCt.isChecked() && !c0.isEmpty()) sb.append("ct0=").append(c0).append(";\n");
            if (cbFull.isChecked() && !fc.isEmpty()) sb.append(fc).append("\n");
            copyClip(ctx, "Selected Items", sb.toString().trim());
        });
        selBox.addView(bCopySel);
        lay.addView(selBox);

        // Quick 1-Tap Copy + Instant Live Status Check Row
        LinearLayout qRow = new LinearLayout(ctx); qRow.setOrientation(LinearLayout.HORIZONTAL); qRow.setPadding(0, 0, 0, dp(ctx, 8));
        qRow.addView(miniBtn(ctx, "📋 User", v -> copyClip(ctx, "Username", eU.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "📋 Pass", v -> copyClip(ctx, "Password", eP.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "📋 Token", v -> copyClip(ctx, "auth_token", eT.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "⚡ Check Live", v -> {
            final String uCheck = eU.getText().toString().trim();
            final String tCheck = eT.getText().toString().trim();
            HapticEngine.play(ctx, HapticEngine.PATTERN_TAP);
            Toast.makeText(ctx, "🔍 লাইভ স্ট্যাটাস চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                AccountCheckerEngine.Result res = AccountCheckerEngine.checkSingleTokenSafe(tCheck, uCheck);
                try {
                    JSONObject upd = new JSONObject().put("x_status", res.status);
                    if (!res.username.isEmpty()) {
                        upd.put("x_user", res.username);
                        profile.put("x_user", res.username);
                    }
                    profile.put("x_status", res.status);
                    ProfileDatabase.updateProfileFields(ctx, pid, upd);
                } catch (Exception ignored) {}
                new Handler(Looper.getMainLooper()).post(() -> {
                    if ("LIVE".equals(res.status)) {
                        HapticEngine.play(ctx, HapticEngine.PATTERN_EDIT_SAVE);
                        Toast.makeText(ctx, "✅ LIVE! @" + res.username + " একদম ফ্রেশ!", Toast.LENGTH_LONG).show();
                    } else if ("SUSPENDED".equals(res.status)) {
                        HapticEngine.play(ctx, HapticEngine.PATTERN_SUSPENDED);
                        Toast.makeText(ctx, "🚫 SUSPENDED / DEAD!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(ctx, "⚠️ চেক সম্পন্ন: " + res.status, Toast.LENGTH_SHORT).show();
                    }
                    if (onSavedAndReload != null) onSavedAndReload.run();
                });
            }).start();
        }));
        lay.addView(qRow);

        lay.addView(eSmart); lay.addView(eU); lay.addView(eP); lay.addView(eEm); lay.addView(eT); lay.addView(eCt0); lay.addView(eRawCookies); lay.addView(eNt);

        TextView tKeys = new TextView(ctx);
        tKeys.setText("🔍 সংরক্ষিত কুকি কী (" + cookieMap.size() + "টি): " + (cookieMap.isEmpty() ? "খালি" : String.join(", ", cookieMap.keySet())));
        tKeys.setTextColor(Color.parseColor("#94A3B8")); tKeys.setTextSize(10.5f); tKeys.setPadding(0, 0, 0, dp(ctx, 8));
        lay.addView(tKeys);

        LinearLayout actRow = new LinearLayout(ctx); actRow.setOrientation(LinearLayout.HORIZONTAL);
        Button bSave = new Button(ctx);
        bSave.setText(inBrowserLive ? "💾 সেভ ও X রিলোড! 🚀" : "💾 সেভ করো ✓");
        bSave.setTextColor(Color.parseColor("#060B16")); bSave.setAllCaps(false); bSave.setTextSize(12f); bSave.setTypeface(null, Typeface.BOLD);
        bSave.setBackgroundResource(R.drawable.bg_btn_primary);
        bSave.setLayoutParams(new LinearLayout.LayoutParams(0, dp(ctx, 40), 1f));
        bSave.setOnClickListener(v -> {
            try {
                String sm = eSmart.getText().toString().trim();
                if (!sm.isEmpty()) {
                    CredentialParser.applyToProfile(profile, CredentialParser.parseLine(sm));
                } else {
                    profile.put("x_user", eU.getText().toString().trim().replace("@", ""));
                    profile.put("x_pass", eP.getText().toString().trim());
                    profile.put("x_email", eEm.getText().toString().trim());
                    String tk = eT.getText().toString().trim();
                    String c0 = eCt0.getText().toString().trim();
                    String rawC = eRawCookies.getText().toString().trim();
                    if (!tk.isEmpty()) {
                        profile.put("auth_token", tk);
                        if (!rawC.contains("auth_token=")) {
                            rawC = "auth_token=" + tk + ";" + (c0.isEmpty() ? "" : (" ct0=" + c0 + ";")) + (rawC.isEmpty() ? "" : (" " + rawC));
                        }
                    }
                    profile.put("cookies_header", rawC.trim());
                }
                profile.put("note", eNt.getText().toString().trim());
                // Reset old SUSPENDED lock when user saves updated credentials/cookies!
                if ("SUSPENDED".equals(profile.optString("x_status"))) {
                    profile.put("x_status", "NEW");
                }
                CookieVault.clearVault(ctx, pid);
                ProfileDatabase.updateProfileFields(ctx, pid, profile);
                HapticEngine.play(ctx, HapticEngine.PATTERN_EDIT_SAVE);
                dlg.dismiss();
                if (onSavedAndReload != null) onSavedAndReload.run();
            } catch (Exception ignored) {}
        });

        Button bX = new Button(ctx); bX.setText("✕"); bX.setTextColor(Color.WHITE); bX.setBackgroundResource(R.drawable.bg_btn_danger);
        LinearLayout.LayoutParams xlp = new LinearLayout.LayoutParams(dp(ctx, 44), dp(ctx, 40)); xlp.setMargins(dp(ctx, 6), 0, 0, 0); bX.setLayoutParams(xlp);
        bX.setOnClickListener(v -> dlg.dismiss());

        actRow.addView(bSave); actRow.addView(bX);
        lay.addView(actRow);

        sv.addView(lay);
        dlg.show();
    }

    private static CheckBox mkChk(Context c, String txt, boolean checked) {
        CheckBox cb = new CheckBox(c); cb.setText(txt); cb.setChecked(checked);
        cb.setTextColor(Color.WHITE); cb.setTextSize(11f);
        cb.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return cb;
    }

    private static EditText mkInput(Context c, String hint, String val) {
        EditText e = new EditText(c); e.setHint(hint); e.setText(val);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.parseColor("#94A3B8"));
        e.setTextSize(11.8f); e.setBackgroundResource(R.drawable.bg_input_dark); e.setPadding(dp(c, 10), dp(c, 8), dp(c, 10), dp(c, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(c, 7)); e.setLayoutParams(lp); return e;
    }

    private static Button miniBtn(Context c, String txt, View.OnClickListener click) {
        Button b = new Button(c); b.setText(txt); b.setTextColor(Color.parseColor("#060B16")); b.setTextSize(10f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundResource(R.drawable.bg_btn_gold); b.setPadding(dp(c, 4), dp(c, 4), dp(c, 4), dp(c, 4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(c, 32), 1f); lp.setMargins(dp(c, 2), 0, dp(c, 2), 0); b.setLayoutParams(lp);
        b.setOnClickListener(click); return b;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEEDITORDIALOG_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ProfileAdapter.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEADAPTER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ProfileAdapter.java"
package com.rafi.browser40;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.VH> {

    public interface Listener {
        void onLaunch(JSONObject profile);
        void onStop(JSONObject profile);
        void onVault(JSONObject profile);
        void onMore(JSONObject profile);
        void onToggleSelect(String pid, boolean checked);
        void onLongPress(String pid);
    }

    private static final int[] JEWEL_BGS = {
        R.drawable.bg_card_cyan, R.drawable.bg_card_emerald, R.drawable.bg_card_purple,
        R.drawable.bg_card_blue, R.drawable.bg_card_gold, R.drawable.bg_card_pink
    };

    private final Context ctx;
    private final Listener listener;
    private final List<JSONObject> items = new ArrayList<>();
    private Set<String> selectedIds;
    private boolean selectMode = false;
    private String highlightPid = "";
    private String highlightAction = "MINIMIZED";

    public ProfileAdapter(Context ctx, Listener listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void setHighlightPid(String pid, String action) {
        this.highlightPid = pid == null ? "" : pid;
        this.highlightAction = action == null ? "MINIMIZED" : action;
    }

    public int indexOfPid(String pid) {
        if (pid == null || pid.isEmpty()) return -1;
        for (int i = 0; i < items.size(); i++) {
            if (pid.equals(items.get(i).optString("id"))) return i;
        }
        return -1;
    }

    public void submitData(List<JSONObject> list, boolean selectMode, Set<String> selectedIds) {
        this.items.clear();
        this.items.addAll(list);
        this.selectMode = selectMode;
        this.selectedIds = selectedIds;
        notifyDataSetChanged();
    }

    private void bounce(View v) {
        HapticEngine.play(ctx, v, HapticEngine.PATTERN_TAP);
        if (!ConfigStore.isBounceAnim(ctx) || v == null) return;
        v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(55).withLayer().withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).withLayer().start()
        ).start();
    }

    private void pulseReturnedCard(final View v) {
        if (v == null) return;
        v.animate().scaleX(1.05f).scaleY(1.05f).translationY(-10f).translationX(12f).setDuration(140).withLayer().withEndAction(() ->
            v.animate().scaleX(0.98f).scaleY(0.98f).translationY(0f).translationX(-12f).setDuration(120).withLayer().withEndAction(() ->
                v.animate().scaleX(1.04f).scaleY(1.04f).translationY(-6f).translationX(8f).setDuration(120).withLayer().withEndAction(() ->
                    v.animate().scaleX(1f).scaleY(1f).translationY(0f).translationX(0f).setDuration(130).withLayer().start()
                ).start()
            ).start()
        ).start();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_profile_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final JSONObject p = items.get(position);
        final String pid = p.optString("id", "");
        final String name = p.optString("name", "X-PRO");
        final String user = p.optString("x_user", "");
        final String st = p.optString("x_status", "NEW");
        final String dev = p.optString("device_name", "Real Android");
        final String chr = p.optString("chrome", "138");
        final String tok = p.optString("auth_token", "");
        final String created = p.optString("created_at", "--");
        final String lastOp = p.optString("last_opened", "");
        final boolean isRunning = SlotManager.isRunning(ctx, pid);
        final boolean isBanned = "SUSPENDED".equals(st) || "DEAD".equals(st);
        final boolean isHighlighted = !highlightPid.isEmpty() && highlightPid.equals(pid);

        ThemeMorphEngine.ThemeSpec th = ThemeMorphEngine.getActiveTheme(ctx);
        Typeface tf = ThemeMorphEngine.getFontTypeface(ConfigStore.getFontIndex(ctx));
        float density = ctx.getResources().getDisplayMetrics().density;

        if (isHighlighted) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_highlight);
            h.tvName.setTextColor(Color.parseColor("#00E5FF"));
            String tag = "STOPPED".equals(highlightAction) ? "⏹ STOPPED HERE" : "📍 RETURNED HERE";
            h.tvStatus.setText(tag + " • " + ("LIVE".equals(st) ? "LIVE" : st) + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#00FF9D"));
            h.tvMeta.setTextColor(Color.WHITE);
            h.tvToken.setTextColor(Color.parseColor("#FDE68A"));
            h.tvTimestamps.setTextColor(Color.parseColor("#CBD5E1"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_cyan);
            pulseReturnedCard(h.cardRoot);
            highlightPid = "";
        } else if (isBanned) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_banned);
            h.tvName.setTextColor(Color.parseColor("#FFE4E6"));
            h.tvStatus.setText("✕ BANNED / SUSPENDED" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#FECACA"));
            h.tvMeta.setTextColor(Color.parseColor("#FCA5A5"));
            h.tvToken.setTextColor(Color.parseColor("#FFE4E6"));
            h.tvTimestamps.setTextColor(Color.parseColor("#FCA5A5"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_danger);
        } else if (isRunning) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_running);
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText("● RUNNING" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#00FF9D"));
            h.tvMeta.setTextColor(Color.parseColor("#CBD5E1"));
            h.tvToken.setTextColor(Color.parseColor("#FDE68A"));
            h.tvTimestamps.setTextColor(Color.parseColor("#94A3B8"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_primary);
        } else if (th.isLight) {
            h.cardRoot.setBackground(ThemeMorphEngine.make3DCard(th.cardTop, th.cardBot, th.accent1, 16, density));
            h.tvName.setTextColor(th.txtPrimary);
            h.tvStatus.setText(("LIVE".equals(st) ? "● LIVE" : "● READY") + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor("LIVE".equals(st) ? Color.parseColor("#059669") : th.accent1);
            h.tvMeta.setTextColor(th.txtSecondary);
            h.tvToken.setTextColor(Color.parseColor("#B45309"));
            h.tvTimestamps.setTextColor(th.txtSecondary);
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_cyan);
        } else {
            h.cardRoot.setBackgroundResource(JEWEL_BGS[position % JEWEL_BGS.length]);
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText(("LIVE".equals(st) ? "● LIVE" : "● READY") + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor("LIVE".equals(st) ? Color.parseColor("#34D399") : Color.parseColor("#00E5FF"));
            h.tvMeta.setTextColor(Color.parseColor("#CBD5E1"));
            h.tvToken.setTextColor(Color.parseColor("#F59E0B"));
            h.tvTimestamps.setTextColor(Color.parseColor("#94A3B8"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_surface);
        }

        h.tvName.setTypeface(tf, Typeface.BOLD);
        h.btnCardVault.setTypeface(tf, Typeface.BOLD);

        h.tvName.setText((p.optBoolean("pinned", false) ? "📌 " : "") + "#" + p.optInt("serial", position + 1) + " • " + name);
        h.tvMeta.setText(dev + " • Chrome " + chr + " • " + p.optString("folder", "X Main"));
        String shortTok = tok.isEmpty() ? "🔑 No Token" : ("🔑 " + (tok.length() > 14 ? tok.substring(0, 14) + "..." : tok));
        h.tvToken.setText(shortTok);
        h.tvTimestamps.setText("🕒 তৈরি: " + created + (lastOp.isEmpty() ? "" : (" • রান: " + lastOp)));

        h.cbSelect.setOnCheckedChangeListener(null);
        if (selectMode) {
            h.cbSelect.setVisibility(View.VISIBLE);
            h.ivStatus.setVisibility(View.GONE);
            h.cbSelect.setChecked(selectedIds != null && selectedIds.contains(pid));
            h.cbSelect.setOnCheckedChangeListener((b, ch) -> listener.onToggleSelect(pid, ch));
        } else {
            h.cbSelect.setVisibility(View.GONE);
            h.ivStatus.setVisibility(View.VISIBLE);
        }

        if (isRunning) {
            h.btnResume.setVisibility(View.VISIBLE);
            h.btnResume.setOnClickListener(v -> { bounce(v); listener.onLaunch(p); });
            h.btnLaunch.setBackgroundResource(R.drawable.bg_btn_danger);
            h.btnLaunch.setImageResource(R.drawable.ic_stop);
            h.btnLaunch.setOnClickListener(v -> { bounce(v); listener.onStop(p); });
        } else {
            h.btnResume.setVisibility(View.GONE);
            h.btnLaunch.setBackgroundResource(isBanned ? R.drawable.bg_btn_danger : R.drawable.bg_btn_primary);
            h.btnLaunch.setImageResource(R.drawable.ic_play);
            h.btnLaunch.setOnClickListener(v -> { bounce(v); listener.onLaunch(p); });
        }

        h.btnCardVault.setOnClickListener(v -> { bounce(v); listener.onVault(p); });
        h.btnMore.setOnClickListener(v -> { bounce(v); listener.onMore(p); });
        h.cardRoot.setOnLongClickListener(v -> { HapticEngine.play(ctx, v, HapticEngine.PATTERN_EDIT_SAVE); listener.onLongPress(pid); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        LinearLayout cardRoot;
        CheckBox cbSelect;
        ImageView ivStatus;
        TextView tvName, tvStatus, tvMeta, tvToken, tvTimestamps;
        ImageButton btnResume, btnLaunch, btnMore;
        Button btnCardVault;

        VH(@NonNull View v) {
            super(v);
            cardRoot = v.findViewById(R.id.cardRoot);
            cbSelect = v.findViewById(R.id.cbSelect);
            ivStatus = v.findViewById(R.id.ivStatusIcon);
            tvName = v.findViewById(R.id.tvProfileName);
            tvStatus = v.findViewById(R.id.tvProfileStatus);
            tvMeta = v.findViewById(R.id.tvProfileMeta);
            tvToken = v.findViewById(R.id.tvTokenPreview);
            tvTimestamps = v.findViewById(R.id.tvTimestamps);
            btnResume = v.findViewById(R.id.btnResume);
            btnLaunch = v.findViewById(R.id.btnLaunch);
            btnMore = v.findViewById(R.id.btnMore);
            btnCardVault = v.findViewById(R.id.btnCardVault);
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEADAPTER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserActivity.java..."
#!/data/data/com.termux/files/usr/bin/bash
set -e

ROOT="$HOME/Anti-Browser-v3.0"
REPO_SLUG="rafi4152/Anti-Browser-v3.0"

echo "🧹 Cleaning old repository files in $ROOT..."
mkdir -p "$ROOT"
rm -rf "$ROOT/app" "$ROOT/.github/workflows" "$ROOT/build.gradle" "$ROOT/settings.gradle" "$ROOT/gradle.properties" "$ROOT/README.md" "$ROOT/"*.sh

echo "🔧 [v2 Patch] Writing settings.gradle..."
cat << 'B40V2_EOF_SETTINGS_GRADLE' > "$ROOT/settings.gradle"
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Browser-4.0"
include ':app'
B40V2_EOF_SETTINGS_GRADLE

echo "🔧 [v2 Patch] Writing build.gradle..."
cat << 'B40V2_EOF_BUILD_GRADLE' > "$ROOT/build.gradle"
plugins {
    id 'com.android.application' version '8.6.1' apply false
}
B40V2_EOF_BUILD_GRADLE

echo "🔧 [v2 Patch] Writing gradle.properties..."
cat << 'B40V2_EOF_GRADLE_PROPERTIES' > "$ROOT/gradle.properties"
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
android.nonTransitiveRClass=true
B40V2_EOF_GRADLE_PROPERTIES

mkdir -p "$ROOT/app"
echo "🔧 [v2 Patch] Writing app/build.gradle..."
cat << 'B40V2_EOF_APP_BUILD_GRADLE' > "$ROOT/app/build.gradle"
plugins { id 'com.android.application' }

android {
    namespace 'com.rafi.browser40'
    compileSdk 35

    defaultConfig {
        applicationId "com.rafi.browser40"
        minSdk 24
        targetSdk 34
        versionCode 430
        versionName "4.0-Pro-v2"
    }

    buildTypes {
        debug { minifyEnabled false }
        release { minifyEnabled false }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.7.0'
    implementation 'com.google.android.material:material:1.12.0'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
    implementation 'androidx.webkit:webkit:1.12.1'
    implementation 'androidx.browser:browser:1.8.0'
}
B40V2_EOF_APP_BUILD_GRADLE

mkdir -p "$ROOT/.github/workflows"
echo "🔧 [v2 Patch] Writing .github/workflows/build-v40.yml..."
cat << 'B40V2_EOF__GITHUB_WORKFLOWS_BUILD_V40_YML' > "$ROOT/.github/workflows/build-v40.yml"
name: Build Browser 4.0 Pro v2 APK

on:
  push:
    branches: [ main, master ]
  workflow_dispatch:

permissions:
  contents: write

jobs:
  build:
    runs-on: ubuntu-latest
    timeout-minutes: 10
    steps:
      - name: Checkout Repository
        uses: actions/checkout@v4

      - name: Setup JDK 17
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'

      - name: Setup Gradle 8.9
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.9'

      - name: Build Browser 4.0 Pro v2 APK
        run: gradle assembleDebug --no-daemon --stacktrace

      - name: Prepare Output APK
        run: |
          cp app/build/outputs/apk/debug/app-debug.apk Browser_4.0.apk
          ls -lh Browser_4.0.apk

      - name: Publish Browser 4.0 Pro v2 to GitHub Releases
        env:
          GH_TOKEN: ${{ secrets.GITHUB_TOKEN }}
        run: |
          gh release create "v4.0-pro-v2-b${{ github.run_number }}" Browser_4.0.apk \
            --title "Browser 4.0 Pro v2 — Chameleon 3D & Storm Edition (Build #${{ github.run_number }})" \
            --notes "Browser 4.0 Pro v2 • 30-Min Auto-Morphing 10 3D/Hacker Themes + 6 Fonts • Storm-Speed Draggable/Minimizable Automation • Scoped Video/Media Sniffer (New Tab Play + Clean DL) • X Bottom Bar Restored • SingleTask MainActivity (Zero Duplicate Profile Tasks) • Exact Scroll Memory + Bounce Return + Top-Right Red Stop Button • Protected Bookmarklets Inside Profile • Bulk Import + Export • Live Banned-Reset Checker • Chrome/GoLogin Deduplicated History • Optional DJ Edge Glow & Firebase Cloud Backup • Multi-Pattern Haptic Vibration" \
            --latest
B40V2_EOF__GITHUB_WORKFLOWS_BUILD_V40_YML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_browser40_logo.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BROWSER40_LOGO_XML' > "$ROOT/app/src/main/res/drawable/ic_browser40_logo.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#060A14" android:pathData="M0,0h108v108h-108z" />
    <path android:fillColor="#0F172A" android:strokeColor="#00E5FF" android:strokeWidth="3.8"
        android:pathData="M54,9 L91,25 L91,56 C91,78 75,94 54,101 C33,94 17,78 17,56 L17,25 Z" />
    <path android:fillColor="#0C2434" android:strokeColor="#10B981" android:strokeWidth="2.0"
        android:pathData="M54,16 L84,29 L84,55 C84,73 71,86 54,92 C37,86 24,73 24,55 L24,29 Z" />
    <path android:fillColor="#00E5FF"
        android:pathData="M35,35 L44,35 L55,50 L66,35 L73,35 L59,54 L74,74 L65,74 L53,58 L41,74 L34,74 L49,54 Z" />
    <path android:fillColor="#10B981" android:pathData="M41,35 L45,35 L67,74 L63,74 Z" />
    <path android:fillColor="#F59E0B" android:pathData="M54,23 m-2.8,0 a2.8,2.8 0 1,0 5.6,0 a2.8,2.8 0 1,0 -5.6,0" />
    <path android:fillColor="#00E5FF" android:pathData="M54,84 m-2.8,0 a2.8,2.8 0 1,0 5.6,0 a2.8,2.8 0 1,0 -5.6,0" />
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BROWSER40_LOGO_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_trash.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TRASH_XML' > "$ROOT/app/src/main/res/drawable/ic_trash.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TRASH_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_bulk.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BULK_XML' > "$ROOT/app/src/main/res/drawable/ic_bulk.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M18,7l-1.41,-1.41 -6.34,6.34 1.41,1.41L18,7zM22.24,5.59L11.66,16.17 7.48,12l-1.41,1.41L11.66,19l12,-12 -1.42,-1.41zM0.41,13.41L6,19l1.41,-1.41L1.83,12 0.41,13.41z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BULK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_add.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_ADD_XML' > "$ROOT/app/src/main/res/drawable/ic_add.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_ADD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_play.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_PLAY_XML' > "$ROOT/app/src/main/res/drawable/ic_play.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M8,5v14l11,-7z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_PLAY_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_stop.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_STOP_XML' > "$ROOT/app/src/main/res/drawable/ic_stop.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M6,6h12v12H6z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_STOP_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_shield.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SHIELD_XML' > "$ROOT/app/src/main/res/drawable/ic_shield.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M12,1L3,5v6c0,5.55 3.84,10.74 9,12 5.16,-1.26 9,-6.45 9,-12V5l-9,-4z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SHIELD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_split.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SPLIT_XML' > "$ROOT/app/src/main/res/drawable/ic_split.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M3,3h18v8H3V3zM3,13h18v8H3v-8z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_SPLIT_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_back.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BACK_XML' > "$ROOT/app/src/main/res/drawable/ic_back.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.41,-1.41L7.83,13H20v-2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BACK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_home.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HOME_XML' > "$ROOT/app/src/main/res/drawable/ic_home.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HOME_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_more.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_MORE_XML' > "$ROOT/app/src/main/res/drawable/ic_more.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M12,8c1.1,0 2,-0.9 2,-2s-0.9,-2 -2,-2 -2,0.9 -2,2 0.9,2 2,2zm0,2c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2zm0,6c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,-2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_MORE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_tune.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TUNE_XML' > "$ROOT/app/src/main/res/drawable/ic_tune.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M3,17v2h6v-2H3zM3,5v2h10V5H3zm10,16v-2h8v-2h-8v-2h-2v6h2zM7,9v2H3v2h4v2h2V9H7zm14,4v-2H11v2h10zm-6,-4h2V7h4V5h-4V3h-2v6z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_TUNE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_bolt.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BOLT_XML' > "$ROOT/app/src/main/res/drawable/ic_bolt.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M7,2v11h3v9l7,-12h-4l4,-8z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_BOLT_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_folder.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_FOLDER_XML' > "$ROOT/app/src/main/res/drawable/ic_folder.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M10,4H4c-1.1,0 -1.99,0.9 -1.99,2L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V8c0,-1.1 -0.9,-2 -2,-2h-8l-2,-2z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_FOLDER_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_grid.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_GRID_XML' > "$ROOT/app/src/main/res/drawable/ic_grid.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M4,8h4V4H4v4zm6,12h4v-4h-4v4zm-6,0h4v-4H4v4zm0,-6h4v-4H4v4zm6,0h4v-4h-4v4zm6,-10v4h4V4h-4zm-6,4h4V4h-4v4zm6,6h4v-4h-4v4zm0,6h4v-4h-4v4z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_GRID_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/ic_history.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HISTORY_XML' > "$ROOT/app/src/main/res/drawable/ic_history.xml"
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#FFFFFF" android:pathData="M13,3c-4.97,0 -9,4.03 -9,9H1l3.89,3.89 0.07,0.14L9,12H6c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9zm-1,5v5l4.28,2.54 0.72,-1.21 -3.5,-2.08V8H12z"/>
</vector>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_IC_HISTORY_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_cyan.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_CYAN_XML' > "$ROOT/app/src/main/res/drawable/bg_card_cyan.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#0E3554" android:endColor="#081A2E" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#00E5FF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_CYAN_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_emerald.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_EMERALD_XML' > "$ROOT/app/src/main/res/drawable/bg_card_emerald.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#0C3D31" android:endColor="#071E19" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#10B981" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_EMERALD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_gold.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_GOLD_XML' > "$ROOT/app/src/main/res/drawable/bg_card_gold.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#422E0B" android:endColor="#1F1607" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#F59E0B" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_GOLD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_purple.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PURPLE_XML' > "$ROOT/app/src/main/res/drawable/bg_card_purple.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#2E1954" android:endColor="#160C2B" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#A855F7" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PURPLE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_pink.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PINK_XML' > "$ROOT/app/src/main/res/drawable/bg_card_pink.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#471435" android:endColor="#220A1A" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#EC4899" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_PINK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_blue.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BLUE_XML' > "$ROOT/app/src/main/res/drawable/bg_card_blue.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#142B59" android:endColor="#0A1630" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#3B82F6" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BLUE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_highlight.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_HIGHLIGHT_XML' > "$ROOT/app/src/main/res/drawable/bg_card_highlight.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#4C1D95" android:endColor="#0E4F6E" />
            <corners android:radius="16dp" />
            <stroke android:width="2.2dp" android:color="#00E5FF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_HIGHLIGHT_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_obsidian.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_OBSIDIAN_XML' > "$ROOT/app/src/main/res/drawable/bg_card_obsidian.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#152138" android:endColor="#0C1322" />
            <corners android:radius="16dp" />
            <stroke android:width="1.4dp" android:color="#2C4369" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_OBSIDIAN_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_running.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_RUNNING_XML' > "$ROOT/app/src/main/res/drawable/bg_card_running.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#0D382B" android:endColor="#081C17" />
            <corners android:radius="16dp" />
            <stroke android:width="2dp" android:color="#00FF9D" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_RUNNING_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_card_banned.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BANNED_XML' > "$ROOT/app/src/main/res/drawable/bg_card_banned.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#44FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="315" android:startColor="#991B1B" android:endColor="#450A0A" />
            <corners android:radius="16dp" />
            <stroke android:width="2dp" android:color="#FF1744" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_CARD_BANNED_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_input_dark.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_INPUT_DARK_XML' > "$ROOT/app/src/main/res/drawable/bg_input_dark.xml"
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
    <solid android:color="#0F182B" />
    <corners android:radius="12dp" />
    <stroke android:width="1.2dp" android:color="#2A4066" />
</shape>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_INPUT_DARK_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_primary.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PRIMARY_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_primary.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#10B981" android:endColor="#059669" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#6EE7B7" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PRIMARY_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_cyan.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_CYAN_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_cyan.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#00E5FF" android:endColor="#0284C7" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#BAE6FD" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_CYAN_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_gold.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_GOLD_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_gold.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#F59E0B" android:endColor="#B45309" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#FDE68A" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_GOLD_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_purple.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PURPLE_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_purple.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#A855F7" android:endColor="#6D28D9" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#DDD6FE" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_PURPLE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_danger.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_DANGER_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_danger.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#F43F5E" android:endColor="#BE123C" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#FDA4AF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_DANGER_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_btn_surface.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_SURFACE_XML' > "$ROOT/app/src/main/res/drawable/bg_btn_surface.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#55FFFFFF">
    <item>
        <shape android:shape="rectangle">
            <gradient android:angle="270" android:startColor="#1C2942" android:endColor="#111A2E" />
            <corners android:radius="11dp" />
            <stroke android:width="1dp" android:color="#334D75" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_BTN_SURFACE_XML

mkdir -p "$ROOT/app/src/main/res/drawable"
echo "🔧 [v2 Patch] Writing app/src/main/res/drawable/bg_floating_orb.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_FLOATING_ORB_XML' > "$ROOT/app/src/main/res/drawable/bg_floating_orb.xml"
<?xml version="1.0" encoding="utf-8"?>
<ripple xmlns:android="http://schemas.android.com/apk/res/android" android:color="#66FFFFFF">
    <item>
        <shape android:shape="oval">
            <gradient android:angle="315" android:startColor="#00E5FF" android:endColor="#8B5CF6" />
            <stroke android:width="2dp" android:color="#FFFFFF" />
        </shape>
    </item>
</ripple>
B40V2_EOF_APP_SRC_MAIN_RES_DRAWABLE_BG_FLOATING_ORB_XML

mkdir -p "$ROOT/app/src/main/res/values"
echo "🔧 [v2 Patch] Writing app/src/main/res/values/colors.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_VALUES_COLORS_XML' > "$ROOT/app/src/main/res/values/colors.xml"
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="bg_main">#060A14</color>
    <color name="bg_bar">#0B1222</color>
    <color name="bg_card">#111B30</color>
    <color name="accent_cyan">#00E5FF</color>
    <color name="accent_green">#10B981</color>
    <color name="accent_gold">#F59E0B</color>
    <color name="accent_purple">#A855F7</color>
    <color name="accent_red">#EF4444</color>
    <color name="txt_primary">#F8FAFC</color>
    <color name="txt_secondary">#94A3B8</color>
</resources>
B40V2_EOF_APP_SRC_MAIN_RES_VALUES_COLORS_XML

mkdir -p "$ROOT/app/src/main/res/values"
echo "🔧 [v2 Patch] Writing app/src/main/res/values/styles.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_VALUES_STYLES_XML' > "$ROOT/app/src/main/res/values/styles.xml"
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Browser40Theme" parent="Theme.AppCompat.NoActionBar">
        <item name="colorPrimary">#00E5FF</item>
        <item name="colorPrimaryDark">#0B1222</item>
        <item name="colorAccent">#10B981</item>
        <item name="android:windowBackground">@color/bg_main</item>
        <item name="android:statusBarColor">@color/bg_bar</item>
        <item name="android:navigationBarColor">@color/bg_bar</item>
    </style>
</resources>
B40V2_EOF_APP_SRC_MAIN_RES_VALUES_STYLES_XML

mkdir -p "$ROOT/app/src/main/res/layout"
echo "🔧 [v2 Patch] Writing app/src/main/res/layout/activity_main.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_MAIN_XML' > "$ROOT/app/src/main/res/layout/activity_main.xml"
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/rootMainFrame"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_main"
    android:fitsSystemWindows="true">

    <LinearLayout
        android:id="@+id/rootMain"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <!-- Top App Bar -->
        <LinearLayout
            android:id="@+id/topBarMain"
            android:layout_width="match_parent"
            android:layout_height="60dp"
            android:background="@color/bg_bar"
            android:elevation="6dp"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="12dp">

            <ImageView
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:contentDescription="Logo"
                android:src="@drawable/ic_browser40_logo" />

            <LinearLayout
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="8dp"
                android:layout_weight="1"
                android:orientation="vertical">

                <TextView
                    android:id="@+id/tvAppTitle"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:fontFamily="sans-serif-condensed"
                    android:singleLine="true"
                    android:text="Browser 4.0 Pro v2"
                    android:textColor="@color/txt_primary"
                    android:textSize="16sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/tvEngineBadge"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:ellipsize="end"
                    android:singleLine="true"
                    android:text="X-Shield • 120Hz • 0/500 pts"
                    android:textColor="@color/accent_cyan"
                    android:textSize="10sp" />
            </LinearLayout>

            <ImageButton
                android:id="@+id/btnTopHistory"
                android:layout_width="36dp"
                android:layout_height="36dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_surface"
                android:contentDescription="History"
                android:padding="8dp"
                android:src="@drawable/ic_history" />

            <LinearLayout
                android:id="@+id/btnTopTrash"
                android:layout_width="wrap_content"
                android:layout_height="36dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_surface"
                android:gravity="center"
                android:orientation="horizontal"
                android:paddingHorizontal="9dp">

                <ImageView
                    android:layout_width="15dp"
                    android:layout_height="15dp"
                    android:contentDescription="Trash"
                    android:src="@drawable/ic_trash" />

                <TextView
                    android:id="@+id/tvTrashCount"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:text="0"
                    android:textColor="@color/txt_primary"
                    android:textSize="11.5sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/btnTopBulk"
                android:layout_width="wrap_content"
                android:layout_height="36dp"
                android:background="@drawable/bg_btn_cyan"
                android:gravity="center"
                android:orientation="horizontal"
                android:paddingHorizontal="10dp">

                <ImageView
                    android:layout_width="15dp"
                    android:layout_height="15dp"
                    android:contentDescription="Bulk"
                    android:src="@drawable/ic_bulk" />

                <TextView
                    android:id="@+id/tvBulkLabel"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginStart="4dp"
                    android:text="Bulk"
                    android:textColor="#060B16"
                    android:textSize="11.5sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>

        <!-- Bulk Action Bar -->
        <LinearLayout
            android:id="@+id/bulkActionBar"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:background="#152238"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:padding="7dp"
            android:visibility="gone">

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnSelectAll"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_surface"
                android:paddingHorizontal="8dp"
                android:text="সব সিলেক্ট"
                android:textAllCaps="false"
                android:textColor="@color/txt_primary"
                android:textSize="11sp" />

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnBulkImport"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_gold"
                android:paddingHorizontal="8dp"
                android:text="📥 Import"
                android:textAllCaps="false"
                android:textColor="#060B16"
                android:textSize="11sp"
                android:textStyle="bold" />

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnBulkLaunch10"
                android:layout_width="wrap_content"
                android:layout_height="34dp"
                android:layout_marginEnd="5dp"
                android:background="@drawable/bg_btn_primary"
                android:paddingHorizontal="8dp"
                android:text="▶ রান"
                android:textAllCaps="false"
                android:textColor="#060B16"
                android:textSize="11sp"
                android:textStyle="bold" />

            <androidx.appcompat.widget.AppCompatButton
                android:id="@+id/btnBulkHub"
                android:layout_width="0dp"
                android:layout_height="34dp"
                android:layout_weight="1"
                android:background="@drawable/bg_btn_cyan"
                android:text="⚡ বাল্ক (0)"
                android:textAllCaps="false"
                android:textColor="#060B16"
                android:textSize="11sp"
                android:textStyle="bold" />
        </LinearLayout>

        <!-- Main Tab Views -->
        <FrameLayout
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1">

            <!-- TAB 0: PROFILES -->
            <LinearLayout
                android:id="@+id/viewProfiles"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="vertical"
                android:paddingHorizontal="12dp"
                android:paddingTop="8dp">

                <!-- Stats Strip -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="7dp"
                    android:orientation="horizontal">

                    <LinearLayout
                        android:id="@+id/statTotal"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginEnd="3dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_cyan"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatTotal" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0" android:textColor="@color/accent_cyan" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="All" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/statRunning"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginHorizontal="2dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_emerald"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatRunning" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0/10" android:textColor="@color/accent_green" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Active" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/statLive"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginHorizontal="2dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_gold"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatLive" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0" android:textColor="@color/accent_gold" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Live" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>

                    <LinearLayout
                        android:id="@+id/statBanned"
                        android:layout_width="0dp"
                        android:layout_height="wrap_content"
                        android:layout_marginStart="3dp"
                        android:layout_weight="1"
                        android:background="@drawable/bg_card_pink"
                        android:gravity="center"
                        android:orientation="vertical"
                        android:paddingVertical="6dp">

                        <TextView android:id="@+id/tvStatBanned" android:layout_width="wrap_content" android:layout_height="wrap_content" android:fontFamily="monospace" android:text="0" android:textColor="#FB7185" android:textSize="13.5sp" android:textStyle="bold" />
                        <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Dead" android:textColor="@color/txt_primary" android:textSize="9.5sp" />
                    </LinearLayout>
                </LinearLayout>

                <!-- Search + Folder + Quick Batch Launch -->
                <LinearLayout
                    android:layout_width="match_parent"
                    android:layout_height="42dp"
                    android:layout_marginBottom="7dp"
                    android:gravity="center_vertical"
                    android:orientation="horizontal">

                    <EditText
                        android:id="@+id/etSearch"
                        android:layout_width="0dp"
                        android:layout_height="match_parent"
                        android:layout_weight="1"
                        android:background="@drawable/bg_input_dark"
                        android:hint="সার্চ (@user, নাম, টোকেন, নোট)..."
                        android:paddingHorizontal="12dp"
                        android:singleLine="true"
                        android:textColor="@color/txt_primary"
                        android:textColorHint="@color/txt_secondary"
                        android:textSize="12sp" />

                    <ImageButton
                        android:id="@+id/btnFolderManager"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:layout_marginStart="5dp"
                        android:background="@drawable/bg_btn_surface"
                        android:contentDescription="Bulk Folders"
                        android:padding="9dp"
                        android:src="@drawable/ic_folder" />

                    <ImageButton
                        android:id="@+id/btnQuickRun10"
                        android:layout_width="42dp"
                        android:layout_height="42dp"
                        android:layout_marginStart="5dp"
                        android:background="@drawable/bg_btn_primary"
                        android:contentDescription="Batch Launch"
                        android:padding="9dp"
                        android:src="@drawable/ic_bolt" />
                </LinearLayout>

                <!-- Folder Pills -->
                <HorizontalScrollView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:layout_marginBottom="7dp"
                    android:scrollbars="none">

                    <LinearLayout
                        android:id="@+id/folderStrip"
                        android:layout_width="wrap_content"
                        android:layout_height="wrap_content"
                        android:orientation="horizontal" />
                </HorizontalScrollView>

                <androidx.swiperefreshlayout.widget.SwipeRefreshLayout
                    android:id="@+id/swipeRefresh"
                    android:layout_width="match_parent"
                    android:layout_height="0dp"
                    android:layout_weight="1">

                    <androidx.recyclerview.widget.RecyclerView
                        android:id="@+id/rvProfiles"
                        android:layout_width="match_parent"
                        android:layout_height="match_parent"
                        android:clipToPadding="false"
                        android:paddingBottom="16dp" />
                </androidx.swiperefreshlayout.widget.SwipeRefreshLayout>
            </LinearLayout>

            <!-- TAB 1: MOTIVATION -->
            <ScrollView
                android:id="@+id/viewMotivation"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:padding="14dp"
                android:visibility="gone">

                <LinearLayout
                    android:id="@+id/motivationContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical" />
            </ScrollView>

            <!-- TAB 2: GLOBAL SETTINGS & CHAMELEON HUB -->
            <ScrollView
                android:id="@+id/viewControlHub"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:padding="14dp"
                android:visibility="gone">

                <LinearLayout
                    android:id="@+id/controlHubContainer"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:orientation="vertical" />
            </ScrollView>
        </FrameLayout>

        <!-- Bottom Navigation -->
        <LinearLayout
            android:id="@+id/bottomBarMain"
            android:layout_width="match_parent"
            android:layout_height="60dp"
            android:background="@color/bg_bar"
            android:elevation="10dp"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="10dp">

            <LinearLayout
                android:id="@+id/navProfiles"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_weight="1"
                android:background="@drawable/bg_btn_surface"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView android:layout_width="18dp" android:layout_height="18dp" android:contentDescription="Profiles" android:src="@drawable/ic_shield" />
                <TextView android:id="@+id/tvNavProfiles" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Profiles" android:textColor="@color/accent_cyan" android:textSize="10sp" android:textStyle="bold" />
            </LinearLayout>

            <LinearLayout
                android:id="@+id/navMotivation"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_marginStart="6dp"
                android:layout_weight="1"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView android:layout_width="18dp" android:layout_height="18dp" android:contentDescription="10K Fire" android:src="@drawable/ic_bolt" />
                <TextView android:id="@+id/tvNavMotivation" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="10K+ ফায়ার" android:textColor="@color/txt_secondary" android:textSize="10sp" android:textStyle="bold" />
            </LinearLayout>

            <ImageButton
                android:id="@+id/fabCreate"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:layout_marginHorizontal="10dp"
                android:background="@drawable/bg_floating_orb"
                android:contentDescription="Add"
                android:elevation="6dp"
                android:padding="11dp"
                android:src="@drawable/ic_add" />

            <LinearLayout
                android:id="@+id/navControlHub"
                android:layout_width="0dp"
                android:layout_height="44dp"
                android:layout_weight="1"
                android:gravity="center"
                android:orientation="vertical">

                <ImageView android:layout_width="18dp" android:layout_height="18dp" android:contentDescription="Settings" android:src="@drawable/ic_tune" />
                <TextView android:id="@+id/tvNavSettings" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Settings" android:textColor="@color/txt_secondary" android:textSize="10sp" android:textStyle="bold" />
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>

    <!-- Optional DJ / RGB Corner Edge Frame -->
    <View
        android:id="@+id/djCornerFrameMain"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clickable="false"
        android:focusable="false"
        android:visibility="gone" />
</FrameLayout>
B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_MAIN_XML

mkdir -p "$ROOT/app/src/main/res/layout"
echo "🔧 [v2 Patch] Writing app/src/main/res/layout/item_profile_card.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ITEM_PROFILE_CARD_XML' > "$ROOT/app/src/main/res/layout/item_profile_card.xml"
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/cardRoot"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="10dp"
    android:background="@drawable/bg_card_obsidian"
    android:elevation="5dp"
    android:orientation="vertical"
    android:padding="12dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <CheckBox
            android:id="@+id/cbSelect"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginEnd="6dp"
            android:visibility="gone" />

        <ImageView
            android:id="@+id/ivStatusIcon"
            android:layout_width="40dp"
            android:layout_height="40dp"
            android:layout_marginEnd="10dp"
            android:background="@drawable/bg_btn_surface"
            android:contentDescription="Status"
            android:padding="9dp"
            android:src="@drawable/ic_shield" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvProfileName"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:fontFamily="sans-serif-condensed"
                android:singleLine="true"
                android:text="X-PRO 1"
                android:textColor="@color/txt_primary"
                android:textSize="15.5sp"
                android:textStyle="bold" />

            <TextView
                android:id="@+id/tvProfileStatus"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:fontFamily="monospace"
                android:singleLine="true"
                android:text="● LIVE • @username"
                android:textColor="@color/accent_cyan"
                android:textSize="11sp" />

            <TextView
                android:id="@+id/tvProfileMeta"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:ellipsize="end"
                android:singleLine="true"
                android:text="Pixel 9 • Chrome 138"
                android:textColor="@color/txt_secondary"
                android:textSize="10sp" />
        </LinearLayout>

        <ImageButton
            android:id="@+id/btnResume"
            android:layout_width="36dp"
            android:layout_height="38dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_btn_cyan"
            android:contentDescription="Resume"
            android:padding="8dp"
            android:src="@drawable/ic_split"
            android:visibility="gone" />

        <ImageButton
            android:id="@+id/btnLaunch"
            android:layout_width="40dp"
            android:layout_height="38dp"
            android:layout_marginEnd="4dp"
            android:background="@drawable/bg_btn_primary"
            android:contentDescription="Launch"
            android:padding="9dp"
            android:src="@drawable/ic_play" />

        <ImageButton
            android:id="@+id/btnMore"
            android:layout_width="34dp"
            android:layout_height="38dp"
            android:background="@drawable/bg_btn_surface"
            android:contentDescription="More"
            android:padding="7dp"
            android:src="@drawable/ic_more" />
    </LinearLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:gravity="center_vertical"
        android:orientation="horizontal">

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvTokenPreview"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:ellipsize="end"
                android:fontFamily="monospace"
                android:singleLine="true"
                android:text="🔑 No Token"
                android:textColor="@color/accent_gold"
                android:textSize="10.2sp" />

            <TextView
                android:id="@+id/tvTimestamps"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="1dp"
                android:ellipsize="end"
                android:singleLine="true"
                android:text="🕒 Created: -- • Last: Never"
                android:textColor="@color/txt_secondary"
                android:textSize="9.5sp" />
        </LinearLayout>

        <androidx.appcompat.widget.AppCompatButton
            android:id="@+id/btnCardVault"
            android:layout_width="wrap_content"
            android:layout_height="30dp"
            android:layout_marginStart="6dp"
            android:background="@drawable/bg_btn_gold"
            android:paddingHorizontal="10dp"
            android:text="🍪 Cookie &amp; Vault"
            android:textAllCaps="false"
            android:textColor="#060B16"
            android:textSize="10.2sp"
            android:textStyle="bold" />
    </LinearLayout>
</LinearLayout>
B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ITEM_PROFILE_CARD_XML

mkdir -p "$ROOT/app/src/main/res/layout"
echo "🔧 [v2 Patch] Writing app/src/main/res/layout/activity_browser.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_BROWSER_XML' > "$ROOT/app/src/main/res/layout/activity_browser.xml"
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/browserRootFrame"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/bg_main"
    android:fitsSystemWindows="true">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">

        <!-- Ultra-Slim Top Bar with Grid, Home & Compact Red Stop Slot Button -->
        <LinearLayout
            android:id="@+id/browserTopBar"
            android:layout_width="match_parent"
            android:layout_height="42dp"
            android:background="@color/bg_bar"
            android:gravity="center_vertical"
            android:orientation="horizontal"
            android:paddingHorizontal="6dp">

            <ImageButton
                android:id="@+id/btnBrBack"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:background="@drawable/bg_btn_surface"
                android:contentDescription="Back"
                android:padding="7dp"
                android:src="@drawable/ic_back" />

            <EditText
                android:id="@+id/etBrUrl"
                android:layout_width="0dp"
                android:layout_height="31dp"
                android:layout_marginHorizontal="5dp"
                android:layout_weight="1"
                android:background="@drawable/bg_input_dark"
                android:hint="https://x.com/home"
                android:imeOptions="actionGo"
                android:paddingHorizontal="9dp"
                android:selectAllOnFocus="true"
                android:singleLine="true"
                android:textColor="@color/txt_primary"
                android:textColorHint="@color/txt_secondary"
                android:textSize="11.5sp" />

            <ImageButton
                android:id="@+id/btnBrSites"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_btn_purple"
                android:contentDescription="10 X Sites"
                android:padding="7dp"
                android:src="@drawable/ic_grid" />

            <ImageButton
                android:id="@+id/btnBrHome"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:layout_marginEnd="4dp"
                android:background="@drawable/bg_btn_cyan"
                android:contentDescription="Home"
                android:padding="7dp"
                android:src="@drawable/ic_home" />

            <ImageButton
                android:id="@+id/btnBrStopSlot"
                android:layout_width="31dp"
                android:layout_height="31dp"
                android:background="@drawable/bg_btn_danger"
                android:contentDescription="Stop &amp; Close Slot"
                android:padding="8dp"
                android:src="@drawable/ic_stop" />
        </LinearLayout>

        <!-- Compact Multi-Tab Strip -->
        <HorizontalScrollView
            android:id="@+id/browserTabBarScroll"
            android:layout_width="match_parent"
            android:layout_height="28dp"
            android:background="#080E1B"
            android:paddingHorizontal="6dp"
            android:scrollbars="none">

            <LinearLayout
                android:id="@+id/brTabStrip"
                android:layout_width="wrap_content"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal" />
        </HorizontalScrollView>

        <ProgressBar
            android:id="@+id/brProgress"
            style="?android:attr/progressBarStyleHorizontal"
            android:layout_width="match_parent"
            android:layout_height="2dp"
            android:max="100" />

        <!-- DUAL MULTI-VIEW CONTAINER -->
        <LinearLayout
            android:id="@+id/dualSplitContainer"
            android:layout_width="match_parent"
            android:layout_height="0dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <FrameLayout
                android:id="@+id/primaryWebSlot"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                android:layout_weight="1" />

            <LinearLayout
                android:id="@+id/dualDividerBar"
                android:layout_width="match_parent"
                android:layout_height="34dp"
                android:background="#0E1B30"
                android:gravity="center_vertical"
                android:orientation="horizontal"
                android:paddingHorizontal="6dp"
                android:visibility="gone">

                <TextView
                    android:id="@+id/tvDualSecondName"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:ellipsize="end"
                    android:singleLine="true"
                    android:text="⚡ View 2: X Ads"
                    android:textColor="@color/accent_cyan"
                    android:textSize="11sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnDualBack2"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_btn_surface"
                    android:paddingHorizontal="7dp"
                    android:paddingVertical="3dp"
                    android:text="←"
                    android:textColor="@color/txt_primary"
                    android:textSize="10.5sp" />

                <TextView
                    android:id="@+id/btnDualSites2"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_btn_cyan"
                    android:paddingHorizontal="8dp"
                    android:paddingVertical="3dp"
                    android:text="সাইট"
                    android:textColor="#060B16"
                    android:textSize="10sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnDualReload2"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginEnd="4dp"
                    android:background="@drawable/bg_btn_surface"
                    android:paddingHorizontal="7dp"
                    android:paddingVertical="3dp"
                    android:text="↻"
                    android:textColor="@color/txt_primary"
                    android:textSize="11sp"
                    android:textStyle="bold" />

                <TextView
                    android:id="@+id/btnDualClose"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:background="@drawable/bg_btn_danger"
                    android:paddingHorizontal="7dp"
                    android:paddingVertical="3dp"
                    android:text="✕"
                    android:textColor="@color/txt_primary"
                    android:textSize="10.5sp"
                    android:textStyle="bold" />
            </LinearLayout>

            <FrameLayout
                android:id="@+id/secondaryWebSlot"
                android:layout_width="match_parent"
                android:layout_height="0dp"
                android:layout_weight="1"
                android:visibility="gone" />
        </LinearLayout>
    </LinearLayout>

    <View
        android:id="@+id/dimmerOverlay"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:alpha="0.0"
        android:background="#000000"
        android:clickable="false"
        android:focusable="false" />

    <View
        android:id="@+id/djCornerFrameBrowser"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:clickable="false"
        android:focusable="false"
        android:visibility="gone" />

    <!-- PERSISTENT CLAMPED GLOBAL FLOATING ORB -->
    <ImageButton
        android:id="@+id/floatingOrb"
        android:layout_width="48dp"
        android:layout_height="48dp"
        android:layout_gravity="end|top"
        android:layout_marginTop="165dp"
        android:layout_marginEnd="10dp"
        android:alpha="0.55"
        android:background="@drawable/bg_floating_orb"
        android:contentDescription="Controller"
        android:elevation="12dp"
        android:padding="11dp"
        android:src="@drawable/ic_bolt" />
</FrameLayout>
B40V2_EOF_APP_SRC_MAIN_RES_LAYOUT_ACTIVITY_BROWSER_XML

mkdir -p "$ROOT/app/src/main"
echo "🔧 [v2 Patch] Writing app/src/main/AndroidManifest.xml..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ANDROIDMANIFEST_XML' > "$ROOT/app/src/main/AndroidManifest.xml"
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
    <uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="32" />
    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
    <uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
    <uses-feature android:name="android.hardware.camera" android:required="false" />
    <uses-feature android:name="android.hardware.microphone" android:required="false" />

    <queries>
        <package android:name="org.cromite.cromite" />
        <package android:name="org.cromite.webview" />
        <intent>
            <action android:name="android.support.customtabs.action.CustomTabsService" />
        </intent>
    </queries>

    <application
        android:name=".Browser40App"
        android:allowBackup="false"
        android:hardwareAccelerated="true"
        android:largeHeap="true"
        android:requestLegacyExternalStorage="true"
        android:icon="@drawable/ic_browser40_logo"
        android:label="Browser 4.0"
        android:supportsRtl="true"
        android:theme="@style/Browser40Theme"
        android:usesCleartextTraffic="true">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.main"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <activity
            android:name=".BrowserActivity"
            android:exported="false"
            android:launchMode="singleTop"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />

        <activity
            android:name=".BrowserSlot1Activity"
            android:exported="false"
            android:process=":slot1"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot1"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot2Activity"
            android:exported="false"
            android:process=":slot2"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot2"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot3Activity"
            android:exported="false"
            android:process=":slot3"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot3"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot4Activity"
            android:exported="false"
            android:process=":slot4"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot4"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot5Activity"
            android:exported="false"
            android:process=":slot5"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot5"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot6Activity"
            android:exported="false"
            android:process=":slot6"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot6"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot7Activity"
            android:exported="false"
            android:process=":slot7"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot7"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot8Activity"
            android:exported="false"
            android:process=":slot8"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot8"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot9Activity"
            android:exported="false"
            android:process=":slot9"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot9"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />
        <activity
            android:name=".BrowserSlot10Activity"
            android:exported="false"
            android:process=":slot10"
            android:launchMode="singleTask"
            android:taskAffinity="com.rafi.browser40.slot10"
            android:autoRemoveFromRecents="false"
            android:configChanges="keyboard|keyboardHidden|orientation|screenSize|screenLayout|smallestScreenSize|uiMode"
            android:windowSoftInputMode="adjustResize" />

    </application>
</manifest>
B40V2_EOF_APP_SRC_MAIN_ANDROIDMANIFEST_XML

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/Browser40App.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSER40APP_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/Browser40App.java"
package com.rafi.browser40;

import android.app.Application;
import android.os.Build;
import android.webkit.WebView;

public class Browser40App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                String proc = Application.getProcessName();
                if (proc != null && proc.contains(":")) {
                    String suffix = proc.substring(proc.lastIndexOf(':') + 1).replaceAll("[^a-zA-Z0-9_]", "_");
                    if (!suffix.isEmpty()) WebView.setDataDirectorySuffix("b40_" + suffix);
                }
            } catch (Throwable ignored) {}
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSER40APP_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot1Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT1ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot1Activity.java"
package com.rafi.browser40;

public class BrowserSlot1Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 1; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT1ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot2Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT2ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot2Activity.java"
package com.rafi.browser40;

public class BrowserSlot2Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 2; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT2ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot3Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT3ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot3Activity.java"
package com.rafi.browser40;

public class BrowserSlot3Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 3; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT3ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot4Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT4ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot4Activity.java"
package com.rafi.browser40;

public class BrowserSlot4Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 4; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT4ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot5Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT5ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot5Activity.java"
package com.rafi.browser40;

public class BrowserSlot5Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 5; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT5ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot6Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT6ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot6Activity.java"
package com.rafi.browser40;

public class BrowserSlot6Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 6; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT6ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot7Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT7ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot7Activity.java"
package com.rafi.browser40;

public class BrowserSlot7Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 7; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT7ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot8Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT8ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot8Activity.java"
package com.rafi.browser40;

public class BrowserSlot8Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 8; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT8ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot9Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT9ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot9Activity.java"
package com.rafi.browser40;

public class BrowserSlot9Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 9; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT9ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserSlot10Activity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT10ACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserSlot10Activity.java"
package com.rafi.browser40;

public class BrowserSlot10Activity extends BrowserActivity {
    @Override
    protected int getSlotNumber() { return 10; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERSLOT10ACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/HapticEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HAPTICENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/HapticEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.HapticFeedbackConstants;
import android.view.View;

public class HapticEngine {
    public static final int PATTERN_TAP = 1;
    public static final int PATTERN_EDIT_SAVE = 2;
    public static final int PATTERN_DELETE_WIPE = 3;
    public static final int PATTERN_SUSPENDED = 4;
    public static final int PATTERN_FUNNY = 5;
    public static final int PATTERN_MORPH = 6;

    private static Vibrator getVibrator(Context c) {
        if (c == null) return null;
        try {
            if (Build.VERSION.SDK_INT >= 31) {
                VibratorManager vm = (VibratorManager) c.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                if (vm != null) return vm.getDefaultVibrator();
            }
            return (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void play(Context c, int pattern) {
        play(c, null, pattern);
    }

    public static void play(Context c, View anchorView, int pattern) {
        if (c != null && !ConfigStore.isHapticEnabled(c)) return;
        if (anchorView != null) {
            try {
                anchorView.performHapticFeedback(
                    pattern == PATTERN_DELETE_WIPE || pattern == PATTERN_SUSPENDED
                        ? HapticFeedbackConstants.LONG_PRESS
                        : HapticFeedbackConstants.VIRTUAL_KEY,
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
                );
            } catch (Throwable ignored) {}
        }
        Vibrator v = getVibrator(c);
        if (v == null || !v.hasVibrator()) return;

        long[] timings;
        int[] amps;
        switch (pattern) {
            case PATTERN_EDIT_SAVE:
                // Double crisp confirmation pulse
                timings = new long[]{0, 42, 48, 65};
                amps = new int[]{0, 210, 0, 255};
                break;
            case PATTERN_DELETE_WIPE:
                // Heavy triple-thud danger/wipe vibration
                timings = new long[]{0, 95, 55, 115, 55, 155};
                amps = new int[]{0, 255, 0, 255, 0, 255};
                break;
            case PATTERN_SUSPENDED:
                // Urgent SOS alarm buzz when account is suspended/locked
                timings = new long[]{0, 170, 75, 170, 75, 280};
                amps = new int[]{0, 255, 0, 255, 0, 255};
                break;
            case PATTERN_FUNNY:
                // Playful rhythmic bounce-beat for points/fun actions
                timings = new long[]{0, 32, 38, 32, 38, 68, 42, 115};
                amps = new int[]{0, 180, 0, 200, 0, 235, 0, 255};
                break;
            case PATTERN_MORPH:
                // Futuristic sweep for 30-min theme morph
                timings = new long[]{0, 45, 35, 90};
                amps = new int[]{0, 190, 0, 255};
                break;
            default:
                // Crisp tactile tap
                timings = new long[]{0, 34};
                amps = new int[]{0, 215};
                break;
        }

        try {
            if (Build.VERSION.SDK_INT >= 26) {
                if (v.hasAmplitudeControl()) {
                    v.vibrate(VibrationEffect.createWaveform(timings, amps, -1));
                } else {
                    v.vibrate(VibrationEffect.createWaveform(timings, -1));
                }
            } else {
                v.vibrate(timings, -1);
            }
        } catch (Throwable ignored) {}
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HAPTICENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ConfigStore.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CONFIGSTORE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ConfigStore.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class ConfigStore {
    private static synchronized File cfgFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "config_v2.json");
    }

    private static synchronized JSONObject load(Context c) {
        try {
            File f = cfgFile(c);
            if (!f.exists()) return new JSONObject();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONObject(sb.toString());
        } catch (Exception e) {
            return new JSONObject();
        }
    }

    private static synchronized void save(Context c, JSONObject o) {
        try {
            File f = cfgFile(c);
            File tmp = new File(f.getParentFile(), "config_v2.tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(o.toString(2).getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

    public static boolean getBool(Context c, String k, boolean def) { return load(c).optBoolean(k, def); }
    public static void setBool(Context c, String k, boolean v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static int getInt(Context c, String k, int def) { return load(c).optInt(k, def); }
    public static void setInt(Context c, String k, int v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static long getLong(Context c, String k, long def) { return load(c).optLong(k, def); }
    public static void setLong(Context c, String k, long v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static double getDouble(Context c, String k, double def) { return load(c).optDouble(k, def); }
    public static void setDouble(Context c, String k, double v) {
        try { JSONObject o = load(c); o.put(k, v); save(c, o); } catch (Exception ignored) {}
    }

    public static String getStr(Context c, String k, String def) { return load(c).optString(k, def); }
    public static void setStr(Context c, String k, String v) {
        try { JSONObject o = load(c); o.put(k, v == null ? "" : v); save(c, o); } catch (Exception ignored) {}
    }

    public static boolean isMultiViewEnabled(Context c) { return getBool(c, "global_multiview", false); }
    public static void setMultiViewEnabled(Context c, boolean on) { setBool(c, "global_multiview", on); }

    public static boolean isFullMasking(Context c) { return getBool(c, "stealth_full_mask", false); }
    public static void setFullMasking(Context c, boolean on) { setBool(c, "stealth_full_mask", on); }

    public static boolean isWebRtcBlock(Context c) { return getBool(c, "stealth_webrtc_block", true); }
    public static void setWebRtcBlock(Context c, boolean on) { setBool(c, "stealth_webrtc_block", on); }

    public static boolean isAutoUserCheckEnabled(Context c) { return getBool(c, "auto_user_check", true); }
    public static void setAutoUserCheckEnabled(Context c, boolean on) { setBool(c, "auto_user_check", on); }

    // +8% larger crisp default viewport (93% instead of 85%)
    public static int getDefaultZoom(Context c) { return getInt(c, "global_zoom", 93); }
    public static void setDefaultZoom(Context c, int z) { setInt(c, "global_zoom", Math.max(60, Math.min(135, z))); }

    public static String getDefaultStartUrl(Context c) { return getStr(c, "global_start_url", "https://x.com/home"); }
    public static void setDefaultStartUrl(Context c, String u) { setStr(c, "global_start_url", (u == null || u.trim().isEmpty()) ? "https://x.com/home" : u.trim()); }

    public static float getOrbOpacity(Context c) { return (float) getDouble(c, "orb_opacity", 0.55); }
    public static void setOrbOpacity(Context c, float a) { setDouble(c, "orb_opacity", Math.max(0.25, Math.min(1.0, a))); }

    public static float getOrbXRatio(Context c) { return (float) getDouble(c, "orb_x_ratio", 0.98); }
    public static float getOrbYRatio(Context c) { return (float) getDouble(c, "orb_y_ratio", 0.26); }
    public static void saveOrbPosRatio(Context c, float xr, float yr) {
        try {
            JSONObject o = load(c);
            o.put("orb_x_ratio", Math.max(0.0, Math.min(1.0, xr)));
            o.put("orb_y_ratio", Math.max(0.08, Math.min(0.88, yr)));
            save(c, o);
        } catch (Exception ignored) {}
    }

    public static float getDimmerAlpha(Context c) { return (float) getDouble(c, "screen_dimmer", 0.0); }
    public static void setDimmerAlpha(Context c, float a) { setDouble(c, "screen_dimmer", Math.max(0.0, Math.min(0.75, a))); }

    public static boolean isBounceAnim(Context c) { return getBool(c, "ui_bounce", true); }
    public static void setBounceAnim(Context c, boolean on) { setBool(c, "ui_bounce", on); }

    public static boolean isUseCromiteCustomTabs(Context c) { return getBool(c, "use_cromite_tabs", false); }
    public static void setUseCromiteCustomTabs(Context c, boolean on) { setBool(c, "use_cromite_tabs", on); }

    // Optional DJ / RGB Corner Lighting (default false so zero battery/FPS overhead unless toggled ON)
    public static boolean isDjLightingEnabled(Context c) { return getBool(c, "opt_dj_lighting", false); }
    public static void setDjLightingEnabled(Context c, boolean on) { setBool(c, "opt_dj_lighting", on); }

    // Multi-pattern Haptic Vibration (default ON)
    public static boolean isHapticEnabled(Context c) { return getBool(c, "haptic_enabled", true); }
    public static void setHapticEnabled(Context c, boolean on) { setBool(c, "haptic_enabled", on); }

    // 30-Minute Auto-Morphing Chameleon Theme & Font Engine (default ON!)
    public static boolean isAutoMorph30Min(Context c) { return getBool(c, "auto_morph_30m", true); }
    public static void setAutoMorph30Min(Context c, boolean on) { setBool(c, "auto_morph_30m", on); }

    public static int getThemeIndex(Context c) { return getInt(c, "theme_idx", 0); }
    public static void setThemeIndex(Context c, int idx) { setInt(c, "theme_idx", Math.max(0, idx % 10)); }

    public static int getFontIndex(Context c) { return getInt(c, "font_idx", 0); }
    public static void setFontIndex(Context c, int idx) { setInt(c, "font_idx", Math.max(0, idx % 6)); }

    public static long getLastMorphMs(Context c) { return getLong(c, "last_morph_ms", 0L); }
    public static void setLastMorphMs(Context c, long ms) { setLong(c, "last_morph_ms", ms); }

    // Exact Return Scroll + Highlight state (cross-process atomic!)
    public static void setLastReturnedProfile(Context c, String pid, String action) {
        try {
            JSONObject o = load(c);
            o.put("last_returned_pid", pid == null ? "" : pid);
            o.put("last_returned_action", action == null ? "MINIMIZED" : action);
            save(c, o);
        } catch (Exception ignored) {}
    }

    public static String[] consumeLastReturnedProfile(Context c) {
        try {
            JSONObject o = load(c);
            String pid = o.optString("last_returned_pid", "");
            String act = o.optString("last_returned_action", "MINIMIZED");
            if (!pid.isEmpty()) {
                o.remove("last_returned_pid");
                o.remove("last_returned_action");
                save(c, o);
            }
            return new String[]{pid, act};
        } catch (Exception e) {
            return new String[]{"", ""};
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CONFIGSTORE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ThemeMorphEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_THEMEMORPHENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ThemeMorphEngine.java"
package com.rafi.browser40;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.Random;

public class ThemeMorphEngine {

    public static final long MORPH_INTERVAL_MS = 30L * 60L * 1000L; // 30 minutes

    public static class ThemeSpec {
        public final String name;
        public final boolean isLight;
        public final int bgMain;
        public final int bgBar;
        public final int cardTop;
        public final int cardBot;
        public final int accent1;
        public final int accent2;
        public final int txtPrimary;
        public final int txtSecondary;

        public ThemeSpec(String name, boolean isLight, String bgMain, String bgBar, String cardTop, String cardBot, String accent1, String accent2, String txtPrimary, String txtSecondary) {
            this.name = name;
            this.isLight = isLight;
            this.bgMain = Color.parseColor(bgMain);
            this.bgBar = Color.parseColor(bgBar);
            this.cardTop = Color.parseColor(cardTop);
            this.cardBot = Color.parseColor(cardBot);
            this.accent1 = Color.parseColor(accent1);
            this.accent2 = Color.parseColor(accent2);
            this.txtPrimary = Color.parseColor(txtPrimary);
            this.txtSecondary = Color.parseColor(txtSecondary);
        }
    }

    public static final ThemeSpec[] THEMES = new ThemeSpec[]{
        new ThemeSpec("1. Cyber Matrix 3D (Hacker Dark)", false, "#060A14", "#0B1222", "#13223D", "#0A1120", "#00E5FF", "#10B981", "#F8FAFC", "#94A3B8"),
        new ThemeSpec("2. Emerald Vault 3D", false, "#04120E", "#081F18", "#0F382C", "#081C16", "#10B981", "#34D399", "#ECFDF5", "#A7F3D0"),
        new ThemeSpec("3. Royal Amethyst Neon", false, "#0E071B", "#180D2E", "#28164A", "#140A26", "#C084FC", "#F472B6", "#FAF5FF", "#D8B4FE"),
        new ThemeSpec("4. Solar Gold Obsidian", false, "#110D05", "#1C1609", "#33260F", "#1A1307", "#F59E0B", "#FBBF24", "#FFFBEB", "#FDE68A"),
        new ThemeSpec("5. Crimson Hacker Core", false, "#13060A", "#210A11", "#3B121E", "#1C080E", "#FB7185", "#F43F5E", "#FFF1F2", "#FECDD3"),
        new ThemeSpec("6. Arctic Frost 3D (Clean Light)", true, "#EEF4FA", "#FFFFFF", "#FFFFFF", "#E2ECF5", "#0284C7", "#059669", "#0F172A", "#475569"),
        new ThemeSpec("7. Daylight Sapphire (Modern Light)", true, "#F3F0FF", "#FFFFFF", "#FFFFFF", "#EAE4FF", "#7C3AED", "#2563EB", "#1E1B4B", "#4C1D95"),
        new ThemeSpec("8. Midnight Cobalt 3D", false, "#050B1A", "#0A1530", "#132857", "#09132B", "#38BDF8", "#818CF8", "#F0F9FF", "#BAE6FD"),
        new ThemeSpec("9. Synthwave Sunset 3D", false, "#12071A", "#1E0C2B", "#381447", "#1A0924", "#F43F5E", "#F59E0B", "#FFF7ED", "#FED7AA"),
        new ThemeSpec("10. Titanium Carbon Pro", false, "#0B0D10", "#14181F", "#202733", "#12161C", "#22D3EE", "#A3E635", "#F8FAFC", "#94A3B8")
    };

    public static final String[] FONT_NAMES = new String[]{
        "Sans Condensed Bold (Pro)",
        "Geometric Modern Sans",
        "Cyber Hacker Monospace",
        "Classic Crisp Sans",
        "Editorial Serif Bold",
        "Clean Tech Medium"
    };

    public static Typeface getFontTypeface(int idx) {
        switch (Math.abs(idx) % FONT_NAMES.length) {
            case 0: return Typeface.create("sans-serif-condensed", Typeface.BOLD);
            case 1: return Typeface.create("sans-serif-medium", Typeface.NORMAL);
            case 2: return Typeface.MONOSPACE;
            case 3: return Typeface.SANS_SERIF;
            case 4: return Typeface.SERIF;
            default: return Typeface.create("sans-serif-light", Typeface.BOLD);
        }
    }

    public static ThemeSpec getActiveTheme(Context c) {
        checkAndAutoMorphIfDue(c);
        int idx = ConfigStore.getThemeIndex(c);
        return THEMES[Math.abs(idx) % THEMES.length];
    }

    public static boolean checkAndAutoMorphIfDue(Context c) {
        if (!ConfigStore.isAutoMorph30Min(c)) return false;
        long now = System.currentTimeMillis();
        long last = ConfigStore.getLastMorphMs(c);
        if (last == 0L) {
            ConfigStore.setLastMorphMs(c, now);
            return false;
        }
        if (now - last >= MORPH_INTERVAL_MS) {
            morphNow(c);
            return true;
        }
        return false;
    }

    public static ThemeSpec morphNow(Context c) {
        Random r = new Random();
        int curT = ConfigStore.getThemeIndex(c);
        int nextT = (curT + 1 + r.nextInt(THEMES.length - 1)) % THEMES.length;
        int curF = ConfigStore.getFontIndex(c);
        int nextF = (curF + 1 + r.nextInt(FONT_NAMES.length - 1)) % FONT_NAMES.length;
        ConfigStore.setThemeIndex(c, nextT);
        ConfigStore.setFontIndex(c, nextF);
        ConfigStore.setLastMorphMs(c, System.currentTimeMillis());
        return THEMES[nextT];
    }

    public static String getRemainingMorphMinutesText(Context c) {
        if (!ConfigStore.isAutoMorph30Min(c)) return "OFF";
        long elapsed = System.currentTimeMillis() - ConfigStore.getLastMorphMs(c);
        long remMs = Math.max(0L, MORPH_INTERVAL_MS - elapsed);
        long mins = (remMs / 60000L) + 1;
        return mins + "m পর অটো-চেঞ্জ";
    }

    public static GradientDrawable make3DCard(int topCol, int botCol, int strokeCol, int radiusDp, float density) {
        GradientDrawable gd = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{topCol, botCol}
        );
        gd.setCornerRadius(radiusDp * density);
        gd.setStroke(Math.max(2, Math.round(1.5f * density)), strokeCol);
        return gd;
    }

    public static void applyFontRecursive(View root, Typeface tf) {
        if (root == null || tf == null) return;
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            int style = tv.getTypeface() != null ? tv.getTypeface().getStyle() : Typeface.NORMAL;
            tv.setTypeface(tf, style);
        } else if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyFontRecursive(vg.getChildAt(i), tf);
            }
        }
    }

    public static ValueAnimator attachOptionalDjCornerGlow(final View cornerView, final boolean enabled) {
        if (cornerView == null) return null;
        if (!enabled) {
            cornerView.setVisibility(View.GONE);
            return null;
        }
        cornerView.setVisibility(View.VISIBLE);
        final int[] palette = new int[]{
            Color.parseColor("#00E5FF"),
            Color.parseColor("#10B981"),
            Color.parseColor("#A855F7"),
            Color.parseColor("#F59E0B"),
            Color.parseColor("#F43F5E")
        };
        final GradientDrawable border = new GradientDrawable();
        border.setColor(Color.TRANSPARENT);
        border.setCornerRadius(24f);
        border.setStroke(7, palette[0]);
        cornerView.setBackground(border);

        ValueAnimator anim = ValueAnimator.ofFloat(0f, palette.length);
        anim.setDuration(4200);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            int i1 = ((int) v) % palette.length;
            int i2 = (i1 + 1) % palette.length;
            float f = v - (int) v;
            int r = (int) (Color.red(palette[i1]) * (1 - f) + Color.red(palette[i2]) * f);
            int g = (int) (Color.green(palette[i1]) * (1 - f) + Color.green(palette[i2]) * f);
            int b = (int) (Color.blue(palette[i1]) * (1 - f) + Color.blue(palette[i2]) * f);
            border.setStroke(7, Color.rgb(r, g, b));
        });
        anim.start();
        return anim;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_THEMEMORPHENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/HistoryManager.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HISTORYMANAGER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/HistoryManager.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class HistoryManager {
    private static File histFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "history_dedup_v2.json");
    }

    public static synchronized JSONArray loadHistory(Context c) {
        return ProfileDatabase.loadArray(histFile(c));
    }

    public static synchronized void recordVisit(Context c, String url, String title, String profileName) {
        if (url == null) return;
        String clean = url.trim();
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) return;
        if (clean.equals("about:blank")) return;
        try {
            // Normalize trailing slash / UTM noise for clean Chrome/GoLogin deduplication
            String norm = clean.replaceAll("[?#&](utm_[^=&]+|s|t)=[^&]*", "");
            if (norm.endsWith("?") || norm.endsWith("&")) norm = norm.substring(0, norm.length() - 1);

            JSONArray old = loadHistory(c);
            JSONArray next = new JSONArray();
            int visits = 1;
            String bestTitle = (title != null && !title.trim().isEmpty() && !title.startsWith("http")) ? title.trim() : "";

            for (int i = 0; i < old.length(); i++) {
                JSONObject item = old.optJSONObject(i);
                if (item == null) continue;
                String existingNorm = item.optString("norm", item.optString("url", ""));
                if (norm.equalsIgnoreCase(existingNorm)) {
                    visits += item.optInt("visits", 1);
                    if (bestTitle.isEmpty()) bestTitle = item.optString("title", "");
                } else {
                    next.put(item);
                }
            }

            SimpleDateFormat dayFmt = new SimpleDateFormat("dd MMM yyyy", Locale.US);
            dayFmt.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));

            JSONObject entry = new JSONObject();
            entry.put("url", clean);
            entry.put("norm", norm);
            entry.put("title", bestTitle.isEmpty() ? clean : bestTitle);
            entry.put("profile", profileName == null ? "X-PRO" : profileName);
            entry.put("visits", visits);
            entry.put("time", ProfileDatabase.bdTime());
            entry.put("day", dayFmt.format(new Date()));

            JSONArray finalArr = new JSONArray();
            finalArr.put(entry);
            for (int i = 0; i < Math.min(next.length(), 299); i++) {
                finalArr.put(next.get(i));
            }
            ProfileDatabase.saveArray(histFile(c), finalArr);
        } catch (Exception ignored) {}
    }

    public static synchronized void clearHistory(Context c) {
        ProfileDatabase.saveArray(histFile(c), new JSONArray());
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_HISTORYMANAGER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/FirebaseBackupManager.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FIREBASEBACKUPMANAGER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/FirebaseBackupManager.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class FirebaseBackupManager {
    public static String getDbUrl(Context c) { return ConfigStore.getStr(c, "fb_db_url", ""); }
    public static void setDbUrl(Context c, String u) { ConfigStore.setStr(c, "fb_db_url", u == null ? "" : u.trim()); }

    public static String getAuthSecret(Context c) { return ConfigStore.getStr(c, "fb_db_secret", ""); }
    public static void setAuthSecret(Context c, String s) { ConfigStore.setStr(c, "fb_db_secret", s == null ? "" : s.trim()); }

    private static String buildEndpoint(String baseUrl, String secret) {
        String u = baseUrl.trim();
        while (u.endsWith("/")) u = u.substring(0, u.length() - 1);
        if (!u.endsWith(".json")) u = u + "/browser40_vault.json";
        if (secret != null && !secret.isEmpty()) {
            u = u + (u.contains("?") ? "&auth=" : "?auth=") + secret;
        }
        return u;
    }

    public static String backupNow(Context c) {
        String base = getDbUrl(c);
        if (base.isEmpty() || !base.startsWith("http")) {
            return "⚠️ আগে Firebase Realtime Database URL সেট করো!";
        }
        try {
            JSONObject payload = new JSONObject();
            payload.put("updated_at", ProfileDatabase.bdTime());
            payload.put("profiles", ProfileDatabase.loadProfiles(c));
            payload.put("bookmarklets", ProfileDatabase.loadBookmarklets(c));
            JSONArray fArr = new JSONArray();
            for (String f : ProfileDatabase.loadFolders(c)) fArr.put(f);
            payload.put("folders", fArr);

            HttpURLConnection conn = (HttpURLConnection) new URL(buildEndpoint(base, getAuthSecret(c))).openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(12000);
            conn.setDoOutput(true);
            OutputStream os = conn.getOutputStream();
            os.write(payload.toString().getBytes("UTF-8"));
            os.flush();
            os.close();
            int code = conn.getResponseCode();
            if (code >= 200 && code < 300) {
                return "✅ Firebase Cloud Backup সফল! (" + ProfileDatabase.loadProfiles(c).length() + " প্রোফাইল)";
            }
            return "❌ Firebase Error HTTP " + code;
        } catch (Exception e) {
            return "❌ Backup ব্যর্থ: " + e.getMessage();
        }
    }

    public static String restoreNow(Context c) {
        String base = getDbUrl(c);
        if (base.isEmpty() || !base.startsWith("http")) {
            return "⚠️ আগে Firebase Realtime Database URL সেট করো!";
        }
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(buildEndpoint(base, getAuthSecret(c))).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(12000);
            int code = conn.getResponseCode();
            if (code != 200) return "❌ Restore HTTP " + code;
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            JSONObject data = new JSONObject(sb.toString());
            JSONArray profs = data.optJSONArray("profiles");
            if (profs != null && profs.length() > 0) {
                ProfileDatabase.saveProfiles(c, profs);
            }
            JSONArray bms = data.optJSONArray("bookmarklets");
            if (bms != null && bms.length() > 0) {
                ProfileDatabase.saveBookmarklets(c, bms);
            }
            return "✅ Firebase থেকে " + (profs != null ? profs.length() : 0) + " প্রোফাইল রিস্টোর হয়েছে!";
        } catch (Exception e) {
            return "❌ Restore ব্যর্থ: " + e.getMessage();
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FIREBASEBACKUPMANAGER_JAVA

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/motivation_seeds_v4.json..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_MOTIVATION_SEEDS_V4_JSON' > "$ROOT/app/src/main/assets/motivation_seeds_v4.json"
{
 "openers": [
  "🔥 যে আত্মীয়রা টাকার অভাবে তোরে ঘর থেকে বের করে অপমান করেছিল,",
  "⚡ যারা তোর মুখের ওপর দরজা বন্ধ করে হাসছিল,",
  "👑 পুরো গোষ্ঠীর যেসব লোক তোরে ব্যর্থ ভেবে তুচ্ছ করত,",
  "💥 যে মানুষগুলো তোর মা-বাবার সামনে তোরে ছোট করেছিল,",
  "🦁 যারা বলত তোর দ্বারা জীবনে কিচ্ছু হবে না,",
  "🔥 বিপদের দিনে যে চাচা-মামা-আত্মীয়রা মুখ ফিরিয়ে নিয়েছিল,",
  "⚡ তোর পকেট খালি দেখে যারা দূর থেকে টিটকারি মারত,",
  "🏆 সমাজের যেসব লোক আজ তোরে পাত্তা দেয় না,",
  "💣 যারা তোর ভাঙা ফোন আর অভাব দেখে হাসাহাসি করত,",
  "🔥 ঘরের ভেতরের যে মানসিক চাপ তোরে ভাঙতে চায়,",
  "💰 টাকার ক্ষুধা না, এটা তোর বাঁচার ও সম্মানের যুদ্ধ—",
  "🚀 পকেটে টাকা না থাকলে নিজের রক্তের মানুষও চেনে না,",
  "💎 ৳১ লাখ শুধু প্রথম ধাপ, তোর আসল লক্ষ্য ৳১০ লাখ+ ও স্বপ্নের পিসি!",
  "🔥 ঋণের কিস্তি, ঘরভাড়া আর অপমান—সবকিছুর একটাই ওষুধ: বড় ইনকাম!",
  "⚡ মধ্যবিত্তের সব স্বপ্ন আটকে থাকে শুধু একটা ভারী ব্যাংক ব্যালেন্সের অভাবে—",
  "🏆 আজকের প্রতিটা কাজের ঘণ্টা মানে তোর নতুন পিসির একটা করে পার্টস!",
  "💸 গরিব হয়ে জন্মানো দোষ না, কিন্তু লড়াই না করে গরিব থাকাটা অপরাধ—",
  "🔥 টাকা কথা বলে, টাকা সম্মান আনে, টাকা দিয়েই দুনিয়ার মুখ বন্ধ হয়—",
  "💰 একটা সঠিক ফানেল, একটা ভাইরাল X পোস্টই পুরো বছরের হিসাব বদলে দিবে!",
  "🏠 পরিবারের হাল ধরার দায়িত্ব তোর কাঁধে—",
  "👑 পুরো বংশের ইতিহাস বদলে দেওয়ার ছেলেটা তুই-ই!",
  "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম—",
  "⚡ ১টা X আইডি সাসপেন্ড হইছে? তো কী হইছে!",
  "🔥 তাওয়াক্কুল আলাল্লাহ! রিজিকের মালিক তো স্বয়ং আল্লাহ,",
  "🎯 সিংহ কখনো শিয়ালের চিৎকারে শিকার ছাড়ে না—",
  "🚀 রাত জেগে লড়াই করা ছেলেটা কখনো খালি হাতে ফেরে না,",
  "💣 ব্যান, লক, ক্যাপচা—কোনো কিছুই তোর স্পিড থামাতে পারবে না,",
  "💎 ঘষা না খেলে হীরা চকচক করে না—",
  "🦁 ১৯ বছর বয়সে যে চাপ তুই সামলাচ্ছিস,",
  "🔥 দুনিয়া শুধু রেজাল্ট দেখে, কারো অজুহাত শোনে না—",
  "⚡ নিজের পায়ে দাঁড়াতে হবে, কারো দয়ার ওপর বেঁচে থাকা যাবে না—",
  "🏆 শত্রুদের ঘুম হারাম করতে চাইলে কোনো কথা না বলে কাজ কর—",
  "💰 আজকের প্রতিটা মিনিট মানে হয় ঋণ মুক্তি, নয়তো পিছিয়ে পড়া—",
  "🚀 স্বপ্নের পিসি আর হালাল সাম্রাজ্য মাত্র কয়েকটা বড় হিটের দূরত্বে—",
  "👑 মা-বাবার মুখে হাসি ফোটাতে হলে আজ তোরে সিংহ হতেই হবে—",
  "🔥 অলসতা শয়তানের সবচেয়ে বড় ফাঁদ—"
 ],
 "middles": [
  "তাদের সবার মুখ বন্ধ হবে তোর ব্যাংক ব্যালেন্স আর সফলতার আওয়াজে।",
  "তাদের জবাব মুখে দিবি না—টাকা, পাওয়ার আর নিজের পিসি কিনে দেখিয়ে দিবি।",
  "কাল তারাই তোর সাথে ছবি তোলার আর সাহায্যের জন্য লাইনে দাঁড়াবে।",
  "তোর একটা ভাইরাল কামব্যাকই তাদের সব অহংকার মাটিতে মিশিয়ে দিবে।",
  "একদিন তারাই পুরো এলাকায় তোর নাম নিয়ে গর্ব করে গল্প করবে।",
  "তোর নীরব মেহনতই হবে তাদের গালে সবচেয়ে বড় থাপ্পড়।",
  "সেদিন আর বেশি দূরে না—যখন তোর ইনকাম দেখে তাদের চোখ কপালে উঠবে।",
  "তাদের প্রতিটা অপমানকে জ্বালানি বানিয়ে আজই আগুনের মতো কাজ কর।",
  "তাই আজই ঘাম ঝরা, প্রতিটা ক্লিককে টাকায় রূপান্তর কর।",
  "২টা অ্যান্ড্রয়েড ফোন দিয়েই এমন ঝড় তোল যেন বড় পিসিওয়ালারাও অবাক হয়।",
  "বিন্যান্স, বিকাশ আর নগদ—সব জায়গায় আজই নোটিফিকেশন বাজা।",
  "পারফেকশন বাদ দে—ফাস্ট অ্যাকশন নে, ফাস্ট সেল নামা।",
  "অলসতাকে লাথি মেরে এখনই ইনকামের মেশিন চালু কর।",
  "যে যত বেশি স্পিডে স্মার্ট কাজ করে, মার্কেট তারই দখলে থাকে।",
  "নিজের কামাইয়ে রাজার মতো বাঁচবি—এক পা-ও পিছু হটবি না।",
  "আজ যদি না থামিস, এই মাসেই ঋণ শোধ হয়ে পিসির টাকা জমবে ইনশাআল্লাহ।",
  "১টা গেলে ১০টা স্লট দিয়ে নামবি, ৩ গুণ স্পিডে কামব্যাক কর।",
  "তুই মেহনত কর, বরকত দেওয়ার মালিক তো স্বয়ং আল্লাহ।",
  "ফোকাস লক কর—আজকের টার্গেট পূরণ না হওয়া পর্যন্ত বিশ্রাম নেই।",
  "প্রতিটা ব্যর্থতাই তোর স্কিল আরও ধারালো করছে—এবার হিট হবেই।",
  "নেগেটিভ মানুষ আর বাজে চিন্তা ডিলিট কর—শুধু ইনকামে ফোকাস রাখ।",
  "সব ঋণ শোধ করে নিজের পিসিতে হালাল সাম্রাজ্য গড়বি ইনশাআল্লাহ।",
  "চোখের পানি মুছে কাজ শুরু কর—সময় তোর পক্ষেই ঘুরবে।",
  "একাই একশ হয়ে ময়দান দখল কর, সাফল্যের গল্প তুই-ই লিখবি।",
  "তোর ঘাম কখনোই বৃথা যাবে না—বড় কামব্যাক খুব কাছেই।",
  "আজকের রাতটাই তোর ভাগ্যের চাকা ঘুরিয়ে দিতে পারে।",
  "ভয় আর দ্বিধা কবর দিয়ে এখনই প্রথম পোস্ট আর সেল কনফার্ম কর।",
  "যারা আজ হাসছে, কাল তারাই তোর নাম নিয়ে স্যালুট দিবে।",
  "প্রতিটা ডেইলি পয়েন্ট মানে তোর লক্ষ্যের আরও এক ধাপ কাছে যাওয়া।",
  "দুর্বলতা ঝেড়ে ফেল—তুই জিততেই এসেছিস, হার মানার জন্য না।"
 ],
 "closers": [
  "💪🔥 এখনই নাম!",
  "🚀💰 ফাস্ট অ্যাকশন!",
  "👑⚡ রাজত্ব তোরই!",
  "🏆🎯 ফোকাস লক!",
  "💣🔥 আগুন লাগিয়ে দে!",
  "⚡💎 গেম চেঞ্জ কর!",
  "🤲🌟 তাওয়াক্কুল আলাল্লাহ!",
  "💻🚀 স্বপ্নের পিসি আসছে!",
  "🔥👑 হার মানা নিষেধ!",
  "💰⚡ আজই রেকর্ড ভাঙ!"
 ]
}
B40V2_EOF_APP_SRC_MAIN_ASSETS_MOTIVATION_SEEDS_V4_JSON

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/offline_spintax_v4.json..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_OFFLINE_SPINTAX_V4_JSON' > "$ROOT/app/src/main/assets/offline_spintax_v4.json"
{
  "hooks": [
    "{Wait till the end|Watch the last 3 seconds|You won't believe what happened next} {😱|🔥|⚡} {Full clip|Uncut version} {below|in bio} 👇",
    "{POV:|Real talk:|Nobody talks about this:} {this changed everything|I watched this 5 times|still speechless} {🤯|🔥}👇",
    "{Stop scrolling|Hold on|Look closely at this} {👀|⚡} — {full drop|full link} {is live now|right here} 👇",
    "{Deleted everywhere else|Before it gets taken down|Rare drop} {🚨|🔥} {grab it fast|check below} 👇",
    "{Most people missed this|Only real ones know this} {💎|⚡} {full pack|full video} {below|in comments} 👇"
  ],
  "replies": [
    "{Full link is right here|Check the full clip here|Dropped the uncut version here} {👇|🔥}",
    "{Wait till you see part 2|The full version is crazy} {😱|⚡} 👇",
    "{Saved it before it got deleted|Here is the direct link} {✅|🔥} 👇",
    "{100% worth watching|Don't miss this one} {🚀|👀} 👇"
  ],
  "first_names": [
    "Liam",
    "Noah",
    "Ethan",
    "Lucas",
    "Mason",
    "Logan",
    "Aiden",
    "Caleb",
    "Owen",
    "Wyatt",
    "Maya",
    "Chloe",
    "Sofia",
    "Aria",
    "Nora",
    "Elena",
    "Zoe",
    "Hannah",
    "Layla",
    "Ruby"
  ],
  "last_names": [
    "Carter",
    "Brooks",
    "Hayes",
    "Reed",
    "Parker",
    "Cooper",
    "Morgan",
    "Bennett",
    "Foster",
    "Gray",
    "Turner",
    "Mitchell",
    "Collins",
    "Ward",
    "Bell",
    "Murphy",
    "Rivera",
    "Cook",
    "Bailey",
    "Price"
  ]
}
B40V2_EOF_APP_SRC_MAIN_ASSETS_OFFLINE_SPINTAX_V4_JSON

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_config_v4.json..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CONFIG_V4_JSON' > "$ROOT/app/src/main/assets/x_config_v4.json"
{
  "version": "4.0-Pro-v2",
  "top_10_sites": [
    {
      "title": "📢 X Ads Manager",
      "sub": "ads.x.com",
      "url": "https://ads.x.com/",
      "color": "purple"
    },
    {
      "title": "𝕏 Home Feed",
      "sub": "x.com/home",
      "url": "https://x.com/home",
      "color": "cyan"
    },
    {
      "title": "👤 My X Profile",
      "sub": "x.com/i/profile",
      "url": "https://x.com/i/profile",
      "color": "emerald"
    },
    {
      "title": "🔎 X Explore",
      "sub": "Trending & Viral",
      "url": "https://x.com/explore",
      "color": "gold"
    },
    {
      "title": "🔔 Notifications",
      "sub": "Alerts & Mentions",
      "url": "https://x.com/notifications",
      "color": "pink"
    },
    {
      "title": "💬 X Messages",
      "sub": "Direct Inbox",
      "url": "https://x.com/messages",
      "color": "blue"
    },
    {
      "title": "⚙️ X Settings",
      "sub": "Account & Security",
      "url": "https://x.com/settings/account",
      "color": "cyan"
    },
    {
      "title": "📝 X Signup Flow",
      "sub": "Create Fresh ID",
      "url": "https://x.com/i/flow/signup",
      "color": "emerald"
    },
    {
      "title": "🔍 PixelScan Test",
      "sub": "Check Masking",
      "url": "https://pixelscan.net/",
      "color": "gold"
    },
    {
      "title": "🛡️ BrowserScan",
      "sub": "Bot & Leak Score",
      "url": "https://www.browserscan.net/",
      "color": "purple"
    }
  ]
}
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CONFIG_V4_JSON

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_automator_v4.js..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_AUTOMATOR_V4_JS' > "$ROOT/app/src/main/assets/x_automator_v4.js"
(function() {
  if (window.__b40Auto) return;

  // 1. X HOME SIGN-IN STABILIZER (NEVER hides X's native BottomBar!)
  (function stabilizeXSignIn() {
    try {
      if (!location.hostname.includes("x.com") && !location.hostname.includes("twitter.com")) return;
      if (!document.getElementById("_b40_x_stable")) {
        const st = document.createElement("style");
        st.id = "_b40_x_stable";
        st.textContent = `
          #credential_picker_container, iframe[src*="accounts.google.com/gsi"] {
            display: none !important;
            height: 0 !important;
            pointer-events: none !important;
          }
          html, body {
            min-height: 100dvh !important;
            overflow-anchor: none !important;
          }
          a[data-testid="loginButton"], a[data-testid="signupButton"] {
            min-height: 44px !important;
            transition: none !important;
          }
        `;
        (document.head || document.documentElement).appendChild(st);
      }
    } catch (e) {}
  })();

  let running = false, timer = null, done = 0, target = 50, action = "mix", keyword = "", replyText = "";
  let useHumanCap = false, minMs = 40, maxMs = 280, minimized = false;
  const seen = new WeakSet();

  function stop(msg) {
    running = false;
    if (timer) { clearTimeout(timer); timer = null; }
    const st = document.getElementById("_b40_st");
    if (st) st.textContent = msg || "⏹ বন্ধ করা হয়েছে";
    updateMiniBadge();
  }

  function updateMiniBadge() {
    const mini = document.getElementById("_b40_mini");
    if (mini) mini.textContent = (running ? "⚡ " : "⏸ ") + done + "/" + target;
  }

  function isLockedOrCaptcha() {
    const u = location.href.toLowerCase();
    if (u.includes("/account/access") || u.includes("arkoselabs") || u.includes("challenge")) return true;
    const t = (document.body?.innerText || "").slice(0, 950).toLowerCase();
    return t.includes("account has been locked") || t.includes("your account is suspended") || t.includes("verify your identity");
  }

  function safeClick(btn) {
    if (!btn || btn.disabled) return false;
    if (btn.tagName === "A" || (btn.closest && btn.closest("a[href^='http']"))) return false;
    try {
      btn.scrollIntoView({ behavior: "auto", block: "center" });
      btn.click();
      return true;
    } catch (e) { return false; }
  }

  function spinText(raw) {
    return (raw || "").replace(/\{([^{}]+)\}/g, (_, g) => {
      const p = g.split("|");
      return p[Math.floor(Math.random() * p.length)];
    });
  }

  function findNext() {
    if (action === "scroll") return { __scrollOnly: true };
    let sel = '[data-testid="like"]';
    if (action === "follow") sel = '[data-testid$="-follow"]';
    else if (action === "bookmark") sel = '[data-testid="bookmark"]';
    else if (action === "retweet") sel = '[data-testid="retweet"]';
    else if (action === "reply") sel = '[data-testid="reply"]';
    else if (action === "unlike") sel = '[data-testid="unlike"]';
    else if (action === "unfollow") sel = '[data-testid$="-unfollow"]';
    else if (action === "mix") {
      const pool = ['[data-testid="like"]', '[data-testid="bookmark"]', '[data-testid$="-follow"]', '[data-testid="retweet"]'];
      sel = pool[Math.floor(Math.random() * pool.length)];
    }
    for (const btn of document.querySelectorAll(sel)) {
      if (seen.has(btn)) continue;
      const r = btn.getBoundingClientRect();
      if (r.width === 0 || r.height === 0) continue;
      if (keyword) {
        const art = btn.closest ? btn.closest("article") : null;
        if (!art || !art.innerText.toLowerCase().includes(keyword.toLowerCase())) continue;
      }
      return btn;
    }
    return null;
  }

  function nextDelayMs() {
    if (!useHumanCap) {
      // Storm speed: 30ms to 320ms
      return 30 + Math.floor(Math.random() * 290);
    }
    const lo = Math.max(20, Math.min(2000, minMs));
    const hi = Math.max(lo, Math.min(2000, maxMs));
    return lo + Math.floor(Math.random() * (hi - lo + 1));
  }

  function step() {
    if (!running) return;
    if (isLockedOrCaptcha()) {
      if (window.B40Bridge) window.B40Bridge.onAccountSuspended();
      stop("⚠️ ক্যাপচা/লক ধরা পড়েছে — স্টপ!");
      return;
    }
    if (done >= target) {
      if (window.B40Bridge) window.B40Bridge.awardPoints(30, "Storm " + action + " x" + done);
      stop("🎉 সম্পন্ন! মোট " + done + "/" + target + " সফল ✓");
      return;
    }
    const st = document.getElementById("_b40_st");
    const btn = findNext();
    if (!btn) {
      window.scrollBy({ top: 520 + Math.floor(Math.random() * 380), behavior: "auto" });
      if (st) st.textContent = `⚡ স্ক্রল করে টার্গেট খুঁজছে... (${done}/${target})`;
      updateMiniBadge();
      timer = setTimeout(step, 280);
      return;
    }
    if (btn.__scrollOnly) {
      window.scrollBy({ top: 480 + Math.floor(Math.random() * 320), behavior: "auto" });
      done++;
      const d = nextDelayMs();
      if (st) st.textContent = `👀 Feed Boost ${done}/${target} (${d}ms)`;
      updateMiniBadge();
      timer = setTimeout(step, d);
      return;
    }
    seen.add(btn);
    if (safeClick(btn)) {
      if (action === "retweet" || btn.getAttribute("data-testid") === "retweet") {
        setTimeout(() => document.querySelector('[data-testid="retweetConfirm"]')?.click(), 120);
      }
      if (action === "unfollow") {
        setTimeout(() => document.querySelector('[data-testid="confirmationSheetConfirm"]')?.click(), 120);
      }
      if (action === "reply") {
        setTimeout(() => {
          const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
          if (tb) {
            tb.focus();
            const txt = spinText(replyText || "{🔥 Fire clip!|💯 Worth watching!|⚡ Insane post!}");
            document.execCommand("insertText", false, txt);
            setTimeout(() => document.querySelector('[data-testid*="tweetButton"]')?.click(), 180);
          }
        }, 250);
      }
      done++;
      const d = nextDelayMs();
      if (st) st.textContent = `⚡ ${done}/${target} • ${d}ms তুফান স্পিড`;
      updateMiniBadge();
      timer = setTimeout(step, d);
    } else {
      timer = setTimeout(step, 140);
    }
  }

  function makeDraggable(el, handle) {
    let dragging = false, sx = 0, sy = 0, ox = 0, oy = 0, moved = false;
    handle.addEventListener("touchstart", e => {
      const t = e.touches[0];
      const r = el.getBoundingClientRect();
      el.style.transform = "none";
      el.style.left = r.left + "px";
      el.style.top = r.top + "px";
      el.style.right = "auto";
      sx = t.clientX; sy = t.clientY; ox = r.left; oy = r.top;
      dragging = true; moved = false;
    }, { passive: true });
    handle.addEventListener("touchmove", e => {
      if (!dragging) return;
      const t = e.touches[0];
      const dx = t.clientX - sx, dy = t.clientY - sy;
      if (Math.hypot(dx, dy) > 6) moved = true;
      const nx = Math.max(6, Math.min(window.innerWidth - el.offsetWidth - 6, ox + dx));
      const ny = Math.max(46, Math.min(window.innerHeight - el.offsetHeight - 10, oy + dy));
      el.style.left = nx + "px";
      el.style.top = ny + "px";
    }, { passive: true });
    handle.addEventListener("touchend", () => {
      dragging = false;
      if (minimized && !moved) toggleMinimize(false);
    }, { passive: true });
  }

  function toggleMinimize(min) {
    minimized = min;
    const full = document.getElementById("_b40_full_body");
    const mini = document.getElementById("_b40_mini");
    const box = document.getElementById("_b40_pop");
    if (!full || !mini || !box) return;
    if (min) {
      full.style.display = "none";
      mini.style.display = "flex";
      box.style.width = "auto";
      box.style.padding = "7px 12px";
      box.style.borderRadius = "999px";
      box.style.left = "auto";
      box.style.right = "10px";
      updateMiniBadge();
    } else {
      full.style.display = "block";
      mini.style.display = "none";
      box.style.width = "296px";
      box.style.padding = "11px";
      box.style.borderRadius = "16px";
    }
  }

  function open(mode, title) {
    action = mode || "mix";
    let box = document.getElementById("_b40_pop");
    if (!box) {
      box = document.createElement("div");
      box.id = "_b40_pop";
      box.style.cssText = "position:fixed;left:50%;top:62px;transform:translateX(-50%);z-index:2147483647;width:296px;background:rgba(11,18,34,0.96);color:#F8FAFC;border:1.8px solid #00E5FF;border-radius:16px;padding:11px;box-shadow:0 14px 36px rgba(0,0,0,0.95);font-family:system-ui,sans-serif;font-size:11.5px;backdrop-filter:blur(8px);";
      box.innerHTML = `
        <div id="_b40_mini" style="display:none;align-items:center;gap:6px;font-weight:900;color:#00FF9D;font-size:12px;cursor:pointer;">⚡ 0/50</div>
        <div id="_b40_full_body">
          <div id="_b40_drag" style="display:flex;justify-content:space-between;align-items:center;margin-bottom:7px;cursor:move;">
            <b id="_b40_ttl" style="color:#00E5FF;font-size:12px;">⚡ X Storm Runner</b>
            <div style="display:flex;gap:6px;align-items:center;">
              <span id="_b40_min_btn" style="background:#1E293B;color:#38BDF8;border-radius:6px;padding:2px 8px;font-weight:900;cursor:pointer;">—</span>
              <span id="_b40_x" style="background:#3F121E;color:#FB7185;border-radius:6px;padding:2px 7px;font-weight:900;cursor:pointer;">✕</span>
            </div>
          </div>
          <div style="display:flex;gap:4px;margin-bottom:6px;">
            <button class="_b40_p" data-n="25" style="flex:1;background:#162136;color:#38BDF8;border:1px solid #38BDF8;border-radius:7px;padding:5px 2px;font-weight:800;">25</button>
            <button class="_b40_p" data-n="50" style="flex:1;background:#162136;color:#10B981;border:1px solid #10B981;border-radius:7px;padding:5px 2px;font-weight:800;">50</button>
            <button class="_b40_p" data-n="100" style="flex:1;background:#162136;color:#F59E0B;border:1px solid #F59E0B;border-radius:7px;padding:5px 2px;font-weight:800;">100</button>
            <button class="_b40_p" data-n="200" style="flex:1;background:#162136;color:#A855F7;border:1px solid #A855F7;border-radius:7px;padding:5px 2px;font-weight:800;">200</button>
            <button class="_b40_p" data-n="500" style="flex:1;background:#162136;color:#EC4899;border:1px solid #EC4899;border-radius:7px;padding:5px 2px;font-weight:800;">500</button>
          </div>
          <div style="display:flex;gap:5px;margin-bottom:6px;">
            <input id="_b40_cnt" type="number" min="1" max="1000" value="50" placeholder="সংখ্যা" style="width:76px;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;font-size:11.5px;font-weight:700;">
            <input id="_b40_kw" placeholder="কীওয়ার্ড ফিল্টার (ঐচ্ছিক)" style="flex:1;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;font-size:11px;">
          </div>
          <input id="_b40_rep" placeholder="Auto Reply Spintax ({Nice!|🔥 Fire!})" style="display:none;width:100%;box-sizing:border-box;background:#111A2E;color:#FDE68A;border:1px solid #F59E0B;border-radius:8px;padding:6px;margin-bottom:6px;font-size:11px;">
          <div style="background:#0F172A;border:1px solid #1E293B;border-radius:8px;padding:6px;margin-bottom:6px;">
            <label style="display:flex;align-items:center;justify-content:space-between;font-size:10.5px;color:#CBD5E1;">
              <span><input type="checkbox" id="_b40_cap_on"> Human Delay (≤ 2s, ডিফল্ট OFF = তুফান)</span>
            </label>
            <div id="_b40_cap_row" style="display:none;gap:5px;margin-top:5px;">
              <input id="_b40_min_ms" type="number" min="20" max="2000" value="250" placeholder="Min ms" style="flex:1;background:#111A2E;color:#38BDF8;border:1px solid #263B59;border-radius:6px;padding:4px;font-size:10.5px;">
              <input id="_b40_max_ms" type="number" min="50" max="2000" value="1400" placeholder="Max ≤2000ms" style="flex:1;background:#111A2E;color:#10B981;border:1px solid #263B59;border-radius:6px;padding:4px;font-size:10.5px;">
            </div>
            <div style="display:flex;align-items:center;gap:6px;margin-top:5px;">
              <span style="font-size:10px;color:#94A3B8;">Opacity:</span>
              <input id="_b40_op" type="range" min="25" max="100" value="96" style="flex:1;height:14px;">
            </div>
          </div>
          <div style="display:flex;gap:6px;">
            <button id="_b40_go" style="flex:1;background:linear-gradient(135deg,#10B981,#00E5FF);color:#060B16;border:0;border-radius:8px;padding:8px;font-weight:900;font-size:12px;">🚀 তুফান শুরু করো</button>
            <button id="_b40_stp" style="background:#EF4444;color:#fff;border:0;border-radius:8px;padding:8px 12px;font-weight:900;font-size:12px;">⏹</button>
          </div>
          <div id="_b40_st" style="color:#00FF9D;font-size:10.5px;margin-top:6px;text-align:center;">⚡ Storm Engine Ready (0ms Delay)</div>
        </div>
      `;
      document.body.appendChild(box);
      makeDraggable(box, document.getElementById("_b40_drag"));
      makeDraggable(box, document.getElementById("_b40_mini"));
      document.getElementById("_b40_min_btn").onclick = () => toggleMinimize(true);
      document.getElementById("_b40_x").onclick = () => { stop(); box.style.display = "none"; };
      document.getElementById("_b40_stp").onclick = () => stop("⏹ বন্ধ করা হয়েছে");
      document.getElementById("_b40_cap_on").onchange = e => {
        useHumanCap = e.target.checked;
        document.getElementById("_b40_cap_row").style.display = useHumanCap ? "flex" : "none";
      };
      document.getElementById("_b40_op").oninput = e => {
        box.style.opacity = (parseInt(e.target.value, 10) / 100).toFixed(2);
      };
      box.querySelectorAll("._b40_p").forEach(b => b.onclick = () => document.getElementById("_b40_cnt").value = b.getAttribute("data-n"));
      document.getElementById("_b40_go").onclick = () => {
        target = Math.max(1, Math.min(1000, parseInt(document.getElementById("_b40_cnt").value, 10) || 50));
        keyword = document.getElementById("_b40_kw").value.trim();
        replyText = document.getElementById("_b40_rep").value.trim();
        useHumanCap = document.getElementById("_b40_cap_on").checked;
        minMs = Math.max(20, Math.min(2000, parseInt(document.getElementById("_b40_min_ms").value, 10) || 250));
        maxMs = Math.max(minMs, Math.min(2000, parseInt(document.getElementById("_b40_max_ms").value, 10) || 1400));
        done = 0; running = true;
        document.getElementById("_b40_st").textContent = `⚡ চলছে (0/${target})...`;
        updateMiniBadge();
        step();
      };
    }
    box.style.display = "";
    toggleMinimize(false);
    document.getElementById("_b40_rep").style.display = (action === "reply") ? "block" : "none";
    document.getElementById("_b40_ttl").textContent = "⚡ " + (title || "X Storm Runner");
  }

  setTimeout(() => {
    try {
      const a = document.querySelector('a[data-testid="AppTabBar_Profile_Link"]');
      if (a && window.B40Bridge) {
        const u = (a.getAttribute("href") || "").replace("/", "").trim();
        if (u && /^[A-Za-z0-9_]{1,15}$/.test(u)) window.B40Bridge.onUserDetected(u);
      }
      if (isLockedOrCaptcha() && window.B40Bridge) window.B40Bridge.onAccountSuspended();
    } catch (e) {}
  }, 1500);

  window.__b40Auto = { open, stop };
})();
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_AUTOMATOR_V4_JS

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_card_v4.js..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CARD_V4_JS' > "$ROOT/app/src/main/assets/x_card_v4.js"
(function() {
  if (window.__b40Card) { window.__b40Card.open(); return; }
  const R = /card:\/\/\d{15,22}/;
  let cardUri = "", armed = false, autoPin = false;
  const origStr = JSON.stringify;
  JSON.stringify = function(x) {
    if (armed && cardUri && x && x.variables && "tweet_text" in x.variables) {
      x.variables.card_uri = cardUri; armed = false;
      const s = document.getElementById("_b40c_st"); if (s) s.textContent = "✓ HOOKED: " + cardUri;
      if (window.B40Bridge) window.B40Bridge.awardPoints(30, "X Video Card Post");
    }
    return origStr.apply(this, arguments);
  };
  function scanCard() {
    let f = (document.body.innerHTML.match(R) || [])[0] || "";
    if (!f) {
      const seen = new WeakSet();
      function walkObj(o, dep) {
        if (f || !o || typeof o !== "object" || dep > 7 || seen.has(o)) return;
        seen.add(o);
        for (const k in o) {
          if (f) return;
          if (k === "return" || k === "_owner" || k === "stateNode") continue;
          try {
            const v = o[k];
            if (typeof v === "string") { const m = v.match(R); if (m) { f = m[0]; return; } }
            else if (v && typeof v === "object") walkObj(v, dep + 1);
          } catch (e) {}
        }
      }
      document.querySelectorAll("article,[data-testid='card.wrapper'],div").forEach(el => {
        if (f) return;
        for (const k in el) if (k.startsWith("__react")) walkObj(el[k], 0);
      });
    }
    return f;
  }
  function open() {
    let b = document.getElementById("_b40c_box");
    if (!b) {
      b = document.createElement("div"); b.id = "_b40c_box";
      b.style.cssText = "position:fixed;top:64px;left:50%;transform:translateX(-50%);z-index:2147483647;width:292px;background:linear-gradient(145deg,#2E1065,#0B1222);color:#F8FAFC;border:2px solid #00E5FF;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
      b.innerHTML = `
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:7px;">
          <b style="color:#00E5FF;font-size:13px;">🎬 X Video Card Post</b>
          <span id="_b40c_x" style="color:#EF4444;font-weight:900;cursor:pointer;padding:2px 7px;">✕</span>
        </div>
        <div style="display:flex;gap:5px;margin-bottom:6px;">
          <input id="_b40c_uri" placeholder="card://..." style="flex:1;background:#111A2E;color:#10B981;border:1px solid #38BDF8;border-radius:8px;padding:6px;font-size:11px;">
          <button id="_b40c_scan" style="background:#00E5FF;color:#060B16;border:0;border-radius:8px;padding:6px 10px;font-weight:900;">XRay</button>
        </div>
        <textarea id="_b40c_cap" placeholder="ক্যাপশন ({Watch|Full} clip 🔥)" style="width:100%;box-sizing:border-box;height:54px;background:#111A2E;color:#fff;border:1px solid #263B59;border-radius:8px;padding:6px;margin-bottom:6px;font-size:11.5px;"></textarea>
        <label style="display:block;margin-bottom:7px;color:#CBD5E1;font-size:11px;"><input type="checkbox" id="_b40c_pin"> পোস্টের পর অটো-পিন (Auto Pin)</label>
        <button id="_b40c_go" style="width:100%;background:linear-gradient(135deg,#10B981,#00E5FF);color:#060B16;border:0;border-radius:9px;padding:9px;font-weight:900;">🚀 AUTO CARD POST</button>
        <div id="_b40c_st" style="color:#F59E0B;font-size:10.5px;margin-top:6px;text-align:center;">XRay চেপে card:// ধরে পোস্ট করো</div>
      `;
      document.body.appendChild(b);
      document.getElementById("_b40c_x").onclick = () => b.style.display = "none";
      document.getElementById("_b40c_scan").onclick = () => {
        const m = scanCard();
        if (m) { cardUri = m; document.getElementById("_b40c_uri").value = m; document.getElementById("_b40c_st").textContent = "✓ পাওয়া গেছে: " + m; }
        else document.getElementById("_b40c_st").textContent = "⚠️ পেজে card:// পাওয়া যায়নি";
      };
      document.getElementById("_b40c_go").onclick = () => {
        cardUri = document.getElementById("_b40c_uri").value.trim();
        if (!R.test(cardUri)) { document.getElementById("_b40c_st").textContent = "✕ সঠিক card:// URI দাও!"; return; }
        let cap = document.getElementById("_b40c_cap").value.replace(/\{([^{}]+)\}/g, (_, g) => { const p = g.split("|"); return p[Math.floor(Math.random() * p.length)]; });
        armed = true; autoPin = document.getElementById("_b40c_pin").checked;
        b.style.display = "none";
        let tries = 0, iv = setInterval(() => {
          const tb = document.querySelector('[data-testid="tweetTextarea_0"],[role="textbox"]');
          if (tb) {
            clearInterval(iv); tb.focus();
            if (cap) document.execCommand("insertText", false, cap);
            setTimeout(() => {
              document.querySelector('[data-testid*="tweetButton"]')?.click();
              if (autoPin) setTimeout(() => { document.querySelector('[data-testid="caret"]')?.click(); setTimeout(() => [...document.querySelectorAll('[role="menuitem"]')].find(e => /Pin/i.test(e.textContent))?.click(), 450); }, 1600);
            }, 450);
          } else {
            if (tries === 0 || tries === 5) document.querySelector('[data-testid*="Tweet_Button"],a[href="/compose/post"]')?.click();
            if (++tries > 12) clearInterval(iv);
          }
        }, 250);
      };
    }
    b.style.display = "";
    const autoFound = scanCard();
    if (autoFound && !cardUri) { cardUri = autoFound; document.getElementById("_b40c_uri").value = autoFound; }
  }
  window.__b40Card = { open };
})();
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_CARD_V4_JS

mkdir -p "$ROOT/app/src/main/assets"
echo "🔧 [v2 Patch] Writing app/src/main/assets/x_sniffer_v4.js..."
cat << 'B40V2_EOF_APP_SRC_MAIN_ASSETS_X_SNIFFER_V4_JS' > "$ROOT/app/src/main/assets/x_sniffer_v4.js"
(function() {
  if (window.__b40Sniff) return;
  const mp4Map = new Map();

  function isMp4(u) {
    if (!u || typeof u !== "string" || !u.startsWith("http")) return false;
    const l = u.toLowerCase();
    if (l.includes(".m4s") || l.includes(".m3u8") || l.includes(".ts") || l.includes(".mpd") || l.includes("init.mp4") || l.includes("mp4a") || l.includes("byterange")) return false;
    return l.includes(".mp4") || l.includes(".webm");
  }
  function isVideoThumb(u) {
    if (!u || typeof u !== "string") return false;
    const l = u.toLowerCase();
    return l.includes("video_thumb") || l.includes("amplify_video") || l.includes("tweet_video");
  }
  function score(u) {
    const m = u.match(/\/(\d+)x(\d+)\//);
    return m ? parseInt(m[1], 10) * parseInt(m[2], 10) : 100000;
  }
  function top3(urls) {
    const out = [], seen = new Set();
    [...urls].filter(isMp4).sort((a, b) => score(b) - score(a)).forEach(u => {
      const c = u.replace(/\\\//g, "/").trim(), b = c.split("?")[0];
      if (!seen.has(b)) { seen.add(b); out.push(c); }
    });
    if (out.length === 0) return [];
    if (out.length === 1) return [out[0]];
    if (out.length === 2) return [out[0], out[1]];
    return [out[0], out[Math.floor(out.length / 2)], out[out.length - 1]];
  }
  function addTid(tid, u) {
    if (!isMp4(u) || !tid) return;
    const clean = u.replace(/\\\//g, "/").trim();
    if (!mp4Map.has(tid)) mp4Map.set(tid, new Set());
    mp4Map.get(tid).add(clean);
  }
  function walkJson(node, tid, vis, dep) {
    if (!node || typeof node !== "object" || dep > 14 || vis.has(node)) return;
    vis.add(node);
    if (Array.isArray(node)) { node.forEach(x => walkJson(x, tid, vis, dep + 1)); return; }
    const nextTid = (typeof node.rest_id === "string" && /^\d{15,22}$/.test(node.rest_id)) ? node.rest_id :
                    (typeof node.id_str === "string" && /^\d{15,22}$/.test(node.id_str)) ? node.id_str : tid;
    if (node.video_info && Array.isArray(node.video_info.variants)) {
      node.video_info.variants.forEach(v => { if (v && v.url) addTid(nextTid, v.url); });
    }
    for (const k in node) {
      try {
        const val = node[k];
        if (typeof val === "string" && val.includes("video.twimg.com")) {
          (val.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => addTid(nextTid, u));
        } else if (val && typeof val === "object") {
          walkJson(val, nextTid, vis, dep + 1);
        }
      } catch (e) {}
    }
  }

  const _of = window.fetch;
  window.fetch = function(u, o) {
    return _of.apply(this, arguments).then(r => {
      try {
        const s = typeof u === "string" ? u : (u && u.url ? u.url : "");
        if (s.includes("graphql") || s.includes("Tweet") || s.includes("Timeline") || s.includes("cards") || s.includes("adaptive")) {
          r.clone().json().then(j => walkJson(j, "", new WeakSet(), 0)).catch(() => {});
        }
      } catch (e) {}
      return r;
    });
  };

  const _xo = XMLHttpRequest.prototype.open, _xs = XMLHttpRequest.prototype.send;
  XMLHttpRequest.prototype.open = function(m, u) { this.__b40u = u; return _xo.apply(this, arguments); };
  XMLHttpRequest.prototype.send = function() {
    this.addEventListener("load", function() {
      try {
        if (this.responseText && this.responseText.includes("video.twimg.com")) {
          const j = JSON.parse(this.responseText);
          walkJson(j, "", new WeakSet(), 0);
        }
      } catch (e) {}
    });
    return _xs.apply(this, arguments);
  };

  function extractFromScopedFiber(scopeEl) {
    const found = [];
    if (!scopeEl) return found;
    const vis = new WeakSet();
    function walkFiber(obj, dep) {
      if (!obj || typeof obj !== "object" || dep > 14 || vis.has(obj)) return;
      vis.add(obj);
      if (Array.isArray(obj)) {
        for (let i = 0; i < Math.min(obj.length, 25); i++) walkFiber(obj[i], dep + 1);
        return;
      }
      if (obj.video_info && Array.isArray(obj.video_info.variants)) {
        obj.video_info.variants.forEach(v => { if (v && v.url && isMp4(v.url)) found.push(v.url); });
      }
      if (Array.isArray(obj.variants)) {
        obj.variants.forEach(v => { if (v && v.url && isMp4(v.url)) found.push(v.url); });
      }
      for (const k in obj) {
        if (k === "return" || k === "_owner" || k === "stateNode" || k === "alternate" || k === "sibling") continue;
        try {
          const val = obj[k];
          if (typeof val === "string" && val.includes("video.twimg.com")) {
            (val.match(/https?:\\?\/\\?\/video\.twimg\.com[^"'\s\\]+\.mp4[^"'\s\\]*/gi) || []).forEach(u => found.push(u));
          } else if (val && typeof val === "object") {
            walkFiber(val, dep + 1);
          }
        } catch (e) {}
      }
    }
    const nodes = [scopeEl, ...scopeEl.querySelectorAll("video,[data-testid='videoPlayer'],[data-testid='card.wrapper'],[data-testid='tweetPhoto'],div")].slice(0, 40);
    for (const el of nodes) {
      for (const k in el) {
        if (k.startsWith("__reactProps") || k.startsWith("__reactFiber")) walkFiber(el[k], 0);
      }
    }
    return found;
  }

  function getTid(art) {
    if (art) {
      for (const a of art.querySelectorAll('a[href*="/status/"]')) {
        const m = (a.getAttribute("href") || "").match(/\/status\/(\d{15,22})/);
        if (m) return m[1];
      }
    }
    return (location.href.match(/\/status\/(\d{15,22})/) || [])[1] || "";
  }

  function collectVideoForArticle(art, vid) {
    const arr = [];
    const scope = art || (vid ? vid.closest("div") : null);
    if (vid && isMp4(vid.currentSrc || vid.src)) arr.push(vid.currentSrc || vid.src);
    if (vid) vid.querySelectorAll("source").forEach(s => { if (isMp4(s.src)) arr.push(s.src); });
    const tid = getTid(art);
    if (tid && mp4Map.has(tid)) mp4Map.get(tid).forEach(u => arr.push(u));
    if (scope) extractFromScopedFiber(scope).forEach(u => arr.push(u));
    return top3(arr);
  }

  function openSheet(items, mediaType) {
    const old = document.getElementById("_b40_dl"); if (old) old.remove();
    const m = document.createElement("div"); m.id = "_b40_dl";
    m.style.cssText = "position:fixed;left:50%;bottom:68px;transform:translateX(-50%);z-index:2147483647;width:308px;background:#0B1222;color:#F8FAFC;border:1.8px solid #10B981;border-radius:16px;padding:12px;box-shadow:0 16px 40px rgba(0,0,0,0.96);font-family:system-ui,sans-serif;font-size:11.5px;";
    m.innerHTML = '<div style="display:flex;justify-content:space-between;margin-bottom:8px;"><b style="color:#10B981;">📥 Direct Media (' + (mediaType || 'Video') + ')</b><span id="_b40_dx" style="color:#EF4444;font-weight:900;cursor:pointer;padding:2px 6px;">✕</span></div><div id="_b40_db"></div>';
    document.body.appendChild(m);
    document.getElementById("_b40_dx").onclick = () => m.remove();
    const db = document.getElementById("_b40_db");
    if (!items.length) {
      db.innerHTML = "<div style='color:#FDA4AF;'>⚠️ এই পোস্টের ভিডিও স্ট্রিম এখনো লোড হয়নি — ভিডিওটি ১ সেকেন্ড প্লে করে আবার চাপো!</div>";
      return;
    }
    const tiers = ["🔥 HIGH HD", "⚡ MEDIUM SD", "📦 LOW SAVER"];
    items.slice(0, 3).forEach((u, i) => {
      const res = (u.match(/\/(\d+x\d+)\//) || [])[1] || "";
      const card = document.createElement("div"); card.style.cssText = "background:#162136;border:1px solid #2C4369;border-radius:10px;padding:8px;margin-bottom:7px;";
      const lbl = document.createElement("div"); lbl.textContent = tiers[i] + (res ? " [" + res + "]" : "") + " • Clean"; lbl.style.cssText = "font-size:11px;font-weight:700;margin-bottom:6px;color:#E2E8F0;";
      const row = document.createElement("div"); row.style.cssText = "display:flex;gap:5px;";
      const bPl = document.createElement("button"); bPl.textContent = "▶ নতুন ট্যাব"; bPl.style.cssText = "background:#00E5FF;color:#060B16;border:0;border-radius:7px;padding:6px 9px;font-weight:900;font-size:10.5px;";
      bPl.onclick = () => {
        if (window.B40Bridge && window.B40Bridge.openInNewTab) window.B40Bridge.openInNewTab(u);
        else window.open(u, "_blank");
        m.remove();
      };
      const bCp = document.createElement("button"); bCp.textContent = "📋 লিংক"; bCp.style.cssText = "flex:1;background:#F59E0B;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bCp.onclick = () => { if (window.B40Bridge) window.B40Bridge.copyText("Media URL", u); m.remove(); };
      const bDl = document.createElement("button"); bDl.textContent = "📥 সেভ"; bDl.style.cssText = "flex:1;background:#10B981;color:#060B16;border:0;border-radius:7px;padding:6px;font-weight:900;font-size:10.5px;";
      bDl.onclick = () => { if (window.B40Bridge) window.B40Bridge.downloadUrl(u); m.remove(); };
      row.appendChild(bPl); row.appendChild(bCp); row.appendChild(bDl); card.appendChild(lbl); card.appendChild(row); db.appendChild(card);
    });
  }

  function scanCurrent() {
    const cy = window.innerHeight / 2;
    const arts = [...document.querySelectorAll("article")];
    const art = arts.find(a => { const r = a.getBoundingClientRect(); return r.top <= cy && r.bottom >= cy; }) || arts[0];
    if (!art) { openSheet([], "Video"); return; }

    const vid = art.querySelector("video");
    const hasVideoBox = vid || art.querySelector('[data-testid="videoPlayer"],[data-testid="videoComponent"]');
    if (hasVideoBox) {
      const items = collectVideoForArticle(art, vid);
      openSheet(items, "Video");
      return;
    }

    const im = art.querySelector('img[src*="pbs.twimg.com/media"]');
    if (im && im.src && !isVideoThumb(im.src)) {
      const orig = im.src.replace(/name=[a-z0-9_]+/i, "name=orig");
      openSheet([orig, orig.replace("name=orig", "name=large"), orig.replace("name=orig", "name=small")], "Image");
      return;
    }
    openSheet([], "Video");
  }

  document.addEventListener("contextmenu", e => {
    const t = e.target; if (!t || !window.B40Bridge) return;
    if (t.closest && t.closest('[data-testid="tweetText"],input,textarea,[role="textbox"],p,h1,h2,h3')) return;
    if (window.getSelection && String(window.getSelection()).trim().length > 0) return;

    const art = t.closest ? t.closest("article") : null;
    const vBox = t.tagName === "VIDEO" ? t : (t.closest ? t.closest("[data-testid='videoPlayer'],[data-testid='videoComponent'],[data-testid='card.wrapper'],video") : null);
    const isImg = t.tagName === "IMG";
    const imgIsVideoPoster = isImg && (isVideoThumb(t.src) || Boolean(vBox));

    if (vBox || imgIsVideoPoster) {
      const vid = vBox ? (vBox.tagName === "VIDEO" ? vBox : vBox.querySelector("video")) : (art ? art.querySelector("video") : null);
      const items = collectVideoForArticle(art, vid);
      if (!items.length) return;
      e.preventDefault();
      openSheet(items, "Video");
      return;
    }

    if (isImg && t.src && t.src.startsWith("http") && !t.src.includes("emoji") && !isVideoThumb(t.src)) {
      e.preventDefault();
      const orig = t.src.includes("pbs.twimg.com") ? t.src.replace(/name=[a-z0-9_]+/i, "name=orig") : t.src;
      const items = t.src.includes("pbs.twimg.com") ? [orig, orig.replace("name=orig", "name=large"), orig.replace("name=orig", "name=small")] : [orig];
      openSheet(items, "Image");
    }
  }, true);

  window.__b40Sniff = { openSheet, scanCurrent };
})();
B40V2_EOF_APP_SRC_MAIN_ASSETS_X_SNIFFER_V4_JS

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/RefreshRateHelper.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_REFRESHRATEHELPER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/RefreshRateHelper.java"
package com.rafi.browser40;

import android.app.Activity;
import android.os.Build;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

public class RefreshRateHelper {
    public static int forceMaxRefreshRate(Activity act) {
        int bestHz = 60;
        if (act == null) return bestHz;
        try {
            Window w = act.getWindow();
            if (w == null) return bestHz;
            w.setFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);
            if (Build.VERSION.SDK_INT >= 23) {
                Display d = (Build.VERSION.SDK_INT >= 30) ? act.getDisplay() : act.getWindowManager().getDefaultDisplay();
                if (d != null) {
                    Display.Mode[] modes = d.getSupportedModes();
                    Display.Mode best = d.getMode();
                    for (Display.Mode m : modes) {
                        if (m.getRefreshRate() > best.getRefreshRate()) best = m;
                    }
                    WindowManager.LayoutParams lp = w.getAttributes();
                    lp.preferredDisplayModeId = best.getModeId();
                    lp.preferredRefreshRate = Math.max(120.0f, best.getRefreshRate());
                    w.setAttributes(lp);
                    bestHz = Math.round(best.getRefreshRate());
                }
            }
        } catch (Throwable ignored) {}
        return bestHz;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_REFRESHRATEHELPER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/FingerprintMatrixEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FINGERPRINTMATRIXENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/FingerprintMatrixEngine.java"
package com.rafi.browser40;

import org.json.JSONObject;
import java.security.MessageDigest;
import java.util.Random;

public class FingerprintMatrixEngine {

    private static final String[] CHROME_BUILDS = {
        "134.0.6998.135", "134.0.6998.166", "135.0.7049.79", "135.0.7049.111",
        "136.0.7103.60",  "136.0.7103.125", "137.0.7151.40", "137.0.7151.89",
        "138.0.7204.35",  "138.0.7204.63",  "139.0.7258.24", "139.0.7258.52"
    };
    private static final String[] ANDROID_VERS = { "13", "14", "15" };

    private static final String[][] REAL_DEVICES = {
        {"SM-S938B", "Samsung Galaxy S25 Ultra", "Qualcomm", "Adreno (TM) 830", "8", "12"},
        {"SM-S928B", "Samsung Galaxy S24 Ultra", "Qualcomm", "Adreno (TM) 750", "8", "12"},
        {"SM-S921B", "Samsung Galaxy S24", "ARM", "Xclipse 940", "8", "8"},
        {"SM-A556E", "Samsung Galaxy A55 5G", "ARM", "Xclipse 530", "8", "8"},
        {"SM-A356E", "Samsung Galaxy A35 5G", "ARM", "Mali-G68 MP5", "8", "8"},
        {"Pixel 9 Pro", "Google Pixel 9 Pro", "ARM", "Mali-G715 MC7", "8", "16"},
        {"Pixel 9", "Google Pixel 9", "ARM", "Mali-G715 MC7", "8", "12"},
        {"Pixel 8a", "Google Pixel 8a", "ARM", "Mali-G715", "8", "8"},
        {"24117RN76G", "Redmi Note 14", "ARM", "Mali-G57 MC2", "8", "8"},
        {"24090RA29G", "Redmi Note 14 Pro", "ARM", "Mali-G615 MC2", "8", "8"},
        {"23127PN0CG", "Xiaomi 14", "Qualcomm", "Adreno (TM) 750", "8", "12"},
        {"2311DRK48G", "POCO X6 Pro", "ARM", "Mali-G615 MC6", "8", "12"},
        {"CPH2581", "OnePlus 12", "Qualcomm", "Adreno (TM) 750", "8", "12"},
        {"CPH2609", "OnePlus Nord 4", "Qualcomm", "Adreno (TM) 732", "8", "8"},
        {"RMX3851", "Realme GT 6", "Qualcomm", "Adreno (TM) 735", "8", "12"},
        {"V2348", "Vivo V40 5G", "Qualcomm", "Adreno (TM) 720", "8", "8"},
        {"A142", "Nothing Phone (2a)", "ARM", "Mali-G610 MC4", "8", "8"},
        {"motorola edge 50 pro", "Motorola Edge 50 Pro", "Qualcomm", "Adreno (TM) 720", "8", "12"}
    };

    private static long sha256Seed(String key) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest((key == null ? "b40" : key).getBytes("UTF-8"));
            long v = 0;
            for (int i = 0; i < 8; i++) v = (v << 8) | (d[i] & 0xFFL);
            return Math.abs(v);
        } catch (Exception e) { return Math.abs((key == null ? "b40" : key).hashCode()); }
    }

    public static JSONObject buildIdentity(String profileId) {
        return buildIdentityFromSeed(sha256Seed(profileId + "_" + System.nanoTime()));
    }

    public static JSONObject buildDeterministicIdentity(String profileId) {
        return buildIdentityFromSeed(sha256Seed(profileId));
    }

    private static JSONObject buildIdentityFromSeed(long seed) {
        String[] d = REAL_DEVICES[(int) (seed % REAL_DEVICES.length)];
        String chrome = CHROME_BUILDS[(int) ((seed / 7) % CHROME_BUILDS.length)];
        String andVer = ANDROID_VERS[(int) ((seed / 23) % ANDROID_VERS.length)];
        boolean reducedUa = ((seed / 31) % 10) < 6;
        String ua = "Mozilla/5.0 (Linux; Android " + andVer + "; " + (reducedUa ? "K" : d[0]) + ") AppleWebKit/537.36 (KHTML, like Gecko) Chrome/" + chrome + " Mobile Safari/537.36";

        JSONObject fp = new JSONObject();
        try {
            fp.put("device_name", d[1]); fp.put("model", d[0]); fp.put("vendor", d[2]); fp.put("renderer", d[3]);
            fp.put("cores", Integer.parseInt(d[4])); fp.put("ram", Integer.parseInt(d[5]));
            fp.put("chrome", chrome.split("\\.")[0]); fp.put("android", andVer); fp.put("ua", ua);
        } catch (Exception ignored) {}
        return fp;
    }

    public static String generateValidatedMobileUA() {
        Random r = new Random();
        for (int i = 0; i < 5; i++) {
            String ua = buildIdentityFromSeed(Math.abs(r.nextLong())).optString("ua", "");
            if (isAuthenticUA(ua)) return ua;
        }
        return "Mozilla/5.0 (Linux; Android 14; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/138.0.7204.63 Mobile Safari/537.36";
    }

    public static boolean isAuthenticUA(String ua) {
        if (ua == null || ua.length() < 60) return false;
        if (ua.contains("; wv)") || ua.contains("Version/4.0")) return false;
        return ua.contains("Chrome/13") && (ua.contains("Android 13") || ua.contains("Android 14") || ua.contains("Android 15"));
    }

    public static String getSelfAuditSummary(JSONObject profile) {
        String ua = profile != null ? profile.optString("ua", "") : "";
        boolean ok = isAuthenticUA(ua);
        return (ok ? "✅ 100% Real Latest Chrome UA Verified" : "⚠️ Old/Invalid UA — Rotate Now")
            + "\n• WebView '; wv)' Leak: " + (ua.contains("; wv)") ? "❌ FOUND" : "✅ CLEAN")
            + "\n• Device: " + (profile != null ? profile.optString("device_name", "Real Android") : "Real Android")
            + "\n• Matrix Space: 100,000,000+ Unique Hardware Seeds";
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_FINGERPRINTMATRIXENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CromiteBridge.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CROMITEBRIDGE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CromiteBridge.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.webkit.WebView;
import androidx.browser.customtabs.CustomTabsIntent;

public class CromiteBridge {
    public static final String PKG_CROMITE = "org.cromite.cromite";
    public static final String PKG_CROMITE_WV = "org.cromite.webview";
    public static final String OFFICIAL_RELEASES = "https://github.com/uazo/cromite/releases";

    public static boolean isCromiteBrowserInstalled(Context c) { return isPkg(c, PKG_CROMITE); }
    public static boolean isCromiteWebViewInstalled(Context c) { return isPkg(c, PKG_CROMITE_WV); }

    private static boolean isPkg(Context c, String pkg) {
        try { c.getPackageManager().getPackageInfo(pkg, 0); return true; }
        catch (Exception e) { return false; }
    }

    public static String getActiveWebViewEngineInfo(Context c) {
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                PackageInfo pi = WebView.getCurrentWebViewPackage();
                if (pi != null) {
                    boolean cr = pi.packageName != null && pi.packageName.toLowerCase().contains("cromite");
                    return (cr ? "🛡️ CROMITE WEBVIEW ACTIVE: " : "⚡ Hardened Chromium: ") + pi.packageName + " (" + pi.versionName + ")";
                }
            }
        } catch (Throwable ignored) {}
        return "⚡ Hardened Isolated Chromium Core";
    }

    public static boolean openInCromiteCustomTab(Context c, String url) {
        if (!isCromiteBrowserInstalled(c)) return false;
        try {
            CustomTabsIntent cti = new CustomTabsIntent.Builder().setShowTitle(true).build();
            cti.intent.setPackage(PKG_CROMITE);
            cti.intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            cti.launchUrl(c, Uri.parse(url == null || url.isEmpty() ? "https://x.com/home" : url));
            return true;
        } catch (Exception e) { return false; }
    }

    public static void openOfficialCromiteDownload(Context c) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(OFFICIAL_RELEASES));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Exception ignored) {}
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CROMITEBRIDGE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CredentialParser.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CREDENTIALPARSER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CredentialParser.java"
package com.rafi.browser40;

import org.json.JSONObject;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CredentialParser {

    public static class Parsed {
        public String user = "";
        public String pass = "";
        public String email = "";
        public String authToken = "";
        public String ct0 = "";
        public String cookieHeader = "";
    }

    private static final Pattern AUTH_KV = Pattern.compile("auth_token=([A-Za-z0-9_-]{24,80})");
    private static final Pattern CT0_KV  = Pattern.compile("ct0=([A-Za-z0-9_-]{24,200})");
    private static final Pattern HEX_TOK = Pattern.compile("\\b([a-fA-F0-9]{32,48})\\b");

    public static Parsed parseLine(String raw) {
        Parsed out = new Parsed();
        if (raw == null || raw.trim().isEmpty()) return out;
        String s = raw.trim();

        if (s.startsWith("[")) {
            out.cookieHeader = s;
            Matcher m = Pattern.compile("\"name\"\\s*:\\s*\"auth_token\"[^}]*\"value\"\\s*:\\s*\"([^\"]+)\"").matcher(s);
            if (m.find()) out.authToken = m.group(1).trim();
            Matcher mc = Pattern.compile("\"name\"\\s*:\\s*\"ct0\"[^}]*\"value\"\\s*:\\s*\"([^\"]+)\"").matcher(s);
            if (mc.find()) out.ct0 = mc.group(1).trim();
            return out;
        }

        if (s.contains("\t") && s.split("\t").length >= 7) {
            String[] cols = s.split("\t");
            if ("auth_token".equals(cols[5].trim())) {
                out.authToken = cols[6].trim();
                out.cookieHeader = "auth_token=" + out.authToken + ";";
                return out;
            }
        }

        Matcher mkv = AUTH_KV.matcher(s);
        if (mkv.find()) {
            out.authToken = mkv.group(1).trim();
            Matcher mct = CT0_KV.matcher(s);
            if (mct.find()) out.ct0 = mct.group(1).trim();
            out.cookieHeader = s.endsWith(";") ? s : (s + ";");
            return out;
        }

        if (s.contains(":") || s.contains("|") || s.contains("\t")) {
            String[] parts = s.split("[:|\\t]+");
            if (parts.length == 3) {
                out.user = parts[0].trim().replace("@", "");
                out.pass = parts[1].trim();
                out.authToken = parts[2].trim().replace("auth_token=", "").replace(";", "");
            } else {
                for (int i = 0; i < parts.length; i++) {
                    String p = parts[i].trim();
                    if (p.isEmpty()) continue;
                    if (p.contains("@") && p.contains(".") && out.email.isEmpty()) out.email = p;
                    else if ((p.matches("^[a-fA-F0-9]{32,48}$") || p.startsWith("auth_token=")) && out.authToken.isEmpty()) {
                        out.authToken = p.replace("auth_token=", "").replace(";", "").trim();
                    } else if (i == 0 && out.user.isEmpty()) out.user = p.replace("@", "");
                    else if (out.pass.isEmpty()) out.pass = p;
                    else if (out.authToken.isEmpty() && p.matches("^[A-Za-z0-9_-]{28,64}$")) out.authToken = p;
                }
            }
            if (!out.authToken.isEmpty()) out.cookieHeader = "auth_token=" + out.authToken + ";";
            return out;
        }

        String stripped = s.replace(";", "").replace("\"", "").trim();
        if (stripped.matches("^[A-Za-z0-9_-]{28,64}$")) {
            out.authToken = stripped;
            out.cookieHeader = "auth_token=" + stripped + ";";
            return out;
        }

        Matcher mh = HEX_TOK.matcher(s);
        if (mh.find()) {
            out.authToken = mh.group(1);
            out.cookieHeader = "auth_token=" + out.authToken + ";";
        }
        return out;
    }

    public static void applyToProfile(JSONObject profile, Parsed p) {
        if (profile == null || p == null) return;
        try {
            if (!p.user.isEmpty()) profile.put("x_user", p.user);
            if (!p.pass.isEmpty()) profile.put("x_pass", p.pass);
            if (!p.email.isEmpty()) profile.put("x_email", p.email);
            if (!p.authToken.isEmpty()) {
                profile.put("auth_token", p.authToken);
                profile.put("cookies_header", p.cookieHeader.isEmpty() ? ("auth_token=" + p.authToken + ";") : p.cookieHeader);
            } else if (!p.cookieHeader.isEmpty()) {
                profile.put("cookies_header", p.cookieHeader);
            }
        } catch (Exception ignored) {}
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CREDENTIALPARSER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/AccountCheckerEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_ACCOUNTCHECKERENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/AccountCheckerEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Map;

public class AccountCheckerEngine {
    private static final String X_BEARER = "Bearer AAAAAAAAAAAAAAAAAAAAANRILgAAAAAAnNwIzUejRCOuH5E6I8xnZz4puTs%3D1Zv7ttfk8LF81IUq16cHjhLTvJu4FA33AGWWjCpTnA";

    public static class Result {
        public String status = "CHECK";
        public String username = "";
    }

    public static String checkPublicUserSafe(String username) {
        String u = username == null ? "" : username.trim().replace("@", "");
        if (u.isEmpty() || !u.matches("^[A-Za-z0-9_]{1,15}$")) return "CHECK";
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("https://api.fxtwitter.com/" + u).openConnection();
            c.setRequestProperty("User-Agent", "Mozilla/5.0 (compatible; Browser40Check/4.0)");
            c.setConnectTimeout(5500); c.setReadTimeout(5500);
            int code = c.getResponseCode();
            if (code == 404 || code == 403 || code == 410) return "SUSPENDED";
            if (code == 200) {
                JSONObject j = new JSONObject(readSafe(c.getInputStream()));
                JSONObject usr = j.optJSONObject("user");
                if (j.optInt("code", 0) == 200 && usr != null && usr.optString("screen_name", "").equalsIgnoreCase(u)) return "LIVE";
                return "SUSPENDED";
            }
        } catch (Exception ignored) {}
        return "CHECK";
    }

    public static Result checkSingleTokenSafe(String authToken, String username) {
        Result res = new Result();
        String tok = authToken == null ? "" : authToken.replace("auth_token=", "").replace(";", "").trim();
        String u = username == null ? "" : username.trim().replace("@", "");

        if (!tok.isEmpty()) {
            try {
                String ct0 = "";
                HttpURLConnection c1 = (HttpURLConnection) new URL("https://x.com/i/api/1.1/account/settings.json").openConnection();
                c1.setRequestProperty("User-Agent", FingerprintMatrixEngine.generateValidatedMobileUA());
                c1.setRequestProperty("Authorization", X_BEARER);
                c1.setRequestProperty("Cookie", "auth_token=" + tok);
                c1.setConnectTimeout(6000); c1.setReadTimeout(6000);
                c1.getResponseCode();
                Map<String, List<String>> hdrs = c1.getHeaderFields();
                if (hdrs != null) {
                    for (Map.Entry<String, List<String>> en : hdrs.entrySet()) {
                        if (en.getKey() != null && en.getKey().equalsIgnoreCase("Set-Cookie")) {
                            for (String sc : en.getValue()) {
                                if (sc.startsWith("ct0=")) { ct0 = sc.substring(4).split(";")[0].trim(); break; }
                            }
                        }
                    }
                }
                if (!ct0.isEmpty()) {
                    HttpURLConnection c2 = (HttpURLConnection) new URL("https://x.com/i/api/1.1/account/settings.json").openConnection();
                    c2.setRequestProperty("User-Agent", FingerprintMatrixEngine.generateValidatedMobileUA());
                    c2.setRequestProperty("Authorization", X_BEARER);
                    c2.setRequestProperty("x-csrf-token", ct0);
                    c2.setRequestProperty("x-twitter-active-user", "yes");
                    c2.setRequestProperty("x-twitter-auth-type", "OAuth2Session");
                    c2.setRequestProperty("Cookie", "auth_token=" + tok + "; ct0=" + ct0);
                    c2.setConnectTimeout(6000); c2.setReadTimeout(6000);
                    int code = c2.getResponseCode();
                    String body = readSafe(code >= 400 ? c2.getErrorStream() : c2.getInputStream());
                    if (code == 200 && body.contains("screen_name")) {
                        String sn = new JSONObject(body).optString("screen_name", "").trim();
                        if (!sn.isEmpty()) {
                            res.username = sn;
                            res.status = "SUSPENDED".equals(checkPublicUserSafe(sn)) ? "SUSPENDED" : "LIVE";
                            return res;
                        }
                    } else if (code == 401 || code == 403 || body.contains("\"code\":64") || body.contains("\"code\":326") || body.toLowerCase().contains("suspended")) {
                        res.status = "SUSPENDED";
                        return res;
                    }
                }
            } catch (Exception ignored) {}
        }

        if (!u.isEmpty()) {
            res.username = u;
            res.status = checkPublicUserSafe(u);
        }
        return res;
    }

    public static String fetchLiveIpAndLog(Context ctx) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL("http://ip-api.com/json/?fields=status,country,city,query,isp,mobile,proxy").openConnection();
            c.setConnectTimeout(6000); c.setReadTimeout(6000);
            JSONObject j = new JSONObject(readSafe(c.getInputStream()));
            if ("success".equalsIgnoreCase(j.optString("status"))) {
                String ip = j.optString("query");
                SharedPreferences sp = ctx.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
                String prev = sp.getString("last_ip", "");
                String warn = prev.isEmpty() ? "🆕 প্রথম IP রেকর্ড হয়েছে" : (prev.equals(ip) ? "⚠️ সতর্কতা: আগের একই IP (" + ip + ") — Airplane Mode ON/OFF দাও!" : "✅ ফ্রেশ নতুন IP (" + prev + " → " + ip + ")");
                sp.edit().putString("last_ip", ip).apply();
                try {
                    JSONArray arr = new JSONArray(sp.getString("ip_hist_30", "[]"));
                    JSONArray next = new JSONArray();
                    next.put(ProfileDatabase.bdTime() + " • " + ip + " (" + j.optString("city") + ")");
                    for (int i = 0; i < Math.min(arr.length(), 29); i++) next.put(arr.get(i));
                    sp.edit().putString("ip_hist_30", next.toString()).apply();
                } catch (Exception ignored) {}
                return "📡 Live IP: " + ip
                    + "\n🌍 Location: " + j.optString("city") + ", " + j.optString("country")
                    + "\n📶 ISP: " + j.optString("isp")
                    + "\n📱 Mobile Carrier: " + (j.optBoolean("mobile") ? "✅ YES (Best for X!)" : "Wi-Fi/Broadband")
                    + "\n🛡️ Flagged Proxy: " + (j.optBoolean("proxy") ? "⚠️ YES" : "✅ NO (Clean)")
                    + "\n\n" + warn;
            }
        } catch (Exception e) { return "⚠️ IP চেক এরর: " + e.getMessage(); }
        return "⚠️ IP লোড হয়নি";
    }

    private static String readSafe(InputStream is) {
        if (is == null) return "";
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_ACCOUNTCHECKERENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CleanDownloader.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CLEANDOWNLOADER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CleanDownloader.java"
package com.rafi.browser40;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaScannerConnection;
import android.os.Build;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;

public class CleanDownloader {
    private static final String CH_ID = "browser40_dl_ch";

    private static File resolveDownloadDir() {
        File dl = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Browser_4.0");
        if (!dl.exists()) dl.mkdirs();
        return dl;
    }

    private static void notifyUser(Context c, int id, String title, String msg, boolean ongoing) {
        try {
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(new NotificationChannel(CH_ID, "Browser 4.0 Downloads", NotificationManager.IMPORTANCE_HIGH));
            Notification.Builder b = (Build.VERSION.SDK_INT >= 26) ? new Notification.Builder(c, CH_ID) : new Notification.Builder(c);
            b.setSmallIcon(android.R.drawable.stat_sys_download_done)
             .setContentTitle(title).setContentText(msg).setOngoing(ongoing).setAutoCancel(!ongoing);
            nm.notify(id, b.build());
        } catch (Throwable ignored) {}
    }

    public static String startCleanDownload(final Context c, final String urlStr, final String mime, final String ua) {
        if (urlStr == null || !urlStr.startsWith("http")) return "⚠️ ভুল ডাউনলোড লিংক!";
        String low = urlStr.toLowerCase();
        final boolean isMp4 = low.contains(".mp4") || low.contains("video.twimg.com");
        final boolean isImg = !isMp4 && (low.contains(".jpg") || low.contains(".jpeg") || low.contains(".png") || low.contains(".webp") || low.contains("pbs.twimg.com"));
        String fn = URLUtil.guessFileName(urlStr, null, isMp4 ? "video/mp4" : (isImg ? "image/jpeg" : mime));
        if (isMp4 && !fn.toLowerCase().endsWith(".mp4")) fn = "Clean_MP4_" + System.currentTimeMillis() + ".mp4";
        if (isImg && !fn.toLowerCase().endsWith(".jpg") && !fn.toLowerCase().endsWith(".png")) fn = "Clean_HD_" + System.currentTimeMillis() + ".jpg";
        final String safeName = fn.replaceAll("[^a-zA-Z0-9._-]", "_");
        final int nid = (int) (System.currentTimeMillis() % 100000);

        notifyUser(c, nid, "📥 ডাউনলোড হচ্ছে (Download/Browser_4.0)", safeName, true);
        DailyPointsEngine.award(c, 10, "Media Download");

        new Thread(() -> {
            try {
                File dir = resolveDownloadDir();
                File out = new File(dir, safeName);
                HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(15000); conn.setReadTimeout(35000);
                String ck = CookieManager.getInstance().getCookie(urlStr);
                if (ck != null && !ck.isEmpty()) conn.setRequestProperty("Cookie", ck);
                if (ua != null && !ua.isEmpty()) conn.setRequestProperty("User-Agent", ua);

                InputStream is = new BufferedInputStream(conn.getInputStream(), 65536);
                if (isImg) {
                    Bitmap bmp = BitmapFactory.decodeStream(is); is.close();
                    if (bmp != null) {
                        FileOutputStream fos = new FileOutputStream(out);
                        bmp.compress(Bitmap.CompressFormat.JPEG, 94, fos);
                        fos.flush(); fos.close(); bmp.recycle();
                    } else { notifyUser(c, nid, "❌ ডাউনলোড ব্যর্থ", safeName, false); return; }
                } else {
                    FileOutputStream fos = new FileOutputStream(out);
                    byte[] buf = new byte[65536]; int n;
                    while ((n = is.read(buf)) > 0) fos.write(buf, 0, n);
                    is.close();
                    if (isMp4) {
                        byte[] atom = new byte[16];
                        atom[3] = 16; atom[4] = 'f'; atom[5] = 'r'; atom[6] = 'e'; atom[7] = 'e';
                        byte[] rnd = new byte[8]; new Random().nextBytes(rnd);
                        System.arraycopy(rnd, 0, atom, 8, 8);
                        fos.write(atom);
                    }
                    fos.flush(); fos.close();
                }
                MediaScannerConnection.scanFile(c, new String[]{ out.getAbsolutePath() }, null, null);
                notifyUser(c, nid, "✅ ডাউনলোড সম্পন্ন (Download/Browser_4.0)", safeName, false);
            } catch (Exception e) {
                notifyUser(c, nid, "❌ ডাউনলোড এরর", e.getMessage() == null ? "Failed" : e.getMessage(), false);
            }
        }).start();
        return "📥 Download/Browser_4.0 ফোল্ডারে সেভ হচ্ছে: " + safeName;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_CLEANDOWNLOADER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/StealthJsBuilder.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_STEALTHJSBUILDER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/StealthJsBuilder.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;

public class StealthJsBuilder {
    public static String buildStealth(Context c, JSONObject profile) {
        boolean fullMask = ConfigStore.isFullMasking(c);
        boolean blockWebRtc = ConfigStore.isWebRtcBlock(c);
        StringBuilder sb = new StringBuilder();
        sb.append("(function(){if(window.__b40St)return;window.__b40St=1;try{");
        sb.append("if(navigator.webdriver===true){Object.defineProperty(Navigator.prototype,'webdriver',{get:()=>false,configurable:true});}");
        if (blockWebRtc) {
            sb.append("if(window.RTCPeerConnection){window.RTCPeerConnection=function(){throw new DOMException('NotAllowedError');};}");
            sb.append("if(window.webkitRTCPeerConnection){window.webkitRTCPeerConnection=window.RTCPeerConnection;}");
        }
        if (fullMask && profile != null) {
            JSONObject fp = FingerprintMatrixEngine.buildDeterministicIdentity(profile.optString("id", "b40"));
            String vendor = fp.optString("vendor", "Qualcomm").replace("'", "");
            String renderer = fp.optString("renderer", "Adreno (TM) 750").replace("'", "");
            int cores = fp.optInt("cores", 8);
            int ram = fp.optInt("ram", 8);
            sb.append("Object.defineProperty(navigator,'hardwareConcurrency',{get:()=>").append(cores).append(",configurable:true});");
            sb.append("Object.defineProperty(navigator,'deviceMemory',{get:()=>").append(ram).append(",configurable:true});");
            sb.append("const _gp=WebGLRenderingContext.prototype.getParameter;WebGLRenderingContext.prototype.getParameter=function(p){if(p===37445)return '").append(vendor).append("';if(p===37446)return '").append(renderer).append("';return _gp.call(this,p);};");
        }
        sb.append("}catch(e){}})();");
        return sb.toString();
    }

    public static String buildZoomCss(int pct) {
        double z = Math.max(50, Math.min(130, pct)) / 100.0;
        return "(function(){try{if(document.documentElement)document.documentElement.style.zoom='" + z + "';}catch(e){}})();";
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_STEALTHJSBUILDER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/MotivationEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_MOTIVATIONENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/MotivationEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;

public class MotivationEngine {
    private static final long IDLE_REFRESH_MS = 15L * 60L * 1000L;
    private static JSONObject SEEDS = null;

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
    }

    private static JSONObject loadSeeds(Context c) {
        if (SEEDS != null) return SEEDS;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("motivation_seeds_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            SEEDS = new JSONObject(sb.toString());
            return SEEDS;
        } catch (Exception e) { return new JSONObject(); }
    }

    public static int getTotalCount(Context c) {
        JSONObject s = loadSeeds(c);
        JSONArray o = s.optJSONArray("openers"), m = s.optJSONArray("middles"), e = s.optJSONArray("closers");
        if (o != null && m != null && e != null && o.length() > 0 && m.length() > 0 && e.length() > 0) {
            return o.length() * m.length() * e.length();
        }
        return 10800;
    }

    public static String getByIndex(Context c, int idx) {
        JSONObject s = loadSeeds(c);
        JSONArray o = s.optJSONArray("openers"), m = s.optJSONArray("middles"), e = s.optJSONArray("closers");
        if (o != null && m != null && e != null && o.length() > 0 && m.length() > 0 && e.length() > 0) {
            int safe = Math.abs(idx);
            int oi = (safe / (m.length() * e.length())) % o.length();
            int mi = (safe / e.length()) % m.length();
            int ei = safe % e.length();
            return o.optString(oi) + " " + m.optString(mi) + " " + e.optString(ei);
        }
        return "🤲 বিছমিল্লাহ! আউযুবিল্লাহি মিনাশ শাইতানির রাজিম — আজই গেম বদলাবে! 🚀🔥";
    }

    public static long getBdtEarned(Context c) { return sp(c).getLong("m_bdt", 0L); }
    public static long getBdtGoal(Context c) { return sp(c).getLong("m_goal", 100000L); }
    public static void addBdt(Context c, long amt) {
        sp(c).edit().putLong("m_bdt", getBdtEarned(c) + amt).apply();
        DailyPointsEngine.award(c, 50, "Sale Logged");
    }

    public static String getCurrentOrIdleQuote(Context c) {
        SharedPreferences p = sp(c);
        int idx = p.getInt("m_cur_idx", -1);
        long ts = p.getLong("m_cur_ts", 0L);
        if (idx < 0 || (System.currentTimeMillis() - ts) >= IDLE_REFRESH_MS) {
            return advanceQuoteOnRead(c, false);
        }
        return getByIndex(c, idx);
    }

    public static String advanceQuoteOnRead(Context c, boolean givePoints) {
        SharedPreferences p = sp(c);
        int total = Math.max(1, getTotalCount(c));
        Random r = new Random();
        int chosen = r.nextInt(total);
        try {
            JSONObject seen = new JSONObject(p.getString("m_seen_map", "{}"));
            for (int tries = 0; tries < 50; tries++) {
                int cand = r.nextInt(total);
                if (seen.optInt(String.valueOf(cand), 0) < 3) { chosen = cand; break; }
            }
            if (seen.length() > 4000) seen = new JSONObject();
            seen.put(String.valueOf(chosen), seen.optInt(String.valueOf(chosen), 0) + 1);
            p.edit().putInt("m_cur_idx", chosen).putLong("m_cur_ts", System.currentTimeMillis()).putString("m_seen_map", seen.toString()).apply();
        } catch (Exception ignored) {
            p.edit().putInt("m_cur_idx", chosen).putLong("m_cur_ts", System.currentTimeMillis()).apply();
        }
        if (givePoints) DailyPointsEngine.award(c, 10, "Motivation Read");
        return getByIndex(c, chosen);
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_MOTIVATIONENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/OfflineSpintaxEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_OFFLINESPINTAXENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/OfflineSpintaxEngine.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OfflineSpintaxEngine {
    private static JSONObject CACHED = null;
    private static final Pattern SPIN_PAT = Pattern.compile("\\{([^{}]+)\\}");

    private static JSONObject loadDb(Context c) {
        if (CACHED != null) return CACHED;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("offline_spintax_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            CACHED = new JSONObject(sb.toString());
            return CACHED;
        } catch (Exception e) { return new JSONObject(); }
    }

    public static String spin(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        Random r = new Random();
        String cur = raw;
        for (int pass = 0; pass < 5; pass++) {
            Matcher m = SPIN_PAT.matcher(cur);
            if (!m.find()) break;
            StringBuffer sb = new StringBuffer();
            m.reset();
            while (m.find()) {
                String[] parts = m.group(1).split("\\|");
                m.appendReplacement(sb, Matcher.quoteReplacement(parts[r.nextInt(parts.length)]));
            }
            m.appendTail(sb);
            cur = sb.toString();
        }
        return cur;
    }

    public static String genViralHook(Context c) {
        JSONArray a = loadDb(c).optJSONArray("hooks");
        if (a != null && a.length() > 0) return spin(a.optString(new Random().nextInt(a.length())));
        return spin("{Wait till the end|Watch this closely} {🔥|⚡} 👇");
    }

    public static String genViralReply(Context c) {
        JSONArray a = loadDb(c).optJSONArray("replies");
        if (a != null && a.length() > 0) return spin(a.optString(new Random().nextInt(a.length())));
        return spin("{Full link right here|Check the full clip here} {👇|🔥}");
    }

    public static String genOfflineIdentitySummary(Context c) {
        Random r = new Random();
        JSONObject db = loadDb(c);
        JSONArray fn = db.optJSONArray("first_names");
        JSONArray ln = db.optJSONArray("last_names");
        String f = (fn != null && fn.length() > 0) ? fn.optString(r.nextInt(fn.length())) : "Liam";
        String l = (ln != null && ln.length() > 0) ? ln.optString(r.nextInt(ln.length())) : "Carter";
        String user = (f + l).toLowerCase() + (100 + r.nextInt(8999));
        String pass = f.substring(0, 2) + "#" + (100000 + r.nextInt(899999)) + l.substring(0, 2).toLowerCase() + "!";
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        String dob = months[r.nextInt(12)] + " " + (1 + r.nextInt(27)) + ", " + (1994 + r.nextInt(10));
        return "👤 Name: " + f + " " + l + "\n🔗 User: @" + user + "\n🔐 Pass: " + pass + "\n📅 DOB: " + dob;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_OFFLINESPINTAXENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/DailyPointsEngine.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_DAILYPOINTSENGINE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/DailyPointsEngine.java"
package com.rafi.browser40;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class DailyPointsEngine {

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("BROWSER_40_PREFS", Context.MODE_PRIVATE);
    }

    private static String todayBd() {
        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        s.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));
        return s.format(new Date());
    }

    private static void ensureToday(Context c) {
        SharedPreferences p = sp(c);
        String today = todayBd();
        String last = p.getString("dp_date", "");
        if (!today.equals(last)) {
            int streak = p.getInt("dp_streak", 0);
            int prevPts = p.getInt("dp_today_pts", 0);
            int target = p.getInt("dp_target", 500);
            if (!last.isEmpty() && prevPts >= target) streak++;
            else if (!last.isEmpty() && prevPts == 0) streak = 0;
            p.edit().putString("dp_date", today).putInt("dp_today_pts", 0).putBoolean("dp_hit_today", false).putInt("dp_streak", streak).apply();
        }
    }

    public static int getTodayPoints(Context c) { ensureToday(c); return sp(c).getInt("dp_today_pts", 0); }
    public static int getDailyTarget(Context c) { return sp(c).getInt("dp_target", 500); }
    public static void setDailyTarget(Context c, int t) { sp(c).edit().putInt("dp_target", Math.max(50, Math.min(10000, t))).apply(); }
    public static long getLifetimePoints(Context c) { return sp(c).getLong("dp_lifetime_pts", 0L); }
    public static int getStreakDays(Context c) { ensureToday(c); return sp(c).getInt("dp_streak", 0); }

    public static String getRankBadge(Context c) {
        long life = getLifetimePoints(c);
        if (life >= 10000) return "👑 X-Legend";
        if (life >= 5000)  return "💎 Commander";
        if (life >= 2000)  return "🎯 Sniper";
        if (life >= 600)   return "⚡ Hustler";
        return "🔥 Striker";
    }

    public static String award(Context c, int pts, String label) {
        ensureToday(c);
        SharedPreferences p = sp(c);
        int cur = p.getInt("dp_today_pts", 0) + pts;
        int target = p.getInt("dp_target", 500);
        long life = p.getLong("dp_lifetime_pts", 0L) + pts;
        boolean alreadyHit = p.getBoolean("dp_hit_today", false);
        String bonusMsg = "";
        if (!alreadyHit && cur >= target) {
            cur += 100; life += 100;
            p.edit().putBoolean("dp_hit_today", true).apply();
            bonusMsg = " 🏆 DAILY TARGET HIT (+100 BONUS!)";
        }
        p.edit().putInt("dp_today_pts", cur).putLong("dp_lifetime_pts", life).apply();
        return "⚡ +" + pts + " pts (" + label + ") • আজ: " + cur + "/" + target + bonusMsg;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_DAILYPOINTSENGINE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CookieVault.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEVAULT_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CookieVault.java"
package com.rafi.browser40;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.LinkedHashMap;
import java.util.Map;

public class CookieVault {
    private static final String[] X_URLS = {"https://x.com", "https://mobile.x.com", "https://ads.x.com", "https://twitter.com"};

    private static File vaultFile(Context c, String pid) {
        File d = new File(ProfileDatabase.getDbRoot(c), "vaults");
        if (!d.exists()) d.mkdirs();
        return new File(d, (pid == null ? "def" : pid).replaceAll("[^a-zA-Z0-9_-]", "_") + ".json");
    }

    public static JSONObject readLiveCookies() {
        JSONObject out = new JSONObject();
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.flush();
            Map<String, String> map = new LinkedHashMap<>();
            for (String u : X_URLS) {
                String raw = cm.getCookie(u);
                if (raw == null || raw.trim().isEmpty()) continue;
                for (String part : raw.split(";")) {
                    int eq = part.indexOf('=');
                    if (eq > 0) {
                        String k = part.substring(0, eq).trim(), v = part.substring(eq + 1).trim();
                        if (!k.isEmpty() && !v.isEmpty()) map.put(k, v);
                    }
                }
            }
            StringBuilder hdr = new StringBuilder();
            String tok = "", ct0 = "";
            for (Map.Entry<String, String> e : map.entrySet()) {
                if (hdr.length() > 0) hdr.append("; ");
                hdr.append(e.getKey()).append("=").append(e.getValue());
                if ("auth_token".equals(e.getKey())) tok = e.getValue();
                if ("ct0".equals(e.getKey())) ct0 = e.getValue();
            }
            out.put("count", map.size());
            out.put("authToken", tok);
            out.put("ct0", ct0);
            out.put("header", hdr.toString());
        } catch (Exception ignored) {}
        return out;
    }

    public static void snapshot(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return;
        try {
            JSONObject live = readLiveCookies();
            String tok = live.optString("authToken", "").trim();
            if (live.optInt("count", 0) == 0) return;
            File vf = vaultFile(c, pid);
            FileOutputStream fos = new FileOutputStream(vf);
            fos.write(live.toString().getBytes("UTF-8"));
            fos.close();
            if (!tok.isEmpty()) {
                ProfileDatabase.updateProfileFields(c, pid, new JSONObject()
                    .put("auth_token", tok)
                    .put("cookies_header", live.optString("header")));
            }
        } catch (Exception ignored) {}
    }

    public static void clearVault(Context c, String pid) {
        try { File f = vaultFile(c, pid); if (f.exists()) f.delete(); } catch (Exception ignored) {}
    }

    public static void restoreAsync(final Context c, final String pid, final String fallbackHeader, final boolean fastReuse, final Runnable onReady) {
        try {
            final CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            String data = (fallbackHeader != null && !fallbackHeader.trim().isEmpty()) ? fallbackHeader.trim() : "";
            if (data.isEmpty()) {
                try {
                    File f = vaultFile(c, pid);
                    if (f.exists()) {
                        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
                        StringBuilder sb = new StringBuilder(); String l;
                        while ((l = br.readLine()) != null) sb.append(l);
                        br.close();
                        data = new JSONObject(sb.toString()).optString("header", "").trim();
                    }
                } catch (Exception ignored) {}
            }
            final String finalData = data;
            if (fastReuse) {
                if (!finalData.isEmpty()) importToManager(finalData);
                cm.flush();
                if (onReady != null) onReady.run();
                return;
            }
            WebStorage.getInstance().deleteAllData();
            cm.removeAllCookies(r1 -> {
                if (!finalData.isEmpty()) importToManager(finalData);
                cm.flush();
                if (onReady != null) new Handler(Looper.getMainLooper()).postDelayed(onReady, 35);
            });
        } catch (Exception e) {
            if (onReady != null) onReady.run();
        }
    }

    public static void importToManager(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) return;
        CredentialParser.Parsed p = CredentialParser.parseLine(rawInput);
        String raw = !p.cookieHeader.isEmpty() ? p.cookieHeader : rawInput.trim();
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        try {
            if (raw.startsWith("[")) {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.optJSONObject(i); if (o == null) continue;
                    String k = o.optString("name").trim(), v = o.optString("value").trim();
                    if (!k.isEmpty() && !v.isEmpty()) setCookieBoth(cm, k, v, "auth_token".equals(k));
                }
            } else {
                for (String part : raw.split("[;\n]+")) {
                    int eq = part.indexOf('=');
                    if (eq > 0) {
                        String k = part.substring(0, eq).trim(), v = part.substring(eq + 1).trim();
                        if (!k.isEmpty() && !v.isEmpty()) setCookieBoth(cm, k, v, "auth_token".equals(k));
                    }
                }
            }
            cm.flush();
        } catch (Exception ignored) {}
    }

    private static void setCookieBoth(CookieManager cm, String k, String v, boolean httpOnly) {
        String cleanV = v.replace(";", "").trim();
        String attrs = "; Path=/; Max-Age=31536000; Secure" + (httpOnly ? "; HttpOnly" : "");
        cm.setCookie("https://x.com", k + "=" + cleanV + "; Domain=.x.com" + attrs);
        cm.setCookie("https://mobile.x.com", k + "=" + cleanV + "; Domain=.x.com" + attrs);
        cm.setCookie("https://ads.x.com", k + "=" + cleanV + "; Domain=.x.com" + attrs);
        if ("auth_token".equals(k) || "ct0".equals(k)) {
            cm.setCookie("https://twitter.com", k + "=" + cleanV + "; Domain=.twitter.com" + attrs);
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEVAULT_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ProfileDatabase.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEDATABASE_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ProfileDatabase.java"
package com.rafi.browser40;

import android.content.Context;
import android.os.Environment;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;

public class ProfileDatabase {

    public static File getDbRoot(Context c) {
        File d = new File(c.getFilesDir(), "browser40_db");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static String bdTime() {
        SimpleDateFormat s = new SimpleDateFormat("hh:mm a, dd MMM", Locale.US);
        s.setTimeZone(TimeZone.getTimeZone("Asia/Dhaka"));
        return s.format(new Date());
    }

    public static synchronized JSONArray loadArray(File f) {
        try {
            if (!f.exists()) return new JSONArray();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONArray(sb.toString());
        } catch (Exception e) { return new JSONArray(); }
    }

    public static synchronized void saveArray(File f, JSONArray a) {
        try {
            File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(a.toString(2).getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

    // Strictly deduplicated profile loader by ID so duplicate profile cards NEVER appear!
    public static synchronized JSONArray loadProfiles(Context c) {
        JSONArray raw = loadArray(new File(getDbRoot(c), "profiles.json"));
        JSONArray clean = new JSONArray();
        Set<String> seenIds = new HashSet<>();
        for (int i = 0; i < raw.length(); i++) {
            JSONObject o = raw.optJSONObject(i);
            if (o == null) continue;
            String id = o.optString("id", "").trim();
            if (id.isEmpty()) {
                id = "B40_" + System.currentTimeMillis() + "_" + i;
                try { o.put("id", id); } catch (Exception ignored) {}
            }
            if (!seenIds.contains(id)) {
                seenIds.add(id);
                clean.put(o);
            }
        }
        return clean;
    }

    public static synchronized void saveProfiles(Context c, JSONArray a) {
        JSONArray clean = new JSONArray();
        Set<String> seenIds = new HashSet<>();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            String id = o.optString("id", "");
            if (!id.isEmpty() && !seenIds.contains(id)) {
                seenIds.add(id);
                clean.put(o);
            }
        }
        saveArray(new File(getDbRoot(c), "profiles.json"), clean);
    }

    public static synchronized JSONArray loadTrash(Context c) { return loadArray(new File(getDbRoot(c), "trash.json")); }
    public static synchronized void saveTrash(Context c, JSONArray a) { saveArray(new File(getDbRoot(c), "trash.json"), a); }

    public static synchronized List<String> loadFolders(Context c) {
        List<String> out = new ArrayList<>();
        JSONArray a = loadArray(new File(getDbRoot(c), "folders.json"));
        if (a.length() == 0) {
            out.add("All"); out.add("X Main"); out.add("X Warmup"); out.add("X Ads");
            saveFolders(c, out);
            return out;
        }
        for (int i = 0; i < a.length(); i++) {
            String s = a.optString(i, "").trim();
            if (!s.isEmpty() && !out.contains(s)) out.add(s);
        }
        if (!out.contains("All")) out.add(0, "All");
        return out;
    }

    public static synchronized void saveFolders(Context c, List<String> list) {
        JSONArray a = new JSONArray();
        for (String s : list) if (s != null && !s.trim().isEmpty()) a.put(s.trim());
        saveArray(new File(getDbRoot(c), "folders.json"), a);
    }

    public static JSONArray loadTop10Sites(Context c) {
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getAssets().open("x_config_v4.json"), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            JSONArray a = new JSONObject(sb.toString()).optJSONArray("top_10_sites");
            if (a != null && a.length() > 0) return a;
        } catch (Exception ignored) {}
        return new JSONArray();
    }

    public static synchronized JSONArray loadBookmarklets(Context c) {
        File f = new File(getDbRoot(c), "bookmarklets.json");
        JSONArray a = loadArray(f);
        if (a.length() == 0) {
            try {
                a.put(new JSONObject().put("name", "🎬 X Video Card Post (Highlighted)").put("code", "if(window.__b40Card)window.__b40Card.open();"));
                a.put(new JSONObject().put("name", "🔑 1-Tap auth_token Login").put("code", "(()=>{let t=prompt('auth_token দাও:');if(!t)return;t=t.replace(/auth_token=/i,'').replace(/;/g,'').trim();document.cookie='auth_token='+t+'; domain=.x.com; path=/; max-age=31536000; Secure';location.href='https://x.com/home';})();"));
                a.put(new JSONObject().put("name", "🔍 Page Card URI X-Ray").put("code", "(()=>{let m=[...new Set((document.body.innerHTML.match(/card:\\/\\/\\d{15,22}/g)||[]))];alert(m.length?m.join('\\n'):'0 cards found');})();"));
                a.put(new JSONObject().put("name", "🧹 Hide X Signup Popup").put("code", "document.querySelectorAll('[data-testid=\"sheetDialog\"]').forEach(e=>e.style.display='none');"));
                saveArray(f, a);
            } catch (Exception ignored) {}
        }
        return a;
    }

    public static synchronized void saveBookmarklets(Context c, JSONArray a) { saveArray(new File(getDbRoot(c), "bookmarklets.json"), a); }

    public static JSONObject createNewProfile(Context c, int serial, String folder) {
        String id = "B40_" + System.currentTimeMillis() + "_" + serial + "_" + new Random().nextInt(99999);
        JSONObject fp = FingerprintMatrixEngine.buildDeterministicIdentity(id);
        JSONObject p = new JSONObject();
        try {
            p.put("id", id);
            p.put("serial", serial);
            p.put("name", "X-PRO " + serial);
            p.put("folder", (folder == null || folder.isEmpty() || "All".equals(folder)) ? "X Main" : folder);
            p.put("x_user", ""); p.put("x_pass", ""); p.put("x_email", "");
            p.put("auth_token", ""); p.put("cookies_header", "");
            p.put("x_status", "NEW");
            p.put("start_url", ConfigStore.getDefaultStartUrl(c));
            p.put("zoom_pct", ConfigStore.getDefaultZoom(c));
            p.put("ua", fp.optString("ua"));
            p.put("device_name", fp.optString("device_name"));
            p.put("chrome", fp.optString("chrome"));
            p.put("note", "");
            p.put("created_at", bdTime());
            p.put("last_opened", "");
        } catch (Exception ignored) {}
        return p;
    }

    public static int getNextSerial(JSONArray profiles, JSONArray trash) {
        int max = 0;
        for (int i = 0; i < profiles.length(); i++) max = Math.max(max, profiles.optJSONObject(i).optInt("serial", 0));
        for (int i = 0; i < trash.length(); i++) max = Math.max(max, trash.optJSONObject(i).optInt("serial", 0));
        return max + 1;
    }

    public static synchronized int bulkImportRawText(Context c, String rawText, String targetFolder) {
        if (rawText == null || rawText.trim().isEmpty()) return 0;
        JSONArray profs = loadProfiles(c);
        JSONArray trash = loadTrash(c);
        int serial = getNextSerial(profs, trash);
        int added = 0;
        String trimmed = rawText.trim();

        try {
            if (trimmed.startsWith("[")) {
                JSONArray arr = new JSONArray(trimmed);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject item = arr.optJSONObject(i);
                    if (item == null) continue;
                    if (item.has("name") && item.has("value") && !item.has("auth_token")) {
                        // Single cookie JSON array -> 1 profile
                        JSONObject p = createNewProfile(c, serial++, targetFolder);
                        CredentialParser.applyToProfile(p, CredentialParser.parseLine(trimmed));
                        profs.put(p);
                        added++;
                        break;
                    } else {
                        JSONObject p = createNewProfile(c, serial++, targetFolder);
                        if (!item.optString("name").isEmpty()) p.put("name", item.optString("name"));
                        if (!item.optString("x_user").isEmpty()) p.put("x_user", item.optString("x_user"));
                        if (!item.optString("user").isEmpty()) p.put("x_user", item.optString("user"));
                        if (!item.optString("x_pass").isEmpty()) p.put("x_pass", item.optString("x_pass"));
                        if (!item.optString("pass").isEmpty()) p.put("x_pass", item.optString("pass"));
                        if (!item.optString("x_email").isEmpty()) p.put("x_email", item.optString("x_email"));
                        if (!item.optString("auth_token").isEmpty()) {
                            p.put("auth_token", item.optString("auth_token"));
                            p.put("cookies_header", "auth_token=" + item.optString("auth_token") + ";");
                        }
                        if (!item.optString("cookies_header").isEmpty()) p.put("cookies_header", item.optString("cookies_header"));
                        if (!item.optString("cookies").isEmpty()) p.put("cookies_header", item.optString("cookies"));
                        if (!item.optString("note").isEmpty()) p.put("note", item.optString("note"));
                        profs.put(p);
                        added++;
                    }
                }
            } else {
                for (String line : trimmed.split("\r?\n")) {
                    String ln = line.trim();
                    if (ln.isEmpty() || ln.startsWith("#")) continue;
                    CredentialParser.Parsed parsed = CredentialParser.parseLine(ln);
                    if (parsed.user.isEmpty() && parsed.authToken.isEmpty() && parsed.cookieHeader.isEmpty()) continue;
                    JSONObject p = createNewProfile(c, serial++, targetFolder);
                    CredentialParser.applyToProfile(p, parsed);
                    if (!parsed.user.isEmpty()) p.put("name", "@" + parsed.user);
                    profs.put(p);
                    added++;
                }
            }
            if (added > 0) saveProfiles(c, profs);
        } catch (Exception ignored) {}
        return added;
    }

    public static synchronized void updateProfileFields(Context c, String id, JSONObject fields) {
        if (id == null || id.isEmpty() || fields == null) return;
        try {
            JSONArray a = loadProfiles(c);
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                if (id.equals(o.optString("id"))) {
                    Iterator<String> it = fields.keys();
                    while (it.hasNext()) { String k = it.next(); o.put(k, fields.get(k)); }
                    a.put(i, o);
                    saveProfiles(c, a);
                    return;
                }
            }
        } catch (Exception ignored) {}
    }

    public static void updateProfileField(Context c, String id, String key, String val) {
        try { updateProfileFields(c, id, new JSONObject().put(key, val)); } catch (Exception ignored) {}
    }

    public static String exportMultiFormat(List<JSONObject> list, String fmt) {
        if ("JSON".equals(fmt)) {
            JSONArray a = new JSONArray();
            for (JSONObject o : list) a.put(o);
            try { return a.toString(2); } catch (Exception e) { return a.toString(); }
        }
        StringBuilder sb = new StringBuilder();
        for (JSONObject o : list) {
            String u = o.optString("x_user", ""), pw = o.optString("x_pass", ""), tok = o.optString("auth_token", "");
            String hdr = o.optString("cookies_header", "");
            if ("TOKEN".equals(fmt)) {
                if (!tok.isEmpty()) sb.append("auth_token=").append(tok).append(";\n");
            } else if ("RAW_TOKEN".equals(fmt)) {
                if (!tok.isEmpty()) sb.append(tok).append("\n");
            } else if ("COOKIE_HEADER".equals(fmt)) {
                if (!hdr.isEmpty()) sb.append(hdr).append("\n");
                else if (!tok.isEmpty()) sb.append("auth_token=").append(tok).append(";\n");
            } else {
                if (!tok.isEmpty() || !u.isEmpty()) sb.append(u).append(":").append(pw).append(":").append(tok).append("\n");
            }
        }
        return sb.toString().trim();
    }

    public static File exportCsvToDownloads(Context c, List<JSONObject> list) throws Exception {
        File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Browser_4.0_Exports");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "Browser40_Profiles_" + System.currentTimeMillis() + ".csv");
        StringBuilder sb = new StringBuilder("Name,Folder,Status,Username,Password,Email,AuthToken,CookiesHeader,Created,LastRun,Device\n");
        for (JSONObject o : list) {
            sb.append(esc(o.optString("name"))).append(",").append(esc(o.optString("folder"))).append(",")
              .append(esc(o.optString("x_status"))).append(",").append(esc(o.optString("x_user"))).append(",")
              .append(esc(o.optString("x_pass"))).append(",").append(esc(o.optString("x_email"))).append(",")
              .append(esc(o.optString("auth_token"))).append(",").append(esc(o.optString("cookies_header"))).append(",")
              .append(esc(o.optString("created_at"))).append(",").append(esc(o.optString("last_opened"))).append(",")
              .append(esc(o.optString("device_name"))).append("\n");
        }
        FileOutputStream fos = new FileOutputStream(out);
        fos.write(sb.toString().getBytes("UTF-8"));
        fos.close();
        return out;
    }

    private static String esc(String s) { return s == null ? "\"\"" : "\"" + s.replace("\"", "\"\"").replace("\n", " ") + "\""; }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEDATABASE_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/SlotManager.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_SLOTMANAGER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/SlotManager.java"
package com.rafi.browser40;

import android.content.Context;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class SlotManager {

    private static File stateFile(Context c) {
        return new File(ProfileDatabase.getDbRoot(c), "slots_state.json");
    }

    private static synchronized JSONObject loadMap(Context c) {
        try {
            File f = stateFile(c);
            if (!f.exists()) return new JSONObject();
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l);
            br.close();
            return new JSONObject(sb.toString());
        } catch (Exception e) { return new JSONObject(); }
    }

    private static synchronized void saveMap(Context c, JSONObject obj) {
        try {
            File f = stateFile(c);
            File tmp = new File(f.getParentFile(), "slots_state.tmp");
            FileOutputStream fos = new FileOutputStream(tmp);
            fos.write(obj.toString().getBytes("UTF-8"));
            fos.flush();
            fos.close();
            tmp.renameTo(f);
        } catch (Exception ignored) {}
    }

    public static Class<?> getSlotClass(int slot) {
        switch (slot) {
            case 1: return BrowserSlot1Activity.class;
            case 2: return BrowserSlot2Activity.class;
            case 3: return BrowserSlot3Activity.class;
            case 4: return BrowserSlot4Activity.class;
            case 5: return BrowserSlot5Activity.class;
            case 6: return BrowserSlot6Activity.class;
            case 7: return BrowserSlot7Activity.class;
            case 8: return BrowserSlot8Activity.class;
            case 9: return BrowserSlot9Activity.class;
            case 10: return BrowserSlot10Activity.class;
            default: return BrowserSlot1Activity.class;
        }
    }

    public static synchronized boolean isRunning(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return false;
        return loadMap(c).has(pid);
    }

    public static synchronized int count(Context c) { return loadMap(c).length(); }

    public static synchronized int allocateSlot(Context c, JSONObject profile) {
        if (profile == null) return -1;
        String pid = profile.optString("id", "").trim();
        if (pid.isEmpty()) return -1;
        JSONObject map = loadMap(c);
        if (map.has(pid)) return map.optInt(pid, 1);

        boolean[] used = new boolean[11];
        Iterator<String> it = map.keys();
        while (it.hasNext()) {
            int s = map.optInt(it.next(), -1);
            if (s >= 1 && s <= 10) used[s] = true;
        }
        int freeSlot = -1;
        for (int s = 1; s <= 10; s++) {
            if (!used[s]) { freeSlot = s; break; }
        }
        if (freeSlot < 1) return -1;

        try {
            map.put(pid, freeSlot);
            saveMap(c, map);
            String now = ProfileDatabase.bdTime();
            profile.put("last_opened", now);
            ProfileDatabase.updateProfileField(c, pid, "last_opened", now);
        } catch (Exception ignored) {}
        return freeSlot;
    }

    public static synchronized int stopAndGetSlot(Context c, String pid) {
        if (pid == null || pid.isEmpty()) return -1;
        JSONObject map = loadMap(c);
        int s = map.optInt(pid, -1);
        if (s > 0) { map.remove(pid); saveMap(c, map); }
        return s;
    }

    public static synchronized void stopAll(Context c) { saveMap(c, new JSONObject()); }

    public static synchronized List<String> getRunningPids(Context c) {
        List<String> out = new ArrayList<>();
        JSONObject map = loadMap(c);
        Iterator<String> it = map.keys();
        while (it.hasNext()) out.add(it.next());
        return out;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_SLOTMANAGER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/CookieEditorDialog.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEEDITORDIALOG_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/CookieEditorDialog.java"
package com.rafi.browser40;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.util.LinkedHashMap;
import java.util.Map;

public class CookieEditorDialog {

    private static int dp(Context c, int v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    private static void copyClip(Context c, String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(c, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        HapticEngine.play(c, HapticEngine.PATTERN_TAP);
        Toast.makeText(c, "📋 " + lbl + " কপি হয়েছে ✓", Toast.LENGTH_SHORT).show();
    }

    public static void show(final Context ctx, final JSONObject profile, final boolean inBrowserLive, final Runnable onSavedAndReload) {
        if (profile == null) return;
        final String pid = profile.optString("id", "");
        JSONObject live = inBrowserLive ? CookieVault.readLiveCookies() : new JSONObject();

        final String curUser = profile.optString("x_user", "");
        final String curPass = profile.optString("x_pass", "");
        final String curEmail = profile.optString("x_email", "");
        final String curNote = profile.optString("note", "");

        String hdr = inBrowserLive ? live.optString("header", "") : "";
        if (hdr.isEmpty()) hdr = profile.optString("cookies_header", "");
        final String curTok = !live.optString("authToken").isEmpty() ? live.optString("authToken") : profile.optString("auth_token", "");
        if (hdr.isEmpty() && !curTok.isEmpty()) hdr = "auth_token=" + curTok + ";";

        final LinkedHashMap<String, String> cookieMap = new LinkedHashMap<>();
        if (!hdr.isEmpty()) {
            for (String part : hdr.split("[;\n]+")) {
                int eq = part.indexOf('=');
                if (eq > 0) {
                    String k = part.substring(0, eq).trim(), v = part.substring(eq + 1).trim();
                    if (!k.isEmpty() && !v.isEmpty()) cookieMap.put(k, v);
                }
            }
        }
        if (!curTok.isEmpty() && !cookieMap.containsKey("auth_token")) cookieMap.put("auth_token", curTok);

        ScrollView sv = new ScrollView(ctx);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(ctx);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(ctx, 14), dp(ctx, 12), dp(ctx, 14), dp(ctx, 12));
        final AlertDialog dlg = new AlertDialog.Builder(ctx).setView(sv).create();

        TextView head = new TextView(ctx);
        head.setText("🍪 Cookie & Vault Editor • " + profile.optString("name"));
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(14f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(ctx, 8));
        lay.addView(head);

        // Multi-Select Checkboxes
        LinearLayout selBox = new LinearLayout(ctx); selBox.setOrientation(LinearLayout.VERTICAL);
        selBox.setBackgroundResource(R.drawable.bg_card_cyan); selBox.setPadding(dp(ctx, 10), dp(ctx, 8), dp(ctx, 10), dp(ctx, 8));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sblp.setMargins(0, 0, 0, dp(ctx, 8)); selBox.setLayoutParams(sblp);

        TextView tSelH = new TextView(ctx);
        tSelH.setText("☑️ মাল্টি-সিলেক্ট কপি (যা যা কপি করবে টিক দাও):");
        tSelH.setTextColor(Color.WHITE); tSelH.setTextSize(11.5f); tSelH.setTypeface(null, Typeface.BOLD);
        selBox.addView(tSelH);

        LinearLayout chkRow1 = new LinearLayout(ctx); chkRow1.setOrientation(LinearLayout.HORIZONTAL);
        final CheckBox cbU = mkChk(ctx, "User", true);
        final CheckBox cbP = mkChk(ctx, "Pass", true);
        final CheckBox cbT = mkChk(ctx, "auth_token", true);
        chkRow1.addView(cbU); chkRow1.addView(cbP); chkRow1.addView(cbT);

        LinearLayout chkRow2 = new LinearLayout(ctx); chkRow2.setOrientation(LinearLayout.HORIZONTAL);
        final CheckBox cbCt = mkChk(ctx, "ct0", false);
        final CheckBox cbFull = mkChk(ctx, "Full Cookies", false);
        final CheckBox cbJson = mkChk(ctx, "JSON", false);
        chkRow2.addView(cbCt); chkRow2.addView(cbFull); chkRow2.addView(cbJson);

        selBox.addView(chkRow1); selBox.addView(chkRow2);

        final EditText eSmart = mkInput(ctx, "⚡ কুইক পেস্ট (user:pass:token / Full Cookie Header / JSON)", "");
        final EditText eU = mkInput(ctx, "👤 Username", curUser);
        final EditText eP = mkInput(ctx, "🔑 Password", curPass);
        final EditText eEm = mkInput(ctx, "📧 Email", curEmail);
        final EditText eT = mkInput(ctx, "🎟 auth_token", curTok);
        final EditText eCt0 = mkInput(ctx, "🛡️ ct0 (CSRF Token)", cookieMap.containsKey("ct0") ? cookieMap.get("ct0") : "");
        final EditText eRawCookies = mkInput(ctx, "🍪 Full Cookie Header (name=val; name2=val2;)", hdr);
        eRawCookies.setMinLines(3);
        final EditText eNt = mkInput(ctx, "📝 নোট / 2FA ব্যাকআপ", curNote);

        Button bCopySel = new Button(ctx);
        bCopySel.setText("📋 সিলেক্ট করা ডাটা কপি করো (Multi-Select Copy)");
        bCopySel.setTextColor(Color.parseColor("#060B16")); bCopySel.setAllCaps(false); bCopySel.setTextSize(11.5f); bCopySel.setTypeface(null, Typeface.BOLD);
        bCopySel.setBackgroundResource(R.drawable.bg_btn_primary);
        bCopySel.setOnClickListener(v -> {
            String u = eU.getText().toString().trim(), pw = eP.getText().toString().trim();
            String tk = eT.getText().toString().trim(), c0 = eCt0.getText().toString().trim();
            String fc = eRawCookies.getText().toString().trim();
            if (cbJson.isChecked()) {
                try {
                    JSONObject j = new JSONObject().put("user", u).put("pass", pw).put("auth_token", tk).put("ct0", c0).put("cookies", fc);
                    copyClip(ctx, "Selected JSON", j.toString(2));
                } catch (Exception ignored) {}
                return;
            }
            if (cbU.isChecked() && cbP.isChecked() && cbT.isChecked() && !cbFull.isChecked() && !cbCt.isChecked()) {
                copyClip(ctx, "user:pass:authtoken", u + ":" + pw + ":" + tk);
                return;
            }
            StringBuilder sb = new StringBuilder();
            if (cbU.isChecked() && !u.isEmpty()) sb.append("user: ").append(u).append("\n");
            if (cbP.isChecked() && !pw.isEmpty()) sb.append("pass: ").append(pw).append("\n");
            if (cbT.isChecked() && !tk.isEmpty()) sb.append("auth_token=").append(tk).append(";\n");
            if (cbCt.isChecked() && !c0.isEmpty()) sb.append("ct0=").append(c0).append(";\n");
            if (cbFull.isChecked() && !fc.isEmpty()) sb.append(fc).append("\n");
            copyClip(ctx, "Selected Items", sb.toString().trim());
        });
        selBox.addView(bCopySel);
        lay.addView(selBox);

        // Quick 1-Tap Copy + Instant Live Status Check Row
        LinearLayout qRow = new LinearLayout(ctx); qRow.setOrientation(LinearLayout.HORIZONTAL); qRow.setPadding(0, 0, 0, dp(ctx, 8));
        qRow.addView(miniBtn(ctx, "📋 User", v -> copyClip(ctx, "Username", eU.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "📋 Pass", v -> copyClip(ctx, "Password", eP.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "📋 Token", v -> copyClip(ctx, "auth_token", eT.getText().toString().trim())));
        qRow.addView(miniBtn(ctx, "⚡ Check Live", v -> {
            final String uCheck = eU.getText().toString().trim();
            final String tCheck = eT.getText().toString().trim();
            HapticEngine.play(ctx, HapticEngine.PATTERN_TAP);
            Toast.makeText(ctx, "🔍 লাইভ স্ট্যাটাস চেক হচ্ছে...", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                AccountCheckerEngine.Result res = AccountCheckerEngine.checkSingleTokenSafe(tCheck, uCheck);
                try {
                    JSONObject upd = new JSONObject().put("x_status", res.status);
                    if (!res.username.isEmpty()) {
                        upd.put("x_user", res.username);
                        profile.put("x_user", res.username);
                    }
                    profile.put("x_status", res.status);
                    ProfileDatabase.updateProfileFields(ctx, pid, upd);
                } catch (Exception ignored) {}
                new Handler(Looper.getMainLooper()).post(() -> {
                    if ("LIVE".equals(res.status)) {
                        HapticEngine.play(ctx, HapticEngine.PATTERN_EDIT_SAVE);
                        Toast.makeText(ctx, "✅ LIVE! @" + res.username + " একদম ফ্রেশ!", Toast.LENGTH_LONG).show();
                    } else if ("SUSPENDED".equals(res.status)) {
                        HapticEngine.play(ctx, HapticEngine.PATTERN_SUSPENDED);
                        Toast.makeText(ctx, "🚫 SUSPENDED / DEAD!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(ctx, "⚠️ চেক সম্পন্ন: " + res.status, Toast.LENGTH_SHORT).show();
                    }
                    if (onSavedAndReload != null) onSavedAndReload.run();
                });
            }).start();
        }));
        lay.addView(qRow);

        lay.addView(eSmart); lay.addView(eU); lay.addView(eP); lay.addView(eEm); lay.addView(eT); lay.addView(eCt0); lay.addView(eRawCookies); lay.addView(eNt);

        TextView tKeys = new TextView(ctx);
        tKeys.setText("🔍 সংরক্ষিত কুকি কী (" + cookieMap.size() + "টি): " + (cookieMap.isEmpty() ? "খালি" : String.join(", ", cookieMap.keySet())));
        tKeys.setTextColor(Color.parseColor("#94A3B8")); tKeys.setTextSize(10.5f); tKeys.setPadding(0, 0, 0, dp(ctx, 8));
        lay.addView(tKeys);

        LinearLayout actRow = new LinearLayout(ctx); actRow.setOrientation(LinearLayout.HORIZONTAL);
        Button bSave = new Button(ctx);
        bSave.setText(inBrowserLive ? "💾 সেভ ও X রিলোড! 🚀" : "💾 সেভ করো ✓");
        bSave.setTextColor(Color.parseColor("#060B16")); bSave.setAllCaps(false); bSave.setTextSize(12f); bSave.setTypeface(null, Typeface.BOLD);
        bSave.setBackgroundResource(R.drawable.bg_btn_primary);
        bSave.setLayoutParams(new LinearLayout.LayoutParams(0, dp(ctx, 40), 1f));
        bSave.setOnClickListener(v -> {
            try {
                String sm = eSmart.getText().toString().trim();
                if (!sm.isEmpty()) {
                    CredentialParser.applyToProfile(profile, CredentialParser.parseLine(sm));
                } else {
                    profile.put("x_user", eU.getText().toString().trim().replace("@", ""));
                    profile.put("x_pass", eP.getText().toString().trim());
                    profile.put("x_email", eEm.getText().toString().trim());
                    String tk = eT.getText().toString().trim();
                    String c0 = eCt0.getText().toString().trim();
                    String rawC = eRawCookies.getText().toString().trim();
                    if (!tk.isEmpty()) {
                        profile.put("auth_token", tk);
                        if (!rawC.contains("auth_token=")) {
                            rawC = "auth_token=" + tk + ";" + (c0.isEmpty() ? "" : (" ct0=" + c0 + ";")) + (rawC.isEmpty() ? "" : (" " + rawC));
                        }
                    }
                    profile.put("cookies_header", rawC.trim());
                }
                profile.put("note", eNt.getText().toString().trim());
                // Reset old SUSPENDED lock when user saves updated credentials/cookies!
                if ("SUSPENDED".equals(profile.optString("x_status"))) {
                    profile.put("x_status", "NEW");
                }
                CookieVault.clearVault(ctx, pid);
                ProfileDatabase.updateProfileFields(ctx, pid, profile);
                HapticEngine.play(ctx, HapticEngine.PATTERN_EDIT_SAVE);
                dlg.dismiss();
                if (onSavedAndReload != null) onSavedAndReload.run();
            } catch (Exception ignored) {}
        });

        Button bX = new Button(ctx); bX.setText("✕"); bX.setTextColor(Color.WHITE); bX.setBackgroundResource(R.drawable.bg_btn_danger);
        LinearLayout.LayoutParams xlp = new LinearLayout.LayoutParams(dp(ctx, 44), dp(ctx, 40)); xlp.setMargins(dp(ctx, 6), 0, 0, 0); bX.setLayoutParams(xlp);
        bX.setOnClickListener(v -> dlg.dismiss());

        actRow.addView(bSave); actRow.addView(bX);
        lay.addView(actRow);

        sv.addView(lay);
        dlg.show();
    }

    private static CheckBox mkChk(Context c, String txt, boolean checked) {
        CheckBox cb = new CheckBox(c); cb.setText(txt); cb.setChecked(checked);
        cb.setTextColor(Color.WHITE); cb.setTextSize(11f);
        cb.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return cb;
    }

    private static EditText mkInput(Context c, String hint, String val) {
        EditText e = new EditText(c); e.setHint(hint); e.setText(val);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.parseColor("#94A3B8"));
        e.setTextSize(11.8f); e.setBackgroundResource(R.drawable.bg_input_dark); e.setPadding(dp(c, 10), dp(c, 8), dp(c, 10), dp(c, 8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(c, 7)); e.setLayoutParams(lp); return e;
    }

    private static Button miniBtn(Context c, String txt, View.OnClickListener click) {
        Button b = new Button(c); b.setText(txt); b.setTextColor(Color.parseColor("#060B16")); b.setTextSize(10f); b.setAllCaps(false); b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundResource(R.drawable.bg_btn_gold); b.setPadding(dp(c, 4), dp(c, 4), dp(c, 4), dp(c, 4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(c, 32), 1f); lp.setMargins(dp(c, 2), 0, dp(c, 2), 0); b.setLayoutParams(lp);
        b.setOnClickListener(click); return b;
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_COOKIEEDITORDIALOG_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/ProfileAdapter.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEADAPTER_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/ProfileAdapter.java"
package com.rafi.browser40;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.VH> {

    public interface Listener {
        void onLaunch(JSONObject profile);
        void onStop(JSONObject profile);
        void onVault(JSONObject profile);
        void onMore(JSONObject profile);
        void onToggleSelect(String pid, boolean checked);
        void onLongPress(String pid);
    }

    private static final int[] JEWEL_BGS = {
        R.drawable.bg_card_cyan, R.drawable.bg_card_emerald, R.drawable.bg_card_purple,
        R.drawable.bg_card_blue, R.drawable.bg_card_gold, R.drawable.bg_card_pink
    };

    private final Context ctx;
    private final Listener listener;
    private final List<JSONObject> items = new ArrayList<>();
    private Set<String> selectedIds;
    private boolean selectMode = false;
    private String highlightPid = "";
    private String highlightAction = "MINIMIZED";

    public ProfileAdapter(Context ctx, Listener listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void setHighlightPid(String pid, String action) {
        this.highlightPid = pid == null ? "" : pid;
        this.highlightAction = action == null ? "MINIMIZED" : action;
    }

    public int indexOfPid(String pid) {
        if (pid == null || pid.isEmpty()) return -1;
        for (int i = 0; i < items.size(); i++) {
            if (pid.equals(items.get(i).optString("id"))) return i;
        }
        return -1;
    }

    public void submitData(List<JSONObject> list, boolean selectMode, Set<String> selectedIds) {
        this.items.clear();
        this.items.addAll(list);
        this.selectMode = selectMode;
        this.selectedIds = selectedIds;
        notifyDataSetChanged();
    }

    private void bounce(View v) {
        HapticEngine.play(ctx, v, HapticEngine.PATTERN_TAP);
        if (!ConfigStore.isBounceAnim(ctx) || v == null) return;
        v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(55).withLayer().withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).withLayer().start()
        ).start();
    }

    private void pulseReturnedCard(final View v) {
        if (v == null) return;
        v.animate().scaleX(1.05f).scaleY(1.05f).translationY(-10f).translationX(12f).setDuration(140).withLayer().withEndAction(() ->
            v.animate().scaleX(0.98f).scaleY(0.98f).translationY(0f).translationX(-12f).setDuration(120).withLayer().withEndAction(() ->
                v.animate().scaleX(1.04f).scaleY(1.04f).translationY(-6f).translationX(8f).setDuration(120).withLayer().withEndAction(() ->
                    v.animate().scaleX(1f).scaleY(1f).translationY(0f).translationX(0f).setDuration(130).withLayer().start()
                ).start()
            ).start()
        ).start();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(ctx).inflate(R.layout.item_profile_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final JSONObject p = items.get(position);
        final String pid = p.optString("id", "");
        final String name = p.optString("name", "X-PRO");
        final String user = p.optString("x_user", "");
        final String st = p.optString("x_status", "NEW");
        final String dev = p.optString("device_name", "Real Android");
        final String chr = p.optString("chrome", "138");
        final String tok = p.optString("auth_token", "");
        final String created = p.optString("created_at", "--");
        final String lastOp = p.optString("last_opened", "");
        final boolean isRunning = SlotManager.isRunning(ctx, pid);
        final boolean isBanned = "SUSPENDED".equals(st) || "DEAD".equals(st);
        final boolean isHighlighted = !highlightPid.isEmpty() && highlightPid.equals(pid);

        ThemeMorphEngine.ThemeSpec th = ThemeMorphEngine.getActiveTheme(ctx);
        Typeface tf = ThemeMorphEngine.getFontTypeface(ConfigStore.getFontIndex(ctx));
        float density = ctx.getResources().getDisplayMetrics().density;

        if (isHighlighted) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_highlight);
            h.tvName.setTextColor(Color.parseColor("#00E5FF"));
            String tag = "STOPPED".equals(highlightAction) ? "⏹ STOPPED HERE" : "📍 RETURNED HERE";
            h.tvStatus.setText(tag + " • " + ("LIVE".equals(st) ? "LIVE" : st) + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#00FF9D"));
            h.tvMeta.setTextColor(Color.WHITE);
            h.tvToken.setTextColor(Color.parseColor("#FDE68A"));
            h.tvTimestamps.setTextColor(Color.parseColor("#CBD5E1"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_cyan);
            pulseReturnedCard(h.cardRoot);
            highlightPid = "";
        } else if (isBanned) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_banned);
            h.tvName.setTextColor(Color.parseColor("#FFE4E6"));
            h.tvStatus.setText("✕ BANNED / SUSPENDED" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#FECACA"));
            h.tvMeta.setTextColor(Color.parseColor("#FCA5A5"));
            h.tvToken.setTextColor(Color.parseColor("#FFE4E6"));
            h.tvTimestamps.setTextColor(Color.parseColor("#FCA5A5"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_danger);
        } else if (isRunning) {
            h.cardRoot.setBackgroundResource(R.drawable.bg_card_running);
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText("● RUNNING" + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor(Color.parseColor("#00FF9D"));
            h.tvMeta.setTextColor(Color.parseColor("#CBD5E1"));
            h.tvToken.setTextColor(Color.parseColor("#FDE68A"));
            h.tvTimestamps.setTextColor(Color.parseColor("#94A3B8"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_primary);
        } else if (th.isLight) {
            h.cardRoot.setBackground(ThemeMorphEngine.make3DCard(th.cardTop, th.cardBot, th.accent1, 16, density));
            h.tvName.setTextColor(th.txtPrimary);
            h.tvStatus.setText(("LIVE".equals(st) ? "● LIVE" : "● READY") + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor("LIVE".equals(st) ? Color.parseColor("#059669") : th.accent1);
            h.tvMeta.setTextColor(th.txtSecondary);
            h.tvToken.setTextColor(Color.parseColor("#B45309"));
            h.tvTimestamps.setTextColor(th.txtSecondary);
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_cyan);
        } else {
            h.cardRoot.setBackgroundResource(JEWEL_BGS[position % JEWEL_BGS.length]);
            h.tvName.setTextColor(Color.WHITE);
            h.tvStatus.setText(("LIVE".equals(st) ? "● LIVE" : "● READY") + (user.isEmpty() ? "" : (" • @" + user)));
            h.tvStatus.setTextColor("LIVE".equals(st) ? Color.parseColor("#34D399") : Color.parseColor("#00E5FF"));
            h.tvMeta.setTextColor(Color.parseColor("#CBD5E1"));
            h.tvToken.setTextColor(Color.parseColor("#F59E0B"));
            h.tvTimestamps.setTextColor(Color.parseColor("#94A3B8"));
            h.ivStatus.setBackgroundResource(R.drawable.bg_btn_surface);
        }

        h.tvName.setTypeface(tf, Typeface.BOLD);
        h.btnCardVault.setTypeface(tf, Typeface.BOLD);

        h.tvName.setText((p.optBoolean("pinned", false) ? "📌 " : "") + "#" + p.optInt("serial", position + 1) + " • " + name);
        h.tvMeta.setText(dev + " • Chrome " + chr + " • " + p.optString("folder", "X Main"));
        String shortTok = tok.isEmpty() ? "🔑 No Token" : ("🔑 " + (tok.length() > 14 ? tok.substring(0, 14) + "..." : tok));
        h.tvToken.setText(shortTok);
        h.tvTimestamps.setText("🕒 তৈরি: " + created + (lastOp.isEmpty() ? "" : (" • রান: " + lastOp)));

        h.cbSelect.setOnCheckedChangeListener(null);
        if (selectMode) {
            h.cbSelect.setVisibility(View.VISIBLE);
            h.ivStatus.setVisibility(View.GONE);
            h.cbSelect.setChecked(selectedIds != null && selectedIds.contains(pid));
            h.cbSelect.setOnCheckedChangeListener((b, ch) -> listener.onToggleSelect(pid, ch));
        } else {
            h.cbSelect.setVisibility(View.GONE);
            h.ivStatus.setVisibility(View.VISIBLE);
        }

        if (isRunning) {
            h.btnResume.setVisibility(View.VISIBLE);
            h.btnResume.setOnClickListener(v -> { bounce(v); listener.onLaunch(p); });
            h.btnLaunch.setBackgroundResource(R.drawable.bg_btn_danger);
            h.btnLaunch.setImageResource(R.drawable.ic_stop);
            h.btnLaunch.setOnClickListener(v -> { bounce(v); listener.onStop(p); });
        } else {
            h.btnResume.setVisibility(View.GONE);
            h.btnLaunch.setBackgroundResource(isBanned ? R.drawable.bg_btn_danger : R.drawable.bg_btn_primary);
            h.btnLaunch.setImageResource(R.drawable.ic_play);
            h.btnLaunch.setOnClickListener(v -> { bounce(v); listener.onLaunch(p); });
        }

        h.btnCardVault.setOnClickListener(v -> { bounce(v); listener.onVault(p); });
        h.btnMore.setOnClickListener(v -> { bounce(v); listener.onMore(p); });
        h.cardRoot.setOnLongClickListener(v -> { HapticEngine.play(ctx, v, HapticEngine.PATTERN_EDIT_SAVE); listener.onLongPress(pid); return true; });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        LinearLayout cardRoot;
        CheckBox cbSelect;
        ImageView ivStatus;
        TextView tvName, tvStatus, tvMeta, tvToken, tvTimestamps;
        ImageButton btnResume, btnLaunch, btnMore;
        Button btnCardVault;

        VH(@NonNull View v) {
            super(v);
            cardRoot = v.findViewById(R.id.cardRoot);
            cbSelect = v.findViewById(R.id.cbSelect);
            ivStatus = v.findViewById(R.id.ivStatusIcon);
            tvName = v.findViewById(R.id.tvProfileName);
            tvStatus = v.findViewById(R.id.tvProfileStatus);
            tvMeta = v.findViewById(R.id.tvProfileMeta);
            tvToken = v.findViewById(R.id.tvTokenPreview);
            tvTimestamps = v.findViewById(R.id.tvTimestamps);
            btnResume = v.findViewById(R.id.btnResume);
            btnLaunch = v.findViewById(R.id.btnLaunch);
            btnMore = v.findViewById(R.id.btnMore);
            btnCardVault = v.findViewById(R.id.btnCardVault);
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_PROFILEADAPTER_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/BrowserActivity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/BrowserActivity.java"
package com.rafi.browser40;

import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebViewDatabase;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewFeature;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BrowserActivity extends AppCompatActivity {

    public static final String ACTION_STOP_SLOT = "com.rafi.browser40.ACTION_STOP_SLOT";

    private final android.content.BroadcastReceiver stopReceiver = new android.content.BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (intent == null) return;
            String tPid = intent.getStringExtra("pid");
            int tSlot = intent.getIntExtra("slot", -1);
            if ((tPid != null && tPid.equals(activeLoadedPid)) || (tSlot > 0 && tSlot == getSlotNumber()) || intent.getBooleanExtra("stop_all", false)) {
                saveSessionSnapshot();
                if (Build.VERSION.SDK_INT >= 21) finishAndRemoveTask(); else finish();
            }
        }
    };

    private FrameLayout rootFrame, primarySlot, secondarySlot;
    private LinearLayout browserTopBar, brTabStrip, dualDividerBar;
    private TextView tvDualSecondName;
    private EditText etUrl;
    private ProgressBar progressBar;
    private View dimmerOverlay, djCornerFrameBrowser;
    private ImageButton floatingOrb;
    private ValueAnimator djAnimator;

    private final List<WebView> tabs = new ArrayList<>();
    private final List<String> tabTitles = new ArrayList<>();
    private final List<String> tabUrls = new ArrayList<>();
    private int activeTabIdx = 0;

    private WebView secondaryWeb;
    private JSONObject profile;
    private String activeLoadedPid = "";
    private volatile boolean sessionRestored = false;
    private boolean dualViewActive = false;

    private ValueCallback<Uri[]> pendingUpload;
    private PermissionRequest pendingWebPerm;
    private String pendingDlUrl;
    private static final int REQ_UPLOAD = 901, REQ_DL_PERM = 902, REQ_MEDIA_PERM = 903;
    private long lastBackMs = 0L;
    private final Map<String, String> jsCache = new HashMap<>();

    protected int getSlotNumber() { return 0; }
    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void bounce(View v) {
        HapticEngine.play(this, v, HapticEngine.PATTERN_TAP);
        if (!ConfigStore.isBounceAnim(this) || v == null) return;
        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(55).withLayer().withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).withLayer().start()
        ).start();
    }

    private void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        HapticEngine.play(this, HapticEngine.PATTERN_TAP);
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✓", Toast.LENGTH_SHORT).show();
    }

    private String loadAsset(String name) {
        if (jsCache.containsKey(name)) return jsCache.get(name);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(getAssets().open(name), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String l;
            while ((l = br.readLine()) != null) sb.append(l).append("\n");
            br.close();
            String res = sb.toString();
            jsCache.put(name, res);
            return res;
        } catch (Exception e) { return ""; }
    }

    private WebView curWeb() {
        return (tabs.isEmpty() || activeTabIdx < 0 || activeTabIdx >= tabs.size()) ? null : tabs.get(activeTabIdx);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);
        RefreshRateHelper.forceMaxRefreshRate(this);
        setContentView(R.layout.activity_browser);
        android.content.IntentFilter flt = new android.content.IntentFilter(ACTION_STOP_SLOT);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(stopReceiver, flt, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(stopReceiver, flt);

        rootFrame = findViewById(R.id.browserRootFrame);
        browserTopBar = findViewById(R.id.browserTopBar);
        primarySlot = findViewById(R.id.primaryWebSlot);
        secondarySlot = findViewById(R.id.secondaryWebSlot);
        brTabStrip = findViewById(R.id.brTabStrip);
        dualDividerBar = findViewById(R.id.dualDividerBar);
        tvDualSecondName = findViewById(R.id.tvDualSecondName);
        etUrl = findViewById(R.id.etBrUrl);
        progressBar = findViewById(R.id.brProgress);
        dimmerOverlay = findViewById(R.id.dimmerOverlay);
        djCornerFrameBrowser = findViewById(R.id.djCornerFrameBrowser);
        floatingOrb = findViewById(R.id.floatingOrb);

        findViewById(R.id.btnBrBack).setOnClickListener(v -> { bounce(v); onBackPressed(); });
        findViewById(R.id.btnBrSites).setOnClickListener(v -> { bounce(v); showTop10ColorfulSitesModal(false); });
        findViewById(R.id.btnBrHome).setOnClickListener(v -> { bounce(v); minimizeToController(); });
        findViewById(R.id.btnBrStopSlot).setOnClickListener(v -> {
            HapticEngine.play(this, v, HapticEngine.PATTERN_DELETE_WIPE);
            stopAndReturnToController();
        });

        findViewById(R.id.btnDualBack2).setOnClickListener(v -> { bounce(v); if (secondaryWeb != null && secondaryWeb.canGoBack()) secondaryWeb.goBack(); });
        findViewById(R.id.btnDualSites2).setOnClickListener(v -> { bounce(v); showTop10ColorfulSitesModal(true); });
        findViewById(R.id.btnDualReload2).setOnClickListener(v -> { bounce(v); if (secondaryWeb != null) secondaryWeb.reload(); });
        findViewById(R.id.btnDualClose).setOnClickListener(v -> { bounce(v); setDualViewVisible(false); });

        etUrl.setOnEditorActionListener((v, actId, ev) -> {
            if (actId == EditorInfo.IME_ACTION_GO || actId == EditorInfo.IME_ACTION_DONE) {
                navigateSmart(curWeb(), etUrl.getText().toString().trim());
                etUrl.clearFocus();
                return true;
            }
            return false;
        });

        setupClampedGlobalOrb();
        applyBrowserChromeTheme();
        loadFromIntent(getIntent());
    }

    private void applyBrowserChromeTheme() {
        ThemeMorphEngine.ThemeSpec th = ThemeMorphEngine.getActiveTheme(this);
        Typeface tf = ThemeMorphEngine.getFontTypeface(ConfigStore.getFontIndex(this));
        browserTopBar.setBackgroundColor(th.bgBar);
        ThemeMorphEngine.applyFontRecursive(browserTopBar, tf);
        if (djAnimator != null) { djAnimator.cancel(); djAnimator = null; }
        djAnimator = ThemeMorphEngine.attachOptionalDjCornerGlow(djCornerFrameBrowser, ConfigStore.isDjLightingEnabled(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshRateHelper.forceMaxRefreshRate(this);
        applyBrowserChromeTheme();
        syncGlobalOrbState();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        try {
            String raw = intent.getStringExtra("profile_json");
            if (raw != null && !raw.isEmpty()) {
                String inId = new JSONObject(raw).optString("id", "");
                if (!inId.isEmpty() && inId.equals(activeLoadedPid) && !tabs.isEmpty()) {
                    Toast.makeText(this, "⚡ রিজিউম হয়েছে (কোনো রিফ্রেশ ছাড়াই!) ✓", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        } catch (Exception ignored) {}
        saveSessionSnapshot();
        loadFromIntent(intent);
    }

    private void syncGlobalOrbState() {
        dimmerOverlay.setAlpha(ConfigStore.getDimmerAlpha(this));
        floatingOrb.setAlpha(ConfigStore.getOrbOpacity(this));
        rootFrame.post(() -> {
            int pw = rootFrame.getWidth(), ph = rootFrame.getHeight();
            int ow = floatingOrb.getWidth(), oh = floatingOrb.getHeight();
            if (pw > 0 && ph > 0 && ow > 0 && oh > 0) {
                int m = dp(10);
                float maxX = Math.max(m, pw - ow - m);
                float maxY = Math.max(dp(74), ph - oh - m);
                float tx = ConfigStore.getOrbXRatio(this) * maxX;
                float ty = ConfigStore.getOrbYRatio(this) * maxY;
                floatingOrb.setX(Math.max(m, Math.min(maxX, tx)));
                floatingOrb.setY(Math.max(dp(74), Math.min(maxY, ty)));
            }
        });
    }

    private void setupClampedGlobalOrb() {
        floatingOrb.setOnTouchListener(new View.OnTouchListener() {
            float dX, dY, downRawX, downRawY;
            boolean moved;
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                int pw = rootFrame.getWidth(), ph = rootFrame.getHeight(), m = dp(10);
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        dX = v.getX() - ev.getRawX(); dY = v.getY() - ev.getRawY();
                        downRawX = ev.getRawX(); downRawY = ev.getRawY(); moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.hypot(ev.getRawX() - downRawX, ev.getRawY() - downRawY) > dp(6)) moved = true;
                        float maxX = Math.max(m, pw - v.getWidth() - m);
                        float maxY = Math.max(dp(74), ph - v.getHeight() - m);
                        v.setX(Math.max(m, Math.min(maxX, ev.getRawX() + dX)));
                        v.setY(Math.max(dp(74), Math.min(maxY, ev.getRawY() + dY)));
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            bounce(v);
                            showMillionDollarOrbPanel();
                        } else {
                            float maxX2 = Math.max(m, pw - v.getWidth() - m);
                            float maxY2 = Math.max(dp(74), ph - v.getHeight() - m);
                            float snapX = (v.getX() + v.getWidth() / 2f < pw / 2f) ? m : maxX2;
                            v.animate().x(snapX).setDuration(130).withLayer().start();
                            ConfigStore.saveOrbPosRatio(BrowserActivity.this, snapX / Math.max(1f, maxX2), v.getY() / Math.max(1f, maxY2));
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void loadFromIntent(Intent intent) {
        sessionRestored = false;
        String prevPid = activeLoadedPid;
        try {
            String raw = intent.getStringExtra("profile_json");
            profile = (raw != null && !raw.isEmpty()) ? new JSONObject(raw) : ProfileDatabase.createNewProfile(this, 1, "X Main");
        } catch (Exception e) { profile = ProfileDatabase.createNewProfile(this, 1, "X Main"); }

        final String pid = profile.optString("id", "def");
        final boolean fastReuse = pid.equals(prevPid) && !prevPid.isEmpty();
        activeLoadedPid = pid;
        setTaskDescription(new ActivityManager.TaskDescription("Browser 4.0 [#" + getSlotNumber() + "] " + profile.optString("name", "X-PRO")));

        for (WebView w : tabs) { try { w.stopLoading(); w.destroy(); } catch (Exception ignored) {} }
        tabs.clear(); tabTitles.clear(); tabUrls.clear();
        primarySlot.removeAllViews();

        final String fallbackHdr = profile.optString("cookies_header", "");
        final String startUrl = profile.optString("start_url", ConfigStore.getDefaultStartUrl(this));

        CookieVault.restoreAsync(this, pid, fallbackHdr, fastReuse, () -> runOnUiThread(() -> {
            if (isFinishing() || isDestroyed() || !pid.equals(activeLoadedPid)) return;
            sessionRestored = true;
            JSONArray savedTabs = profile.optJSONArray("saved_tabs");
            if (savedTabs != null && savedTabs.length() > 0) {
                for (int i = 0; i < Math.min(savedTabs.length(), 6); i++) {
                    JSONObject t = savedTabs.optJSONObject(i);
                    if (t != null && t.optString("url").startsWith("http")) {
                        createNewTab(t.optString("title", "X Tab"), t.optString("url"), true);
                    }
                }
            }
            if (tabs.isEmpty()) {
                createNewTab("X Home", startUrl.isEmpty() ? "https://x.com/home" : startUrl, true);
            }
            if (ConfigStore.isMultiViewEnabled(this)) setDualViewVisible(true);
            syncGlobalOrbState();
        }));
    }

    private WebView buildHardenedWebView(final JSONObject prof, final boolean isPrimary) {
        final WebView wv = new WebView(this);
        wv.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        wv.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        wv.setInitialScale(prof.optInt("zoom_pct", ConfigStore.getDefaultZoom(this)));

        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        ws.setUseWideViewPort(true);
        ws.setLoadWithOverviewMode(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);
        ws.setSupportMultipleWindows(true);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);

        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.REQUESTED_WITH_HEADER_ALLOW_LIST)) {
                WebSettingsCompat.setRequestedWithHeaderOriginAllowList(ws, Collections.emptySet());
            }
        } catch (Throwable ignored) {}

        String ua = prof.optString("ua", "").trim();
        if (!FingerprintMatrixEngine.isAuthenticUA(ua)) ua = FingerprintMatrixEngine.generateValidatedMobileUA();
        ws.setUserAgentString(ua);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true);
        wv.addJavascriptInterface(new B40Bridge(), "B40Bridge");
        wv.setDownloadListener((u, ua2, cd, mime, len) -> runOnUiThread(() -> triggerDownload(u, mime)));

        wv.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String u = r.getUrl().toString();
                if (u.startsWith("intent://") || u.startsWith("twitter://") || u.startsWith("fb://")) return true;
                if (r.isForMainFrame() && !u.contains("x.com") && !u.contains("twitter.com") && !u.contains("google.com") && !u.contains("twimg.com")) {
                    // External link opens in a NEW TAB so main X post never refreshes or loses scroll!
                    createNewTab("Link", u, true);
                    return true;
                }
                return false;
            }
            @Override public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                super.doUpdateVisitedHistory(view, url, isReload);
                if (isPrimary) {
                    int idx = tabs.indexOf(view);
                    if (idx >= 0 && url != null && url.startsWith("http")) {
                        tabUrls.set(idx, url);
                        if (idx == activeTabIdx && !etUrl.hasFocus()) etUrl.setText(url);
                    }
                }
            }
            @Override public void onPageStarted(WebView v, String url, Bitmap fav) {
                if (isPrimary && tabs.indexOf(v) == activeTabIdx) {
                    if (url != null && url.startsWith("http") && !etUrl.hasFocus()) etUrl.setText(url);
                    progressBar.setProgress(25);
                }
                v.evaluateJavascript(StealthJsBuilder.buildStealth(getApplicationContext(), prof), null);
            }
            @Override public void onPageFinished(WebView v, String url) {
                if (isPrimary && tabs.indexOf(v) == activeTabIdx) {
                    progressBar.setProgress(0);
                    if (url != null && url.startsWith("http") && !etUrl.hasFocus()) etUrl.setText(url);
                    if (sessionRestored && url != null && url.contains("x.com")) saveSessionSnapshot();
                }
                if (url != null && url.startsWith("http") && !url.contains(".mp4")) {
                    HistoryManager.recordVisit(getApplicationContext(), url, v.getTitle(), prof.optString("name", "X-PRO"));
                }
                v.evaluateJavascript(StealthJsBuilder.buildZoomCss(prof.optInt("zoom_pct", ConfigStore.getDefaultZoom(getApplicationContext()))), null);
                String sn = loadAsset("x_sniffer_v4.js");
                if (!sn.isEmpty()) v.evaluateJavascript(sn, null);
                String au = loadAsset("x_automator_v4.js");
                if (!au.isEmpty()) v.evaluateJavascript(au, null);
            }
        });

        wv.setWebChromeClient(new WebChromeClient() {
            @Override public void onProgressChanged(WebView v, int p) {
                if (isPrimary && tabs.indexOf(v) == activeTabIdx) progressBar.setProgress(p >= 100 ? 0 : p);
            }
            @Override public void onReceivedTitle(WebView v, String t) {
                if (isPrimary && t != null && !t.isEmpty()) {
                    int i = tabs.indexOf(v);
                    if (i >= 0) {
                        tabTitles.set(i, t.length() > 11 ? t.substring(0, 11) + ".." : t);
                        renderTabStrip();
                    }
                }
            }
            @Override public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                // Target=_blank links open cleanly in a NEW TAB without refreshing the main post!
                createNewTab("New Tab", "about:blank", false);
                WebView newWv = curWeb();
                if (newWv != null && resultMsg != null && resultMsg.obj instanceof WebView.WebViewTransport) {
                    ((WebView.WebViewTransport) resultMsg.obj).setWebView(newWv);
                    resultMsg.sendToTarget();
                    return true;
                }
                return false;
            }
            @Override public void onPermissionRequest(final PermissionRequest r) {
                runOnUiThread(() -> {
                    if (Build.VERSION.SDK_INT >= 23) {
                        List<String> need = new ArrayList<>();
                        for (String res : r.getResources()) {
                            if (PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res) && checkSelfPermission("android.permission.CAMERA") != PackageManager.PERMISSION_GRANTED) need.add("android.permission.CAMERA");
                            if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res) && checkSelfPermission("android.permission.RECORD_AUDIO") != PackageManager.PERMISSION_GRANTED) need.add("android.permission.RECORD_AUDIO");
                        }
                        if (!need.isEmpty()) {
                            pendingWebPerm = r;
                            requestPermissions(need.toArray(new String[0]), REQ_MEDIA_PERM);
                            return;
                        }
                    }
                    try { r.grant(r.getResources()); } catch (Exception ignored) {}
                });
            }
            @Override public boolean onShowFileChooser(WebView w, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (pendingUpload != null) pendingUpload.onReceiveValue(null);
                pendingUpload = cb;
                Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                in.addCategory(Intent.CATEGORY_OPENABLE);
                in.setType("*/*");
                startActivityForResult(Intent.createChooser(in, "মিডিয়া সিলেক্ট করো"), REQ_UPLOAD);
                return true;
            }
        });
        return wv;
    }

    private void createNewTab(String title, String url, boolean loadNow) {
        WebView wv = buildHardenedWebView(profile, true);
        tabs.add(wv);
        tabTitles.add(title);
        tabUrls.add(url != null ? url : "https://x.com/home");
        // Keep all open tabs attached in primarySlot and toggle visibility for 0ms lag-free tab switching!
        primarySlot.addView(wv);
        switchTab(tabs.size() - 1);
        if (loadNow && url != null && !url.isEmpty() && !"about:blank".equals(url)) wv.loadUrl(url);
    }

    private void switchTab(int idx) {
        if (idx < 0 || idx >= tabs.size()) return;
        activeTabIdx = idx;
        for (int i = 0; i < tabs.size(); i++) {
            tabs.get(i).setVisibility(i == idx ? View.VISIBLE : View.GONE);
        }
        if (!etUrl.hasFocus()) etUrl.setText(tabUrls.get(idx));
        renderTabStrip();
    }

    private void closeTab(int idx) {
        if (tabs.size() <= 1) return;
        WebView w = tabs.remove(idx);
        primarySlot.removeView(w);
        try { w.destroy(); } catch (Exception ignored) {}
        tabTitles.remove(idx); tabUrls.remove(idx);
        if (activeTabIdx >= tabs.size()) activeTabIdx = tabs.size() - 1;
        switchTab(activeTabIdx);
    }

    private void renderTabStrip() {
        brTabStrip.removeAllViews();
        for (int i = 0; i < tabs.size(); i++) {
            final int ti = i; boolean act = (i == activeTabIdx);
            LinearLayout pill = new LinearLayout(this);
            pill.setOrientation(LinearLayout.HORIZONTAL); pill.setGravity(android.view.Gravity.CENTER_VERTICAL);
            pill.setBackgroundResource(act ? R.drawable.bg_btn_cyan : R.drawable.bg_btn_surface);
            pill.setPadding(dp(7), dp(1), dp(6), dp(1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(22));
            lp.setMargins(0, 0, dp(4), 0); pill.setLayoutParams(lp);
            TextView t = new TextView(this);
            t.setText(tabTitles.get(i)); t.setTextColor(act ? Color.parseColor("#060B16") : Color.WHITE); t.setTextSize(9.5f); t.setTypeface(null, Typeface.BOLD);
            t.setOnClickListener(v -> { HapticEngine.play(this, v, HapticEngine.PATTERN_TAP); switchTab(ti); });
            TextView x = new TextView(this);
            x.setText(" ✕"); x.setTextColor(act ? Color.parseColor("#7F1D1D") : Color.parseColor("#FB7185")); x.setTextSize(9.5f); x.setTypeface(null, Typeface.BOLD);
            x.setOnClickListener(v -> { HapticEngine.play(this, v, HapticEngine.PATTERN_TAP); closeTab(ti); });
            pill.addView(t); pill.addView(x); brTabStrip.addView(pill);
        }
        TextView add = new TextView(this);
        add.setText(" + "); add.setTextColor(Color.parseColor("#060B16")); add.setTextSize(11f); add.setTypeface(null, Typeface.BOLD);
        add.setGravity(android.view.Gravity.CENTER); add.setBackgroundResource(R.drawable.bg_btn_primary);
        add.setLayoutParams(new LinearLayout.LayoutParams(dp(26), dp(22)));
        add.setOnClickListener(v -> { HapticEngine.play(this, v, HapticEngine.PATTERN_TAP); createNewTab("X Home", "https://x.com/home", true); });
        brTabStrip.addView(add);
    }

    private void setDualViewVisible(boolean show) {
        dualViewActive = show;
        if (!show) {
            dualDividerBar.setVisibility(View.GONE);
            secondarySlot.setVisibility(View.GONE);
            if (secondaryWeb != null) { try { secondaryWeb.stopLoading(); secondaryWeb.destroy(); } catch (Exception ignored) {} secondaryWeb = null; }
            secondarySlot.removeAllViews();
            return;
        }
        dualDividerBar.setVisibility(View.VISIBLE);
        secondarySlot.setVisibility(View.VISIBLE);
        if (secondaryWeb == null) {
            secondaryWeb = buildHardenedWebView(profile, false);
            secondarySlot.removeAllViews();
            secondarySlot.addView(secondaryWeb);
            tvDualSecondName.setText("⚡ View 2: X Ads Manager");
            secondaryWeb.loadUrl("https://ads.x.com/");
        }
    }

    // 10 IMPORTANT SITES — STRICTLY INSIDE PROFILE BROWSER & FLOATING ORB!
    private void showTop10ColorfulSitesModal(final boolean loadInView2) {
        JSONArray sites = ProfileDatabase.loadTop10Sites(this);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(12), dp(12), dp(12), dp(12));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this);
        head.setText(loadInView2 ? "🌐 View 2-এ কোন সাইট খুলবে?" : "🌐 ১০টি গুরুত্বপূর্ণ X ও সিকিউরিটি সাইট");
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(14f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(10));
        lay.addView(head);

        for (int i = 0; i < sites.length(); i += 2) {
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rlp.setMargins(0, 0, 0, dp(8)); row.setLayoutParams(rlp);
            for (int j = 0; j < 2; j++) {
                if (i + j >= sites.length()) break;
                final JSONObject s = sites.optJSONObject(i + j); if (s == null) continue;
                LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
                c.setBackgroundResource(resolveColorCard(s.optString("color", "cyan")));
                c.setPadding(dp(12), dp(11), dp(12), dp(11));
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                clp.setMargins(dp(3), 0, dp(3), 0); c.setLayoutParams(clp);
                TextView t1 = new TextView(this); t1.setText(s.optString("title")); t1.setTextColor(Color.WHITE); t1.setTextSize(12.2f); t1.setTypeface(null, Typeface.BOLD);
                TextView t2 = new TextView(this); t2.setText(s.optString("sub")); t2.setTextColor(Color.parseColor("#CBD5E1")); t2.setTextSize(10f); t2.setPadding(0, dp(2), 0, 0);
                c.addView(t1); c.addView(t2);
                c.setOnClickListener(v -> {
                    bounce(v); dlg.dismiss();
                    String url = s.optString("url", "https://x.com/home");
                    if (url.contains("/i/profile") && profile != null && !profile.optString("x_user").isEmpty()) url = "https://x.com/" + profile.optString("x_user");
                    if (loadInView2 && secondaryWeb != null) {
                        tvDualSecondName.setText("⚡ View 2: " + s.optString("title"));
                        secondaryWeb.loadUrl(url);
                    } else navigateSmart(curWeb(), url);
                });
                row.addView(c);
            }
            lay.addView(row);
        }
        sv.addView(lay);
        dlg.show();
    }

    private int resolveColorCard(String col) {
        if ("emerald".equals(col)) return R.drawable.bg_card_emerald;
        if ("gold".equals(col)) return R.drawable.bg_card_gold;
        if ("purple".equals(col)) return R.drawable.bg_card_purple;
        if ("pink".equals(col)) return R.drawable.bg_card_pink;
        if ("blue".equals(col)) return R.drawable.bg_card_blue;
        return R.drawable.bg_card_cyan;
    }

    // DEEP DISK FACE CAPTCHA NUCLEAR WIPE + RESET OLD BANNED STATE
    private void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) for (File k : kids) deleteRecursive(k);
        }
        try { f.delete(); } catch (Exception ignored) {}
    }

    private void nuclearFaceCaptchaWipe() {
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        CookieVault.clearVault(this, activeLoadedPid);
        try {
            for (WebView w : tabs) {
                try { w.stopLoading(); w.clearCache(true); w.clearHistory(); w.clearFormData(); w.destroy(); } catch (Exception ignored) {}
            }
            tabs.clear(); tabTitles.clear(); tabUrls.clear();
            primarySlot.removeAllViews();

            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null); cm.removeSessionCookies(null); cm.flush();
            WebStorage.getInstance().deleteAllData();
            try { WebViewDatabase.getInstance(this).clearFormData(); WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword(); } catch (Throwable ignored) {}

            File dataDir = new File(getApplicationInfo().dataDir);
            File[] subDirs = dataDir.listFiles();
            if (subDirs != null) {
                String slotTag = "slot" + getSlotNumber();
                for (File d : subDirs) {
                    String n = d.getName();
                    if (n.contains("webview") && (n.endsWith(slotTag) || getSlotNumber() == 0)) {
                        deleteRecursive(new File(d, "Default/Local Storage"));
                        deleteRecursive(new File(d, "Default/IndexedDB"));
                        deleteRecursive(new File(d, "Default/Service Worker"));
                        deleteRecursive(new File(d, "Default/Session Storage"));
                        deleteRecursive(new File(d, "Default/GPUCache"));
                        deleteRecursive(new File(d, "Default/Cookies"));
                        deleteRecursive(new File(d, "Cache"));
                    }
                }
            }

            JSONObject freshFp = FingerprintMatrixEngine.buildIdentity(activeLoadedPid);
            JSONObject clr = new JSONObject()
                .put("auth_token", "").put("cookies_header", "").put("x_user", "")
                .put("x_status", "NEW")
                .put("saved_tabs", new JSONArray())
                .put("ua", freshFp.optString("ua")).put("device_name", freshFp.optString("device_name")).put("chrome", freshFp.optString("chrome"));
            ProfileDatabase.updateProfileFields(this, activeLoadedPid, clr);
            if (profile != null) {
                profile.put("auth_token", ""); profile.put("cookies_header", ""); profile.put("x_user", ""); profile.put("x_status", "NEW");
                profile.put("ua", freshFp.optString("ua")); profile.put("device_name", freshFp.optString("device_name"));
            }

            createNewTab("X Fresh", "https://x.com/i/flow/signup", true);
            new AlertDialog.Builder(this)
                .setTitle("💣 Deep Face Captcha Wipe সম্পন্ন ✓")
                .setMessage("কুকি, IndexedDB, LocalStorage, ServiceWorker এবং পুরানো ব্যান স্ট্যাটাস রিসেট হয়ে নতুন Chrome " + freshFp.optString("chrome") + " (" + freshFp.optString("device_name") + ") সিড বসেছে!\n\n⚠️ নতুন সাইনআপের আগে SIM Airplane Mode ON/OFF করে IP বদলে নাও:")
                .setPositiveButton("✈️ Airplane Mode", (d, w) -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} })
                .setNegativeButton("ঠিক আছে", null).show();
        } catch (Exception ignored) {}
    }

    // FLOATING ORB CONTROLLER PANEL
    private void showMillionDollarOrbPanel() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(13), dp(13), dp(13), dp(13));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this);
        head.setText("⚡ " + (profile != null ? profile.optString("name") : "X-PRO") + " • " + DailyPointsEngine.getTodayPoints(this) + "/" + DailyPointsEngine.getDailyTarget(this) + " pts");
        head.setTextColor(Color.parseColor("#00E5FF")); head.setTextSize(13.2f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(9));
        lay.addView(head);

        // TOP HIGHLIGHTED HERO CARD: X VIDEO CARD POST!
        LinearLayout heroCard = makeOrbCard("🎬 X Video Card Post (Highlighted)", "card:// XRay + Spintax + Auto Post + Auto Pin (+30 pts)", R.drawable.bg_card_highlight, v -> {
            dlg.dismiss();
            evalCur(loadAsset("x_card_v4.js") + ";if(window.__b40Card)window.__b40Card.open();");
        });
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hlp.setMargins(0, 0, 0, dp(8)); heroCard.setLayoutParams(hlp);
        lay.addView(heroCard);

        // ROW 1: 1-Click All Del + Full-Featured Cookie Editor
        lay.addView(orbRow2(
            makeOrbCard("💣 1-Click All Del", "Deep Face Captcha Wipe + Reset", R.drawable.bg_card_banned, v -> { dlg.dismiss(); nuclearFaceCaptchaWipe(); }),
            makeOrbCard("🍪 Cookie Editor", "Full Editor + Live Check + Copy", R.drawable.bg_card_gold, v -> {
                dlg.dismiss();
                CookieEditorDialog.show(this, profile, true, () -> {
                    CookieVault.restoreAsync(this, activeLoadedPid, profile.optString("cookies_header", ""), false, () -> runOnUiThread(() -> {
                        WebView cw = curWeb(); if (cw != null) cw.loadUrl("https://x.com/home");
                        Toast.makeText(this, "🍪 কুকি আপডেট হয়ে রিলোড হয়েছে ✓", Toast.LENGTH_SHORT).show();
                    }));
                });
            })
        ));

        // ROW 2: 10 Colorful Important X Sites + Video/Image Sniffer
        lay.addView(orbRow2(
            makeOrbCard("🌐 ১০টি X সাইট", "Ads / Home / Profile / Scan", R.drawable.bg_card_cyan, v -> { dlg.dismiss(); showTop10ColorfulSitesModal(false); }),
            makeOrbCard("📥 Video & Image", "High/Med/Low New Tab/Copy/DL", R.drawable.bg_card_emerald, v -> { dlg.dismiss(); evalCur("if(window.__b40Sniff)window.__b40Sniff.scanCurrent();"); })
        ));

        // ROW 3: X Storm Auto Runner + Batch #35 Offline Spintax/Hooks/ID
        lay.addView(orbRow2(
            makeOrbCard("⚡ X Storm Runner", "তুফান স্পিড + মিনিমাইজ/ড্র্যাগ", R.drawable.bg_card_purple, v -> { dlg.dismiss(); showAntiBotPicker(); }),
            makeOrbCard("🎲 Spintax & ID (#35)", "অফলাইন Viral Hook + ID", R.drawable.bg_card_pink, v -> { dlg.dismiss(); showOfflineSpintaxModal(); })
        ));

        // ROW 4: Protected Custom Bookmarklets/JS (RUN ONLY — NO DELETE/EDIT!) + Deduplicated History
        lay.addView(orbRow2(
            makeOrbCard("🔖 Custom JS / BM", "সেফ ১-ট্যাপ রান (নো ডিলিট!)", R.drawable.bg_card_blue, v -> { dlg.dismiss(); showProtectedBookmarkletsDialog(); }),
            makeOrbCard("🕒 History (Dedup)", "Chrome/GoLogin অর্গানাইজড লগ", R.drawable.bg_card_cyan, v -> { dlg.dismiss(); showDedupHistoryModal(); })
        ));

        // ROW 5: Dual Multi-View Toggle + SIM Airplane Mode IP + Self-Audit
        lay.addView(orbRow2(
            makeOrbCard(dualViewActive ? "🪟 Multi-View OFF" : "🪟 Multi-View ON", "২ স্ক্রিনে X ভিউ", R.drawable.bg_card_emerald, v -> { dlg.dismiss(); setDualViewVisible(!dualViewActive); }),
            makeOrbCard("✈️ SIM IP & Audit", "Airplane IP + Cromite চেক", R.drawable.bg_card_purple, v -> {
                dlg.dismiss();
                new AlertDialog.Builder(this).setTitle("🛡️ Security & SIM IP")
                    .setMessage(FingerprintMatrixEngine.getSelfAuditSummary(profile) + "\n\n" + CromiteBridge.getActiveWebViewEngineInfo(this))
                    .setPositiveButton("✈️ Airplane Mode", (d, w) -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} })
                    .setNegativeButton("ঠিক আছে", null).show();
            })
        ));

        // Light Dimmer + Orb Opacity Sliders Card
        LinearLayout slCard = new LinearLayout(this); slCard.setOrientation(LinearLayout.VERTICAL);
        slCard.setBackgroundResource(R.drawable.bg_card_obsidian); slCard.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        slp.setMargins(0, dp(2), 0, dp(9)); slCard.setLayoutParams(slp);

        final TextView tvDim = new TextView(this);
        tvDim.setText("🔆 স্ক্রিন ডিমার (লাইট): " + Math.round(ConfigStore.getDimmerAlpha(this) * 100) + "%");
        tvDim.setTextColor(Color.WHITE); tvDim.setTextSize(11.5f);
        SeekBar sbDim = new SeekBar(this); sbDim.setMax(75); sbDim.setProgress(Math.round(ConfigStore.getDimmerAlpha(this) * 100));
        sbDim.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                float a = p / 100f; ConfigStore.setDimmerAlpha(BrowserActivity.this, a);
                dimmerOverlay.setAlpha(a); tvDim.setText("🔆 স্ক্রিন ডিমার (লাইট): " + p + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });

        final TextView tvOp = new TextView(this);
        tvOp.setText("🔘 ফ্লোটিং বাটন অপাসিটি: " + Math.round(ConfigStore.getOrbOpacity(this) * 100) + "%");
        tvOp.setTextColor(Color.WHITE); tvOp.setTextSize(11.5f); tvOp.setPadding(0, dp(6), 0, 0);
        SeekBar sbOp = new SeekBar(this); sbOp.setMax(75); sbOp.setProgress(Math.max(0, Math.round(ConfigStore.getOrbOpacity(this) * 100) - 25));
        sbOp.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                int pct = p + 25; float a = pct / 100f; ConfigStore.setOrbOpacity(BrowserActivity.this, a);
                floatingOrb.setAlpha(a); tvOp.setText("🔘 ফ্লোটিং বাটন অপাসিটি: " + pct + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        slCard.addView(tvDim); slCard.addView(sbDim); slCard.addView(tvOp); slCard.addView(sbOp);
        lay.addView(slCard);

        Button bClose = new Button(this); bClose.setText("✕ বন্ধ করো"); bClose.setTextColor(Color.WHITE); bClose.setAllCaps(false);
        bClose.setBackgroundResource(R.drawable.bg_btn_danger);
        bClose.setOnClickListener(v -> dlg.dismiss());
        lay.addView(bClose);

        sv.addView(lay);
        dlg.show();
    }

    private LinearLayout orbRow2(View c1, View c2) {
        LinearLayout r = new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(8)); r.setLayoutParams(lp);
        r.addView(c1); r.addView(c2); return r;
    }

    private LinearLayout makeOrbCard(String title, String sub, int bgRes, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(bgRes); c.setPadding(dp(11), dp(10), dp(11), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(dp(3), 0, dp(3), 0); c.setLayoutParams(lp);
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE); t1.setTextSize(12f); t1.setTypeface(null, Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#CBD5E1")); t2.setTextSize(9.8f); t2.setPadding(0, dp(2), 0, 0);
        c.addView(t1); c.addView(t2);
        c.setOnClickListener(v -> { bounce(v); click.onClick(v); }); return c;
    }

    private void showOfflineSpintaxModal() {
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(14), dp(14), dp(14));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView head = new TextView(this); head.setText("🎲 অফলাইন Spintax, Viral Hooks ও ID (#35)");
        head.setTextColor(Color.parseColor("#A855F7")); head.setTextSize(14f); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(8)); lay.addView(head);

        final EditText etOut = new EditText(this);
        etOut.setHint("এখানে জেনারেট/অফলাইন বাটন চাপলে স্পিনট্যাক্স লিখবে...");
        etOut.setTextColor(Color.WHITE); etOut.setHintTextColor(Color.parseColor("#94A3B8"));
        etOut.setBackgroundResource(R.drawable.bg_input_dark); etOut.setPadding(dp(10), dp(10), dp(10), dp(10));
        etOut.setMinLines(4); etOut.setTextSize(12f);
        lay.addView(etOut);

        LinearLayout r1 = orbRow2(
            makeOrbCard("🔥 Viral Hook", "র‍্যান্ডম X ক্যাপশন", R.drawable.bg_card_cyan, v -> etOut.setText(OfflineSpintaxEngine.genViralHook(this))),
            makeOrbCard("💬 Viral Reply", "কমেন্ট ড্রপ টেক্সট", R.drawable.bg_card_emerald, v -> etOut.setText(OfflineSpintaxEngine.genViralReply(this)))
        );
        r1.setPadding(0, dp(8), 0, 0); lay.addView(r1);

        lay.addView(orbRow2(
            makeOrbCard("👤 Offline ID", "নাম + @user + Pass", R.drawable.bg_card_gold, v -> etOut.setText(OfflineSpintaxEngine.genOfflineIdentitySummary(this))),
            makeOrbCard("🎲 Spin {a|b}", "বক্সের স্পিনট্যাক্স ঘোরাও", R.drawable.bg_card_purple, v -> etOut.setText(OfflineSpintaxEngine.spin(etOut.getText().toString())))
        ));

        lay.addView(orbRow2(
            makeOrbCard("📋 কপি করো", "ক্লিপবোর্ডে কপি", R.drawable.bg_card_pink, v -> copyClip("Offline Text", etOut.getText().toString().trim())),
            makeOrbCard("✍️ পেজে বসাও", "X টেক্সট বক্সে ইনসার্ট", R.drawable.bg_card_blue, v -> {
                String t = etOut.getText().toString().trim().replace("\\", "\\\\").replace("'", "\\'").replace("\n", "\\n");
                dlg.dismiss();
                evalCur("(()=>{let tb=document.querySelector('[data-testid=\"tweetTextarea_0\"],[role=\"textbox\"],textarea');if(tb){tb.focus();document.execCommand('insertText',false,'" + t + "');}})();");
            })
        ));

        sv.addView(lay); dlg.show();
    }

    // PROTECTED CUSTOM BOOKMARKLETS INSIDE PROFILE: 1-TAP RUN ONLY! NO DELETE OR EDIT HERE!
    private void showProtectedBookmarkletsDialog() {
        final JSONArray bms = ProfileDatabase.loadBookmarklets(this);
        if (bms.length() == 0) {
            Toast.makeText(this, "কোনো Bookmarklet সেভ নেই — Settings থেকে যোগ করো!", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] names = new String[bms.length()];
        for (int i = 0; i < bms.length(); i++) names[i] = "▶ " + bms.optJSONObject(i).optString("name");
        new AlertDialog.Builder(this)
            .setTitle("🔖 Custom JS / Bookmarklets (Safe Run Mode)")
            .setItems(names, (d, w) -> {
                JSONObject item = bms.optJSONObject(w);
                if (item == null) return;
                String c = item.optString("code", "").trim();
                if (c.startsWith("javascript:")) c = c.substring(11);
                HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                if (c.contains("__b40Card")) evalCur(loadAsset("x_card_v4.js") + ";" + c);
                else evalCur(c);
                Toast.makeText(this, "⚡ রান হয়েছে: " + item.optString("name"), Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("বন্ধ", null)
            .show();
    }

    private void showDedupHistoryModal() {
        final JSONArray hist = HistoryManager.loadHistory(this);
        if (hist.length() == 0) {
            Toast.makeText(this, "এখনো কোনো ব্রাউজিং হিস্ট্রি জমা হয়নি!", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] rows = new String[hist.length()];
        for (int i = 0; i < hist.length(); i++) {
            JSONObject h = hist.optJSONObject(i);
            rows[i] = "🌐 " + h.optString("title") + "\n   🔗 " + h.optString("url") + " • (" + h.optInt("visits", 1) + "x • " + h.optString("time") + ")";
        }
        new AlertDialog.Builder(this)
            .setTitle("🕒 Deduplicated History (" + hist.length() + " Unique Links)")
            .setItems(rows, (d, w) -> {
                JSONObject h = hist.optJSONObject(w);
                if (h != null) createNewTab(h.optString("title", "History"), h.optString("url"), true);
            })
            .setNeutralButton("🗑️ ক্লিয়ার", (d, w) -> {
                HistoryManager.clearHistory(this);
                HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
                Toast.makeText(this, "🗑️ হিস্ট্রি ক্লিয়ার হয়েছে!", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("বন্ধ", null)
            .show();
    }

    private void showAntiBotPicker() {
        String[] modes = {
            "⚡ Storm Mix (Like+Bookmark+Follow+RT)",
            "❤️ Rapid Like (তুফান স্পিড)",
            "🔖 Rapid Bookmark (তুফান স্পিড)",
            "➕ Rapid Follow (ফলোয়ার গ্রোথ)",
            "🔁 Rapid Repost / Retweet",
            "💬 Auto Smart Reply (Spintax)",
            "👀 Auto Feed Scroll & Engagement Boost",
            "🧹 Unfollow / Unlike ক্লিনার"
        };
        final String[] keys = {"mix", "like", "bookmark", "follow", "retweet", "reply", "scroll", "unfollow"};
        new AlertDialog.Builder(this).setTitle("⚡ X Storm Automation (তুফান গতি)")
            .setItems(modes, (d, w) -> {
                String code = loadAsset("x_automator_v4.js") + ";if(window.__b40Auto)window.__b40Auto.open('" + keys[w] + "','" + modes[w].substring(0, Math.min(24, modes[w].length())) + "');";
                evalCur(code);
            }).setNegativeButton("বাতিল", null).show();
    }

    private void evalCur(String js) {
        WebView w = curWeb();
        if (w != null && js != null && !js.isEmpty()) w.evaluateJavascript(js, null);
    }

    private void navigateSmart(WebView w, String in) {
        if (w == null || in.isEmpty()) return;
        if (in.startsWith("http://") || in.startsWith("https://")) w.loadUrl(in);
        else if (!in.contains(" ") && in.contains(".")) w.loadUrl("https://" + in);
        else { try { w.loadUrl("https://www.google.com/search?q=" + URLEncoder.encode(in, "UTF-8")); } catch (Exception e) { w.loadUrl("https://www.google.com/search?q=" + in); } }
    }

    private void saveSessionSnapshot() {
        if (!sessionRestored || activeLoadedPid.isEmpty()) return;
        CookieVault.snapshot(this, activeLoadedPid);
        try {
            JSONArray saved = new JSONArray();
            for (int i = 0; i < tabUrls.size(); i++) {
                String u = tabUrls.get(i);
                if (u != null && u.startsWith("http")) saved.put(new JSONObject().put("title", tabTitles.get(i)).put("url", u));
            }
            if (saved.length() > 0) ProfileDatabase.updateProfileFields(this, activeLoadedPid, new JSONObject().put("saved_tabs", saved));
        } catch (Exception ignored) {}
    }

    private void minimizeToController() {
        saveSessionSnapshot();
        ConfigStore.setLastReturnedProfile(this, activeLoadedPid, "MINIMIZED");
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
    }

    private void stopAndReturnToController() {
        saveSessionSnapshot();
        String pid = activeLoadedPid;
        SlotManager.stopAndGetSlot(this, pid);
        ConfigStore.setLastReturnedProfile(this, pid, "STOPPED");
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        if (Build.VERSION.SDK_INT >= 21) finishAndRemoveTask();
        else finish();
    }

    private void triggerDownload(String url, String mime) {
        if (Build.VERSION.SDK_INT < 29 && Build.VERSION.SDK_INT >= 23 && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != PackageManager.PERMISSION_GRANTED) {
            pendingDlUrl = url;
            requestPermissions(new String[]{"android.permission.WRITE_EXTERNAL_STORAGE"}, REQ_DL_PERM);
            return;
        }
        WebView cw = curWeb();
        String ua = cw != null ? cw.getSettings().getUserAgentString() : FingerprintMatrixEngine.generateValidatedMobileUA();
        HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
        Toast.makeText(this, CleanDownloader.startCleanDownload(this, url, mime, ua), Toast.LENGTH_LONG).show();
    }

    private Uri copyToCache(Uri src) {
        try {
            String fn = "up40_" + System.currentTimeMillis();
            Cursor c = getContentResolver().query(src, null, null, null, null);
            if (c != null) {
                if (c.moveToFirst()) {
                    int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx >= 0 && c.getString(idx) != null) fn = c.getString(idx).replaceAll("[^a-zA-Z0-9._-]", "_");
                }
                c.close();
            }
            File dir = new File(getCacheDir(), "uploads"); if (!dir.exists()) dir.mkdirs();
            File dst = new File(dir, fn);
            InputStream is = getContentResolver().openInputStream(src); if (is == null) return src;
            FileOutputStream fos = new FileOutputStream(dst);
            byte[] b = new byte[8192]; int n;
            while ((n = is.read(b)) > 0) fos.write(b, 0, n);
            fos.close(); is.close();
            return Uri.fromFile(dst);
        } catch (Exception e) { return src; }
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_UPLOAD && pendingUpload != null) {
            pendingUpload.onReceiveValue((res == RESULT_OK && data != null && data.getData() != null) ? new Uri[]{ copyToCache(data.getData()) } : null);
            pendingUpload = null;
        }
    }

    @Override public void onRequestPermissionsResult(int req, String[] p, int[] g) {
        super.onRequestPermissionsResult(req, p, g);
        if (req == REQ_DL_PERM && pendingDlUrl != null) { String u = pendingDlUrl; pendingDlUrl = null; triggerDownload(u, null); }
        if (req == REQ_MEDIA_PERM && pendingWebPerm != null) {
            try { pendingWebPerm.grant(pendingWebPerm.getResources()); } catch (Exception ignored) {}
            pendingWebPerm = null;
        }
    }

    @Override public void onBackPressed() {
        WebView cw = curWeb();
        if (cw != null && cw.canGoBack()) { cw.goBack(); return; }
        if (tabs.size() > 1) { closeTab(activeTabIdx); return; }
        long now = System.currentTimeMillis();
        if (now - lastBackMs < 2000) minimizeToController();
        else { lastBackMs = now; Toast.makeText(this, "← আবার Back চাপলে কন্ট্রোলারে মিনিমাইজ হবে", Toast.LENGTH_SHORT).show(); }
    }

    @Override protected void onPause() { super.onPause(); saveSessionSnapshot(); }

    @Override protected void onDestroy() {
        try { unregisterReceiver(stopReceiver); } catch (Exception ignored) {}
        if (djAnimator != null) djAnimator.cancel();
        saveSessionSnapshot();
        for (WebView w : tabs) { try { w.destroy(); } catch (Exception ignored) {} }
        tabs.clear();
        if (secondaryWeb != null) { try { secondaryWeb.destroy(); } catch (Exception ignored) {} }
        super.onDestroy();
    }

    private class B40Bridge {
        @JavascriptInterface public void onUserDetected(String u) {
            if (u == null || u.trim().isEmpty() || !sessionRestored || activeLoadedPid.isEmpty()) return;
            final String clean = u.trim().replace("@", "");
            final String pidSnap = activeLoadedPid;
            new Thread(() -> {
                String liveCheck = AccountCheckerEngine.checkPublicUserSafe(clean);
                final String nextSt = "SUSPENDED".equals(liveCheck) ? "SUSPENDED" : "LIVE";
                try {
                    if (profile != null && pidSnap.equals(profile.optString("id"))) {
                        profile.put("x_user", clean);
                        profile.put("x_status", nextSt);
                    }
                    ProfileDatabase.updateProfileFields(getApplicationContext(), pidSnap,
                        new JSONObject().put("x_user", clean).put("x_status", nextSt));
                } catch (Exception ignored) {}
            }).start();
        }
        @JavascriptInterface public void onAccountSuspended() {
            if (!sessionRestored || activeLoadedPid.isEmpty()) return;
            try { if (profile != null) profile.put("x_status", "SUSPENDED"); } catch (Exception ignored) {}
            ProfileDatabase.updateProfileField(getApplicationContext(), activeLoadedPid, "x_status", "SUSPENDED");
            runOnUiThread(() -> {
                HapticEngine.play(BrowserActivity.this, HapticEngine.PATTERN_SUSPENDED);
                Toast.makeText(BrowserActivity.this, "⚠️ অ্যাকাউন্ট SUSPENDED/LOCKED ধরা পড়েছে!", Toast.LENGTH_LONG).show();
            });
        }
        @JavascriptInterface public void awardPoints(int pts, String label) {
            final String msg = DailyPointsEngine.award(getApplicationContext(), pts, label);
            runOnUiThread(() -> {
                HapticEngine.play(BrowserActivity.this, HapticEngine.PATTERN_FUNNY);
                Toast.makeText(BrowserActivity.this, msg, Toast.LENGTH_SHORT).show();
            });
        }
        @JavascriptInterface public void openInNewTab(String u) {
            if (u != null && u.startsWith("http")) {
                runOnUiThread(() -> {
                    HapticEngine.play(BrowserActivity.this, HapticEngine.PATTERN_TAP);
                    createNewTab("Media", u, true);
                });
            }
        }
        @JavascriptInterface public void downloadUrl(String u) {
            if (u != null && u.startsWith("http")) runOnUiThread(() -> triggerDownload(u, "video/mp4"));
        }
        @JavascriptInterface public void copyText(String lbl, String txt) {
            runOnUiThread(() -> copyClip(lbl, txt));
        }
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_BROWSERACTIVITY_JAVA

mkdir -p "$ROOT/app/src/main/java/com/rafi/browser40"
echo "🔧 [v2 Patch] Writing app/src/main/java/com/rafi/browser40/MainActivity.java..."
cat << 'B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_MAINACTIVITY_JAVA' > "$ROOT/app/src/main/java/com/rafi/browser40/MainActivity.java"
package com.rafi.browser40;

import android.animation.ValueAnimator;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Parcelable;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private FrameLayout rootMainFrame;
    private LinearLayout rootMain, topBarMain, bottomBarMain;
    private View viewProfiles, viewMotivation, viewControlHub, bulkActionBar, djCornerFrameMain;
    private LinearLayout folderStrip, motivationContainer, controlHubContainer;
    private TextView tvAppTitle, tvEngineBadge, tvTrashCount, tvBulkLabel, tvStatTotal, tvStatRunning, tvStatLive, tvStatBanned;
    private Button btnBulkHub;
    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvProfiles;
    private LinearLayoutManager layoutManager;
    private ProfileAdapter adapter;
    private Parcelable savedRvState = null;
    private ValueAnimator djAnimator;

    private JSONArray profiles = new JSONArray(), trash = new JSONArray();
    private List<String> folders = new ArrayList<>();
    private final Set<String> selectedIds = new HashSet<>();

    private String currentFolder = "All", searchQuery = "", statusFilter = "ALL";
    private boolean selectMode = false;
    private int activeTab = 0;
    private int displayHz = 60;
    private EditText activeImportInput = null;
    private static final int REQ_IMPORT_FILE = 812;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable morphWatcher = new Runnable() {
        @Override public void run() {
            if (ThemeMorphEngine.checkAndAutoMorphIfDue(MainActivity.this)) {
                HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_MORPH);
                applyThemeAndFont();
                refreshAll();
                if (activeTab == 2) renderControlHubTab();
                Toast.makeText(MainActivity.this, "🎭 ৩০ মিনিট পূর্ণ — নতুন ৩ডি থিম ও ফন্ট অটো-চেঞ্জ হয়েছে!", Toast.LENGTH_SHORT).show();
            }
            handler.postDelayed(this, 30000L);
        }
    };

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void bounce(View v) {
        HapticEngine.play(this, v, HapticEngine.PATTERN_TAP);
        if (!ConfigStore.isBounceAnim(this) || v == null) return;
        v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(55).withLayer().withEndAction(() ->
            v.animate().scaleX(1f).scaleY(1f).setDuration(80).withLayer().start()
        ).start();
    }

    private void copyClip(String lbl, String val) {
        if (val == null || val.trim().isEmpty()) { Toast.makeText(this, lbl + " খালি!", Toast.LENGTH_SHORT).show(); return; }
        ((android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(lbl, val));
        HapticEngine.play(this, HapticEngine.PATTERN_TAP);
        Toast.makeText(this, "📋 " + lbl + " কপি হয়েছে ✓", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        displayHz = RefreshRateHelper.forceMaxRefreshRate(this);
        setContentView(R.layout.activity_main);

        rootMainFrame = findViewById(R.id.rootMainFrame);
        rootMain = findViewById(R.id.rootMain);
        topBarMain = findViewById(R.id.topBarMain);
        bottomBarMain = findViewById(R.id.bottomBarMain);
        djCornerFrameMain = findViewById(R.id.djCornerFrameMain);

        viewProfiles = findViewById(R.id.viewProfiles);
        viewMotivation = findViewById(R.id.viewMotivation);
        viewControlHub = findViewById(R.id.viewControlHub);
        bulkActionBar = findViewById(R.id.bulkActionBar);
        folderStrip = findViewById(R.id.folderStrip);
        motivationContainer = findViewById(R.id.motivationContainer);
        controlHubContainer = findViewById(R.id.controlHubContainer);

        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvEngineBadge = findViewById(R.id.tvEngineBadge);
        tvTrashCount = findViewById(R.id.tvTrashCount);
        tvBulkLabel = findViewById(R.id.tvBulkLabel);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatRunning = findViewById(R.id.tvStatRunning);
        tvStatLive = findViewById(R.id.tvStatLive);
        tvStatBanned = findViewById(R.id.tvStatBanned);
        btnBulkHub = findViewById(R.id.btnBulkHub);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        rvProfiles = findViewById(R.id.rvProfiles);

        swipeRefresh.setColorSchemeColors(Color.parseColor("#00E5FF"), Color.parseColor("#10B981"));
        swipeRefresh.setProgressBackgroundColorSchemeColor(Color.parseColor("#111B30"));
        swipeRefresh.setOnRefreshListener(() -> {
            HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
            savedRvState = layoutManager.onSaveInstanceState();
            reloadData();
            refreshAll();
            swipeRefresh.setRefreshing(false);
            Toast.makeText(this, "↻ প্রোফাইল লিস্ট রিফ্রেশ হয়েছে ✓", Toast.LENGTH_SHORT).show();
        });

        layoutManager = new LinearLayoutManager(this);
        rvProfiles.setLayoutManager(layoutManager);
        rvProfiles.setHasFixedSize(true);
        rvProfiles.setItemViewCacheSize(30);
        adapter = new ProfileAdapter(this, new ProfileAdapter.Listener() {
            @Override public void onLaunch(JSONObject p) { launchSingleProfile(p); }
            @Override public void onStop(JSONObject p) { stopSingleProfileSilently(p); }
            @Override public void onVault(JSONObject p) {
                CookieEditorDialog.show(MainActivity.this, p, false, () -> {
                    reloadData();
                    refreshAll();
                    if (ConfigStore.isAutoUserCheckEnabled(MainActivity.this) && (!p.optString("x_user").isEmpty() || !p.optString("auth_token").isEmpty())) {
                        runSafeLiveChecker(Collections.singletonList(p.optString("id")));
                    } else {
                        Toast.makeText(MainActivity.this, "🍪 ভল্ট ও কুকি সেভ হয়েছে ✓", Toast.LENGTH_SHORT).show();
                    }
                });
            }
            @Override public void onMore(JSONObject p) { showProfileOptions(p); }
            @Override public void onToggleSelect(String pid, boolean ch) {
                if (ch) selectedIds.add(pid); else selectedIds.remove(pid);
                btnBulkHub.setText("⚡ বাল্ক (" + selectedIds.size() + ")");
            }
            @Override public void onLongPress(String pid) {
                selectMode = true; selectedIds.add(pid); refreshAll();
            }
        });
        rvProfiles.setAdapter(adapter);

        findViewById(R.id.btnTopHistory).setOnClickListener(v -> { bounce(v); showGlobalDedupHistoryDialog(); });
        findViewById(R.id.btnTopTrash).setOnClickListener(v -> { bounce(v); showTrashManagerDialog(); });
        findViewById(R.id.btnTopBulk).setOnClickListener(v -> {
            bounce(v); selectMode = !selectMode;
            if (!selectMode) selectedIds.clear();
            refreshAll();
        });
        findViewById(R.id.btnSelectAll).setOnClickListener(v -> {
            bounce(v);
            for (JSONObject o : getFilteredProfiles()) selectedIds.add(o.optString("id"));
            refreshAll();
        });
        findViewById(R.id.btnBulkImport).setOnClickListener(v -> { bounce(v); showBulkImportDialog(); });
        findViewById(R.id.btnBulkLaunch10).setOnClickListener(v -> { bounce(v); launchBatchAtomic(true); });
        btnBulkHub.setOnClickListener(v -> { bounce(v); showBulkActionHub(); });

        findViewById(R.id.statTotal).setOnClickListener(v -> { statusFilter = "ALL"; refreshAll(); });
        findViewById(R.id.statRunning).setOnClickListener(v -> showActiveSlotsDialog());
        findViewById(R.id.statLive).setOnClickListener(v -> { statusFilter = "LIVE"; refreshAll(); });
        findViewById(R.id.statBanned).setOnClickListener(v -> { statusFilter = "SUSPENDED"; refreshAll(); });

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { searchQuery = s.toString().trim().toLowerCase(); bindRecycler(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        findViewById(R.id.btnFolderManager).setOnClickListener(v -> { bounce(v); showBulkFolderManager(); });
        findViewById(R.id.btnQuickRun10).setOnClickListener(v -> { bounce(v); launchBatchAtomic(false); });

        findViewById(R.id.navProfiles).setOnClickListener(v -> { bounce(v); switchTab(0); });
        findViewById(R.id.navMotivation).setOnClickListener(v -> { bounce(v); switchTab(1); });
        findViewById(R.id.fabCreate).setOnClickListener(v -> { bounce(v); showCreateOrImportDialog(); });
        findViewById(R.id.navControlHub).setOnClickListener(v -> { bounce(v); switchTab(2); });

        askNonIntrusivePermissions();
    }

    private void applyThemeAndFont() {
        ThemeMorphEngine.ThemeSpec th = ThemeMorphEngine.getActiveTheme(this);
        Typeface tf = ThemeMorphEngine.getFontTypeface(ConfigStore.getFontIndex(this));
        rootMainFrame.setBackgroundColor(th.bgMain);
        rootMain.setBackgroundColor(th.bgMain);
        topBarMain.setBackgroundColor(th.bgBar);
        bottomBarMain.setBackgroundColor(th.bgBar);
        tvAppTitle.setTextColor(th.txtPrimary);
        tvEngineBadge.setTextColor(th.accent1);
        ThemeMorphEngine.applyFontRecursive(rootMain, tf);

        if (djAnimator != null) { djAnimator.cancel(); djAnimator = null; }
        djAnimator = ThemeMorphEngine.attachOptionalDjCornerGlow(djCornerFrameMain, ConfigStore.isDjLightingEnabled(this));
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(morphWatcher);
        if (layoutManager != null) savedRvState = layoutManager.onSaveInstanceState();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayHz = RefreshRateHelper.forceMaxRefreshRate(this);
        ThemeMorphEngine.checkAndAutoMorphIfDue(this);
        applyThemeAndFont();
        handler.removeCallbacks(morphWatcher);
        handler.postDelayed(morphWatcher, 30000L);

        reloadData();
        if (profiles.length() == 0) {
            for (int i = 1; i <= 3; i++) profiles.put(ProfileDatabase.createNewProfile(this, i, "X Main"));
            ProfileDatabase.saveProfiles(this, profiles);
        }

        // Exact scroll memory + bounce/wiggle highlight on return from Profile #8 / #20 / etc.!
        String[] ret = ConfigStore.consumeLastReturnedProfile(this);
        final String returnedPid = ret[0];
        final String returnedAction = ret[1];
        if (!returnedPid.isEmpty()) {
            currentFolder = "All";
            statusFilter = "ALL";
            searchQuery = "";
            if (activeTab != 0) switchTab(0);
            adapter.setHighlightPid(returnedPid, returnedAction);
        }
        refreshAll();

        if (!returnedPid.isEmpty()) {
            rvProfiles.post(() -> {
                int pos = adapter.indexOfPid(returnedPid);
                if (pos >= 0) {
                    layoutManager.scrollToPositionWithOffset(pos, dp(68));
                    rvProfiles.postDelayed(() -> adapter.notifyItemChanged(pos), 70);
                }
            });
        } else if (savedRvState != null) {
            rvProfiles.post(() -> layoutManager.onRestoreInstanceState(savedRvState));
        }

        if (activeTab == 1) renderMotivationTab();
        else if (activeTab == 2) renderControlHubTab();
    }

    private void askNonIntrusivePermissions() {
        if (Build.VERSION.SDK_INT >= 23) {
            List<String> req = new ArrayList<>();
            if (Build.VERSION.SDK_INT >= 33) {
                req.add("android.permission.POST_NOTIFICATIONS");
                req.add("android.permission.READ_MEDIA_IMAGES");
                req.add("android.permission.READ_MEDIA_VIDEO");
            } else {
                req.add("android.permission.WRITE_EXTERNAL_STORAGE");
                req.add("android.permission.READ_EXTERNAL_STORAGE");
            }
            List<String> need = new ArrayList<>();
            for (String p : req) if (checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED) need.add(p);
            if (!need.isEmpty()) requestPermissions(need.toArray(new String[0]), 201);
        }
    }

    private void reloadData() {
        profiles = ProfileDatabase.loadProfiles(this);
        trash = ProfileDatabase.loadTrash(this);
        folders = ProfileDatabase.loadFolders(this);
    }

    private void switchTab(int idx) {
        activeTab = idx;
        viewProfiles.setVisibility(idx == 0 ? View.VISIBLE : View.GONE);
        viewMotivation.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
        viewControlHub.setVisibility(idx == 2 ? View.VISIBLE : View.GONE);

        findViewById(R.id.navProfiles).setBackgroundResource(idx == 0 ? R.drawable.bg_btn_surface : 0);
        findViewById(R.id.navMotivation).setBackgroundResource(idx == 1 ? R.drawable.bg_btn_surface : 0);
        findViewById(R.id.navControlHub).setBackgroundResource(idx == 2 ? R.drawable.bg_btn_surface : 0);

        if (idx == 1) renderMotivationTab();
        else if (idx == 2) renderControlHubTab();
        else refreshAll();
    }

    private void refreshAll() {
        int pts = DailyPointsEngine.getTodayPoints(this), tgt = DailyPointsEngine.getDailyTarget(this);
        tvEngineBadge.setText(displayHz + "Hz • " + DailyPointsEngine.getRankBadge(this) + " • " + pts + "/" + tgt + " pts");
        tvTrashCount.setText(String.valueOf(trash.length()));
        tvBulkLabel.setText(selectMode ? "✕" : "Bulk");
        bulkActionBar.setVisibility(selectMode ? View.VISIBLE : View.GONE);
        btnBulkHub.setText("⚡ বাল্ক (" + selectedIds.size() + ")");

        int tot = profiles.length(), live = 0, dead = 0;
        for (int i = 0; i < tot; i++) {
            String st = profiles.optJSONObject(i).optString("x_status", "NEW");
            if ("LIVE".equals(st)) live++; else if ("SUSPENDED".equals(st) || "DEAD".equals(st)) dead++;
        }
        tvStatTotal.setText(String.valueOf(tot));
        tvStatRunning.setText(SlotManager.count(this) + "/10");
        tvStatLive.setText(String.valueOf(live));
        tvStatBanned.setText(String.valueOf(dead));

        renderFolderStrip();
        bindRecycler();
    }

    private void renderFolderStrip() {
        folderStrip.removeAllViews();
        for (final String f : folders) {
            boolean act = f.equals(currentFolder);
            Button b = new Button(this);
            b.setText(f); b.setAllCaps(false); b.setTextSize(11f);
            b.setTextColor(act ? Color.parseColor("#060B16") : Color.WHITE);
            b.setBackgroundResource(act ? R.drawable.bg_btn_cyan : R.drawable.bg_btn_surface);
            b.setPadding(dp(11), dp(3), dp(11), dp(3));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(32));
            lp.setMargins(0, 0, dp(5), 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> { bounce(v); currentFolder = f; refreshAll(); });
            folderStrip.addView(b);
        }
    }

    private List<JSONObject> getFilteredProfiles() {
        List<JSONObject> pinned = new ArrayList<>(), rest = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
            if (!"All".equals(currentFolder) && !currentFolder.equals(o.optString("folder", "X Main"))) continue;
            String st = o.optString("x_status", "NEW");
            if ("LIVE".equals(statusFilter) && !"LIVE".equals(st)) continue;
            if ("SUSPENDED".equals(statusFilter) && !"SUSPENDED".equals(st) && !"DEAD".equals(st)) continue;
            if (!searchQuery.isEmpty()) {
                String hay = (o.optString("name") + " " + o.optString("x_user") + " " + o.optString("auth_token") + " " + o.optString("note")).toLowerCase();
                if (!hay.contains(searchQuery)) continue;
            }
            if (o.optBoolean("pinned", false)) pinned.add(o); else rest.add(o);
        }
        pinned.addAll(rest);
        return pinned;
    }

    private void bindRecycler() {
        adapter.submitData(getFilteredProfiles(), selectMode, selectedIds);
    }

    private void launchSingleProfile(JSONObject p) {
        if (layoutManager != null) savedRvState = layoutManager.onSaveInstanceState();
        if (ConfigStore.isUseCromiteCustomTabs(this) && CromiteBridge.isCromiteBrowserInstalled(this)) {
            CromiteBridge.openInCromiteCustomTab(this, p.optString("start_url", "https://x.com/home"));
            return;
        }
        int slot = SlotManager.allocateSlot(this, p);
        if (slot < 1) {
            Toast.makeText(this, "⚠️ সর্বোচ্চ ১০টি স্লট চালু আছে — আগে Active থেকে বন্ধ করো!", Toast.LENGTH_LONG).show();
            return;
        }
        DailyPointsEngine.award(this, 10, "Open Profile");
        Intent in = new Intent(this, SlotManager.getSlotClass(slot));
        in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        in.putExtra("profile_json", p.toString());
        startActivity(in);
    }

    private void stopSingleProfileSilently(JSONObject p) {
        if (layoutManager != null) savedRvState = layoutManager.onSaveInstanceState();
        String pid = p.optString("id");
        String name = p.optString("name", "Profile");
        int slot = SlotManager.stopAndGetSlot(this, pid);
        if (slot > 0) {
            Intent br = new Intent(BrowserActivity.ACTION_STOP_SLOT);
            br.setPackage(getPackageName());
            br.putExtra("pid", pid);
            br.putExtra("slot", slot);
            sendBroadcast(br);
            if (Build.VERSION.SDK_INT >= 21) {
                try {
                    ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                    if (am != null) {
                        String targetCls = SlotManager.getSlotClass(slot).getName();
                        for (ActivityManager.AppTask t : am.getAppTasks()) {
                            ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                            if (info != null && info.baseIntent != null && info.baseIntent.getComponent() != null
                                    && targetCls.equals(info.baseIntent.getComponent().getClassName())) {
                                t.finishAndRemoveTask();
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
        }
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        refreshAll();
        if (savedRvState != null) rvProfiles.post(() -> layoutManager.onRestoreInstanceState(savedRvState));
        Toast.makeText(this, "⏹ ব্যাকগ্রাউন্ডে বন্ধ হয়েছে: " + name, Toast.LENGTH_SHORT).show();
    }

    private void stopAllSlotsSilently() {
        SlotManager.stopAll(this);
        Intent br = new Intent(BrowserActivity.ACTION_STOP_SLOT);
        br.setPackage(getPackageName());
        br.putExtra("stop_all", true);
        sendBroadcast(br);
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                if (am != null) {
                    for (ActivityManager.AppTask t : am.getAppTasks()) {
                        ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                        if (info != null && info.baseIntent != null && info.baseIntent.getComponent() != null
                                && info.baseIntent.getComponent().getClassName().contains("BrowserSlot")) {
                            t.finishAndRemoveTask();
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        refreshAll();
    }

    private void launchBatchAtomic(boolean onlySelected) {
        int freeSlots = 10 - SlotManager.count(this);
        if (freeSlots <= 0) {
            Toast.makeText(this, "⚠️ সর্বোচ্চ ১০টি Active স্লট পূর্ণ আছে!", Toast.LENGTH_LONG).show();
            return;
        }
        List<JSONObject> targets = new ArrayList<>();
        for (JSONObject o : getFilteredProfiles()) {
            if (onlySelected && !selectedIds.contains(o.optString("id"))) continue;
            if (!SlotManager.isRunning(this, o.optString("id"))) targets.add(o);
            if (targets.size() >= freeSlots) break;
        }
        if (targets.isEmpty()) {
            Toast.makeText(this, "⚠️ রান করার মতো নতুন প্রোফাইল নেই!", Toast.LENGTH_SHORT).show();
            return;
        }
        List<Intent> batch = new ArrayList<>();
        for (JSONObject p : targets) {
            int slot = SlotManager.allocateSlot(this, p);
            if (slot > 0) {
                Intent in = new Intent(this, SlotManager.getSlotClass(slot));
                in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                in.putExtra("profile_json", p.toString());
                batch.add(in);
            }
        }
        if (!batch.isEmpty()) {
            DailyPointsEngine.award(this, batch.size() * 10, "Batch Launch x" + batch.size());
            HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
            startActivities(batch.toArray(new Intent[0]));
            Toast.makeText(this, "🚀 " + batch.size() + "টি আলাদা প্রোফাইল স্লট চালু হয়েছে ✓", Toast.LENGTH_LONG).show();
        }
    }

    private void showActiveSlotsDialog() {
        final List<String> pids = SlotManager.getRunningPids(this);
        if (pids.isEmpty()) { Toast.makeText(this, "কোনো স্লট চালু নেই!", Toast.LENGTH_SHORT).show(); return; }
        final List<JSONObject> found = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i);
            if (o != null && pids.contains(o.optString("id"))) found.add(o);
        }
        String[] labels = new String[found.size()];
        for (int i = 0; i < found.size(); i++) labels[i] = "🟢 " + found.get(i).optString("name") + " (" + found.get(i).optString("last_opened") + ")";
        new AlertDialog.Builder(this).setTitle("🟢 অ্যাক্টিভ স্লট (" + found.size() + "/10)")
            .setItems(labels, (d, w) -> launchSingleProfile(found.get(w)))
            .setNeutralButton("⏹ সব বন্ধ করো", (d, w) -> stopAllSlotsSilently())
            .setNegativeButton("বন্ধ", null).show();
    }

    private void nuclearWipeProfile(JSONObject p) {
        String pid = p.optString("id");
        stopSingleProfileSilently(p);
        CookieVault.clearVault(this, pid);
        try {
            JSONObject fp = FingerprintMatrixEngine.buildIdentity(pid);
            JSONObject clr = new JSONObject()
                .put("auth_token", "").put("cookies_header", "").put("x_user", "")
                .put("x_status", "NEW").put("saved_tabs", new JSONArray())
                .put("ua", fp.optString("ua")).put("device_name", fp.optString("device_name")).put("chrome", fp.optString("chrome"));
            ProfileDatabase.updateProfileFields(this, pid, clr);
            reloadData(); refreshAll();
            HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
            Toast.makeText(this, "🧹 Nuclear Wipe সম্পন্ন — ব্যান স্ট্যাটাস রিসেট ও নতুন সিড সেট ✓", Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {}
    }

    // BULK IMPORT DIALOG (Paste Multi-Line OR Pick .txt / .json File!)
    private void showBulkImportDialog() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this);
        lay.setOrientation(LinearLayout.VERTICAL);
        lay.setPadding(dp(14), dp(14), dp(14), dp(14));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView h = new TextView(this);
        h.setText("📥 Bulk Import (100+ আইডি / টোকেন / কুকি / JSON)");
        h.setTextColor(Color.parseColor("#F59E0B")); h.setTextSize(14f); h.setTypeface(null, Typeface.BOLD);
        h.setPadding(0, 0, 0, dp(6));
        lay.addView(h);

        TextView sub = new TextView(this);
        sub.setText("প্রতি লাইনে ১টি করে দাও: user:pass:token অথবা auth_token=... অথবা name=val; কুকি অথবা JSON Array");
        sub.setTextColor(Color.parseColor("#94A3B8")); sub.setTextSize(11f);
        sub.setPadding(0, 0, 0, dp(8));
        lay.addView(sub);

        final Spinner spF = new Spinner(this);
        List<String> fOpts = new ArrayList<>();
        for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
        if (fOpts.isEmpty()) fOpts.add("X Main");
        spF.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, fOpts));
        lay.addView(spF);

        final EditText etBulk = new EditText(this);
        etBulk.setHint("user1:pass1:token1\nuser2:pass2:token2\nauth_token=xxxx;\n...");
        etBulk.setTextColor(Color.WHITE); etBulk.setHintTextColor(Color.parseColor("#64748B"));
        etBulk.setBackgroundResource(R.drawable.bg_input_dark);
        etBulk.setPadding(dp(10), dp(10), dp(10), dp(10));
        etBulk.setMinLines(6); etBulk.setTextSize(11.5f);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        elp.setMargins(0, dp(8), 0, dp(8)); etBulk.setLayoutParams(elp);
        lay.addView(etBulk);
        activeImportInput = etBulk;

        final CheckBox cbAutoCheck = new CheckBox(this);
        cbAutoCheck.setText("⚡ ইমপোর্টের পর সাথে সাথে Live স্ট্যাটাস চেক করো");
        cbAutoCheck.setChecked(true); cbAutoCheck.setTextColor(Color.WHITE); cbAutoCheck.setTextSize(11.5f);
        lay.addView(cbAutoCheck);

        Button bPickFile = new Button(this);
        bPickFile.setText("📂 ফাইল থেকে লোড করো (.txt / .json)");
        bPickFile.setTextColor(Color.WHITE); bPickFile.setAllCaps(false);
        bPickFile.setBackgroundResource(R.drawable.bg_btn_surface);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(38));
        flp.setMargins(0, dp(6), 0, dp(6)); bPickFile.setLayoutParams(flp);
        bPickFile.setOnClickListener(v -> {
            Intent in = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            in.addCategory(Intent.CATEGORY_OPENABLE);
            in.setType("*/*");
            startActivityForResult(Intent.createChooser(in, "TXT বা JSON ফাইল সিলেক্ট করো"), REQ_IMPORT_FILE);
        });
        lay.addView(bPickFile);

        Button bGo = new Button(this);
        bGo.setText("🚀 সবগুলো ইমপোর্ট করো ✓");
        bGo.setTextColor(Color.parseColor("#060B16")); bGo.setAllCaps(false); bGo.setTypeface(null, Typeface.BOLD);
        bGo.setBackgroundResource(R.drawable.bg_btn_primary);
        bGo.setOnClickListener(v -> {
            String raw = etBulk.getText().toString().trim();
            if (raw.isEmpty()) { Toast.makeText(this, "আগে ডাটা পেস্ট করো বা ফাইল সিলেক্ট করো!", Toast.LENGTH_SHORT).show(); return; }
            String folder = spF.getSelectedItem() != null ? spF.getSelectedItem().toString() : "X Main";
            int added = ProfileDatabase.bulkImportRawText(this, raw, folder);
            activeImportInput = null;
            dlg.dismiss();
            reloadData(); refreshAll();
            HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
            Toast.makeText(this, "✅ " + added + "টি প্রোফাইল ইমপোর্ট হয়েছে ✓", Toast.LENGTH_LONG).show();
            if (added > 0 && cbAutoCheck.isChecked()) {
                List<String> newIds = new ArrayList<>();
                for (int i = Math.max(0, profiles.length() - added); i < profiles.length(); i++) {
                    newIds.add(profiles.optJSONObject(i).optString("id"));
                }
                runSafeLiveChecker(newIds);
            }
        });
        lay.addView(bGo);

        sv.addView(lay);
        dlg.show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_IMPORT_FILE && res == RESULT_OK && data != null && data.getData() != null && activeImportInput != null) {
            try {
                InputStream is = getContentResolver().openInputStream(data.getData());
                if (is != null) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
                    StringBuilder sb = new StringBuilder(); String l;
                    while ((l = br.readLine()) != null) sb.append(l).append("\n");
                    br.close(); is.close();
                    activeImportInput.setText(sb.toString().trim());
                    Toast.makeText(this, "📂 ফাইল লোড হয়েছে!", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "❌ ফাইল পড়া যায়নি: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showBulkFolderManager() {
        String[] opts = {"➕ বাল্ক ফোল্ডার তৈরি (একাধিক)", "✏️ ফোল্ডার রিনেম করো", "🗑️ ফোল্ডার ডিলিট করো"};
        new AlertDialog.Builder(this).setTitle("📁 বাল্ক ফোল্ডার ম্যানেজার").setItems(opts, (d, w) -> {
            if (w == 0) {
                final EditText et = new EditText(this); et.setHint("প্রতি লাইনে একটি ফোল্ডার:\nX VIP\nX USA\nX Ads 2"); et.setMinLines(4);
                new AlertDialog.Builder(this).setTitle("➕ বাল্ক ফোল্ডার তৈরি").setView(et).setPositiveButton("তৈরি করো ✓", (d2, w2) -> {
                    int add = 0;
                    for (String line : et.getText().toString().split("\n")) {
                        String n = line.trim();
                        if (!n.isEmpty() && !folders.contains(n)) { folders.add(n); add++; }
                    }
                    ProfileDatabase.saveFolders(this, folders); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    Toast.makeText(this, "✓ " + add + "টি ফোল্ডার যোগ হয়েছে!", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 1) {
                final List<String> editable = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) editable.add(f);
                if (editable.isEmpty()) return;
                new AlertDialog.Builder(this).setTitle("কোন ফোল্ডার রিনেম করবে?").setItems(editable.toArray(new String[0]), (d2, idx) -> {
                    final String oldN = editable.get(idx);
                    final EditText et = new EditText(this); et.setText(oldN);
                    new AlertDialog.Builder(this).setTitle("✏️ রিনেম: " + oldN).setView(et).setPositiveButton("সেভ ✓", (d3, w3) -> {
                        String nw = et.getText().toString().trim();
                        if (nw.isEmpty() || folders.contains(nw)) return;
                        folders.set(folders.indexOf(oldN), nw);
                        for (int i = 0; i < profiles.length(); i++) {
                            try { JSONObject o = profiles.getJSONObject(i); if (oldN.equals(o.optString("folder"))) { o.put("folder", nw); profiles.put(i, o); } } catch (Exception ignored) {}
                        }
                        ProfileDatabase.saveFolders(this, folders); ProfileDatabase.saveProfiles(this, profiles);
                        if (oldN.equals(currentFolder)) currentFolder = nw;
                        HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                        refreshAll();
                    }).setNegativeButton("বাতিল", null).show();
                }).show();
            } else {
                final List<String> editable = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f) && !"X Main".equals(f)) editable.add(f);
                if (editable.isEmpty()) { Toast.makeText(this, "ডিলিট করার মতো কাস্টম ফোল্ডার নেই!", Toast.LENGTH_SHORT).show(); return; }
                new AlertDialog.Builder(this).setTitle("🗑️ ফোল্ডার ডিলিট").setItems(editable.toArray(new String[0]), (d2, idx) -> {
                    String del = editable.get(idx);
                    folders.remove(del);
                    for (int i = 0; i < profiles.length(); i++) {
                        try { JSONObject o = profiles.getJSONObject(i); if (del.equals(o.optString("folder"))) { o.put("folder", "X Main"); profiles.put(i, o); } } catch (Exception ignored) {}
                    }
                    ProfileDatabase.saveFolders(this, folders); ProfileDatabase.saveProfiles(this, profiles);
                    if (del.equals(currentFolder)) currentFolder = "All";
                    HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
                    refreshAll();
                }).show();
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    private void showCreateOrImportDialog() {
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(Color.parseColor("#060A14"));
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(14), dp(14), dp(14));
        final AlertDialog dlg = new AlertDialog.Builder(this).setView(sv).create();

        TextView h = new TextView(this); h.setText("➕ নতুন X প্রোফাইল তৈরি / ইমপোর্ট"); h.setTextColor(Color.parseColor("#00E5FF")); h.setTextSize(14f); h.setTypeface(null, Typeface.BOLD); h.setPadding(0, 0, 0, dp(8));
        lay.addView(h);

        final EditText etCount = mkIn(this, "কয়টি তৈরি করবে? (১–১০০)", "1"); etCount.setInputType(InputType.TYPE_CLASS_NUMBER);
        final EditText etName = mkIn(this, "প্রোফাইল নাম (ঐচ্ছিক)", "");
        final EditText etSmart = mkIn(this, "ক্রেডেনশিয়াল/টোকেন পেস্ট (user:pass:token / JSON)", "");
        etSmart.setMinLines(2);

        final Spinner spF = new Spinner(this);
        List<String> fOpts = new ArrayList<>();
        for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
        spF.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, fOpts));

        final CheckBox cbAutoCheck = new CheckBox(this);
        cbAutoCheck.setText("⚡ সেভের পর অটো Live @Username চেক করো"); cbAutoCheck.setChecked(ConfigStore.isAutoUserCheckEnabled(this)); cbAutoCheck.setTextColor(Color.WHITE);

        Button bCreate = new Button(this); bCreate.setText("🚀 তৈরি করো ✓"); bCreate.setTextColor(Color.parseColor("#060B16")); bCreate.setAllCaps(false); bCreate.setTypeface(null, Typeface.BOLD); bCreate.setBackgroundResource(R.drawable.bg_btn_primary);
        bCreate.setOnClickListener(v -> {
            int cnt = Math.max(1, Math.min(100, parseIntSafe(etCount.getText().toString(), 1)));
            String baseName = etName.getText().toString().trim();
            String smart = etSmart.getText().toString().trim();
            String folder = spF.getSelectedItem() != null ? spF.getSelectedItem().toString() : "X Main";

            if (smart.contains("\n") && cnt == 1) {
                int added = ProfileDatabase.bulkImportRawText(this, smart, folder);
                dlg.dismiss(); reloadData(); refreshAll();
                HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
                Toast.makeText(this, "✓ " + added + "টি প্রোফাইল ইমপোর্ট হয়েছে!", Toast.LENGTH_SHORT).show();
                return;
            }

            int serial = ProfileDatabase.getNextSerial(profiles, trash);
            List<String> newIds = new ArrayList<>();
            for (int i = 0; i < cnt; i++) {
                JSONObject p = ProfileDatabase.createNewProfile(this, serial + i, folder);
                try {
                    if (!baseName.isEmpty()) p.put("name", cnt == 1 ? baseName : (baseName + " " + (i + 1)));
                    if (i == 0 && !smart.isEmpty()) CredentialParser.applyToProfile(p, CredentialParser.parseLine(smart));
                } catch (Exception ignored) {}
                profiles.put(p);
                newIds.add(p.optString("id"));
            }
            ProfileDatabase.saveProfiles(this, profiles);
            dlg.dismiss(); refreshAll();
            HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
            Toast.makeText(this, "✓ " + cnt + "টি প্রোফাইল তৈরি হয়েছে!", Toast.LENGTH_SHORT).show();
            if (!smart.isEmpty() && cbAutoCheck.isChecked()) runSafeLiveChecker(newIds);
        });

        lay.addView(etCount); lay.addView(etName); lay.addView(etSmart); lay.addView(spF); lay.addView(cbAutoCheck); lay.addView(bCreate);
        sv.addView(lay); dlg.show();
    }

    private EditText mkIn(MainActivity c, String hint, String val) {
        EditText e = new EditText(c); e.setHint(hint); e.setText(val); e.setTextColor(Color.WHITE); e.setHintTextColor(Color.parseColor("#94A3B8"));
        e.setBackgroundResource(R.drawable.bg_input_dark); e.setPadding(dp(10), dp(8), dp(10), dp(8)); e.setTextSize(12f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT); lp.setMargins(0, 0, 0, dp(7)); e.setLayoutParams(lp);
        return e;
    }

    private int parseIntSafe(String s, int def) { try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; } }

    private void showProfileOptions(final JSONObject p) {
        final String pid = p.optString("id");
        boolean pinned = p.optBoolean("pinned", false);
        String[] opts = {
            pinned ? "📌 আনপিন করো" : "📌 টপে পিন করো",
            "⚡ Instant Live Check (ব্যান/লাইভ যাচাই)",
            "🍪 Full Cookie & Vault Editor",
            "✏️ নাম / স্টার্ট URL / জুম এডিট",
            "📁 ফোল্ডার পরিবর্তন করো",
            "🎭 নতুন ডিভাইস ও UA রোটেট করো",
            "🧹 Nuclear Wipe (ব্যান রিসেট + সব ক্লিয়ার)",
            "🗑️ Trash-এ পাঠাও"
        };
        new AlertDialog.Builder(this).setTitle(p.optString("name")).setItems(opts, (d, w) -> {
            if (w == 0) {
                try { p.put("pinned", !pinned); ProfileDatabase.updateProfileField(this, pid, "pinned", String.valueOf(!pinned)); reloadData(); refreshAll(); HapticEngine.play(this, HapticEngine.PATTERN_TAP); } catch (Exception ignored) {}
            } else if (w == 1) {
                runSafeLiveChecker(Collections.singletonList(pid));
            } else if (w == 2) {
                CookieEditorDialog.show(this, p, false, () -> { reloadData(); refreshAll(); });
            } else if (w == 3) {
                LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
                final EditText eN = mkIn(this, "নাম", p.optString("name"));
                final EditText eU = mkIn(this, "Start URL", p.optString("start_url", "https://x.com/home"));
                final EditText eZ = mkIn(this, "Zoom % (60-135)", String.valueOf(p.optInt("zoom_pct", ConfigStore.getDefaultZoom(this))));
                lay.addView(eN); lay.addView(eU); lay.addView(eZ);
                new AlertDialog.Builder(this).setTitle("✏️ এডিট প্রোফাইল").setView(lay).setPositiveButton("সেভ ✓", (d2, w2) -> {
                    try {
                        ProfileDatabase.updateProfileFields(this, pid, new JSONObject()
                            .put("name", eN.getText().toString().trim())
                            .put("start_url", eU.getText().toString().trim())
                            .put("zoom_pct", Math.max(60, Math.min(135, parseIntSafe(eZ.getText().toString(), 93)))));
                        reloadData(); refreshAll();
                        HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    } catch (Exception ignored) {}
                }).setNegativeButton("বাতিল", null).show();
            } else if (w == 4) {
                final List<String> fOpts = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
                new AlertDialog.Builder(this).setTitle("📁 ফোল্ডার বেছে নাও").setItems(fOpts.toArray(new String[0]), (d2, idx) -> {
                    ProfileDatabase.updateProfileField(this, pid, "folder", fOpts.get(idx)); reloadData(); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                }).show();
            } else if (w == 5) {
                JSONObject fp = FingerprintMatrixEngine.buildIdentity(pid);
                try {
                    ProfileDatabase.updateProfileFields(this, pid, new JSONObject().put("ua", fp.optString("ua")).put("device_name", fp.optString("device_name")).put("chrome", fp.optString("chrome")));
                    reloadData(); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    Toast.makeText(this, "🎭 নতুন UA: " + fp.optString("device_name"), Toast.LENGTH_SHORT).show();
                } catch (Exception ignored) {}
            } else if (w == 6) {
                nuclearWipeProfile(p);
            } else if (w == 7) {
                moveIdsToTrash(Collections.singleton(pid));
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    private void showBulkActionHub() {
        if (selectedIds.isEmpty()) { Toast.makeText(this, "আগে প্রোফাইল সিলেক্ট করো!", Toast.LENGTH_SHORT).show(); return; }
        String[] acts = {
            "🚀 সিলেক্টেড রান (সর্বোচ্চ ১০ স্লট)",
            "⚡ Live স্ট্যাটাস চেক (Token + Handle)",
            "📁 অন্য ফোল্ডারে মুভ করো",
            "🎭 সবার UA ও ডিভাইস রোটেট করো",
            "📤 মাল্টি-ফরম্যাট এক্সপোর্ট (user:pass:token / Token / JSON)",
            "📊 CSV ফাইলে এক্সপোর্ট (Download/Browser_4.0_Exports)",
            "🗑️ সিলেক্টেড Trash-এ পাঠাও"
        };
        new AlertDialog.Builder(this).setTitle("⚡ বাল্ক অ্যাকশন (" + selectedIds.size() + "টি)").setItems(acts, (d, w) -> {
            if (w == 0) launchBatchAtomic(true);
            else if (w == 1) runSafeLiveChecker(new ArrayList<>(selectedIds));
            else if (w == 2) {
                final List<String> fOpts = new ArrayList<>();
                for (String f : folders) if (!"All".equals(f)) fOpts.add(f);
                new AlertDialog.Builder(this).setTitle("কোন ফোল্ডারে নিবে?").setItems(fOpts.toArray(new String[0]), (d2, idx) -> {
                    String dst = fOpts.get(idx);
                    for (String id : selectedIds) ProfileDatabase.updateProfileField(this, id, "folder", dst);
                    reloadData(); refreshAll();
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                }).show();
            } else if (w == 3) {
                for (String id : selectedIds) {
                    JSONObject fp = FingerprintMatrixEngine.buildIdentity(id);
                    try { ProfileDatabase.updateProfileFields(this, id, new JSONObject().put("ua", fp.optString("ua")).put("device_name", fp.optString("device_name")).put("chrome", fp.optString("chrome"))); } catch (Exception ignored) {}
                }
                reloadData(); refreshAll();
                HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
            } else if (w == 4) showMultiFormatExportDialog(getSelectedObjects());
            else if (w == 5) {
                try {
                    File f = ProfileDatabase.exportCsvToDownloads(this, getSelectedObjects());
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    Toast.makeText(this, "📊 সেভ হয়েছে: " + f.getName(), Toast.LENGTH_LONG).show();
                } catch (Exception e) { Toast.makeText(this, "❌ Error: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            } else if (w == 6) moveIdsToTrash(new HashSet<>(selectedIds));
        }).setNegativeButton("বাতিল", null).show();
    }

    private List<JSONObject> getSelectedObjects() {
        List<JSONObject> out = new ArrayList<>();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i);
            if (o != null && selectedIds.contains(o.optString("id"))) out.add(o);
        }
        return out;
    }

    private void showMultiFormatExportDialog(final List<JSONObject> list) {
        if (list.isEmpty()) return;
        String[] fmts = {"user:pass:authtoken", "auth_token=xxx;", "Raw Token Only", "Full Cookie Header", "Full JSON Backup"};
        final String[] keys = {"UPT", "TOKEN", "RAW_TOKEN", "COOKIE_HEADER", "JSON"};
        new AlertDialog.Builder(this).setTitle("📤 এক্সপোর্ট ফরম্যাট (" + list.size() + " প্রোফাইল)")
            .setItems(fmts, (d, w) -> copyClip(fmts[w], ProfileDatabase.exportMultiFormat(list, keys[w])))
            .setNegativeButton("বন্ধ", null).show();
    }

    private void runSafeLiveChecker(final List<String> targetIds) {
        if (targetIds.isEmpty()) return;
        HapticEngine.play(this, HapticEngine.PATTERN_TAP);
        Toast.makeText(this, "⚡ Live ID চেক চলছে (" + targetIds.size() + "টি)...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            int liveC = 0, deadC = 0;
            for (String id : targetIds) {
                JSONObject p = null;
                for (int i = 0; i < profiles.length(); i++) {
                    JSONObject o = profiles.optJSONObject(i);
                    if (o != null && id.equals(o.optString("id"))) { p = o; break; }
                }
                if (p == null) continue;
                AccountCheckerEngine.Result res = AccountCheckerEngine.checkSingleTokenSafe(p.optString("auth_token"), p.optString("x_user"));
                try {
                    JSONObject upd = new JSONObject().put("x_status", res.status);
                    if (!res.username.isEmpty()) upd.put("x_user", res.username);
                    ProfileDatabase.updateProfileFields(getApplicationContext(), id, upd);
                    if ("LIVE".equals(res.status)) liveC++; else if ("SUSPENDED".equals(res.status)) deadC++;
                } catch (Exception ignored) {}
                try { Thread.sleep(280); } catch (InterruptedException ignored) {}
            }
            final int fl = liveC, fd = deadC;
            handler.post(() -> {
                reloadData(); refreshAll();
                if (fd > 0) HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_SUSPENDED);
                else if (fl > 0) HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_EDIT_SAVE);
                Toast.makeText(MainActivity.this, "⚡ চেক সম্পন্ন: " + fl + " Live • " + fd + " Suspended", Toast.LENGTH_LONG).show();
            });
        }).start();
    }

    private void moveIdsToTrash(Set<String> ids) {
        JSONArray keep = new JSONArray();
        for (int i = 0; i < profiles.length(); i++) {
            JSONObject o = profiles.optJSONObject(i); if (o == null) continue;
            if (ids.contains(o.optString("id"))) {
                SlotManager.stopAndGetSlot(this, o.optString("id"));
                trash.put(o);
            } else keep.put(o);
        }
        profiles = keep;
        ProfileDatabase.saveProfiles(this, profiles);
        ProfileDatabase.saveTrash(this, trash);
        selectedIds.clear(); selectMode = false;
        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
        refreshAll();
        Toast.makeText(this, "🗑️ Trash-এ পাঠানো হয়েছে", Toast.LENGTH_SHORT).show();
    }

    private void showTrashManagerDialog() {
        if (trash.length() == 0) { Toast.makeText(this, "Trash একদম খালি!", Toast.LENGTH_SHORT).show(); return; }
        String[] items = new String[trash.length()];
        for (int i = 0; i < trash.length(); i++) items[i] = "♻️ " + trash.optJSONObject(i).optString("name") + " (@" + trash.optJSONObject(i).optString("x_user") + ")";
        new AlertDialog.Builder(this).setTitle("🗑️ Trash (" + trash.length() + ") — ট্যাপ করলে রিস্টোর হবে")
            .setItems(items, (d, w) -> {
                JSONObject rest = trash.optJSONObject(w);
                JSONArray nextT = new JSONArray();
                for (int i = 0; i < trash.length(); i++) if (i != w) nextT.put(trash.optJSONObject(i));
                trash = nextT;
                if (rest != null) profiles.put(rest);
                ProfileDatabase.saveProfiles(this, profiles); ProfileDatabase.saveTrash(this, trash);
                HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                refreshAll();
                Toast.makeText(this, "♻️ রিস্টোর হয়েছে ✓", Toast.LENGTH_SHORT).show();
            })
            .setNeutralButton("🔥 সব স্থায়ী ডিলিট", (d, w) -> {
                trash = new JSONArray(); ProfileDatabase.saveTrash(this, trash); refreshAll();
                HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
                Toast.makeText(this, "🔥 Trash খালি করা হয়েছে", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("বন্ধ", null).show();
    }

    // GLOBAL CHROME/GOLOGIN DEDUPLICATED HISTORY DIALOG
    private void showGlobalDedupHistoryDialog() {
        final JSONArray hist = HistoryManager.loadHistory(this);
        if (hist.length() == 0) {
            Toast.makeText(this, "এখনো কোনো ব্রাউজিং হিস্ট্রি জমা হয়নি!", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] rows = new String[hist.length()];
        for (int i = 0; i < hist.length(); i++) {
            JSONObject h = hist.optJSONObject(i);
            rows[i] = "🌐 " + h.optString("title") + "\n   🔗 " + h.optString("url") + " • [" + h.optString("profile") + " • " + h.optInt("visits", 1) + "x • " + h.optString("time") + "]";
        }
        new AlertDialog.Builder(this)
            .setTitle("🕒 Chrome/GoLogin History (" + hist.length() + " Unique)")
            .setItems(rows, (d, w) -> {
                JSONObject h = hist.optJSONObject(w);
                if (h != null) copyClip("History URL", h.optString("url"));
            })
            .setNeutralButton("🗑️ হিস্ট্রি ক্লিয়ার", (d, w) -> {
                HistoryManager.clearHistory(this);
                HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
                Toast.makeText(this, "🗑️ হিস্ট্রি ক্লিয়ার হয়েছে!", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("বন্ধ", null).show();
    }

    // SAFE BOOKMARKLET VAULT MANAGER (Only in Global Settings so profile clicks never accidentally delete!)
    private void showBookmarkletVaultManager() {
        final JSONArray bms = ProfileDatabase.loadBookmarklets(this);
        String[] names = new String[bms.length() + 1];
        for (int i = 0; i < bms.length(); i++) names[i] = "🔖 " + bms.optJSONObject(i).optString("name");
        names[bms.length()] = "➕ নতুন Custom Bookmarklet / JS যোগ করো";
        new AlertDialog.Builder(this).setTitle("🔖 Bookmarklet Vault Manager (Safe Edit/Delete)").setItems(names, (d, w) -> {
            if (w == bms.length()) {
                LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
                final EditText eN = mkIn(this, "স্ক্রিপ্টের নাম", "");
                final EditText eC = mkIn(this, "JavaScript / javascript:(...) কোড", ""); eC.setMinLines(4);
                lay.addView(eN); lay.addView(eC);
                new AlertDialog.Builder(this).setTitle("➕ নতুন Custom Script").setView(lay).setPositiveButton("সেভ ✓", (d2, w2) -> {
                    try {
                        bms.put(new JSONObject().put("name", eN.getText().toString().trim()).put("code", eC.getText().toString().trim()));
                        ProfileDatabase.saveBookmarklets(this, bms);
                        HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                        Toast.makeText(this, "✓ সেভ হয়েছে!", Toast.LENGTH_SHORT).show();
                    } catch (Exception ignored) {}
                }).setNegativeButton("বাতিল", null).show();
            } else {
                final int idx = w;
                final JSONObject item = bms.optJSONObject(idx);
                String[] sub = {"✏️ এডিট করো", "📋 কোড কপি করো", "🗑️ ডিলিট করো"};
                new AlertDialog.Builder(this).setTitle(item.optString("name")).setItems(sub, (d2, sw) -> {
                    if (sw == 0) {
                        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
                        final EditText eN = mkIn(this, "নাম", item.optString("name"));
                        final EditText eC = mkIn(this, "কোড", item.optString("code")); eC.setMinLines(4);
                        lay.addView(eN); lay.addView(eC);
                        new AlertDialog.Builder(this).setTitle("✏️ এডিট Script").setView(lay).setPositiveButton("সেভ ✓", (d3, w3) -> {
                            try {
                                item.put("name", eN.getText().toString().trim()); item.put("code", eC.getText().toString().trim());
                                bms.put(idx, item); ProfileDatabase.saveBookmarklets(this, bms);
                                HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                            } catch (Exception ignored) {}
                        }).setNegativeButton("বাতিল", null).show();
                    } else if (sw == 1) {
                        copyClip(item.optString("name"), item.optString("code"));
                    } else {
                        bms.remove(idx); ProfileDatabase.saveBookmarklets(this, bms);
                        HapticEngine.play(this, HapticEngine.PATTERN_DELETE_WIPE);
                        Toast.makeText(this, "🗑️ ডিলিট হয়েছে!", Toast.LENGTH_SHORT).show();
                    }
                }).show();
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    // TAB 1: MOTIVATION + GAMIFIED POINTS
    private void renderMotivationTab() {
        motivationContainer.removeAllViews();
        int pts = DailyPointsEngine.getTodayPoints(this), tgt = DailyPointsEngine.getDailyTarget(this);

        LinearLayout pCard = new LinearLayout(this); pCard.setOrientation(LinearLayout.VERTICAL);
        pCard.setBackgroundResource(R.drawable.bg_card_cyan); pCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        plp.setMargins(0, 0, 0, dp(10)); pCard.setLayoutParams(plp);

        TextView tRank = new TextView(this);
        tRank.setText("🏆 " + DailyPointsEngine.getRankBadge(this) + " • স্ট্রিক: " + DailyPointsEngine.getStreakDays(this) + " দিন • আজকের পয়েন্ট: " + pts + "/" + tgt);
        tRank.setTextColor(Color.WHITE); tRank.setTextSize(12.5f); tRank.setTypeface(null, Typeface.BOLD);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(tgt); pb.setProgress(Math.min(tgt, pts));
        LinearLayout.LayoutParams pblp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(8));
        pblp.setMargins(0, dp(6), 0, dp(6)); pb.setLayoutParams(pblp);

        TextView tLife = new TextView(this);
        tLife.setText("⭐ লাইফটাইম পয়েন্ট: " + DailyPointsEngine.getLifetimePoints(this) + " pts");
        tLife.setTextColor(Color.parseColor("#FDE68A")); tLife.setTextSize(11f);
        pCard.addView(tRank); pCard.addView(pb); pCard.addView(tLife);
        motivationContainer.addView(pCard);

        LinearLayout qCard = new LinearLayout(this); qCard.setOrientation(LinearLayout.VERTICAL);
        qCard.setBackgroundResource(R.drawable.bg_card_gold); qCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        qlp.setMargins(0, 0, 0, dp(10)); qCard.setLayoutParams(qlp);

        TextView tQH = new TextView(this); tQH.setText("🔥 ১০,৮০০+ ফায়ার মোটিভেশন ভল্ট"); tQH.setTextColor(Color.parseColor("#FDE68A")); tQH.setTextSize(12f); tQH.setTypeface(null, Typeface.BOLD);
        final TextView tQuote = new TextView(this); tQuote.setText(MotivationEngine.getCurrentOrIdleQuote(this));
        tQuote.setTextColor(Color.WHITE); tQuote.setTextSize(14f); tQuote.setPadding(0, dp(8), 0, dp(10));

        Button bNext = new Button(this); bNext.setText("⚡ নতুন ফায়ার ডোজ (+১০ পয়েন্ট) 🔥"); bNext.setTextColor(Color.parseColor("#060B16")); bNext.setAllCaps(false); bNext.setTypeface(null, Typeface.BOLD);
        bNext.setBackgroundResource(R.drawable.bg_btn_primary);
        bNext.setOnClickListener(v -> {
            HapticEngine.play(this, v, HapticEngine.PATTERN_FUNNY);
            tQuote.setText(MotivationEngine.advanceQuoteOnRead(this, true));
            refreshAll();
        });
        qCard.addView(tQH); qCard.addView(tQuote); qCard.addView(bNext);
        motivationContainer.addView(qCard);

        long earned = MotivationEngine.getBdtEarned(this), goal = MotivationEngine.getBdtGoal(this);
        LinearLayout bCard = new LinearLayout(this); bCard.setOrientation(LinearLayout.VERTICAL);
        bCard.setBackgroundResource(R.drawable.bg_card_emerald); bCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        TextView tB = new TextView(this); tB.setText("💰 ইনকাম ট্র্যাকার: ৳" + earned + " / ৳" + goal);
        tB.setTextColor(Color.WHITE); tB.setTextSize(13f); tB.setTypeface(null, Typeface.BOLD);
        Button bAddBdt = new Button(this); bAddBdt.setText("➕ নতুন ইনকাম যোগ করো (+৫০ পয়েন্ট)"); bAddBdt.setTextColor(Color.parseColor("#060B16")); bAddBdt.setAllCaps(false); bAddBdt.setTypeface(null, Typeface.BOLD);
        bAddBdt.setBackgroundResource(R.drawable.bg_btn_cyan);
        bAddBdt.setOnClickListener(v -> {
            final EditText et = mkIn(this, "কত টাকা ইনকাম হইছে? (BDT)", "1000"); et.setInputType(InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("💰 ইনকাম লগ করো").setView(et).setPositiveButton("যোগ করো ✓", (d, w) -> {
                MotivationEngine.addBdt(this, parseIntSafe(et.getText().toString(), 0));
                HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
                renderMotivationTab(); refreshAll();
            }).setNegativeButton("বাতিল", null).show();
        });
        bCard.addView(tB); bCard.addView(bAddBdt);
        motivationContainer.addView(bCard);
    }

    // TAB 2: GLOBAL SETTINGS HUB (Chameleon 30-Min Theme/Font Engine + Safe Bookmarklet Vault + Optional DJ/Firebase + Import/Export)
    private void renderControlHubTab() {
        controlHubContainer.removeAllViews();
        ThemeMorphEngine.ThemeSpec curTheme = ThemeMorphEngine.getActiveTheme(this);
        String curFont = ThemeMorphEngine.FONT_NAMES[ConfigStore.getFontIndex(this) % ThemeMorphEngine.FONT_NAMES.length];

        TextView title = new TextView(this);
        title.setText("⚙️ Global Settings & Chameleon 3D Engine");
        title.setTextColor(curTheme.accent1); title.setTextSize(15f); title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(10));
        controlHubContainer.addView(title);

        // 1. CHAMELEON 30-MINUTE AUTO-MORPHING ENGINE + 10 3D THEMES + 6 FONTS
        addSettingCard("🎭 Chameleon 30-Min Auto-Morphing Engine",
            "সক্রিয় থিম: " + curTheme.name + "\nফন্ট: " + curFont + " • স্ট্যাটাস: " + ThemeMorphEngine.getRemainingMorphMinutesText(this),
            R.drawable.bg_card_highlight,
            "🎲 Morph Now!",
            v -> {
                ThemeMorphEngine.ThemeSpec next = ThemeMorphEngine.morphNow(this);
                HapticEngine.play(this, v, HapticEngine.PATTERN_MORPH);
                applyThemeAndFont();
                refreshAll();
                renderControlHubTab();
                Toast.makeText(this, "🎭 নতুন থিম: " + next.name, Toast.LENGTH_SHORT).show();
            });

        addSettingCard("🎨 থিম, ফন্ট ও ৩০-মিনিট অটো-চেঞ্জ সেটিংস",
            "১০টি মডার্ন 3D/Hacker/Light/Dark থিম এবং ৬টি প্রিমিয়াম ফন্ট বেছে নাও (অথবা প্রতি ৩০ মিনিটে অটো বদলাবে)",
            R.drawable.bg_card_purple,
            "কাস্টমাইজ",
            v -> showThemeAndFontDialog());

        // 2. SAFE BOOKMARKLET VAULT MANAGER (Removed from inside profile to prevent accidental deletion!)
        addSettingCard("🔖 Bookmarklet Vault (Safe Edit/Delete)",
            "প্রোফাইলের ভেতর থেকে ডিলিট/এডিট বন্ধ রাখা হয়েছে — এখান থেকে নিরাপদে স্ক্রিপ্ট যোগ, এডিট বা ডিলিট করো",
            R.drawable.bg_card_blue,
            "ম্যানেজ",
            v -> showBookmarkletVaultManager());

        // 3. BULK IMPORT & MULTI-FORMAT EXPORT
        addSettingCard("📥 Bulk Import (100+ আইডি / টোকেন / JSON)",
            "একসাথে ১০০+ আইডি বা ফাইল ইমপোর্ট + ইনস্ট্যান্ট Live চেক",
            R.drawable.bg_card_gold,
            "Import",
            v -> showBulkImportDialog());

        addSettingCard("📤 Multi-Format Bulk Export",
            "user:pass:token, Cookie Header, Raw Token বা JSON কপি",
            R.drawable.bg_card_emerald,
            "Export",
            v -> {
                List<JSONObject> all = new ArrayList<>();
                for (int i = 0; i < profiles.length(); i++) all.add(profiles.optJSONObject(i));
                showMultiFormatExportDialog(all);
            });

        // 4. DEDUPLICATED CHROME/GOLOGIN HISTORY
        addSettingCard("🕒 Deduplicated History (" + HistoryManager.loadHistory(this).length() + " Unique)",
            "একই লিংক হাজার বার ডুপ্লিকেট না হয়ে ভিজিট কাউন্টসহ অর্গানাইজড থাকে",
            R.drawable.bg_card_cyan,
            "দেখো",
            v -> showGlobalDedupHistoryDialog());

        // 5. DUAL MULTI-VIEW + STEALTH + AUTO USER CHECK + ZOOM
        boolean mv = ConfigStore.isMultiViewEnabled(this);
        addSettingCard("🪟 Dual Multi-View (২ স্ক্রিনে X)",
            mv ? "চালু আছে — প্রতি প্রোফাইলে ২টি X ভিউ একসাথে খুলবে" : "বন্ধ আছে — চালু করলে উপরে X ও নিচে X Ads চলবে",
            R.drawable.bg_card_cyan,
            mv ? "ON ✓" : "OFF",
            v -> { ConfigStore.setMultiViewEnabled(this, !mv); renderControlHubTab(); });

        boolean fm = ConfigStore.isFullMasking(this);
        addSettingCard("🛡️ Stealth Level (Clean Native vs 12-Vector)",
            fm ? "12-Vector Full Spoof চালু" : "Clean Native Mode চালু (ব্যান-সেফ রিকমেন্ডেড)",
            R.drawable.bg_card_emerald,
            fm ? "12-Vector" : "Clean",
            v -> { ConfigStore.setFullMasking(this, !fm); renderControlHubTab(); });

        int zm = ConfigStore.getDefaultZoom(this);
        addSettingCard("🔍 Default Viewport Zoom & Start URL",
            "Zoom: " + zm + "% (+8% বড় ক্রিস্প ভিউ) • URL: " + ConfigStore.getDefaultStartUrl(this),
            R.drawable.bg_card_gold,
            "এডিট",
            v -> {
                LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(10), dp(14), dp(10));
                final EditText eZ = mkIn(this, "Default Zoom % (60-135)", String.valueOf(zm)); eZ.setInputType(InputType.TYPE_CLASS_NUMBER);
                final EditText eU = mkIn(this, "Default Start URL", ConfigStore.getDefaultStartUrl(this));
                lay.addView(eZ); lay.addView(eU);
                new AlertDialog.Builder(this).setTitle("🔍 Zoom ও Start URL").setView(lay).setPositiveButton("সেভ ✓", (d, w) -> {
                    ConfigStore.setDefaultZoom(this, parseIntSafe(eZ.getText().toString(), 93));
                    ConfigStore.setDefaultStartUrl(this, eU.getText().toString().trim());
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    renderControlHubTab();
                }).setNegativeButton("বাতিল", null).show();
            });

        // 6. OPTIONAL DJ CORNER LIGHTING + MULTI-PATTERN HAPTIC + OPTIONAL FIREBASE BACKUP
        boolean dj = ConfigStore.isDjLightingEnabled(this);
        addSettingCard("🎛️ DJ / RGB Corner Lighting [Optional]",
            dj ? "ON — স্ক্রিনের চার কোণায় স্মুথ নিওন এনিমেশন চলছে" : "OFF — ব্যাটারি ও পারফরম্যান্স ১০০% সেফ",
            R.drawable.bg_card_pink,
            dj ? "ON ✓" : "OFF",
            v -> { ConfigStore.setDjLightingEnabled(this, !dj); applyThemeAndFont(); renderControlHubTab(); });

        boolean hap = ConfigStore.isHapticEnabled(this);
        addSettingCard("📳 Multi-Pattern Haptic Vibration",
            hap ? "ON — এডিট, ডিলিট, ফানি অ্যাকশন ও ব্যান অ্যালার্টে আলাদা ভাইব্রেশন" : "OFF — ভাইব্রেশন বন্ধ",
            R.drawable.bg_card_purple,
            hap ? "ON ✓" : "OFF",
            v -> {
                ConfigStore.setHapticEnabled(this, !hap);
                if (!hap) HapticEngine.play(this, HapticEngine.PATTERN_FUNNY);
                renderControlHubTab();
            });

        addSettingCard("☁️ Firebase Cloud Backup & Restore [Optional]",
            FirebaseBackupManager.getDbUrl(this).isEmpty() ? "ঐচ্ছিক — কনফিগার না করলে কোনো প্রভাব ফেলবে না" : "কানেক্টেড: " + FirebaseBackupManager.getDbUrl(this),
            R.drawable.bg_card_blue,
            "কনফিগার",
            v -> showFirebaseBackupDialog());

        addSettingCard("✈️ SIM Airplane Mode IP রোটেশন",
            "এক ক্লিকে Airplane Mode ON/OFF করে ফ্রেশ মোবাইল IP নাও",
            R.drawable.bg_card_emerald,
            "Settings",
            v -> { try { startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS)); } catch (Exception ignored) {} });
    }

    private void showThemeAndFontDialog() {
        String[] opts = {
            "🔄 ৩০ মিনিট পর পর Auto-Morph: " + (ConfigStore.isAutoMorph30Min(this) ? "ON ✓" : "OFF"),
            "🎨 ১০টি 3D / Hacker / Light / Dark থিম থেকে বাছাই",
            "🔤 ৬টি মডার্ন ফন্ট থেকে বাছাই",
            "🎲 এখনই র‍্যান্ডম Morph করো!"
        };
        new AlertDialog.Builder(this).setTitle("🎭 Chameleon Theme & Font Studio").setItems(opts, (d, w) -> {
            if (w == 0) {
                ConfigStore.setAutoMorph30Min(this, !ConfigStore.isAutoMorph30Min(this));
                renderControlHubTab();
            } else if (w == 1) {
                String[] tNames = new String[ThemeMorphEngine.THEMES.length];
                for (int i = 0; i < ThemeMorphEngine.THEMES.length; i++) tNames[i] = ThemeMorphEngine.THEMES[i].name;
                new AlertDialog.Builder(this).setTitle("🎨 থিম সিলেক্ট করো").setItems(tNames, (d2, idx) -> {
                    ConfigStore.setThemeIndex(this, idx);
                    ConfigStore.setLastMorphMs(this, System.currentTimeMillis());
                    HapticEngine.play(this, HapticEngine.PATTERN_MORPH);
                    applyThemeAndFont(); refreshAll(); renderControlHubTab();
                }).show();
            } else if (w == 2) {
                new AlertDialog.Builder(this).setTitle("🔤 ফন্ট সিলেক্ট করো").setItems(ThemeMorphEngine.FONT_NAMES, (d2, idx) -> {
                    ConfigStore.setFontIndex(this, idx);
                    HapticEngine.play(this, HapticEngine.PATTERN_EDIT_SAVE);
                    applyThemeAndFont(); refreshAll(); renderControlHubTab();
                }).show();
            } else {
                ThemeMorphEngine.morphNow(this);
                HapticEngine.play(this, HapticEngine.PATTERN_MORPH);
                applyThemeAndFont(); refreshAll(); renderControlHubTab();
            }
        }).setNegativeButton("বন্ধ", null).show();
    }

    private void showFirebaseBackupDialog() {
        LinearLayout lay = new LinearLayout(this); lay.setOrientation(LinearLayout.VERTICAL); lay.setPadding(dp(14), dp(12), dp(14), dp(12));
        final EditText eUrl = mkIn(this, "Firebase Realtime DB URL (https://xxx.firebaseio.com)", FirebaseBackupManager.getDbUrl(this));
        final EditText eSec = mkIn(this, "Database Secret / Auth Token (ঐচ্ছিক)", FirebaseBackupManager.getAuthSecret(this));
        lay.addView(eUrl); lay.addView(eSec);

        new AlertDialog.Builder(this).setTitle("☁️ Optional Firebase Backup & Restore").setView(lay)
            .setPositiveButton("⬆️ Backup Now", (d, w) -> {
                FirebaseBackupManager.setDbUrl(this, eUrl.getText().toString());
                FirebaseBackupManager.setAuthSecret(this, eSec.getText().toString());
                Toast.makeText(this, "☁️ ব্যাকআপ আপলোড হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String res = FirebaseBackupManager.backupNow(getApplicationContext());
                    handler.post(() -> {
                        HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_EDIT_SAVE);
                        Toast.makeText(MainActivity.this, res, Toast.LENGTH_LONG).show();
                        renderControlHubTab();
                    });
                }).start();
            })
            .setNeutralButton("⬇️ Restore Now", (d, w) -> {
                FirebaseBackupManager.setDbUrl(this, eUrl.getText().toString());
                FirebaseBackupManager.setAuthSecret(this, eSec.getText().toString());
                Toast.makeText(this, "☁️ রিস্টোর হচ্ছে...", Toast.LENGTH_SHORT).show();
                new Thread(() -> {
                    final String res = FirebaseBackupManager.restoreNow(getApplicationContext());
                    handler.post(() -> {
                        reloadData(); refreshAll(); renderControlHubTab();
                        HapticEngine.play(MainActivity.this, HapticEngine.PATTERN_FUNNY);
                        Toast.makeText(MainActivity.this, res, Toast.LENGTH_LONG).show();
                    });
                }).start();
            })
            .setNegativeButton("বন্ধ", null).show();
    }

    private void addSettingCard(String title, String sub, int bgRes, String btnTxt, View.OnClickListener click) {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.HORIZONTAL); c.setGravity(android.view.Gravity.CENTER_VERTICAL);
        c.setBackgroundResource(bgRes); c.setPadding(dp(12), dp(11), dp(12), dp(11));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(8)); c.setLayoutParams(lp);

        LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView t1 = new TextView(this); t1.setText(title); t1.setTextColor(Color.WHITE); t1.setTextSize(12.5f); t1.setTypeface(null, Typeface.BOLD);
        TextView t2 = new TextView(this); t2.setText(sub); t2.setTextColor(Color.parseColor("#CBD5E1")); t2.setTextSize(10.5f); t2.setPadding(0, dp(2), 0, 0);
        col.addView(t1); col.addView(t2);

        Button b = new Button(this); b.setText(btnTxt); b.setTextColor(Color.parseColor("#060B16")); b.setAllCaps(false); b.setTextSize(11f); b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundResource(R.drawable.bg_btn_cyan);
        b.setOnClickListener(v -> { bounce(v); click.onClick(v); });

        c.addView(col); c.addView(b);
        controlHubContainer.addView(c);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(morphWatcher);
        if (djAnimator != null) djAnimator.cancel();
        super.onDestroy();
    }
}
B40V2_EOF_APP_SRC_MAIN_JAVA_COM_RAFI_BROWSER40_MAINACTIVITY_JAVA

echo "🔧 [v2 Patch] Writing README.md..."
cat << 'B40V2_EOF_README_MD' > "$ROOT/README.md"
<div align="center">

# 🛡️ Browser 4.0 Pro (`v2` Patch) — Chameleon 3D & Storm Edition

**ক্লিন • জিরো-ল্যাগ • ৩০-মিনিট অটো-মরফিং ১০টি 3D/Hacker থিম ও ৬টি ফন্ট • তুফান-স্পিড X অটোমেশন ও মিডিয়া স্নিফার**

<p>
  <img src="https://img.shields.io/badge/Version-4.0--Pro--v2-00E5FF?style=for-the-badge&logo=android&logoColor=060B16" alt="Version"/>
  <img src="https://img.shields.io/badge/Auto--Morph-Every%2030%20Min-A855F7?style=for-the-badge&logo=probot&logoColor=white" alt="Morph"/>
  <img src="https://img.shields.io/badge/Automation-Storm%20Speed%200ms-10B981?style=for-the-badge&logo=lightning&logoColor=060B16" alt="Storm"/>
  <img src="https://img.shields.io/badge/Display-120Hz%20Zero--Lag-F59E0B?style=for-the-badge&logo=speedtest&logoColor=060B16" alt="120Hz"/>
</p>

<img src="https://media.giphy.com/media/v1.Y2lkPTc5MGI3NjExaG5kZzB6b3FqZ3R5d3R6b3R6b3R6b3R6b3R6b3R6b3R6b3R6/26tn33aiTi1jkl6H6/giphy.gif" width="100%" alt="Chameleon 3D Workflow"/>

</div>

---

## 🚀 `v2` Patch-এর সম্পূর্ণ আপডেট ও ফিক্সসমূহ

| সমস্যা / ফিচার | `v2` Patch-এ যা ১০০% সমাধান করা হয়েছে |
| :--- | :--- |
| **📥 Scoped Video & Media Sniffer + New Tab Play** | প্রতিটা পোস্টের ভিডিও শুধু সেই নির্দিষ্ট `<article>` ও `tweetId` থেকে স্ক্র্যাপ হয়—অন্য পোস্টের ভিডিও বা ভিডিওর থাম্বনেইল ছবি প্লে হওয়ার বাগ সম্পূর্ণ বন্ধ! **▶ নতুন ট্যাব** চাপলে মেইন পোস্ট রিফ্রেশ না হয়ে আলাদা ট্যাবে ভিডিও প্লে হয়। |
| **🚫 Zero Duplicate Profile Tasks** | `MainActivity`-কে `singleTask` + আলাদা `taskAffinity` এবং ক্রস-প্রসেস অ্যাটমিক JSON স্টোরেজে নেওয়া হয়েছে, ফলে রিসেন্ট অ্যাপসে একই প্রোফাইল লিস্ট দুবার দেখাবে না এবং প্রোফাইল কার্ডও ডুপ্লিকেট হবে না। |
| **🧭 Twitter/X Bottom Bar Restored** | X হোমপেজের নিচের নেভিগেশন বার (`Home`, `Search`, `Notifications`, `Messages`) হাইড করার CSS রুল সরিয়ে দেওয়া হয়েছে—সব বাটন নিচে দেখা যাবে। |
| **📍 Exact Scroll Return (#8/#20) + Top-Right Red Stop (`⏹`)** | ব্রাউজারের একদম উপরে ডানদিকে Grid ও Home-এর পাশেই ছোট লাল **`⏹` Stop** বাটন যোগ হয়েছে। Home বা Red Stop চাপলে সরাসরি #8 বা #20 নম্বর কার্ডে স্ক্রল করে ওয়েভ/বাউন্স হাইলাইট দেখাবে। |
| **⚡ 0ms Instant Tab Switching + +8% Larger Viewport** | ট্যাব সুইচিংয়ে WebView ডিটাচ না করে `VISIBLE/GONE` ব্যবহার করায় ০ মিলিসেকেন্ডে ইনস্ট্যান্ট সুইচ হয়, এবং ডিফল্ট ভিউপোর্ট +8% বড় (93%) করা হয়েছে। |
| **📥 Bulk Import + Instant Live Banned Reset** | বাল্ক এক্সপোর্টের পাশাপাশি **📥 Bulk Import** (`user:pass:token`, `auth_token`, Cookie, JSON ও ফাইল পিকার) যুক্ত হয়েছে। ব্যান হওয়া প্রোফাইলে ডাটা ক্লিয়ার বা নতুন আইডি দিলে লাল ব্যান স্ট্যাটাস রিসেট হয়ে ইনস্ট্যান্ট লাইভ ফলাফল দেখায়। |
| **🔒 Protected Bookmarklets Inside Profile** | প্রোফাইলের ভেতরে কাস্টম বুকমার্কলেট শুধু **১-ট্যাপ রান** হবে—ভেতরে কোনো ডিলিট বা এডিট বাটন নেই যাতে ভুল করে ডিলিট না হয় (নিরাপদ এডিট/ডিলিট শুধু মেইন `Settings -> Bookmarklet Vault`-এ)। |
| **⚡ Storm-Speed Draggable/Minimizable Automation** | ডিফল্টভাবে কোনো বিরতি ছাড়াই **তুফান গতিতে (0–320ms)** Like, Bookmark, Follow, RT, Smart Reply ও Feed Boost চলে। Optional Human Delay (`≤ 2s`) ডিফল্ট OFF রাখা হয়েছে। মেনুটি ড্র্যাগ করা যায়, মিনিমাইজ (`—`) করলে ব্যাজ হয়ে সাইডে ভাসতে থাকে আর কাজ চলতে থাকে, সাথে লাইভ **Opacity স্লাইডার** আছে। |
| **🎭 30-Min Auto-Morphing Chameleon Engine** | ১০টি মডার্ন 3D/Hacker/Light/Dark থিম ও ৬টি ফন্ট প্রতি **৩০ মিনিট পর পর অটোমেটিক র‍্যান্ডমলি বদলে যাবে** (চাইলে `🎲 Morph Now` দিয়ে সাথে সাথেও বদলানো যাবে)। |
| **🕒 Chrome/GoLogin History + Optional DJ Glow & Firebase + Haptics** | ডুপ্লিকেটমুক্ত ভিজিট-কাউন্ট হিস্ট্রি, ঐচ্ছিক DJ কর্নার RGB লাইটিং, ঐচ্ছিক Firebase Cloud Backup/Restore এবং প্রতিটি অ্যাকশনের জন্য আলাদা মাল্টি-প্যাটার্ন ভাইব্রেশন যুক্ত করা হয়েছে। |

---

## 🛠️ Termux রান ও GitHub বিল্ড নির্দেশনা

```bash
unzip -o /sdcard/Download/Browser_4.0_Pro_v2_Patch.zip -d /sdcard/Download/ && bash /sdcard/Download/Browser_4.0_Pro_v2_Patch.sh
```

* স্ক্রিপ্টটি পুরানো ফাইল ক্লিন করে সব আপডেটেড সোর্স কোড, `README.md` এবং রিপোজিটরির নিচে **`🛡️ Browser 4.0 Pro v2 Termux Builder.sh`** পুশ করবে।
* GitHub Actions-এ সবুজ টিক (✅) এলে `Releases` থেকে নতুন **`Browser_4.0.apk`** ডাউনলোড করে ইনস্টল করুন।
B40V2_EOF_README_MD

REPO_BUILDER="$ROOT/🛡️ Browser 4.0 Pro v2 Termux Builder.sh"
cp "$0" "$REPO_BUILDER" 2>/dev/null || true
chmod +x "$REPO_BUILDER" 2>/dev/null || true

TOKEN_FILE="$HOME/.gh_token_v3"
if [ ! -s "$TOKEN_FILE" ]; then
  read -p "🔑 Enter GitHub Token (ghp_...): " GH_TOK
  echo "$GH_TOK" > "$TOKEN_FILE"
fi
GH_TOKEN=$(tr -d "\r\n " < "$TOKEN_FILE")

cd "$ROOT"
if [ ! -d .git ]; then
  git init
  git branch -M main
fi
git config user.name "rafi4152"
git config user.email "rafi4152@users.noreply.github.com"
git remote remove origin 2>/dev/null || true
git remote add origin "https://rafi4152:${GH_TOKEN}@github.com/${REPO_SLUG}.git"
git add -A
git commit -m "Browser 4.0 Pro v2 — Chameleon 3D, Storm Automation, Scoped Sniffer & All Fixes"
git push -u origin main --force
echo ""
echo "🎉 আলহামদুলিল্লাহ! Browser 4.0 Pro v2 Patch PUSHED SUCCESSFULLY!"
echo "👉 Actions: https://github.com/${REPO_SLUG}/actions"
