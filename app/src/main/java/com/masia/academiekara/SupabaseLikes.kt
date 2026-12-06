package com.masia.academiekara

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class MediaLikeStatus(
    val liked: Boolean,
    val likeCount: Long
)

object SupabaseLikes {

    private const val BASE_URL =
        "https://zbdksakubwbypjfktxhk.supabase.co"

    private const val API_KEY =
        "sb_publishable_QtuQ2H57Co20LZDlNOYp6g_aYem5GRn"

    private const val PREFS_NAME = "masia_visitor_preferences"
    private const val VISITOR_ID_KEY = "visitor_id"

    @Synchronized
    fun getVisitorId(context: Context): String {
        val preferences = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val existingId = preferences.getString(VISITOR_ID_KEY, null)

        if (!existingId.isNullOrBlank()) {
            return existingId
        }

        val newId = UUID.randomUUID().toString()

        val saved = preferences.edit()
            .putString(VISITOR_ID_KEY, newId)
            .commit()

        if (!saved) {
            throw Exception("Impossible d'enregistrer l'identifiant visiteur.")
        }

        return newId
    }

    fun getStatus(
        mediaId: String,
        visitorId: String
    ): MediaLikeStatus {
        return callRpc(
            "get_media_like_status",
            mediaId,
            visitorId
        )
    }

    fun toggleLike(
        mediaId: String,
        visitorId: String
    ): MediaLikeStatus {
        return callRpc(
            "toggle_media_like",
            mediaId,
            visitorId
        )
    }

    private fun callRpc(
        functionName: String,
        mediaId: String,
        visitorId: String
    ): MediaLikeStatus {
        val body = JSONObject().apply {
            put("p_media_id", mediaId)
            put("p_visitor_id", visitorId)
        }

        val connection = URL(
            "$BASE_URL/rest/v1/rpc/$functionName"
        ).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 20000
            connection.doOutput = true

            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            connection.outputStream.use { output ->
                output.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val code = connection.responseCode

            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val response = stream?.bufferedReader()?.use {
                it.readText()
            } ?: ""

            if (code !in 200..299) {
                throw Exception("Likes Supabase HTTP $code : $response")
            }

            val result = JSONArray(response)

            if (result.length() == 0) {
                throw Exception("Supabase n'a retourné aucun résultat.")
            }

            val item = result.getJSONObject(0)

            return MediaLikeStatus(
                liked = item.optBoolean("liked", false),
                likeCount = item.optLong("like_count", 0L)
            )

        } finally {
            connection.disconnect()
        }
    }
}
