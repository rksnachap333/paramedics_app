package com.cloud.paramedics.iotdevices.weightscale

/**
 * Model representing a Bluetooth device with its display name, MAC address, and type.
 *
 * @property name Human-readable name of the Bluetooth device.
 * @property address MAC address or unique identifier for the device.
 * @property type Category or classification of the Bluetooth device.
 */
data class BluetoothDeviceModel(val name: String, val address: String, val type: String)