package com.example.data.model

import java.util.UUID

data class StudentFeedback(
    val id: String = UUID.randomUUID().toString(),
    val studentName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)
