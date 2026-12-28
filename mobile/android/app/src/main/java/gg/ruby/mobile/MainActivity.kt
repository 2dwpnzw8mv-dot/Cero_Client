package gg.ruby.mobile

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 10, 15)
    private val panel = Color.rgb(20, 21, 29)
    private val red = Color.rgb(239, 41, 69)
    private lateinit var content: LinearLayout
    private var page = "HOME"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showApp()
    }

    private fun showApp() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(bg) }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(20, 18, 20, 12) }
        header.addView(label("R", 34, red, true))
        header.addView(label(" RUBY", 22, Color.WHITE, true))
        header.addView(label("  MOBILE", 10, Color.LTGRAY, true))
        root.addView(header)
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 8, 18, 18) }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(8, 8, 8, 12); setBackgroundColor(panel) }
        listOf("HOME", "VERSIONS", "TOUCH", "SETTINGS").forEach { name ->
            val b = Button(this).apply { text = name; textSize = 10f; setTextColor(if (page == name) red else Color.LTGRAY); setBackgroundColor(Color.TRANSPARENT); setOnClickListener { page = name; render() } }
            nav.addView(b, LinearLayout.LayoutParams(0, -2, 1f))
        }
        root.addView(nav)
        setContentView(root)
        render()
    }

    private fun label(value: String, size: Int, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = value; textSize = size.toFloat(); setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun card(title: String, body: String) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 16, 18, 16); setBackgroundColor(panel) }
        box.addView(label(title, 17, Color.WHITE, true))
        box.addView(label(body, 12, Color.LTGRAY).apply { setPadding(0, 8, 0, 0) })
        val p = LinearLayout.LayoutParams(-1, -2); p.bottomMargin = 12
        content.addView(box, p)
    }

    private fun render() {
        content.removeAllViews()
        when (page) {
            "HOME" -> {
                card("WELCOME TO RUBY", "Your Minecraft companion, built for mobile.")
                card("MOBILE BUILD · 0.1.0", "Native Android foundation. Game installation and launching are not connected yet.")
                card("YOUR INSTANCES", "Instance management will appear here once the mobile game backend is integrated.")
            }
            "VERSIONS" -> {
                card("MINECRAFT VERSIONS", "Version catalogue and installation are coming next. This screen does not install game files yet.")
                card("SUPPORTED TARGET", "Minecraft Java on Android requires a compatible runtime and renderer. Compatibility will be detected per device.")
            }
            "TOUCH" -> {
                card("TOUCH CONTROLS", "Adjust the mobile control layout. These are saved UI preferences in this prototype.")
                toggle("Show movement pad", true)
                toggle("Show jump button", true)
                toggle("Show interaction buttons", true)
                card("LOOK SENSITIVITY", "Touch sensitivity")
                val seek = SeekBar(this).apply { max = 100; progress = 55 }
                content.addView(seek)
                card("CONTROL PRESET", "Choose a layout preset")
                val spinner = Spinner(this)
                spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Classic", "Compact", "Custom"))
                content.addView(spinner)
            }
            else -> {
                card("RENDERER", "Renderer choices will only be enabled when verified as supported on this device.")
                val spinner = Spinner(this)
                spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Automatic (recommended)", "MobileGlues (when available)", "Zink (when available)"))
                content.addView(spinner)
                card("JAVA RUNTIME", "Runtime detection and version-specific selection are not connected yet.")
                toggle("Check for RUBY updates", true)
                card("ABOUT", "RUBY Mobile 0.1.0 · Android")
            }
        }
    }

    private fun toggle(name: String, initial: Boolean) {
        val sw = Switch(this).apply { text = name; isChecked = initial; setTextColor(Color.WHITE); setPadding(4, 8, 4, 8) }
        content.addView(sw)
    }
}
