package com.cloud.paramedics.webservice

import com.cloud.connect.forgotpassword.ForgotPasswordResponse
import com.cloud.connect.hospital.HospitalListResponse
import com.cloud.paramedics.BaseResponse
import com.cloud.paramedics.devices.UpdateVitalResponse
import com.cloud.paramedics.login.LoginOtpGenerateResponse
import com.cloud.paramedics.login.LoginResponse
import com.cloud.paramedics.main.AppointmentListResponse
import com.cloud.paramedics.main.UploadFileAttachmentResponse
import com.cloud.paramedics.prescription.ViewPrescriptionResponse
import com.cloud.paramedics.utils.Constants
import com.cloud.paramedics.video.VideoCallResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Field
import retrofit2.http.FieldMap
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interface defining all web service API endpoints for the Paramedics app.
 *
 * Each method corresponds to a REST endpoint and returns a Retrofit [Call] with the appropriate response type.
 */
interface ApiInterface {

    /**
     * Retrieves the list of hospitals (tenants).
     *
     * GET /api/tenant/tenant-list
     * @return [Call]<[HospitalListResponse]> containing the list of hospitals.
     */
    @GET("api/tenant/tenant-list")
    fun callHospitalListApi(): Call<HospitalListResponse>

    /**
     * Performs user login with provided credentials.
     *
     * POST /api/auth/login
     * @param haspMap Map of form fields for login (e.g., email, password).
     * @return [Call]<[LoginResponse]> with authentication tokens and user details.
     */
    @FormUrlEncoded
    @POST("api/auth/login")
    fun callLoginApi(
        @FieldMap haspMap: HashMap<String, String>
    ): Call<LoginResponse>

    /**
     * Requests an OTP for login.
     *
     * POST /api/auth/loginOtpGenerate
     * @param haspMap Map of form fields required for OTP generation.
     * @return [Call]<[LoginOtpGenerateResponse]> containing the OTP dispatch details.
     */
    @FormUrlEncoded
    @POST("api/auth/loginOtpGenerate")
    fun callLoginOTPApi(
        @FieldMap haspMap: HashMap<String, String>
    ): Call<LoginOtpGenerateResponse>

    /**
     * Submits the user-entered OTP for login verification.
     *
     * POST /api/auth/logincheckOtp
     * @param haspMap Map of form fields including OTP and user identifier.
     * @return [Call]<[LoginResponse]> with login status and tokens.
     */
    @FormUrlEncoded
    @POST("api/auth/logincheckOtp")
    fun callOTPSubmitApi(
        @FieldMap haspMap: HashMap<String, String>
    ): Call<LoginResponse>

    /**
     * Requests OTP for password recovery.
     *
     * POST /api/auth/forgetPasswordOtpGenerate
     * @param haspMap Map of form fields required to generate recovery OTP.
     * @return [Call]<[LoginOtpGenerateResponse]> containing the OTP dispatch details.
     */
    @FormUrlEncoded
    @POST("api/auth/forgetPasswordOtpGenerate")
    fun callForgotPasswordOTPApi(
        @FieldMap haspMap: HashMap<String, String>
    ): Call<LoginOtpGenerateResponse>

    /**
     * Verifies the recovery OTP submitted by the user.
     *
     * POST /api/auth/forgetPasswordCheckOtp
     * @param haspMap Map of form fields including OTP and user identifier.
     * @return [Call]<[ForgotPasswordResponse]> with verification status.
     */
    @FormUrlEncoded
    @POST("api/auth/forgetPasswordCheckOtp")
    fun callForgotPasswordOTPSubmitApi(
        @FieldMap haspMap: HashMap<String, String>
    ): Call<ForgotPasswordResponse>

    /**
     * Updates the user password after OTP verification.
     *
     * POST /api/auth/updatePassword
     * @param haspMap Map of form fields including new password and user identifier.
     * @return [Call]<[LoginOtpGenerateResponse]> indicating update result.
     */
    @FormUrlEncoded
    @POST("api/auth/updatePassword")
    fun callUpdatePasswordApi(
        @FieldMap haspMap: HashMap<String, String>
    ): Call<LoginOtpGenerateResponse>

    /**
     * Retrieves the appointment list for a specific user.
     *
     * GET /api/appointment/appointment-list/{id}
     * @param id User or appointment ID.
     * @param type View type filter.
     * @param page Pagination page number.
     * @param limit Number of items per page.
     * @return [Call]<[AppointmentListResponse]> with paginated appointments.
     */
    @GET("/api/appointment/appointment-list/{id}")
    fun callAppointmentListApi(
        @Path("id") id: String,
        @Query("view") type: String,
        @Query("page") page: String,
        @Query("limit") limit: String,
    ): Call<AppointmentListResponse>

    @Multipart
    @PUT("api/appointment/upload-appointment-document/{patientid}")
    fun callAttachmentUploadApi(
        @Path("patientid") patientId: String,
        @Part("title") title: RequestBody?,
        @Part("description") description: RequestBody?,
        @Part("id") id: RequestBody?,
        @Part file: MultipartBody.Part,
    ): Call<UploadFileAttachmentResponse>

    @FormUrlEncoded
    @PUT("api/appointment/video-call/{id}")
    fun callVideoCallApi(
        @Path("id") id: String,
        @Field("paramedic_id") paramedicId: String
    ): Call<VideoCallResponse>

    @FormUrlEncoded
    @PUT("api/appointment/video-call-statusupdate/{id}")
    fun endVideoCallApi(
        @Path("id") id: String,
        @Field("status") status: String,
        @Field("doctor_id") doctorId: String,
        @Field("paramedic_id") paramedicId: String
    ): Call<BaseResponse>

    @FormUrlEncoded
    @PUT("api/appointment/video-call-end/{id}")
    fun completeVideoCallApi(
        @Path("id") id: String,
        @FieldMap haspMap: HashMap<String, String>
    ): Call<BaseResponse>

    @PUT("api/appointment/prescription-preview/list/{id}")
    fun callPrescriptionPreviewApi(
        @Path("id") id: String
    ): Call<ViewPrescriptionResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateWeightApi(
        @Path("id") id: String,
        @Part(Constants.WEIGHT) title: RequestBody?,
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateTemperatureApi(
        @Path("id") id: String,
        @Part(Constants.TEMPERATURE) title: RequestBody?,
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateHeightApi(
        @Path("id") id: String,
        @Part(Constants.HEIGHT) title: RequestBody?,
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateBloodPressureApi(
        @Path("id") id: String,
        @Part(Constants.BLOOD_PRESSURE) bp: RequestBody?,
        @Part(Constants.BLOOD_PRESSURE_SYSTOLIC) systolic: RequestBody?,
        @Part(Constants.BLOOD_PRESSURE_DIASTOLIC) diastolic: RequestBody?,
        @Part(Constants.BLOOD_PRESSURE_DATA_POINTS) data_points: RequestBody?,
        @Part(Constants.BLOOD_PRESSURE_MEASURING_TIME) measuring_time: RequestBody?,
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateBloodOxygenApi(
        @Path("id") id: String,
        @Part(Constants.BLOOD_OXYGEN) oxygen: RequestBody?,
        @Part(Constants.BLOOD_OXYGEN_HEART_RATE) hr: RequestBody?,
        @Part(Constants.BLOOD_OXYGEN_BLOOD_OXYGEN) oxy: RequestBody?,
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateBloodGlucoseApi(
        @Path("id") id: String,
        @Part(Constants.BLOOD_GLUCOSE) bg: RequestBody?,
        @Part(Constants.BLOOD_GLUCOSE_SUGAR_VALUE) sugarValue: RequestBody?,
        @Part(Constants.BLOOD_GLUCOSE_GLUCOSE_SUM) glucoseSum: RequestBody?,
        @Part(Constants.BLOOD_GLUCOSE_BG_COUNT) bgCount: RequestBody?,
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateSpirometerApi(
        @Path("id") id: String,
        @Part(Constants.SPIROMETER) title: RequestBody?,
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateStethoscopeApi(
        @Path("id") id: String,
        @Part(Constants.STETHOSCOPE_TYPE) type: RequestBody?,
        @Part(Constants.STETHOSCOPE_VALUE) value: RequestBody?,
        @Part(Constants.STETHOSCOPE_TYPE_1) type_1: RequestBody?,
        @Part(Constants.STETHOSCOPE_VALUE_1) value_1: RequestBody?,
        @Part file: MultipartBody.Part
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateEcgApi(
        @Path("id") id: String,
//        @Part(Constants.ECG) title: RequestBody?,
        @Part(Constants.ECG_AVERAGE_HEART_RATE) avgHr: RequestBody?,
        @Part(Constants.ECG_AVERAGE_RR_MAX) rrMax: RequestBody?,
        @Part(Constants.ECG_AVERAGE_RR_MIN) rrMin: RequestBody?,
        @Part(Constants.ECG_AVERAGE_BR) br: RequestBody?,
        @Part(Constants.ECG_AVERAGE_HRV) hrv: RequestBody?,
        @Part file: MultipartBody.Part
    ): Call<UpdateVitalResponse>

    @Multipart
    @PUT("api/appointment/update-vital/{id}")
    fun callUpdateDermaScopeApi(
        @Path("id") id: String,
//
        @Part file: MultipartBody.Part
    ): Call<UpdateVitalResponse>

}