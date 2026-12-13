# رحلة القرآن | Quran Journey

Android app prototype for Arabic Quran reading and memorization journeys.

## Working in this build
- Child/adult mode selection.
- Surah index (114 chapters) loaded from AlQuran Cloud.
- Uthmani Quran text loaded by surah from the public AlQuran Cloud API.
- Full-surah Alafasy audio playback with pause/resume.
- Save last opened surah and a manually bookmarked ayah on device.
- Daily goal counter and child progress UI.

## Data source
Quran text and chapter audio are fetched at runtime from AlQuran Cloud. Internet access is required. Review the API provider's terms and verify the text/audio edition before production release. The app does not bundle an offline Mushaf in this version.

## Not implemented yet
AI recitation grading/tajweed, speech recognition, tafsir content, cloud accounts/sync, parent approval, and redeemable rewards are not implemented. UI labels must not be interpreted as those services being available.

## Build
GitHub Actions workflow: Actions -> Build Quran Journey Android APK.
