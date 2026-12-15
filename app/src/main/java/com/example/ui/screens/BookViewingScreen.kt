package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ApartmentEntity
import com.example.data.local.ViewingRequestEntity
import com.example.domain.ViewingDates
import com.example.domain.ViewingFormInput
import com.example.domain.ViewingValidationResult
import com.example.notifications.ViewingNotificationHelper
import com.example.notifications.ViewingReminderScheduler

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookViewingScreen(
    apartment: ApartmentEntity?,
    form: ViewingFormInput,
    validation: ViewingValidationResult,
    onFormChange: ((ViewingFormInput) -> ViewingFormInput) -> Unit,
    onSubmit: (ApartmentEntity, (ViewingRequestEntity) -> Unit) -> Unit,
    onBack: () -> Unit,
    onBookedSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onFormChange { it.copy(reminderEnabled = granted) }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("Запись на просмотр") },
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("viewing_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (apartment == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Квартира не найдена")
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Назад") }
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = apartment.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${apartment.city}, ${apartment.district}, ${apartment.address}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = form.visitorName,
                onValueChange = { v -> onFormChange { it.copy(visitorName = v) } },
                label = { Text("Ваше имя *") },
                isError = validation.nameError != null,
                supportingText = validation.nameError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("viewing_name_input")
            )

            OutlinedTextField(
                value = form.visitorPhone,
                onValueChange = { v -> onFormChange { it.copy(visitorPhone = v) } },
                label = { Text("Контактный телефон *") },
                placeholder = { Text("+7 (999) 123-45-67") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = validation.phoneError != null,
                supportingText = validation.phoneError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("viewing_phone_input")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.preferredDate,
                    onValueChange = { v -> onFormChange { it.copy(preferredDate = v) } },
                    label = { Text("Дата просмотра *") },
                    placeholder = { Text(ViewingDates.dateAfterDays(1)) },
                    isError = validation.dateError != null,
                    supportingText = validation.dateError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("viewing_date_input")
                )

                val quickDates = remember {
                    listOf(1, 2, 3, 7).map { offset -> ViewingDates.dateAfterDays(offset) }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickDates.forEach { d ->
                        FilterChip(
                            selected = form.preferredDate == d,
                            onClick = { onFormChange { it.copy(preferredDate = d) } },
                            label = { Text(d) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = form.preferredTime,
                    onValueChange = { v -> onFormChange { it.copy(preferredTime = v) } },
                    label = { Text("Время *") },
                    placeholder = { Text("18:00") },
                    isError = validation.timeError != null,
                    supportingText = validation.timeError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("viewing_time_input")
                )

                val quickTimes = listOf("11:00", "14:00", "18:00", "19:30")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickTimes.forEach { t ->
                        FilterChip(
                            selected = form.preferredTime == t,
                            onClick = { onFormChange { it.copy(preferredTime = t) } },
                            label = { Text(t) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = form.comment,
                onValueChange = { v -> onFormChange { it.copy(comment = v) } },
                label = { Text("Комментарий владельцу (необязательно)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("viewing_comment_input")
            )

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                text = "Локальное напоминание",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Отправить уведомление о записи",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = form.reminderEnabled,
                        onCheckedChange = { enabled ->
                            val needsPermission = enabled &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !ViewingNotificationHelper.hasNotificationPermission(context)
                            if (needsPermission) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onFormChange { it.copy(reminderEnabled = enabled) }
                            }
                        },
                        modifier = Modifier.testTag("viewing_reminder_switch")
                    )
                }
            }

            Button(
                onClick = {
                    onSubmit(apartment) { saved ->
                        if (saved.reminderEnabled) {
                            ViewingReminderScheduler.schedule(context, saved)
                            ViewingNotificationHelper.showViewingConfirmation(
                                context = context,
                                requestId = saved.id,
                                apartmentTitle = saved.apartmentTitle,
                                address = saved.apartmentAddress,
                                date = saved.preferredDate,
                                time = saved.preferredTime
                            )
                        }
                        onBookedSuccess()
                    }
                },
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("viewing_submit_button")
            ) {
                Text("Подтвердить запись")
            }
        }
    }
}
