package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FormValidator
import com.example.ui.AppEvent
import com.example.ui.components.FormInputField
import com.example.ui.components.SuccessConfirmationCard
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun VisitorRegistrationScreen(
    isSubmitting: Boolean,
    events: SharedFlow<AppEvent>,
    onSubmit: (fullName: String, email: String, phone: String, invitedBy: String, visitNote: String, firstTime: Boolean) -> Unit,
    onViewInBackend: () -> Unit,
    onBackHome: () -> Unit,
) {
    BackHandler { onBackHome() }

    val haptics = LocalHapticFeedback.current

    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var invitedBy by rememberSaveable { mutableStateOf("") }
    var visitNote by rememberSaveable { mutableStateOf("") }
    var firstTime by rememberSaveable { mutableStateOf(true) }

    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmedName by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(events) {
        events.collect { event ->
            if (event is AppEvent.VisitorRegistered) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                confirmedName = event.fullName
                fullName = ""
                email = ""
                phone = ""
                invitedBy = ""
                visitNote = ""
                firstTime = true
                nameError = null
                emailError = null
                phoneError = null
            }
        }
    }

    val invalidNameMsg = stringResource(R.string.error_full_name_invalid)
    val invalidEmailMsg = stringResource(R.string.error_email_invalid)
    val invalidPhoneMsg = stringResource(R.string.error_phone_invalid)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.visitor_reg_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.visitor_reg_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Image(
                painter = painterResource(id = R.drawable.img_visitor_welcome),
                contentDescription = stringResource(R.string.cd_visitor_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .clip(MaterialTheme.shapes.large),
            )

            AnimatedVisibility(visible = confirmedName != null) {
                SuccessConfirmationCard(
                    title = "Visitor Checked In: ${confirmedName.orEmpty()}",
                    subtitle = "Saved to the JCC Youth Admin Portal visitor list for team follow-up.",
                    primaryButtonLabel = "View Visitors",
                    onPrimaryClick = onViewInBackend,
                    secondaryButtonLabel = "Register Another",
                    onSecondaryClick = { confirmedName = null },
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = "Visitor Contact Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    FormInputField(
                        value = fullName,
                        onValueChange = {
                            fullName = it
                            if (nameError != null) nameError = null
                        },
                        label = stringResource(R.string.label_full_name),
                        placeholder = "e.g., Daniel Carter",
                        leadingIcon = Icons.Rounded.Person,
                        errorText = nameError,
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.testTag("visitor_name_input"),
                    )

                    FormInputField(
                        value = email,
                        onValueChange = {
                            email = it
                            if (emailError != null) emailError = null
                        },
                        label = stringResource(R.string.label_email),
                        placeholder = "e.g., daniel@example.com",
                        leadingIcon = Icons.Rounded.Email,
                        errorText = emailError,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.testTag("visitor_email_input"),
                    )

                    FormInputField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            if (phoneError != null) phoneError = null
                        },
                        label = stringResource(R.string.label_phone),
                        placeholder = "e.g., +1 555-987-6543",
                        leadingIcon = Icons.Rounded.Phone,
                        errorText = phoneError,
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done,
                        modifier = Modifier.testTag("visitor_phone_input"),
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_first_time),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (firstTime) "Flagged for warm first-time welcome" else "Returning guest",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = firstTime,
                            onCheckedChange = { firstTime = it },
                            modifier = Modifier.testTag("visitor_first_time_switch"),
                        )
                    }

                    FormInputField(
                        value = invitedBy,
                        onValueChange = { invitedBy = it.take(100) },
                        label = stringResource(R.string.label_invited_by),
                        placeholder = "Friend or family member's name",
                        leadingIcon = Icons.Rounded.GroupAdd,
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    )

                    FormInputField(
                        value = visitNote,
                        onValueChange = { visitNote = it.take(500) },
                        label = stringResource(R.string.label_visit_note),
                        placeholder = "Questions, small group interest, or prayer request...",
                        leadingIcon = Icons.Rounded.FavoriteBorder,
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                        singleLine = false,
                        minLines = 2,
                    )
                }
            }

            Button(
                onClick = {
                    val validName = FormValidator.isValidFullName(fullName)
                    val validEmail = FormValidator.isValidEmail(email)
                    val validPhone = FormValidator.isValidPhone(phone)

                    nameError = if (validName) null else invalidNameMsg
                    emailError = if (validEmail) null else invalidEmailMsg
                    phoneError = if (validPhone) null else invalidPhoneMsg

                    if (validName && validEmail && validPhone) {
                        confirmedName = null
                        onSubmit(fullName, email, phone, invitedBy, visitNote, firstTime)
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_visitor_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onTertiary,
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Checking In...")
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_register_visitor))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
