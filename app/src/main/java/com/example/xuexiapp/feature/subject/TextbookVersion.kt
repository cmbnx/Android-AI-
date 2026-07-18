package com.example.xuexiapp.feature.subject

enum class TextbookVersion(val displayName: String) {
    RENJIAO("人教版"),
    SUJIAO("苏教版"),
    HUJIAO("沪教版");

    companion object {
        val ordered = entries.toList()
    }
}
