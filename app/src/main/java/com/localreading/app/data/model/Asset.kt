package com.localreading.app.data.model

data class Asset(
    val id: String,
    val lessonId: String,
    val assetType: String,
    val fileName: String,
    val mimeType: String? = null,
    val localPath: String,
    val sortOrder: Int = 0,
    val role: String = "main",
    val pageIndex: Int? = null
)
