package com.locallocket.customer.util
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException


//sealed class Resource<T>(val data: T? = null, val message: String? = null) {
//    class Success<T>(data: T) : Resource<T>(data)
//    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
//    class Loading<T>(data: T? = null) : Resource<T>(data)
//}

sealed class Resource<T>(
    val data: T? = null,
    val message: String? = null
) {
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(message: String, data: T? = null) : Resource<T>(data, message)
    class Loading<T>(data: T? = null) : Resource<T>(data)
}


data class ApiErrorResponse(
    val message: String?,
    val error: String?,
    val status: Int?
)

// Add this new utility for parsing backend errors
object ErrorParser {

    private val gson = Gson()



    fun parseError(errorBody: String?): String {
        if (errorBody.isNullOrBlank()) {
            return "Unknown error occurred"
        }

        return try {
            val errorResponse = gson.fromJson(errorBody, ApiErrorResponse::class.java)
            errorResponse.message ?: errorResponse.error ?: "Server error"
        } catch (e: JsonSyntaxException) {
            // If JSON parsing fails, return the raw error body (truncated)
            if (errorBody.length > 200) {
                "${errorBody.take(200)}..."
            } else {
                errorBody
            }
        } catch (e: Exception) {
            "Failed to parse error response"
        }
    }


//    fun parseError(errorBody: String?): String {
//        return try {
//            if (errorBody.isNullOrBlank()) return "Unknown error occurred"
//
//            // Try to parse JSON error response from backend
//            val jsonObject = JsonParser().parse(errorBody).asJsonObject
//
//
//            when {
//                jsonObject.has("message") -> jsonObject.get("message").asString
//                jsonObject.has("error") -> jsonObject.get("error").asString
//                jsonObject.has("details") -> jsonObject.get("details").asString
//                else -> "Server error occurred"
//            }
//        } catch (e: Exception) {
//            // If not JSON, return the raw error or a default message
//            errorBody?.takeIf { it.isNotBlank() } ?: "Network error occurred"
//        }
//    }
}
