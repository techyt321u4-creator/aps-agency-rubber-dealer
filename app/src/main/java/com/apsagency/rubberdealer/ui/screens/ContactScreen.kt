package com.apsagency.rubberdealer.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apsagency.rubberdealer.data.model.AgencyConstants
import com.apsagency.rubberdealer.ui.components.ApsLogoImage
import com.apsagency.rubberdealer.ui.theme.*
import java.net.URLEncoder

@Composable
fun ContactScreen() {
    val context = LocalContext.current
    var inquiryText by remember {
        mutableStateOf("Hello APS AGENCY, I would like to know today's rubber procurement rate.")
    }

    fun openDialer() {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${AgencyConstants.CONTACT_PHONE}"))
        context.startActivity(intent)
    }

    fun openWhatsApp(message: String) {
        val encoded = URLEncoder.encode(message, "UTF-8")
        val url = "https://wa.me/${AgencyConstants.WHATSAPP_NUMBER}?text=$encoded"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhiteBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Agency Business Card
        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(ForestGreen, PrimaryGreen)))
                    .padding(22.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        modifier = Modifier.size(68.dp)
                    ) {
                        ApsLogoImage(modifier = Modifier.padding(8.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = AgencyConstants.AGENCY_NAME,
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = AgencyConstants.AGENCY_TAGLINE,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = PureWhite.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = AgencyConstants.CONTACT_PHONE,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Primary Action Buttons: Call Now & WhatsApp
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { openDialer() },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {
                Icon(Icons.Default.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Call Now", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { openWhatsApp(inquiryText) },
                colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
            ) {
                Icon(Icons.Default.Chat, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("WhatsApp", fontWeight = FontWeight.Bold)
            }
        }

        // Quick WhatsApp Message Composer
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Send Quick WhatsApp Inquiry",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = inquiryText,
                    onValueChange = { inquiryText = it },
                    label = { Text("Message to APS AGENCY") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { openWhatsApp(inquiryText) },
                    border = BorderStroke(1.dp, WhatsAppGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = ForestGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send via WhatsApp", color = ForestGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Business Information Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Business Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = ForestGreen,
                    fontWeight = FontWeight.Bold
                )
                InfoRow(Icons.Default.Store, "Agency", "${AgencyConstants.AGENCY_NAME} – ${AgencyConstants.AGENCY_TAGLINE}")
                InfoRow(Icons.Default.Schedule, "Working Hours", AgencyConstants.BUSINESS_HOURS)
                InfoRow(Icons.Default.LocationOn, "Region", AgencyConstants.BUSINESS_LOCATION)
                InfoRow(Icons.Default.Verified, "Grades Dealt", "RSS 4, RSS 5, Natural Rubber Latex")
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        }
    }
}
