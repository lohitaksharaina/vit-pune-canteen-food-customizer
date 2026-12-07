package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomizationPricingStatus
import com.example.data.model.MenuItem
import com.example.data.model.OrderStatus
import com.example.data.model.RestaurantOrder
import com.example.ui.components.VegNonVegSymbol
import androidx.compose.foundation.BorderStroke
import com.example.ui.theme.CoralBg
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MintBg
import com.example.ui.theme.MintGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.OutlineBlack
import com.example.ui.theme.SkyBg
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.WaitlistAmber
import com.example.ui.theme.WarmHighlightBg
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    orders: List<RestaurantOrder>,
    activeOrdersCount: Int,
    isWaitlistActive: Boolean,
    menuItems: List<MenuItem>,
    unavailableItemIds: Set<String>,
    onToggleItemAvailability: (String) -> Unit,
    unavailableIngredients: Set<String> = emptySet(),
    onToggleIngredientAvailability: (String) -> Unit = {},
    onFillWaitlistForTesting: () -> Unit,
    onResetWaitlistOrders: () -> Unit,
    onTriggerAutoPurge: () -> Unit,
    onSwitchToStudentView: () -> Unit,
    onSwitchToCookView: () -> Unit,
    onGenerateRevenueReport: () -> Unit,
    onSetCustomPrice: (RestaurantOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalRevenue = remember(orders) { orders.filter { it.isPaidAtCounter }.sumOf { it.totalAmount } }
    val settledCount = remember(orders) { orders.count { it.status == OrderStatus.COMPLETED_SETTLED } }
    val preparingCount = remember(orders) { orders.count { it.status == OrderStatus.ACCEPTED_PREPARING } }
    val incomingCount = remember(orders) { orders.count { it.status == OrderStatus.RECEIVED } }
    val customizableOrders = remember(orders) { orders.filter { it.hasCustomizations } }
    val allIngredients = remember(menuItems) {
        menuItems.flatMap { it.dislikableIngredients }.distinct().sorted()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .testTag("admin_dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CyberSurface
                ),
                border = BorderStroke(1.dp, OutlineBlack.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CoralBg)
                                    .border(1.5.dp, OutlineBlack, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AdminPanelSettings,
                                    contentDescription = "Admin",
                                    tint = CoralOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "CANTEEN ADMINISTRATION",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = InkBlack
                                )
                                Text(
                                    text = "Vishwakarma Institute of Technology • Pune",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Live status pill
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isWaitlistActive) CoralBg else MintBg)
                                .border(1.5.dp, if (isWaitlistActive) NonVegRed else OutlineBlack, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isWaitlistActive) "WAITLIST FULL" else "CAPACITY OK",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = if (isWaitlistActive) NonVegRed else MintGreen
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Quick Jump to Other Views
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSwitchToStudentView,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_preview_student_btn"),
                            border = BorderStroke(1.5.dp, OutlineBlack),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = InkBlack
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Student Menu",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkBlack
                            )
                        }

                        OutlinedButton(
                            onClick = onSwitchToCookView,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_preview_cook_btn"),
                            border = BorderStroke(1.5.dp, OutlineBlack),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.SoupKitchen,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = InkBlack
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kitchen KDS",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkBlack
                            )
                        }
                    }
                }
            }
        }

        // 2. Metrics Analytics Grid
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CANTEEN METRICS & LOAD",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = InkBlack
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Kitchen Load",
                        value = "$activeOrdersCount / 30",
                        subtitle = if (isWaitlistActive) "Waitlist active" else "Normal capacity",
                        color = if (isWaitlistActive) NonVegRed else InkBlack,
                        cardBg = if (isWaitlistActive) CoralBg else WarmHighlightBg,
                        modifier = Modifier.weight(1f)
                    )

                    MetricCard(
                        title = "Gross Revenue",
                        value = "₹${String.format(Locale.getDefault(), "%.0f", totalRevenue)}",
                        subtitle = "$settledCount paid at counter",
                        color = MintGreen,
                        cardBg = MintBg,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        title = "Incoming Orders",
                        value = "$incomingCount",
                        subtitle = "Awaiting cook accept",
                        color = SkyBlue,
                        cardBg = SkyBg,
                        modifier = Modifier.weight(1f)
                    )

                    MetricCard(
                        title = "In Preparation",
                        value = "$preparingCount",
                        subtitle = "Currently cooking",
                        color = CoralOrange,
                        cardBg = CoralBg,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Queue & Capacity Operations
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OutlineBlack.copy(alpha = 0.7f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = "CAPACITY & DATA RETENTION CONTROLS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = InkBlack
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Revenue Report PDF Button
                    Button(
                        onClick = onGenerateRevenueReport,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_generate_report_btn"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonCyan),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = CyberBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = CyberBg
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "📊 Generate Revenue Report (PDF)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = CyberBg
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onFillWaitlistForTesting,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_fill_waitlist_btn"),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, OutlineBlack),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralBg)
                        ) {
                            Text(
                                text = "Test 30 Waitlist",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = NonVegRed
                            )
                        }

                        Button(
                            onClick = onResetWaitlistOrders,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_clear_waitlist_btn"),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, OutlineBlack),
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBeige)
                        ) {
                            Text(
                                text = "Clear Test Orders",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = InkBlack
                            )
                        }

                        Button(
                            onClick = onTriggerAutoPurge,
                            modifier = Modifier.testTag("admin_trigger_purge_btn"),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, OutlineBlack),
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBeige)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoDelete,
                                contentDescription = "Purge 7 Days",
                                modifier = Modifier.size(16.dp),
                                tint = InkBlack
                            )
                        }
                    }
                }
            }
        }

        // 4. Custom Pricing Requests — orders with customizations
        if (customizableOrders.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CUSTOM PRICE REQUESTS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = InkBlack
                )
                Text(
                    text = "Orders with ingredient customizations — propose a price if needed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(customizableOrders, key = { "cpr_${it.orderId}" }) { order ->
                val pricingStatusColor = when (order.customizationPricingStatus) {
                    CustomizationPricingStatus.PRICE_PROPOSED_BY_ADMIN -> WaitlistAmber
                    CustomizationPricingStatus.ACCEPTED_BY_CUSTOMER -> MintGreen
                    CustomizationPricingStatus.DECLINED_BY_CUSTOMER -> NonVegRed
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val pricingLabel = when (order.customizationPricingStatus) {
                    CustomizationPricingStatus.PRICE_PROPOSED_BY_ADMIN -> "⏳ Awaiting Customer"
                    CustomizationPricingStatus.ACCEPTED_BY_CUSTOMER -> "✓ Price Accepted"
                    CustomizationPricingStatus.DECLINED_BY_CUSTOMER -> "✗ Declined — Normal"
                    else -> "No Price Change"
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OutlineBlack.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "#${order.orderNumber} — ${order.customerName}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkBlack
                            )
                            Text(
                                text = pricingLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = pricingStatusColor
                            )
                            if (order.customizationPricingStatus == CustomizationPricingStatus.PRICE_PROPOSED_BY_ADMIN) {
                                Text(
                                    text = "Proposed: ₹${order.proposedCustomPrice?.toInt() ?: "--"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val excludedSummary = order.items
                                .flatMap { it.dislikedIngredients }
                                .distinct()
                                .joinToString(", ")
                            if (excludedSummary.isNotBlank()) {
                                Text(
                                    text = "Excluded: $excludedSummary",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NonVegRed
                                )
                            }
                            val notesSummary = order.items
                                .mapNotNull { it.chefNote.takeIf { n -> n.isNotBlank() } }
                                .joinToString(" | ")
                            if (notesSummary.isNotBlank()) {
                                Text(
                                    text = "Note: \"$notesSummary\"",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (order.customizationPricingStatus == CustomizationPricingStatus.NONE ||
                            order.customizationPricingStatus == CustomizationPricingStatus.DECLINED_BY_CUSTOMER
                        ) {
                            Button(
                                onClick = { onSetCustomPrice(order) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NeonCyan),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = CyberBg
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CurrencyRupee,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = CyberBg
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Set Price",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = CyberBg
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4b. Customization Ingredient Stock Manager (Synced to Student & Chef)
        if (allIngredients.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "CUSTOMIZATION INGREDIENT STOCK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = InkBlack
                )
                Text(
                    text = "Review customization ingredients and mark any out-of-stock ingredients. Synced immediately to Student & Chef modes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(allIngredients, key = { "ing_$it" }, contentType = { "admin_ingredient" }) { ingredient ->
                val isIngOutOfStock = unavailableIngredients.contains(ingredient)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ingredient_item_$ingredient"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, if (isIngOutOfStock) NonVegRed else OutlineBlack),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isIngOutOfStock) CoralBg else Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ingredient,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = if (isIngOutOfStock) NonVegRed else InkBlack
                            )
                            Text(
                                text = if (isIngOutOfStock) "Out of Stock (Disabled in Student customiser)" else "In Stock",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isIngOutOfStock) NonVegRed else MintGreen
                            )
                        }
                        Switch(
                            checked = !isIngOutOfStock,
                            onCheckedChange = { onToggleIngredientAvailability(ingredient) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MintGreen,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = NonVegRed
                            ),
                            modifier = Modifier.testTag("admin_ingredient_toggle_$ingredient")
                        )
                    }
                }
            }
        }

        // 5. Menu Item Stock / Availability Manager
        item {
            Text(
                text = "MENU STOCK & AVAILABILITY MANAGER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp
                ),
                color = InkBlack
            )
            Text(
                text = "Toggle items on/off when canteen dishes run out. Sold-out dishes will be blocked from customer orders.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(menuItems, key = { it.id }) { item ->
            val isOutOfStock = unavailableItemIds.contains(item.id)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_stock_item_${item.id}"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, if (isOutOfStock) NonVegRed else OutlineBlack),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isOutOfStock) CoralBg else Color.White
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        VegNonVegSymbol(isVeg = item.isVeg)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = if (isOutOfStock) NonVegRed else InkBlack
                                )
                                if (isOutOfStock) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(NonVegRed)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "SOLD OUT",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${item.category.title} • ₹${item.price.toInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isOutOfStock) "Unavailable" else "In Stock",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isOutOfStock) NonVegRed else MintGreen
                            ),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Switch(
                            checked = !isOutOfStock,
                            onCheckedChange = { onToggleItemAvailability(item.id) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MintGreen,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = NonVegRed
                            ),
                            modifier = Modifier.testTag("admin_toggle_${item.id}")
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VIT Pune Canteen Management System",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    cardBg: Color = CyberSurface,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, OutlineBlack),
        colors = CardDefaults.cardColors(
            containerColor = cardBg
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black
                ),
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
