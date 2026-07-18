package com.example.xuexiapp.feature.subject

data class Grade(val level: Int) {
    val displayName: String get() = "${level}年级"

    companion object {
        val all = (1..6).map { Grade(it) }
        val ordered = all
    }
}
