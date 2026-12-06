package com.masia.academiekara

import org.json.JSONObject
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

object SupabaseAuth {

    private const val BASE_URL =
        "https://zbdksakubwbypjfktxhk.supabase.co"

    private const val API_KEY =
        "sb_publishable_QtuQ2H57Co20LZDlNOYp6g_aYem5GRn"

    data class Session(
        val accessToken: String,
        val role: String,
        val email: String,
        val fullName: String,
        val active: Boolean,
        val createdAt: String
    )

    fun login(email: String, password: String): Session {

        val authResponse = request(
            "/auth/v1/token?grant_type=password",
            "POST",
            JSONObject().apply {
                put("email", email)
                put("password", password)
            }
        )

        val auth = JSONObject(authResponse)

        val token = auth.optString("access_token")
        if (token.isBlank()) {
            throw Exception("Authentification impossible.")
        }

        val userId = auth.getJSONObject("user").getString("id")

        val profileResponse = request(
            "/rest/v1/profiles?id=eq.$userId&select=full_name,role,active,created_at",
            "GET",
            null,
            token
        )

        val profiles = JSONArray(profileResponse)

        if (profiles.length() == 0) {
            throw Exception("Profil administrateur introuvable.")
        }

        val profile = profiles.getJSONObject(0)
        val role = profile.optString("role")

        if (!profile.optBoolean("active", false)) {
            throw Exception("Ce compte administrateur est désactivé.")
        }

        if (role != "SUPER_ADMIN" && role != "ADMIN") {
            throw Exception("Accès refusé : compte non administrateur.")
        }

        return Session(
            accessToken = token,
            role = role,
            email = auth.optString("email", email),
            fullName = profile.optString("full_name"),
            active = profile.optBoolean("active", false),
            createdAt = profile.optString("created_at")
        )
    }

    fun verifyAdmin(accessToken: String): String {
        if (accessToken.isBlank()) {
            throw Exception("Session administrateur absente.")
        }

        val userResponse = request(
            "/auth/v1/user",
            "GET",
            null,
            accessToken
        )

        val userId = JSONObject(userResponse).getString("id")

        val profileResponse = request(
            "/rest/v1/profiles?id=eq.$userId&select=role,active",
            "GET",
            null,
            accessToken
        )

        val profiles = JSONArray(profileResponse)

        if (profiles.length() == 0) {
            throw Exception("Profil administrateur introuvable.")
        }

        val profile = profiles.getJSONObject(0)
        val role = profile.optString("role")

        if (!profile.optBoolean("active", false)) {
            throw Exception("Compte administrateur désactivé.")
        }

        if (role != "SUPER_ADMIN" && role != "ADMIN") {
            throw Exception("Accès refusé : compte non administrateur.")
        }

        return role
    }

    fun logout(accessToken: String) {
        request("/auth/v1/logout", "POST", null, accessToken)
    }

    private fun request(
        path: String,
        method: String,
        body: JSONObject?,
        accessToken: String? = null
    ): String {

        val connection = URL(BASE_URL + path)
            .openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Accept", "application/json")

            if (accessToken != null) {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $accessToken"
                )
            }

            if (body != null) {
                connection.doOutput = true
                connection.outputStream.use {
                    it.write(body.toString().toByteArray(Charsets.UTF_8))
                }
            }

            val code = connection.responseCode

            val response = if (code in 200..299) {
                connection.inputStream.bufferedReader().use {
                    it.readText()
                }
            } else {
                connection.errorStream?.bufferedReader()?.use {
                    it.readText()
                } ?: ""
            }

            if (code !in 200..299) {
                val message = try {
                    val error = JSONObject(response)
                    error.optString(
                        "msg",
                        error.optString(
                            "message",
                            error.optString(
                                "error_description",
                                "Erreur HTTP $code"
                            )
                        )
                    )
                } catch (_: Exception) {
                    "Erreur de connexion : HTTP $code"
                }

                throw Exception(message)
            }

            return response

        } finally {
            connection.disconnect()
        }
    }
}
