package com.projectpilot.ai.utils

import android.content.Context
import com.projectpilot.ai.data.network.ProjectCodeResponse
import net.lingala.zip4j.ZipFile
import java.io.File

object ZipGeneratorService {

    fun generateProjectZip(context: Context, codeResponse: ProjectCodeResponse): File? {
        val rootDir = File(context.cacheDir, "generated_projects")
        if (rootDir.exists()) rootDir.deleteRecursively()
        rootDir.mkdirs()

        val projectDir = File(rootDir, codeResponse.projectName)
        projectDir.mkdirs()

        codeResponse.folders.forEach { folder ->
            val dir = File(projectDir, folder.path)
            dir.mkdirs()
            folder.files.forEach { file ->
                val f = File(dir, file.filename)
                f.writeText(file.code)
            }
        }

        val zipFile = File(context.cacheDir, "${codeResponse.projectName}.zip")
        if (zipFile.exists()) zipFile.delete()

        try {
            ZipFile(zipFile).addFolder(projectDir)
            return zipFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
