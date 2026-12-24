package com.apsagency.rubberdealer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.apsagency.rubberdealer.data.Formatters
import com.apsagency.rubberdealer.data.Validators
import com.apsagency.rubberdealer.data.model.RubberPrice
import com.apsagency.rubberdealer.data.model.RubberType
import com.apsagency.rubberdealer.ui.theme.*

@Composable
fun RubberPriceScreen(
    prices: List<RubberPrice>,
    isAdminLoggedIn: Boolean,
    onUpdatePrice: (gradeId: String, newPrice: Double, note: String) -> Unit,
    onNavigateToAdmin: () -> Unit,
    onSellWithGrade: (String) -> Unit
) {
    var editingPrice by remember { mutableStateOf<RubberPrice?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MintSurface),
                border = BorderStroke(1.dp, SoftMintContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        tint = ForestGreen
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Rubber Market Rates",
                            style = MaterialTheme.typography.titleMedium,
                            color = ForestGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Updated live by APS AGENCY. Select a grade to start selling.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    if (!isAdminLoggedIn) {
                        TextButton(onClick = onNavigateToAdmin) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = ForestGreen
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Admin", color = ForestGreen)
                        }
                    }
                }
            }
        }

        items(prices, key = { it.id }) { price ->
            val rubberType = RubberType.entries.firstOrNull { it.docId == price.id }
            val isUp = price.change >= 0

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, SubtleBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = price.grade,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ForestGreen,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = rubberType?.description ?: price.unit,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        if (isAdminLoggedIn) {
                            FilledTonalIconButton(
                                onClick = { editingPrice = price },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MintSurface,
                                    contentColor = ForestGreen
                                )
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit ${price.grade} Price")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SubtleBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Today's Rate",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = Formatters.currency(price.pricePerKg),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = price.unit,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        Surface(
                            color = if (isUp) StatusPaidBg else StatusErrorBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = if (isUp) StatusPaidText else StatusErrorText,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${if (isUp) "+" else ""}₹${String.format("%.2f", price.change)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUp) StatusPaidText else StatusErrorText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (price.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = price.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Updated: ${Formatters.shortDate(price.updatedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Button(
                            onClick = { onSellWithGrade(price.grade) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Sell ${price.grade}")
                        }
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

@Composable
fun EditPriceDialog(
    price: RubberPrice,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var priceText by remember { mutableStateOf(price.pricePerKg.toString()) }
    var noteText by remember { mutableStateOf(price.note) }
    var priceError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Text(
                text = "Update ${price.grade} Price",
                fontWeight = FontWeight.Bold,
                color = ForestGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it
                        priceError = null
                    },
                    label = { Text("Price per kg (₹)") },
                    isError = priceError != null,
                    supportingText = priceError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Market Note (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val err = Validators.validatePositiveNumber(priceText, "Price")
                    if (err != null) {
                        priceError = err
                    } else {
                        onSave(priceText.toDouble(), noteText)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Save Rate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
