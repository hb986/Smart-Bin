# رحلة القرآن | Quran Journey

Android Quran reading and memorization journey app built with Kotlin and Jetpack Compose.

## Current prototype features
- Child and adult entry modes.
- Child-friendly, colorful memorization path inspired by level-based puzzle games.
- 15 starter stages: individual verses from Al-Fatiha, Al-Ikhlas, and Al-Falaq.
- Each stage loads its verse, can play its recitation, and opens single-verse speech practice.
- Sequential stage unlocking and local progress persistence on the device.
- Quran index with all 114 surahs and Uthmani text loaded from AlQuran Cloud.
- Full-surah Alafasy audio playback in the Mushaf.
- Arabic speech recognition through the Android speech recognition service, with approximate text similarity comparison.
- Microphone permission requested at runtime.

## Important limitations
- Speech recognition accuracy depends on the device/service and network. Similarity is an approximate text comparison, not a certified Quran recitation assessment.
- Tajweed, articulation points, and pronunciation rules are not automatically graded.
- Stage completion is currently confirmed by the learner; it is not automatically awarded from the speech score.
- Current stage path is a starter sample, not the complete Quran memorization curriculum.
- Tafsir, cloud accounts/sync, parent approval, and rewards are not implemented.
- Quran text/audio are fetched online; this prototype does not include an offline Mushaf.

## Data source
Quran text and recitation audio are fetched at runtime from AlQuran Cloud. Internet access is required. Verify provider terms and Quran edition before production release.

## Build
GitHub Actions -> Build Quran Journey Android APK.
