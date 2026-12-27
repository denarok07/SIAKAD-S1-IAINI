# SIAKAD IAINI (Sarjana S1)

Android Capacitor v6 wrapper for the SIAKAD IAINI undergraduate application.

## Build locally

```sh
npm install
npx cap sync android
cd android
./gradlew assembleDebug
```

The debug APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.
GitHub Actions also builds this APK on pushes to `main` and uploads it as the
`SIAKAD-IAINI-S1-APK` artifact. Pushing a `v*` tag additionally creates a GitHub
Release with the APK attached.

## Optional release signing

Provide `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
and `ANDROID_KEY_PASSWORD` in the build environment to sign release variants with
your own keystore. Without all four values, release builds use the debug signing
key; keystore files (`*.jks`) must not be committed.