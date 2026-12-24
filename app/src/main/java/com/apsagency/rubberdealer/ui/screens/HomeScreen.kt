package com.apsagency.rubberdealer.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apsagency.rubberdealer.data.Formatters
import com.apsagency.rubberdealer.data.model.*
import com.apsagency.rubberdealer.ui.components.ApsLogoImage
import com.apsagency.rubberdealer.ui.components.SectionTitle
import com.apsagency.rubberdealer.ui.components.StatusBadge
import com.apsagency.rubberdealer.ui.theme.*

@Composable
fun HomeScreen(
    prices: List<RubberPrice>,
    orders: List<RubberOrder>,
    sales: List<RubberSale>,
    onNavigate: (String) -> Unit
) {
    val pendingCount = orders.count { it.status == OrderStatus.PENDING.label }
    val totalSalesAmount = sales.sumOf { it.totalAmount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome Hero Banner with APS AGENCY Logo & Branding
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(ForestGreen, PrimaryGreen)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PureWhite,
                                modifier = Modifier.size(56.dp)
                            ) {
                                ApsLogoImage(modifier = Modifier.padding(6.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = AgencyConstants.AGENCY_NAME,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = PureWhite,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${AgencyConstants.AGENCY_TAGLINE} • Trusted Natural Rubber Procurement",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite.copy(alpha = 0.88f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = PureWhite.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Total Sales Recorded",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = Formatters.currency(totalSalesAmount),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Pending Orders",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "$pendingCount Active",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Today's Rubber Price Snapshot
        item {
            SectionTitle(
                title = "Today's Rubber Price",
                actionLabel = "View Details",
                onActionClick = { onNavigate("prices") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                prices.take(3).forEach { price ->
                    HomePriceTile(
                        price = price,
                        onClick = { onNavigate("prices") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Quick Actions Grid
        item {
            SectionTitle(title = "Quick Actions")
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        title = "Sell Rubber",
                        subtitle = "New billing",
                        icon = Icons.Default.PointOfSale,
                        onClick = { onNavigate("sell") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = "Rubber Price",
                        subtitle = "Daily rates",
                        icon = Icons.Default.CurrencyRupee,
                        onClick = { onNavigate("prices") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = "Orders",
                        subtitle = "$pendingCount pending",
                        icon = Icons.Default.Inventory2,
                        onClick = { onNavigate("orders") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        title = "Customers",
                        subtitle = "History & dues",
                        icon = Icons.Default.People,
                        onClick = { onNavigate("customers") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = "Admin Panel",
                        subtitle = "Reports & rates",
                        icon = Icons.Default.AdminPanelSettings,
                        onClick = { onNavigate("admin") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        title = "Contact Us",
                        subtitle = "Call / WhatsApp",
                        icon = Icons.Default.SupportAgent,
                        onClick = { onNavigate("contact") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Recent Pending Orders
        item {
            SectionTitle(
                title = "Recent Orders",
                actionLabel = "All Orders",
                onActionClick = { onNavigate("orders") }
            )
            Spacer(modifier = Modifier.height(8.dp))
            val recentOrders = orders.take(3)
            if (recentOrders.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No orders recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recentOrders.forEach { order ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigate("orders") }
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
                                        text = order.customerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${order.rubberType} • ${Formatters.weight(order.quantityKg)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                                StatusBadge(
                                    text = order.status,
                                    isPositive = order.status == OrderStatus.COMPLETED.label
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePriceTile(
    price: RubberPrice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isUp = price.change >= 0
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                color = MintSurface,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = price.grade,
                    style = MaterialTheme.typography.labelSmall,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "₹${String.format("%.2f", price.pricePerKg)}",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = "/ kg",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                    contentDescription = null,
                    tint = if (isUp) PrimaryGreen else StatusErrorText,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "${if (isUp) "+" else ""}₹${String.format("%.1f", price.change)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUp) PrimaryGreen else StatusErrorText,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, SubtleBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MintSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ForestGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
