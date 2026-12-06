package com.masia.academiekara

import android.app.Activity
import android.app.DownloadManager
import android.os.Bundle
import android.os.Environment
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.*
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private val palette get() = MasiaTheme.colors(this)
    private val yellow get() = palette.accent
    private val black get() = palette.background
    private val panel get() = palette.card
    private val white get() = palette.text
    private val muted get() = palette.muted
    private val magenta = Color.rgb(181, 28, 130)

    private lateinit var content: LinearLayout
    private lateinit var navigation: LinearLayout
    private var selectedTab = 0
    private var mandatoryUpdate = false
    private var updateVersionName = ""
    private var updateApkUrl = ""

    private val activeVideoPlayers = mutableListOf<androidx.media3.exoplayer.ExoPlayer>()
    private val activeVideoPlayerViews = mutableListOf<androidx.media3.ui.PlayerView>()

    private val tabNames = listOf("Accueil", "Palmarès", "Médias", "Équipes", "Menu")
    private val tabIcons = listOf("⌂", "🏆", "▣", "⚽", "☰")

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun background(
        color: Int,
        radius: Int = 18,
        stroke: Int = 0
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
        }
    }

    private fun label(
        value: String,
        size: Float = 14f,
        color: Int = white,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun addSpace(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun addHeading(title: String, subtitle: String? = null) {
    val night = MasiaTheme.isNight(this)

    val heading = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(3), dp(12), dp(3), dp(8))
    }

    val titleView = TextView(this).apply {
        text = title.uppercase()
        textSize = 15f
        setTextColor(white)
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        letterSpacing = 0.055f
    }
    heading.addView(titleView)

    if (subtitle != null) {
        addSpace(heading, 5)
        heading.addView(TextView(this).apply {
            text = subtitle
            textSize = 12f
            setTextColor(muted)
        })
    }

    addSpace(heading, 11)

    val accentLine = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    accentLine.addView(View(this), LinearLayout.LayoutParams(dp(38), dp(3)).apply {
        setMargins(0, 0, dp(7), 0)
    }.also {
        // La barre principale reprend l'accent du thème.
    })

    accentLine.getChildAt(0).setBackgroundColor(yellow)

    accentLine.addView(View(this).apply {
        setBackgroundColor(if (night) Color.rgb(75, 67, 48) else Color.rgb(232, 218, 174))
    }, LinearLayout.LayoutParams(dp(25), dp(1)))

    heading.addView(accentLine)
    content.addView(heading)
    addSpace(content, 7)
}

    private fun addCard(
    icon: String,
    title: String,
    description: String,
    action: (() -> Unit)? = null
) {
    val night = MasiaTheme.isNight(this)

    val card = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(15), dp(17), dp(14), dp(17))

        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                if (night) Color.rgb(35, 36, 39) else Color.rgb(255, 255, 252),
                if (night) Color.rgb(23, 25, 30) else Color.rgb(246, 245, 239)
            )
        ).apply {
            cornerRadius = dp(23).toFloat()
            setStroke(
                dp(1),
                if (night) Color.rgb(105, 88, 48) else Color.rgb(221, 198, 126)
            )
        }

        elevation = dp(5).toFloat()

        if (action != null) {
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }
    }

    val symbol = TextView(this).apply {
        text = icon
        textSize = 24f
        gravity = Gravity.CENTER
        setTextColor(yellow)
        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                if (night) Color.rgb(76, 63, 29) else Color.rgb(255, 247, 211),
                if (night) Color.rgb(43, 39, 29) else Color.rgb(255, 239, 174)
            )
        ).apply {
            cornerRadius = dp(17).toFloat()
            setStroke(dp(1), if (night) Color.rgb(125, 101, 48) else Color.rgb(229, 202, 116))
        }
    }

    card.addView(symbol, LinearLayout.LayoutParams(dp(55), dp(55)))

    val texts = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(14), 0, dp(5), 0)
    }

    texts.addView(label(title, 15f, white, true))
    addSpace(texts, 6)
    texts.addView(label(description, 12f, muted))

    card.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))

    if (action != null) {
        card.addView(label("›", 29f, yellow, true))
    }

    content.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
        bottomMargin = dp(13)
    })
}

    private fun addStat(number: String, caption: String, parent: LinearLayout) {
    val night = MasiaTheme.isNight(this)

    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(5), dp(19), dp(5), dp(19))

        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                if (night) Color.rgb(37, 38, 40) else Color.rgb(255, 255, 252),
                if (night) Color.rgb(22, 24, 29) else Color.rgb(245, 244, 237)
            )
        ).apply {
            cornerRadius = dp(21).toFloat()
            setStroke(
                dp(1),
                if (night) Color.rgb(111, 92, 48) else Color.rgb(222, 199, 126)
            )
        }
        elevation = dp(4).toFloat()
    }

    box.addView(TextView(this).apply {
        text = number
        textSize = 18f
        setTextColor(yellow)
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        gravity = Gravity.CENTER
        maxLines = 1
    })

    addSpace(box, 7)

    box.addView(TextView(this).apply {
        text = caption.uppercase()
        textSize = 9f
        setTextColor(muted)
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        maxLines = 1
        letterSpacing = 0.04f
    })

    parent.addView(box, LinearLayout.LayoutParams(0, -2, 1f).apply {
        marginEnd = dp(7)
    })
}

    private fun addHeader() {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(7), 0, dp(18))
        }

        val logoFrame = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(panel)
                setStroke(dp(2), yellow)
            }
            clipToOutline = true
            elevation = dp(4).toFloat()
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.masia_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        logoFrame.addView(logo, FrameLayout.LayoutParams(-1, -1))
        header.addView(logoFrame, LinearLayout.LayoutParams(dp(55), dp(55)))

        val identity = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }
        identity.addView(label("MASIA ACADÉMIE", 16f, yellow, true))
        addSpace(identity, 4)
        identity.addView(label("KARA • TOGO  |  DEPUIS 2018", 9f, muted))
        header.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))

        val badge = TextView(this).apply {
            text = "👤"
            contentDescription = "Profil et menu administration"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(black)
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(yellow)
                setStroke(dp(2), Color.rgb(255, 239, 153))
            }
            elevation = dp(4).toFloat()
            isClickable = true
            isFocusable = true
            setOnClickListener { selectTab(4) }
        }
        header.addView(badge, LinearLayout.LayoutParams(dp(42), dp(42)))
        content.addView(header)
    }

    private fun addWelcome() {
    val night = MasiaTheme.isNight(this)

    val hero = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(26), dp(22), dp(25))

        background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            if (night) {
                intArrayOf(
                    Color.rgb(66, 55, 29),
                    Color.rgb(37, 35, 29),
                    Color.rgb(18, 21, 27)
                )
            } else {
                intArrayOf(
                    Color.rgb(255, 249, 224),
                    Color.rgb(247, 240, 216),
                    Color.rgb(235, 233, 224)
                )
            }
        ).apply {
            cornerRadius = dp(27).toFloat()
            setStroke(
                dp(1),
                if (night) Color.rgb(160, 130, 57) else Color.rgb(213, 180, 91)
            )
        }
        elevation = dp(7).toFloat()
    }

    hero.addView(TextView(this).apply {
        text = "✦  ACADÉMIE DE FOOTBALL  •  KARA"
        textSize = 10f
        setTextColor(if (night) Color.rgb(255, 220, 112) else Color.rgb(151, 112, 14))
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.08f
    })

    addSpace(hero, 19)

    hero.addView(TextView(this).apply {
        text = "FORMER LES TALENTS.\nCONSTRUIRE L'AVENIR."
        textSize = 25f
        setTextColor(if (night) Color.WHITE else Color.rgb(31, 31, 29))
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        setLineSpacing(dp(4).toFloat(), 1f)
        letterSpacing = 0.015f
    })

    addSpace(hero, 14)

    hero.addView(TextView(this).apply {
        text = "Depuis 2018, nous accompagnons les jeunes talents de Kara dans leur passion du football."
        textSize = 13f
        setTextColor(if (night) Color.rgb(224, 220, 208) else Color.rgb(83, 81, 73))
        setLineSpacing(dp(3).toFloat(), 1f)
    })

    addSpace(hero, 22)

    hero.addView(View(this).apply {
        setBackgroundColor(if (night) Color.rgb(133, 108, 49) else Color.rgb(205, 177, 105))
    }, LinearLayout.LayoutParams(-1, dp(1)))

    addSpace(hero, 14)

    hero.addView(TextView(this).apply {
        text = "RIGUEUR  •  SOUMISSION  •  LA RAGE DE LA VICTOIRE"
        textSize = 9f
        setTextColor(if (night) Color.rgb(255, 220, 112) else Color.rgb(145, 108, 15))
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.035f
    })

    content.addView(hero, LinearLayout.LayoutParams(-1, -2).apply {
        bottomMargin = dp(22)
    })
}

    private fun renderHome() {
        addWelcome()
        addHeading("ACADEMIE EN UN COUP D'OEIL", "Notre histoire et notre identité")
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addStat("2018", "Fondation", stats)
        addStat("KARA", "Togo", stats)
        addStat("U9–U20", "Formation", stats)
        content.addView(stats)
        addSpace(content, 22)
        addHeading("EXPLOREZ MASIA FC", "Les moments forts de notre académie")
        addCard("🏆", "Palmarès", "Nos trophées et distinctions") { selectTab(1) }
        addCard("📸", "Galerie photos et vidéos", "Les souvenirs de nos activités") { selectTab(2) }
        addCard("⚽", "Nos équipes", "Les catégories et les jeunes") { selectTab(3) }
        addCard("👥", "Staff technique", "Nos éducateurs et encadreurs") { selectTab(3) }
        renderPublicSection("DERNIÈRES ACTUALITÉS", "news", listOf("category", "content"))
        renderPublicSection("MATCHS ET RÉSULTATS", "matches", listOf("home_team", "away_team", "competition", "match_date", "status", "home_score", "away_score", "summary"))
        renderPublicSection("ÉVÉNEMENTS À VENIR", "events", listOf("description", "event_date", "location"))

    renderPublicSection(
        "INFORMATIONS DE L'ACADÉMIE",
        "academy_info",
        listOf("location", "founded_year", "phone", "tiktok")
    )

    renderFaq()

    addHeading("SUIVEZ MASIA FC")
        addCard("♪", "Notre chaîne TikTok", "@popchakk2paris1 — Retrouvez nos contenus") {
            openUrl("https://www.tiktok.com/@popchakk2paris1")
        }
    }

    private fun downloadImageBytes(imageUrl: String): ByteArray {
        val maxBytes = 20L * 1024 * 1024
        val connection = java.net.URL(imageUrl)
            .openConnection() as java.net.HttpURLConnection

        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 20000

            val code = connection.responseCode
            if (code !in 200..299) {
                throw Exception("Erreur HTTP $code pendant le chargement de l'image.")
            }

            if (connection.contentLengthLong > maxBytes) {
                throw Exception("Image trop volumineuse : maximum 20 Mo.")
            }

            connection.inputStream.use { input ->
                java.io.ByteArrayOutputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var total = 0L

                    while (true) {
                        val count = input.read(buffer)
                        if (count == -1) break

                        total += count
                        if (total > maxBytes) {
                            throw Exception("Image trop volumineuse : maximum 20 Mo.")
                        }

                        output.write(buffer, 0, count)
                    }

                    if (total == 0L) {
                        throw Exception("Image vide ou illisible.")
                    }

                    return output.toByteArray()
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun renderPublicSection(
        sectionTitle: String,
        table: String,
        fields: List<String>
    ) {
        val isNews = table == "news"

        addHeading(
            sectionTitle,
            if (isNews) "La vie de notre académie • Actualités et annonces"
            else "Les informations de MASIA FC"
        )

        val status = label("Chargement...", 12f, muted)
        content.addView(status)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(container)

        thread {
            try {
                val records = SupabaseData.list(
                    table = table,
                    order = if (table == "academy_info") "updated_at.desc" else "created_at.desc"
                )

                runOnUiThread {
                    if (container.parent == null) return@runOnUiThread
                    container.removeAllViews()

                    if (records.length() == 0) {
                        status.text = "Aucune information publiée pour le moment."
                    } else {
                        status.text = if (isNews) {
                            "ACTUALITÉS • ${records.length()} publication(s)"
                        } else {
                            "${records.length()} élément(s)"
                        }

                        for (i in 0 until records.length()) {
                            val item = records.getJSONObject(i)

                            val title = item.optString(
                                "title",
                                item.optString(
                                    "name",
                                    item.optString("full_name", "MASIA FC")
                                )
                            )

                            val imageUrl = item.optString(
                                "photo_url",
                                item.optString("image_url", "")
                            )

                            val card = LinearLayout(this).apply {
                                orientation = LinearLayout.VERTICAL
                                setPadding(
                                    dp(if (isNews) 14 else 12),
                                    dp(if (isNews) 14 else 12),
                                    dp(if (isNews) 14 else 12),
                                    dp(if (isNews) 17 else 15)
                                )
                                background = GradientDrawable(
                                    GradientDrawable.Orientation.TL_BR,
                                    intArrayOf(palette.surface, palette.card)
                                ).apply {
                                    cornerRadius = dp(if (isNews) 23 else 20).toFloat()
                                    setStroke(
                                        dp(1),
                                        if (isNews) palette.accent else palette.border
                                    )
                                }
                                elevation = dp(if (isNews) 4 else 2).toFloat()
                            }

                            if (imageUrl.startsWith("https://") ||
                                imageUrl.startsWith("http://")) {

                                val imageFrame = FrameLayout(this).apply {
                                    background = background(
                                        palette.surface,
                                        if (isNews) 18 else 16
                                    )
                                    clipToOutline = true
                                }

                                val imageView = ImageView(this).apply {
                                    layoutParams = FrameLayout.LayoutParams(
                                        -1,
                                        dp(if (isNews) 205 else 185)
                                    )
                                    scaleType = ImageView.ScaleType.CENTER_CROP
                                    setBackgroundColor(palette.surface)
                                    contentDescription = title
                                }

                                imageFrame.addView(imageView)

                                card.addView(
                                    imageFrame,
                                    LinearLayout.LayoutParams(
                                        -1,
                                        dp(if (isNews) 205 else 185)
                                    ).apply {
                                        bottomMargin = dp(14)
                                    }
                                )

                                thread {
                                    val bitmap = try {
                                        val bytes = downloadImageBytes(imageUrl)

                                        val bounds = android.graphics.BitmapFactory.Options().apply {
                                            inJustDecodeBounds = true
                                        }

                                        android.graphics.BitmapFactory.decodeByteArray(
                                            bytes, 0, bytes.size, bounds
                                        )

                                        var sample = 1
                                        while (
                                            bounds.outWidth / sample >
                                            resources.displayMetrics.widthPixels * 2
                                        ) {
                                            sample *= 2
                                        }

                                        val options = android.graphics.BitmapFactory.Options().apply {
                                            inSampleSize = sample
                                        }

                                        android.graphics.BitmapFactory.decodeByteArray(
                                            bytes, 0, bytes.size, options
                                        )
                                    } catch (_: Exception) {
                                        null
                                    }

                                    runOnUiThread {
                                        if (imageView.parent != null && bitmap != null) {
                                            imageView.setImageBitmap(bitmap)
                                        }
                                    }
                                }
                            }

                            val titleView = label(
                                title,
                                if (isNews) 18f else 17f,
                                white,
                                true
                            ).apply {
                                typeface = Typeface.create(
                                    "sans-serif",
                                    Typeface.BOLD
                                )
                                letterSpacing = 0.01f
                            }

                            card.addView(titleView)

                            val separator = View(this).apply {
                                setBackgroundColor(yellow)
                            }

                            card.addView(
                                separator,
                                LinearLayout.LayoutParams(
                                    dp(if (isNews) 42 else 35),
                                    dp(3)
                                ).apply {
                                    topMargin = dp(9)
                                    bottomMargin = dp(11)
                                }
                            )

                            fields.forEach { field ->
                                val value = item.optString(field, "")

                                if (value.isNotBlank() && value != "null") {
                                    val fieldLabel = when (field) {
                                        "category" -> "CATÉGORIE"
                                        "description" -> "DESCRIPTION"
                                        "jersey_number" -> "NUMÉRO"
                                        "position" -> "POSTE"
                                        "birth_date" -> "DATE DE NAISSANCE"
                                        "height_cm" -> "TAILLE"
                                        "bio" -> "BIOGRAPHIE"
                                        "role" -> "FONCTION"
                                        "coached_categories" -> "CATÉGORIES ENCADRÉES"
                                        "experience" -> "EXPÉRIENCE"
                                        "qualifications" -> "DIPLÔMES ET QUALIFICATIONS"
                                        "competition" -> "COMPÉTITION"
                                        "year" -> "ANNÉE"
                                        "home_team" -> "ÉQUIPE DOMICILE"
                                        "away_team" -> "ÉQUIPE EXTÉRIEURE"
                                        "match_date" -> "DATE DU MATCH"
                                        "event_date" -> "DATE"
                                        "location" -> "LIEU"
                                        "phone" -> "TÉLÉPHONE"
                                        "tiktok" -> "TIKTOK"
                                        "founded_year" -> "ANNÉE DE FONDATION"
                                        "status" -> "STATUT"
                                        "home_score" -> "SCORE DOMICILE"
                                        "away_score" -> "SCORE EXTÉRIEUR"
                                        "summary" -> "RÉSUMÉ"
                                        "content" -> "CONTENU"
                                        else -> field.replace("_", " ").uppercase()
                                    }

                                    val displayValue = if (field == "height_cm") {
                                        "$value cm"
                                    } else {
                                        value
                                    }

                                    val detail = LinearLayout(this).apply {
                                        orientation = LinearLayout.VERTICAL
                                        setPadding(0, dp(5), 0, dp(5))
                                    }

                                    detail.addView(
                                        label(fieldLabel, 10f, yellow, true)
                                    )

                                    detail.addView(
                                        label(displayValue, 13f, white).apply {
                                            setLineSpacing(dp(2).toFloat(), 1f)
                                        }
                                    )

                                    card.addView(detail)
                                }
                            }

                            container.addView(
                                card,
                                LinearLayout.LayoutParams(-1, -2).apply {
                                    bottomMargin = dp(15)
                                }
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = friendlyLoadError(
                        e,
                        "Impossible de charger les informations pour le moment."
                    )
                    addRetryButton()
                }
            }
        }
    }

    private fun renderPalmares() {
        renderPublicSection("NOTRE PALMARÈS", "trophies",
            listOf("competition", "year", "description"))
    }

    private fun renderMedia() {
        addHeading("NOS MÉDIAS", "Les images et vidéos de la famille MASIA")

        val status = label("Chargement des publications...", 13f, muted)
        content.addView(status)

        val mediaContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(mediaContainer)

        thread {
            try {
                val items = SupabaseMediaReader.getPublished()

                runOnUiThread {
                    if (selectedTab != 2) return@runOnUiThread

                    mediaContainer.removeAllViews()

                    if (items.isEmpty()) {
                        status.text = "Aucune photo ou vidéo publiée pour le moment."
                    } else {
                        status.text = "GALERIE • ${items.size} publication(s)"
                        items.forEach { item ->
                            addMediaEntry(mediaContainer, item)
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (selectedTab == 2) {
                        status.text = friendlyLoadError(e, "Impossible de charger les médias pour le moment.")
                        addRetryButton()
                    }
                }
            }
        }
    }


    private fun addMediaEntry(parent: LinearLayout, item: AcademyMedia) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = background(panel, 18, palette.border)
        }

        val isVideo = item.mediaType.equals("VIDEO", ignoreCase = true)

        if (!isVideo) {
            val imageView = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(-1, dp(220))
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(palette.surface)
                contentDescription = item.title
            }
            card.addView(imageView)

            thread {
                val bitmap = try {
                    val bytes = downloadImageBytes(item.mediaUrl)
                    val bounds = android.graphics.BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }
                    android.graphics.BitmapFactory.decodeByteArray(
                        bytes, 0, bytes.size, bounds
                    )
                    var sample = 1
                    while (bounds.outWidth / sample >
                        resources.displayMetrics.widthPixels * 2) {
                        sample *= 2
                    }
                    val options = android.graphics.BitmapFactory.Options().apply {
                        inSampleSize = sample
                    }
                    android.graphics.BitmapFactory.decodeByteArray(
                        bytes, 0, bytes.size, options
                    )
                } catch (_: Exception) {
                    null
                }

                runOnUiThread {
                    if (selectedTab == 2 && imageView.parent != null && bitmap != null) {
                        imageView.setImageBitmap(bitmap)
                    }
                }
            }
        } else {
            val frame = object : android.widget.FrameLayout(this) {
                override fun onMeasure(
                    widthMeasureSpec: Int,
                    heightMeasureSpec: Int
                ) {
                    val width = android.view.View.MeasureSpec.getSize(widthMeasureSpec)
                    val height = (width * 16f / 9f).toInt()
                    val exactHeight = android.view.View.MeasureSpec.makeMeasureSpec(
                        height,
                        android.view.View.MeasureSpec.EXACTLY
                    )
                    super.onMeasure(widthMeasureSpec, exactHeight)
                }
            }.apply {
                layoutParams = LinearLayout.LayoutParams(-1, -2)
                setBackgroundColor(Color.BLACK)
            }

            val thumbnail = ImageView(this).apply {
                layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setBackgroundColor(Color.BLACK)
                contentDescription = "Aperçu vidéo : ${item.title}"
            }

            val playerView = androidx.media3.ui.PlayerView(this).apply {
                layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
                visibility = View.GONE
                useController = true
                resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
                setShutterBackgroundColor(Color.BLACK)
            }

            val play = label("▶  LIRE LA VIDÉO", 16f, yellow, true).apply {
                setPadding(dp(20), dp(12), dp(20), dp(12))
                gravity = Gravity.CENTER
                background = background(Color.argb(210, 0, 0, 0), 30)
                isClickable = true
                isFocusable = true
            }

            frame.addView(thumbnail)
            frame.addView(playerView)
            frame.addView(
                play,
                android.widget.FrameLayout.LayoutParams(-2, -2, Gravity.CENTER)
            )
            card.addView(frame)

            activeVideoPlayerViews.add(playerView)

            // Extraction de l'image d'aperçu en arrière-plan.
            thread {
                val retriever = android.media.MediaMetadataRetriever()
                val bitmap = try {
                    retriever.setDataSource(item.mediaUrl, HashMap<String, String>())
                    retriever.getFrameAtTime(
                        1_000_000L,
                        android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    )
                } catch (_: Exception) {
                    null
                } finally {
                    try { retriever.release() } catch (_: Exception) {}
                }

                runOnUiThread {
                    if (selectedTab == 2 && thumbnail.parent != null && bitmap != null) {
                        thumbnail.setImageBitmap(bitmap)
                    }
                }
            }

            play.setOnClickListener {
                play.isEnabled = false
                play.text = "CHARGEMENT DE LA VIDÉO..."

                var createdPlayer: androidx.media3.exoplayer.ExoPlayer? = null
                try {
                    val player = androidx.media3.exoplayer.ExoPlayer.Builder(this).build()
                    createdPlayer = player
                    activeVideoPlayers.add(player)

                    playerView.player = player
                    playerView.visibility = View.VISIBLE
                    thumbnail.visibility = View.GONE

                    player.addListener(
                        object : androidx.media3.common.Player.Listener {
                            override fun onPlaybackStateChanged(state: Int) {
                                if (state ==
                                    androidx.media3.common.Player.STATE_READY) {
                                    play.visibility = View.GONE
                                }
                            }

                            override fun onPlayerError(
                                error: androidx.media3.common.PlaybackException
                            ) {
                                playerView.player = null
                                playerView.visibility = View.GONE
                                thumbnail.visibility = View.VISIBLE
                                play.visibility = View.VISIBLE
                                play.text = "▶  RÉESSAYER LA VIDÉO"
                                play.isEnabled = true

                                activeVideoPlayers.remove(player)
                                player.release()

                                Toast.makeText(
                                    this@MainActivity,
                                    "Lecture impossible. Vérifiez la connexion ou le format vidéo.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    )

                    player.setMediaItem(
                        androidx.media3.common.MediaItem.fromUri(
                            Uri.parse(item.mediaUrl)
                        )
                    )
                    player.prepare()
                    player.playWhenReady = true

                } catch (_: Exception) {
                    createdPlayer?.let {
                        playerView.player = null
                        activeVideoPlayers.remove(it)
                        try { it.release() } catch (_: Exception) {}
                    }
                    play.visibility = View.VISIBLE
                    play.text = "▶  RÉESSAYER LA VIDÉO"
                    play.isEnabled = true
                    playerView.visibility = View.GONE
                    thumbnail.visibility = View.VISIBLE

                    Toast.makeText(
                        this,
                        "Impossible de lancer cette vidéo. Réessayez.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        val title = label(item.title, 16f, white, true)
        title.setPadding(0, dp(12), 0, dp(5))
        card.addView(title)

        if (item.description.isNotBlank()) {
            card.addView(label(item.description, 12f, muted))
        }

        if (item.category.isNotBlank()) {
            val category = label(item.category, 10f, yellow)
            category.setPadding(0, dp(8), 0, 0)
            card.addView(category)
        }

        addMediaDownloadButton(card, item)

        if (isVideo) {
            addVideoLikeControls(card, item)
        }

        parent.addView(
            card,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(14)
            }
        )
    }

    private fun addMediaDownloadButton(
        card: LinearLayout,
        item: AcademyMedia
    ) {
        val button = label("⬇  TÉLÉCHARGER", 14f, yellow, true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(12))
            background = background(palette.surface, 22, palette.border)
            isClickable = true
            isFocusable = true
            contentDescription = "Télécharger ${item.title}"
        }

        button.setOnClickListener {
            try {
                val mediaUrl = item.mediaUrl.trim()

                if (!SupabaseMedia.isGalleryMediaUrl(mediaUrl)) {
                    throw Exception("Téléchargement refusé : fichier public non reconnu.")
                }

                val extension = mediaUrl
                    .substringBefore('?')
                    .substringAfterLast('.')
                    .lowercase()

                val safeTitle = item.title
                    .replace(Regex("[^A-Za-z0-9._-]+"), "_")
                    .trim('_')
                    .take(60)
                    .ifBlank { "masia_media" }

                val safeId = item.id.replace(
                    Regex("[^A-Za-z0-9_-]"),
                    ""
                ).take(40)

                val fileName = "$safeTitle-$safeId.$extension"

                val manager = getSystemService(DOWNLOAD_SERVICE) as? DownloadManager
                    ?: throw Exception("Service de téléchargement indisponible.")

                val request = DownloadManager.Request(Uri.parse(mediaUrl)).apply {
                    setTitle("MASIA • $safeTitle")
                    setDescription("Téléchargement depuis MASIA ACADÉMIE KARA")
                    setNotificationVisibility(
                        DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                    )
                    setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS,
                        fileName
                    )
                    allowScanningByMediaScanner()
                    setAllowedOverMetered(true)
                    setAllowedOverRoaming(false)
                }

                manager.enqueue(request)

                Toast.makeText(
                    this,
                    "Téléchargement lancé. Suivez sa progression dans les notifications.",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    e.message ?: "Impossible de lancer le téléchargement.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        card.addView(
            button,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(12)
            }
        )
    }

    private fun addVideoLikeControls(
        card: LinearLayout,
        item: AcademyMedia
    ) {
        val likeButton = label(
            "♡  Chargement des likes...",
            14f,
            yellow,
            true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = background(palette.surface, 22, palette.border)
            isEnabled = false
            isClickable = true
            isFocusable = true
            contentDescription = "Aimer cette vidéo"
        }

        card.addView(
            likeButton,
            LinearLayout.LayoutParams(-2, -2).apply {
                topMargin = dp(12)
            }
        )

        var visitorId: String? = null

        thread {
            try {
                val id = SupabaseLikes.getVisitorId(this@MainActivity)
                val status = SupabaseLikes.getStatus(item.id, id)

                runOnUiThread {
                    if (likeButton.parent != null) {
                        visitorId = id
                        likeButton.text = if (status.liked) {
                            "♥  ${status.likeCount} J'aime"
                        } else {
                            "♡  ${status.likeCount} J'aime"
                        }
                        likeButton.isEnabled = true
                    }
                }
            } catch (_: Exception) {
                runOnUiThread {
                    if (likeButton.parent != null) {
                        likeButton.text = "♡  Likes indisponibles"
                        likeButton.isEnabled = false
                    }
                }
            }
        }

        likeButton.setOnClickListener {
            val id = visitorId
            if (id.isNullOrBlank()) return@setOnClickListener

            likeButton.isEnabled = false

            thread {
                try {
                    val status = SupabaseLikes.toggleLike(item.id, id)

                    runOnUiThread {
                        if (likeButton.parent != null) {
                            likeButton.text = if (status.liked) {
                                "♥  ${status.likeCount} J'aime"
                            } else {
                                "♡  ${status.likeCount} J'aime"
                            }
                            likeButton.isEnabled = true
                        }
                    }
                } catch (_: Exception) {
                    runOnUiThread {
                        if (likeButton.parent != null) {
                            likeButton.isEnabled = true
                        }
                        Toast.makeText(
                            this@MainActivity,
                            "Impossible d'enregistrer le like. Réessayez.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun friendlyLoadError(e: Exception, fallback: String): String {
        var cause: Throwable? = e
        while (cause != null) {
            if (
                cause is java.net.UnknownHostException ||
                cause is java.net.SocketTimeoutException ||
                cause is java.net.ConnectException ||
                cause is java.net.NoRouteToHostException
            ) {
                return "Connexion Internet indisponible. Vérifiez votre connexion puis réessayez."
            }
            cause = cause.cause
        }
        return fallback
    }

    private fun addRetryButton() {
        val retry = label("↻  RÉESSAYER", 13f, yellow, true).apply {
            setPadding(0, dp(12), 0, dp(16))
            isClickable = true
            isFocusable = true
        }
        content.addView(retry)
        retry.setOnClickListener {
            selectTab(selectedTab)
        }
    }


    private fun renderProfileSection(
        sectionTitle: String,
        table: String,
        isStaff: Boolean
    ) {
        addHeading(
            sectionTitle,
            if (isStaff) "Les membres de notre encadrement technique"
            else "Découvrez les joueurs de MASIA FC"
        )

        val status = label("Chargement des profils...", 12f, muted)
        content.addView(status)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(container)

        thread {
            try {
                val teamNames = HashMap<String, String>()

                if (!isStaff) {
                    val teams = SupabaseData.list(
                        table = "teams",
                        select = "id,name,category",
                        order = "name.asc"
                    )

                    for (i in 0 until teams.length()) {
                        val team = teams.getJSONObject(i)
                        val id = team.optString("id", "")
                        val name = team.optString("name", "")
                        val category = team.optString("category", "")

                        if (id.isNotBlank() && name.isNotBlank()) {
                            teamNames[id] = name +
                                if (category.isNotBlank() && category != "null") {
                                    " — $category"
                                } else {
                                    ""
                                }
                        }
                    }
                }

                val records = SupabaseData.list(
                    table = table,
                    order = "created_at.desc"
                )

                runOnUiThread {
                    if (container.parent == null) return@runOnUiThread

                    container.removeAllViews()

                    if (records.length() == 0) {
                        status.text = "Aucun profil disponible pour le moment."
                        return@runOnUiThread
                    }

                    status.text = "${records.length()} profil(s)"

                    for (i in 0 until records.length()) {
                        val item = records.getJSONObject(i)

                        fun value(key: String): String {
                            return item.optString(key, "")
                                .takeUnless { it == "null" }
                                ?.trim() ?: ""
                        }

                        val name = value("full_name").ifBlank {
                            if (isStaff) "Membre du staff" else "Joueur MASIA FC"
                        }

                        val imageUrl = value("photo_url")

                        val card = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(dp(12), dp(12), dp(12), dp(14))
                            background = GradientDrawable(
                                GradientDrawable.Orientation.TL_BR,
                                intArrayOf(palette.surface, palette.card)
                            ).apply {
                                cornerRadius = dp(20).toFloat()
                                setStroke(dp(1), palette.border)
                            }
                            elevation = dp(3).toFloat()
                        }

                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                        }

                        val imageFrame = FrameLayout(this).apply {
                            background = background(palette.surface, 15)
                            clipToOutline = true
                        }

                        val placeholder = label(
                            if (isStaff) "👤" else "⚽",
                            30f,
                            yellow,
                            true
                        ).apply {
                            gravity = Gravity.CENTER
                        }

                        imageFrame.addView(
                            placeholder,
                            FrameLayout.LayoutParams(-1, -1)
                        )

                        row.addView(
                            imageFrame,
                            LinearLayout.LayoutParams(dp(108), dp(132)).apply {
                                rightMargin = dp(12)
                            }
                        )

                        val details = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                        }

                        details.addView(
                            label(name, 16f, white, true).apply {
                                setLineSpacing(dp(2).toFloat(), 1f)
                            }
                        )

                        val separator = View(this).apply {
                            setBackgroundColor(yellow)
                        }

                        details.addView(
                            separator,
                            LinearLayout.LayoutParams(dp(30), dp(3)).apply {
                                topMargin = dp(7)
                                bottomMargin = dp(7)
                            }
                        )

                        fun addProfileDetail(caption: String, text: String) {
                            if (text.isBlank()) return

                            details.addView(
                                label(caption, 9f, yellow, true).apply {
                                    setPadding(0, dp(3), 0, 0)
                                }
                            )

                            details.addView(
                                label(text, 12f, white).apply {
                                    setLineSpacing(dp(2).toFloat(), 1f)
                                }
                            )
                        }

                        if (isStaff) {
                            addProfileDetail("FONCTION", value("role"))
                            addProfileDetail("CATÉGORIES ENCADRÉES", value("coached_categories"))
                            addProfileDetail("EXPÉRIENCE", value("experience"))
                        } else {
                            val jersey = value("jersey_number")
                            if (jersey.isNotBlank()) {
                                addProfileDetail("NUMÉRO", "#$jersey")
                            }

                            addProfileDetail("POSTE", value("position"))

                            val teamId = value("team_id")
                            addProfileDetail(
                                "ÉQUIPE",
                                teamNames[teamId] ?: ""
                            )

                            addProfileDetail("DATE DE NAISSANCE", value("birth_date"))

                            val height = value("height_cm")
                            addProfileDetail(
                                "TAILLE",
                                if (height.isNotBlank()) "$height cm" else ""
                            )
                        }

                        row.addView(
                            details,
                            LinearLayout.LayoutParams(0, -2, 1f)
                        )

                        card.addView(row)

                        val biography = if (isStaff) {
                            value("description")
                        } else {
                            value("bio")
                        }

                        if (biography.isNotBlank()) {
                            addProfileDetailToCard(
                                card,
                                if (isStaff) "PRÉSENTATION" else "BIOGRAPHIE",
                                biography
                            )
                        }

                        if (isStaff) {
                            addProfileDetailToCard(
                                card,
                                "DIPLÔMES ET QUALIFICATIONS",
                                value("qualifications")
                            )
                        }

                        container.addView(
                            card,
                            LinearLayout.LayoutParams(-1, -2).apply {
                                bottomMargin = dp(15)
                            }
                        )

                        card.setOnClickListener {
                            showProfileDetails(item, isStaff, teamNames)
                        }

                        if (imageUrl.startsWith("https://") ||
                            imageUrl.startsWith("http://")) {

                            val imageView = ImageView(this).apply {
                                layoutParams = FrameLayout.LayoutParams(-1, -1)
                                scaleType = ImageView.ScaleType.CENTER_CROP
                                contentDescription = name
                            }

                            thread {
                                val bitmap = try {
                                    val bytes = downloadImageBytes(imageUrl)

                                    val bounds = android.graphics.BitmapFactory.Options().apply {
                                        inJustDecodeBounds = true
                                    }

                                    android.graphics.BitmapFactory.decodeByteArray(
                                        bytes, 0, bytes.size, bounds
                                    )

                                    var sample = 1
                                    while (
                                        bounds.outWidth / sample >
                                        resources.displayMetrics.widthPixels * 2
                                    ) {
                                        sample *= 2
                                    }

                                    val options = android.graphics.BitmapFactory.Options().apply {
                                        inSampleSize = sample
                                    }

                                    android.graphics.BitmapFactory.decodeByteArray(
                                        bytes, 0, bytes.size, options
                                    )
                                } catch (_: Exception) {
                                    null
                                }

                                runOnUiThread {
                                    if (imageFrame.parent != null && bitmap != null) {
                                        imageFrame.removeAllViews()
                                        imageFrame.addView(
                                            imageView,
                                            FrameLayout.LayoutParams(-1, -1)
                                        )
                                        imageView.setImageBitmap(bitmap)
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = friendlyLoadError(
                        e,
                        "Impossible de charger les profils pour le moment."
                    )
                    addRetryButton()
                }
            }
        }
    }


    private fun showProfileDetails(
        item: org.json.JSONObject,
        isStaff: Boolean,
        teamNames: Map<String, String>
    ) {
        fun value(key: String): String =
            item.optString(key, "").takeUnless { it == "null" }?.trim() ?: ""

        val name = value("full_name").ifBlank {
            if (isStaff) "Membre du staff" else "Joueur MASIA FC"
        }

        val night = MasiaTheme.isNight(this)

        val glass = android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
            if (night) {
                intArrayOf(
                    Color.argb(238, 31, 34, 42),
                    Color.argb(246, 15, 17, 22)
                )
            } else {
                intArrayOf(
                    Color.argb(246, 255, 255, 255),
                    Color.argb(250, 239, 240, 237)
                )
            }
        ).apply {
            cornerRadius = dp(24).toFloat()
            setStroke(
                dp(1),
                if (night) Color.argb(115, 255, 255, 255)
                else Color.argb(150, 190, 155, 30)
            )
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(20))
            background = glass
        }

        layout.addView(
            label(
                if (isStaff) "MASIA FC  •  PROFIL STAFF"
                else "MASIA FC  •  PROFIL JOUEUR",
                11f,
                yellow,
                true
            ).apply {
                setPadding(0, 0, 0, dp(12))
            }
        )

        val photo = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = background(palette.surface, 20, palette.accent)
            clipToOutline = true
            contentDescription = "Photo de $name"
        }

        layout.addView(
            photo,
            LinearLayout.LayoutParams(-1, dp(245)).apply {
                bottomMargin = dp(18)
            }
        )

        layout.addView(
            label(name, 23f, white, true).apply {
                setPadding(0, 0, 0, dp(5))
            }
        )

        val subtitle = if (isStaff) value("role") else value("position")
        if (subtitle.isNotBlank()) {
            layout.addView(
                label(subtitle, 15f, yellow, true).apply {
                    setPadding(0, 0, 0, dp(12))
                }
            )
        }

        fun addInfo(title: String, contentValue: String) {
            if (contentValue.isBlank()) return

            val section = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(13), dp(11), dp(13), dp(12))
                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(
                        if (night) Color.argb(105, 255, 255, 255)
                        else Color.argb(155, 255, 255, 255)
                    )
                    cornerRadius = dp(15).toFloat()
                    setStroke(
                        dp(1),
                        if (night) Color.argb(45, 255, 255, 255)
                        else Color.argb(100, 180, 155, 70)
                    )
                }
            }

            section.addView(
                label(title, 10f, yellow, true).apply {
                    setPadding(0, 0, 0, dp(5))
                }
            )

            section.addView(
                label(contentValue, 14f, white).apply {
                    setLineSpacing(dp(3).toFloat(), 1f)
                }
            )

            layout.addView(
                section,
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(8)
                }
            )
        }

        if (isStaff) {
            addInfo("FONCTION", value("role"))
            addInfo("CATÉGORIES ENCADRÉES", value("coached_categories"))
            addInfo("EXPÉRIENCE", value("experience"))
            addInfo("PRÉSENTATION", value("description"))
            addInfo("DIPLÔMES ET QUALIFICATIONS", value("qualifications"))
        } else {
            val jersey = value("jersey_number")
            addInfo("NUMÉRO", if (jersey.isNotBlank()) "#$jersey" else "")
            addInfo("POSTE", value("position"))
            addInfo("ÉQUIPE", teamNames[value("team_id")] ?: "")
            addInfo("DATE DE NAISSANCE", value("birth_date"))

            val height = value("height_cm")
            addInfo("TAILLE", if (height.isNotBlank()) "$height cm" else "")
            addInfo("BIOGRAPHIE", value("bio"))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setPadding(dp(5), dp(5), dp(5), dp(5))
            setBackgroundColor(Color.TRANSPARENT)
            addView(layout)
        }

        val dialog = android.app.AlertDialog.Builder(this)
            .setView(scroll)
            .setPositiveButton("FERMER", null)
            .create()

        dialog.show()

        dialog.window?.let { window ->
            window.setBackgroundDrawable(
                android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
            )
            window.setDimAmount(0.32f)
            window.setLayout(
                (resources.displayMetrics.widthPixels * 0.93).toInt(),
                (resources.displayMetrics.heightPixels * 0.82).toInt()
            )

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                window.addFlags(
                    android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                )
                window.setBackgroundBlurRadius(dp(24))
            }
        }

        val imageUrl = value("photo_url")
        if (imageUrl.startsWith("https://") || imageUrl.startsWith("http://")) {
            thread {
                val bitmap = try {
                    val bytes = downloadImageBytes(imageUrl)
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } catch (_: Exception) {
                    null
                }

                runOnUiThread {
                    if (dialog.isShowing && bitmap != null) {
                        photo.setImageBitmap(bitmap)
                    }
                }
            }
        }
    }

    private fun addProfileDetailToCard(
        card: LinearLayout,
        caption: String,
        value: String
    ) {
        if (value.isBlank()) return

        val detail = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(10), 0, 0)
        }

        detail.addView(label(caption, 10f, yellow, true))
        detail.addView(
            label(value, 13f, white).apply {
                setLineSpacing(dp(2).toFloat(), 1f)
            }
        )

        card.addView(detail)
    }

    private fun renderTeams() {
        renderPublicSection(
            "NOS ÉQUIPES",
            "teams",
            listOf("category", "description")
        )

        renderProfileSection(
            "NOS JOUEURS",
            "players",
            false
        )

        renderProfileSection(
            "NOTRE STAFF TECHNIQUE",
            "staff",
            true
        )
    }


    private fun renderFaq() {
        addHeading("QUESTIONS FRÉQUENTES", "Les réponses aux questions sur MASIA FC")

        val status = label("Chargement des questions...", 12f, muted)
        content.addView(status)

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(container)

        thread {
            try {
                val records = SupabaseData.list(
                    table = "faq",
                    order = "ordre.asc,created_at.asc"
                )

                runOnUiThread {
                    if (container.parent == null) return@runOnUiThread

                    container.removeAllViews()

                    if (records.length() == 0) {
                        status.text = "Aucune question disponible pour le moment."
                        return@runOnUiThread
                    }

                    status.text = records.length().toString() + " question(s)"

                    for (i in 0 until records.length()) {
                        val item = records.getJSONObject(i)
                        val questionText = item.optString("question", "Question")
                        val answerText = item.optString("reponse", "")

                        val card = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(dp(14), dp(12), dp(14), dp(12))
                            setBackgroundColor(panel)
                        }

                        val question = label("＋  " + questionText, 14f, white, true)
                        val answer = label(answerText, 13f, muted)
                        answer.visibility = View.GONE

                        question.setOnClickListener {
                            val expanded = answer.visibility == View.VISIBLE
                            answer.visibility = if (expanded) View.GONE else View.VISIBLE
                            question.text = (if (expanded) "＋  " else "−  ") + questionText
                        }

                        card.addView(question)
                        card.addView(answer)

                        container.addView(
                            card,
                            LinearLayout.LayoutParams(-1, -2).apply {
                                bottomMargin = dp(9)
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = friendlyLoadError(e, "Impossible de charger la FAQ pour le moment.")
                    addRetryButton()
                }
            }
        }
    }

private fun renderMenu() {
        addHeading("MENU", "Informations et services de l'académie")

        addHeading("APPARENCE", "Choisissez le thème de l'application")
        addCard("🌙", "Sombre MASIA", "Noir, blanc et or") {
            MasiaTheme.setMode(this, MasiaTheme.DARK)
            recreate()
        }
        addCard("☀️", "Clair", "Interface lumineuse") {
            MasiaTheme.setMode(this, MasiaTheme.LIGHT)
            recreate()
        }
        addCard("⚙️", "Automatique", "Suit le thème de votre téléphone") {
            MasiaTheme.setMode(this, MasiaTheme.SYSTEM)
            recreate()
        }
        addCard("ℹ️", "À propos de MASIA FC", "Notre histoire, nos valeurs et notre mission") {
            selectTab(0)
        }
        addCard("👨‍🏫", "Staff technique", "Les responsables et éducateurs") {
            selectTab(3)
        }
        addCard("📍", "Nous trouver", "Kara, Togo") {
            openUrl("https://www.google.com/maps/search/?api=1&query=Kara+Togo")
        }
        addCard("☎️", "Contacter l'académie", "+228 70 59 25 29") {
            try {
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+22870592529")))
            } catch (_: Exception) {
                Toast.makeText(this, "Impossible d'ouvrir l'application Téléphone.", Toast.LENGTH_LONG).show()
            }
        }
        addCard("♪", "TikTok MASIA FC", "@masiafc2281") {
            openUrl("https://www.tiktok.com/@masiafc2281")
        }
        addCard("♪", "TikTok Popchakk2paris", "@popchakk2paris1") {
            openUrl("https://www.tiktok.com/@popchakk2paris1")
        }
        addCard("🔐", "Espace administrateur", "Accès réservé aux responsables de l'académie") {
            startActivity(Intent(this, AdminActivity::class.java))
        }
        addSpace(content, 12)
        content.addView(label(
            "MASIA FC • KARA – TOGO\n© 2018–2026 • Tous droits réservés",
            11f, muted
        ).apply { gravity = Gravity.CENTER })
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "Impossible d'ouvrir ce lien sur cet appareil.",
                Toast.LENGTH_LONG
            ).show()
        }
    }


    private fun stopActiveVideos() {
        activeVideoPlayerViews.toList().forEach { view ->
            try {
                view.player = null
                view.visibility = View.GONE
            } catch (_: Exception) {}
        }
        activeVideoPlayerViews.clear()

        activeVideoPlayers.toList().forEach { player ->
            try {
                player.release()
            } catch (_: Exception) {}
        }
        activeVideoPlayers.clear()
    }


        private fun selectTab(index: Int) {
        if (mandatoryUpdate) return

        stopActiveVideos()
        selectedTab = index
        renderPage()
    }

    private fun renderNavigation() {
        navigation.removeAllViews()

        tabNames.forEachIndexed { index, name ->
            val active = index == selectedTab
            val activeColor = if (MasiaTheme.isNight(this@MainActivity))
                yellow
            else
                Color.rgb(115, 86, 0)

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(9), dp(3), dp(8))
                background = if (active) {
                    background(
                        if (MasiaTheme.isNight(this@MainActivity))
                            Color.rgb(65, 55, 24)
                        else
                            Color.rgb(255, 244, 196),
                        16
                    )
                } else {
                    background(Color.TRANSPARENT, 16)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { selectTab(index) }
            }

            item.addView(label(
                tabIcons[index],
                if (active) 23f else 21f,
                if (active) activeColor else muted,
                true
            ).apply { gravity = Gravity.CENTER })

            item.addView(label(
                name,
                9f,
                if (active) activeColor else muted,
                active
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, 0)
            })

            navigation.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
        }
    }

    private fun renderPage() {
        if (mandatoryUpdate) {
            showMandatoryUpdateScreen()
            return
        }

        content.removeAllViews()
        addHeader()

        when (selectedTab) {
            0 -> renderHome()
            1 -> renderPalmares()
            2 -> renderMedia()
            3 -> renderTeams()
            4 -> renderMenu()
        }

        renderNavigation()
    }


    private fun checkForMandatoryUpdate() {
        content.removeAllViews()
        navigation.visibility = View.GONE

        content.addView(
            label("VÉRIFICATION DES MISES À JOUR", 18f, yellow, true)
        )
        addSpace(content, 12)
        content.addView(label("Connexion au serveur officiel...", 14f, muted))

        thread {
            try {
                val connection = java.net.URL(
                    "https://api.github.com/repos/Scherifyaya/MASIA-ACADEMIE-KARA/releases/latest"
                ).openConnection() as java.net.HttpURLConnection

                connection.connectTimeout = 10000
                connection.readTimeout = 10000
                connection.setRequestProperty("Accept", "application/vnd.github+json")
                connection.setRequestProperty("User-Agent", "MASIA-ACADEMIE-KARA-Android")

                val response = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()

                val release = org.json.JSONObject(response)
                val body = release.optString("body", "")
                val remoteCode = Regex(
                    """versionCode\s*:\s*(\d+)""",
                    RegexOption.IGNORE_CASE
                ).find(body)?.groupValues?.get(1)?.toLongOrNull()
                    ?: throw Exception("Numéro de version absent de la Release")

                val assets = release.getJSONArray("assets")
                var apkUrl: String? = null

                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url")
                        break
                    }
                }

                val localCode = if (android.os.Build.VERSION.SDK_INT >= 28) {
                    packageManager.getPackageInfo(packageName, 0).longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    packageManager.getPackageInfo(packageName, 0).versionCode.toLong()
                }

                val finalApkUrl = apkUrl?.takeIf { it.isNotBlank() }
                    ?: throw Exception("APK absent de la dernière Release")

                runOnUiThread {
                    if (remoteCode > localCode) {
                        mandatoryUpdate = true
                        updateVersionName = release.optString("tag_name", "Nouvelle version")
                        updateApkUrl = finalApkUrl
                    } else {
                        mandatoryUpdate = false
                        navigation.visibility = View.VISIBLE
                    }
                    renderPage()
                }
            } catch (_: Exception) {
                runOnUiThread {
                    mandatoryUpdate = false
                    navigation.visibility = View.VISIBLE
                    renderPage()
                }
            }
        }
    }

    private fun showMandatoryUpdateScreen() {
        content.removeAllViews()
        navigation.visibility = View.GONE

        addSpace(content, 35)
        content.addView(
            label("MISE À JOUR OBLIGATOIRE", 23f, yellow, true)
        )
        addSpace(content, 18)
        content.addView(
            label("Une nouvelle version de MASIA ACADÉMIE KARA est disponible.", 16f, white, true)
        )
        addSpace(content, 12)
        content.addView(label("Version disponible : $updateVersionName", 14f, muted))
        addSpace(content, 12)
        content.addView(
            label(
                "Pour continuer à utiliser l'application, veuillez télécharger et installer cette mise à jour.",
                14f,
                white
            )
        )
        addSpace(content, 25)

        val updateButton = Button(this).apply {
            text = "TÉLÉCHARGER LA MISE À JOUR"
            setTextColor(Color.BLACK)
            setBackgroundColor(yellow)
            isAllCaps = false
            setOnClickListener {
                try {
                    startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(updateApkUrl))
                    )
                } catch (_: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        "Impossible d'ouvrir le téléchargement.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        content.addView(
            updateButton,
            LinearLayout.LayoutParams(-1, dp(55))
        )

        addSpace(content, 15)
        content.addView(
            label("Après le téléchargement, ouvrez le fichier APK et confirmez son installation.", 12f, muted)
        )
    }

    override fun onPause() {
        stopActiveVideos()
        super.onPause()
    }

    override fun onDestroy() {
        stopActiveVideos()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MasiaTheme.applySystemBars(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(4), dp(10), dp(4), dp(22))
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        navigation = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(4), dp(5), dp(4))
            background = background(palette.navigation, 24, palette.border)
            elevation = dp(8).toFloat()
        }

        root.addView(
            navigation,
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(5)
                bottomMargin = dp(5)
            }
        )

        setContentView(root)
        checkForMandatoryUpdate()
    }
}
