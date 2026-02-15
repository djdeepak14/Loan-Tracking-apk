
package com.example.loantracker

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.loantracker.data.Loan
import com.example.loantracker.ui.screens.OnboardingScreen
import com.example.loantracker.ui.theme.Green
import com.example.loantracker.ui.theme.LoanTrackerTheme
import com.example.loantracker.ui.theme.Red
import kotlin.math.absoluteValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val prefs = remember { context.getSharedPreferences("LoanTrackerPrefs", Context.MODE_PRIVATE) }
            val isSystemDark = isSystemInDarkTheme()
            val isDarkTheme = remember { mutableStateOf(prefs.getBoolean("DARK_THEME", isSystemDark)) }

            LoanTrackerTheme(darkTheme = isDarkTheme.value) {
                val viewModel: LoanViewModel = viewModel(
                    factory = LoanViewModelFactory(application)
                )
                Navigation(viewModel, isDarkTheme)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Navigation(viewModel: LoanViewModel, isDarkTheme: MutableState<Boolean>) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("LoanTrackerPrefs", Context.MODE_PRIVATE) }
    val savedName = remember { prefs.getString("USER_NAME", null) }

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }

    LaunchedEffect(Unit) {
        currentScreen = if (savedName == null) {
            Screen.Onboarding
        } else {
            Screen.Welcome(savedName)
        }
    }

    var showExitDialog by remember { mutableStateOf(false) }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit App") },
            text = { Text("Do you really want to quit?") },
            confirmButton = {
                TextButton(onClick = {
                    android.os.Process.killProcess(android.os.Process.myPid())
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("No")
                }
            }
        )
    }

    when (val screen = currentScreen) {
        is Screen.Splash -> {
            // Keep splash for a moment
        }
        is Screen.Onboarding -> {
            OnboardingScreen { currentScreen = Screen.Registration }
        }
        is Screen.Registration -> {
            RegistrationScreen {
                prefs.edit().putString("USER_NAME", it).apply()
                currentScreen = Screen.Welcome(it)
            }
        }
        is Screen.Welcome -> {
            WelcomeScreen(name = screen.name) {
                currentScreen = Screen.CustomerList
            }
        }
        is Screen.CustomerList -> {
            CustomerListScreen(viewModel, isDarkTheme, savedName) { customerName ->
                if (customerName != null) {
                    currentScreen = Screen.CustomerTransactions(customerName)
                } else {
                    currentScreen = Screen.AddLoan(null, "GIVEN")
                }
            }

            BackHandler {
                showExitDialog = true
            }
        }
        is Screen.CustomerTransactions -> {
            CustomerTransactionsScreen(
                viewModel = viewModel,
                customerName = screen.customerName,
                onBack = { currentScreen = Screen.CustomerList },
                onAddLoan = { loanType ->
                    currentScreen = Screen.AddLoan(screen.customerName, loanType)
                },
                onEditLoan = { loanId, loanType ->
                    currentScreen = Screen.AddLoan(screen.customerName, loanType, loanId)
                }
            )
            BackHandler {
                currentScreen = Screen.CustomerList
            }
        }
        is Screen.AddLoan -> {
            AddLoanScreen(viewModel, screen.customerName, screen.loanId, screen.type) {
                currentScreen = if (screen.customerName != null) {
                    Screen.CustomerTransactions(screen.customerName)
                } else {
                    Screen.CustomerList
                }
            }

            BackHandler {
                currentScreen = if (screen.customerName != null) {
                    Screen.CustomerTransactions(screen.customerName)
                } else {
                    Screen.CustomerList
                }
            }
        }
    }
}

sealed class Screen {
    object Splash : Screen()
    object Onboarding : Screen()
    object Registration : Screen()
    data class Welcome(val name: String) : Screen()
    object CustomerList : Screen()
    data class CustomerTransactions(val customerName: String) : Screen()
    data class AddLoan(val customerName: String?, val type: String, val loanId: Int? = null) : Screen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(
    viewModel: LoanViewModel,
    isDarkTheme: MutableState<Boolean>,
    userName: String?,
    onNavigate: (String?) -> Unit
) {
    val loans by viewModel.loans.collectAsState()
    var customerToDelete by remember { mutableStateOf<String?>(null) }
    var customerToEdit by remember { mutableStateOf<CustomerSummary?>(null) }
    var isExpanded by remember { mutableStateOf(true) }
    val arrowRotation by animateFloatAsState(targetValue = if (isExpanded) 0f else -90f, label = "")

    val context = LocalContext.current

    val customerSummaries = loans
        .groupBy { it.personName }
        .mapNotNull { (name, personLoans) ->
            if (personLoans.isEmpty()) return@mapNotNull null
            val balance = personLoans.filter { !it.isPaid }.sumOf { if (it.type == "GIVEN") it.amount else -it.amount }
            val lastLoanId = personLoans.maxByOrNull { it.id }?.id ?: return@mapNotNull null
            CustomerSummary(name, balance, lastLoanId, personLoans.all { it.isPaid })
        }
        .sortedByDescending { it.lastLoanId }

    val totalBalance = loans.filter { !it.isPaid }.sumOf { if (it.type == "GIVEN") it.amount else -it.amount }

    customerToEdit?.let { summary ->
        EditCustomerNameDialog(
            customerName = summary.name,
            onDismiss = { customerToEdit = null },
            onConfirm = { newName ->
                if (newName.isNotBlank() && newName != summary.name && customerSummaries.none { it.name.equals(newName, ignoreCase = true) }) {
                    viewModel.updateCustomerName(summary.name, newName)
                }
                customerToEdit = null
            }
        )
    }

    customerToDelete?.let {
        DeleteConfirmationDialog(
            onDismiss = { customerToDelete = null },
            onConfirm = {
                viewModel.deleteLoansForCustomer(it)
                customerToDelete = null
            },
            itemName = it
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (userName != null) "Welcome, $userName" else "Loan Tracker", fontSize = 22.sp) },
                actions = {
                    IconButton(onClick = {
                        isDarkTheme.value = !isDarkTheme.value
                        context.getSharedPreferences("LoanTrackerPrefs", Context.MODE_PRIVATE).edit().putBoolean("DARK_THEME", isDarkTheme.value).apply()
                    }) {
                        Icon(if (isDarkTheme.value) Icons.Filled.WbSunny else Icons.Filled.NightsStay, contentDescription = "Toggle Theme")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigate(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Loan")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            item {
                TotalBalanceCard(totalBalance)
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isExpanded = !isExpanded }
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("All Customers", style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Expand or collapse customer list",
                        modifier = Modifier.rotate(arrowRotation)
                    )
                }
            }
            if (customerSummaries.isEmpty()) {
                item {
                    AnimatedVisibility(visible = isExpanded) {
                        EmptyCustomerList { onNavigate(null) }
                    }
                }
            } else {
                items(customerSummaries, key = { it.name }) { summary ->
                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        DefaultCustomerItem(
                            summary = summary,
                            onNavigate = { onNavigate(summary.name) },
                            onEdit = { customerToEdit = summary },
                            onDelete = { customerToDelete = summary.name }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditCustomerNameDialog(
    customerName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var newName by remember { mutableStateOf(customerName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Customer Name") },
        text = {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("New Name") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(newName) },
                enabled = newName.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


@Composable
fun TotalBalanceCard(totalBalance: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val (balanceText, balanceColor) = if (totalBalance >= 0) {
                "Total to Receive" to Green
            } else {
                "Total to Pay" to Red
            }
            Text(text = balanceText, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), color = balanceColor)
            Text(text = "Rs. ${totalBalance.absoluteValue}", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp), fontWeight = FontWeight.Bold, color = balanceColor)
        }
    }
}

@Composable
fun EmptyCustomerList(onAddCustomer: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.People, contentDescription = "No Customers", modifier = Modifier.size(100.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))
        Text("No customers yet", style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Tap the '+' button to add your first customer and loan", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onAddCustomer) {
            Icon(Icons.Default.Add, contentDescription = "Add a Customer", modifier = Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text("Add a Customer")
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DefaultCustomerItem(summary: CustomerSummary, onNavigate: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .combinedClickable(
                onClick = onNavigate,
                onLongClick = onEdit
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    fontWeight = FontWeight.Bold
                )
                if (summary.allLoansPaid) {
                    Text("Settled", color = Green, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                } else {
                    val (balanceText, balanceColor) = if (summary.balance >= 0) {
                        "To Receive" to Green
                    } else {
                        "To Pay" to Red
                    }
                    Text(text = balanceText, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp), color = balanceColor, fontWeight = FontWeight.Bold)
                    Text(text = "Rs. ${summary.balance.absoluteValue}", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), color = balanceColor)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete customer", tint = Red)
            }
        }
    }
}


data class CustomerSummary(val name: String, val balance: Double, val lastLoanId: Int, val allLoansPaid: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerTransactionsScreen(
    viewModel: LoanViewModel,
    customerName: String,
    onBack: () -> Unit,
    onAddLoan: (String) -> Unit,
    onEditLoan: (Int, String) -> Unit
) {
    val loans by viewModel.loans.collectAsState()
    var loanToDelete by remember { mutableStateOf<Loan?>(null) }

    var isGivenExpanded by remember { mutableStateOf(true) }
    var isTakenExpanded by remember { mutableStateOf(true) }

    val customerLoans = loans.filter { it.personName == customerName }
    val balance = customerLoans.filter { !it.isPaid }.sumOf { if (it.type == "GIVEN") it.amount else -it.amount }
    val balanceColor = if (balance >= 0) Green else Red

    val fabLoanType = when {
        isGivenExpanded -> "GIVEN"
        isTakenExpanded -> "TAKEN"
        else -> "GIVEN"
    }

    loanToDelete?.let {
        DeleteConfirmationDialog(
            onDismiss = { loanToDelete = null },
            onConfirm = {
                viewModel.deleteLoan(it.id)
                loanToDelete = null
            },
            itemName = "this loan"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(customerName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddLoan(fabLoanType) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Loan")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = balanceColor.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (balance >= 0) "To Receive: Rs. ${balance.absoluteValue}" else "To Pay: Rs. ${balance.absoluteValue}",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                            fontWeight = FontWeight.Bold,
                            color = balanceColor
                        )
                    }
                }
            }

            // Loans Given Section
            val givenLoans = customerLoans.filter { it.type == "GIVEN" }.sortedByDescending { it.id }
            item {
                ExpandableSectionHeader(
                    title = "Loans Given",
                    isExpanded = isGivenExpanded,
                    onClick = { isGivenExpanded = !isGivenExpanded }
                )
            }
            items(givenLoans, key = { it.id }) { loan ->
                AnimatedVisibility(
                    visible = isGivenExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    LoanItem(
                        loan = loan,
                        onEditLoan = { onEditLoan(loan.id, loan.type) },
                        onDeleteRequest = { loanToDelete = loan }
                    )
                }
            }

            // Loans Taken Section
            val takenLoans = customerLoans.filter { it.type == "TAKEN" }.sortedByDescending { it.id }
            item {
                ExpandableSectionHeader(
                    title = "Loans Taken",
                    isExpanded = isTakenExpanded,
                    onClick = { isTakenExpanded = !isTakenExpanded }
                )
            }
            items(takenLoans, key = { it.id }) { loan ->
                AnimatedVisibility(
                    visible = isTakenExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    LoanItem(
                        loan = loan,
                        onEditLoan = { onEditLoan(loan.id, loan.type) },
                        onDeleteRequest = { loanToDelete = loan }
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableSectionHeader(title: String, isExpanded: Boolean, onClick: () -> Unit) {
    val arrowRotation by animateFloatAsState(targetValue = if (isExpanded) 0f else -90f, label = "")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "Expand or collapse section",
            modifier = Modifier.rotate(arrowRotation)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LoanItem(loan: Loan, onEditLoan: () -> Unit, onDeleteRequest: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .combinedClickable(
                onClick = { /* No action on simple click */ },
                onLongClick = onEditLoan
            ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Amount: Rs. ${loan.amount}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
                Spacer(Modifier.height(4.dp))
                Text("Date: ${loan.date}", style = MaterialTheme.typography.bodyMedium, fontSize = 14.sp)
                loan.remarks?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(4.dp))
                    Text("Remarks: $it", style = MaterialTheme.typography.bodySmall, fontSize = 14.sp)
                }
                if(loan.isPaid) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Paid", tint = Green, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Paid", color = Green, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            IconButton(onClick = onDeleteRequest) {
                Icon(Icons.Default.Delete, contentDescription = "Delete loan", tint = Red)
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(onDismiss: () -> Unit, onConfirm: () -> Unit, itemName: String) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Deletion") },
        text = { Text("Are you sure you want to delete $itemName?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Red)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
