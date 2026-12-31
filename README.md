# ALiTA AI - v0.3 (Android)
Logo: new ALiTA Battle Angel badge used as app icon and splash.

## Settings (11 buttons)
1. Permissions: all runtime and system permissions with On/Off status.
2. API Keys: Gemini, OpenAI, ElevenLabs, DeepSeek, Claude, Groq. Paste, Save (encrypted), Test.
3. Naam & Zubaan: your name (ALiTA calls you by it), ALiTA's name, language (English, Urdu, Saraiki, Roman Urdu).
4. Yaadasht: notes with optional one-time reminder time.
5. ALiTA Model: 14 designs with previews; tap to select.
6. Terminal: runs shell commands inside the app sandbox (not full Termux).
7. Live Screen Share: placeholder, next build.
8. Termux Activity: opens Termux if installed.
9. Voice Engine: Gemini Fast (built-in) or ElevenLabs Sarah (playback next build).
10. Namaz Alarm: five daily alarms (Fajr, Zuhr, Asr, Maghrib, Isha), time and on/off editable, repeat daily, restored after reboot.
11. WhatsApp Auto Reply: on/off and reply text per customer type (engine next build).

## Living voice
Avatar breathes, glows and floats on the home screen. Gemini Live persona speaks in a warm, natural, human tone.

## Future: WhatsApp voice
See docs/WHATSAPP_VOICE_PLAN.md. Voice messages and calls via WhatsApp are planned in phases and are not built yet.

## Not yet built (next build)
- WhatsApp auto-reply engine (NotificationListenerService + reply), ElevenLabs audio playback, live screen share, Termux command agent, full Accessibility automation.
- Android cannot turn Accessibility, Notification access, Display over apps or Battery settings on by itself; you turn them on in system Settings.
- Not compiled in this environment. Send the Gradle log if the build fails.

## Build
1. Open ALiTA-AI in Android Studio, or use Termux with the Android SDK and Gradle.
2. Build > Build APK (debug). Install.
3. Settings > API Keys: paste Gemini key, Save, Test.
4. Settings > Permissions: allow Microphone first, then the rest.
5. Settings > Naam & Zubaan: set your name.
