package com.techducat.distco.field.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject

data class User(
    val id: Long,
    val name: String,
    val role: String,            // AGENT | ADMIN
    val captureType: String?,    // STREET | ADDRESS | POLYGON | CUSTOMER | null (= all)
    val districtId: String?,
    val districtName: String?,
) {
    val isAdmin get() = role == "ADMIN"
}

/** Persisted app settings + sign-in state. Compose-observable. */
object Session {
    private lateinit var sp: SharedPreferences

    var baseUrl by mutableStateOf("")
        private set
    var token by mutableStateOf<String?>(null)
        private set
    var user by mutableStateOf<User?>(null)
        private set
    /** District the admin is currently working in ("SS DDDD"). */
    var adminDistrictId by mutableStateOf<String?>(null)
        private set

    fun init(ctx: Context) {
        sp = ctx.applicationContext.getSharedPreferences("distco", Context.MODE_PRIVATE)
        baseUrl = sp.getString("baseUrl", "") ?: ""
        token = sp.getString("token", null)
        adminDistrictId = sp.getString("adminDistrict", null)
        user = sp.getString("user", null)?.let { runCatching { parseUser(JSONObject(it)) }.getOrNull() }
        if (user == null) token = null
    }

    /** Accepts "192.168.1.10:8080/distcow", "http://host/distcow/" or ".../api/v1". Returns the normalised base URL. */
    fun normalize(raw: String): String {
        var u = raw.trim()
        if (u.isEmpty()) return ""
        if (!u.startsWith("http://", true) && !u.startsWith("https://", true)) u = "http://$u"
        u = u.trimEnd('/')
        if (u.endsWith("/api/v1")) u = u.removeSuffix("/api/v1")
        return u
    }

    fun saveBaseUrl(raw: String) {
        val n = normalize(raw)
        if (n != baseUrl) signOut()      // a different server means a different account/session
        baseUrl = n
        sp.edit().putString("baseUrl", n).apply()
    }

    fun signIn(tok: String, userJson: JSONObject) {
        token = tok
        user = parseUser(userJson)
        sp.edit().putString("token", tok).putString("user", userJson.toString()).apply()
    }

    fun signOut() {
        token = null
        user = null
        sp.edit().remove("token").remove("user").apply()
    }

    fun setAdminDistrict(id: String?) {
        adminDistrictId = id
        sp.edit().putString("adminDistrict", id).apply()
    }

    private fun parseUser(o: JSONObject) = User(
        id = o.getLong("id"),
        name = o.optString("name"),
        role = o.optString("role", "AGENT"),
        captureType = o.optString("captureType").takeIf { it.isNotEmpty() && it != "null" },
        districtId = o.optString("districtId").takeIf { it.isNotEmpty() && it != "null" },
        districtName = o.optString("districtName").takeIf { it.isNotEmpty() && it != "null" },
    )
}
