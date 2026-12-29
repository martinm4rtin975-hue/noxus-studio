
package com.noxus.studio

import java.io.File

data class CompileResult(
    val success: Boolean,
    val output: String,
    val outputFile: File?
)

class PawnCompiler(
    private val compilerFile: File
) {

    fun compile(sourceFile: File): CompileResult {

        if (!sourceFile.exists()) {
            return CompileResult(
                false,
                "ERROR: Source file tidak ditemukan.",
                null
            )
        }

        if (!sourceFile.extension.equals("pwn", true)) {
            return CompileResult(
                false,
                "ERROR: File harus berekstensi .pwn.",
                null
            )
        }

        if (!compilerFile.exists() || !compilerFile.canExecute()) {
            return CompileResult(
                false,
                "ERROR: Pawn compiler belum tersedia atau tidak dapat dijalankan.",
                null
            )
        }

        val outputFile = File(
            sourceFile.parentFile,
            sourceFile.nameWithoutExtension + ".amx"
        )

        return try {
            val process = ProcessBuilder(
                compilerFile.absolutePath,
                "-i${sourceFile.parentFile?.absolutePath}",
                "-o${outputFile.absolutePath}",
                sourceFile.absolutePath
            )
                .redirectErrorStream(true)
                .start()

            val output = process.inputStream
                .bufferedReader()
                .use { it.readText() }

            val exitCode = process.waitFor()

            val success = exitCode == 0 && outputFile.exists()

            CompileResult(
                success,
                output.ifBlank {
                    if (success) "Compile berhasil."
                    else "Compile gagal."
                },
                if (success) outputFile else null
            )

        } catch (e: Exception) {
            CompileResult(
                false,
                "ERROR: ${e.message}",
                null
            )
        }
    }
}

