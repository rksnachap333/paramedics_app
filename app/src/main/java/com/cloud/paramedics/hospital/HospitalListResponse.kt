package com.cloud.connect.hospital


import com.google.gson.annotations.SerializedName

data class HospitalListResponse(
    @SerializedName("data")
    val `data`: List<Data> = listOf()
) {
    data class Data(
        @SerializedName("domain_name")
        val domainName: String = "",
        @SerializedName("hospital_name")
        val hospitalName: String = "",
        @SerializedName("id")
        val id: String = "",
        @SerializedName("organization_name")
        val organizationName: String = "",
        @SerializedName("tenant_id")
        val tenantId: Int = 0
    )
}