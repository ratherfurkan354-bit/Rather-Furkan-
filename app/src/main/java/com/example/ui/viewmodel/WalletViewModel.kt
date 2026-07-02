package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Transaction
import com.example.data.model.User
import com.example.data.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalletViewModel(private val repository: WalletRepository) : ViewModel() {

    val userState: StateFlow<User?> = repository.user
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val transactionsState: StateFlow<List<Transaction>> = repository.transactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    private val _isAuthenticating = MutableStateFlow(false)
    val isAuthenticating: StateFlow<Boolean> = _isAuthenticating.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _rechargeStatus = MutableStateFlow<Boolean?>(null) // null = idle, true = success, false = failure
    val rechargeStatus: StateFlow<Boolean?> = _rechargeStatus.asStateFlow()

    private val _paymentStatus = MutableStateFlow<Boolean?>(null) // null = idle, true = success, false = failure
    val paymentStatus: StateFlow<Boolean?> = _paymentStatus.asStateFlow()

    fun sendOtp(mobileNumber: String) {
        if (mobileNumber.length < 10) {
            _errorMessage.value = "Please enter a valid 10-digit mobile number"
            return
        }
        viewModelScope.launch {
            _isAuthenticating.value = true
            _errorMessage.value = null
            // Simulate API delay
            kotlinx.coroutines.delay(1000)
            _otpSent.value = true
            _isAuthenticating.value = false
        }
    }

    fun verifyOtpAndLogin(mobileNumber: String, otp: String) {
        if (otp != "123456" && otp != "1234") {
            _errorMessage.value = "Invalid OTP. Use '1234' for demo verification."
            return
        }
        viewModelScope.launch {
            _isAuthenticating.value = true
            _errorMessage.value = null
            try {
                repository.signupUser(mobileNumber)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to create wallet: ${e.localizedMessage}"
            } finally {
                _isAuthenticating.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _otpSent.value = false
            repository.resetAll()
        }
    }

    fun clearErrors() {
        _errorMessage.value = null
    }

    fun clearRechargeStatus() {
        _rechargeStatus.value = null
    }

    fun clearPaymentStatus() {
        _paymentStatus.value = null
    }

    fun rechargeMobile(mobileNumber: String, operator: String, planAmount: Double) {
        if (mobileNumber.length < 10) {
            _errorMessage.value = "Please enter a valid 10-digit phone number"
            return
        }
        if (operator.isBlank()) {
            _errorMessage.value = "Please select a network operator"
            return
        }
        if (planAmount <= 0) {
            _errorMessage.value = "Please select a valid plan"
            return
        }

        viewModelScope.launch {
            _isAuthenticating.value = true
            _errorMessage.value = null
            try {
                val success = repository.performMobileRecharge(mobileNumber, operator, planAmount)
                if (success) {
                    _rechargeStatus.value = true
                } else {
                    _errorMessage.value = "Insufficient wallet balance. Please add money first."
                    _rechargeStatus.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Recharge failed: ${e.localizedMessage}"
                _rechargeStatus.value = false
            } finally {
                _isAuthenticating.value = false
            }
        }
    }

    fun payToUpiId(upiId: String, amount: Double, note: String) {
        if (!upiId.contains("@")) {
            _errorMessage.value = "Please enter a valid UPI ID (e.g. name@bank)"
            return
        }
        if (amount <= 0) {
            _errorMessage.value = "Please enter a valid transfer amount"
            return
        }

        viewModelScope.launch {
            _isAuthenticating.value = true
            _errorMessage.value = null
            try {
                val success = repository.sendPayment(
                    amount = amount,
                    title = "Paid to UPI: $upiId",
                    description = if (note.isBlank()) "P2P Transfer" else note
                )
                if (success) {
                    _paymentStatus.value = true
                } else {
                    _errorMessage.value = "Insufficient wallet balance."
                    _paymentStatus.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Payment failed: ${e.localizedMessage}"
                _paymentStatus.value = false
            } finally {
                _isAuthenticating.value = false
            }
        }
    }

    fun payToContact(contactName: String, contactPhone: String, amount: Double, note: String) {
        if (contactPhone.isBlank()) {
            _errorMessage.value = "Please select or enter a valid contact phone"
            return
        }
        if (amount <= 0) {
            _errorMessage.value = "Please enter a valid transfer amount"
            return
        }

        viewModelScope.launch {
            _isAuthenticating.value = true
            _errorMessage.value = null
            try {
                val success = repository.sendPayment(
                    amount = amount,
                    title = "Paid to $contactName",
                    description = "Mobile: $contactPhone | ${if (note.isBlank()) "Contact Transfer" else note}"
                )
                if (success) {
                    _paymentStatus.value = true
                } else {
                    _errorMessage.value = "Insufficient wallet balance."
                    _paymentStatus.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Payment failed: ${e.localizedMessage}"
                _paymentStatus.value = false
            } finally {
                _isAuthenticating.value = false
            }
        }
    }

    // Interactive simulator function to add test money to wallet (e.g. received via QR scan simulation)
    fun simulateReceivePayment(amount: Double, senderName: String, note: String) {
        if (amount <= 0) return
        viewModelScope.launch {
            repository.addMoney(
                amount = amount,
                description = "Received from $senderName" + (if (note.isNotBlank()) " ($note)" else "")
            )
        }
    }
}
