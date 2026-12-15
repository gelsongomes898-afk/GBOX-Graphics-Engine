
package com.gbox.graphicsengine

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private val purple = Color.rgb(174, 92, 255)
    private val backgroundColor = Color.rgb(10, 10, 15)
    private val options = linkedMapOf(
        "Gray Sky" to false,
        "Fog Reduction" to true,
        "Shadow Reduction" to true,
        "Low Texture Quality" to true,
        "Grass Reduction" to true,
        "Anti-Aliasing Control" to false,
        "Low Render Distance" to true,
        "Low Effects" to true
    )

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(backgroundColor)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "GBOX GRAPHICS ENGINE"
            textSize = 25f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }
        content.addView(title)

        val subtitle = TextView(this).apply {
            text = "BETA 0.1 • GRAPHICS CONTROL"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        content.addView(subtitle)

        status = TextView(this).apply {
            text = "ENGINE READY • CONFIGURAÇÕES LOCAIS"
            textSize = 13f
            setTextColor(Color.GREEN)
            setPadding(0, 12, 0, 20)
        }
        content.addView(status)

        addSection(content, "GRAPHICS PROFILES")

        listOf("LOW", "ULTRA LOW", "EXTREME").forEach { profile ->
            val button = Button(this).apply {
                text = profile
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(65, 30, 100))
                setOnClickListener {
                    applyProfile(profile)
                }
            }
            content.addView(button)
        }

        addSection(content, "INDIVIDUAL GRAPHICS OPTIONS")

        options.forEach { (name, enabled) ->
            val check = Switch(this).apply {
                text = name
                isChecked = enabled
                textSize = 15f
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(purple)
                setPadding(0, 10, 0, 10)

                setOnCheckedChangeListener { _, checked ->
                    options[name] = checked
                    status.text = "$name: ${if (checked) "ON" else "OFF"}"
                    status.setTextColor(purple)
                }
            }
            content.addView(check)
        }

        addSection(content, "FPS MONITOR")

        val fps = TextView(this).apply {
            text = "Physical display: ${getRefreshRate()} Hz\n" +
                "Virtual target: 180 FPS\n" +
                "FPS measurement: Not connected"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 20)
        }
        content.addView(fps)

        val note = TextView(this).apply {
            text = "Note: Graphics switches currently save " +
                "local interface settings. They do not yet " +
                "modify Roblox rendering or unlock FPS."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 12, 0, 20)
        }
        content.addView(note)

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun addSection(parent: LinearLayout, name: String) {
        val label = TextView(this).apply {
            text = name
            textSize = 17f
            setTextColor(purple)
            setPadding(0, 24, 0, 12)
        }
        parent.addView(label)
    }

    private fun applyProfile(profile: String) {
        when (profile) {
            "LOW" -> options.keys.forEach {
                options[it] = false
            }
            "ULTRA LOW", "EXTREME" -> options.keys.forEach {
                options[it] = true
            }
        }
        buildInterface()
        status.text = "PROFILE $profile SELECTED"
    }

    private fun getRefreshRate(): Int {
        return if (android.os.Build.VERSION.SDK_INT >= 30) {
            display?.refreshRate?.toInt() ?: 60
        } else {
            60
        }
    }
}
