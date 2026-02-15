package com.example.loantracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.loantracker.data.Loan
import com.example.loantracker.data.LoanEntity
import com.example.loantracker.ui.theme.Green
import com.example.loantracker.ui.theme.Red
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanScreen(
    viewModel: LoanViewModel,
    customerName: String?,
    loanId: Int?,
    type: String,
    onLoanAdded: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var personName by remember { mutableStateOf(customerName ?: "") }
    var amountStr by remember { mutableStateOf("") }
    var loanType by remember { mutableStateOf(type) }
    var remarks by remember { mutableStateOf("") }

    var selectedDate by remember { mutableStateOf(getTodayPlaceholder()) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(loanId) {
        loanId?.let {
            val loan = viewModel.getLoanById(it)
            loan?.let {
                personName = loan.personName
                amountStr = loan.amount.toString()
                loanType = loan.type
                remarks = loan.remarks ?: ""
                selectedDate = loan.date
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        val confirmEnabled = remember {
            derivedStateOf { datePickerState.selectedDateMillis != null }
        }
        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        datePickerState.selectedDateMillis?.let {
                            selectedDate = sdf.format(Date(it))
                        }
                    },
                    enabled = confirmEnabled.value
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Box(modifier = Modifier.background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surface)))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                value = personName,
                onValueChange = { personName = it },
                label = { Text("Person Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                readOnly = customerName != null
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amountStr,
                onValueChange = { amountStr = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount (Rs)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = { Text("Remarks") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
            ) {
                FilterChip(
                    selected = loanType == "TAKEN",
                    onClick = { loanType = "TAKEN" },
                    label = { Text("Loan Taken") },
                    shape = RoundedCornerShape(16.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Red,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )

                FilterChip(
                    selected = loanType == "GIVEN",
                    onClick = { loanType = "GIVEN" },
                    label = { Text("Loan Given") },
                    shape = RoundedCornerShape(16.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Green,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = selectedDate,
                onValueChange = { /* read-only for now */ },
                label = { Text("Date (YYYY-MM-DD)") },
                readOnly = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = "Select date")
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val amount = amountStr.toDoubleOrNull() ?: 0.0
                    if (personName.isNotBlank() && amount > 0) {
                        scope.launch {
                            if (loanId == null) {
                                val loan = LoanEntity(
                                    personName = personName.trim(),
                                    amount = amount,
                                    type = loanType,
                                    date = selectedDate,
                                    dueDate = selectedDate, // you can change this later
                                    remarks = remarks
                                )
                                viewModel.insertLoan(loan)
                            } else {
                                val loan = Loan(
                                    id = loanId,
                                    personName = personName.trim(),
                                    amount = amount,
                                    type = loanType,
                                    date = selectedDate,
                                    dueDate = selectedDate, // you can change this later
                                    remarks = remarks
                                )
                                viewModel.updateLoan(loan)
                            }
                        }
                        onLoanAdded()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                enabled = personName.isNotBlank() && amountStr.toDoubleOrNull() != null && amountStr.toDouble() > 0
            ) {
                Text(if (loanId == null) "Add Loan" else "Update Loan", color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

private fun getTodayPlaceholder(): String {
    val calendar = Calendar.getInstance()
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(calendar.time)
}
