package com.example.ui.chef

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomizationPricingStatus
import com.example.data.model.OrderStatus
import com.example.data.model.RestaurantOrder
import com.example.data.model.StudentFeedback
import com.example.ui.components.ChefFeedbackDialog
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
import com.example.ui.theme.SoftBeige
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.WaitlistAmber
import com.example.ui.theme.WaitlistAmberBg
import com.example.ui.theme.WarmHighlightBg
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChefDashboardScreen(
    orders: List<RestaurantOrder>,
    activeOrdersCount: Int,
    isWaitlistActive: Boolean,
    statusFilter: OrderStatus?,
    onStatusFilterChange: (OrderStatus?) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onAcceptOrder: (String) -> Unit,
    onMarkReady: (String) -> Unit,
    onMarkPaidAtCounter: (String) -> Unit,
    onViewBill: (RestaurantOrder) -> Unit,
    onTriggerAutoPurge: () -> Unit,
    onFillWaitlistForTesting: () -> Unit,
    onResetWaitlistOrders: () -> Unit,
    onSetCustomPrice: (RestaurantOrder) -> Unit = {},
    feedbackList: List<StudentFeedback> = emptyList(),
    unavailableIngredients: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    var isFeedbackViewerOpen by remember { mutableStateOf(false) }

    ChefFeedbackDialog(
        isOpen = isFeedbackViewerOpen,
        feedbackList = feedbackList,
        onDismiss = { isFeedbackViewerOpen = false }
    )

    // Memoized filter for smooth scrolling and elimination of re-calculation jank
    val displayedOrders = remember(orders, statusFilter, searchQuery) {
        val trimmedQuery = searchQuery.trim()
        orders.filter { order ->
            val matchesStatus = statusFilter == null || order.status == statusFilter
            val matchesQuery = trimmedQuery.isBlank() ||
                order.orderId.contains(trimmedQuery, ignoreCase = true) ||
                order.tableNumber.contains(trimmedQuery, ignoreCase = true) ||
                order.customerName.contains(trimmedQuery, ignoreCase = true) ||
                order.orderNumber.toString().contains(trimmedQuery)
            matchesStatus && matchesQuery
        }.distinctBy { it.orderId } // Prevents LazyColumn duplicate key crash
    }

    // Memoize status counts to avoid multiple full list iterations per recomposition frame
    val orderCounts = remember(orders) {
        mapOf(
            null to orders.size,
            OrderStatus.RECEIVED to orders.count { it.status == OrderStatus.RECEIVED },
            OrderStatus.ACCEPTED_PREPARING to orders.count { it.status == OrderStatus.ACCEPTED_PREPARING },
            OrderStatus.READY_FOR_COUNTER to orders.count { it.status == OrderStatus.READY_FOR_COUNTER },
            OrderStatus.COMPLETED_SETTLED to orders.count { it.status == OrderStatus.COMPLETED_SETTLED }
        )
    }

    // Single unified LazyColumn root to solve the "kitchen non scrolling bug" completely
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("chef_tickets_list"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // 1. Chef KDS Control Panel Card
        item(key = "kds_control_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .animateContentSize(),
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
                    // Header: KDS Status & Workload Counter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NeonCyan)
                                    .border(1.dp, NeonCyan, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SoupKitchen,
                                    contentDescription = null,
                                    tint = CyberBg,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "KITCHEN DISPLAY SYSTEM",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = InkBlack
                                )
                                Text(
                                    text = "Vishwakarma Institute of Technology • Canteen KDS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Active Capacity Meter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isWaitlistActive) CoralBg else MintBg)
                                .border(
                                    1.5.dp,
                                    if (isWaitlistActive) NonVegRed else OutlineBlack,
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isWaitlistActive) "WAITLIST ACTIVE" else "NORMAL LOAD",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    ),
                                    color = if (isWaitlistActive) NonVegRed else MintGreen
                                )
                                Text(
                                    text = "$activeOrdersCount / 30 Active",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = InkBlack
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Queue Testing Tools (Allows testing the 30-limit waitlist guard cleanly)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onFillWaitlistForTesting,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_fill_waitlist_button"),
                            border = BorderStroke(1.dp, OutlineBlack),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Fill to 30 (Test Waitlist)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = InkBlack
                            )
                        }

                        OutlinedButton(
                            onClick = onResetWaitlistOrders,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_clear_waitlist_button"),
                            border = BorderStroke(1.dp, OutlineBlack),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Clear Test Orders",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = InkBlack
                            )
                        }

                        OutlinedButton(
                            onClick = onTriggerAutoPurge,
                            modifier = Modifier.testTag("trigger_purge_button"),
                            border = BorderStroke(1.dp, OutlineBlack),
                            shape = CircleShape
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoDelete,
                                contentDescription = "7-Day Purge",
                                modifier = Modifier.size(14.dp),
                                tint = InkBlack
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Chef-only Student Feedback Viewer Button
                    OutlinedButton(
                        onClick = { isFeedbackViewerOpen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chef_view_feedback_button"),
                        border = BorderStroke(1.5.dp, OutlineBlack),
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = WarmHighlightBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.RateReview,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = InkBlack
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Student Feedback (${feedbackList.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack
                        )
                    }

                    // Out-of-stock ingredients synced from Admin
                    if (unavailableIngredients.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CoralBg)
                                .border(1.dp, NonVegRed, RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("chef_unavailable_ingredients_banner")
                        ) {
                            Text(
                                text = "Out-of-Stock Ingredients (Admin): ${unavailableIngredients.sorted().joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NonVegRed
                            )
                        }
                    }
                }
            }
        }

        // 2. Search & Filter Status Chips
        item(key = "kds_search_and_filters") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = "Search Order #, Token, Table...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = searchQuery.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chef_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CyberSurface,
                        unfocusedContainerColor = CyberSurface,
                        focusedTextColor = InkBlack,
                        unfocusedTextColor = InkBlack,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = OutlineBlack.copy(alpha = 0.7f)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Status Filter Tabs
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { onStatusFilterChange(null) },
                            label = { Text("All (${orderCounts[null] ?: 0})", fontWeight = FontWeight.Bold) },
                            shape = CircleShape,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = statusFilter == null,
                                borderColor = OutlineBlack,
                                selectedBorderColor = OutlineBlack,
                                borderWidth = 1.5.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                labelColor = InkBlack,
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = CyberBg
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = statusFilter == OrderStatus.RECEIVED,
                            onClick = {
                                onStatusFilterChange(if (statusFilter == OrderStatus.RECEIVED) null else OrderStatus.RECEIVED)
                            },
                            label = {
                                Text("Incoming (${orderCounts[OrderStatus.RECEIVED] ?: 0})", fontWeight = FontWeight.Bold)
                            },
                            shape = CircleShape,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = statusFilter == OrderStatus.RECEIVED,
                                borderColor = OutlineBlack,
                                selectedBorderColor = OutlineBlack,
                                borderWidth = 1.5.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                labelColor = InkBlack,
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = CyberBg
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = statusFilter == OrderStatus.ACCEPTED_PREPARING,
                            onClick = {
                                onStatusFilterChange(if (statusFilter == OrderStatus.ACCEPTED_PREPARING) null else OrderStatus.ACCEPTED_PREPARING)
                            },
                            label = {
                                Text("Preparing (${orderCounts[OrderStatus.ACCEPTED_PREPARING] ?: 0})", fontWeight = FontWeight.Bold)
                            },
                            shape = CircleShape,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = statusFilter == OrderStatus.ACCEPTED_PREPARING,
                                borderColor = OutlineBlack,
                                selectedBorderColor = OutlineBlack,
                                borderWidth = 1.5.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                labelColor = InkBlack,
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = CyberBg
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = statusFilter == OrderStatus.READY_FOR_COUNTER,
                            onClick = {
                                onStatusFilterChange(if (statusFilter == OrderStatus.READY_FOR_COUNTER) null else OrderStatus.READY_FOR_COUNTER)
                            },
                            label = {
                                Text("Ready (${orderCounts[OrderStatus.READY_FOR_COUNTER] ?: 0})", fontWeight = FontWeight.Bold)
                            },
                            shape = CircleShape,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = statusFilter == OrderStatus.READY_FOR_COUNTER,
                                borderColor = OutlineBlack,
                                selectedBorderColor = OutlineBlack,
                                borderWidth = 1.5.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                labelColor = InkBlack,
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = CyberBg
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = statusFilter == OrderStatus.COMPLETED_SETTLED,
                            onClick = {
                                onStatusFilterChange(if (statusFilter == OrderStatus.COMPLETED_SETTLED) null else OrderStatus.COMPLETED_SETTLED)
                            },
                            label = {
                                Text("Settled (${orderCounts[OrderStatus.COMPLETED_SETTLED] ?: 0})", fontWeight = FontWeight.Bold)
                            },
                            shape = CircleShape,
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = statusFilter == OrderStatus.COMPLETED_SETTLED,
                                borderColor = OutlineBlack,
                                selectedBorderColor = OutlineBlack,
                                borderWidth = 1.5.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                labelColor = InkBlack,
                                selectedContainerColor = NeonCyan,
                                selectedLabelColor = CyberBg
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 3. Kitchen Order Tickets List or Empty State
        if (displayedOrders.isEmpty()) {
            item(key = "empty_state") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp, horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.SoupKitchen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "No tickets found for '$searchQuery'" else "No kitchen tickets matching this filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (statusFilter != null || searchQuery.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = {
                                    onStatusFilterChange(null)
                                    onSearchChange("")
                                },
                                border = BorderStroke(1.5.dp, OutlineBlack),
                                shape = CircleShape
                            ) {
                                Text("Show All Orders (${orders.size})", color = InkBlack, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            items(displayedOrders, key = { it.orderId }, contentType = { "chef_ticket" }) { order ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ChefOrderTicketCard(
                        order = order,
                        onAccept = {
                            try { onAcceptOrder(order.orderId) } catch (_: Exception) {}
                        },
                        onMarkReady = {
                            try { onMarkReady(order.orderId) } catch (_: Exception) {}
                        },
                        onMarkPaidAtCounter = {
                            try { onMarkPaidAtCounter(order.orderId) } catch (_: Exception) {}
                        },
                        onViewBill = { onViewBill(order) },
                        onSetCustomPrice = { onSetCustomPrice(order) }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ChefOrderTicketCard(
    order: RestaurantOrder,
    onAccept: () -> Unit,
    onMarkReady: () -> Unit,
    onMarkPaidAtCounter: () -> Unit,
    onViewBill: () -> Unit,
    onSetCustomPrice: () -> Unit = {}
) {
    // Cache formatted timestamp to prevent jank during list scrolling
    val timeFormatted = remember(order.createdAt) {
        try {
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(order.createdAt))
        } catch (_: Exception) {
            "Just now"
        }
    }

    // Elapsed waiting time indicator
    val elapsedMinutes = remember(order.createdAt) {
        val diff = System.currentTimeMillis() - order.createdAt
        (diff / (60 * 1000L)).coerceAtLeast(0)
    }

    val isUrgent = order.status == OrderStatus.RECEIVED && elapsedMinutes >= 15

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = CyberSurface
        ),
        border = BorderStroke(1.dp, OutlineBlack.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("chef_ticket_${order.orderId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Ticket Header: Token, Table, Time, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeonCyan)
                            .border(1.dp, NeonCyan, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "#ORD-${order.orderNumber}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            ),
                            color = CyberBg
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${order.tableNumber} • ${order.customerName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Received at $timeFormatted (${elapsedMinutes}m ago)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isUrgent) CoralOrange else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Status pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            when (order.status) {
                                OrderStatus.RECEIVED -> CoralBg
                                OrderStatus.ACCEPTED_PREPARING -> WarmHighlightBg
                                OrderStatus.READY_FOR_COUNTER -> MintBg
                                OrderStatus.COMPLETED_SETTLED -> SoftBeige
                            }
                        )
                        .border(1.dp, OutlineBlack, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.status.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = when (order.status) {
                            OrderStatus.RECEIVED -> CoralOrange
                            OrderStatus.ACCEPTED_PREPARING -> InkBlack
                            OrderStatus.READY_FOR_COUNTER -> MintGreen
                            OrderStatus.COMPLETED_SETTLED -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 10.dp)
            )

            // Custom Pricing Status Badge (shown if admin proposed a price)
            if (order.customizationPricingStatus != CustomizationPricingStatus.NONE) {
                val (badgeColor, badgeBg, badgeText) = when (order.customizationPricingStatus) {
                    CustomizationPricingStatus.PRICE_PROPOSED_BY_ADMIN ->
                        Triple(WaitlistAmber, WarmHighlightBg, "⏳ Price Awaiting Customer")
                    CustomizationPricingStatus.ACCEPTED_BY_CUSTOMER ->
                        Triple(MintGreen, MintBg, "✓ Custom Price Accepted — Prepare Customised")
                    CustomizationPricingStatus.DECLINED_BY_CUSTOMER ->
                        Triple(NonVegRed, CoralBg, "✗ Customer Declined — PREPARE NORMAL FOOD")
                    else -> Triple(InkBlack, SoftBeige, "")
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg)
                        .border(1.dp, badgeColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = badgeColor
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Items & Customisation Alerts
            order.items.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftBeige)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            VegNonVegSymbol(isVeg = item.isVeg)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${item.quantity}x ${item.name}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = InkBlack
                            )
                        }
                        Text(
                            text = "Spice: ${item.spicePreference}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CoralOrange
                            )
                        )
                    }

                    // CRITICAL: Customised Disliked Ingredients to Exclude
                    if (item.dislikedIngredients.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CoralBg)
                                .border(1.dp, NonVegRed, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Block,
                                    contentDescription = null,
                                    tint = NonVegRed,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "EXCLUDE: ${item.dislikedIngredients.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = NonVegRed
                                    )
                                )
                            }
                        }
                    }

                    // CRITICAL: Chef message / note
                    if (item.chefNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(WarmHighlightBg)
                                .border(1.dp, OutlineBlack, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Note: \"${item.chefNote}\"",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = InkBlack
                                    )
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // View Bill Button
                OutlinedButton(
                    onClick = onViewBill,
                    modifier = Modifier.testTag("ticket_view_bill_${order.orderId}"),
                    border = BorderStroke(1.5.dp, OutlineBlack),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = "Bill",
                        modifier = Modifier.size(16.dp),
                        tint = InkBlack
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Bill",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkBlack
                    )
                }

                // Workflow Action Button
                when (order.status) {
                    OrderStatus.RECEIVED -> {
                        val isCustomPricingResolved = !order.hasCustomizations ||
                            order.customizationPricingStatus == CustomizationPricingStatus.ACCEPTED_BY_CUSTOMER ||
                            order.customizationPricingStatus == CustomizationPricingStatus.DECLINED_BY_CUSTOMER

                        if (!isCustomPricingResolved) {
                            if (order.customizationPricingStatus == CustomizationPricingStatus.PRICE_PROPOSED_BY_ADMIN) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .background(WarmHighlightBg)
                                        .border(1.dp, WaitlistAmber, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "⏳ Awaiting Student Acceptance (₹${order.proposedCustomPrice?.toInt() ?: 0})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkBlack
                                    )
                                }
                            } else {
                                // customizationPricingStatus is NONE
                                var ticketNow by remember(order.orderId) { mutableStateOf(System.currentTimeMillis()) }
                                val fiveMinutesMs = 5 * 60 * 1000L
                                val elapsedMs = ticketNow - order.createdAt
                                LaunchedEffect(order.orderId, elapsedMs < fiveMinutesMs) {
                                    while (ticketNow - order.createdAt < fiveMinutesMs) {
                                        delay(1000L)
                                        ticketNow = System.currentTimeMillis()
                                    }
                                }
                                if (elapsedMs < fiveMinutesMs) {
                                    val remainingMs = (fiveMinutesMs - elapsedMs).coerceAtLeast(0L)
                                    val remainingM = (remainingMs / 1000L) / 60
                                    val remainingS = (remainingMs / 1000L) % 60
                                    Button(
                                        onClick = {},
                                        enabled = false,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ticket_pricing_waiting_${order.orderId}"),
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            disabledContainerColor = SoftBeige,
                                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "⏳ Admin Reviewing (${remainingM}m ${remainingS}s)",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                } else {
                                    // 5 minutes of admin inactivity has passed! Authority shifts to chef!
                                    Button(
                                        onClick = onSetCustomPrice,
                                        enabled = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ticket_chef_set_price_${order.orderId}"),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, NeonCyan),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonCyan,
                                            contentColor = CyberBg
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EditNote,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "🏷️ Review & Set Custom Price",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                                        )
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = onAccept,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ticket_accept_btn_${order.orderId}"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NeonCyan),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = CyberBg
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Accept & Prepare Order",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                        }
                    }
                    OrderStatus.ACCEPTED_PREPARING -> {
                        Button(
                            onClick = onMarkReady,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ticket_ready_btn_${order.orderId}"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, NeonCyan),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonCyan,
                                contentColor = CyberBg
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = CyberBg
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mark Ready for Counter",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = CyberBg
                            )
                        }
                    }
                    OrderStatus.READY_FOR_COUNTER -> {
                        Button(
                            onClick = onMarkPaidAtCounter,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ticket_settle_btn_${order.orderId}"),
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, OutlineBlack),
                            colors = ButtonDefaults.buttonColors(containerColor = MintGreen)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mark Paid at Counter",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                    }
                    OrderStatus.COMPLETED_SETTLED -> {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(MintBg)
                                .border(1.dp, MintGreen, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MintGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Paid & Settled (Retained 7 days)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = MintGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
