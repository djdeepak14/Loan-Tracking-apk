package com.example.loantracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val personName: String,
    val amount: Double,
    val type: String,
    val date: String,
    val dueDate: String,
    val isPaid: Boolean = false,
    val remarks: String? = null
)
