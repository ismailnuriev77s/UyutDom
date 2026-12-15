package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.ApartmentFormInput
import com.example.domain.ListingValidationResult
import com.example.ui.components.ApartmentPhoto
import com.example.ui.components.presetDrawableForKey
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddListingScreen(
    form: ApartmentFormInput,
    validation: ListingValidationResult,
    onFormChange: ((ApartmentFormInput) -> ApartmentFormInput) -> Unit,
    onSubmit: () -> Unit,
    onCancelEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                // Copy the picked image into app storage so it survives process restarts and
                // does not depend on a temporary content:// permission from the picker.
                val storedImage = withContext(Dispatchers.IO) {
                    runCatching {
                        val photoDir = File(context.filesDir, "listing_photos").apply { mkdirs() }
                        val photoFile = File(photoDir, "listing_${UUID.randomUUID()}.jpg")
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            photoFile.outputStream().use { output -> input.copyTo(output) }
                        } ?: return@runCatching null
                        Uri.fromFile(photoFile).toString()
                    }.getOrNull()
                }
                onFormChange { it.copy(imageKey = storedImage ?: uri.toString()) }
            }
        }
    }

    val isEditing = form.editingId != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isEditing) "Редактирование объявления" else "Сдать квартиру",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Заполните параметры — объявление сразу появится в каталоге.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(MaterialTheme.shapes.large)
        ) {
            ApartmentPhoto(
                imageKey = form.imageKey,
                contentDescription = "Выбранное фото квартиры",
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.testTag("pick_photo_button")
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Фото из галереи")
            }
            Text(
                text = "или выберите готовый интерьер:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val presets = listOf(
            "loft" to "Лофт",
            "studio" to "Студия",
            "family" to "Семейная",
            "penthouse" to "Пентхаус"
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(presets) { (key, label) ->
                val selected = form.imageKey == key
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable {
                        onFormChange { it.copy(imageKey = key) }
                    }
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = presetDrawableForKey(key)),
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 88.dp, height = 62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (selected) {
                                        Modifier.border(
                                            2.5.dp,
                                            MaterialTheme.colorScheme.primary,
                                            RoundedCornerShape(12.dp)
                                        )
                                    } else Modifier
                                )
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Выбрано",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        OutlinedTextField(
            value = form.title,
            onValueChange = { v -> onFormChange { it.copy(title = v) } },
            label = { Text("Заголовок объявления *") },
            placeholder = { Text("Например: Светлая двушка рядом с метро") },
            isError = validation.titleError != null,
            supportingText = validation.titleError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_title_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = form.city,
                onValueChange = { v -> onFormChange { it.copy(city = v) } },
                label = { Text("Город *") },
                isError = validation.cityError != null,
                supportingText = validation.cityError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_city_input")
            )
            OutlinedTextField(
                value = form.district,
                onValueChange = { v -> onFormChange { it.copy(district = v) } },
                label = { Text("Район *") },
                isError = validation.districtError != null,
                supportingText = validation.districtError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_district_input")
            )
        }

        OutlinedTextField(
            value = form.address,
            onValueChange = { v -> onFormChange { it.copy(address = v) } },
            label = { Text("Улица и номер дома *") },
            isError = validation.addressError != null,
            supportingText = validation.addressError?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_address_input")
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Количество комнат", style = MaterialTheme.typography.titleMedium)
            val roomsList = listOf(0 to "Студия", 1 to "1", 2 to "2", 3 to "3+")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                roomsList.forEach { (r, label) ->
                    FilterChip(
                        selected = form.rooms == r,
                        onClick = { onFormChange { it.copy(rooms = r) } },
                        label = { Text(label) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = form.priceRubText,
                onValueChange = { v -> onFormChange { it.copy(priceRubText = v.filter { c -> c.isDigit() }) } },
                label = { Text("Цена ₽/мес *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = validation.priceError != null,
                supportingText = validation.priceError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_price_input")
            )
            OutlinedTextField(
                value = form.depositRubText,
                onValueChange = { v -> onFormChange { it.copy(depositRubText = v.filter { c -> c.isDigit() }) } },
                label = { Text("Залог, ₽") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = validation.depositError != null,
                supportingText = validation.depositError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_deposit_input")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = form.areaText,
                onValueChange = { v -> onFormChange { it.copy(areaText = v) } },
                label = { Text("Площадь, м² *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                isError = validation.areaError != null,
                supportingText = validation.areaError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_area_input")
            )
            OutlinedTextField(
                value = form.floorText,
                onValueChange = { v -> onFormChange { it.copy(floorText = v.filter { c -> c.isDigit() }) } },
                label = { Text("Этаж *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = validation.floorError != null,
                singleLine = true,
                modifier = Modifier
                    .weight(0.7f)
                    .testTag("add_floor_input")
            )
            OutlinedTextField(
                value = form.totalFloorsText,
                onValueChange = { v -> onFormChange { it.copy(totalFloorsText = v.filter { c -> c.isDigit() }) } },
                label = { Text("Всего *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = validation.floorError != null,
                singleLine = true,
                modifier = Modifier
                    .weight(0.7f)
                    .testTag("add_total_floors_input")
            )
        }
        if (validation.floorError != null) {
            Text(
                text = validation.floorError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Удобства", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = form.hasWifi,
                    onClick = { onFormChange { it.copy(hasWifi = !it.hasWifi) } },
                    label = { Text("Wi-Fi") }
                )
                FilterChip(
                    selected = form.petsAllowed,
                    onClick = { onFormChange { it.copy(petsAllowed = !it.petsAllowed) } },
                    label = { Text("Можно с животными") }
                )
                FilterChip(
                    selected = form.hasParking,
                    onClick = { onFormChange { it.copy(hasParking = !it.hasParking) } },
                    label = { Text("Парковка") }
                )
                FilterChip(
                    selected = form.hasBalcony,
                    onClick = { onFormChange { it.copy(hasBalcony = !it.hasBalcony) } },
                    label = { Text("Балкон") }
                )
                FilterChip(
                    selected = form.hasAc,
                    onClick = { onFormChange { it.copy(hasAc = !it.hasAc) } },
                    label = { Text("Кондиционер") }
                )
            }
        }

        OutlinedTextField(
            value = form.description,
            onValueChange = { v -> onFormChange { it.copy(description = v) } },
            label = { Text("Описание квартиры *") },
            minLines = 3,
            maxLines = 5,
            isError = validation.descriptionError != null,
            supportingText = validation.descriptionError?.let { { Text(it) } },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_description_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = form.ownerName,
                onValueChange = { v -> onFormChange { it.copy(ownerName = v) } },
                label = { Text("Имя владельца *") },
                isError = validation.ownerNameError != null,
                supportingText = validation.ownerNameError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_owner_name_input")
            )
            OutlinedTextField(
                value = form.ownerPhone,
                onValueChange = { v -> onFormChange { it.copy(ownerPhone = v) } },
                label = { Text("Телефон *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = validation.ownerPhoneError != null,
                supportingText = validation.ownerPhoneError?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_owner_phone_input")
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onCancelEdit != null) {
                OutlinedButton(
                    onClick = onCancelEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("Отмена")
                }
            }
            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 520.dp)
                    .height(52.dp)
                    .testTag("add_submit_button")
            ) {
                Text(if (isEditing) "Сохранить изменения" else "Опубликовать объявление")
            }
        }
    }
}
