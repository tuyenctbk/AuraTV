package com.example.data.model

enum class AppType(val displayName: String) {
    LEANBACK("TV App"),
    SIDELOADED("Sideloaded"),
    SYSTEM("System"),
    WEB_SHORTCUT("Web App")
}

data class StorageInfo(
    val totalBytes: Long,
    val freeBytes: Long,
    val usedBytes: Long,
    val usedPercentage: Float
) {
    fun freeGb(): Double = freeBytes.toDouble() / (1024 * 1024 * 1024)

    fun totalGb(): Double = totalBytes.toDouble() / (1024 * 1024 * 1024)

    fun formatFreeGb(): String = String.format(java.util.Locale.getDefault(), "%.1f GB free", freeGb())

    fun formatTotalGb(): String = String.format(java.util.Locale.getDefault(), "%.1f GB total", totalGb())
}
