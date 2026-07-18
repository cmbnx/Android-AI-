package com.example.xuexiapp.feature.subject

enum class Subject(val displayName: String) {
    CHINESE("语文"),
    MATH("数学"),
    ENGLISH("英语"),
    SCIENCE("科学"),
    OTHER("其他");

    companion object {
        val ordered = entries.toList()
    }
}
