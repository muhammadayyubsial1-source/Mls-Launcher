package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreError"

    fun handle(
        exception: Throwable,
        operationType: OperationType,
        path: String
    ): Throwable {
        if (exception is CancellationException) throw exception
        val currentUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        val payload = JSONObject().apply {
            put("error", exception.localizedMessage ?: exception.javaClass.simpleName)
            put("operationType", operationType.name)
            put("path", path)
            put(
                "authInfo",
                JSONObject().apply {
                    put("userId", currentUser?.uid ?: JSONObject.NULL)
                    put("hasEmail", !currentUser?.email.isNullOrBlank())
                    put(
                        "providerCount",
                        currentUser?.providerData?.size ?: 0
                    )
                }
            )
        }
        Log.e(TAG, payload.toString(), exception)
        return exception
    }
}
