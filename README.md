# Cloud Connect Paramedics

Cloud Connect Paramedics is an Android application designed to assist paramedics with real-time video communication, vital signs monitoring, prescription management, and USB/Bluetooth device integration.

## Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Modules](#modules)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Building the Project](#building-the-project)
- [Running the App](#running-the-app)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Permissions](#permissions)
- [Dependencies](#dependencies)
- [Contributing](#contributing)
- [License](#license)

## Features

- User authentication (OTP & password)
- Hospital listing and selection
- Real-time video calls using OpenTok and WebRTC
- Prescription PDF viewer
- USB and Bluetooth device integration (UVC, USBC, Nordic BLE)
- Device-specific modules (e.g., Microscope, Alveo Air)
- Local data storage with Room DB
- Real-time updates via WebSocket (Socket.IO)
- Charts & data visualization (MPAndroidChart)

## Tech Stack

- **Language:** Kotlin, Java
- **Frameworks:** AndroidX (AppCompat, Core KTX, Lifecycle, Room)
- **Networking:** Retrofit, OkHttp (logging interceptor)
- **Image Loading:** Glide
- **Video Calling:** OpenTok SDK, WebRTC
- **Real-Time:** Socket.IO-Client
- **Persistence:** Room Database, MMKV
- **Native Integration:** libuvc, libausbc, libnative (NDK/C++)
- **BLE & DFU:** Nordic BLE Scanner, DFU Library
- **PDF Viewer:** Android PDF Viewer
- **Charts:** MPAndroidChart
- **Utilities:** Joda-Time, Amplitude, ImmersionBar, EasyPermissions

## Modules

| Module     | Description                                      |
| ---------- | ------------------------------------------------ |
| `app`      | Main Android application                         |
| `libuvc`   | UVC (USB Video Class) native integration library |
| `libausbc` | Android USB host communication library           |
| `libnative`| Native code (NDK/C++) components                 |

## Prerequisites

- **JDK:** Version 1.8 or higher
- **Android Studio:** Arctic Fox (2020.3.1) or later
- **Android SDK:** API Level 26+
- **NDK & CMake:** Required for building native modules
- **Internet:** For Gradle dependencies

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/your-repo/cloud-connect-paramedics.git
   ```
2. Open the project in Android Studio.
3. Install recommended SDK & NDK components:
   - Android SDK Platform 26+
   - Android SDK Tools
   - NDK (Side by side recommended)
   - CMake

## Building the Project

- In Android Studio, select **File > Sync Project with Gradle Files**.
- Build the project using **Build > Make Project** or via terminal:
  ```bash
  ./gradlew assembleDebug
  ```

## Running the App

1. Connect an Android device or start an emulator (API 26+).
2. Run the application via Android Studio or terminal:
   ```bash
   ./gradlew installDebug
   ```
3. Grant runtime permissions when prompted.

## Project Structure
```
├── app
│   ├── src/main/java/com/cloud/paramedics  # Application code
│   ├── src/main/res                       # Resources
│   └── build.gradle                       # Android module settings
├── libuvc
│   ├── src/main/cpp                      # UVC native code
│   └── build.gradle                      # Library settings
├── libausbc
│   ├── src/main/cpp                      # USB host C++ code
│   └── build.gradle                      # Library settings
├── libnative
│   ├── src/main/cpp                      # Native/NDK integration
│   └── build.gradle                      # Library settings
├── settings.gradle                       # Module configuration
└── build.gradle                          # Root Gradle settings
```

## Configuration

- **API Endpoints:** Defined in `app/src/main/java/com/cloud/paramedics/network/` (Retrofit `BaseUrl`).
- **Socket.IO URL:** Configured in `SocketManager` class.
- **Native Libraries:** `.so` files placed under `app/src/main/jniLibs/`.

## Permissions

The application requires the following runtime permissions:

- Internet & Network: `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`
- Camera & Audio: `CAMERA`, `RECORD_AUDIO`
- Storage: `READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, `READ_MEDIA_*` (API 33+)
- Location: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` (max SDK 30)
- Bluetooth & BLE: `BLUETOOTH`, `BLUETOOTH_ADMIN`, `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, `BLUETOOTH_ADVERTISE`
- USB: `USB_PERMISSION` with USB host feature
- Notifications & Wake Lock: `POST_NOTIFICATIONS`, `WAKE_LOCK`

## Dependencies

Refer to `app/build.gradle` for a complete list of dependencies and versions.

## Contributing

1. Fork the repository.
2. Create a new branch: `git checkout -b feature/my-feature`.
3. Commit changes: `git commit -m "Add my feature"`.
4. Push to your branch: `git push origin feature/my-feature`.
5. Open a Pull Request.

## License

This project is open-source. Please add your chosen license file (e.g., MIT, Apache 2.0) in the root directory. 