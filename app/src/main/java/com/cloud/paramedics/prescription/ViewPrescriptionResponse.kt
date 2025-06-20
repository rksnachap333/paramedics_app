package com.cloud.paramedics.prescription

/**
 * Response model representing prescription details for an appointment.
 *
 * @property data Structured prescription metadata including doctor information.
 * @property upload_prescription URL to the PDF of the uploaded prescription.
 */
data class ViewPrescriptionResponse(
    val data: Data,
    val upload_prescription: String
) {
    /**
     * Contains metadata for a prescription record.
     *
     * @property address List of address lines for the prescribing facility.
     * @property date Date when the prescription was issued.
     * @property doctor Details of the prescribing doctor.
     * @property gender_advice Gender-specific guidance or advice.
     * @property prescription Core prescription information object.
     */
    data class Data(
        val address: List<String>,
        val date: String,
        val doctor: Doctor,
        val gender_advice: List<String>,
        val prescription: Prescription
    ) {

        /**
         * Information about the prescribing doctor.
         *
         * @property degree Professional degree or specialization.
         * @property name Full name of the doctor.
         */
        data class Doctor(
            val degree: String,
            val name: String
        )

        /**
         * Detailed prescription record.
         *
         * @property _id Unique identifier for this prescription.
         * @property created_at Timestamp when the record was created.
         * @property deleted_at Deletion timestamp if applicable.
         * @property follow_up_date Recommended follow-up appointment date.
         * @property self_care Self-care instructions provided.
         * @property upload_prescription Reference to any existing prescription upload.
         */
        data class Prescription(
            val _id: String,
            val created_at: String,
            val deleted_at: Any,
            val follow_up_date: String,
            val self_care: String,
            val upload_prescription: Any
        )

    }
}