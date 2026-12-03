# HSK LockScreen

Offline-first, lightweight native Android application (`minSdk = 24`, Kotlin) that periodically renders a minimalist OLED-dark HSK 1–5 vocabulary card and sets it exclusively as your lock screen wallpaper (`WallpaperManager.FLAG_LOCK`), leaving your home screen wallpaper untouched.

## Project Structure

```text
hsk-lockscreen/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
├── scripts/
│   └── extract_hsk.py                          # Optional PDF-to-JSON regeneration script
└── app/
    ├── build.gradle.kts                        # WorkManager 2.9.1, Gson 2.11.0, minSdk 24
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml             # SET_WALLPAPER permission & MainActivity
        │   ├── assets/
        │   │   └── hsk_vocab.json              # Copied verbatim from ../zh-chino listas vocab/hsk_vocab.json
        │   ├── java/com/example/hsklockscreen/
        │   │   ├── HskWord.kt                  # HskWord model & VocabRepository
        │   │   ├── WallpaperRenderer.kt        # Native-resolution Canvas & StaticLayout renderer
        │   │   ├── WordUpdateWorker.kt         # CoroutineWorker updating FLAG_LOCK
        │   │   └── MainActivity.kt             # Level checkboxes, interval input, Start/Stop
        │   └── res/                            # Dark theme, strings, layout, adaptive/legacy icons
        └── test/java/com/example/hsklockscreen/
            └── HskWordTest.kt                  # Unit tests for JSON filtering & text formatting
```

## Opening & Building in Android Studio

1. Open the `hsk-lockscreen/` folder in **Android Studio** (Ladybug or newer recommended).
2. Let Android Studio sync Gradle (it will download Gradle 8.9 via `gradle-wrapper.properties` and the Android/Kotlin dependencies).
3. Connect an Android device (Android 7.0 / API 24+) or start an emulator and click **Run**.

> Note: If you want to build from the command line without Android Studio, install the Android SDK + Gradle (or generate the wrapper scripts with `gradle wrapper`) and run `./gradlew assembleDebug` / `./gradlew testDebugUnitTest`.

## Device Setup Notes

- **Minimum interval:** Android's `PeriodicWorkRequest` enforces a hard minimum of **15 minutes**.
- **OEM battery optimization:** On MIUI/HyperOS, OneUI, ColorOS, or EMUI, set battery usage for **HSK LockScreen** to **Unrestricted** so background updates are not deferred.
- **Wallpaper Carousel:** Disable any system Lock Screen Wallpaper Carousel / Glance service so it does not overwrite the generated vocabulary wallpaper.

## License & Credits

- **Source Code:** Licensed under the [MIT License](LICENSE). Feel free to fork, modify, and build on it—just keep the attribution!
- **Vocabulary Data:** The HSK 1–5 word lists and example sentences in `hsk_vocab.json` are sourced from [HSK Core](https://hskcore.com).
