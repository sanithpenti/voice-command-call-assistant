# Voice-Activated Call Assistant (Android Prototype)

Detects incoming calls and can answer by voice command when the phone is stationary.

## Features
- Incoming call detection (Android 12+)
- Voice input with Android SpeechRecognizer
- On-device TF-IDF + logistic regression intent classifier, with a rule that blocks refusals
- Accelerometer check before answering

## Limitations
- Work in progress; the app must be open on screen
- Ringtone noise may affect speech recognition

## Run
Open in Android Studio, run on a physical phone and grant the permissions.
