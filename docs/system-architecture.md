# System Architecture – Voice Command Call Assistant

## 1. Introduction

The Voice Command Call Assistant is an Android-based application designed to support hands-free call management using voice commands, machine learning-based intent classification, and motion sensor information.

The system is intended to identify a user's voice command, determine the requested action, check relevant conditions, and execute an appropriate call-management operation.

## 2. System Components

### 2.1 Android Application Interface
- Provides the main application interface.
- Displays application status and command results.
- Allows users to interact with the application.

### 2.2 Voice Recognition Module
- Captures voice input through the device microphone.
- Converts speech into text using the configured speech-recognition mechanism.
- Passes the recognized text to the intent-classification component.

### 2.3 Machine Learning Intent Classification
- Identifies the intent behind the recognized command.
- Classifies commands into supported categories, such as `ANSWER_CALL` and `UNKNOWN`.
- Uses the trained classification model to distinguish supported commands from unrelated commands.

### 2.4 Motion Detection Module
- Uses Android device motion sensor data, where supported.
- Evaluates whether the device is stationary or moving.
- Provides motion information to the call-handling logic.

### 2.5 Call Management Module
- Receives the classified intent and relevant motion information.
- Checks whether the conditions for the requested action are satisfied.
- Performs the permitted call-management operation through the Android APIs and permissions available to the application.

### 2.6 Result and Status Module
- Displays the result of command processing.
- Communicates whether the command was accepted, rejected, or not recognised.

## 3. System Architecture Diagram

```mermaid
flowchart TD
    A[User] --> B[Android Application]
    B --> C[Voice Input]
    C --> D[Speech Recognition]
    D --> E[Recognised Text]
    E --> F[ML Intent Classifier]
    F --> G{Intent}
    G -->|ANSWER_CALL| H[Motion Detection]
    G -->|UNKNOWN| I[Reject Unsupported Command]
    H --> J{Device Stationary?}
    J -->|Yes| K[Call Management]
    J -->|No| L[Prevent Automatic Action]
    K --> M[Execution Result]
    I --> M
    L --> M
    M --> N[Display Status to User]
```

## 4. System Working

1. The user provides a voice command.
2. The voice recognition module converts the speech into text.
3. The intent classifier analyses the recognised text.
4. If the intent is unsupported, the system returns an unknown-command result.
5. If the intent is `ANSWER_CALL`, the application checks the relevant motion condition.
6. The call-management component proceeds only when its required conditions and Android permissions are satisfied.
7. The application displays the resulting status.

## 5. Technologies

The project may use the following technologies, depending on the final implementation:

- Kotlin – Android application development.
- Android Studio – Development environment.
- Android Speech Recognition APIs – Voice input.
- Machine Learning – Intent classification.
- Logistic Regression – Classification algorithm, if used by the deployed model.
- Android Sensor APIs – Motion detection.
- Android Telephony APIs – Call-related functionality, subject to platform restrictions and permissions.

## 6. Conclusion

The proposed architecture combines voice interaction, intent classification, motion awareness, and Android call-management functionality to support a hands-free calling experience.
