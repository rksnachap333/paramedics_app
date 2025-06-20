package com.cloud.paramedics.video


import com.google.gson.annotations.SerializedName

/**
 * Represents the API response for fetching video call session and appointment details.
 *
 * @property data Payload containing video call and appointment metadata.
 * @property message Informational message returned by the server.
 */
data class VideoCallResponse(
    @SerializedName("data")
    val data: Data?,
    @SerializedName("message")
    val message: String?
) {
    /**
     * Contains details required to initiate or display a video call session.
     *
     * @property appointmentDate Scheduled appointment date.
     * @property appointmentStart Scheduled start time.
     * @property appointmentEnd Scheduled end time.
     * @property sessionId Session identifier for the video SDK.
     * @property token Authentication token for connecting to the session.
     * @property vonageApiKey API key for Vonage platform.
     * @property vonageToken Token for Vonage session.
     * @property patientDetails Demographic and medical info of the patient.
     * @property uploadDocument List of documents attached to the appointment.
     */
    data class Data(
        @SerializedName("appointment_date")
        val appointmentDate: String?,
        @SerializedName("appointment_end")
        val appointmentEnd: String?,
        @SerializedName("appointment_format_id")
        val appointmentFormatId: String?,
        @SerializedName("appointment_start")
        val appointmentStart: String?,
        @SerializedName("appointment_status")
        val appointmentStatus: String?,
        @SerializedName("appointment_type")
        val appointmentType: String?,
        @SerializedName("cheif_complaint")
        val cheifComplaint: String?,
        @SerializedName("created_at")
        val createdAt: String?,
        @SerializedName("created_by")
        val createdBy: String?,
        @SerializedName("deleted_at")
        val deletedAt: Any?,
        @SerializedName("deleted_by")
        val deletedBy: Any?,
        @SerializedName("doctor_id")
        val doctorId: String?,
        @SerializedName("document")
        val document: String?,
        @SerializedName("front_desk_attender")
        val frontDeskAttender: String?,
        @SerializedName("_id")
        val id: String?,
        @SerializedName("is_revisiting")
        val isRevisiting: Boolean?,
        @SerializedName("kiosk_id")
        val kioskId: String?,
        @SerializedName("paramedic_attender")
        val paramedicAttender: String?,
        @SerializedName("paramedic_id")
        val paramedicId: String?,
        @SerializedName("patientDetails")
        val patientDetails: PatientDetails?,
        @SerializedName("patient_id")
        val patientId: String?,
        @SerializedName("prescription")
        val prescription: List<Any?>?,
        @SerializedName("revisiting_followup")
        val revisitingFollowup: Boolean?,
        @SerializedName("session_id")
        val sessionId: String?,
        @SerializedName("time_slot")
        val timeSlot: String?,
        @SerializedName("token")
        val token: Int?,
        @SerializedName("type")
        val type: String?,
        @SerializedName("updated_at")
        val updatedAt: String?,
        @SerializedName("updated_by")
        val updatedBy: Any?,
        @SerializedName("upload_document")
        val uploadDocument: List<UploadDocument?>?,
        @SerializedName("__v")
        val v: Int?,
        @SerializedName("vonage_api_key")
        val vonageApiKey: String?,
        @SerializedName("vonage_token")
        val vonageToken: String?,
        @SerializedName("doctor_status")
        val doctorStatus: String?
    ) {
        /**
         * Detailed demographic and medical information for a patient.
         *
         * @property id Unique patient identifier.
         * @property fullname Patient's full name.
         * @property dob Date of birth.
         * @property gender Patient gender.
         * @property bloodgroup Blood group type.
         * @property addressLane1 First line of address.
         * @property addressLane2 Second line of address.
         * @property city City of residence.
         * @property state State of residence.
         * @property country Country of residence.
         * @property pincode Postal code.
         * @property email Contact email address.
         * @property mobile Contact phone number.
         */
        data class PatientDetails(
            @SerializedName("aadhaar_no")
            val aadhaarNo: String?,
            @SerializedName("addressLane1")
            val addressLane1: String?,
            @SerializedName("addressLane2")
            val addressLane2: String?,
            @SerializedName("allergies")
            val allergies: String?,
            @SerializedName("availability_status")
            val availabilityStatus: String?,
            @SerializedName("bloodgroup")
            val bloodgroup: String?,
            @SerializedName("city")
            val city: String?,
            @SerializedName("country")
            val country: String?,
            @SerializedName("createdAt")
            val createdAt: String?,
            @SerializedName("deletedAt")
            val deletedAt: Any?,
            @SerializedName("device_token")
            val deviceToken: Any?,
            @SerializedName("device_type")
            val deviceType: Any?,
            @SerializedName("dob")
            val dob: String?,
            @SerializedName("email")
            val email: String?,
            @SerializedName("firstname")
            val firstname: String?,
            @SerializedName("fullname")
            val fullname: String?,
            @SerializedName("gender")
            val gender: String?,
            @SerializedName("generalmedicine")
            val generalmedicine: String?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("is_signature")
            val isSignature: Boolean?,
            @SerializedName("lastname")
            val lastname: String?,
            @SerializedName("maritalstatus")
            val maritalstatus: String?,
            @SerializedName("mobile")
            val mobile: String?,
            @SerializedName("password")
            val password: String?,
            @SerializedName("pincode")
            val pincode: String?,
            @SerializedName("profile_image")
            val profileImage: Any?,
            @SerializedName("reg_id")
            val regId: String?,
            @SerializedName("state")
            val state: String?,
            @SerializedName("status")
            val status: String?,
            @SerializedName("title")
            val title: String?,
            @SerializedName("type")
            val type: String?,
            @SerializedName("updatedAt")
            val updatedAt: String?,
            @SerializedName("username")
            val username: String?,
            @SerializedName("__v")
            val v: Int?
        )

        data class UploadDocument(
            @SerializedName("created_at")
            val createdAt: String?,
            @SerializedName("deleted_at")
            val deletedAt: Any?,
            @SerializedName("description")
            val description: String?,
            @SerializedName("document")
            val document: String?,
            @SerializedName("_id")
            val id: String?,
            @SerializedName("title")
            val title: String?
        )
    }
}