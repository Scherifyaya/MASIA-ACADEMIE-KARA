package com.masia.academiekara

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val yellow = Color.rgb(255, 214, 0)
    private val black = Color.rgb(13, 14, 17)
    private val panel = Color.rgb(29, 31, 36)
    private val white = Color.WHITE
    private val muted = Color.rgb(175, 179, 188)
    private val magenta = Color.rgb(181, 28, 130)

    private lateinit var content: LinearLayout
    private lateinit var navigation: LinearLayout
    private var selectedTab = 0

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
        content.addView(label(title, 21f, yellow, true))
        if (subtitle != null) {
            addSpace(content, 5)
            content.addView(label(subtitle, 13f, muted))
        }
        addSpace(content, 14)
    }

    private fun addCard(
        icon: String,
        title: String,
        description: String,
        action: (() -> Unit)? = null
    ) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(16), dp(15), dp(16))
            background = background(panel, 18, Color.rgb(54, 57, 64))
            if (action != null) {
                isClickable = true
                isFocusable = true
                setOnClickListener { action() }
            }
        }

        val symbol = TextView(this).apply {
            text = icon
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(yellow)
            background = background(Color.rgb(49, 45, 28), 14)
        }

        card.addView(symbol, LinearLayout.LayoutParams(dp(52), dp(52)))

        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(13), 0, 0, 0)
        }
        texts.addView(label(title, 15f, white, true))
        addSpace(texts, 5)
        texts.addView(label(description, 12f, muted))
        card.addView(texts, LinearLayout.LayoutParams(0, -2, 1f))

        if (action != null) {
            card.addView(label("›", 27f, yellow, true))
        }

        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(10)
        })
    }

    private fun addStat(number: String, caption: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(13), dp(8), dp(13))
            background = background(panel, 15)
        }
        box.addView(label(number, 20f, yellow, true))
        addSpace(box, 4)
        box.addView(label(caption, 11f, muted))
        content.addView(box, LinearLayout.LayoutParams(0, -2, 1f).apply {
            marginEnd = dp(7)
        })
    }

    private fun addHeader() {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(5), 0, dp(20))
        }

        val logoFrame = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(panel)
                setStroke(dp(2), yellow)
            }
            clipToOutline = true
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.masia_logo)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setPadding(dp(5), dp(5), dp(5), dp(5))
        }
        logoFrame.addView(logo, FrameLayout.LayoutParams(-1, -1))

        header.addView(logoFrame, LinearLayout.LayoutParams(dp(58), dp(58)))

        val identity = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }
        identity.addView(label("MASIA ACADÉMIE", 17f, yellow, true))
        addSpace(identity, 3)
        identity.addView(label("KARA • TOGO  |  DEPUIS 2018", 10f, muted))
        header.addView(identity, LinearLayout.LayoutParams(0, -2, 1f))

        val badge = TextView(this).apply {
            text = "FC"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(black)
            gravity = Gravity.CENTER
            background = background(yellow, 50)
        }
        header.addView(badge, LinearLayout.LayoutParams(dp(38), dp(38)))

        content.addView(header)
    }

    private fun addWelcome() {
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(19), dp(20), dp(19), dp(20))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(65, 54, 17), Color.rgb(34, 31, 25), panel)
            ).apply { cornerRadius = dp(22).toFloat() }
        }

        hero.addView(label("LA PASSION NOUS UNIT ⚽", 11f, yellow, true))
        addSpace(hero, 9)
        hero.addView(label("Bienvenue dans la famille MASIA !", 21f, white, true))
        addSpace(hero, 9)
        hero.addView(label(
            "Depuis 2018, nous accompagnons les jeunes talents de Kara dans leur passion du football.",
            13f, muted
        ))
        addSpace(hero, 13)
        hero.addView(label(
            "RIGUEUR • SOUMISSION • LA RAGE DE LA VICTOIRE",
            10f, yellow, true
        ))

        content.addView(hero, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(20)
        })
    }

    private fun renderHome() {
        addWelcome()

        addHeading("L'ACADÉMIE EN UN COUP D'ŒIL", "Notre histoire et notre identité")
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        addStat("2018", "Fondation")
        addStat("KARA", "Togo")
        addStat("U9–U20", "Formation")
        content.addView(stats)
        addSpace(content, 22)

        addHeading("EXPLOREZ MASIA FC", "Retrouvez les moments forts de notre académie")
        addCard("🏆", "Palmarès", "Nos trophées et nos distinctions") {
            selectTab(1)
        }
        addCard("📸", "Galerie photos et vidéos", "Les souvenirs de nos matchs et activités") {
            selectTab(2)
        }
        addCard("⚽", "Nos équipes", "Les catégories et la formation des jeunes") {
            selectTab(3)
        }
        addCard("👥", "Staff technique", "Nos éducateurs et encadreurs") {
            selectTab(4)
        }

        addHeading("SUIVEZ NOS ACTUALITÉS")
        addCard("♪", "Notre chaîne TikTok", "@popchakk2paris1 — Retrouvez nos contenus") {
            openUrl("https://www.tiktok.com/@popchakk2paris1")
        }
    }

    private fun renderPalmares() {
        addHeading("NOTRE PALMARÈS", "Les exploits et les souvenirs de MASIA FC")
        addCard("🏆", "Trophées", "Retrouvez les titres remportés par l'académie")
        addCard("🥇", "Distinctions", "Les récompenses individuelles et collectives")
        addCard("📅", "Historique sportif", "Les saisons et les grandes étapes de notre parcours")
        addCard("📸", "Souvenirs des victoires", "Les photos des moments inoubliables")
        addSpace(content, 8)
        content.addView(label(
            "Les archives seront alimentées par l'équipe administrative de l'académie.",
            12f, muted
        ))
    }

    private fun renderMedia() {
        addHeading("NOS MÉDIAS", "Les images et vidéos qui racontent notre histoire")
        addCard("📷", "Galerie photos", "Matchs, entraînements, cérémonies et événements")
        addCard("🎬", "Vidéothèque", "Revivez nos matchs et nos activités")
        addCard("🗂️", "Albums souvenirs", "Des archives classées par événement et par saison")
        addCard("⭐", "Moments mémorables", "Les instants forts de la famille MASIA")
        addSpace(content, 8)
        content.addView(label(
            "Les médias publiés seront consultables ici. Leur mise en ligne sera activée avec l'espace administrateur et le stockage en ligne.",
            12f, muted
        ))
    }

    private fun renderTeams() {
        addHeading("NOS ÉQUIPES", "La formation et l'encadrement des jeunes talents")
        addCard("⚽", "Catégories de formation", "Les différentes équipes de l'académie")
        addCard("🧑‍🤝‍🧑", "Joueurs", "Présentation des jeunes footballeurs")
        addCard("📋", "Staff technique", "Éducateurs, entraîneurs et encadreurs")
        addCard("🏟️", "Entraînements et matchs", "La vie sportive de nos équipes")
        addSpace(content, 8)
        content.addView(label(
            "Les fiches détaillées des équipes et des joueurs seront ajoutées dans les prochaines étapes.",
            12f, muted
        ))
    }

    private fun renderMenu() {
        addHeading("MENU", "Informations et services de l'académie")
        addCard("ℹ️", "À propos de MASIA FC", "Notre histoire, nos valeurs et notre mission")
        addCard("👨‍🏫", "Staff technique", "Les responsables et éducateurs")
        addCard("📍", "Nous trouver", "Kara, Togo")
        addCard("☎️", "Contacter l'académie", "+228 70 59 25 29") {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+22870592529")))
        }
        addCard("♪", "Notre chaîne TikTok", "@popchakk2paris1") {
            openUrl("https://www.tiktok.com/@popchakk2paris1")
        }
        addCard("🔐", "Espace administrateur", "Accès réservé aux responsables de l'académie") {
            Toast.makeText(
                this,
                "L'authentification sécurisée sera ajoutée à l'étape suivante.",
                Toast.LENGTH_LONG
            ).show()
        }
        addSpace(content, 12)
        content.addView(label(
            "MASIA FC • KARA – TOGO\n© 2018–2026 • Tous droits réservés",
            11f, muted
        ).apply { gravity = Gravity.CENTER })
    }

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun selectTab(index: Int) {
        selectedTab = index
        renderPage()
    }

    private fun renderNavigation() {
        navigation.removeAllViews()

        tabNames.forEachIndexed { index, name ->
            val active = index == selectedTab

            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(3), dp(8), dp(3), dp(8))
                background = if (active) {
                    background(Color.rgb(59, 51, 19), 16)
                } else {
                    background(Color.TRANSPARENT, 16)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener { selectTab(index) }
            }

            item.addView(label(
                tabIcons[index],
                if (index == 0) 24f else 21f,
                if (active) yellow else muted,
                true
            ).apply { gravity = Gravity.CENTER })

            item.addView(label(
                name,
                9f,
                if (active) yellow else muted,
                active
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(3), 0, 0)
            })

            navigation.addView(
                item,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
        }
    }

    private fun renderPage() {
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = black
        window.navigationBarColor = black
        window.decorView.systemUiVisibility = 0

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
            background = background(Color.rgb(25, 27, 32), 24, Color.rgb(61, 63, 69))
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
        renderPage()
    }
}
