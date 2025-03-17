package com.cloud.paramedics.devices


import com.google.gson.annotations.SerializedName

data class DevicesListModel(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("image")
    val image: Int = 0,
    @SerializedName("name")
    val name: String = ""
)