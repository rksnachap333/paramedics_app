package com.cloud.paramedics

/**
 * Generic API response base class containing server message.
 *
 * @property messages Text message or error information returned by the API.
 */
data class BaseResponse(
    val messages: String
)