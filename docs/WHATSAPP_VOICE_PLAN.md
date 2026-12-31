# ALiTA AI - WhatsApp Voice (Future Build Plan)

Status: PLANNED. Not built, not tested. Nothing in this file works yet.

## What ALiTA will do (target)
1. Voice command: "ALiTA, Rashid ko WhatsApp par voice message bhejo."
2. Find the contact from your saved contacts (contact permission needed).
3. If no message is given, ALiTA asks what to say.
4. Text is turned into a natural female voice (Gemini for understanding, ElevenLabs or Google Cloud TTS for voice) and saved as an audio file.
5. ALiTA opens WhatsApp on that contact with the audio attached and waits for your OK before sending.
6. Voice call: ALiTA opens that contact's chat, asks "Call karoon?", and only calls after you say yes.

## Honest limits (read before building)
- WhatsApp has no official Android intent to start a voice call to a named contact. The safe option is opening the chat and letting you tap the call button.
- Sending an audio file to a specific contact is done with the Android share sheet (ACTION_SEND, audio file, package com.whatsapp) or a wa.me link. You confirm the recipient on screen.
- Fully automatic tapping through Accessibility Service is fragile (breaks on WhatsApp updates) and can break WhatsApp's terms. It will not be used to send or call without your confirmation.
- Auto-reply reads incoming notifications (NotificationListenerService) and replies only with your saved text.
- No unofficial WhatsApp APIs or reverse-engineered protocols.

## Build phases
- Phase A: Contact lookup + confirmation screen (no sending yet).
- Phase B: Text to speech file generation (ElevenLabs/Google TTS), playback preview.
- Phase C: Share audio to the chosen WhatsApp contact, user taps send.
- Phase D: Open chat and start call after explicit "haan".
- Phase E: Voice command input via SpeechRecognizer (Urdu, Hindi, English) and voice speed/pitch settings.
- Phase F: Auto-reply engine (NotificationListenerService).

Each phase must be built, compiled and tested on a real phone before it is marked done.

## Keys needed
- Gemini API key (already in settings)
- ElevenLabs API key (already in settings) or Google Cloud TTS key
- Stored encrypted with SecureKeys.kt. Never hard-coded.
