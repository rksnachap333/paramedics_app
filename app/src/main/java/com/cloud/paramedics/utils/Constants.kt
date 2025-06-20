package com.cloud.paramedics.utils

/**
 * Holds application-wide constant values for session keys, API parameters,
 * activity extras, and device/vital type identifiers.
 */
object Constants {
    //Session Keys
    const val IS_INTRO_SEEN = "intro"
    const val SESSION_DOMAIN = "tenant-id"
    const val USER_TOKEN = "token"
    const val FULLNAME = "fullname"

    var SPIRO = false
    var SPIRO_DOCTORNAME = ""
    var SPIRO_APPOINTMENTID = ""
    var SPIRO_DOCTORID = ""
    var SPIRO_PATIENTID = ""
    var SPIRO_PHONE = ""
    var SPIRO_OPERATOR_PHONE = ""

    const val TYPE = "paramedic"

    const val ONLINE = "online"

    //Domain name
    var DOMAIN_NAME: String? = "141"
    var TOKEN: String? = ""
    const val HOSPITAL_NAME: String = "hospital_name"
    const val KIOSK_ID = "KIOSK_ID"

    //LOGIN
    const val LOGIN_USERNAME = "username"
    const val LOGIN_PASSWORD = "password"
    const val LOGIN = "LOGIN"
    const val signUp_type = "type"

    //OTP
    const val number = "number"
    const val code = "code"

    //Forgot Password
    const val forgot_password_id = "id"
    const val forgot_password_new = "password"
    const val forgot_password_confirm = "confirmPassword"
    const val APPOINTMENT_ID = "APPOINTMENT_ID"
    const val DOCTOR_NAME = "DOCTOR_NAME"

    //Update vital
    const val WEIGHT = "weight"
    const val TEMPERATURE = "temperature"
    const val HEIGHT = "height"


    const val SPIROMETER = "spirometer"
    const val STETHOSCOPE = "stethoscope"
    const val SCREENSHOT = "screenshot"


    //STETHOSCOPE
    const val STETHOSCOPE_TYPE = "stethoscope_details[0][type]"
    const val STETHOSCOPE_VALUE = "stethoscope_details[0][value]"
    const val STETHOSCOPE_TYPE_1 = "stethoscope_details[1][type]"
    const val STETHOSCOPE_VALUE_1 = "stethoscope_details[1][value]"

    //BLOOD_PRESSURE
    const val BLOOD_PRESSURE = "blood_pressure"
    const val BLOOD_PRESSURE_SYSTOLIC = "others[systolic_blood_pressure]"
    const val BLOOD_PRESSURE_DIASTOLIC = "others[diastolic_pressure]"
    const val BLOOD_PRESSURE_DATA_POINTS = "others[data_points]"
    const val BLOOD_PRESSURE_MEASURING_TIME = "others[measuring_time]"

    //BLOOD_GLUCOSE
    const val BLOOD_GLUCOSE = "blood_glucose"
    const val BLOOD_GLUCOSE_SUGAR_VALUE = "others[sugar_value]"
    const val BLOOD_GLUCOSE_GLUCOSE_SUM = "others[glucose_sum]"
    const val BLOOD_GLUCOSE_BG_COUNT = "others[bg_count]"

    //BLOOD_OXYGEN
    const val BLOOD_OXYGEN = "blood_oxygen"
    const val BLOOD_OXYGEN_HEART_RATE = "others[heart_rate]"
    const val BLOOD_OXYGEN_BLOOD_OXYGEN = "others[blood_oxygen]"

    //ECG
    const val ECG = "ECG"
    const val ECG_AVERAGE_HEART_RATE = "others[average_heart_rate]"
    const val ECG_AVERAGE_RR_MAX = "others[rr_max]"
    const val ECG_AVERAGE_RR_MIN = "others[rr_min]"
    const val ECG_AVERAGE_BR = "others[br]"
    const val ECG_AVERAGE_HRV = "others[hrv]"

    const val DERMASCOPE = "DERMASCOPE"
    const val AUTOSCOPE = "AUTOSCOPE"


    //Spirometer response keys
    const val FEV1_Lt = "FEV1_Lt"
    const val FEV1_P = "FEV1_P"
    const val FEV1LLN = "FEV1LLN"
    const val FEV1 = "FEV1"
    const val FEV1_P_PER = "FEV1_P_PER"
    const val FEV1_Z = "FEV1_Z"

    const val FVC_Lt = "FVC_Lt"
    const val FVC_P = "FVC_P"
    const val FVCLLN = "FVCLLN"
    const val FVC = "FVC"
    const val FVC_P_PER = "FVC_P_PER"
    const val FVC_Z = "FVC_Z"

    const val FEV1_FVC_ratio = "FEV1_FVC_ratio"
    const val ratio_P = "ratio_P"
    const val FEF75 = "FVC_FEV1LLN"
    const val ratio = "ratio"
    const val ratio_P_PER = "ratio_P_PER"
    const val ratio_Z = "ratio_Z"

    const val PEF_Lt_sec = "PEF_Lt_sec"
    const val PEF = "PEF"

    const val MEF75_25 = "MEF75_25"
    const val FEF2575_P = "FEF2575_P"
    const val FEF2575LLN = "FEF2575LLN"
    const val FEF2575 = "FEF2575"
    const val FEF2575_P_PER = "FEF2575_P_PER"
    const val FEF2575_Z = "FEF2575_Z"

    const val Duration_Exhale = "Duration_Exhale"
    const val duration_exhl = "duration_exhl"


}