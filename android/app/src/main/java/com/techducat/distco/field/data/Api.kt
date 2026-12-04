package com.techducat.distco.field.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class ApiException(val code: Int, message: String) : Exception(message)

/** Thin HTTP/JSON client. The server address always comes from [Session.baseUrl] (Settings screen). */
object Api {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    private val JSON = "application/json; charset=utf-8".toMediaType()
    private val JPEG = "image/jpeg".toMediaType()

    private fun url(path: String, base: String = Session.baseUrl): String {
        if (base.isBlank()) throw ApiException(0, "Server address is not set. Open Settings and enter it.")
        return "$base/api/v1$path"
    }

    private fun builder(path: String, base: String = Session.baseUrl, auth: Boolean = true): Request.Builder {
        val b = Request.Builder().url(url(path, base))
        val t = Session.token
        if (auth && t != null) b.header("Authorization", "Bearer $t")
        return b
    }

    private suspend fun execBytes(rb: Request.Builder): ByteArray = withContext(Dispatchers.IO) {
        try {
            client.newCall(rb.build()).execute().use { r ->
                val bytes = r.body?.bytes() ?: ByteArray(0)
                if (!r.isSuccessful) {
                    if (r.code == 401) Session.signOut()
                    throw ApiException(r.code, errorText(String(bytes), r.code))
                }
                bytes
            }
        } catch (e: ApiException) {
            throw e
        } catch (e: IllegalArgumentException) {
            throw ApiException(0, "The server address is not valid. Check Settings.")
        } catch (e: IOException) {
            throw ApiException(0, "Cannot reach the server (${e.message ?: "network error"}). Check your connection and the server address in Settings.")
        }
    }

    private fun errorText(body: String, code: Int): String {
        runCatching { JSONObject(body).optString("error") }.getOrNull()?.takeIf { it.isNotBlank() }?.let { return it }
        return when (code) {
            401 -> "Session expired. Please sign in again."
            403 -> "You do not have access to this."
            404 -> "Not found on the server (check the server address)."
            else -> "Server error ($code)."
        }
    }

    private suspend fun exec(rb: Request.Builder) = String(execBytes(rb))

    suspend fun getObject(path: String) = JSONObject(exec(builder(path).get()))
    suspend fun getArray(path: String) = JSONArray(exec(builder(path).get()))
    suspend fun getBytes(path: String) = execBytes(builder(path).get())

    suspend fun postJson(path: String, body: JSONObject = JSONObject()) =
        JSONObject(exec(builder(path).post(body.toString().toRequestBody(JSON))))

    suspend fun postForm(path: String, fields: Map<String, String?>): JSONObject {
        val fb = okhttp3.FormBody.Builder()
        fields.forEach { (k, v) -> if (v != null) fb.add(k, v) }
        return JSONObject(exec(builder(path).post(fb.build())))
    }

    /** Multipart upload. [multi] allows repeated field names (e.g. bill options). Photos go in the "photos" part. */
    suspend fun postMultipart(
        path: String,
        fields: Map<String, String?>,
        multi: Map<String, List<String>> = emptyMap(),
        photos: List<File> = emptyList(),
        fileField: String = "photos",
    ): JSONObject {
        val mb = MultipartBody.Builder().setType(MultipartBody.FORM)
        fields.forEach { (k, v) -> if (v != null) mb.addFormDataPart(k, v) }
        multi.forEach { (k, vs) -> vs.forEach { mb.addFormDataPart(k, it) } }
        photos.forEach { mb.addFormDataPart(fileField, it.name, it.asRequestBody(JPEG)) }
        val body: RequestBody = mb.build()
        return JSONObject(exec(builder(path).post(body)))
    }

    // ---- unauthenticated, address passed explicitly (Settings "Test connection" and login)

    /** Returns round-trip time in ms to /v1/ping on [base]. */
    suspend fun ping(base: String): Long {
        val t0 = System.nanoTime()
        val o = JSONObject(exec(builder("/ping", base, auth = false).get()))
        if (!o.optBoolean("ok")) throw ApiException(0, "Unexpected response from server.")
        return (System.nanoTime() - t0) / 1_000_000
    }

    suspend fun login(username: String, password: String) {
        val o = JSONObject(exec(builder("/auth/login", auth = false)
            .post(JSONObject().put("username", username).put("password", password).toString().toRequestBody(JSON))))
        Session.signIn(o.getString("token"), o.getJSONObject("user"))
    }

    suspend fun logout() {
        runCatching { postJson("/auth/logout") }
        Session.signOut()
    }
}

// ---- small JSON helpers
inline fun <T> JSONArray.mapObjects(f: (JSONObject) -> T): List<T> = (0 until length()).map { f(getJSONObject(it)) }
fun JSONObject.str(k: String): String? = if (isNull(k)) null else optString(k).takeIf { it.isNotEmpty() }
fun JSONObject.long(k: String): Long? = if (isNull(k)) null else optLong(k)
fun JSONObject.dbl(k: String): Double? = if (isNull(k)) null else optDouble(k)
