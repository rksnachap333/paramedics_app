package com.cloud.paramedics.main


import com.google.gson.annotations.SerializedName

/**
 * Response wrapper for fetching patient appointments from the API.
 *
 * @property data Contains the appointments data payload including patient list and metadata.
 * @property success Flag indicating whether the API call completed successfully.
 */
data class AppointmentListResponse(
    @SerializedName("data")
    val `data`: Data = Data(),
    @SerializedName("success")
    val success: Boolean = false
) {
    /**
     * Payload containing a list of patient appointments and total record count.
     *
     * @property patientsList List of patient appointment details.
     * @property totalRecords Total number of appointment records available.
     */
    data class Data(
        @SerializedName("patientsList")
        val patientsList: ArrayList<Patients> = ArrayList(),
        @SerializedName("totalRecords")
        val totalRecords: Int = 0
    ) {
        /**
         * Represents detailed information for a patient's appointment.
         *
         * @property appointmentId Unique identifier for the appointment.
         * @property appointmentDate Scheduled date of the appointment.
         * @property appointmentStart Scheduled start time.
         * @property appointmentEnd Scheduled end time.
         * @property appointmentStatus Current status (e.g., scheduled, completed).
         * @property appointmentType Type/category of the appointment.
         * @property fullname Full name of the patient.
         * @property regId Registration ID assigned to the patient.
         * @property patientId Unique patient identifier in the system.
         * @property doctorDetails Details about the assigned doctor.
         * @property kioskDetails Information about the kiosk where patient registered.
         * @property mobile Contact phone number of the patient.
         * @property firstname First name of the patient.
         * @property lastname Last name of the patient.
         * @property token Queue token number for the appointment.
         */
        data class Patients(
            @SerializedName("aadhaar_no")
            val aadhaarNo: String = "",
            @SerializedName("appointment_date")
            val appointmentDate: String = "",
            @SerializedName("appointment_end")
            val appointmentEnd: String = "",
            @SerializedName("appointment_id")
            val appointmentId: String = "",
            @SerializedName("appointment_start")
            val appointmentStart: String = "",
            @SerializedName("appointment_status")
            val appointmentStatus: String = "",
            @SerializedName("appointment_type")
            val appointmentType: String = "",
            @SerializedName("cheif_complaint")
            val cheifComplaint: String = "",
            @SerializedName("created_by")
            val createdBy: String = "",
            @SerializedName("deleted_at")
            val deletedAt: Any = Any(),
            @SerializedName("deleted_by")
            val deletedBy: Any = Any(),
            @SerializedName("doctorDetails")
            val doctorDetails: DoctorDetails = DoctorDetails(),
            @SerializedName("email")
            val email: String = "",
            @SerializedName("firstname")
            val firstname: String = "",
            @SerializedName("front_desk_attender")
            val frontDeskAttender: String = "",
            @SerializedName("fullname")
            val fullname: String = "",
            @SerializedName("is_revisiting")
            val isRevisiting: Boolean = false,
            @SerializedName("kioskDetails")
            val kioskDetails: KioskDetails = KioskDetails(),
            @SerializedName("lastname")
            val lastname: String = "",
            @SerializedName("mobile")
            val mobile: String = "",
            @SerializedName("paramedic_attender")
            val paramedicAttender: String = "",
            @SerializedName("patient_id")
            val patientId: String = "",
            @SerializedName("reg_id")
            val regId: String = "",
            @SerializedName("time_slot")
            val timeSlot: String = "",
            @SerializedName("token")
            val token: Int = 0,
            @SerializedName("type")
            val type: String = "",
            @SerializedName("updated_by")
            val updatedBy: Any = Any()
        ) {
            data class DoctorDetails(
                @SerializedName("email")
                val email: String = "",
                @SerializedName("fullname")
                val fullname: String = "",
                @SerializedName("_id")
                val id: String = "",
                @SerializedName("mobile")
                val mobile: String = ""
            )

            data class KioskDetails(
                @SerializedName("_id")
                val id: String = "",
                @SerializedName("name")
                val name: String = ""
            )
        }
    }
}