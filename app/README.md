# App Module - Cloud Connect Paramedics

The `app` module is the main Android application for **Cloud Connect Paramedics**. It contains all UI, business logic, network communication, data persistence, and device integration code.

## Table of Contents
- [Directory Structure](#directory-structure)
- [Build Configuration](#build-configuration)
- [Dependencies](#dependencies)
- [Application Components](#application-components)
- [Network Layer](#network-layer)
- [Data Persistence](#data-persistence)
- [Native & Device Integration](#native--device-integration)
- [Resources & Assets](#resources--assets)
- [Testing](#testing)
- [Running & Debugging](#running--debugging)
- [API Endpoints](#api-endpoints)

## Directory Structure
```
app/
├── build.gradle                    # Android module Gradle settings
├── proguard-rules.pro              # ProGuard rules
├── libs/                           # Third-party JAR/AAR dependencies
├── src/
│   ├── main/
│   │   ├── java/com/cloud/paramedics  # Kotlin/Java source code
│   │   ├── res/                        # Layouts, strings, drawables, etc.
│   │   ├── AndroidManifest.xml        # Module manifest
│   │   ├── assets/                     # Fonts, HTML, other assets
│   │   └── jniLibs/                    # Native `.so` libraries
│   ├── test/                          # Local unit tests
│   └── androidTest/                   # Instrumented UI tests
└── README.md                         # (this file)
```

## Build Configuration
Open `app/build.gradle` to view and modify:
- **compileSdk**: 34
- **minSdk**: 26
- **targetSdk**: 34
- **ViewBinding**: enabled
- **NDK ABI Filters**: `armeabi-v7a`, `arm64-v8a`, `x86_64`, `x86`
- **Java/Kotlin Options**: Java 1.8, Kotlin jvmTarget = 1.8

## Dependencies
Key dependencies declared in `build.gradle`:

| Category             | Libraries / Versions                                    |
| -------------------- | ------------------------------------------------------- |
| AndroidX Core        | `core-ktx:1.13.1`, `appcompat:1.7.0`, `lifecycle:2.8.3` |
| Material & UI        | `material:1.12.0`, `constraintlayout:2.1.4`, `cardview`  |
| Networking           | `retrofit:2.9.0`, `okhttp-logging:5.0.0-alpha.1`        |
| Image Loading        | `glide:4.16.0`                                          |
| Video Calling        | `opentok-android-sdk:2.25.3`, `webrtc-sdk:125.6422.06.1` |
| Real-time & WebSocket| `socket.io-client:2.0.0`                                |
| PDF Viewer           | `android-pdf-viewer:3.2.0-beta.3`                       |
| Charts               | `MPAndroidChart:3.1.0`                                  |
| Persistence          | `room:1.1.1`, `mmkv:1.2.12`                             |
| BLE & USB            | Nordic BLE & DFU, `libuvc`, `libausbc`, `libnative`     |
| Utilities            | `joda-time`, `amplitude`, `immersionbar`, `easypermissions` |

## Application Components

### `MyApplication`
- Custom `Application` subclass that initializes SDKs (e.g., Amplitude, MMKV).

### Activities
| Activity                             | Description                                           |
| ------------------------------------ | ----------------------------------------------------- |
| `WelcomeScreenActivity` (Launcher)   | App entry point, splash screen                        |
| `LoginActivity` / `LoginWithOtpActivity` | User authentication flows                      |
| `ForgotPasswordActivity`             | Password recovery                                     |
| `MainActivity`                       | Dashboard & navigation host                           |
| `HospitalActivity`                   | Hospital listing & selection                          |
| `VideoCallActivity`                  | Real-time video calls (OpenTok + WebRTC)              |
| `ViewPrescriptionActivity`           | Display PDF prescriptions                             |
| `MicroscopeActivity`                 | USB microscope device integration                     |

### Fragments
(If any UI is fragment-based, list here.)

## Network Layer

- **Retrofit** interfaces live under `com.cloud.paramedics.network`.
- **Base URL** and interceptors configured in `NetworkService`.
- **WebSockets** managed by `SocketManager` (Socket.IO).

## Data Persistence

- **Room Database**:
  - Entities and DAOs in `com.cloud.paramedics.db`.
  - Database instance created in `AppDatabase`.
- **MMKV** for lightweight key-value caching.

## Native & Device Integration

- **USB Video (UVC)**: via `libuvc` native library and JNI wrappers.
- **USB Host Communication**: via `libausbc` and AAR libs under `libs/`.
- **Bluetooth & BLE**: Nordic scanner, DFU updates.

## Resources & Assets

- **Layouts**: XML in `res/layout/`.
- **Drawables**: Icons, selectors in `res/drawable/`.
- **Values**: Strings, colors, dimensions in `res/values/`.
- **XML**: Device filters (`res/xml/device_filter.xml`).

## Testing

- **Unit tests** in `app/src/test/java`.
- **UI tests** in `app/src/androidTest/java`.
- Run tests via Gradle:
  ```bash
  ./gradlew testDebugUnitTest
  ./gradlew connectedAndroidTest
  ```

## Running & Debugging

1. In Android Studio, sync Gradle.
2. Select a device or emulator (API 26+).
3. Run or debug `app` configuration.
4. Monitor logs in Logcat and set breakpoints in Activities or ViewModels. 

## API Endpoints  
Detailed documentation for each API call exposed in `ApiInterface.kt`.  

### Hospital  
**callHospitalListApi**  
```kotlin
fun callHospitalListApi(): Call<HospitalListResponse>
```  
- HTTP Method: GET  
- Endpoint: `/api/tenant/tenant-list`  
- Description: Retrieves the list of available hospitals (tenants).  

### Authentication  
**callLoginApi**  
```kotlin
fun callLoginApi(haspMap: HashMap<String, String>): Call<LoginResponse>
```  
- HTTP Method: POST  
- Endpoint: `/api/auth/login`  
- Parameters:  
  - `haspMap`: keys: `username`, `password`  
- Description: Authenticates a user with credentials and returns a session token.  

**callLoginOTPApi**  
```kotlin
fun callLoginOTPApi(haspMap: HashMap<String, String>): Call<LoginOtpGenerateResponse>
```  
- HTTP Method: POST  
- Endpoint: `/api/auth/loginOtpGenerate`  
- Parameters:  
  - `haspMap`: keys: `mobileNumber`  
- Description: Generates and sends an OTP for login.  

**callOTPSubmitApi**  
```kotlin
fun callOTPSubmitApi(haspMap: HashMap<String, String>): Call<LoginResponse>
```  
- HTTP Method: POST  
- Endpoint: `/api/auth/logincheckOtp`  
- Parameters:  
  - `haspMap`: keys: `mobileNumber`, `otp`  
- Description: Verifies the submitted OTP to complete login.  

### Password Recovery  
**callForgotPasswordOTPApi**  
```kotlin
fun callForgotPasswordOTPApi(haspMap: HashMap<String, String>): Call<LoginOtpGenerateResponse>
```  
- HTTP Method: POST  
- Endpoint: `/api/auth/forgetPasswordOtpGenerate`  
- Parameters:  
  - `haspMap`: keys: `mobileNumber`  
- Description: Generates and sends an OTP for password reset.  

**callForgotPasswordOTPSubmitApi**  
```kotlin
fun callForgotPasswordOTPSubmitApi(haspMap: HashMap<String, String>): Call<ForgotPasswordResponse>
```  
- HTTP Method: POST  
- Endpoint: `/api/auth/forgetPasswordCheckOtp`  
- Parameters:  
  - `haspMap`: keys: `mobileNumber`, `otp`  
- Description: Verifies OTP for password recovery.  

**callUpdatePasswordApi**  
```kotlin
fun callUpdatePasswordApi(haspMap: HashMap<String, String>): Call<LoginOtpGenerateResponse>
```  
- HTTP Method: POST  
- Endpoint: `/api/auth/updatePassword`  
- Parameters:  
  - `haspMap`: keys: `mobileNumber`, `newPassword`  
- Description: Updates the user password after OTP verification.  

### Appointments  
**callAppointmentListApi**  
```kotlin
fun callAppointmentListApi(
    id: String,
    type: String,
    page: String,
    limit: String
): Call<AppointmentListResponse>
```  
- HTTP Method: GET  
- Endpoint: `/api/appointment/appointment-list/{id}`  
- Path Param: `id` (patient or paramedic ID)  
- Query Params: `view`, `page`, `limit`  
- Description: Fetches paginated appointment list for the given ID.  

**callAttachmentUploadApi**  
```kotlin
fun callAttachmentUploadApi(
    patientId: String,
    title: RequestBody?,
    description: RequestBody?,
    id: RequestBody?,
    file: MultipartBody.Part
): Call<UploadFileAttachmentResponse>
```  
- HTTP Method: PUT  
- Endpoint: `/api/appointment/upload-appointment-document/{patientid}`  
- Path Param: `patientid`  
- Multipart Parts:  
  - `title`, `description`, `id` (text),  
  - `file`: PDF or image document  
- Description: Uploads a document attachment to an appointment.  

### Video Calls  
**callVideoCallApi**  
```kotlin
fun callVideoCallApi(id: String, paramedicId: String): Call<VideoCallResponse>
```  
- HTTP Method: PUT  
- Endpoint: `/api/appointment/video-call/{id}`  
- Path Param: `id` (appointment ID)  
- Field: `paramedic_id`  
- Description: Initiates a video call session.  

**endVideoCallApi**  
```kotlin
fun endVideoCallApi(
    id: String,
    status: String,
    doctorId: String,
    paramedicId: String
): Call<BaseResponse>
```  
- HTTP Method: PUT  
- Endpoint: `/api/appointment/video-call-statusupdate/{id}`  
- Fields: `status`, `doctor_id`, `paramedic_id`  
- Description: Updates video call status during the session.  

**completeVideoCallApi**  
```kotlin
fun completeVideoCallApi(id: String, haspMap: HashMap<String, String>): Call<BaseResponse>
```  
- HTTP Method: PUT  
- Endpoint: `/api/appointment/video-call-end/{id}`  
- FieldMap: any additional end call data  
- Description: Marks the video call as completed.  

### Prescriptions  
**callPrescriptionPreviewApi**  
```kotlin
fun callPrescriptionPreviewApi(id: String): Call<ViewPrescriptionResponse>
```  
- HTTP Method: PUT  
- Endpoint: `/api/appointment/prescription-preview/list/{id}`  
- Path Param: `id`  
- Description: Retrieves prescription PDF data for preview.  

### Vital Sign Updates  
All vitals use the same base endpoint:  
`PUT /api/appointment/update-vital/{id}`  

| Method                         | Parts                                  | Description                |
| ------------------------------ | -------------------------------------- | -------------------------- |
| `callUpdateWeightApi`          | `weight`                               | Updates patient weight      |
| `callUpdateTemperatureApi`     | `temperature`                          | Updates patient temperature |
| `callUpdateHeightApi`          | `height`                               | Updates patient height      |
| `callUpdateBloodPressureApi`   | `blood_pressure`, `systolic`, `diastolic`, `data_points`, `measuring_time` | Updates blood pressure    |
| `callUpdateBloodOxygenApi`     | `blood_oxygen`, `heart_rate`, `blood_oxygen` | Updates SpO₂ and heart rate |
| `callUpdateBloodGlucoseApi`    | `blood_glucose`, `sugar_value`, `glucose_sum`, `bg_count` | Updates blood glucose   |
| `callUpdateSpirometerApi`      | `spirometer`                           | Updates spirometer reading  |
| `callUpdateStethoscopeApi`     | `stethoscope_type`, `value`, `type_1`, `value_1`, `file` | Uploads stethoscope audio  |
| `callUpdateEcgApi`             | `avg_hr`, `rr_max`, `rr_min`, `br`, `hrv`, `file` | Uploads ECG data file     |
| `callUpdateDermaScopeApi`      | similar to stethoscope with image file | Uploads dermascope image    | 