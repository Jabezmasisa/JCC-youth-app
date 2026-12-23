package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UiState
import com.example.data.Visitor
import com.example.data.VisitorStatus
import com.example.data.YouthMember
import com.example.data.YouthStatus
import com.example.ui.BackendTab
import com.example.ui.components.EmptyDirectoryState
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SoftSage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackendDirectoryScreen(
    isAdmin: Boolean,
    isSubmitting: Boolean,
    activeTab: BackendTab,
    onTabChange: (BackendTab) -> Unit,
    youthState: UiState<List<YouthMember>>,
    visitorsState: UiState<List<Visitor>>,
    onUpdateYouth: (memberId: String, fullName: String, email: String, phone: String, ageGroup: String, ministry: String, notes: String, status: YouthStatus, onDone: () -> Unit) -> Unit,
    onDeleteYouth: (memberId: String, onDone: () -> Unit) -> Unit,
    onUpdateVisitor: (visitorId: String, fullName: String, email: String, phone: String, invitedBy: String, visitNote: String, firstTime: Boolean, status: VisitorStatus, onDone: () -> Unit) -> Unit,
    onDeleteVisitor: (visitorId: String, onDone: () -> Unit) -> Unit,
    onNavigateYouthReg: () -> Unit,
    onNavigateVisitorReg: () -> Unit,
    onSignOut: () -> Unit,
    onBackHome: () -> Unit,
) {
    BackHandler { onBackHome() }

    var searchQuery by remember { mutableStateOf("") }
    var youthFilter by remember { mutableStateOf<YouthStatus?>(null) }
    var visitorFilter by remember { mutableStateOf<VisitorStatus?>(null) }
    var selectedYouthId by remember { mutableStateOf<String?>(null) }
    var selectedVisitorId by remember { mutableStateOf<String?>(null) }

    val allYouth = (youthState as? UiState.Success)?.data.orEmpty()
    val allVisitors = (visitorsState as? UiState.Success)?.data.orEmpty()

    val filteredYouth = remember(allYouth, searchQuery, youthFilter) {
        val q = searchQuery.trim().lowercase()
        allYouth.filter { m ->
            val matchesFilter = youthFilter == null || m.parsedStatus == youthFilter
            val matchesQuery = q.isEmpty() ||
                m.fullName.lowercase().contains(q) ||
                m.email.lowercase().contains(q) ||
                m.phone.lowercase().contains(q) ||
                m.ministry.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val filteredVisitors = remember(allVisitors, searchQuery, visitorFilter) {
        val q = searchQuery.trim().lowercase()
        allVisitors.filter { v ->
            val matchesFilter = visitorFilter == null || v.parsedStatus == visitorFilter
            val matchesQuery = q.isEmpty() ||
                v.fullName.lowercase().contains(q) ||
                v.email.lowercase().contains(q) ||
                v.phone.lowercase().contains(q) ||
                v.invitedBy.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    val selectedYouth = allYouth.firstOrNull { it.id == selectedYouthId }
    val selectedVisitor = allVisitors.firstOrNull { it.id == selectedVisitorId }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Left / Main List Pane
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.TopCenter,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = if (isWide) 600.dp else 720.dp)
                        .padding(horizontal = 20.dp),
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.backend_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = if (isAdmin) MaterialTheme.colorScheme.secondary else SageGreen,
                                )
                                Text(
                                    text = stringResource(if (isAdmin) R.string.badge_admin_view else R.string.badge_member_view),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = onSignOut) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = stringResource(R.string.sign_out),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Segmented tab switcher
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = activeTab == BackendTab.YOUTH,
                            onClick = { onTabChange(BackendTab.YOUTH) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            modifier = Modifier.testTag("backend_tab_youth"),
                            label = {
                                Text(
                                    "Youth (${allYouth.size})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                        SegmentedButton(
                            selected = activeTab == BackendTab.VISITORS,
                            onClick = { onTabChange(BackendTab.VISITORS) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            modifier = Modifier.testTag("backend_tab_visitors"),
                            label = {
                                Text(
                                    "Visitors (${allVisitors.size})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                if (activeTab == BackendTab.YOUTH) "Search youth by name, email, phone..."
                                else "Search visitors by name, email, phone..."
                            )
                        },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("backend_search_input"),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Filter chips row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (activeTab == BackendTab.YOUTH) {
                            FilterChip(
                                selected = youthFilter == null,
                                onClick = { youthFilter = null },
                                label = { Text("All") },
                            )
                            YouthStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = youthFilter == st,
                                    onClick = { youthFilter = if (youthFilter == st) null else st },
                                    label = { Text(st.label) },
                                )
                            }
                        } else {
                            FilterChip(
                                selected = visitorFilter == null,
                                onClick = { visitorFilter = null },
                                label = { Text("All") },
                            )
                            VisitorStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = visitorFilter == st,
                                    onClick = { visitorFilter = if (visitorFilter == st) null else st },
                                    label = { Text(st.label) },
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Directory list
                    when {
                        activeTab == BackendTab.YOUTH -> {
                            when (youthState) {
                                UiState.Loading -> LoadingDirectoryPane()
                                is UiState.Error -> EmptyDirectoryState(
                                    icon = Icons.Rounded.Groups,
                                    title = "Could not load youth data",
                                    description = youthState.message,
                                )
                                is UiState.Success -> {
                                    if (filteredYouth.isEmpty()) {
                                        EmptyDirectoryState(
                                            icon = Icons.Rounded.Groups,
                                            title = if (allYouth.isEmpty()) "No youth registered yet" else "No matching youth records",
                                            description = if (allYouth.isEmpty()) "Register the first JCC Youth member to populate the Admin Portal." else "Try adjusting your search or status filter.",
                                            actionLabel = if (allYouth.isEmpty()) "Register Youth" else null,
                                            onActionClick = if (allYouth.isEmpty()) onNavigateYouthReg else null,
                                        )
                                    } else {
                                        LazyColumn(
                                            contentPadding = PaddingValues(bottom = 28.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            items(filteredYouth, key = { it.id }) { member ->
                                                val isActive = member.parsedStatus == YouthStatus.ACTIVE
                                                DirectoryRecordCard(
                                                    fullName = member.fullName,
                                                    email = member.email,
                                                    phone = member.phone,
                                                    metaLine = listOfNotNull(
                                                        member.ageGroup.takeIf { it.isNotBlank() },
                                                        member.ministry.takeIf { it.isNotBlank() },
                                                        formatTimestamp(member.createdAt),
                                                    ).joinToString(" • "),
                                                    badgeText = member.parsedStatus.label,
                                                    badgeBg = if (isActive) SoftSage else MaterialTheme.colorScheme.surfaceVariant,
                                                    badgeFg = if (isActive) SageGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    avatarBg = MaterialTheme.colorScheme.primaryContainer,
                                                    avatarFg = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    isSelected = isWide && selectedYouthId == member.id,
                                                    onClick = { selectedYouthId = member.id; selectedVisitorId = null },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            when (visitorsState) {
                                UiState.Loading -> LoadingDirectoryPane()
                                is UiState.Error -> EmptyDirectoryState(
                                    icon = Icons.Rounded.PersonAdd,
                                    title = "Could not load visitor data",
                                    description = visitorsState.message,
                                )
                                is UiState.Success -> {
                                    if (filteredVisitors.isEmpty()) {
                                        EmptyDirectoryState(
                                            icon = Icons.Rounded.PersonAdd,
                                            title = if (allVisitors.isEmpty()) "No visitors checked in yet" else "No matching visitor records",
                                            description = if (allVisitors.isEmpty()) "Use Visitor Check-In to register new guests for follow-up." else "Try adjusting your search or status filter.",
                                            actionLabel = if (allVisitors.isEmpty()) "Register Visitor" else null,
                                            onActionClick = if (allVisitors.isEmpty()) onNavigateVisitorReg else null,
                                        )
                                    } else {
                                        LazyColumn(
                                            contentPadding = PaddingValues(bottom = 28.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            items(filteredVisitors, key = { it.id }) { visitor ->
                                                val (bg, fg) = when (visitor.parsedStatus) {
                                                    VisitorStatus.NEW -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                                    VisitorStatus.CONTACTED -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                                                    VisitorStatus.CONNECTED -> SoftSage to SageGreen
                                                }
                                                DirectoryRecordCard(
                                                    fullName = visitor.fullName,
                                                    email = visitor.email,
                                                    phone = visitor.phone,
                                                    metaLine = listOfNotNull(
                                                        if (visitor.firstTime) "First-time guest" else "Returning guest",
                                                        visitor.invitedBy.takeIf { it.isNotBlank() }?.let { "Invited by $it" },
                                                        formatTimestamp(visitor.createdAt),
                                                    ).joinToString(" • "),
                                                    badgeText = visitor.parsedStatus.label,
                                                    badgeBg = bg,
                                                    badgeFg = fg,
                                                    avatarBg = MaterialTheme.colorScheme.tertiaryContainer,
                                                    avatarFg = MaterialTheme.colorScheme.onTertiaryContainer,
                                                    isSelected = isWide && selectedVisitorId == visitor.id,
                                                    onClick = { selectedVisitorId = visitor.id; selectedYouthId = null },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Side-by-side Detail Pane on Expanded screens
            if (isWide) {
                Surface(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .padding(top = 16.dp, end = 20.dp, bottom = 16.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                ) {
                    when {
                        activeTab == BackendTab.YOUTH && selectedYouth != null -> {
                            YouthDetailContent(
                                member = selectedYouth,
                                isAdmin = isAdmin,
                                isSubmitting = isSubmitting,
                                onSave = { name, email, phone, age, ministry, notes, status ->
                                    onUpdateYouth(selectedYouth.id, name, email, phone, age, ministry, notes, status) {}
                                },
                                onDelete = {
                                    onDeleteYouth(selectedYouth.id) { selectedYouthId = null }
                                },
                            )
                        }
                        activeTab == BackendTab.VISITORS && selectedVisitor != null -> {
                            VisitorDetailContent(
                                visitor = selectedVisitor,
                                isAdmin = isAdmin,
                                isSubmitting = isSubmitting,
                                onSave = { name, email, phone, invitedBy, note, firstTime, status ->
                                    onUpdateVisitor(selectedVisitor.id, name, email, phone, invitedBy, note, firstTime, status) {}
                                },
                                onDelete = {
                                    onDeleteVisitor(selectedVisitor.id) { selectedVisitorId = null }
                                },
                            )
                        }
                        else -> {
                            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Select a record to view contact actions, edit details, or update status.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Modal Bottom Sheet on Compact / Medium screens
        if (!isWide && activeTab == BackendTab.YOUTH && selectedYouth != null) {
            ModalBottomSheet(
                onDismissRequest = { selectedYouthId = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            ) {
                YouthDetailContent(
                    member = selectedYouth,
                    isAdmin = isAdmin,
                    isSubmitting = isSubmitting,
                    onSave = { name, email, phone, age, ministry, notes, status ->
                        onUpdateYouth(selectedYouth.id, name, email, phone, age, ministry, notes, status) {
                            selectedYouthId = null
                        }
                    },
                    onDelete = {
                        onDeleteYouth(selectedYouth.id) { selectedYouthId = null }
                    },
                )
            }
        }

        if (!isWide && activeTab == BackendTab.VISITORS && selectedVisitor != null) {
            ModalBottomSheet(
                onDismissRequest = { selectedVisitorId = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            ) {
                VisitorDetailContent(
                    visitor = selectedVisitor,
                    isAdmin = isAdmin,
                    isSubmitting = isSubmitting,
                    onSave = { name, email, phone, invitedBy, note, firstTime, status ->
                        onUpdateVisitor(selectedVisitor.id, name, email, phone, invitedBy, note, firstTime, status) {
                            selectedVisitorId = null
                        }
                    },
                    onDelete = {
                        onDeleteVisitor(selectedVisitor.id) { selectedVisitorId = null }
                    },
                )
            }
        }
    }
}

@Composable
private fun LoadingDirectoryPane() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun DirectoryRecordCard(
    fullName: String,
    email: String,
    phone: String,
    metaLine: String,
    badgeText: String,
    badgeBg: Color,
    badgeFg: Color,
    avatarBg: Color,
    avatarFg: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surface,
        tonalElevation = if (isSelected) 3.dp else 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MonogramAvatar(
                fullName = fullName,
                containerColor = avatarBg,
                contentColor = avatarFg,
                size = 44.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    StatusBadge(text = badgeText, containerColor = badgeBg, contentColor = badgeFg)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = phone,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Open details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
