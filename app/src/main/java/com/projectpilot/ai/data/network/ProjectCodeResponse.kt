package com.projectpilot.ai.data.network

import com.google.gson.annotations.SerializedName

data class ProjectCodeResponse(
    @SerializedName("project_name") val projectName: String,
    @SerializedName("folders") val folders: List<FolderStructure>
)

data class FolderStructure(
    @SerializedName("path") val path: String,
    @SerializedName("files") val files: List<FileContent>
)

data class FileContent(
    @SerializedName("filename") val filename: String,
    @SerializedName("code") val code: String
)
