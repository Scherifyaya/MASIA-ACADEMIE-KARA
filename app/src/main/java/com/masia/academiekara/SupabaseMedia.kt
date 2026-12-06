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

    private const val MAX_IMAGE_SIZE = 20L * 1024 * 1024
    private const val MAX_MEDIA_SIZE = 100L * 1024 * 1024

    private fun uploadStorageFile(
        context: Context,
        uri: Uri,
        mimeType: String,
        fileName: String,
        accessToken: String,
        maxSize: Long
    ) {
        val resolver = context.contentResolver

        val fileSize = resolver.openAssetFileDescriptor(uri, "r")?.use {
            it.length
        } ?: -1L

        if (fileSize > maxSize) {
            throw Exception(
                "Fichier trop volumineux. Maximum : ${maxSize / 1024 / 1024} Mo."
            )
        }

        val uploadUrl =
            "$BASE_URL/storage/v1/object/masia-media/$fileName"

        val connection =
            URL(uploadUrl).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 30000
            connection.readTimeout = 120000
            connection.doOutput = true

            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )
            connection.setRequestProperty("Content-Type", mimeType)
            connection.setRequestProperty("x-upsert", "false")

            if (fileSize >= 0) {
                connection.setFixedLengthStreamingMode(fileSize)
            } else {
                connection.setChunkedStreamingMode(64 * 1024)
            }

            val input = resolver.openInputStream(uri)
                ?: throw Exception("Impossible de lire le fichier.")

            input.use { source ->
                connection.outputStream.use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L

                    while (true) {
                        val count = source.read(buffer)
                        if (count == -1) break

                        total += count

                        if (total > maxSize) {
                            throw Exception(
                                "Fichier trop volumineux. Maximum : ${maxSize / 1024 / 1024} Mo."
                            )
                        }

                        output.write(buffer, 0, count)
                    }

                    if (total == 0L) {
                        throw Exception("Le fichier est vide.")
                    }

                    if (fileSize >= 0 && total != fileSize) {
                        throw Exception("La lecture du fichier est incomplète.")
                    }
                }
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
    }

    private fun deleteStorageFile(
        fileName: String,
        accessToken: String
    ) {
        val connection = URL(
            "$BASE_URL/storage/v1/object/masia-media/$fileName"
        ).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "DELETE"
            connection.connectTimeout = 20000
            connection.readTimeout = 20000
            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )

            val code = connection.responseCode

            if (code !in 200..299) {
                throw Exception("Suppression impossible : HTTP $code")
            }
        } finally {
            connection.disconnect()
        }
    }

    fun deleteUploadedImage(publicUrl: String, accessToken: String) {
        val marker = "/storage/v1/object/public/masia-media/"
        val expectedPrefix = BASE_URL + marker

        if (!publicUrl.startsWith(expectedPrefix)) {
            throw Exception("Adresse de photo MASIA invalide.")
        }

        val fileName = publicUrl.substring(expectedPrefix.length)

        if (!fileName.startsWith("fiches/") ||
            fileName.contains("..") ||
            fileName.contains("?") ||
            fileName.contains("#") ||
            fileName.isBlank()
        ) {
            throw Exception("Fichier temporaire non autorisé.")
        }

        deleteStorageFile(fileName, accessToken)
    }

    fun isGalleryMediaUrl(publicUrl: String): Boolean {
        val prefix = "$BASE_URL/storage/v1/object/public/masia-media/"
        if (!publicUrl.startsWith(prefix)) return false

        val fileName = publicUrl.substring(prefix.length)
        val pattern = Regex(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.(jpg|jpeg|png|webp|gif|mp4|webm|mov|3gp|m4v)$",
            RegexOption.IGNORE_CASE
        )
        return pattern.matches(fileName)
    }

    fun deleteGalleryMediaFile(publicUrl: String, accessToken: String) {
        if (!isGalleryMediaUrl(publicUrl)) {
            throw Exception("Fichier de galerie non reconnu. Suppression refusée.")
        }

        val marker = "/storage/v1/object/public/masia-media/"
        val fileName = publicUrl.substringAfter(marker)
        deleteStorageFile(fileName, accessToken)
    }

    fun uploadImage(
        context: Context,
        uri: Uri,
        accessToken: String
    ): String {
        val mimeType = context.contentResolver.getType(uri)
            ?: throw Exception("Format de photo inconnu.")

        val extension = when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            else -> throw Exception(
                "Choisis une image JPG, PNG, WEBP ou GIF."
            )
        }

        val fileName = "fiches/${UUID.randomUUID()}.$extension"

        uploadStorageFile(
            context,
            uri,
            mimeType,
            fileName,
            accessToken,
            MAX_IMAGE_SIZE
        )

        return "$BASE_URL/storage/v1/object/public/masia-media/$fileName"
    }

    fun upload(
        context: Context,
        uri: Uri,
        title: String,
        description: String,
        mediaType: String,
        accessToken: String
    ) {
        val mimeType = context.contentResolver.getType(uri)
            ?: throw Exception("Type de fichier inconnu.")

        val extension = when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            "video/mp4" -> "mp4"
            "video/webm" -> "webm"
            "video/quicktime" -> "mov"
            else -> throw Exception("Format de fichier non accepté.")
        }

        val isPhoto = mediaType == "PHOTO"

        if (isPhoto && !mimeType.startsWith("image/")) {
            throw Exception("Sélectionne une photo.")
        }

        if (!isPhoto && !mimeType.startsWith("video/")) {
            throw Exception("Sélectionne une vidéo.")
        }

        val fileName = "${UUID.randomUUID()}.$extension"

        uploadStorageFile(
            context,
            uri,
            mimeType,
            fileName,
            accessToken,
            MAX_MEDIA_SIZE
        )

        val publicUrl =
            "$BASE_URL/storage/v1/object/public/masia-media/$fileName"

        val record = JSONObject().apply {
            put("title", title)
            put("description", description)
            put("media_url", publicUrl)
            put("media_type", mediaType)
            put("category", if (isPhoto) "PHOTOS" else "VIDEOS")
            put("published", true)
        }

        val insert = URL("$BASE_URL/rest/v1/media")
            .openConnection() as HttpURLConnection

        try {
            insert.requestMethod = "POST"
            insert.connectTimeout = 20000
            insert.readTimeout = 30000
            insert.doOutput = true

            insert.setRequestProperty("apikey", API_KEY)
            insert.setRequestProperty(
                "Authorization",
                "Bearer $accessToken"
            )
            insert.setRequestProperty("Content-Type", "application/json")
            insert.setRequestProperty("Prefer", "return=minimal")

            insert.outputStream.use { output ->
                output.write(
                    record.toString().toByteArray(Charsets.UTF_8)
                )
            }

            val code = insert.responseCode

            if (code !in 200..299) {
                val error = insert.errorStream
                    ?.bufferedReader()
                    ?.use { it.readText() } ?: ""

                throw Exception(
                    "Publication impossible : HTTP $code $error"
                )
            }

        } catch (e: Exception) {
            try {
                deleteStorageFile(fileName, accessToken)
            } catch (_: Exception) {
                // La suppression sera retentée manuellement si nécessaire.
            }

            throw Exception(
                "Publication échouée. Nettoyage du fichier effectué si possible. ${e.message}",
                e
            )

        } finally {
            insert.disconnect()
        }
    }
}
