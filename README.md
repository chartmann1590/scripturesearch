# ScriptureSearch

Look up any Bible verse or passage by its reference.

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![MIT License](https://img.shields.io/badge/License-MIT-green.svg)

## Features

- **Verse lookup:** type a reference such as John 3:16, Psalm 23 or Romans 8:28-39 and read the passage.
- **Copy:** copy the reference and verse text to paste anywhere.
- **Public domain text:** verses come from [bible-api.com](https://bible-api.com/) (World English Bible by default).

The app needs an internet connection to look up verses.

## Ads and privacy

The app is free and shows one banner ad, on the search screen only, in its own section below the content. It uses Google AdMob (with Google's consent message where required), Firebase Analytics and Firebase Crashlytics. See [privacy.html](privacy.html) for the full privacy policy. Ad privacy choices are in the app under About and privacy.

## Download

[![Get it on Google Play](https://img.shields.io/badge/Google_Play-414141?style=for-the-badge&logo=google-play&logoColor=white)](https://play.google.com/store/apps/details?id=com.charles.bible)

## Building

Android Studio project (Java, minSdk 24, targetSdk 36). Add your own `app/google-services.json`, then build:

```
./gradlew assembleDebug
```

A signed release bundle needs `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS` and `RELEASE_KEY_PASSWORD` set in the environment:

```
./gradlew bundleRelease
```

## License

MIT, see [LICENSE](LICENSE).

## Contact

Charles Hartmann, me@charleshartmann.com
