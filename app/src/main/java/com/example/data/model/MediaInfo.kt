package com.example.data.model

data class MediaInfo(
    val url: String,
    val title: String,
    val uploader: String,
    val duration: String,
    val thumbnailUrl: String,
    val videoOptions: List<QualityOption>,
    val audioOptions: List<QualityOption>
)

data class QualityOption(
    val formatId: String,
    val quality: String,
    val size: String,
    val format: String,
    val hasAudio: Boolean,
    val type: String // "VIDEO" or "AUDIO"
)
