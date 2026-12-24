package com.apsagency.rubberdealer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.apsagency.rubberdealer.data.Formatters
import com.apsagency.rubberdealer.data.Validators
import com.apsagency.rubberdealer.data.model.*
import com.apsagency.rubberdealer.ui.theme.*

@Composable
fun RubberSellingScreen(
    prices: List<RubberPrice>,
    customers: List<Customer>,
    initialGrade: String = RubberType.RSS4.label,
    onSubmitSale: (
        customerName: String,
        customerPhone: String,
        rubberType: String,
        quantityKg: Double,
        pricePerKg: Double,
        paymentStatus: String
    ) -> RubberSale
) {
    var selectedGrade by remember(initialGrade) { mutableStateOf(initialGrade) }
    val defaultPrice = prices.firstOrNull { it.grade == selectedGrade }?.pricePerKg ?: 186.50

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }
    var priceText by remember(selectedGrade, prices) { mutableStateOf(defaultPrice.toString()) }
    var paymentStatus by remember { mutableStateOf(PaymentStatus.PAID.label) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var quantityError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    var completedSale by remember { mutableStateOf<RubberSale?>(null) }

    val qty = quantityText.toDoubleOrNull() ?: 0.0
    val unitPrice = priceText.toDoubleOrNull() ?: 0.0
    val totalAmount = (qty * unitPrice).coerceAtLeast(0.0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Quick Pick Existing Customer
        if (customers.isNotEmpty()) {
            Text(
                text = "Quick Select Customer",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(customers.take(6), key = { it.id }) { cust ->
                    AssistChip(
                        onClick = {
                            customerName = cust.name
                            customerPhone = cust.phone
                            nameError = null
                            phoneError = null
                        },
                        label = { Text(cust.name) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = ForestGreen
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = PureWhite,
                            labelColor = TextPrimary
                        )
                    )
                }
            }
        }

        // Main Form Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SubtleBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Customer & Rubber Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = customerName,
                    onValueChange = {
                        customerName = it
                        nameError = null
                    },
                    label = { Text("Customer Name *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = {
                        customerPhone = it
                        phoneError = null
                    },
                    label = { Text("Phone Number *") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    placeholder = { Text("10-digit mobile number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = phoneError != null,
                    supportingText = phoneError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Rubber Type *",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RubberType.entries.forEach { type ->
                        val selected = selectedGrade == type.label
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedGrade = type.label
                                val matchingPrice = prices.firstOrNull { it.grade == type.label }?.pricePerKg
                                if (matchingPrice != null) {
                                    priceText = matchingPrice.toString()
                                    priceError = null
                                }
                            },
                            label = {
                                Text(
                                    text = type.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = {
                            quantityText = it
                            quantityError = null
                        },
                        label = { Text("Quantity (kg) *") },
                        leadingIcon = { Icon(Icons.Default.Scale, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = quantityError != null,
                        supportingText = quantityError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = priceText,
                        onValueChange = {
                            priceText = it
                            priceError = null
                        },
                        label = { Text("Price / kg (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = priceError != null,
                        supportingText = priceError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "Payment Status",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaymentStatus.entries.forEach { status ->
                        val selected = paymentStatus == status.label
                        FilterChip(
                            selected = selected,
                            onClick = { paymentStatus = status.label },
                            label = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (status == PaymentStatus.PAID) PrimaryGreen else StatusPendingText,
                                selectedLabelColor = PureWhite
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Auto-Calculated Total Amount Card
        Card(
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(ForestGreen, PrimaryGreen)))
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL AMOUNT",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                        Text(
                            text = "${Formatters.weight(qty)} × ₹${String.format("%.2f", unitPrice)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                    }
                    Text(
                        text = Formatters.currency(totalAmount),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Button(
            onClick = {
                val nErr = Validators.validateName(customerName)
                val pErr = Validators.validatePhone(customerPhone)
                val qErr = Validators.validatePositiveNumber(quantityText, "Quantity")
                val prErr = Validators.validatePositiveNumber(priceText, "Price")

                nameError = nErr
                phoneError = pErr
                quantityError = qErr
                priceError = prErr

                if (nErr == null && pErr == null && qErr == null && prErr == null) {
                    val saved = onSubmitSale(
                        customerName,
                        customerPhone,
                        selectedGrade,
                        quantityText.toDouble(),
                        priceText.toDouble(),
                        paymentStatus
                    )
                    completedSale = saved
                    customerName = ""
                    customerPhone = ""
                    quantityText = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Record Rubber Sale",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }

    completedSale?.let { sale ->
        AlertDialog(
            onDismissRequest = { completedSale = null },
            containerColor = PureWhite,
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text(
                    text = "Sale Recorded Successfully",
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Customer: ${sale.customerName} (${sale.customerPhone})")
                    Text("Grade: ${sale.rubberType}")
                    Text("Quantity: ${Formatters.weight(sale.quantityKg)} @ ₹${sale.pricePerKg}/kg")
                    Text(
                        text = "Total: ${Formatters.currency(sale.totalAmount)}",
                        fontWeight = FontWeight.Bold,
                        color = ForestGreen
                    )
                    Text("Payment: ${sale.paymentStatus}")
                }
            },
            confirmButton = {
                Button(
                    onClick = { completedSale = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Done")
                }
            }
        )
    }
}
