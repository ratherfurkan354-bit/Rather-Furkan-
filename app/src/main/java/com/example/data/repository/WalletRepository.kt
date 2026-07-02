package com.example.data.repository

import com.example.data.local.UserDao
import com.example.data.local.TransactionDao
import com.example.data.model.User
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class WalletRepository(
    private val userDao: UserDao,
    private val transactionDao: TransactionDao
) {
    val user: Flow<User?> = userDao.getUserFlow()
    val transactions: Flow<List<Transaction>> = transactionDao.getAllTransactionsFlow()

    suspend fun signupUser(mobileNumber: String): User {
        val upiId = "$mobileNumber@rf"
        // Start user with ₹2000.00 for testing recharges and transfers out of the box!
        val newUser = User(
            mobileNumber = mobileNumber,
            upiId = upiId,
            walletBalance = 2000.00
        )
        userDao.insertOrUpdateUser(newUser)
        
        // Add a welcome transaction
        transactionDao.insertTransaction(
            Transaction(
                type = "CREDIT",
                title = "Welcome Bonus",
                amount = 2000.00,
                description = "Account initialized with demo credits"
            )
        )
        return newUser
    }

    suspend fun addMoney(amount: Double, description: String = "Added via QR / Mock UPI"): Boolean {
        val currentUser = userDao.getUserSync() ?: return false
        val newBalance = currentUser.walletBalance + amount
        userDao.updateBalance(newBalance)
        transactionDao.insertTransaction(
            Transaction(
                type = "CREDIT",
                title = "Money Received",
                amount = amount,
                description = description
            )
        )
        return true
    }

    suspend fun sendPayment(
        amount: Double,
        title: String,
        description: String,
        fee: Double = 0.0
    ): Boolean {
        val currentUser = userDao.getUserSync() ?: return false
        val totalDebit = amount + fee
        if (currentUser.walletBalance < totalDebit) {
            return false // Insufficient balance
        }
        
        val newBalance = currentUser.walletBalance - totalDebit
        userDao.updateBalance(newBalance)
        transactionDao.insertTransaction(
            Transaction(
                type = "DEBIT",
                title = title,
                amount = amount,
                fee = fee,
                description = description
            )
        )
        return true
    }

    suspend fun performMobileRecharge(
        rechargeNumber: String,
        operator: String,
        planAmount: Double
    ): Boolean {
        // Platform fee is flat ₹2
        val fee = 2.0
        return sendPayment(
            amount = planAmount,
            title = "Recharge for $rechargeNumber",
            description = "Operator: $operator | Total includes ₹2.00 Platform Fee",
            fee = fee
        )
    }

    suspend fun resetAll() {
        transactionDao.clearAllTransactions()
    }
}
