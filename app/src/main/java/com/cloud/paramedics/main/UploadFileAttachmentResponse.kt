package com.cloud.paramedics.main


import com.google.gson.annotations.SerializedName

data class UploadFileAttachmentResponse(
    @SerializedName("data")
    val `data`: Data = Data(),
    @SerializedName("message")
    val message: String = ""
) {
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