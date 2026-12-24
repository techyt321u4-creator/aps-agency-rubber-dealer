package com.apsagency.rubberdealer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.apsagency.rubberdealer.data.Formatters
import com.apsagency.rubberdealer.data.Validators
import com.apsagency.rubberdealer.data.model.*
import com.apsagency.rubberdealer.ui.components.SectionTitle
import com.apsagency.rubberdealer.ui.components.StatusBadge
import com.apsagency.rubberdealer.ui.components.SummaryMetricCard
import com.apsagency.rubberdealer.ui.theme.*
import java.util.Calendar

@Composable
fun AdminScreen(
    isAdminLoggedIn: Boolean,
    adminEmail: String?,
    authLoading: Boolean,
    authError: String?,
    prices: List<RubberPrice>,
    customers: List<Customer>,
    orders: List<RubberOrder>,
    sales: List<RubberSale>,
    onLogin: (email: String, password: String) -> Unit,
    onDemoLogin: () -> Unit,
    onClearAuthError: () -> Unit,
    onLogout: () -> Unit,
    onUpdatePrice: (gradeId: String, newPrice: Double, note: String) -> Unit,
    onSeedSampleData: () -> Unit,
    onNavigate: (String) -> Unit
) {
    if (!isAdminLoggedIn) {
        AdminLoginView(
            loading = authLoading,
            error = authError,
            onLogin = onLogin,
            onDemoLogin = onDemoLogin,
            onClearError = onClearAuthError
        )
    } else {
        AdminDashboardView(
            adminEmail = adminEmail ?: "Admin",
            prices = prices,
            customers = customers,
            orders = orders,
            sales = sales,
            onLogout = onLogout,
            onUpdatePrice = onUpdatePrice,
            onSeedSampleData = onSeedSampleData,
            onNavigate = onNavigate
        )
    }
}

@Composable
private fun AdminLoginView(
    loading: Boolean,
    error: String?,
    onLogin: (String, String) -> Unit,
    onDemoLogin: () -> Unit,
    onClearError: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SubtleBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = MintSurface,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = ForestGreen
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Admin Panel Login",
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sign in with Firebase Admin credentials",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                        onClearError()
                    },
                    label = { Text("Admin Email") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    isError = emailError != null,
                    supportingText = emailError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = null
                        onClearError()
                    },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = passwordError != null,
                    supportingText = passwordError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (error != null) {
                    Surface(
                        color = StatusErrorBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = error,
                            color = StatusErrorText,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val eErr = Validators.validateEmail(email)
                        val pErr = Validators.validatePassword(password)
                        emailError = eErr
                        passwordError = pErr
                        if (eErr == null && pErr == null) {
                            onLogin(email, password)
                        }
                    },
                    enabled = !loading,
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text("Sign In as Admin", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = onDemoLogin,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Demo Admin Access (Preview Mode)", color = ForestGreen)
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardView(
    adminEmail: String,
    prices: List<RubberPrice>,
    customers: List<Customer>,
    orders: List<RubberOrder>,
    sales: List<RubberSale>,
    onLogout: () -> Unit,
    onUpdatePrice: (String, Double, String) -> Unit,
    onSeedSampleData: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var editingPrice by remember { mutableStateOf<RubberPrice?>(null) }
    var seededMessage by remember { mutableStateOf(false) }

    val startOfDay = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todaySales = remember(sales) { sales.filter { it.createdAt >= startOfDay } }
    val todayRevenue = todaySales.sumOf { it.totalAmount }
    val todayKg = todaySales.sumOf { it.quantityKg }
    val pendingOrdersCount = orders.count { it.status == OrderStatus.PENDING.label }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Admin Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Control Center",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = adminEmail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = PureWhite
                        )
                    }
                }
            }
        }

        // Daily Sales Report Metrics
        item {
            SectionTitle(title = "Daily Sales Report (Today)")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricCard(
                    title = "Today's Revenue",
                    value = Formatters.currency(todayRevenue),
                    icon = Icons.Default.CurrencyRupee,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    title = "Volume Procured",
                    value = Formatters.weight(todayKg),
                    icon = Icons.Default.Scale,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMetricCard(
                    title = "Total Customers",
                    value = "${customers.size}",
                    icon = Icons.Default.People,
                    modifier = Modifier.weight(1f)
                )
                SummaryMetricCard(
                    title = "Pending Orders",
                    value = "$pendingOrdersCount",
                    icon = Icons.Default.PendingActions,
                    accentColor = StatusPendingText,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Manage Rubber Prices
        item {
            SectionTitle(title = "Manage Daily Rubber Prices")
        }
        items(prices, key = { it.id }) { price ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = price.grade,
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${Formatters.currency(price.pricePerKg)} ${price.unit}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    FilledTonalButton(
                        onClick = { editingPrice = price },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MintSurface,
                            contentColor = ForestGreen
                        )
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Update")
                    }
                }
            }
        }

        // Quick Management & Seed Data
        item {
            SectionTitle(title = "Management Shortcuts")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onNavigate("customers") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Manage Customers")
                }
                OutlinedButton(
                    onClick = { onNavigate("orders") },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Manage Orders")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    onSeedSampleData()
                    seededMessage = true
                },
                border = BorderStroke(1.dp, PrimaryGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = ForestGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sync / Reset Sample Data to Firestore", color = ForestGreen)
            }
            if (seededMessage) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sample data synced.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryGreen
                )
            }
        }

        // Recent Sales List
        item {
            SectionTitle(title = "Recent Sales (${sales.size})")
        }
        items(sales.take(6), key = { it.id }) { sale ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = sale.customerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${sale.rubberType} • ${Formatters.weight(sale.quantityKg)} @ ₹${sale.pricePerKg}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = Formatters.shortDate(sale.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = Formatters.currency(sale.totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusBadge(
                            text = sale.paymentStatus,
                            isPositive = sale.paymentStatus == PaymentStatus.PAID.label
                        )
                    }
                }
            }
        }
    }

    editingPrice?.let { target ->
        EditPriceDialog(
            price = target,
            onDismiss = { editingPrice = null },
            onSave = { newPrice, note ->
                onUpdatePrice(target.id, newPrice, note)
                editingPrice = null
            }
        )
    }
}
