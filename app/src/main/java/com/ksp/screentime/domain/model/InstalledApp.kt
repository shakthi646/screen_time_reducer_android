package com.ksp.screentime.domain.model

data class InstalledApp(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
)
