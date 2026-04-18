# 🎥 VideoConnect — Android Video Calling App

A full-featured Android video calling app integrating both **Agora RTC** and **Jitsi Meet** SDKs.

## 📱 Features
- 🎥 HD Real-time Video Calls (Agora)
- 🤝 Group Meetings (Jitsi Meet)
- 🔇 Mute / Unmute Audio
- 📷 Toggle Camera On/Off
- 🔄 Flip Front/Rear Camera
- 🔊 Speaker Toggle
- ⏱️ Call Duration Timer
- 🎨 Beautiful Dark UI with gradients
- 💬 Jitsi built-in chat, raise hand, tile view

## ⚡ Quick Setup

### 1. Agora Setup (for Agora calls)
1. Go to https://console.agora.io → Sign Up (free)
2. Create a new project
3. Copy your **App ID**
4. Open `app/src/main/java/com/mahant/videocall/utils/Constants.kt`
5. Replace `YOUR_AGORA_APP_ID_HERE` with your App ID

### 2. Jitsi Setup
✅ **No setup needed!** Uses the free public `meet.jit.si` server.

### 3. Build & Run
1. Open project in Android Studio
2. Update `local.properties` with your SDK path
3. Sync Gradle → Run on device (API 26+)

## 🏗️ Architecture
```
XML + Kotlin + MVVM (No Hilt)
├── ui/activity/
│   ├── SplashActivity.kt
│   ├── HomeActivity.kt
│   ├── AgoraCallActivity.kt
│   └── JitsiCallActivity.kt
├── agora/
│   └── AgoraManager.kt
└── utils/
    ├── Constants.kt
    ├── PermissionHelper.kt
    └── Extensions.kt
```

## 🔑 Permissions Required
- CAMERA
- RECORD_AUDIO
- INTERNET
