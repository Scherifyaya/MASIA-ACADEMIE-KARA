package com.masia.academiekara

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.text.method.HideReturnsTransformationMethod
import android.view.Gravity
import android.view.View
import android.widget.*
import kotlin.concurrent.thread

class AdminActivity : Activity() {

    private val palette get() = MasiaTheme.colors(this)
    private val yellow get() = palette.accent
    private val black get() = palette.background
    private val panel get() = palette.card
    private val white get() = palette.text
    private val muted get() = palette.muted

    private var session: SupabaseAuth.Session? = null
    private lateinit var page: LinearLayout
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var statusText: TextView
    private lateinit var loginButton: Button
    private var selectedMediaUri: Uri? = null
    private var selectedMediaType: String = "PHOTO"
    private var isMediaUploading = false
    private lateinit var mediaTitleInput: EditText
    private lateinit var mediaDescriptionInput: EditText
    private lateinit var mediaStatusText: TextView


    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    }

    private fun space(height: Int) {
        page.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun addButton(
        title: String,
        action: () -> Unit
    ): Button {
        val button = Button(this).apply {
            text = title
            textSize = 14f
            isAllCaps = false
            setTextColor(palette.accentText)
            typeface = Typeface.DEFAULT_BOLD
            background = shape(yellow, 15)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setOnClickListener { action() }
        }

        page.addView(button, LinearLayout.LayoutParams(-1, dp(53)).apply {
            bottomMargin = dp(12)
        })

        return button
    }

    private fun addField(
        title: String,
        hint: String,
        password: Boolean = false
    ): EditText {
        page.addView(text(title, 13f, white, true))
        space(7)

        val field = EditText(this).apply {
            this.hint = hint
            textSize = 15f
            setTextColor(white)
            setHintTextColor(muted)
            setPadding(dp(15), dp(13), dp(15), dp(13))
            background = shape(palette.surface, 13)
            inputType = if (password) {
                InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_VARIATION_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            }

            if (password) {
                transformationMethod = PasswordTransformationMethod.getInstance()
            }

            if (password) {
                setSingleLine(true)
            }
        }

        page.addView(field, LinearLayout.LayoutParams(-1, dp(54)))
        space(17)
        return field
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MasiaTheme.applySystemBars(this)
        showLogin()
    }

    private fun preparePage() {
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(25), dp(22), dp(30))
            setBackgroundColor(black)
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(black)
            addView(page)
        }

        setContentView(scroll)
    }

    private fun addBrand() {
        val logo = TextView(this).apply {
            text = "M"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(black)
            background = shape(yellow, 50)
        }

        page.addView(logo, LinearLayout.LayoutParams(dp(66), dp(66)))
        space(17)

        page.addView(text("MASIA ACADÉMIE KARA", 22f, yellow, true))
        space(5)
        page.addView(text("ESPACE ADMINISTRATEUR", 11f, muted, true))
        space(25)
    }

    private fun showLogin() {
        preparePage()
        addBrand()

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(19), dp(17), dp(19))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(68, 55, 17),
                    Color.rgb(35, 32, 25),
                    panel
                )
            ).apply {
                cornerRadius = dp(20).toFloat()
            }
        }

        hero.addView(text("🔐  ACCÈS SÉCURISÉ", 12f, yellow, true))
        hero.addView(text(
            "Bienvenue dans votre espace de gestion.",
            18f, white, true
        ).apply {
            setPadding(0, dp(12), 0, dp(7))
        })
        hero.addView(text(
            "Connectez-vous avec votre compte administrateur MASIA.",
            12f, muted
        ))

        page.addView(hero)
        space(25)

        page.addView(text("Connexion", 21f, white, true))
        space(6)
        page.addView(text(
            "Veuillez saisir vos identifiants.",
            12f, muted
        ))
        space(22)

        emailInput = addField(
            "Adresse e-mail",
            "Votre adresse e-mail"
        )

        passwordInput = addField(
            "Mot de passe",
            "Votre mot de passe",
            true
        )

        val showPassword = CheckBox(this).apply {
            text = "Afficher le mot de passe"
            textSize = 12f
            setTextColor(muted)
            buttonTintList = android.content.res.ColorStateList.valueOf(yellow)

            setOnCheckedChangeListener { _, checked ->
                val cursor = passwordInput.selectionStart
                passwordInput.transformationMethod =
                    if (checked) {
                        HideReturnsTransformationMethod.getInstance()
                    } else {
                        PasswordTransformationMethod.getInstance()
                    }
                passwordInput.setSelection(
                    cursor.coerceAtMost(passwordInput.text.length)
                )
            }
        }

        page.addView(showPassword)
        space(15)

        statusText = text("", 12f, Color.rgb(255, 120, 100))
        page.addView(statusText)
        space(12)

        loginButton = addButton("SE CONNECTER") {
            authenticate()
        }

        page.addView(text(
            "Accès réservé aux responsables autorisés de MASIA FC.",
            11f, muted
        ).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(8))
        })
    }

    private fun authenticate() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()

        if (email.isBlank() || password.isBlank()) {
            statusText.text = "Veuillez remplir les deux champs."
            return
        }

        loginButton.isEnabled = false
        loginButton.text = "CONNEXION EN COURS..."
        statusText.setTextColor(yellow)
        statusText.text = "Vérification sécurisée auprès de Supabase..."

        thread {
            try {
                val result = SupabaseAuth.login(email, password)

                runOnUiThread {
                    session = result
                    showDashboard()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    loginButton.isEnabled = true
                    loginButton.text = "SE CONNECTER"
                    statusText.setTextColor(Color.rgb(255, 120, 100))
                    statusText.text =
                        e.message ?: "Une erreur est survenue."
                }
            }
        }
    }



    private fun openMediaPicker(type: String) {
        selectedMediaType = type
        selectedMediaUri = null

        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            this.type = if (type == "PHOTO") "image/*" else "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivityForResult(intent, 501)
    }

    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: android.content.Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 501 && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                selectedMediaUri = uri

                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {
                }

                if (::mediaStatusText.isInitialized) {
                    mediaStatusText.text = "Fichier sélectionné avec succès."
                }
            }
        }
    }

    private fun showMediaForm(type: String) {
        preparePage()
        addBrand()

        page.addView(text(
            if (type == "PHOTO") "PUBLIER UNE PHOTO" else "PUBLIER UNE VIDÉO",
            21f, white, true
        ))
        space(12)

        mediaTitleInput = addField("TITRE", "Ex : Entraînement des U15")
        mediaDescriptionInput = addField(
            "DESCRIPTION",
            "Décris ce moment de la vie de l'académie"
        )

        addButton("CHOISIR DANS LA GALERIE") {
            openMediaPicker(type)
        }

        mediaStatusText = text("Aucun fichier sélectionné.", 12f, muted)
        page.addView(mediaStatusText)
        space(15)

        addButton("PUBLIER") {
            if (isMediaUploading) {
                Toast.makeText(this, "Publication déjà en cours.", Toast.LENGTH_SHORT).show()
                return@addButton
            }

            val uri = selectedMediaUri
            val currentSession = session
            val title = mediaTitleInput.text.toString().trim()
            val description = mediaDescriptionInput.text.toString().trim()

            if (uri == null) {
                Toast.makeText(this, "Choisis d'abord un fichier.", Toast.LENGTH_LONG).show()
            } else if (currentSession == null) {
                showLogin()
            } else if (title.isEmpty()) {
                mediaStatusText.text = "Le titre est obligatoire."
            } else {
                isMediaUploading = true
                mediaStatusText.text = "Envoi en cours..."

                thread {
                    try {
                        SupabaseMedia.upload(
                            this,
                            uri,
                            title,
                            description,
                            type,
                            currentSession.accessToken
                        )

                        runOnUiThread {
                            isMediaUploading = false
                            Toast.makeText(this, "Publication réussie !", Toast.LENGTH_LONG).show()
                            selectedMediaUri = null
                            showDashboard()
                        }
                    } catch (e: Exception) {
                        runOnUiThread {
                            isMediaUploading = false
                            mediaStatusText.text =
                                e.message ?: "Erreur pendant la publication."
                        }
                    }
                }
            }
        }

        addButton("RETOUR AU TABLEAU DE BORD") {
            showDashboard()
        }
    }

    private fun openDataModule(module: String) {
        val token = session?.accessToken ?: return
        val intent = Intent(this, AdminDataActivity::class.java)
        intent.putExtra("module", module)
        intent.putExtra("access_token", token)
        startActivity(intent)
    }

    private fun addDashboardCard(
        icon: String,
        title: String,
        description: String
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            background = GradientDrawable().apply {
                setColor(panel)
                cornerRadius = dp(18).toFloat()
                setStroke(dp(1), palette.surface)
            }
            isClickable = true
            isFocusable = true
            elevation = dp(2).toFloat()

            setOnClickListener {
                when (title) {
                    "Photos" -> showMediaForm("PHOTO")
                    "Vidéos" -> showMediaForm("VIDEO")
                    "Actualités" -> openDataModule("news")

                    "Gestion des publications" -> {
                        val token = session?.accessToken
                        if (token != null) {
                            val intent = Intent(
                                this@AdminActivity,
                                AdminPublicationsActivity::class.java
                            )
                            intent.putExtra("access_token", token)
                            startActivity(intent)
                        }
                    }

                    "Équipes" -> openDataModule("teams")
                    "Joueurs" -> openDataModule("players")
                    "Palmarès" -> openDataModule("trophies")
                    "Staff technique" -> openDataModule("staff")
                    "Liens utiles" -> openDataModule("links")
                    "Matchs" -> openDataModule("matches")
                    "Événements" -> openDataModule("events")
                    "FAQ" -> openDataModule("faq")
                    "Informations générales" -> openDataModule("academy_info")

                    else -> Toast.makeText(
                        this@AdminActivity,
                        "Module indisponible",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        val iconBox = TextView(this).apply {
            text = icon
            textSize = 25f
            gravity = Gravity.CENTER
            background = shape(palette.surface, 14)
        }

        card.addView(
            iconBox,
            LinearLayout.LayoutParams(dp(55), dp(55))
        )

        val details = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), 0, dp(5), 0)
        }

        details.addView(text(title, 15f, white, true))
        details.addView(text(description, 11f, muted))

        card.addView(
            details,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        card.addView(text("›", 27f, yellow, true))

        page.addView(
            card,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(12)
            }
        )
    }

    private fun showDashboard() {
        preparePage()
        addBrand()

        val currentSession = session ?: run {
            showLogin()
            return
        }

        page.addView(text("TABLEAU DE BORD", 22f, white, true))
        space(7)

        page.addView(text(
            "Bienvenue, administrateur MASIA.",
            13f, muted
        ))
        space(20)

        val roleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(17), dp(16), dp(17), dp(16))
            background = shape(
                if (MasiaTheme.isNight(this@AdminActivity)) Color.rgb(53, 46, 22)
                else Color.rgb(255, 246, 205),
                16
            )
        }

        roleBox.addView(text("SESSION ADMINISTRATEUR ACTIVE", 11f, yellow, true))
        roleBox.addView(text(
            currentSession.role,
            20f, white, true
        ).apply {
            setPadding(0, dp(7), 0, 0)
        })

        page.addView(roleBox)
        space(14)

        addButton("👤  MON PROFIL") {
            showProfile()
        }

        space(23)

        page.addView(text("GESTION DE L'ACADÉMIE", 16f, yellow, true))
        space(15)

        addDashboardCard("📰", "Actualités", "Publier et gérer les annonces")
        addDashboardCard("🗂️", "Gestion des publications", "Modifier, masquer ou supprimer photos et vidéos")
        addDashboardCard("📸", "Photos", "Gérer les albums et les images")
        addDashboardCard("🎬", "Vidéos", "Gérer les vidéos de l'académie")
        addDashboardCard("⚽", "Équipes", "Gérer les catégories sportives")
        addDashboardCard("👥", "Joueurs", "Gérer les fiches des joueurs")
        addDashboardCard("🏆", "Palmarès", "Gérer les trophées et distinctions")
        addDashboardCard("📋", "Staff technique", "Gérer les éducateurs")
        addDashboardCard("🔗", "Liens utiles", "Gérer les liens de l'académie")
        addDashboardCard("⚽", "Matchs", "Gérer le calendrier et les résultats")
        addDashboardCard("📅", "Événements", "Gérer les activités de l'académie")
        addDashboardCard("🏫", "Informations générales", "Modifier les coordonnées de MASIA FC")
        addDashboardCard("❓", "FAQ", "Gérer les questions et réponses fréquentes")

        space(15)

        addButton("SE DÉCONNECTER") {
            val token = session?.accessToken
            session = null

            if (token != null) {
                thread {
                    try {
                        SupabaseAuth.logout(token)
                    } catch (_: Exception) {
                    }
                }
            }

            showLogin()
        }

        page.addView(text(
            "MASIA FC • KARA – TOGO\n© 2018–2026",
            11f, muted
        ).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(15), 0, dp(10))
        })
    }

    private fun showProfile() {
        val currentSession = session ?: run {
            showLogin()
            return
        }

        preparePage()
        addBrand()

        page.addView(text("MON PROFIL", 22f, white, true))
        space(8)
        page.addView(text(
            "Informations de votre compte administrateur MASIA.",
            13f, muted
        ))
        space(22)

        val avatar = text("FC", 26f, palette.accentText, true).apply {
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(yellow)
            }
        }

        page.addView(avatar, LinearLayout.LayoutParams(dp(76), dp(76)))
        space(18)

        val displayName = currentSession.fullName.ifBlank {
            "Administrateur MASIA"
        }

        page.addView(text(displayName, 20f, white, true))
        space(6)
        page.addView(text(currentSession.email, 13f, muted))
        space(24)

        addProfileDetail("NOM COMPLET", displayName)
        addProfileDetail("ADRESSE E-MAIL", currentSession.email)
        addProfileDetail("RÔLE", currentSession.role)
        addProfileDetail(
            "STATUT DU COMPTE",
            if (currentSession.active) "ACTIF" else "INACTIF"
        )
        addProfileDetail(
            "DATE DE CRÉATION",
            currentSession.createdAt.substringBefore("T")
                .ifBlank { "Non renseignée" }
        )

        space(18)

        addButton("RETOUR AU TABLEAU DE BORD") {
            showDashboard()
        }
    }

    private fun addProfileDetail(label: String, value: String) {
        page.addView(text(label, 11f, muted, true))
        space(5)
        page.addView(text(
            value.ifBlank { "Non renseigné" },
            15f, white, true
        ))
        space(16)
    }

}
