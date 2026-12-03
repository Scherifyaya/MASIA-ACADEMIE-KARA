package com.masia.academiekara

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.Gravity
import android.widget.*
import android.widget.FrameLayout

class MainActivity : Activity() {

    private val yellow = Color.rgb(255, 214, 0)
    private val black = Color.rgb(15, 15, 15)
    private val magenta = Color.rgb(181, 28, 130)
    private val white = Color.WHITE

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun shape(color: Int, radius: Int, stroke: Int = 0): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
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

    private fun section(title: String, subtitle: String): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(17), dp(18), dp(17))
            background = shape(Color.rgb(34, 34, 34), 18, Color.rgb(75, 75, 75))
        }

        card.addView(text(title, 19f, yellow, true))
        card.addView(text(subtitle, 13f, white).apply {
            setPadding(0, dp(7), 0, 0)
        })

        return card
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = black
        window.navigationBarColor = black
        window.decorView.systemUiVisibility = 0

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(black)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(20))
        }

        // EN-TÊTE AVEC LOGO ROND

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), dp(12), dp(4), dp(20))
        }

        val logoCircle = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(34, 34, 34))
                setStroke(dp(3), yellow)
            }
            clipToOutline = true
        }

        val logo = ImageView(this).apply {
            setImageResource(R.drawable.masia_logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }

        logoCircle.addView(
            logo,
            FrameLayout.LayoutParams(
                -1, -1, Gravity.CENTER
            )
        )

        header.addView(
            logoCircle,
            LinearLayout.LayoutParams(dp(100), dp(100))
        )

        val identity = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(13), 0, 0, 0)
        }

        identity.addView(text(
            "MASIA ACADÉMIE",
            20f, yellow, true
        ))

        identity.addView(text(
            "KARA • TOGO",
            15f, white, true
        ).apply {
            setPadding(0, dp(5), 0, 0)
        })

        identity.addView(text(
            "DEPUIS 2018",
            11f, magenta, true
        ).apply {
            setPadding(0, dp(5), 0, 0)
        })

        header.addView(
            identity,
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        content.addView(header)

        // MESSAGE DE BIENVENUE

        val welcome = section(
            "BIENVENUE DANS NOTRE ACADÉMIE",
            "Nous sommes heureux de vous accueillir dans l'espace officiel de MASIA ACADÉMIE KARA."
        )

        welcome.addView(text(
            "Découvrez notre histoire, nos équipes, nos activités et nos exploits. Bonne visite à toutes et à tous !",
            13f, white
        ).apply {
            setPadding(0, dp(10), 0, 0)
        })

        welcome.addView(text(
            "ENSEMBLE, FORMONS LES TALENTS DE DEMAIN ! ⚽",
            12f, magenta, true
        ).apply {
            setPadding(0, dp(13), 0, 0)
        })

        content.addView(
            welcome,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(20)
            }
        )

        content.addView(text(
            "DÉCOUVREZ NOTRE ACADÉMIE",
            17f, yellow, true
        ).apply {
            setPadding(dp(4), dp(8), 0, dp(12))
        })

        // RUBRIQUES

        val items = listOf(
            "🏆  PALMARÈS" to "Nos trophées et nos distinctions",
            "📸  PHOTOS" to "Les moments forts de l'académie",
            "🎬  VIDÉOS" to "Nos matchs et nos activités",
            "⚽  NOS ÉQUIPES" to "Les différentes catégories de jeunes",
            "👥  STAFF TECHNIQUE" to "Nos éducateurs et encadreurs",
            "ℹ️  À PROPOS" to "L'histoire et les valeurs de MASIA FC"
        )

        items.forEach { item ->
            val card = section(item.first, item.second)

            card.setOnClickListener {
                Toast.makeText(
                    this,
                    item.first + " — rubrique en préparation",
                    Toast.LENGTH_SHORT
                ).show()
            }

            content.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = dp(11)
                }
            )
        }

        // TIKTOK

        val tikTok = Button(this).apply {
            text = "NOTRE CHAÎNE TIKTOK"
            setTextColor(black)
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            background = shape(yellow, 16)

            setOnClickListener {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.tiktok.com/@popchakk2paris1")
                    )
                )
            }
        }

        content.addView(
            tikTok,
            LinearLayout.LayoutParams(-1, dp(54)).apply {
                topMargin = dp(12)
                bottomMargin = dp(12)
            }
        )

        // CONTACT

        val contact = text(
            "KARA • TOGO\nContact : +228 70 59 25 29",
            14f, white, true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(18))

            setOnClickListener {
                startActivity(
                    Intent(
                        Intent.ACTION_DIAL,
                        Uri.parse("tel:+22870592529")
                    )
                )
            }
        }

        content.addView(contact)

        // COPYRIGHT

        content.addView(text(
            "© 2018–2026 MASIA FC • Tous droits réservés",
            11f, Color.LTGRAY
        ).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(12))
        })

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        // BANDEAU DÉFILANT

        val ticker = TextView(this).apply {
            text = "   MASIA FC 2018  •  KARA – TOGO  •  CONTACT : +228 70 59 25 29  •  TIKTOK : @popchakk2paris1  •  @masiafc2281     "
            textSize = 13f
            setTextColor(black)
            setBackgroundColor(yellow)
            setSingleLine(true)
            isSelected = true
            ellipsize = android.text.TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(8), 0)
        }

        root.addView(ticker, LinearLayout.LayoutParams(-1, dp(42)))

        setContentView(root)
    }
}
