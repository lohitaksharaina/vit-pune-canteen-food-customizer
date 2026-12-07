package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import com.example.data.model.CustomizationPricingStatus
import com.example.data.model.RestaurantOrder
import com.example.ui.theme.CoralBg
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CreamBg
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MintGreen
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.OutlineBlack
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.WarmHighlightBg
import java.util.Locale

@Composable
fun CustomizationPriceCustomerDialog(
    order: RestaurantOrder?,
    onAcceptCustomPrice: (String) -> Unit,
    onDeclineCustomPrice: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (order == null || order.customizationPricingStatus != CustomizationPricingStatus.PRICE_PROPOSED_BY_ADMIN) {
        return
    }

    val proposedPrice = order.proposedCustomPrice ?: order.subtotal
    val proposedGst = proposedPrice * 0.05
    val proposedTotal = proposedPrice + proposedGst

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .testTag("customization_price_customer_dialog"),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.dp, OutlineBlack),
            colors = CardDefaults.cardColors(containerColor = CreamBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SunnyYellow)
                            .border(1.5.dp, OutlineBlack, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Customization Price Review",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = InkBlack
                        )
                        Text(
                            text = "Order #${order.orderNumber} • ${order.tableNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    text = "The canteen staff has reviewed your dish customization and proposed an updated price:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Price Comparison Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, OutlineBlack),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Standard Base Price:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "₹${String.format(Locale.getDefault(), "%.2f", order.subtotal)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = InkBlack
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "New Customized Price:",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = CoralOrange
                            )
                            Text(
                                text = "₹${String.format(Locale.getDefault(), "%.2f", proposedPrice)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = CoralOrange
                            )
                        }

                        if (!order.priceAdjustmentNote.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(WarmHighlightBg)
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Admin Note: \"${order.priceAdjustmentNote}\"",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = InkBlack
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Customized Items summary
                Text(
                    text = "YOUR REQUESTED CUSTOMIZATION:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                order.items.forEach { item ->
                    if (item.dislikedIngredients.isNotEmpty() || item.chefNote.isNotBlank()) {
                        Text(
                            text = "• ${item.name}: ${if (item.dislikedIngredients.isNotEmpty()) "Excluding ${item.dislikedIngredients.joinToString(", ")}" else ""} ${if (item.chefNote.isNotBlank()) "(${item.chefNote})" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Decision Action Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Option 1: Accept & Proceed with Customized Food
                    Button(
                        onClick = { onAcceptCustomPrice(order.orderId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("accept_custom_price_btn"),
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, OutlineBlack),
                        colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Accept & Cook Custom Food (₹${proposedTotal.toInt()})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }

                    // Option 2: Decline & Go with Normal Food
                    OutlinedButton(
                        onClick = { onDeclineCustomPrice(order.orderId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("decline_custom_price_btn"),
                        border = BorderStroke(1.5.dp, NonVegRed),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = CoralBg),
                        shape = CircleShape
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp), tint = NonVegRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Decline & Keep Normal Food (₹${order.totalAmount.toInt()})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = NonVegRed
                        )
                    }
                }
            }
        }
    }
}
