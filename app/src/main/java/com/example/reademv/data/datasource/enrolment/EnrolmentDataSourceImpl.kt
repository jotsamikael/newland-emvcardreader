package com.example.reademv.data.datasource.enrolment

import com.example.reademv.data.local.BribankDatabase
import com.example.reademv.data.local.remoteConfig.enrolment.EnrolmentEntity
import com.example.reademv.data.remote.DynamicRetrofit
import com.example.reademv.data.remote.EnrolmentApi
import com.example.reademv.data.remote.response.EnrolmentResponse
import com.example.reademv.deviceService.DeviceIdProvider
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File
import javax.inject.Inject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EnrolmentDataSourceImpl @Inject constructor(
    private val dynRetrofit: DynamicRetrofit,
    private val bribankDatabase: BribankDatabase,
    private val deviceIdProvider: DeviceIdProvider // Add this
): EnrolmentDataSource {
    override suspend fun insertEnrolment(enrolment: EnrolmentEntity) {
        bribankDatabase.enrolmentDao().upsertEnrolement(enrolment)
    }

    override suspend fun getPendingEnrolments(): List<EnrolmentEntity> {
        return bribankDatabase.enrolmentDao().getPendingEnrolments()
    }

    override suspend fun deleteEnrolment(enrolment: EnrolmentEntity) {
        bribankDatabase.enrolmentDao().delete(enrolment)
    }

    override suspend fun batchSyncPendingEnrolments(
        pendingEnrolments: List<EnrolmentEntity>
    ): Response<EnrolmentResponse> {
        return try {
            val api = dynRetrofit.create<EnrolmentApi>()

            // Create multipart request
            val multipartBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)

            // Add JSON data - FIX: Pass the JSON string directly, not as RequestBody
            val enrolmentsJson = createEnrolmentsDataJson(pendingEnrolments)
            multipartBuilder.addFormDataPart(
                "enrolmentsData",
                enrolmentsJson  // Pass the string directly, not enrolmentsJson.toRequestBody(...)
            )

            // Add files with proper index-based naming and correct MIME types
            pendingEnrolments.forEachIndexed { index, enrolment ->
                // Selfie
                if (enrolment.selfiePath.isNotBlank() && File(enrolment.selfiePath).exists()) {
                    val file = File(enrolment.selfiePath)
                    val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull()) // Specific MIME type
                    multipartBuilder.addFormDataPart(
                        "selfieFiles",
                        "selfie_$index.${file.extension}",
                        requestBody
                    )
                }

                // ID Front
                if (enrolment.idFrontPath.isNotBlank() && File(enrolment.idFrontPath).exists()) {
                    val file = File(enrolment.idFrontPath)
                    val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull()) // Specific MIME type
                    multipartBuilder.addFormDataPart(
                        "idFrontFiles",
                        "idFront_$index.${file.extension}",
                        requestBody
                    )
                }

                // ID Back
                if (enrolment.idBackPath.isNotBlank() && File(enrolment.idBackPath).exists()) {
                    val file = File(enrolment.idBackPath)
                    val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull()) // Specific MIME type
                    multipartBuilder.addFormDataPart(
                        "idBackFiles",
                        "idBack_$index.${file.extension}",
                        requestBody
                    )
                }

                // Signed Contract - Check if it's actually a PDF or image
                if (enrolment.signedContractPath.isNotBlank() && File(enrolment.signedContractPath).exists()) {
                    val file = File(enrolment.signedContractPath)
                    val mimeType = if (file.extension.lowercase() == "pdf") {
                        "application/pdf"
                    } else {
                        "image/jpeg" // Default to image if not PDF
                    }
                    val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
                    multipartBuilder.addFormDataPart(
                        "signedContractFiles",
                        "signedContract_$index.${file.extension}",
                        requestBody
                    )
                }
            }

            val requestBody = multipartBuilder.build()
            api.batchSyncEnrolments(requestBody)
        } catch (e: Exception) {
            Response.error(500, okhttp3.ResponseBody.create("text/plain".toMediaTypeOrNull(), e.message ?: "Unknown error"))
        }
    }

    /*override suspend fun updateEnrolmentStatus(id: Int, status: String, syncAt:Long) {
        bribankDatabase.enrolmentDao().markSynced(id, status, syncAt)
    }*/

    override fun getAllEnrolments(): Flow<List<EnrolmentEntity>> {
        return bribankDatabase.enrolmentDao().observeAll()
    }

    override suspend fun retrySingleEnrolment(enrolment: EnrolmentEntity): Response<EnrolmentResponse> {
        return try {
            val api = dynRetrofit.create<EnrolmentApi>()

            // Create multipart request for single enrolment
            val multipartBuilder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)

            // Add JSON data for single enrolment
            val enrolmentJson = createSingleEnrolmentDataJson(enrolment)
            multipartBuilder.addFormDataPart(
                "enrolmentsData",
                enrolmentJson
            )

            // Add files for single enrolment
            // Selfie
            if (enrolment.selfiePath.isNotBlank() && File(enrolment.selfiePath).exists()) {
                val file = File(enrolment.selfiePath)
                val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                multipartBuilder.addFormDataPart(
                    "selfieFiles",
                    "selfie_0.${file.extension}",
                    requestBody
                )
            }

            // ID Front
            if (enrolment.idFrontPath.isNotBlank() && File(enrolment.idFrontPath).exists()) {
                val file = File(enrolment.idFrontPath)
                val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                multipartBuilder.addFormDataPart(
                    "idFrontFiles",
                    "idFront_0.${file.extension}",
                    requestBody
                )
            }

            // ID Back
            if (enrolment.idBackPath.isNotBlank() && File(enrolment.idBackPath).exists()) {
                val file = File(enrolment.idBackPath)
                val requestBody = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                multipartBuilder.addFormDataPart(
                    "idBackFiles",
                    "idBack_0.${file.extension}",
                    requestBody
                )
            }

            // Signed Contract
            if (enrolment.signedContractPath.isNotBlank() && File(enrolment.signedContractPath).exists()) {
                val file = File(enrolment.signedContractPath)
                val mimeType = if (file.extension.lowercase() == "pdf") {
                    "application/pdf"
                } else {
                    "image/jpeg"
                }
                val requestBody = file.asRequestBody(mimeType.toMediaTypeOrNull())
                multipartBuilder.addFormDataPart(
                    "signedContractFiles",
                    "signedContract_0.${file.extension}",
                    requestBody
                )
            }

            val requestBody = multipartBuilder.build()
            api.batchSyncEnrolments(requestBody)
        } catch (e: Exception) {
            Response.error(500, okhttp3.ResponseBody.create("text/plain".toMediaTypeOrNull(), e.message ?: "Unknown error"))
        }
    }

    private fun createEnrolmentsDataJson(enrolments: List<EnrolmentEntity>): String {
        return buildString {
            append("[")
            enrolments.forEachIndexed { index, enrolment ->
                if (index > 0) append(",")
                append("""
                    {
                        "localId": ${enrolment.id},
                        "firstName": "${enrolment.firstName}",
                        "lastName": "${enrolment.lastName}",
                        "gender": "${enrolment.gender.uppercase()}",
                        "phone": "${enrolment.phone}",
                        "uniqueIdentifierNumber": "${enrolment.uniqueIdentifierNumber}",
                        "dateOfBirth": "${formatDateForServer(enrolment.dateOfBirth)}", 
                        "residentialAddress": "${enrolment.residentialAddress}",
                        "governmentIdType": "${enrolment.governmentIdType}",
                        "deviceId": "${getDeviceId()}", 
                        "hasSelfie": ${enrolment.selfiePath.isNotBlank() && File(enrolment.selfiePath).exists()},
                        "hasIdFront": ${enrolment.idFrontPath.isNotBlank() && File(enrolment.idFrontPath).exists()},
                        "hasIdBack": ${enrolment.idBackPath.isNotBlank() && File(enrolment.idBackPath).exists()},
                        "hasSignedContract": ${enrolment.signedContractPath.isNotBlank() && File(enrolment.signedContractPath).exists()}
                    }
                """.trimIndent())
            }
            append("]")
        }
    }

    private fun createSingleEnrolmentDataJson(enrolment: EnrolmentEntity): String {
        return """
            [{
                "localId": ${enrolment.id},
                "firstName": "${enrolment.firstName}",
                "lastName": "${enrolment.lastName}",
                "gender": "${enrolment.gender.uppercase()}",
                "phone": "${enrolment.phone}",
                "uniqueIdentifierNumber": "${enrolment.uniqueIdentifierNumber}",
                "dateOfBirth": "${formatDateForServer(enrolment.dateOfBirth)}", 
                "residentialAddress": "${enrolment.residentialAddress}",
                "governmentIdType": "${enrolment.governmentIdType}",
                "deviceId": "${getDeviceId()}", 
                "hasSelfie": ${enrolment.selfiePath.isNotBlank() && File(enrolment.selfiePath).exists()},
                "hasIdFront": ${enrolment.idFrontPath.isNotBlank() && File(enrolment.idFrontPath).exists()},
                "hasIdBack": ${enrolment.idBackPath.isNotBlank() && File(enrolment.idBackPath).exists()},
                "hasSignedContract": ${enrolment.signedContractPath.isNotBlank() && File(enrolment.signedContractPath).exists()}
            }]
        """.trimIndent()
    }

    // Add helper function to format date
    private fun formatDateForServer(timestamp: Long): String {
        val date = Date(timestamp)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(date)
    }

    // Add helper function to get device ID
    private fun getDeviceId(): String {
        return deviceIdProvider.getDeviceId()
    }


    /**
     * This function creates a MultipartBody.Part from a file.
     */
    private fun createImagePart(partName: String, imagePath: String): MultipartBody.Part {
        val file = File(imagePath)
        val requestBody = file.asRequestBody("image/*".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData(partName, file.name, requestBody)
    }

    override suspend fun getEnrolmentRetryCount(id: Int): Int {
        return bribankDatabase.enrolmentDao().getEnrolmentRetryCount(id)
    }

    override suspend fun updateEnrolmentStatus(
        id: Int, 
        status: String, 
        syncedAt: Long?,
        failureReason: String?, 
        canRetry: Boolean, 
        retryCount: Int
    ) {
        bribankDatabase.enrolmentDao().updateEnrolmentStatus(id, status, syncedAt, failureReason, canRetry, retryCount)
    }
}