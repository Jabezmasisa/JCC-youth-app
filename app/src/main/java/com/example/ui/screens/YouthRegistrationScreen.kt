package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.data.JccConstants
import com.example.ui.AppEvent
import com.example.ui.components.FormInputField
import com.example.ui.components.SuccessConfirmationCard
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YouthRegistrationScreen(
    isSubmitting: Boolean,
    events: SharedFlow<AppEvent>,
    onSubmit: (fullName: String, email: String, phone: String, ageGroup: String, ministry: String, notes: String) -> Unit,
    onViewInBackend: () -> Unit,
    onBackHome: () -> Unit,
) {
    BackHandler { onBackHome() }

    val haptics = LocalHapticFeedback.current

    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var ageGroup by rememberSaveable { mutableStateOf("") }
    var ministry by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmedName by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(events) {
        events.collect { event ->
            if (event is AppEvent.YouthRegistered) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                confirmedName = event.fullName
                fullName = ""
                email = ""
                phone = ""
                ageGroup = ""
                ministry = ""
                notes = ""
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
                    text = stringResource(R.string.youth_reg_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.youth_reg_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Image(
                painter = painterResource(id = R.drawable.img_youth_connect),
                contentDescription = stringResource(R.string.cd_youth_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
                    .clip(MaterialTheme.shapes.large),
            )

            AnimatedVisibility(visible = confirmedName != null) {
                SuccessConfirmationCard(
                    title = "Welcome, ${confirmedName.orEmpty()}!",
                    subtitle = "Your JCC Youth registration is now saved in the Admin Portal.",
                    primaryButtonLabel = "Admin Portal",
                    onPrimaryClick = onViewInBackend,
                    secondaryButtonLabel = "Add Another",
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
                        text = "Required Information",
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
                        placeholder = "e.g., Grace Johnson",
                        leadingIcon = Icons.Rounded.Person,
                        errorText = nameError,
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.testTag("youth_name_input"),
                    )

                    FormInputField(
                        value = email,
                        onValueChange = {
                            email = it
                            if (emailError != null) emailError = null
                        },
                        label = stringResource(R.string.label_email),
                        placeholder = "e.g., grace@example.com",
                        leadingIcon = Icons.Rounded.Email,
                        errorText = emailError,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.testTag("youth_email_input"),
                    )

                    FormInputField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            if (phoneError != null) phoneError = null
                        },
                        label = stringResource(R.string.label_phone),
                        placeholder = "e.g., +1 555-234-5678",
                        leadingIcon = Icons.Rounded.Phone,
                        errorText = phoneError,
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done,
                        modifier = Modifier.testTag("youth_phone_input"),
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
                    Text(
                        text = "Get Connected (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_age_group),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            JccConstants.AGE_GROUPS.forEach { option ->
                                FilterChip(
                                    selected = ageGroup == option,
                                    onClick = { ageGroup = if (ageGroup == option) "" else option },
                                    label = { Text(option) },
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.label_ministry),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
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
                        placeholder = "Tell us how you'd like to serve or connect...",
                        leadingIcon = Icons.Rounded.Notes,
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
                        onSubmit(fullName, email, phone, ageGroup, ministry, notes)
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("submit_youth_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Saving to Admin Portal...")
                } else {
                    Icon(
                        imageVector = Icons.Rounded.HowToReg,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.action_register_youth))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
