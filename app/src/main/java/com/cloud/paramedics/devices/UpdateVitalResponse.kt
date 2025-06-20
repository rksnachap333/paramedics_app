package com.cloud.paramedics.devices


import com.google.gson.annotations.SerializedName

/**
 * Data class representing the response after updating vital records.
 *
 * @property data Container for appointment details and vital update information.
 * @property message Server response message or status.
 */
data class UpdateVitalResponse(
    @SerializedName("data")
    val `data`: Data = Data(),
    @SerializedName("message")
    val message: String = ""
) {
    /**
     * Container holding appointment metadata and list of vital measurements.
     *
     * @property appointmentDate Scheduled appointment date.
     * @property appointmentStart Appointment start time.
     * @property appointmentEnd Appointment end time.
     * @property appointmentStatus Current status of the appointment.
     * @property vitals List of vital measurement records associated with the appointment.
     */
    data class Data(
        @SerializedName("appointment_date")
        val appointmentDate: String = "",
        @SerializedName("appointment_end")
        val appointmentEnd: String = "",
        @SerializedName("appointment_format_id")
        val appointmentFormatId: String = "",
        @SerializedName("appointment_start")
        val appointmentStart: String = "",
        @SerializedName("appointment_status")
        val appointmentStatus: String = "",
        @SerializedName("appointment_type")
        val appointmentType: String = "",
        @SerializedName("cheif_complaint")
        val cheifComplaint: String = "",
        @SerializedName("created_at")
        val createdAt: String = "",
        @SerializedName("created_by")
        val createdBy: String = "",
        @SerializedName("deleted_at")
        val deletedAt: Any = Any(),
        @SerializedName("deleted_by")
        val deletedBy: Any = Any(),
        @SerializedName("doctor_id")
        val doctorId: String = "",
        @SerializedName("document")
        val document: String = "",
        @SerializedName("front_desk_attender")
        val frontDeskAttender: String = "",
        @SerializedName("_id")
        val id: String = "",
        @SerializedName("is_revisiting")
        val isRevisiting: Boolean = false,
        @SerializedName("kiosk_id")
        val kioskId: String = "",
        @SerializedName("patient_id")
        val patientId: String = "",
        @SerializedName("prescription")
        val prescription: List<Any> = listOf(),
        @SerializedName("revisiting_followup")
        val revisitingFollowup: Boolean = false,
        @SerializedName("session_id")
        val sessionId: String = "",
        @SerializedName("time_slot")
        val timeSlot: String = "",
        @SerializedName("token")
        val token: Int = 0,
        @SerializedName("type")
        val type: String = "",
        @SerializedName("updated_at")
        val updatedAt: String = "",
        @SerializedName("updated_by")
        val updatedBy: Any = Any(),
        @SerializedName("upload_document")
        val uploadDocument: List<Any> = listOf(),
        @SerializedName("__v")
        val v: Int = 0,
        @SerializedName("video_call_screenrecording")
        val videoCallScreenrecording: List<Any> = listOf(),
        @SerializedName("video_call_screenshot")
        val videoCallScreenshot: List<Any> = listOf(),
        @SerializedName("vitals")
        val vitals: List<Vital> = listOf(),
        @SerializedName("vonage_token")
        val vonageToken: String = ""
    ) {
        /**
         * Represents a single vital measurement record for various body parameters.
         */
        data class Vital(
            @SerializedName("blood_glucose")
            val bloodGlucose: String = "",
            @SerializedName("blood_oxygen")
            val bloodOxygen: String = "",
            @SerializedName("blood_pressure")
            val bloodPressure: String = "",
            @SerializedName("createdAt")
            val createdAt: String = "",
            @SerializedName("deletedAt")
            val deletedAt: Any = Any(),
            @SerializedName("_id")
            val id: String = "",
            @SerializedName("spirometer")
            val spirometer: String = "",
            @SerializedName("temperature")
            val temperature: String = "",
            @SerializedName("updatedAt")
            val updatedAt: String = "",
            @SerializedName("weight")
            val weight: String = "",
            @SerializedName("ecg")
            val ecg: String = "",
            @SerializedName("stethoscope")
            val stethoscope: String = "",
            @SerializedName("autoscope")
            val autoscope: String = "",
            @SerializedName("dermoscope")
            val dermoscope: String = "",
        )
    }
}