package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class User(
    @PrimaryKey val id: Int = 1,
    val mobileNumber: String,
    val upiId: String,
    val walletBalance: Double
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "CREDIT" or "DEBIT"
    val title: String,
    val amount: Double,
    val fee: Double = 0.0,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
