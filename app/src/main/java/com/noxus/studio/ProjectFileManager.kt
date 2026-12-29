
package com.noxus.studio

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import java.io.File

class ProjectFileManager(private val activity: Activity) {

    private val projectDirectory =
        File(activity.filesDir, "NOXUS_PROJECTS")

    init {
        if (!projectDirectory.exists()) {
            projectDirectory.mkdirs()
        }
    }

    fun createFile(name: String): File? {
        if (!validName(name)) return null

        return try {
            File(projectDirectory, name).apply {
                if (!exists()) createNewFile()
            }
        } catch (e: Exception) {
            null
        }
    }

    fun listFiles(): List<File> {
        return projectDirectory.listFiles()
            ?.filter { it.isFile }
            ?: emptyList()
    }

    fun readFile(name: String): String? {
        if (!validName(name)) return null

        return try {
            File(projectDirectory, name).readText()
        } catch (e: Exception) {
            null
        }
    }

    fun saveFile(name: String, content: String): Boolean {
        if (!validName(name)) return false

        return try {
            File(projectDirectory, name).writeText(content)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun deleteFile(name: String): Boolean {
        if (!validName(name)) return false

        return try {
            File(projectDirectory, name).delete()
        } catch (e: Exception) {
            false
        }
    }

    fun getProjectDirectory(): File {
        return projectDirectory
    }

    fun exportFile(name: String) {
        if (!validName(name)) return

        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_TITLE, name)
        }

        activity.startActivityForResult(intent, EXPORT_REQUEST)
    }

    fun importFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        activity.startActivityForResult(intent, IMPORT_REQUEST)
    }

    fun importFromUri(uri: Uri, name: String): Boolean {
        if (!validName(name)) return false

        return try {
            activity.contentResolver.openInputStream(uri)?.use { input ->
                File(projectDirectory, name).outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return false

            true
        } catch (e: Exception) {
            false
        }
    }

    fun exportToUri(uri: Uri, name: String): Boolean {
        if (!validName(name)) return false

        return try {
            val file = File(projectDirectory, name)
            if (!file.exists()) return false

            activity.contentResolver.openOutputStream(uri)?.use { output ->
                file.inputStream().use { input ->
                    input.copyTo(output)
                }
            } ?: return false

            true
        } catch (e: Exception) {
            false
        }
    }

    private fun validName(name: String): Boolean {
        return name.isNotBlank() &&
            name != "." &&
            name != ".." &&
            !name.contains("/") &&
            !name.contains("\\")
    }

    companion object {
        const val EXPORT_REQUEST = 201
        const val IMPORT_REQUEST = 202
    }
}
