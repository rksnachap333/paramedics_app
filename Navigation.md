# Navigation Flow

This document outlines how users navigate through the Paramedics Android application, including both screen-to-screen transitions and in-call device overlays.

---

## 1. Launch & Authentication

1. **Splash Screen** (SplashFragment)
   - App initializes settings, checks for stored auth tokens.
   - If token exists and is valid → navigate to **MainActivity**.
   - Otherwise → navigate to **LoginActivity**.

2. **LoginActivity**
   - User enters credentials (username/password).
   - On **Login** button:
     - Call `ApiInterface.callLoginApi()`.
     - If OTP required → navigate to **LoginWithOtpActivity**.
     - Otherwise on success → navigate to **MainActivity**.

3. **LoginWithOtpActivity**
   - User enters one-time password (OTP).
   - On **Submit OTP**:
     - Call `ApiInterface.callOTPSubmitApi()`.
     - On success → navigate to **MainActivity**.

---

## 2. Main App Flow

### 2.1 Appointment Listing

- **MainActivity**
  - Displays a paginated list of upcoming appointments via a RecyclerView.
  - Each item uses `AppointmentAdapter` to show patient name, time slot, and status.
  - On tapping an appointment:
    - Optionally show details or directly start video call → **VideoCallActivity**.

### 2.2 Prescription Preview

- **View Prescription** (from prescription icon in appointment item)
  - Opens **ViewPrescriptionResponse** screen or dialog.
  - Displays doctor's prescription details fetched via `callPrescriptionPreviewApi()`.

---

## 3. Video Call & In-Call Measurements

1. **VideoCallActivity**
   - Establishes a real-time call using Vonage/OpenTok.
   - REST endpoints:
     - `callVideoCallApi()`, `endVideoCallApi()`, `completeVideoCallApi()` manage call state.
   - Contains UI controls for ending the call, toggling audio/video, and measurement tools.

2. **Measurement Dialogs** (Overlay on VideoCallActivity)
   - User can launch one of the following dialogs from in-call toolbar:
     - `WeightDeviceListDialog` → measure weight
     - `TemperatureDialog` → measure temperature
     - `BloodPressureDialog` → measure blood pressure
     - `MinttiBluetoothDevicesList` + `WaveView` → SpO₂ measurement
     - `StethoscopeDialog` → audio capture from digital stethoscope
   - Each dialog scans for/ connects to BLE devices, streams data, and on completion calls the appropriate `callUpdateVital...Api()` endpoint.

3. **Device Reading Dialog**
   - `DeviceReadingDialog` is a generic UI for reading data from any supported device.
   - Can be used from **MainActivity** or **VideoCallActivity** if showing a static list of devices.

---

## 4. Microscope & UVC Camera

1. **MicroscopeActivity**
   - Launched from VideoCallActivity to show microscope view.
   - Manages permissions and wake lock.

2. **MicroscopeDialog** (Fragment Switch)
   - `openMicroscope()` / `openAutoScope()` replace the remote video container with:
     - **DermaScopeFragment** for high-detail microscopy
     - **AutoScopeFragment** for auto-focus mode

3. **UVC Streams & Multi-Camera**
   - `MultiCameraDialog` hosts **DemoMultiCameraFragment** for multiple UVC devices.
   - In-call custom `BaseVideoCapturer` classes (`CustomVideoCapturer`, `BitmapVideoCapturer`) wrap UVC or bitmap sources into WebRTC frames.

---

## 5. Back & Exit Behavior

- **Back button** on any fragment or dialog dismisses the overlay, returning to VideoCallActivity or MainActivity.
- **VideoCallActivity** back (or End Call) will prompt the user to confirm ending the call and navigate back to **MainActivity**.
- **MainActivity** back exits the app (or shows a confirmation toast).

---

*End of Navigation Flow* 