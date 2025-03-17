package com.cloud.paramedics.prescription

data class ViewPrescriptionResponse(
    val data: Data,
    val upload_prescription: String
) {
    data class Data(
        val address: List<String>,
        val date: String,
        val doctor: Doctor,
        val gender_advice: List<String>,
        val prescription: Prescription
    ) {

        data class Doctor(
            val degree: String,
            val name: String
        )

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