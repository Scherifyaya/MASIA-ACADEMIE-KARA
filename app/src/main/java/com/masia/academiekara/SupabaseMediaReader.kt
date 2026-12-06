package com.masia.academiekara

import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class AcademyMedia(
    val id: String,
    val title: String,
    val description: String,
    val mediaUrl: String,
    val mediaType: String,
    val category: String
)

object SupabaseMediaReader {

    private const val BASE_URL =
        "https://zbdksakubwbypjfktxhk.supabase.co"

    private const val API_KEY =
        "sb_publishable_QtuQ2H57Co20LZDlNOYp6g_aYem5GRn"

    fun getPublished(): List<AcademyMedia> {
        val url = URL(
            "$BASE_URL/rest/v1/media?select=id,title,description,media_url,media_type,category&published=eq.true&order=created_at.desc"
        )

        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15000
            connection.readTimeout = 20000
            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty("Accept", "application/json")

            val code = connection.responseCode

            if (code !in 200..299) {
                val error = connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() } ?: ""

                throw Exception("Erreur de chargement HTTP $code : $error")
            }

            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val array = JSONArray(response)
            val results = mutableListOf<AcademyMedia>()

            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)

                results.add(
                    AcademyMedia(
                        id = item.getString("id"),
                        title = item.optString("title"),
                        description = item.optString("description"),
                        mediaUrl = item.optString("media_url"),
                        mediaType = item.optString("media_type"),
                        category = item.optString("category")
                    )
                )
            }

            return results

        } finally {
            connection.disconnect()
        }
    }
}
