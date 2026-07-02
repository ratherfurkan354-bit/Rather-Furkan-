package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.WalletViewModel
import java.util.Locale

data class DemoContact(
    val name: String,
    val phone: String,
    val initials: String,
    val color: Color
)

@Composable
fun PayContactScreen(
    viewModel: WalletViewModel,
    onNavigateBack: () -> Unit
) {
    val userState by viewModel.userState.collectAsState()
    val paymentStatus by viewModel.paymentStatus.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedContact by remember { mutableStateOf<DemoContact?>(null) }
    var transferAmount by remember { mutableStateOf("") }
    var transferNote by remember { mutableStateOf("") }

    val demoContacts = remember {
        listOf(
            DemoContact("Rather Furkan", "9876543210", "RF", Color(0xFF6366F1)),
            DemoContact("Jane Cooper", "9988776655", "JC", Color(0xFF10B981)),
            DemoContact("Wade Warren", "9123456789", "WW", Color(0xFFF43F5E)),
            DemoContact("Bessie Cooper", "9555444333", "BC", Color(0xFFEAB308)),
            DemoContact("Albert Flores", "9000111222", "AF", Color(0xFFEC4899))
        )
    }

    val filteredContacts = demoContacts.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.phone.contains(searchQuery)
    }

    // Handle back redirect upon success
    LaunchedEffect(paymentStatus) {
        if (paymentStatus == true) {
            kotlinx.coroutines.delay(2000)
            viewModel.clearPaymentStatus()
            selectedContact = null
            onNavigateBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("pay_contact_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Pay to Contact",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar / Manual Number Entry
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    // Check if they typed a direct 10 digit number not in contacts
                    if (it.length == 10 && it.all { c -> c.isDigit() } && demoContacts.none { c -> c.phone == it }) {
                        selectedContact = DemoContact("Custom Number", it, "#", Color(0xFF38BDF8))
                        transferAmount = ""
                        transferNote = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_search_input"),
                placeholder = { Text("Search contact or type 10-digit phone...", color = Color(0xFF475569)) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF64748B)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF22D3EE),
                    unfocusedBorderColor = Color(0xFF334155),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "My Contacts",
                fontSize = 14.sp,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Contact List
            LazyColumn(
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredContacts) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedContact = contact
                                transferAmount = ""
                                transferNote = ""
                                viewModel.clearErrors()
                                viewModel.clearPaymentStatus()
                            }
                            .padding(vertical = 12.dp)
                            .testTag("contact_item_${contact.phone}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Initials Avatar
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(contact.color, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.initials,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = contact.name,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "+91 ${contact.phone}",
                                color = Color(0xFF64748B),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Amount Payment Dialog Sheet
        AnimatedVisibility(
            visible = selectedContact != null,
            enter = scaleIn(),
            exit = shrinkOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            selectedContact?.let { contact ->
                Card(
                    modifier = Modifier
                        .width(320.dp)
                        .padding(16.dp)
                        .testTag("contact_payment_dialog"),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF1E293B)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (paymentStatus == true) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Paid",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Transfer Successful!",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Transferred ₹$transferAmount to ${contact.name}",
                                fontSize = 13.sp,
                                color = Color(0xFF94A3B8),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            // Close Button
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = { selectedContact = null }) {
                                    Text(text = "✕", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }

                            // Contact Avatar
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(contact.color, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contact.initials,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 20.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Pay to ${contact.name}",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 16.sp
                            )

                            Text(
                                text = "+91 ${contact.phone}",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            // Amount Input
                            OutlinedTextField(
                                value = transferAmount,
                                onValueChange = {
                                    if (it.all { c -> c.isDigit() || c == '.' }) {
                                        transferAmount = it
                                        viewModel.clearErrors()
                                    }
                                },
                                placeholder = { Text("Amount ₹0.00", color = Color(0xFF475569)) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("transfer_amount_input"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF22D3EE),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Note Input
                            OutlinedTextField(
                                value = transferNote,
                                onValueChange = { transferNote = it },
                                placeholder = { Text("Note (optional)", color = Color(0xFF475569)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF22D3EE),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Wallet Balance: ₹${String.format(Locale.getDefault(), "%,.2f", userState?.walletBalance ?: 0.0)}",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )

                            errorMessage?.let { error ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = error,
                                    color = Color(0xFFEF4444),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    val amountDouble = transferAmount.toDoubleOrNull() ?: 0.0
                                    viewModel.payToContact(contact.name, contact.phone, amountDouble, transferNote)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("pay_contact_submit_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF22D3EE)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Pay Securely",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
