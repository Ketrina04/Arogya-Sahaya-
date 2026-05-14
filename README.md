# Arogya Sahaya Local 🏥
# LIVE NOW CLICK ON THE LINK TO USE :- https://arogya-sahaya--isaiahketrina.replit.app
## MindMatrix VTU Internship Program | Project 78
### Android App Development using GenAI — Healthcare

---

## Problem Statement
Elderly patients in rural areas struggle to manage multiple medications and miss health camp dates. Arogya Sahaya is a "Digital Health Companion" that simplifies schedules for non-tech-savvy users.

## Features
- 💊 **Pill Reminder** — Add medicines with Morning/Afternoon/Evening/Night timings. WorkManager triggers notifications even in Doze mode.
- 📊 **Vital Log** — Record BP, heart rate, glucose, and weight daily.
- 📈 **7-Day Trend Chart** — MPAndroidChart line graphs for BP, heart rate, and glucose.
- 📅 **ASHA Connect** — Calendar of local health camps with attendance tracking.
- 🆘 **SOS Button** — Large emergency button with helpline numbers and personal contact.
- 🤖 **AI Health Tip** — Gemini 1.5 Flash generates personalized daily health tips.
- 👤 **Medical Profile** — Store chronic conditions, blood group, emergency contact.

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3 (large fonts, high contrast for elderly)
- **Architecture:** MVVM + Repository Pattern
- **DI:** Hilt
- **DB:** Room (medications, vitals, health camps)
- **Background:** WorkManager (pill reminders survive Doze mode)
- **Charts:** MPAndroidChart (7-day trend)
- **AI:** Google Gemini 1.5 Flash

## Setup
1. Extract ZIP → Open in Android Studio (Hedgehog+)
2. Add Gemini API key in `app/build.gradle`
3. Add JitPack to `settings.gradle` for MPAndroidChart
4. Sync Gradle → Run on device/emulator

## Success Criteria ✅
- Notifications trigger even in Doze mode (WorkManager)
- 7-day trend graph for BP/HR/Glucose
- High-contrast colors and large (18sp+) fonts for elderly accessibility
- Repository Pattern for all data operations
