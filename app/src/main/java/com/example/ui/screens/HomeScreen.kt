package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UiState
import com.example.data.Visitor
import com.example.data.VisitorStatus
import com.example.data.YouthMember
import com.example.ui.AppDestination
import com.example.ui.BackendTab
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.StatTile
import com.example.ui.components.StatusBadge
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SoftSage

@Composable
fun HomeScreen(
    userDisplayName: String,
    isAdmin: Boolean,
    youthState: UiState<List<YouthMember>>,
    visitorsState: UiState<List<Visitor>>,
    onNavigate: (AppDestination) -> Unit,
    onOpenBackendTab: (BackendTab) -> Unit,
    onSignOut: () -> Unit,
) {
    val youthList = (youthState as? UiState.Success)?.data.orEmpty()
    val visitorList = (visitorsState as? UiState.Success)?.data.orEmpty()
    val newVisitorsCount = visitorList.count { it.parsedStatus == VisitorStatus.NEW }
    val firstName = userDisplayName.trim().substringBefore(" ").ifEmpty { "Friend" }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top bar greeting
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hey, $firstName",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = if (isAdmin) MaterialTheme.colorScheme.secondary else SageGreen,
                            )
                            Text(
                                text = stringResource(if (isAdmin) R.string.badge_admin_view else R.string.badge_member_view),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(R.string.sign_out),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Hero community banner
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    shape = MaterialTheme.shapes.large,
                    tonalElevation = 2.dp,
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_youth_hero),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xD91B2438),
                                            Color(0x881B2438),
                                            Color(0x221B2438),
                                        )
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(20.dp)
                                .widthIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StatusBadge(
                                text = "JCC YOUTH HUB",
                                containerColor = Color(0xFFE8942A),
                                contentColor = Color(0xFF1B2438),
                            )
                            Text(
                                text = "One community,\nconnected internally.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "Register members, welcome visitors, and stay in touch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE8E4DF),
                            )
                        }
                    }
                }
            }

            // Live Cloud Stats row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatTile(
                        label = "Youth",
                        value = if (youthState is UiState.Loading) "…" else youthList.size.toString(),
                        icon = Icons.Rounded.Groups,
                        accentContainer = MaterialTheme.colorScheme.primaryContainer,
                        accentContent = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenBackendTab(BackendTab.YOUTH) },
                    )
                    StatTile(
                        label = "Visitors",
                        value = if (visitorsState is UiState.Loading) "…" else visitorList.size.toString(),
                        icon = Icons.Rounded.PersonAdd,
                        accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
                        accentContent = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenBackendTab(BackendTab.VISITORS) },
                    )
                    StatTile(
                        label = "New Visits",
                        value = if (visitorsState is UiState.Loading) "…" else newVisitorsCount.toString(),
                        icon = Icons.Rounded.Storage,
                        accentContainer = SoftSage,
                        accentContent = SageGreen,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenBackendTab(BackendTab.VISITORS) },
                    )
                }
            }

            // Quick Actions section
            item {
                Text(
                    text = "Front-End Registration",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RegistrationActionCard(
                        imageRes = R.drawable.img_youth_connect,
                        imageContentDescription = stringResource(R.string.cd_youth_banner),
                        badgeText = "MEMBERS",
                        title = "Register as JCC Youth",
                        subtitle = "Submit full name, email, phone number & ministry interest.",
                        buttonTint = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigate(AppDestination.YOUTH_REG) },
                        testTag = "home_youth_reg_card",
                    )
                    RegistrationActionCard(
                        imageRes = R.drawable.img_visitor_welcome,
                        imageContentDescription = stringResource(R.string.cd_visitor_banner),
                        badgeText = "GUESTS",
                        title = "Register a Visitor",
                        subtitle = "Check in first-time or returning guests for quick follow-up.",
                        buttonTint = MaterialTheme.colorScheme.tertiary,
                        onClick = { onNavigate(AppDestination.VISITOR_REG) },
                        testTag = "home_visitor_reg_card",
                    )
                }
            }

            // Recent Backend Preview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Recent Cloud Entries",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(
                        onClick = { onNavigate(AppDestination.BACKEND) },
                        modifier = Modifier.testTag("home_view_backend_button"),
                    ) {
                        Text("Open Admin Portal")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            if (youthList.isEmpty() && visitorList.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HowToReg,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ready for your first registration",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Youth members and visitors you add appear here immediately.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            } else {
                val previewYouth = youthList.take(2)
                val previewVisitors = visitorList.take(2)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        previewYouth.forEach { member ->
                            CompactPreviewRow(
                                fullName = member.fullName,
                                subtitle = member.email,
                                badge = "Youth",
                                avatarBg = MaterialTheme.colorScheme.primaryContainer,
                                avatarFg = MaterialTheme.colorScheme.onPrimaryContainer,
                                onClick = { onOpenBackendTab(BackendTab.YOUTH) },
                            )
                        }
                        previewVisitors.forEach { visitor ->
                            CompactPreviewRow(
                                fullName = visitor.fullName,
                                subtitle = visitor.email,
                                badge = if (visitor.firstTime) "1st Visit" else "Visitor",
                                avatarBg = MaterialTheme.colorScheme.tertiaryContainer,
                                avatarFg = MaterialTheme.colorScheme.onTertiaryContainer,
                                onClick = { onOpenBackendTab(BackendTab.VISITORS) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegistrationActionCard(
    @DrawableRes imageRes: Int,
    imageContentDescription: String,
    badgeText: String,
    title: String,
    subtitle: String,
    buttonTint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp),
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = imageContentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                StatusBadge(
                    text = badgeText,
                    containerColor = Color(0xCC1B2438),
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(buttonTint),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactPreviewRow(
    fullName: String,
    subtitle: String,
    badge: String,
    avatarBg: Color,
    avatarFg: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MonogramAvatar(
                fullName = fullName,
                containerColor = avatarBg,
                contentColor = avatarFg,
                size = 40.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fullName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            StatusBadge(
                text = badge,
                containerColor = avatarBg,
                contentColor = avatarFg,
            )
        }
    }
}
