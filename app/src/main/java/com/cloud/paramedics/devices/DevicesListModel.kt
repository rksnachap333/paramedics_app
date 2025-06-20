package com.cloud.paramedics.devices


import com.google.gson.annotations.SerializedName

/**
 * Data class representing a device entry in the devices list.
 *
 * @property id Unique identifier of the device.
 * @property image Drawable resource ID for the device's icon.
 * @property name Display name of the device.
 */
data class DevicesListModel(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("image")
    val image: Int = 0,
    @SerializedName("name")
    val name: String = ""
)