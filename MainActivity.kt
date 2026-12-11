package com.zynex.spaceai

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var chatContainer: LinearLayout
    private lateinit var chatScrollView: ScrollView
    private lateinit var promptInput: EditText
    private lateinit var modeBanner: TextView
    private var currentMode = "AI Chat"

    data class CelestialBody(
        val name: String,
        val category: String,
        val distanceFromSunKm: Double, // 0.0 for Sun, orbital distance around parent for moons
        val parentBody: String,
        val diameterKm: Double,
        val description: String
    )

    private val solarBodies = listOf(
        CelestialBody("sun", "Star", 0.0, "Milky Way Center", 1392700.0, "G-type main-sequence star holding 99.86% of the Solar System's mass."),
        CelestialBody("mercury", "Planet", 57900000.0, "Sun", 4879.0, "Smallest and innermost planet with extreme temperature swings."),
        CelestialBody("venus", "Planet", 108200000.0, "Sun", 12104.0, "Hottest planet due to a dense CO2 greenhouse atmosphere."),
        CelestialBody("earth", "Planet", 149600000.0, "Sun", 12742.0, "Our home world, 1 Astronomical Unit (149.6 million km) from the Sun."),
        CelestialBody("moon", "Moon", 149600000.0, "Earth", 3474.8, "Earth's only natural satellite, orbiting at an average distance of 384,400 km from Earth."),
        CelestialBody("mars", "Planet", 227900000.0, "Sun", 6779.0, "The Red Planet, home to Olympus Mons and Valles Marineris."),
        CelestialBody("ceres", "Dwarf Planet", 413700000.0, "Sun", 940.0, "Largest object in the asteroid belt between Mars and Jupiter."),
        CelestialBody("jupiter", "Planet", 778500000.0, "Sun", 139820.0, "Largest planet in the Solar System, a gas giant with the Great Red Spot."),
        CelestialBody("io", "Moon", 778500000.0, "Jupiter", 3643.2, "Most geologically active body in the Solar System, orbiting 421,700 km from Jupiter."),
        CelestialBody("europa", "Moon", 778500000.0, "Jupiter", 3121.6, "Icy moon of Jupiter with a vast subsurface saltwater ocean, 670,900 km from Jupiter."),
        CelestialBody("ganymede", "Moon", 778500000.0, "Jupiter", 5268.2, "Largest moon in the Solar System, bigger than Mercury, orbiting 1,070,400 km from Jupiter."),
        CelestialBody("callisto", "Moon", 778500000.0, "Jupiter", 4820.6, "Heavily cratered outer Galilean moon, orbiting 1,882,700 km from Jupiter."),
        CelestialBody("saturn", "Planet", 1434000000.0, "Sun", 116460.0, "Gas giant famous for its bright icy ring system."),
        CelestialBody("titan", "Moon", 1434000000.0, "Saturn", 5149.5, "Saturn's largest moon with a thick nitrogen atmosphere and liquid methane lakes."),
        CelestialBody("enceladus", "Moon", 1434000000.0, "Saturn", 504.2, "Icy moon of Saturn with active water-ice geysers."),
        CelestialBody("uranus", "Planet", 2871000000.0, "Sun", 50724.0, "Ice giant tilted on its side at 97.8 degrees."),
        CelestialBody("neptune", "Planet", 4495000000.0, "Sun", 49244.0, "Windiest ice giant with supersonic storms up to 2,100 km/h."),
        CelestialBody("pluto", "Dwarf Planet", 5906000000.0, "Sun", 2376.6, "Largest known dwarf planet in the Kuiper Belt."),
        CelestialBody("eris", "Dwarf Planet", 10125000000.0, "Sun", 2326.0, "Massive scattered-disc dwarf planet beyond Pluto."),
        CelestialBody("voyager 1", "Spacecraft", 24900000000.0, "Interstellar Space", 0.0037, "Farthest human-made object from Earth, traveling in interstellar space (~166+ AU).")
    )

    data class DeepSpaceEntry(
        val keywords: List<String>,
        val title: String,
        val distanceLy: Double?,
        val details: String
    )

    private val deepSpaceCatalog = listOf(
        DeepSpaceEntry(listOf("proxima centauri", "proxima"), "Proxima Centauri", 4.2465,
            "Nearest known star to the Sun, located in the Alpha Centauri system in Centaurus. It is a red dwarf hosting at least two confirmed exoplanets, including Proxima Centauri b in the habitable zone."),
        DeepSpaceEntry(listOf("alpha centauri", "rigil kentaurus"), "Alpha Centauri System", 4.37,
            "Closest star system to Earth, consisting of solar-type binary stars Alpha Centauri A and B plus red dwarf Proxima Centauri."),
        DeepSpaceEntry(listOf("barnard", "barnard's star"), "Barnard's Star", 5.96,
            "A red dwarf in Ophiuchus with the fastest apparent motion across Earth's night sky."),
        DeepSpaceEntry(listOf("sirius", "dog star"), "Sirius (Alpha Canis Majoris)", 8.60,
            "Brightest star in Earth's night sky, a binary system made of main-sequence star Sirius A and white dwarf Sirius B."),
        DeepSpaceEntry(listOf("trappist", "trappist-1"), "TRAPPIST-1 System", 40.66,
            "Ultra-cool red dwarf star orbited by seven Earth-sized rocky exoplanets, several inside the habitable zone."),
        DeepSpaceEntry(listOf("kepler-186f", "kepler 186f"), "Kepler-186f", 582.0,
            "First validated Earth-sized exoplanet discovered orbiting within the habitable zone of another star."),
        DeepSpaceEntry(listOf("kepler-452b", "kepler 452b"), "Kepler-452b", 1800.0,
            "Super-Earth exoplanet orbiting a Sun-like G2 star in Cygnus, often nicknamed 'Earth's older cousin'."),
        DeepSpaceEntry(listOf("betelgeuse"), "Betelgeuse", 548.0,
            "Massive red supergiant star in Orion nearing the end of its life; if placed at our Sun's position, its surface would extend past Jupiter."),
        DeepSpaceEntry(listOf("rigel"), "Rigel", 860.0,
            "Blue supergiant star in Orion shining roughly 120,000 times brighter than the Sun."),
        DeepSpaceEntry(listOf("polaris", "north star"), "Polaris (North Star)", 433.0,
            "Yellow supergiant Cepheid variable star located very close to the north celestial pole."),
        DeepSpaceEntry(listOf("vega"), "Vega", 25.04,
            "Bright bluish-white star in Lyra that served as Earth's northern pole star around 12,000 BCE."),
        DeepSpaceEntry(listOf("orion nebula", "m42"), "Orion Nebula (M42)", 1344.0,
            "Closest massive stellar nursery to Earth, visible to the naked eye below Orion's Belt."),
        DeepSpaceEntry(listOf("crab nebula", "m1"), "Crab Nebula (M1)", 6500.0,
            "Supernova remnant in Taurus powered by a rapidly spinning neutron star (pulsar) observed exploding in 1054 CE."),
        DeepSpaceEntry(listOf("pillars of creation", "eagle nebula", "m16"), "Pillars of Creation (Eagle Nebula M16)", 6500.0,
            "Towering columns of interstellar gas and dust actively forming new stars in Serpens."),
        DeepSpaceEntry(listOf("sagittarius a", "sgr a", "milky way center", "black hole"), "Sagittarius A* (Milky Way Supermassive Black Hole)", 26670.0,
            "Supermassive black hole at the center of the Milky Way with a mass of about 4.3 million Suns."),
        DeepSpaceEntry(listOf("m87", "messier 87", "powehi"), "M87* Supermassive Black Hole", 53500000.0,
            "Monster black hole of ~6.5 billion solar masses in the Virgo Cluster—the first black hole ever directly imaged by the Event Horizon Telescope."),
        DeepSpaceEntry(listOf("ton 618"), "TON 618", 10400000000.0,
            "Hyper-luminous quasar housing one of the most massive black holes known, estimated at ~40 to 66 billion solar masses."),
        DeepSpaceEntry(listOf("milky way"), "Milky Way Galaxy", 0.0,
            "Our barred spiral home galaxy spanning roughly 100,000 light-years across and containing 100–400 billion stars."),
        DeepSpaceEntry(listOf("andromeda", "m31"), "Andromeda Galaxy (M31)", 2537000.0,
            "Nearest major spiral galaxy to the Milky Way; approaching at ~110 km/s and projected to merge with our galaxy in ~4.5 billion years."),
        DeepSpaceEntry(listOf("triangulum", "m33"), "Triangulum Galaxy (M33)", 2730000.0,
            "Third-largest member of the Local Group of galaxies after Andromeda and the Milky Way."),
        DeepSpaceEntry(listOf("large magellanic", "lmc"), "Large Magellanic Cloud (LMC)", 163000.0,
            "Satellite dwarf galaxy of the Milky Way visible from the Southern Hemisphere."),
        DeepSpaceEntry(listOf("gn-z11"), "GN-z11", 13400000000.0,
            "One of the oldest and most distant high-redshift galaxies observed in the early universe."),
        DeepSpaceEntry(listOf("jades-gs-z14", "z14"), "JADES-GS-z14-0", 13500000000.0,
            "Record-breaking distant galaxy confirmed by JWST, seen as it existed less than 300 million years after the Big Bang."),
        DeepSpaceEntry(listOf("observable universe", "edge of universe", "size of universe"), "Observable Universe", 46500000000.0,
            "The sphere of space from which light has had time to reach Earth since the Big Bang 13.8 billion years ago—spanning ~93 billion light-years in diameter.")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#070B14"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Top Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#0D1322"))
            setPadding(24, 24, 24, 24)
        }

        val titleText = TextView(this).apply {
            text = "ZYNEX SPACE AI"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        topBar.addView(titleText)

        topBar.addView(makeChipButton("+ New") {
            chatContainer.removeAllViews()
            addWelcomeCard()
        })
        topBar.addView(makeChipButton("Tools") { showToolsDialog() })
        topBar.addView(makeChipButton("API Key") { showApiKeyDialog() })

        root.addView(topBar)

        // Quick Access Strip
        val modeScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(16, 12, 16, 12)
        }
        val modeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val modes = listOf("AI Chat", "Space Explorer", "Code Assistant", "Image Creator")
        for (m in modes) {
            modeRow.addView(makeChipButton(m) {
                currentMode = m
                modeBanner.text = "Active Module: $m  •  Solar System + Deep Space + Live AI"
            })
        }
        modeScroll.addView(modeRow)
        root.addView(modeScroll)

        modeBanner = TextView(this).apply {
            text = "Active Module: AI Chat  •  Solar System + Deep Space + Live AI"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 12f
            setPadding(28, 4, 28, 12)
        }
        root.addView(modeBanner)

        // Chat Scroll Area
        chatScrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
            setPadding(24, 8, 24, 16)
        }
        chatContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        chatScrollView.addView(chatContainer)
        root.addView(chatScrollView)

        addWelcomeCard()

        // Bottom Input Bar
        val inputBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#0D1322"))
            setPadding(20, 16, 20, 20)
        }

        promptInput = EditText(this).apply {
            hint = "Ask distance between any planets, stars, galaxies..."
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            textSize = 15f
            background = roundedBox("#162036", "#263554", 24)
            setPadding(28, 20, 28, 20)
            imeOptions = EditorInfo.IME_ACTION_SEND
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEND) {
                    handleSend()
                    true
                } else false
            }
        }
        inputBar.addView(promptInput)

        val sendBtn = Button(this).apply {
            text = "Send"
            setTextColor(Color.parseColor("#070B14"))
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBox("#38BDF8", "#38BDF8", 24)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.leftMargin = 14
            layoutParams = lp
            setOnClickListener { handleSend() }
        }
        inputBar.addView(sendBtn)

        root.addView(inputBar)
        setContentView(root)
    }

    private fun addWelcomeCard() {
        addMessageBubble(
            "ZYNEX SPACE AI v2.0",
            "Ask anything across the universe:\n" +
            "• Planet-to-planet distances (e.g., \"Distance between Mars and Jupiter\" or \"Earth to Neptune\")\n" +
            "• Moons, dwarf planets & spacecraft (e.g., \"Titan\", \"Voyager 1\", \"Pluto to Earth\")\n" +
            "• Deep space: stars, exoplanets, black holes & galaxies (e.g., \"Proxima Centauri\", \"Andromeda\", \"Sagittarius A*\")\n" +
            "• Tap [API Key] in the top bar to connect a free Gemini API key for unlimited open-ended answers!",
            isUser = false
        )
    }

    private fun handleSend() {
        val query = promptInput.text.toString().trim()
        if (query.isEmpty()) return
        promptInput.setText("")

        addMessageBubble("You", query, isUser = true)

        val apiKey = getSavedApiKey()
        if (apiKey.isNotEmpty()) {
            addMessageBubble("ZYNEX ($currentMode)", "Querying live cosmic intelligence...", isUser = false)
            val loadingView = chatContainer.getChildAt(chatContainer.childCount - 1)
            queryGeminiApi(apiKey, query) { aiReply ->
                runOnUiThread {
                    chatContainer.removeView(loadingView)
                    if (aiReply != null) {
                        addMessageBubble("ZYNEX ($currentMode • Live AI)", aiReply, isUser = false)
                    } else {
                        addMessageBubble("ZYNEX ($currentMode • Offline Engine)", generateOfflineAnswer(query), isUser = false)
                    }
                }
            }
        } else {
            addMessageBubble("ZYNEX ($currentMode)", generateOfflineAnswer(query), isUser = false)
        }
    }

    private fun generateOfflineAnswer(rawQuery: String): String {
        val q = rawQuery.lowercase(Locale.ROOT).trim()

        // 1. Check for ANY pair of Solar System bodies (planet-to-planet, moon-to-planet, etc.)
        val matchedBodies = solarBodies.filter { body ->
            Regex("\\b${Regex.escape(body.name)}\\b").containsMatchIn(q)
        }.distinctBy { it.distanceFromSunKm to it.name }

        if (matchedBodies.size >= 2) {
            val a = matchedBodies[0]
            val b = matchedBodies[1]
            val avgDistKm = abs(a.distanceFromSunKm - b.distanceFromSunKm)
            val minDistKm = abs(a.distanceFromSunKm - b.distanceFromSunKm)
            val maxDistKm = a.distanceFromSunKm + b.distanceFromSunKm
            val au = avgDistKm / 149597870.7
            val lightMinutes = avgDistKm / 299792.458 / 60.0

            return buildString {
                append("Distance: ${cap(a.name)} ↔ ${cap(b.name)}\n\n")
                if (a.name == "earth" && b.name == "moon" || a.name == "moon" && b.name == "earth") {
                    append("• Average Orbital Distance: 384,400 km (238,855 miles)\n")
                    append("• Light Travel Time: ~1.28 seconds\n")
                    append("• Perigee (Closest): ~363,300 km | Apogee (Farthest): ~405,500 km")
                } else {
                    append("• Orbital Separation (Conjunction / Closest Approach): ${formatKm(minDistKm)}\n")
                    append("• Opposition / Farthest Separation (Opposite sides of Sun): ${formatKm(maxDistKm)}\n")
                    append("• Astronomical Units (Closest): ${String.format(Locale.US, "%.2f", au)} AU\n")
                    append("• Light Travel Time (Closest): ${String.format(Locale.US, "%.1f", lightMinutes)} minutes")
                }
            }
        }

        // 2. Check Deep Space Catalog (stars, black holes, nebulae, exoplanets, galaxies, universe)
        for (entry in deepSpaceCatalog) {
            if (entry.keywords.any { kw -> q.contains(kw) }) {
                return buildString {
                    append("${entry.title}\n\n")
                    if (entry.distanceLy != null && entry.distanceLy > 0.0) {
                        val km = entry.distanceLy * 9.4607e12
                        val parsecs = entry.distanceLy / 3.26156
                        append("• Distance from Earth: ${formatNumber(entry.distanceLy)} light-years (${formatNumber(parsecs)} parsecs)\n")
                        append("• Distance in Kilometres: ${formatScientificKm(km)}\n")
                    }
                    append("• Overview: ${entry.details}")
                }
            }
        }

        // 3. Check Single Solar System Body
        if (matchedBodies.size == 1) {
            val b = matchedBodies[0]
            val au = b.distanceFromSunKm / 149597870.7
            val distFromEarthKm = abs(b.distanceFromSunKm - 149600000.0)
            return buildString {
                append("${cap(b.name)} (${b.category})\n\n")
                if (b.name != "sun") {
                    append("• Average Distance from Sun: ${formatKm(b.distanceFromSunKm)} (${String.format(Locale.US, "%.2f", au)} AU)\n")
                    if (b.name != "earth") {
                        append("• Closest Distance to Earth: ${formatKm(distFromEarthKm)}\n")
                    }
                }
                append("• Diameter: ${formatKm(b.diameterKm)}\n")
                append("• Details: ${b.description}")
            }
        }

        // 4. Unit Conversions (light-years, AU, parsecs, miles -> km)
        val numMatch = Regex("([0-9]+(?:\\.[0-9]+)?)\\s*(light\\s*years?|ly|au|astronomical\\s*units?|parsecs?|pc|miles?|mi)\\b").find(q)
        if (numMatch != null) {
            val value = numMatch.groupValues[1].toDoubleOrNull() ?: 1.0
            val unit = numMatch.groupValues[2]
            val km = when {
                unit.startsWith("light") || unit == "ly" -> value * 9.4607304725808e12
                unit.startsWith("au") || unit.startsWith("astronomical") -> value * 149597870.7
                unit.startsWith("parsec") || unit == "pc" -> value * 3.085677581491367e13
                else -> value * 1.609344
            }
            return "Cosmic Unit Conversion:\n• Input: $value $unit\n• Kilometres: ${formatScientificKm(km)}\n• Light-years: ${String.format(Locale.US, "%.6f", km / 9.4607304725808e12)} ly"
        }

        // 5. General Cosmology Topics
        if (q.contains("black hole")) {
            return "Black Holes:\n• Stellar-mass black holes form when massive stars collapse (3 to 50+ solar masses).\n• Sagittarius A* (Milky Way center): 4.3 million solar masses, 26,670 light-years away.\n• M87*: 6.5 billion solar masses, 53.5 million light-years away.\n• TON 618: ~40–66 billion solar masses, 10.4 billion light-years away."
        }
        if (q.contains("big bang") || q.contains("age of universe")) {
            return "The Universe:\n• Age: ~13.8 billion years.\n• Observable Diameter: ~93 billion light-years (46.5 billion light-years radius).\n• Estimated Galaxies: ~2 trillion galaxies across the observable cosmos."
        }

        return "Offline Cosmic Engine:\nI couldn't match a specific object in \"$rawQuery\".\n\nTry asking:\n• \"Distance between Saturn and Neptune\"\n• \"Proxima Centauri\" or \"Andromeda Galaxy\"\n• \"Sagittarius A*\" or \"Pillars of Creation\"\n• \"Convert 4.24 light years to km\"\n\nOr tap [API Key] in the top bar to link a free Google Gemini API key so ZYNEX can answer any question in the universe!"
    }

    private fun queryGeminiApi(apiKey: String, prompt: String, callback: (String?) -> Unit) {
        Thread {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    connectTimeout = 15000
                    readTimeout = 20000
                    doOutput = true
                }

                val systemPrompt = "You are ZYNEX SPACE AI (Active Mode: $currentMode), an expert astrophysics, space exploration, and scientific assistant. Give clear, accurate, concise answers using kilometres and light-years where relevant."
                val payload = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().put("text", "$systemPrompt\n\nUser: $prompt"))
                            })
                        })
                    })
                }

                OutputStreamWriter(conn.outputStream, "UTF-8").use { it.write(payload.toString()) }

                if (conn.responseCode in 200..299) {
                    val responseText = BufferedReader(InputStreamReader(conn.inputStream, "UTF-8")).use { it.readText() }
                    val json = JSONObject(responseText)
                    val reply = json.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                    callback(reply.trim())
                } else {
                    callback(null)
                }
            } catch (e: Exception) {
                callback(null)
            }
        }.start()
    }

    private fun showToolsDialog() {
        val options = arrayOf(
            "Compare Earth ↔ Mars Distance",
            "Compare Jupiter ↔ Saturn Distance",
            "Explore Andromeda Galaxy (M31)",
            "Explore Sagittarius A* Black Hole",
            "Size of the Observable Universe"
        )
        AlertDialog.Builder(this)
            .setTitle("ZYNEX Quick Cosmic Probes")
            .setItems(options) { _, which ->
                promptInput.setText(options[which])
                handleSend()
            }
            .show()
    }

    private fun showApiKeyDialog() {
        val input = EditText(this).apply {
            hint = "Paste Google Gemini API key (AIza...)"
            setText(getSavedApiKey())
        }
        AlertDialog.Builder(this)
            .setTitle("Connect Live AI (Optional)")
            .setMessage("Add a free Google AI Studio Gemini API key to unlock unlimited answers beyond the built-in cosmic catalog.")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                getSharedPreferences("zynex_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("gemini_api_key", input.text.toString().trim())
                    .apply()
                Toast.makeText(this, "API Key saved!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Clear") { _, _ ->
                getSharedPreferences("zynex_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .remove("gemini_api_key")
                    .apply()
                Toast.makeText(this, "Switched to Offline Cosmic Engine", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun getSavedApiKey(): String {
        return getSharedPreferences("zynex_prefs", Context.MODE_PRIVATE)
            .getString("gemini_api_key", "") ?: ""
    }

    private fun addMessageBubble(sender: String, body: String, isUser: Boolean) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBox(
                if (isUser) "#1E3A5F" else "#11192C",
                if (isUser) "#38BDF8" else "#1E293B",
                20
            )
            setPadding(24, 18, 24, 18)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = 16
            layoutParams = lp
        }

        val senderView = TextView(this).apply {
            text = sender
            setTextColor(if (isUser) Color.parseColor("#7DD3FC") else Color.parseColor("#38BDF8"))
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
        }
        val bodyView = TextView(this).apply {
            text = body
            setTextColor(Color.parseColor("#F1F5F9"))
            textSize = 14.5f
            setPadding(0, 6, 0, 0)
        }

        card.addView(senderView)
        card.addView(bodyView)
        chatContainer.addView(card)

        chatScrollView.post { chatScrollView.fullScroll(View.FOCUS_DOWN) }
    }

    private fun makeChipButton(label: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBox("#162036", "#2B3B5E", 18)
            setPadding(22, 12, 22, 12)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.rightMargin = 10
            layoutParams = lp
            setOnClickListener { onClick() }
        }
    }

    private fun roundedBox(fillHex: String, strokeHex: String, radiusDp: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            setStroke(2, Color.parseColor(strokeHex))
            cornerRadius = radiusDp * resources.displayMetrics.density
        }
    }

    private fun formatKm(km: Double): String {
        return when {
            km >= 1e9 -> String.format(Locale.US, "%.3f billion km", km / 1e9)
            km >= 1e6 -> String.format(Locale.US, "%.2f million km", km / 1e6)
            else -> String.format(Locale.US, "%,.0f km", km)
        }
    }

    private fun formatScientificKm(km: Double): String {
        return when {
            km >= 1e12 -> String.format(Locale.US, "%.2f trillion km", km / 1e12)
            km >= 1e9 -> String.format(Locale.US, "%.2f billion km", km / 1e9)
            km >= 1e6 -> String.format(Locale.US, "%.2f million km", km / 1e6)
            else -> String.format(Locale.US, "%,.0f km", km)
        }
    }

    private fun formatNumber(v: Double): String {
        return when {
            v >= 1e9 -> String.format(Locale.US, "%.2f billion", v / 1e9)
            v >= 1e6 -> String.format(Locale.US, "%.2f million", v / 1e6)
            v >= 1000 -> String.format(Locale.US, "%,.0f", v)
            else -> String.format(Locale.US, "%.2f", v)
        }
    }

    private fun cap(s: String): String {
        return s.split(" ").joinToString(" ") { w ->
            w.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
        }
    }
}
