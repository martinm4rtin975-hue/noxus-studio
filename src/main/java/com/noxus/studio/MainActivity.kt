
package com.noxus.studio

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private lateinit var content: LinearLayout
    private lateinit var editor: EditText
    private var activeFile = "main.pwn"

    private val bg = Color.rgb(13, 17, 28)
    private val panel = Color.rgb(23, 29, 44)
    private val accent = Color.rgb(120, 90, 255)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 14, 14, 10)
            setBackgroundColor(bg)
        }

        val header = TextView(this).apply {
            text = "NOXUS STUDIO"
            textSize = 23f
            setTextColor(white)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(8, 15, 8, 15)
        }
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "ANDROID CODE EDITOR  •  V1.0"
            textSize = 10f
            setTextColor(accent)
            setPadding(8, 0, 8, 15)
        }
        root.addView(subtitle)

        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        listOf("EDITOR", "FILES", "TERMINAL").forEach { page ->
            val button = Button(this).apply {
                text = page
                textSize = 10f
                setTextColor(white)
                setOnClickListener { showPage(page) }
            }
            nav.addView(button, LinearLayout.LayoutParams(
                0, 48, 1f
            ))
        }

        root.addView(nav)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 15, 5, 5)
        }

        root.addView(content, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        setContentView(root)
        showPage("EDITOR")
    }

    private fun showPage(page: String) {
        content.removeAllViews()

        when (page) {
            "EDITOR" -> showEditor()
            "FILES" -> showFiles()
            "TERMINAL" -> showTerminal()
        }
    }

    private fun showEditor() {
        val title = TextView(this).apply {
            text = "●  $activeFile"
            textSize = 14f
            setTextColor(accent)
            setPadding(8, 10, 8, 15)
        }
        content.addView(title)

        editor = EditText(this).apply {
            setTextColor(Color.rgb(220, 225, 240))
            setHintTextColor(Color.GRAY)
            hint = "// Write your code here..."
            textSize = 13f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.TOP or Gravity.START
            setPadding(12, 12, 12, 12)
            setBackgroundColor(panel)
            minLines = 15
            setHorizontallyScrolling(true)
            inputType = 147457
        }

        content.addView(editor, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        val save = Button(this).apply {
            text = "SAVE FILE"
            setTextColor(white)
            setBackgroundColor(accent)
            setOnClickListener {
                try {
                    openFileOutput(activeFile, MODE_PRIVATE).use {
                        it.write(editor.text.toString().toByteArray())
                    }
                    Toast.makeText(
                        this@MainActivity,
                        "File saved!",
                        Toast.LENGTH_SHORT
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        e.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        content.addView(save)
    }

    private fun showFiles() {
        val title = TextView(this).apply {
            text = "PROJECT FILES"
            textSize = 17f
            setTextColor(white)
        }
        content.addView(title)

        val create = Button(this).apply {
            text = "+ NEW FILE"
            setOnClickListener {
                activeFile = "new_file.pwn"
                openFileOutput(activeFile, MODE_PRIVATE).close()
                showPage("FILES")
            }
        }
        content.addView(create)

        val files = filesDir.listFiles() ?: emptyArray()

        if (files.isEmpty()) {
            addLabel("No files found.")
        }

        files.forEach { file ->
            val item = TextView(this).apply {
                text = "  📄  ${file.name}"
                textSize = 14f
                setTextColor(white)
                setPadding(12, 18, 12, 18)
                setOnClickListener {
                    activeFile = file.name
                    editorContent(file.name)
                    showPage("EDITOR")
                }
            }
            content.addView(item)
        }
    }

    private fun editorContent(name: String) {
        try {
            val data = openFileInput(name).bufferedReader().use {
                it.readText()
            }
            showPage("EDITOR")
            editor.setText(data)
        } catch (_: Exception) {
        }
    }

    private fun showTerminal() {
        addLabel("NOXUS TERMINAL")
        addLabel("")
        addLabel("Terminal interface")
        addLabel("Status: Initializing")
        addLabel("")
        addLabel("Welcome to NOXUS STUDIO.")
        addLabel("Command execution will be added")
        addLabel("in a future version.")
    }

    private fun addLabel(value: String) {
        val label = TextView(this).apply {
            text = value
            textSize = 13f
            setTextColor(white)
            setPadding(8, 10, 8, 10)
            typeface = Typeface.MONOSPACE
        }
        content.addView(label)
    }
}
