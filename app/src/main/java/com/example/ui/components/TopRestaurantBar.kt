package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SoupKitchen
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.data.model.AuthUser
import com.example.data.model.UserRole
import com.example.ui.theme.CoralBg
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CreamBg
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MintBg
import com.example.ui.theme.MintGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.OutlineBlack
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.WarmHighlightBg
import com.example.ui.viewmodel.AppMode

@Composable
fun TopRestaurantBar(
    currentMode: AppMode,
    onModeChange: (AppMode) -> Unit,
    activeOrdersCount: Int,
    isWaitlistActive: Boolean,
    isCloudSyncConnected: Boolean,
    currentUser: AuthUser?,
    onLogout: () -> Unit,
    onOpenSyncSettings: () -> Unit,
    onOpenFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CreamBg,
        tonalElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top Row: Logo, Title, Logged in User, and Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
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
                            .border(1.5.dp, OutlineBlack, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SoupKitchen,
                            contentDescription = "Canteen Logo",
                            tint = CyberBg,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "VIT PUNE CANTEEN",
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

                // Action icons: User Badge, Sync Status, Feedback & Logout
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Logged in user tag
                    if (currentUser != null) {
                        val roleBg = when (currentUser.role) {
                            UserRole.STUDENT -> WarmHighlightBg
                            UserRole.CHEF -> MintBg
                            UserRole.ADMIN -> CoralBg
                        }
                        val roleIcon = when (currentUser.role) {
                            UserRole.STUDENT -> Icons.Default.School
                            UserRole.CHEF -> Icons.Default.SoupKitchen
                            UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(roleBg)
                                .border(1.5.dp, OutlineBlack, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("user_role_badge")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = roleIcon,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = currentUser.role.badge,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    ),
                                    color = InkBlack
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onOpenFeedback,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(CyberSurfaceElevated)
                            .border(1.dp, OutlineBlack, CircleShape)
                            .testTag("feedback_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Feedback,
                            contentDescription = "Feedback",
                            tint = InkBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenSyncSettings,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isCloudSyncConnected) MintBg else CoralBg)
                            .border(1.5.dp, OutlineBlack, CircleShape)
                            .testTag("sync_settings_button")
                    ) {
                        Icon(
                            imageVector = if (isCloudSyncConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,
                            contentDescription = "Cloud Sync",
                            tint = if (isCloudSyncConnected) MintGreen else NonVegRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Logout Button
                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(CoralBg)
                            .border(1.5.dp, OutlineBlack, CircleShape)
                            .testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout",
                            tint = NonVegRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Row: Mode Switcher & Capacity Status Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Mode Switcher depending on User Role
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberSurface)
                        .border(1.dp, OutlineBlack.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (currentUser?.role) {
                        UserRole.ADMIN -> {
                            ModePill(
                                title = "Customer",
                                icon = Icons.Default.Restaurant,
                                isSelected = currentMode == AppMode.CUSTOMER,
                                onClick = { onModeChange(AppMode.CUSTOMER) },
                                testTag = "mode_customer_button"
                            )
                            ModePill(
                                title = "Chef KDS",
                                icon = Icons.Default.SoupKitchen,
                                isSelected = currentMode == AppMode.CHEF,
                                onClick = { onModeChange(AppMode.CHEF) },
                                testTag = "mode_chef_button"
                            )
                            ModePill(
                                title = "Admin",
                                icon = Icons.Default.AdminPanelSettings,
                                isSelected = currentMode == AppMode.ADMIN,
                                onClick = { onModeChange(AppMode.ADMIN) },
                                testTag = "mode_admin_button"
                            )
                        }
                        UserRole.CHEF -> {
                            ModePill(
                                title = "Chef KDS",
                                icon = Icons.Default.SoupKitchen,
                                isSelected = currentMode == AppMode.CHEF,
                                onClick = { onModeChange(AppMode.CHEF) },
                                testTag = "mode_chef_button"
                            )
                            ModePill(
                                title = "Customer View",
                                icon = Icons.Default.Restaurant,
                                isSelected = currentMode == AppMode.CUSTOMER,
                                onClick = { onModeChange(AppMode.CUSTOMER) },
                                testTag = "mode_customer_button"
                            )
                        }
                        else -> {
                            // STUDENT or default (allows instant dual-mode inspection)
                            ModePill(
                                title = "Customer Menu",
                                icon = Icons.Default.Restaurant,
                                isSelected = currentMode == AppMode.CUSTOMER,
                                onClick = { onModeChange(AppMode.CUSTOMER) },
                                testTag = "mode_customer_button"
                            )
                            ModePill(
                                title = "Kitchen KDS",
                                icon = Icons.Default.SoupKitchen,
                                isSelected = currentMode == AppMode.CHEF,
                                onClick = { onModeChange(AppMode.CHEF) },
                                testTag = "mode_chef_button"
                            )
                        }
                    }
                }

                // Live Active Kitchen Capacity Indicator
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (isWaitlistActive) CoralBg else MintBg
                        )
                        .border(
                            1.5.dp,
                            if (isWaitlistActive) NonVegRed else OutlineBlack,
                            CircleShape
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isWaitlistActive) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Waitlist Full",
                                tint = NonVegRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "WAITLIST (${activeOrdersCount}/30)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = NonVegRed
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(MintGreen)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Kitchen: $activeOrdersCount/30",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = InkBlack
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (isSelected) NeonCyan else Color.Transparent)
            .then(
                if (isSelected) Modifier.border(1.dp, NeonCyan, RoundedCornerShape(9.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) CyberBg else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
                ),
                color = if (isSelected) CyberBg else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
