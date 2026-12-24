package com.apsagency.rubberdealer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.apsagency.rubberdealer.data.Formatters
import com.apsagency.rubberdealer.data.Validators
import com.apsagency.rubberdealer.data.model.OrderStatus
import com.apsagency.rubberdealer.data.model.RubberOrder
import com.apsagency.rubberdealer.data.model.RubberType
import com.apsagency.rubberdealer.ui.components.StatusBadge
import com.apsagency.rubberdealer.ui.theme.*

@Composable
fun OrdersScreen(
    orders: List<RubberOrder>,
    onCreateOrder: (customerName: String, customerPhone: String, rubberType: String, quantityKg: Double, notes: String) -> Unit,
    onMarkCompleted: (orderId: String) -> Unit,
    onDeleteOrder: (orderId: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val pendingOrders = remember(orders) { orders.filter { it.status == OrderStatus.PENDING.label } }
    val completedOrders = remember(orders) { orders.filter { it.status == OrderStatus.COMPLETED.label } }

    val displayedOrders = when (selectedTab) {
        1 -> pendingOrders
        2 -> completedOrders
        else -> orders
    }

    Scaffold(
        containerColor = OffWhiteBackground,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = ForestGreen,
                contentColor = PureWhite,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Order") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PureWhite,
                contentColor = ForestGreen
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("All (${orders.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Pending (${pendingOrders.size})") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Completed (${completedOrders.size})") }
                )
            }

            if (displayedOrders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No orders in this category.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(displayedOrders, key = { it.id }) { order ->
                        OrderCard(
                            order = order,
                            onComplete = { onMarkCompleted(order.id) },
                            onDelete = { onDeleteOrder(order.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateOrderDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, phone, type, qty, notes ->
                onCreateOrder(name, phone, type, qty, notes)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun OrderCard(
    order: RubberOrder,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val isCompleted = order.status == OrderStatus.COMPLETED.label
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = order.customerPhone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                StatusBadge(text = order.status, isPositive = isCompleted)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MintSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${order.rubberType} • ${Formatters.weight(order.quantityKg)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ForestGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (order.estimatedPricePerKg > 0) {
                        Text(
                            text = "Est. ${Formatters.currency(order.quantityKg * order.estimatedPricePerKg)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (order.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = order.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Formatters.shortDate(order.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!isCompleted) {
                        FilledTonalButton(
                            onClick = onComplete,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MintSurface,
                                contentColor = ForestGreen
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Complete")
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Order",
                            tint = StatusErrorText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateOrderDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var rubberType by remember { mutableStateOf(RubberType.RSS4.label) }
    var quantityText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var qtyError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text("Create New Rubber Order", fontWeight = FontWeight.Bold, color = ForestGreen)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; nameError = null },
                    label = { Text("Customer Name *") },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; phoneError = null },
                    label = { Text("Phone Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = phoneError != null,
                    supportingText = phoneError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RubberType.entries.forEach { type ->
                        FilterChip(
                            selected = rubberType == type.label,
                            onClick = { rubberType = type.label },
                            label = { Text(type.label) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it; qtyError = null },
                    label = { Text("Quantity (kg) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = qtyError != null,
                    supportingText = qtyError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Pickup Location") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nErr = Validators.validateName(name)
                    val pErr = Validators.validatePhone(phone)
                    val qErr = Validators.validatePositiveNumber(quantityText, "Quantity")
                    nameError = nErr
                    phoneError = pErr
                    qtyError = qErr
                    if (nErr == null && pErr == null && qErr == null) {
                        onCreate(name, phone, rubberType, quantityText.toDouble(), notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Create Order")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
