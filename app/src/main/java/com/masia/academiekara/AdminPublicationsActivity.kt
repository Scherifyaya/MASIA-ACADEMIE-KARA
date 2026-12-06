package com.masia.academiekara

import android.app.Activity
import android.content.Intent
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONObject
import kotlin.concurrent.thread

class AdminPublicationsActivity : Activity() {

    private var token = ""
    private lateinit var root: LinearLayout
    private lateinit var listContainer: LinearLayout
    private lateinit var status: TextView
    private val palette by lazy { MasiaTheme.colors(this) }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun text(
        value: String,
        size: Float = 14f,
        color: Int = palette.text,
        bold: Boolean = false
    ) = TextView(this).apply {
        this.text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
        setPadding(dp(2), dp(5), dp(2), dp(5))
    }

    private fun button(
        value: String,
        action: () -> Unit
    ) = Button(this).apply {
        text = value
        setOnClickListener { action() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MasiaTheme.applySystemBars(this)

        token = intent.getStringExtra("access_token") ?: ""
        if (token.isBlank()) {
            finish()
            return
        }

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(20))
            setBackgroundColor(palette.background)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        root.addView(text("MASIA FC • ADMINISTRATION", 12f, palette.accent, true))
        root.addView(text("GESTION DES PUBLICATIONS", 22f, palette.text, true))
        root.addView(text(
            "Consulter, modifier, masquer ou supprimer les photos et vidéos.",
            13f,
            palette.muted
        ))

        root.addView(button("← RETOUR AU TABLEAU DE BORD") {
            finish()
        })

        root.addView(button("GÉRER LES ACTUALITÉS") {
            val intent = Intent(this, AdminDataActivity::class.java)
            intent.putExtra("module", "news")
            intent.putExtra("access_token", token)
            startActivity(intent)
        })

        status = text("Vérification de la session...", 13f, palette.muted)
        root.addView(status)

        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(listContainer)

        thread {
            try {
                SupabaseAuth.verifyAdmin(token)
                runOnUiThread {
                    if (!isFinishing) loadPublications()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        status.text = e.message ?: "Session administrateur invalide."
                    }
                }
            }
        }
    }

    private fun loadPublications() {
        status.text = "Chargement des publications..."
        listContainer.removeAllViews()

        thread {
            try {
                val records = SupabaseData.list(
                    table = "media",
                    select = "id,title,description,media_url,media_type,category,published,created_at",
                    order = "created_at.desc",
                    accessToken = token
                )

                runOnUiThread {
                    if (isFinishing) return@runOnUiThread

                    listContainer.removeAllViews()
                    status.text = "${records.length()} publication(s) enregistrée(s)"

                    if (records.length() == 0) {
                        listContainer.addView(
                            text("Aucune publication trouvée.", 14f, palette.muted)
                        )
                    }

                    for (i in 0 until records.length()) {
                        addPublicationCard(records.getJSONObject(i))
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        status.text = e.message ?: "Impossible de charger les publications."
                        listContainer.addView(button("RÉESSAYER") {
                            loadPublications()
                        })
                    }
                }
            }
        }
    }

    private fun roundedBackground(
        fill: Int,
        stroke: Int = palette.border,
        radius: Int = 20
    ): android.graphics.drawable.GradientDrawable {
        return android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            cornerRadius = dp(radius).toFloat()
            setColor(fill)
            setStroke(dp(1), stroke)
        }
    }

    private fun actionButton(
        value: String,
        backgroundColor: Int,
        foregroundColor: Int,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = value
            textSize = 12f
            isAllCaps = false
            setTypeface(null, Typeface.BOLD)
            setTextColor(foregroundColor)
            backgroundTintList =
                android.content.res.ColorStateList.valueOf(backgroundColor)
            setOnClickListener { action() }
            minHeight = dp(46)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
    }

    private fun addPublicationCard(item: JSONObject) {
        val id = item.optString("id")
        val title = item.optString("title", "Sans titre")
        val description = item.optString("description", "")
        val type = item.optString("media_type", "MEDIA")
        val mediaUrl = item.optString("media_url", "")
        val published = item.optBoolean("published", false)
        val isVideo = type.equals("VIDEO", true)

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = roundedBackground(palette.card, palette.accent, 22)
            elevation = dp(4).toFloat()
        }

        val params = LinearLayout.LayoutParams(-1, -2)
        params.bottomMargin = dp(16)
        listContainer.addView(card, params)

        val typeLabel = text(
            if (isVideo) "🎬  CONTENU VIDÉO" else "📸  CONTENU PHOTO",
            12f,
            palette.accent,
            true
        )
        card.addView(typeLabel)

        if (isVideo) {
            val videoPreview = TextView(this).apply {
                text = "▶\n\nAPERÇU VIDÉO"
                textSize = 17f
                gravity = Gravity.CENTER
                setTextColor(palette.accent)
                setTypeface(null, Typeface.BOLD)
                background = roundedBackground(palette.surface, palette.border, 18)
            }
            card.addView(
                videoPreview,
                LinearLayout.LayoutParams(-1, dp(165)).apply {
                    bottomMargin = dp(12)
                }
            )
        } else {
            val preview = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                background = roundedBackground(palette.surface, palette.border, 18)
                setImageResource(android.R.drawable.ic_menu_gallery)
                clipToOutline = true
            }
            card.addView(
                preview,
                LinearLayout.LayoutParams(-1, dp(190)).apply {
                    bottomMargin = dp(12)
                }
            )
            loadPhotoPreview(mediaUrl, preview)
        }

        card.addView(text(title, 18f, palette.text, true))

        if (description.isNotBlank() && description != "null") {
            card.addView(
                text(description, 13f, palette.muted).apply {
                    maxLines = 5
                    ellipsize = android.text.TextUtils.TruncateAt.END
                }
            )
        }

        val statusLabel = TextView(this).apply {
            text = if (published) "●  PUBLICATION EN LIGNE" else "○  PUBLICATION MASQUÉE"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(
                if (published) Color.rgb(40, 170, 100) else palette.muted
            )
            setPadding(dp(12), dp(9), dp(12), dp(9))
            background = roundedBackground(
                palette.surface,
                if (published) Color.rgb(40, 170, 100) else palette.border,
                14
            )
        }
        card.addView(
            statusLabel,
            LinearLayout.LayoutParams(-2, -2).apply {
                topMargin = dp(12)
                bottomMargin = dp(12)
            }
        )

        card.addView(
            actionButton(
                "✏️  MODIFIER LA PUBLICATION",
                palette.surface,
                palette.text
            ) {
                showEditDialog(item)
            },
            LinearLayout.LayoutParams(-1, dp(48)).apply {
                bottomMargin = dp(8)
            }
        )

        card.addView(
            actionButton(
                if (published) "MASQUER LA PUBLICATION" else "REPUBLIER",
                palette.accent,
                palette.accentText
            ) {
                changePublicationStatus(id, !published)
            },
            LinearLayout.LayoutParams(-1, dp(48)).apply {
                bottomMargin = dp(8)
            }
        )

        card.addView(
            actionButton(
                "SUPPRIMER DÉFINITIVEMENT",
                Color.rgb(145, 42, 38),
                Color.WHITE
            ) {
                confirmDelete(item)
            },
            LinearLayout.LayoutParams(-1, dp(48))
        )
    }

    private fun loadPhotoPreview(
        imageUrl: String,
        imageView: ImageView
    ) {
        if (imageUrl.isBlank() || imageUrl == "null") return

        thread {
            try {
                val connection = java.net.URL(imageUrl)
                    .openConnection() as java.net.HttpURLConnection

                val bitmap = try {
                    connection.connectTimeout = 12000
                    connection.readTimeout = 15000

                    if (connection.responseCode !in 200..299) {
                        throw Exception("Image indisponible")
                    }

                    if (connection.contentLength > 8 * 1024 * 1024) {
                        throw Exception("Image trop volumineuse")
                    }

                    connection.inputStream.use { input ->
                        val output = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var total = 0

                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break
                            total += count
                            if (total > 8 * 1024 * 1024) {
                                throw Exception("Image trop volumineuse")
                            }
                            output.write(buffer, 0, count)
                        }

                        val bytes = output.toByteArray()
                        android.graphics.BitmapFactory.decodeByteArray(
                            bytes, 0, bytes.size
                        )
                    }
                } finally {
                    connection.disconnect()
                }

                runOnUiThread {
                    if (!isFinishing && imageView.parent != null && bitmap != null) {
                        imageView.setImageBitmap(bitmap)
                    }
                }
            } catch (_: Exception) {
                // L'aperçu reste sur son icône si le téléchargement échoue.
            }
        }
    }

    private fun showEditDialog(item: JSONObject) {
        val titleInput = EditText(this).apply {
            setText(item.optString("title"))
            hint = "Titre"
            setSingleLine(true)
        }

        val descriptionInput = EditText(this).apply {
            setText(item.optString("description"))
            hint = "Description"
            minLines = 3
            gravity = Gravity.TOP
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
            addView(text("Titre", 13f, palette.muted, true))
            addView(titleInput)
            addView(text("Description", 13f, palette.muted, true))
            addView(descriptionInput)
        }

        AlertDialog.Builder(this)
            .setTitle("Modifier la publication")
            .setView(content)
            .setNegativeButton("ANNULER", null)
            .setPositiveButton("ENREGISTRER", null)
            .create()
            .also { dialog ->
                dialog.setOnShowListener {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                        val newTitle = titleInput.text.toString().trim()
                        val newDescription = descriptionInput.text.toString().trim()

                        if (newTitle.isBlank()) {
                            titleInput.error = "Le titre est obligatoire."
                            return@setOnClickListener
                        }

                        dialog.dismiss()
                        savePublication(
                            item.optString("id"),
                            newTitle,
                            newDescription
                        )
                    }
                }
                dialog.show()
            }
    }

    private fun savePublication(
        id: String,
        title: String,
        description: String
    ) {
        status.text = "Enregistrement..."
        thread {
            try {
                val values = JSONObject()
                    .put("title", title)
                    .put("description", description)

                SupabaseData.update("media", id, values, token)

                runOnUiThread {
                    if (!isFinishing) {
                        Toast.makeText(this, "Publication modifiée.", Toast.LENGTH_SHORT).show()
                        loadPublications()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        status.text = e.message ?: "Modification impossible."
                    }
                }
            }
        }
    }

    private fun changePublicationStatus(id: String, published: Boolean) {
        status.text = "Mise à jour du statut..."

        thread {
            try {
                val values = JSONObject().put("published", published)
                SupabaseData.update("media", id, values, token)

                runOnUiThread {
                    if (!isFinishing) {
                        Toast.makeText(
                            this,
                            if (published) "Publication réactivée." else "Publication masquée.",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadPublications()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        status.text = e.message ?: "Modification du statut impossible."
                    }
                }
            }
        }
    }

    private fun confirmDelete(item: JSONObject) {
        AlertDialog.Builder(this)
            .setTitle("Suppression définitive")
            .setMessage(
                "Supprimer « ${item.optString("title")} » ?\n\n" +
                "Cette opération supprimera aussi les likes associés. Elle est irréversible."
            )
            .setNegativeButton("ANNULER", null)
            .setPositiveButton("SUPPRIMER") { _, _ ->
                deletePublication(item)
            }
            .show()
    }

    private fun deletePublication(item: JSONObject) {
        val id = item.optString("id")
        val mediaUrl = item.optString("media_url")

        if (!SupabaseMedia.isGalleryMediaUrl(mediaUrl)) {
            status.text = "Suppression annulée : URL du fichier non reconnue."
            Toast.makeText(
                this,
                "Suppression refusée pour protéger les fichiers hors galerie.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        status.text = "Suppression en cours..."

        thread {
            try {
                // La ligne et ses likes sont supprimés avant le fichier Storage.
                SupabaseData.delete("media", id, token)

                var storageWarning: String? = null
                try {
                    SupabaseMedia.deleteGalleryMediaFile(mediaUrl, token)
                } catch (e: Exception) {
                    storageWarning = "Publication supprimée, mais nettoyage du fichier impossible : ${e.message}"
                }

                runOnUiThread {
                    if (!isFinishing) {
                        Toast.makeText(
                            this,
                            storageWarning ?: "Publication et fichier supprimés.",
                            Toast.LENGTH_LONG
                        ).show()
                        loadPublications()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        status.text = e.message ?: "Suppression impossible."
                    }
                }
            }
        }
    }
}
