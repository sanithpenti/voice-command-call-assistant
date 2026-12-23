# Workflow – Voice Command Call Assistant

## 1. Overview

The Voice Command Call Assistant follows a sequence of operations beginning with voice input and ending with an application response.

The workflow combines speech recognition, intent classification, motion detection, and call management.

## 2. Application Workflow

### Step 1: Application Initialization
- The Android application starts.
- Required application components are initialized.
- The application checks the availability of the required permissions and services.

### Step 2: Voice Input
- The user provides a voice command.
- The microphone captures the user's speech.
- The speech-recognition component converts the speech into text.

### Step 3: Intent Classification
- The recognised text is passed to the machine learning classifier.
- The classifier predicts the command category.
- Supported commands are identified as `ANSWER_CALL`.
- Unsupported commands are classified as `UNKNOWN`.

### Step 4: Intent Validation

The application checks the predicted intent.

- If the intent is `UNKNOWN`, the application does not perform the requested call action.
- If the intent is `ANSWER_CALL`, processing continues to the next stage.

### Step 5: Motion Detection
- The application obtains relevant motion sensor readings.
- It evaluates whether the device is stationary or moving.
- The motion result is passed to the call-handling logic.

### Step 6: Call Management

The application evaluates the conditions for automatic call handling.

- If the device is stationary and the required call conditions and permissions are satisfied, the application attempts the supported call action.
- If the device is moving, automatic answering is prevented.
- If required permissions or conditions are missing, the application handles the operation accordingly.

### Step 7: Result Display
- The application reports the result.
- It displays the relevant call or command status.
- The user can provide another command.

## 3. Workflow Diagram

```mermaid
flowchart TD
    A([Start]) --> B[Launch Android Application]
    B --> C[Initialize Components]
    C --> D[Capture Voice Command]
    D --> E[Convert Speech to Text]
    E --> F[Classify Intent Using ML Model]
    F --> G{Intent Recognised?}
    G -->|No| H[Display Unknown Command]
    G -->|Yes| I[Check Motion Sensor]
    I --> J{Device Stationary?}
    J -->|No| K[Prevent Automatic Answering]
    J -->|Yes| L[Check Call Conditions and Permissions]
    L --> M{Action Permitted?}
    M -->|No| N[Display Failure or Permission Status]
    M -->|Yes| O[Attempt Call Answering]
    O --> P[Display Execution Result]
    H --> Q([Wait for Next Command])
    K --> Q
    N --> Q
    P --> Q
    Q --> D
```

## 4. Example Execution

**Example 1: Supported voice command**

- Input: "Please answer my call."
- Speech recognition: Converts speech into text.
- Intent classification: `ANSWER_CALL`.
- Motion detection: `STATIONARY`.
- Call management: Checks the call state and permissions, then attempts the action.
- Result: Displays the operation status.

**Example 2: Unsupported command**

- Input: "Take a picture."
- Intent classification: `UNKNOWN`.
- Result: The call-answering operation is not executed.

**Example 3: Device is moving**

- Input: "Answer my call."
- Intent classification: `ANSWER_CALL`.
- Motion detection: `MOVING`.
- Result: Automatic answering is prevented.

## 5. Expected Outcome

The intended outcome is an Android application that recognises supported voice commands, identifies user intent, considers device movement, and performs permitted call-management actions.

Actual results depend on the implemented Android APIs, model integration, device permissions, and testing environment.
