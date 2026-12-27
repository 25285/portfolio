# Android project builds

On Windows, set JAVA_HOME, ANDROID_HOME (SDK 35 and Build Tools 35.0.1), BUILD_DIR (an empty directory outside the repository), ANDROID_SIGNING_STORE (absolute path to the release keystore), and ANDROID_SIGNING_PASSWORD. Run python build.py here. The key must match the previous release for Android upgrades. Keep signing credentials outside version control.

The six WebView apps load the HTTPS addresses in items.json. VibeFit and Travel Genie are separate Android projects built from their own repositories. After testing a release, update the APKs and SHA256SUMS.txt in android/.