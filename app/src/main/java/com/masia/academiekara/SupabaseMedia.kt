package com.masia.academiekara

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

object SupabaseMedia {

    private const val BASE_URL =
        "https://zbdksakubwbypjfktxhk.supabase.co"

    private const val API_KEY =
        "sb_publishable_QtuQ2H57Co20LZDlNOYp6g_aYem5GRn"

    fun upload(
        context: Context,
        uri: Uri,
        title: String,
        description: String,
        mediaType: String,
        accessToken: String
    ) {
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)
            ?: throw Exception("Type de fichier inconnu.")

        val allowed = if (mediaType == "PHOTO") {
            mimeType in listOf(
                "image/jpeg",
                "image/png",
                "image/webp",
                "image/gif"
            )
        } else {
            mimeType in listOf(
                "video/mp4",
                "video/webm",
                "video/quicktime"
            )
        }

        if (!allowed) {
            throw Exception("Format de fichier non accepté.")
        }

        val bytes = resolver.openInputStream(uri)?.use {
            it.readBytes()
        } ?: throw Exception("Impossible de lire le fichier.")

        if (bytes.isEmpty()) {
            throw Exception("Le fichier est vide.")
        }

        if (bytes.size > 100 * 1024 * 1024) {
            throw Exception("Fichier trop volumineux. Maximum : 100 Mo.")
        }

        val extension = when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            "video/mp4" -> "mp4"
            "video/webm" -> "webm"
            "video/quicktime" -> "mov"
            else -> throw Exception("Extension non acceptée.")
        }

        val fileName = "${UUID.randomUUID()}.$extension"
        val uploadUrl =
            "$BASE_URL/storage/v1/object/masia-media/$fileName"

        val connection =
            URL(uploadUrl).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 30000
            connection.readTimeout = 60000
            connection.doOutput = true
            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )
            connection.setRequestProperty("Content-Type", mimeType)
            connection.setRequestProperty("x-upsert", "false")

            connection.outputStream.use { output ->
                output.write(bytes)
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                val error = connection.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() } ?: ""
                throw Exception("Échec de l'envoi : HTTP $code $error")
            }
        } finally {
            connection.disconnect()
        }

        val publicUrl =
            "$BASE_URL/storage/v1/object/public/masia-media/$fileName"

        val record = JSONObject().apply {
            put("title", title)
            put("description", description)
            put("media_url", publicUrl)
            put("media_type", mediaType)
            put("category", if (mediaType == "PHOTO") "PHOTOS" else "VIDEOS")
            put("published", true)
        }

        val insert = URL("$BASE_URL/rest/v1/media")
            .openConnection() as HttpURLConnection

        try {
            insert.requestMethod = "POST"
            insert.connectTimeout = 20000
            insert.readTimeout = 20000
            insert.doOutput = true
            insert.setRequestProperty("apikey", API_KEY)
            insert.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )
            insert.setRequestProperty("Content-Type", "application/json")
            insert.setRequestProperty("Prefer", "return=minimal")

            insert.outputStream.use { output ->
                output.write(record.toString().toByteArray(Charsets.UTF_8))
            }

            val code = insert.responseCode
            if (code !in 200..299) {
                val error = insert.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() } ?: ""
                throw Exception(
                    "Fichier envoyé, mais publication impossible : HTTP $code $error"
                )
            }
        } finally {
            insert.disconnect()
        }
    }
}
