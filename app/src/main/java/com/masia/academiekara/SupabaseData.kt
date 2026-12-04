package com.masia.academiekara

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object SupabaseData {

    private fun encodeQuery(value: String): String {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20")
    }


    private const val BASE_URL =
        "https://zbdksakubwbypjfktxhk.supabase.co"

    private const val API_KEY =
        "sb_publishable_QtuQ2H57Co20LZDlNOYp6g_aYem5GRn"

    fun list(
        table: String,
        select: String = "*",
        order: String? = null,
        filters: Map<String, String> = emptyMap(),
        accessToken: String? = null
    ): JSONArray {
        val query = mutableListOf("select=${encodeQuery(select)}")

        if (order != null) {
            query.add("order=${encodeQuery(order)}")
        }

        filters.forEach { (key, value) ->
            query.add("${encodeQuery(key)}=${encodeQuery(value)}")
        }

        val path = "/rest/v1/$table?" + query.joinToString("&")
        return JSONArray(request(path, "GET", null, accessToken))
    }

    fun insert(
        table: String,
        values: JSONObject,
        accessToken: String
    ): String {
        val response = request(
            "/rest/v1/$table",
            "POST",
            values,
            accessToken,
            "return=representation"
        )
        if (JSONArray(response).length() == 0) {
            throw Exception("Aucun enregistrement créé par Supabase.")
        }
        return response
    }

    fun update(
        table: String,
        id: String,
        values: JSONObject,
        accessToken: String
    ): String {
        val response = request(
            "/rest/v1/$table?id=eq.$id",
            "PATCH",
            values,
            accessToken,
            "return=representation"
        )
        if (JSONArray(response).length() == 0) {
            throw Exception("Aucun élément modifié : vérifie son existence et tes autorisations.")
        }
        return response
    }

    fun delete(
        table: String,
        id: String,
        accessToken: String
    ): String {
        val response = request(
            "/rest/v1/$table?id=eq.$id",
            "DELETE",
            null,
            accessToken,
            "return=representation"
        )
        if (JSONArray(response).length() == 0) {
            throw Exception("Aucun élément supprimé : vérifie son existence et tes autorisations.")
        }
        return response
    }

    private fun request(
        path: String,
        method: String,
        body: JSONObject?,
        accessToken: String?,
        prefer: String? = null
    ): String {
        val connection =
            URL(BASE_URL + path).openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
            connection.connectTimeout = 15000
            connection.readTimeout = 20000

            connection.setRequestProperty("apikey", API_KEY)
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json")

            if (accessToken != null) {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $accessToken"
                )
            }

            if (prefer != null) {
                connection.setRequestProperty("Prefer", prefer)
            }

            if (body != null) {
                connection.doOutput = true
                connection.outputStream.use {
                    it.write(body.toString().toByteArray(Charsets.UTF_8))
                }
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
                throw Exception("Supabase HTTP $code : $response")
            }

            return response

        } finally {
            connection.disconnect()
        }
    }
}
