package com.cloud.connect.forgotpassword


import com.google.gson.annotations.SerializedName

/**
 * Request model for resetting a user's password.
 *
 * @property id The unique identifier of the user whose password is being reset.
 * @property password The new password to set for the user.
 * @property confirmPassword Confirmation of the new password.
 */
data class ForgotPasswordRequest(
    @SerializedName("confirmPassword")
    val confirmPassword: String = "",
    @SerializedName("id")
    val id: String = "",
    @SerializedName("password")
    val password: String = ""
)