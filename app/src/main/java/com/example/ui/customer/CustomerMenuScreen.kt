package com.example.ui.customer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MenuCatalog
import com.example.data.model.CustomisedOrderItem
import com.example.data.model.MenuCategory
import com.example.data.model.MenuItem
import com.example.data.model.RestaurantOrder
import com.example.ui.components.DishCard
import com.example.ui.components.RecommendationsSection
import com.example.ui.components.VegNonVegSymbol
import com.example.ui.components.WaitlistBanner
import androidx.compose.foundation.border
import com.example.ui.theme.CoralBg
import com.example.ui.theme.CreamBg
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MintBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.OutlineBlack
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.VegGreen
import com.example.ui.theme.WarmHighlightBg

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CustomerMenuScreen(
    menuItems: List<MenuItem>,
    selectedCategory: MenuCategory,
    onCategorySelect: (MenuCategory) -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    vegOnly: Boolean,
    onToggleVeg: () -> Unit,
    nonVegOnly: Boolean,
    onToggleNonVeg: () -> Unit,
    cartItems: List<CustomisedOrderItem>,
    isWaitlistActive: Boolean,
    activeOrdersCount: Int,
    customerOrders: List<RestaurantOrder>,
    unavailableItemIds: Set<String> = emptySet(),
    onOpenCustomiser: (MenuItem) -> Unit,
    onOpenCart: () -> Unit,
    onViewOrderBill: (RestaurantOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCartItems = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val totalCartPrice = remember(cartItems) { cartItems.sumOf { it.totalPrice } }

    Box(modifier = modifier.fillMaxSize()) {
        // Single unified scroll container - eliminates all scrolling bugs and cramped views!
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("menu_dish_list"),
            contentPadding = PaddingValues(
                bottom = if (totalCartItems > 0) 100.dp else 24.dp
            )
        ) {
            // 1. Kitchen Capacity / Waitlist Notice Banner
            item(key = "waitlist_banner") {
                WaitlistBanner(
                    isVisible = isWaitlistActive,
                    activeOrdersCount = activeOrdersCount,
                    maxOrders = 30
                )
            }

            // 2. Search Bar & Dietary Filter Pills
            item(key = "search_and_filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = "Search VIT canteen snacks, misal, thali...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = InkBlack
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = InkBlack
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("menu_search_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CyberSurface,
                            unfocusedContainerColor = CyberSurface,
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = OutlineBlack.copy(alpha = 0.7f),
                            focusedTextColor = InkBlack,
                            unfocusedTextColor = InkBlack
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Veg / Non-Veg Quick Filters & Active Bill Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = vegOnly,
                            onClick = onToggleVeg,
                            leadingIcon = {
                                VegNonVegSymbol(isVeg = true)
                            },
                            label = {
                                Text(
                                    text = "Veg Only",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                labelColor = InkBlack,
                                selectedContainerColor = MintBg,
                                selectedLabelColor = VegGreen
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = vegOnly,
                                borderColor = OutlineBlack,
                                selectedBorderColor = VegGreen,
                                borderWidth = 1.5.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            shape = CircleShape,
                            modifier = Modifier.testTag("filter_veg_button")
                        )

                        FilterChip(
                            selected = nonVegOnly,
                            onClick = onToggleNonVeg,
                            leadingIcon = {
                                VegNonVegSymbol(isVeg = false)
                            },
                            label = {
                                Text(
                                    text = "Non-Veg",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CyberSurface,
                                labelColor = InkBlack,
                                selectedContainerColor = CoralBg,
                                selectedLabelColor = NonVegRed
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = nonVegOnly,
                                borderColor = OutlineBlack,
                                selectedBorderColor = NonVegRed,
                                borderWidth = 1.5.dp,
                                selectedBorderWidth = 1.5.dp
                            ),
                            shape = CircleShape,
                            modifier = Modifier.testTag("filter_nonveg_button")
                        )

                        // Recent Active Bills Pill
                        if (customerOrders.isNotEmpty()) {
                            Spacer(modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(WarmHighlightBg)
                                    .border(1.5.dp, OutlineBlack, CircleShape)
                                    .clickable { onViewOrderBill(customerOrders.first()) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Receipt,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Latest Bill",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        ),
                                        color = InkBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Time-Based Recommendations Carousel (scrolls naturally with page)
            item(key = "recommendations_carousel") {
                RecommendationsSection(
                    menuItems = MenuCatalog.items,
                    unavailableItemIds = unavailableItemIds,
                    onCustomiseClick = onOpenCustomiser
                )
            }

            // 4. Sticky Category Tabs (pins to top when scrolling dishes)
            stickyHeader(key = "category_tabs_sticky_header") {
                Surface(
                    color = CreamBg,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ScrollableTabRow(
                        selectedTabIndex = MenuCategory.values().indexOf(selectedCategory).coerceAtLeast(0),
                        containerColor = CreamBg,
                        contentColor = InkBlack,
                        edgePadding = 16.dp,
                        divider = {},
                        indicator = { tabPositions ->
                            val idx = MenuCategory.values().indexOf(selectedCategory).coerceAtLeast(0)
                            if (idx in tabPositions.indices) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[idx]),
                                    color = OutlineBlack,
                                    height = 3.dp
                                )
                            }
                        }
                    ) {
                        MenuCategory.values().forEach { category ->
                            val isSelected = category == selectedCategory
                            Tab(
                                selected = isSelected,
                                onClick = { onCategorySelect(category) },
                                text = {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) NeonCyan else CyberSurface)
                                            .border(
                                                1.dp,
                                                if (isSelected) NeonCyan else MaterialTheme.colorScheme.outlineVariant,
                                                RoundedCornerShape(10.dp)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = category.title,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                            ),
                                            color = if (isSelected) CyberBg else InkBlack
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("category_tab_${category.name}")
                            )
                        }
                    }
                }
            }

            // 5. Food Items List
            if (menuItems.isEmpty()) {
                item(key = "empty_menu_indicator") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No dishes found matching your filter.\nTry clearing the search query or dietary filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )
                    }
                }
            } else {
                items(menuItems, key = { it.id }, contentType = { "dish_card" }) { item ->
                    DishCard(
                        item = item,
                        isAvailable = !unavailableItemIds.contains(item.id),
                        onCustomiseClick = onOpenCustomiser
                    )
                }
            }
        }

        // Floating Cart Summary Bar
        AnimatedVisibility(
            visible = totalCartItems > 0,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCart() }
                    .testTag("floating_cart_bar"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = NeonCyan),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                border = BorderStroke(1.5.dp, NeonCyan)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CyberBg)
                                    .border(1.dp, NeonCyan, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "$totalCartItems item${if (totalCartItems > 1) "s" else ""} in cart",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = CyberBg
                                )
                                Text(
                                    text = "₹${totalCartPrice.toInt()} (Taxes applied at counter)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = CyberBg.copy(alpha = 0.82f)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(CyberBg)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isWaitlistActive) "Waitlist Active" else "View Cart ➔",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = NeonCyan
                            )
                        }
                    }
                }
            }
        }
    }
}
