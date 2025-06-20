package com.cloud.connect.hospital


import com.google.gson.annotations.SerializedName

/**
 * Wrapper for server response returning a list of available hospitals.
 *
 * @property data List of hospital metadata entries.
 */
data class HospitalListResponse(
    @SerializedName("data")
    val `data`: List<Data> = listOf()
) {
    /**
     * Represents a single hospital entry in the list.
     *
     * @property domainName Unique domain name identifier for the hospital.
     * @property hospitalName Display name of the hospital.
     * @property id Unique identifier of the hospital record.
     * @property organizationName Official organization name.
     * @property tenantId Numeric tenant identifier for multi-tenant context.
     */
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