package com.zynex.spaceai

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*
import java.util.Locale

class MainActivity : Activity() {

    private var currentMode = "AI Chat"
    private var queryCount = 0
    private lateinit var chatContainer: LinearLayout
    private lateinit var scrollView: ScrollView
    private lateinit var promptInput: EditText
    private lateinit var heroCard: LinearLayout
    private val modeCards = mutableMapOf<String, LinearLayout>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val bgDark = Color.parseColor("#070D19")
        val bgCard = Color.parseColor("#0E1726")
        val borderBlue = Color.parseColor("#1E2D4A")
        val accentBlue = Color.parseColor("#38BDF8")
        val accentCyan = Color.parseColor("#22D3EE")
        val textMain = Color.parseColor("#F1F5F9")
        val textMuted = Color.parseColor("#94A3B8")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgDark)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // --- TOP HEADER ---
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#09111E"))
            setPadding(32, 36, 32, 24)
        }

        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val appTitle = TextView(this).apply {
            text = "ZYNEX"
            setTextColor(textMain)
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val appSub = TextView(this).apply {
            text = "SPACE AI"
            setTextColor(accentCyan)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        titleRow.addView(appTitle)
        titleRow.addView(appSub)
        header.addView(titleRow)

        // Navigation Buttons Row
        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 0)
        }

        fun makeNavButton(label: String, isStatus: Boolean = false, onClick: () -> Unit): TextView {
            return TextView(this).apply {
                text = label
                textSize = 12f
                setTextColor(if (isStatus) Color.parseColor("#34D399") else textMain)
                setPadding(24, 12, 24, 12)
                background = GradientDrawable().apply {
                    setColor(if (isStatus) Color.parseColor("#0D2E26") else bgCard)
                    cornerRadius = 40f
                    setStroke(2, if (isStatus) Color.parseColor("#10B981") else borderBlue)
                }
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.setMargins(8, 0, 8, 0)
                layoutParams = lp
                setOnClickListener { onClick() }
            }
        }

        navRow.addView(makeNavButton("+ New") { resetSession() })
        navRow.addView(makeNavButton("Online", true) {
            showDialog("System Status", "Core: Zynex Native Engine v1.0.0\nStatus: Online (Standalone Mode)\nTelemetry Database: Active")
        })
        navRow.addView(makeNavButton("Dashboard") {
            showDialog("Mission Dashboard", "Session Queries: $queryCount\n\nConstants:\n• 1 AU = 149,597,870.7 km\n• 1 Light-Year = 9.461 × 10¹² km\n• Escape Velocity = 11.186 km/s")
        })
        navRow.addView(makeNavButton("Tools") { showConverterDialog() })

        header.addView(navRow)
        root.addView(header)

        // --- SCROLLABLE BODY ---
        scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        // Hero Banner
        heroCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 44, 36, 44)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0C182B"))
                cornerRadius = 32f
                setStroke(2, borderBlue)
            }
        }

        val heroTitle = TextView(this).apply {
            text = "Hello, Explorer."
            setTextColor(textMain)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val heroSub = TextView(this).apply {
            text = "Your intelligent space companion is ready."
            setTextColor(textMuted)
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }

        heroCard.addView(heroTitle)
        heroCard.addView(heroSub)
        body.addView(heroCard)

        // Quick Access Label
        val qaLabel = TextView(this).apply {
            text = "QUICK ACCESS"
            setTextColor(textMuted)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(4, 32, 0, 16)
        }
        body.addView(qaLabel)

        // Quick Access 2x2 Grid
        fun createModeCard(title: String, desc: String): LinearLayout {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(28, 28, 28, 28)
                background = GradientDrawable().apply {
                    setColor(bgCard)
                    cornerRadius = 28f
                    setStroke(3, if (title == currentMode) accentBlue else borderBlue)
                }
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                lp.setMargins(8, 8, 8, 8)
                layoutParams = lp
                setOnClickListener { selectMode(title) }
            }

            val tView = TextView(this).apply {
                text = title
                setTextColor(textMain)
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
            }

            val dView = TextView(this).apply {
                text = desc
                setTextColor(textMuted)
                textSize = 12f
                setPadding(0, 8, 0, 0)
            }

            card.addView(tView)
            card.addView(dView)
            modeCards[title] = card
            return card
        }

        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(createModeCard("AI Chat", "Interact with space intelligence"))
        row1.addView(createModeCard("Space Explorer", "Navigate cosmos and telemetry"))

        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(createModeCard("Code Assistant", "Generate scientific scripts"))
        row2.addView(createModeCard("Image Creator", "Cosmic concept specs"))

        body.addView(row1)
        body.addView(row2)

        // Chat Feed
        chatContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 24, 0, 24)
        }
        body.addView(chatContainer)
        scrollView.addView(body)
        root.addView(scrollView)

        // --- BOTTOM INPUT BAR ---
        val inputDock = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#09111E"))
            setPadding(24, 18, 24, 24)
        }

        promptInput = EditText(this).apply {
            hint = "Ask Zynex anything..."
            setHintTextColor(textMuted)
            setTextColor(textMain)
            textSize = 15f
            setPadding(28, 20, 28, 20)
            background = GradientDrawable().apply {
                setColor(bgCard)
                cornerRadius = 32f
                setStroke(2, borderBlue)
            }
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val sendBtn = Button(this).apply {
            text = "➤"
            setTextColor(Color.parseColor("#04101F"))
            textSize = 16f
            background = GradientDrawable().apply {
                setColor(accentBlue)
                cornerRadius = 28f
            }
            val lp = LinearLayout.LayoutParams(120, 110)
            lp.setMargins(16, 0, 0, 0)
            layoutParams = lp
            setOnClickListener { handleSend() }
        }

        inputDock.addView(promptInput)
        inputDock.addView(sendBtn)
        root.addView(inputDock)

        setContentView(root)
    }

    private fun selectMode(mode: String) {
        currentMode = mode
        val accentBlue = Color.parseColor("#38BDF8")
        val borderBlue = Color.parseColor("#1E2D4A")
        val bgCard = Color.parseColor("#0E1726")

        for ((name, card) in modeCards) {
            card.background = GradientDrawable().apply {
                setColor(bgCard)
                cornerRadius = 28f
                setStroke(3, if (name == mode) accentBlue else borderBlue)
            }
        }
        promptInput.hint = when (mode) {
            "Space Explorer" -> "Enter planet or moon (e.g., Mars, Europa)..."
            "Code Assistant" -> "Ask for orbital physics Python script..."
            "Image Creator" -> "Describe cosmic visual to design..."
            else -> "Ask Zynex anything..."
        }
    }

    private fun resetSession() {
        chatContainer.removeAllViews()
        heroCard.visibility = View.VISIBLE
        queryCount = 0
    }

    private fun handleSend() {
        val text = promptInput.text.toString().trim()
        if (text.isEmpty()) return
        promptInput.setText("")
        heroCard.visibility = View.GONE
        queryCount++

        addBubble(text, isUser = true)
        val answer = computeSpaceAnswer(text, currentMode)
        addBubble("[$currentMode]\n$answer", isUser = false)
    }

    private fun addBubble(message: String, isUser: Boolean) {
        val bubble = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(if (isUser) Color.WHITE else Color.parseColor("#F1F5F9"))
            setPadding(28, 22, 28, 22)
            background = GradientDrawable().apply {
                setColor(if (isUser) Color.parseColor("#1D4ED8") else Color.parseColor("#0E1726"))
                cornerRadius = 28f
                if (!isUser) setStroke(2, Color.parseColor("#1E2D4A"))
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.gravity = if (isUser) Gravity.END else Gravity.START
            lp.setMargins(if (isUser) 80 else 0, 10, if (isUser) 0 else 80, 10)
            layoutParams = lp
        }
        chatContainer.addView(bubble)
        scrollView.post { scrollView.fullScroll(View.FOCUS_DOWN) }
    }

    private fun computeSpaceAnswer(query: String, mode: String): String {
        val q = query.lowercase(Locale.US)
        val numMatch = Regex("([0-9]*\.?[0-9]+)").find(q)
        val num = numMatch?.value?.toDoubleOrNull() ?: 1.0

        if (q.contains("kilometre") || q.contains("kilometer") || q.contains("km")) {
            return when {
                q.contains("au") || q.contains("astronomical") ->
                    String.format(Locale.US, "%.4f AU = %,.2f kilometres (km)", num, num * 149597870.7)
                q.contains("light year") || q.contains("light-year") || q.contains("ly") ->
                    String.format(Locale.US, "%.4f Light-Years = %,.2f kilometres (km)", num, num * 9460730472580.8)
                q.contains("mile") || q.contains("mi") ->
                    String.format(Locale.US, "%.4f miles = %,.4f kilometres (km)", num, num * 1.609344)
                else -> "1 AU = 149,597,870.7 km | 1 Light-Year = 9.461 × 10¹² km | 1 Mile = 1.60934 km."
            }
        }

        val facts = mapOf(
            "mercury" to "Mercury: 57.9M km from Sun. Orbital period: 88 days. Temp: -180°C to 430°C.",
            "venus" to "Venus: 108.2M km from Sun. Dense CO₂ atmosphere, surface temp ~465°C.",
            "earth" to "Earth: 1 AU (149.6M km) from Sun. Orbital speed: 29.78 km/s. Escape velocity: 11.186 km/s.",
            "mars" to "Mars: 227.9M km from Sun. Gravity: 3.72 m/s². Home to Olympus Mons.",
            "jupiter" to "Jupiter: 778.5M km from Sun. Gas giant with 95 moons including Europa and Ganymede.",
            "saturn" to "Saturn: 1.43B km from Sun. Ring system spans 282,000 km across.",
            "uranus" to "Uranus: Ice giant at 2.87B km with a 97.8° axial tilt.",
            "neptune" to "Neptune: 4.5B km from Sun. Supersonic winds up to 2,100 km/h.",
            "moon" to "Moon: 384,400 km from Earth. Gravity: 1.62 m/s². Orbital period: 27.3 days.",
            "sun" to "Sun: G-type main-sequence star. Core temperature ~15 million °C.",
            "europa" to "Europa: Moon of Jupiter with a subsurface liquid ocean beneath 15–25 km of ice."
        )

        for ((key, info) in facts) {
            if (q.contains(key)) return info
        }

        if (mode == "Code Assistant") {
            return "import math\nG = 6.67430e-11\nM = 5.972e24\nr = 6.771e6\nv = math.sqrt(G * M / r)\nprint(f'Orbital Velocity: {v/1000:.2f} km/s')"
        }

        if (mode == "Image Creator") {
            return "Cosmic Blueprint Spec for '$query':\n• Resolution: 4K Deep-Space Telemetry Render\n• Palette: Cyan (#22D3EE) & Deep Void (#070D19)\n• Wireframe mesh grid & volumetric nebula lighting ready."
        }

        return "Try asking about any planet (e.g., 'Mars', 'Saturn', 'Europa') or distance conversion (e.g., '2 AU in kilometres')."
    }

    private fun showConverterDialog() {
        val input = EditText(this).apply {
            hint = "Enter value in AU"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        AlertDialog.Builder(this)
            .setTitle("AU to Kilometres Converter")
            .setView(input)
            .setPositiveButton("Convert") { _, _ ->
                val v = input.text.toString().toDoubleOrNull() ?: 1.0
                val km = v * 149597870.7
                showDialog("Result", String.format(Locale.US, "%.4f AU = %,.2f km", v, km))
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDialog(title: String, msg: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }
}
