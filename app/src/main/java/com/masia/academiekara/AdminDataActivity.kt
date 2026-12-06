package com.masia.academiekara

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import kotlin.concurrent.thread

class AdminDataActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var token: String
    private lateinit var module: String
    private var currentId: String? = null
    private var isSaving = false
    private var isImageUploading = false
    private var isDeleting = false
    private var imageFieldIndex: Int = -1
    private var newsFormImagePreview: ImageView? = null
    private val pendingImageUrls = mutableSetOf<String>()
    private val fields = mutableListOf<EditText>()
    private val checks = mutableMapOf<Int, CheckBox>()

    private val palette get() = MasiaTheme.colors(this)
    private val yellow get() = palette.accent
    private val white get() = palette.text
    private val muted get() = palette.muted
    private val panel get() = palette.card

    private data class Field(val key: String, val label: String, val type: String = "text")

    private fun config(): List<Field> = when (module) {
        "news" -> listOf(Field("title","Titre"),Field("content","Contenu"),Field("image_url","URL image"),Field("category","Catégorie"),Field("published","Publié","bool"))
        "teams" -> listOf(Field("name","Nom équipe"),Field("category","Catégorie"),Field("description","Description"),Field("photo_url","URL photo"))
        "players" -> listOf(
            Field("full_name","Nom complet"),
            Field("team_id","Équipe"),
            Field("jersey_number","Numéro","number"),
            Field("position","Poste"),
            Field("photo_url","URL photo"),
            Field("birth_date","Date de naissance"),
            Field("height_cm","Taille en centimètres","number"),
            Field("bio","Biographie")
        )
        "trophies" -> listOf(Field("title","Titre"),Field("competition","Compétition"),Field("year","Année","number"),Field("description","Description"),Field("photo_url","URL photo"))
        "staff" -> listOf(
            Field("full_name","Nom complet"),
            Field("role","Fonction"),
            Field("description","Description"),
            Field("photo_url","URL photo"),
            Field("coached_categories","Catégories encadrées (ex : U10, U13, U15)"),
            Field("experience","Expérience"),
            Field("qualifications","Diplômes et qualifications")
        )
        "links" -> listOf(Field("title","Titre"),Field("url","Adresse URL"),Field("description","Description"))
        "matches" -> listOf(Field("home_team","Équipe domicile"),Field("away_team","Équipe visiteuse"),Field("competition","Compétition"),Field("match_date","Date ISO 8601"),Field("venue","Stade"),Field("status","UPCOMING / LIVE / COMPLETED / CANCELLED"),Field("home_score","Score domicile","number"),Field("away_score","Score visiteur","number"),Field("summary","Résumé"),Field("published","Publié","bool"))
        "events" -> listOf(Field("title","Titre"),Field("description","Description"),Field("event_date","Date ISO 8601"),Field("location","Lieu"),Field("image_url","URL image"),Field("published","Publié","bool"))
        "faq" -> listOf(
            Field("question", "Question"),
            Field("reponse", "Réponse"),
            Field("ordre", "Ordre d'affichage", "number")
        )
        "academy_info" -> listOf(
            Field("name", "Nom de l'académie"),
            Field("location", "Localisation"),
            Field("founded_year", "Année de fondation", "number"),
            Field("phone", "Téléphone"),
            Field("tiktok", "Compte TikTok")
        )
        else -> emptyList()
    }

    private fun tableName(): String = module

    private fun labelView(value: String, size: Float = 15f): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(white)
            setPadding(0, dp(8), 0, dp(8))
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()


    private fun addNewsCard(item: JSONObject, id: String, title: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(palette.card)
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), palette.border)
            }
            elevation = dp(4).toFloat()
        }

        val metadata = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val category = item.optString("category")
            .takeUnless { it.isBlank() || it == "null" } ?: "ACTUALITÉ"

        val categoryView = TextView(this).apply {
            text = category.uppercase()
            textSize = 11f
            setTextColor(palette.accentText)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = GradientDrawable().apply {
                setColor(yellow)
                cornerRadius = dp(20).toFloat()
            }
        }

        val published = item.optBoolean("published", true)
        val statusView = TextView(this).apply {
            text = if (published) "● PUBLIÉE" else "● MASQUÉE"
            textSize = 11f
            setTextColor(if (published) yellow else palette.error)
            setPadding(dp(9), dp(6), dp(9), dp(6))
        }

        metadata.addView(categoryView)
        metadata.addView(statusView)
        card.addView(metadata)

        val imageUrl = item.optString("image_url")
        if (imageUrl.startsWith("https://") || imageUrl.startsWith("http://")) {
            val preview = ImageView(this).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                setBackgroundColor(palette.surface)
            }
            card.addView(preview, LinearLayout.LayoutParams(-1, dp(175)).apply {
                topMargin = dp(12)
            })
            loadNewsPreview(imageUrl, preview)
        }

        card.addView(TextView(this).apply {
            text = title
            textSize = 19f
            setTextColor(white)
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, dp(13), 0, dp(7))
        })

        val content = item.optString("content")
        if (content.isNotBlank() && content != "null") {
            val previewText = if (content.length > 220) {
                content.take(220).trimEnd() + "…"
            } else {
                content
            }

            card.addView(TextView(this).apply {
                text = previewText
                textSize = 14f
                setTextColor(muted)
                setLineSpacing(dp(3).toFloat(), 1f)
                setPadding(0, 0, 0, dp(12))
            })
        }

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val edit = Button(this).apply {
            text = "MODIFIER"
            isAllCaps = false
            setTextColor(palette.accentText)
            background = GradientDrawable().apply {
                setColor(yellow)
                cornerRadius = dp(11).toFloat()
            }
            setOnClickListener { showForm(item) }
        }

        val delete = Button(this).apply {
            text = "SUPPRIMER"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                setColor(palette.error)
                cornerRadius = dp(11).toFloat()
            }
            setOnClickListener { confirmDelete(id) }
        }

        actions.addView(edit, LinearLayout.LayoutParams(0, dp(46), 1f).apply {
            marginEnd = dp(6)
        })
        actions.addView(delete, LinearLayout.LayoutParams(0, dp(46), 1f).apply {
            marginStart = dp(6)
        })

        card.addView(actions)
        root.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(14)
        })
    }

    private fun loadNewsPreview(url: String, target: ImageView) {
        thread {
            var connection: java.net.HttpURLConnection? = null
            try {
                connection = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 15000
                    instanceFollowRedirects = true
                    connect()
                }

                if (connection.responseCode in 200..299 &&
                    (connection.contentLength <= 0 || connection.contentLength <= 5 * 1024 * 1024)
                ) {
                    val bitmap = connection.inputStream.use {
                        android.graphics.BitmapFactory.decodeStream(it)
                    }

                    runOnUiThread {
                        if (bitmap != null && !isFinishing && target.parent != null) {
                            target.setImageBitmap(bitmap)
                        }
                    }
                }
            } catch (_: Exception) {
                // Une image indisponible ne bloque pas l'affichage des actualités.
            } finally {
                connection?.disconnect()
            }
        }
    }

    private fun button(title: String, action: () -> Unit) {
        val b = Button(this)
        b.text = title
        b.setTextColor(palette.accentText)
        b.setBackgroundColor(yellow)
        b.setOnClickListener { action() }
        root.addView(b, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(7)
            bottomMargin = dp(7)
        })
    }

    private fun prepare(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(25))
            setBackgroundColor(palette.background)
        }
        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
        root.addView(labelView("MASIA ACADÉMIE KARA", 21f))
        root.addView(labelView(title, 17f).apply { setTextColor(yellow) })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MasiaTheme.applySystemBars(this)
        module = intent.getStringExtra("module") ?: ""
        token = intent.getStringExtra("access_token") ?: ""
        if (token.isBlank() || config().isEmpty()) {
            finish()
            return
        }

        prepare("VÉRIFICATION DE LA SESSION")
        root.addView(labelView("Vérification des autorisations..."))

        thread {
            try {
                SupabaseAuth.verifyAdmin(token)

                runOnUiThread {
                    if (!isFinishing) {
                        showList()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing) {
                        Toast.makeText(
                            this,
                            e.message ?: "Session invalide. Reconnecte-toi.",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    }
                }
            }
        }
    }

    private fun showList() {
        if (module == "academy_info") {
            prepare("INFORMATIONS GÉNÉRALES DE MASIA FC")
            val loading = labelView("Chargement des informations...")
            root.addView(loading)

            thread {
                try {
                    val records = SupabaseData.list(
                        table = "academy_info",
                        filters = mapOf("id" to "eq.1"),
                        accessToken = token
                    )

                    runOnUiThread {
                        if (records.length() > 0) {
                            showForm(records.getJSONObject(0))
                        } else {
                            loading.text = "Aucune fiche trouvée dans Supabase."
                            button("RETOUR") { finish() }
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        loading.text = "Erreur : " + (e.message ?: "chargement impossible")
                        button("RETOUR") { finish() }
                    }
                }
            }
            return
        }

        prepare("GESTION : " + module.uppercase())
        button("+ AJOUTER") { showForm(null) }
        root.addView(labelView("Enregistrements", 17f).apply { setTextColor(yellow) })

        val loading = labelView("Chargement...")
        root.addView(loading)

        thread {
            try {
                val records = SupabaseData.list(
                    tableName(),
                    order = if (module == "faq") "ordre.asc,created_at.asc" else "created_at.desc",
                    accessToken = token
                )
                runOnUiThread {
                    root.removeView(loading)
                    if (records.length() == 0) {
                        root.addView(labelView("Aucun enregistrement pour le moment."))
                    }
                    for (i in 0 until records.length()) {
                        val item = records.getJSONObject(i)
                        val id = item.optString("id")
                        val title = item.optString(
                            "question",
                            item.optString("title", item.optString("name", item.optString("full_name", "Élément")))
                        )

                        if (module == "news") {
                            addNewsCard(item, id, title)
                        } else {
                            val card = LinearLayout(this).apply {
                                orientation = LinearLayout.VERTICAL
                                setPadding(dp(13), dp(10), dp(13), dp(10))
                                setBackgroundColor(panel)
                            }
                            card.addView(labelView(title, 16f))
                            val actions = LinearLayout(this).apply {
                                orientation = LinearLayout.HORIZONTAL
                            }
                            val edit = Button(this).apply {
                                text = "MODIFIER"
                                isAllCaps = false
                                setTextColor(palette.text)
                                background = GradientDrawable().apply {
                                    setColor(palette.surface)
                                    cornerRadius = dp(10).toFloat()
                                    setStroke(dp(1), palette.border)
                                }
                                setOnClickListener { showForm(item) }
                            }
                            val delete = Button(this).apply {
                                text = "SUPPRIMER"
                                isAllCaps = false
                                setTextColor(Color.WHITE)
                                background = GradientDrawable().apply {
                                    setColor(palette.error)
                                    cornerRadius = dp(10).toFloat()
                                }
                                setOnClickListener { confirmDelete(id) }
                            }
                            actions.addView(edit, LinearLayout.LayoutParams(0, -2, 1f))
                            actions.addView(delete, LinearLayout.LayoutParams(0, -2, 1f))
                            card.addView(actions)
                            root.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                                bottomMargin = dp(10)
                            })
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    loading.text = "Erreur : " + (e.message ?: "chargement impossible")
                }
            }
        }

        button("RETOUR") { finish() }
    }

    private fun showForm(existing: JSONObject?) {
        if (module == "news") {
            showNewsForm(existing)
            return
        }

        currentId = existing?.optString("id")
        fields.clear()
        checks.clear()
        newsFormImagePreview = null
        prepare(if (existing == null) "NOUVELLE FICHE" else "MODIFIER LA FICHE")

        config().forEachIndexed { index, field ->
            root.addView(labelView(field.label, 13f))
            if (field.type == "bool") {
                val check = CheckBox(this).apply {
                    text = "Publier cet élément"
                    setTextColor(white)
                    isChecked = existing?.optBoolean(field.key, true) ?: true
                }
                checks[index] = check
                root.addView(check)
                fields.add(EditText(this))
            } else {
                val input = EditText(this).apply {
                    setTextColor(white)
                    setHintTextColor(muted)
                    hint = field.label
                    setPadding(dp(12), dp(12), dp(12), dp(12))
                    background = GradientDrawable().apply {
                        setColor(palette.surface)
                        cornerRadius = dp(11).toFloat()
                        setStroke(dp(1), palette.border)
                    }
                    setSingleLine(
                        field.key != "content" &&
                        field.key != "description" &&
                        field.key != "summary" &&
                        field.key != "reponse" &&
                        field.key != "bio" &&
                        field.key != "experience" &&
                        field.key != "qualifications"
                    )
                    if (field.type == "number") inputType = 2
                    setText(existing?.optString(field.key)?.takeUnless { it == "null" } ?: "")
                }
                if (field.key == "team_id") {
                    input.hint = "Choisis une équipe ci-dessous"
                    input.isFocusable = false
                    input.isClickable = false
                }

                fields.add(input)
                root.addView(input, LinearLayout.LayoutParams(-1, -2))

                if (field.key == "team_id") {
                    button("CHOISIR UNE ÉQUIPE") {
                        thread {
                            try {
                                val teams = SupabaseData.list(
                                    table = "teams",
                                    select = "id,name,category",
                                    order = "name.asc",
                                    accessToken = token
                                )
                                runOnUiThread {
                                    if (teams.length() == 0) {
                                        Toast.makeText(this, "Aucune équipe enregistrée.", Toast.LENGTH_LONG).show()
                                    } else {
                                        val labels = Array(teams.length()) { i ->
                                            val team = teams.getJSONObject(i)
                                            val category = team.optString("category")
                                            team.optString("name") +
                                                if (category.isNotBlank() && category != "null") " — $category" else ""
                                        }
                                        AlertDialog.Builder(this)
                                            .setTitle("SÉLECTIONNER UNE ÉQUIPE")
                                            .setItems(labels) { _, which ->
                                                fields[index].setText(teams.getJSONObject(which).optString("id"))
                                                Toast.makeText(this, "Équipe sélectionnée.", Toast.LENGTH_SHORT).show()
                                            }
                                            .setNegativeButton("ANNULER", null)
                                            .show()
                                    }
                                }
                            } catch (e: Exception) {
                                runOnUiThread {
                                    Toast.makeText(this, "Erreur : " + (e.message ?: "chargement impossible"), Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                }

                if (field.key == "image_url" || field.key == "photo_url") {
                    button("CHOISIR UNE PHOTO") {
                        if (isImageUploading) {
                            Toast.makeText(this, "Attends la fin de l'envoi de la photo.", Toast.LENGTH_SHORT).show()
                        } else {
                            imageFieldIndex = index
                            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "image/*"
                                addCategory(Intent.CATEGORY_OPENABLE)
                            }
                            startActivityForResult(intent, 2001)
                        }
                    }
                }
            }
        }

        button("ENREGISTRER") { saveRecord() }
        button(if (module == "academy_info") "RETOUR AU TABLEAU DE BORD" else "ANNULER") {
            if (isImageUploading) {
                Toast.makeText(this, "Attends la fin de l'envoi de la photo.", Toast.LENGTH_SHORT).show()
            } else {
                cleanupPendingImages()
                if (module == "academy_info") finish() else showList()
            }
        }
    }

    private fun showNewsForm(existing: JSONObject?) {
        currentId = existing?.optString("id")
        fields.clear()
        checks.clear()
        newsFormImagePreview = null

        prepare(if (existing == null) "NOUVELLE ACTUALITÉ" else "MODIFIER L'ACTUALITÉ")

        root.addView(TextView(this).apply {
            text = if (existing == null) {
                "Rédige une nouvelle actualité de l'académie."
            } else {
                "Modifie les informations de cette publication."
            }
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(4), 0, dp(14))
        })

        val formCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(15), dp(15), dp(15), dp(15))
            background = GradientDrawable().apply {
                setColor(palette.card)
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), palette.border)
            }
            elevation = dp(3).toFloat()
        }
        root.addView(formCard, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(14)
        })

        config().forEachIndexed { index, field ->
            if (field.type == "bool") {
                val check = CheckBox(this).apply {
                    text = "Publication visible par le public"
                    textSize = 14f
                    setTextColor(white)
                    buttonTintList = android.content.res.ColorStateList.valueOf(yellow)
                    isChecked = existing?.optBoolean(field.key, true) ?: true
                    setPadding(0, dp(8), 0, dp(8))
                }
                checks[index] = check
                formCard.addView(check)
                fields.add(EditText(this))
            } else {
                val hintText = when (field.key) {
                    "title" -> "Saisis le titre de l'actualité"
                    "content" -> "Écris le contenu de l'actualité ici..."
                    "image_url" -> "URL de la photo (ou utilise le bouton ci-dessous)"
                    "category" -> "Ex. : Vie du club, Compétition, Formation"
                    else -> field.label
                }

                formCard.addView(TextView(this).apply {
                    text = field.label.uppercase()
                    textSize = 11f
                    setTextColor(yellow)
                    setPadding(0, dp(9), 0, dp(7))
                })

                val input = EditText(this).apply {
                    setTextColor(white)
                    setHintTextColor(muted)
                    hint = hintText
                    textSize = 15f
                    setPadding(dp(13), dp(12), dp(13), dp(12))
                    background = GradientDrawable().apply {
                        setColor(palette.surface)
                        cornerRadius = dp(12).toFloat()
                        setStroke(dp(1), palette.border)
                    }
                    if (field.key == "content") {
                        setSingleLine(false)
                        minLines = 6
                        gravity = Gravity.TOP or Gravity.START
                        inputType = android.text.InputType.TYPE_CLASS_TEXT or
                            android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                            android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                    } else {
                        setSingleLine(true)
                        if (field.key == "title") {
                            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                                android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                        }
                    }
                    setText(existing?.optString(field.key)?.takeUnless { it == "null" } ?: "")
                }

                fields.add(input)
                formCard.addView(input, LinearLayout.LayoutParams(-1, -2))

                if (field.key == "image_url") {
                    val preview = ImageView(this).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setBackgroundColor(palette.surface)
                        contentDescription = "Aperçu de la photo de l'actualité"
                    }
                    newsFormImagePreview = preview
                    formCard.addView(preview, LinearLayout.LayoutParams(-1, dp(175)).apply {
                        topMargin = dp(12)
                    })

                    val currentUrl = input.text.toString().trim()
                    if (currentUrl.startsWith("https://") || currentUrl.startsWith("http://")) {
                        loadNewsPreview(currentUrl, preview)
                    }

                    button("CHOISIR UNE PHOTO") {
                        if (isImageUploading) {
                            Toast.makeText(this, "Attends la fin de l'envoi de la photo.", Toast.LENGTH_SHORT).show()
                        } else {
                            imageFieldIndex = index
                            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "image/*"
                                addCategory(Intent.CATEGORY_OPENABLE)
                            }
                            startActivityForResult(intent, 2001)
                        }
                    }
                }
            }
        }

        button("ENREGISTRER L'ACTUALITÉ") { saveRecord() }
        button("ANNULER") {
            if (isImageUploading) {
                Toast.makeText(this, "Attends la fin de l'envoi de la photo.", Toast.LENGTH_SHORT).show()
            } else {
                cleanupPendingImages()
                newsFormImagePreview = null
                showList()
            }
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 2001 && resultCode == Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val index = imageFieldIndex
            if (index !in fields.indices) return

            if (isImageUploading) return
            isImageUploading = true
            Toast.makeText(this, "Envoi de la photo...", Toast.LENGTH_SHORT).show()

            thread {
                try {
                    val url = SupabaseMedia.uploadImage(this, uri, token)
                    runOnUiThread {
                        isImageUploading = false
                        pendingImageUrls.add(url)
                        fields[index].setText(url)
                        if (module == "news" && index == 2) {
                            newsFormImagePreview?.let { preview ->
                                loadNewsPreview(url, preview)
                            }
                        }
                        Toast.makeText(this, "Photo envoyée avec succès !", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        isImageUploading = false
                        Toast.makeText(this, "Erreur photo : " + (e.message ?: "inconnue"), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun saveRecord() {
        if (isImageUploading) {
            Toast.makeText(this, "Attends la fin de l'envoi de la photo.", Toast.LENGTH_SHORT).show()
            return
        }
        if (isSaving) return
        val values = JSONObject()
        val definitions = config()

        val required = when (module) {
            "news" -> listOf("title")
            "teams" -> listOf("name", "category")
            "players" -> listOf("full_name", "team_id")
            "trophies" -> listOf("title")
            "staff" -> listOf("full_name", "role")
            "links" -> listOf("title", "url")
            "matches" -> listOf("home_team", "away_team", "match_date")
            "events" -> listOf("title", "event_date")
            "academy_info" -> listOf("name", "location", "phone")
            "faq" -> listOf("question", "reponse", "ordre")
            else -> emptyList()
        }

        for (index in definitions.indices) {
            val field = definitions[index]

            if (field.type == "bool") {
                values.put(field.key, checks[index]?.isChecked ?: false)
                continue
            }

            val value = fields[index].text.toString().trim()

            if (field.key in required && value.isBlank()) {
                Toast.makeText(
                    this,
                    "Le champ " + field.label + " est obligatoire.",
                    Toast.LENGTH_LONG
                ).show()
                return
            }

            if (value.isBlank()) {
                values.put(field.key, JSONObject.NULL)
                continue
            }

            if (field.key == "url" || field.key == "image_url" || field.key == "photo_url") {
                val address = Uri.parse(value)
                if (address.scheme?.lowercase() !in listOf("http", "https") ||
                    address.host.isNullOrBlank()
                ) {
                    Toast.makeText(
                        this,
                        "Adresse invalide : utilise une URL http:// ou https:// valide.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            }

            if (field.type == "number") {
                val number = value.toIntOrNull()
                if (number == null || number < 0) {
                    Toast.makeText(
                        this,
                        field.label + " : entre un nombre entier positif.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
                if (field.key == "height_cm" && number !in 50..250) {
                    Toast.makeText(
                        this,
                        "La taille doit être comprise entre 50 et 250 cm.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
                values.put(field.key, number)
                continue
            }

            if (field.key == "birth_date") {
                val birthFormat = java.text.SimpleDateFormat(
                    "yyyy-MM-dd",
                    java.util.Locale.US
                )
                birthFormat.isLenient = false
                val birthPosition = java.text.ParsePosition(0)
                val parsedBirth = birthFormat.parse(value, birthPosition)

                if (parsedBirth == null || birthPosition.index != value.length) {
                    Toast.makeText(
                        this,
                        "Date de naissance invalide. Format attendu : AAAA-MM-JJ.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            }

            if (field.key == "match_date" || field.key == "event_date") {
                val dateFormat = java.text.SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm:ssXXX",
                    java.util.Locale.US
                )
                dateFormat.isLenient = false
                val position = java.text.ParsePosition(0)
                val parsedDate = dateFormat.parse(value, position)
                if (parsedDate == null || position.index != value.length) {
                    Toast.makeText(
                        this,
                        "Date invalide. Exemple : 2026-12-04T15:30:00Z",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }
            }

            values.put(field.key, value)
        }

        if (module == "matches") {
            var status = values.optString("status", "UPCOMING")
            if (status.isBlank() || status == "null") status = "UPCOMING"
            status = status.uppercase()

            val allowed = listOf("UPCOMING", "LIVE", "COMPLETED", "CANCELLED")
            if (status !in allowed) {
                Toast.makeText(
                    this,
                    "Statut invalide : UPCOMING, LIVE, COMPLETED ou CANCELLED.",
                    Toast.LENGTH_LONG
                ).show()
                return
            }
            values.put("status", status)
        }

        val id = currentId
        isSaving = true
        Toast.makeText(this, "Enregistrement...", Toast.LENGTH_SHORT).show()

        thread {
            try {
                if (id.isNullOrBlank() || id == "null") {
                    SupabaseData.insert(tableName(), values, token)
                } else {
                    SupabaseData.update(tableName(), id, values, token)
                }

                runOnUiThread {
                    isSaving = false
                    cleanupPendingImages(keepCurrent = true)
                    Toast.makeText(
                        this,
                        "Enregistrement réussi",
                        Toast.LENGTH_LONG
                    ).show()
                    showList()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    isSaving = false
                    Toast.makeText(
                        this,
                        e.message ?: "Erreur d'enregistrement",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun cleanupPendingImages(keepCurrent: Boolean = false) {
        val currentUrls = if (keepCurrent) {
            fields.map { it.text.toString().trim() }.toSet()
        } else {
            emptySet()
        }

        val urls = pendingImageUrls.filterNot { it in currentUrls }
        pendingImageUrls.clear()

        if (urls.isEmpty()) return

        thread {
            urls.forEach { url ->
                try {
                    SupabaseMedia.deleteUploadedImage(url, token)
                } catch (_: Exception) {
                    // Ne pas interrompre le formulaire si le nettoyage échoue.
                }
            }
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (isImageUploading) {
            Toast.makeText(this, "Attends la fin de l'envoi de la photo.", Toast.LENGTH_SHORT).show()
            return
        }
        if (isSaving) {
            Toast.makeText(this, "Enregistrement en cours, patiente un instant.", Toast.LENGTH_SHORT).show()
            return
        }
        cleanupPendingImages()
        super.onBackPressed()
    }

    private fun confirmDelete(id: String) {
        if (isDeleting) return

        android.app.AlertDialog.Builder(this)
            .setTitle("Supprimer")
            .setMessage("Confirmer la suppression de cet élément ?")
            .setNegativeButton("ANNULER", null)
            .setPositiveButton("SUPPRIMER") { _, _ ->
                if (isDeleting) return@setPositiveButton
                isDeleting = true

                thread {
                    try {
                        SupabaseData.delete(tableName(), id, token)
                        runOnUiThread {
                            isDeleting = false
                            Toast.makeText(this, "Suppression réussie", Toast.LENGTH_SHORT).show()
                            showList()
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            isDeleting = false
                            Toast.makeText(this, e.message ?: "Erreur", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
            .show()
    }
}
