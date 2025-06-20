package com.cloud.paramedics.main


import com.google.gson.annotations.SerializedName

/**
 * Response model for file attachments uploaded to an appointment.
 *
 * @property data Contains metadata about the upload and list of uploaded documents.
 * @property message Server message indicating the result of the upload operation.
 */
data class UploadFileAttachmentResponse(
    @SerializedName("data")
    val `data`: Data = Data(),
    @SerializedName("message")
    val message: String = ""
) {
    /**
     * Details of the uploaded documents and appointment status.
     *
     * @property appointmentStatus Current status of the appointment after upload.
     * @property appointmentType Type/category of the appointment.
     * @property createdAt Timestamp when the upload record was created.
     * @property deletedAt Timestamp when the record was deleted, if applicable.
     * @property deletedBy Identifier of user who deleted the record, if any.
     * @property document URL or identifier of the uploaded document.
     * @property id Unique identifier of the upload record.
     * @property isRevisiting Flag indicating if patient is revisiting.
     * @property revisitingFollowup Flag indicating if this is a follow-up visit.
     * @property type Content type of the upload.
     * @property updatedAt Timestamp when the record was last updated.
     * @property updatedBy Identifier of user who last updated the record.
     * @property uploadDocument List of individual uploaded document entries.
     * @property v Version number of the record.
     */
    data class Data(
        @SerializedName("appointment_status")
        val appointmentStatus: String = "",
        @SerializedName("appointment_type")
        val appointmentType: String = "",
        @SerializedName("created_at")
        val createdAt: String = "",
        @SerializedName("deleted_at")
        val deletedAt: Any = Any(),
        @SerializedName("deleted_by")
        val deletedBy: Any = Any(),
        @SerializedName("document")
        val document: String = "",
        @SerializedName("_id")
        val id: String = "",
        @SerializedName("is_revisiting")
        val isRevisiting: Boolean = false,
        @SerializedName("revisiting_followup")
        val revisitingFollowup: Boolean = false,
        @SerializedName("type")
        val type: String = "",
        @SerializedName("updated_at")
        val updatedAt: String = "",
        @SerializedName("updated_by")
        val updatedBy: Any = Any(),
        @SerializedName("upload_document")
        val uploadDocument: List<UploadDocument> = listOf(),
        @SerializedName("__v")
        val v: Int = 0
    ) {
        /**
         * Represents a single document that was uploaded for an appointment.
         *
         * @property createdAt Timestamp when the document was created.
         * @property deletedAt Timestamp when the document was deleted, if any.
         * @property document URL or path to the uploaded document.
         * @property id Unique identifier for this uploaded document record.
         * @property title User-specified title for the document.
         */
        data class UploadDocument(
            @SerializedName("created_at")
            val createdAt: String = "",
            @SerializedName("deleted_at")
            val deletedAt: Any = Any(),
            @SerializedName("document")
            val document: String = "",
            @SerializedName("_id")
            val id: String = "",
            @SerializedName("title")
            val title: String = ""
        )
    }
}