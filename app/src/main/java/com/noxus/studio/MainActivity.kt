import android.text.InputType
package com.noxus.studio
import android.app.AlertDialog
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.text.Editable
import android.text.Spannable
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.inputmethod.InputType
import android.widget.*
import android.net.Uri
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : Activity() {

    private lateinit var content: LinearLayout
    private lateinit var editor: EditText
    private lateinit var lineNumbers: TextView
    private lateinit var status: TextView

    private var activeFile = "main.pwn"
    private var internalFiles = true

    private val bg = Color.rgb(13, 17, 28)
    private val panel = Color.rgb(23, 29, 44)
    private val accent = Color.rgb(120, 90, 255)
    private val white = Color.WHITE

    private val keywordColor = Color.rgb(86, 156, 214)
    private val stringColor = Color.rgb(206, 145, 120)
    private val commentColor = Color.rgb(106, 153, 85)
    private val numberColor = Color.rgb(181, 206, 168)
    private val functionColor = Color.rgb(220, 220, 170)

    private val keywords = setOf(
        "new", "public", "stock", "forward", "native",
        "if", "else", "while", "for", "return",
        "true", "false", "const", "static",
        "enum", "switch", "case", "break",
        "continue", "sizeof", "do", "default"
    )

    private val codePattern = Regex(
        """//[^\n]*|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'|\b\d+\b|\b[A-Za-z_]\w*\b"""
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 8, 12, 8)
            setBackgroundColor(bg)
        }

        val header = TextView(this).apply {
            text = "NOXUS STUDIO"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            setPadding(8, 14, 8, 8)
        }

        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "ANDROID CODE EDITOR • V2.0"
            textSize = 10f
            setTextColor(accent)
            setPadding(8, 0, 8, 12)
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

            nav.addView(button, LinearLayout.LayoutParams(0, 48, 1f))
        }

        root.addView(nav)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(4, 10, 4, 4)
        }

        root.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        status = TextView(this).apply {
            text = "READY • NOXUS STUDIO"
            textSize = 10f
            setTextColor(accent)
            setPadding(8, 8, 8, 8)
        }

        root.addView(status)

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
            setPadding(8, 8, 8, 12)
        }

        content.addView(title)

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addToolbarButton(toolbar, "OPEN") {
            openDocument()
        }

        addToolbarButton(toolbar, "SAVE") {
            saveInternal()
        }

        addToolbarButton(toolbar, "COMPILE") {
            compilePawn()
        }

        content.addView(toolbar)

        val editorArea = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(panel)
        }

        lineNumbers = TextView(this).apply {
            text = "1"
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.GRAY)
            setPadding(8, 12, 8, 12)
            gravity = Gravity.TOP or Gravity.END
        }

        editor = EditText(this).apply {
            setTextColor(Color.rgb(220, 225, 240))
            setHintTextColor(Color.GRAY)
            hint = "// Write Pawn code here..."
            textSize = 13f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.TOP or Gravity.START
            setPadding(8, 12, 12, 12)
            setBackgroundColor(Color.TRANSPARENT)
            inputType = InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_FLAG_MULTI_LINE or
                    InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setHorizontallyScrolling(true)
            isVerticalScrollBarEnabled = true
            minLines = 20
        }

        editorArea.addView(
            lineNumbers,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                -1
            )
        )

        editorArea.addView(
            editor,
            LinearLayout.LayoutParams(0, 1, 1f)
        )

        content.addView(
            editorArea,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        editor.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {
                updateLineNumbers()
                highlightCode()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        updateLineNumbers()
        highlightCode()
    }

    private fun addToolbarButton(
        toolbar: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            textSize = 9f
            setTextColor(white)
            setOnClickListener { action() }
        }

        toolbar.addView(
            button,
            LinearLayout.LayoutParams(0, 46, 1f)
        )
    }

    private fun updateLineNumbers() {
        if (!::editor.isInitialized || !::lineNumbers.isInitialized) return

        val count = editor.text.toString().count { it == '\n' } + 1

        lineNumbers.text = (1..count).joinToString("\n")
    }

    private fun highlightCode() {
        if (!::editor.isInitialized) return

        val editable = editor.text
        val source = editable.toString()

        val cursor = editor.selectionStart

        editable.getSpans(
            0, editable.length, ForegroundColorSpan::class.java
        ).forEach {
            editable.removeSpan(it)
        }

        codePattern.findAll(source).forEach { match ->

            val word = match.value

            val color = when {
                word.startsWith("//") -> commentColor
                word.startsWith("\"") || word.startsWith("'") -> stringColor
                word.firstOrNull()?.isDigit() == true -> numberColor
                word in keywords -> keywordColor
                word.matches(Regex("[A-Za-z_]\\w*")) &&
                        source.substring(
                            match.range.last + 1
                        ).trimStart().startsWith("(") -> functionColor
                else -> null
            }

            if (color != null) {
                editable.setSpan(
                    ForegroundColorSpan(color),
                    match.range.first,
                    match.range.last + 1,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }

        if (cursor >= 0 && cursor <= editable.length) {
            editor.setSelection(cursor)
        }
    }

    private fun saveInternal() {
        try {
            openFileOutput(activeFile, MODE_PRIVATE).use {
                it.write(editor.text.toString().toByteArray())
            }

            status.text = "SAVED • $activeFile"
            toast("File berhasil disimpan!")
        } catch (e: Exception) {
            toast("Save error: ${e.message}")
        }
    }

    private fun showFiles() {
        val title = TextView(this).apply {
            text = "PROJECT FILE MANAGER"
            textSize = 17f
            setTextColor(white)
        }

        content.addView(title)

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        addToolbarButton(actions, "NEW FILE") {
            createFile()
        }

        addToolbarButton(actions, "IMPORT FILE") {
            openDocument()
        }

        addToolbarButton(actions, "OPEN FOLDER") {
            openFolder()
        }

        content.addView(actions)

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scroll.addView(list)

        content.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val files = filesDir.listFiles() ?: emptyArray()

        if (files.isEmpty()) {
            addFileLabel(list, "No files found.")
        }

        files.filter { it.isFile }.forEach { file ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val item = TextView(this).apply {
                text = "📄  ${file.name}"
                textSize = 14f
                setTextColor(white)
                setPadding(12, 16, 8, 16)
                setOnClickListener {
                    activeFile = file.name
                    internalFiles = true

                    val data = file.readText()
                    showPage("EDITOR")
                    editor.setText(data)
                }
            }

            row.addView(item, LinearLayout.LayoutParams(0, -2, 1f))

            val delete = TextView(this).apply {
                text = "DELETE"
                textSize = 10f
                setTextColor(Color.rgb(255, 100, 100))
                setPadding(12, 12, 12, 12)

                setOnClickListener {
                    file.delete()
                    showFiles()
                    toast("File dihapus")
                }
            }

            row.addView(delete)
            list.addView(row)
        }
    }

    private fun addFileLabel(parent: LinearLayout, value: String) {
        val label = TextView(this).apply {
            text = value
            setTextColor(white)
            setPadding(12, 20, 12, 20)
        }
        parent.addView(label)
    }

    private fun createFile() {
        val input = EditText(this).apply {
            hint = "example.pwn"
            setSingleLine()
        }

        AlertDialog.Builder(this)
            .setTitle("CREATE NEW FILE")
            .setView(input)
            .setPositiveButton("CREATE") { _, _ ->
                var name = input.text.toString().trim()

                if (name.isNotEmpty()) {
                    if (!name.contains(".")) name += ".pwn"

                    if (name.contains("/") || name.contains("\\")) {
                        toast("Nama file tidak valid")
                        return@setPositiveButton
                    }

                    activeFile = name
                    openFileOutput(name, MODE_PRIVATE).close()
                    showPage("EDITOR")
                    editor.setText("")
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun openDocument() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }

        startActivityForResult(intent, 100)
    }

    private fun openFolder() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
        startActivityForResult(intent, 102)
    }

    private fun saveExternal() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_TITLE, activeFile)
        }

        startActivityForResult(intent, 101)
    }

    private fun compilePawn() {
        if (!activeFile.endsWith(".pwn", true)) {
            toast("Pilih file Pawn (.pwn) terlebih dahulu")
            return
        }

        status.text = "COMPILER NOT INSTALLED"

        AlertDialog.Builder(this)
            .setTitle("PAWN COMPILER")
            .setMessage(
                "Editor sudah siap, tetapi compiler Pawn belum " +
                "disertakan dalam project.\n\n" +
                "Untuk menghasilkan file .amx, kita perlu " +
                "mengintegrasikan pawncc Android yang kompatibel."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showTerminal() {
        addFileLabel(content, "NOXUS TERMINAL")
        addFileLabel(content, "Status: READY")
        addFileLabel(content, "Platform: Android")
        addFileLabel(content, "Language: Pawn")
        addFileLabel(content, "")
        addFileLabel(content, "> Welcome to NOXUS STUDIO")
        addFileLabel(content, "> Compiler integration pending")
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    
    @Deprecated("Deprecated in Android API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) return

        val uri = data?.data ?: return

        when (requestCode) {

            100 -> {
                try {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        val text = stream.bufferedReader().use {
                            it.readText()
                        }

                        activeFile = uri.lastPathSegment
                            ?.substringAfterLast("/")
                            ?: "imported.pwn"

                        showPage("EDITOR")
                        editor.setText(text)
                    }

                    status.text = "FILE OPENED"

                } catch (e: Exception) {
                    toast("Open error: ${e.message}")
                }
            }

            101 -> {
                try {
                    contentResolver.openOutputStream(uri)?.use { output ->
                        output.write(
                            editor.text.toString().toByteArray()
                        )
                    }

                    status.text = "FILE EXPORTED"
                    toast("File berhasil diekspor!")

                } catch (e: Exception) {
                    toast("Export error: ${e.message}")
                }
            }

            102 -> {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )

                    status.text = "FOLDER ACCESS GRANTED"
                    toast("Folder berhasil dipilih!")

                } catch (e: Exception) {
                    toast("Folder error: ${e.message}")
                }
            }
        }
    }
}

    }
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) return

        val uri: Uri = data?.data ?: return

        when (requestCode) {
            100 -> {
                try {
                    contentResolver.openInputStream(uri)?.use { stream ->
                        val text = stream.bufferedReader().use(
                            BufferedReader::readText
                        )

                        activeFile = uri.lastPathSegment
                            ?.substringAfterLast(":")
                            ?.substringAfterLast("/")
                            ?: "imported.pwn"

                        showPage("EDITOR")
                        editor.setText(text)
                    }

                    status.text = "FILE OPENED"
                } catch (e: Exception) {
                    toast("Open error: ${e.message}")
                }
            }

            101 -> {
                try {
                    contentResolver.openOutputStream(uri)?.use {
                        it.write(editor.text.toString().toByteArray())
                    }

                    status.text = "EXPORTED • $activeFile"
                    toast("File berhasil diekspor!")
                } catch (e: Exception) {
                    toast("Export error: ${e.message}")
                }
            }

            102 -> {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )

                status.text = "FOLDER ACCESS GRANTED"
                toast("Folder berhasil dipilih")
            }
        }
    }
}
