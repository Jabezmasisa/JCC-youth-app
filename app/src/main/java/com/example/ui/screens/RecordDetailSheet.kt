package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FormValidator
import com.example.data.JccConstants
import com.example.data.Visitor
import com.example.data.VisitorStatus
import com.example.data.YouthMember
import com.example.data.YouthStatus
import com.example.ui.components.FormInputField
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.formatTimestamp
import com.example.ui.components.openDialer
import com.example.ui.components.openEmailClient

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YouthDetailContent(
    member: YouthMember,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onSave: (fullName: String, email: String, phone: String, ageGroup: String, ministry: String, notes: String, status: YouthStatus) -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    var fullName by remember(member.id) { mutableStateOf(member.fullName) }
    var email by remember(member.id) { mutableStateOf(member.email) }
    var phone by remember(member.id) { mutableStateOf(member.phone) }
    var ageGroup by remember(member.id) { mutableStateOf(member.ageGroup) }
    var ministry by remember(member.id) { mutableStateOf(member.ministry) }
    var notes by remember(member.id) { mutableStateOf(member.notes) }
    var status by remember(member.id) { mutableStateOf(member.parsedStatus) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    val invalidNameMsg = stringResource(R.string.error_full_name_invalid)
    val invalidEmailMsg = stringResource(R.string.error_email_invalid)
    val invalidPhoneMsg = stringResource(R.string.error_phone_invalid)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MonogramAvatar(
                fullName = member.fullName,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 52.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(member.fullName, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Registered ${formatTimestamp(member.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { openDialer(context, member.phone) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_call))
            }
            OutlinedButton(
                onClick = { openEmailClient(context, member.email, "JCC Youth Fellowship") },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_email))
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (isAdmin) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Member Status (Admin)", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    YouthStatus.entries.forEach { option ->
                        FilterChip(
                            selected = status == option,
                            onClick = { status = option },
                            label = { Text(option.label) },
                        )
                    }
                }
            }
        }

        FormInputField(
            value = fullName,
            onValueChange = { fullName = it; nameError = null },
            label = stringResource(R.string.label_full_name),
            placeholder = "Full name",
            leadingIcon = Icons.Rounded.Person,
            errorText = nameError,
            capitalization = KeyboardCapitalization.Words,
        )
        FormInputField(
            value = email,
            onValueChange = { email = it; emailError = null },
            label = stringResource(R.string.label_email),
            placeholder = "Email",
            leadingIcon = Icons.Rounded.Email,
            errorText = emailError,
            keyboardType = KeyboardType.Email,
        )
        FormInputField(
            value = phone,
            onValueChange = { phone = it; phoneError = null },
            label = stringResource(R.string.label_phone),
            placeholder = "Phone",
            leadingIcon = Icons.Rounded.Phone,
            errorText = phoneError,
            keyboardType = KeyboardType.Phone,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.label_age_group), style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JccConstants.AGE_GROUPS.forEach { option ->
                    FilterChip(
                        selected = ageGroup == option,
                        onClick = { ageGroup = if (ageGroup == option) "" else option },
                        label = { Text(option) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.label_ministry), style = MaterialTheme.typography.labelMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JccConstants.MINISTRIES.forEach { option ->
                    FilterChip(
                        selected = ministry == option,
                        onClick = { ministry = if (ministry == option) "" else option },
                        label = { Text(option) },
                    )
                }
            }
        }

        FormInputField(
            value = notes,
            onValueChange = { notes = it.take(500) },
            label = stringResource(R.string.label_notes),
            placeholder = "Notes...",
            leadingIcon = Icons.Rounded.Notes,
            singleLine = false,
            minLines = 2,
            imeAction = ImeAction.Done,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                enabled = !isSubmitting,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Delete")
            }
            Button(
                onClick = {
                    val vName = FormValidator.isValidFullName(fullName)
                    val vEmail = FormValidator.isValidEmail(email)
                    val vPhone = FormValidator.isValidPhone(phone)
                    nameError = if (vName) null else invalidNameMsg
                    emailError = if (vEmail) null else invalidEmailMsg
                    phoneError = if (vPhone) null else invalidPhoneMsg
                    if (vName && vEmail && vPhone) {
                        onSave(fullName, email, phone, ageGroup, ministry, notes, status)
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_save_changes))
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Youth Record?") },
            text = { Text("Remove ${member.fullName} from the JCC Youth Admin Portal? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisitorDetailContent(
    visitor: Visitor,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onSave: (fullName: String, email: String, phone: String, invitedBy: String, visitNote: String, firstTime: Boolean, status: VisitorStatus) -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    var fullName by remember(visitor.id) { mutableStateOf(visitor.fullName) }
    var email by remember(visitor.id) { mutableStateOf(visitor.email) }
    var phone by remember(visitor.id) { mutableStateOf(visitor.phone) }
    var invitedBy by remember(visitor.id) { mutableStateOf(visitor.invitedBy) }
    var visitNote by remember(visitor.id) { mutableStateOf(visitor.visitNote) }
    var firstTime by remember(visitor.id) { mutableStateOf(visitor.firstTime) }
    var followUpStatus by remember(visitor.id) { mutableStateOf(visitor.parsedStatus) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    val invalidNameMsg = stringResource(R.string.error_full_name_invalid)
    val invalidEmailMsg = stringResource(R.string.error_email_invalid)
    val invalidPhoneMsg = stringResource(R.string.error_phone_invalid)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MonogramAvatar(
                fullName = visitor.fullName,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                size = 52.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(visitor.fullName, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "Visited ${formatTimestamp(visitor.createdAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { openDialer(context, visitor.phone) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_call))
            }
            OutlinedButton(
                onClick = { openEmailClient(context, visitor.email, "Great meeting you at JCC Youth!") },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_email))
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (isAdmin) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Follow-Up Status (Admin)", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VisitorStatus.entries.forEach { option ->
                        FilterChip(
                            selected = followUpStatus == option,
                            onClick = { followUpStatus = option },
                            label = { Text(option.label) },
                        )
                    }
                }
            }
        }

        FormInputField(
            value = fullName,
            onValueChange = { fullName = it; nameError = null },
            label = stringResource(R.string.label_full_name),
            placeholder = "Full name",
            leadingIcon = Icons.Rounded.Person,
            errorText = nameError,
            capitalization = KeyboardCapitalization.Words,
        )
        FormInputField(
            value = email,
            onValueChange = { email = it; emailError = null },
            label = stringResource(R.string.label_email),
            placeholder = "Email",
            leadingIcon = Icons.Rounded.Email,
            errorText = emailError,
            keyboardType = KeyboardType.Email,
        )
        FormInputField(
            value = phone,
            onValueChange = { phone = it; phoneError = null },
            label = stringResource(R.string.label_phone),
            placeholder = "Phone",
            leadingIcon = Icons.Rounded.Phone,
            errorText = phoneError,
            keyboardType = KeyboardType.Phone,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(stringResource(R.string.label_first_time), style = MaterialTheme.typography.titleSmall)
            Switch(checked = firstTime, onCheckedChange = { firstTime = it })
        }
        FormInputField(
            value = invitedBy,
            onValueChange = { invitedBy = it.take(100) },
            label = stringResource(R.string.label_invited_by),
            placeholder = "Invited by",
            leadingIcon = Icons.Rounded.GroupAdd,
            capitalization = KeyboardCapitalization.Words,
        )
        FormInputField(
            value = visitNote,
            onValueChange = { visitNote = it.take(500) },
            label = stringResource(R.string.label_visit_note),
            placeholder = "Follow-up notes or prayer request...",
            leadingIcon = Icons.Rounded.FavoriteBorder,
            singleLine = false,
            minLines = 2,
            imeAction = ImeAction.Done,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                enabled = !isSubmitting,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Delete")
            }
            Button(
                onClick = {
                    val vName = FormValidator.isValidFullName(fullName)
                    val vEmail = FormValidator.isValidEmail(email)
                    val vPhone = FormValidator.isValidPhone(phone)
                    nameError = if (vName) null else invalidNameMsg
                    emailError = if (vEmail) null else invalidEmailMsg
                    phoneError = if (vPhone) null else invalidPhoneMsg
                    if (vName && vEmail && vPhone) {
                        onSave(fullName, email, phone, invitedBy, visitNote, firstTime, followUpStatus)
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_save_changes))
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Visitor Record?") },
            text = { Text("Remove ${visitor.fullName} from the JCC Youth visitor list? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}
