package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ApartmentEntity
import com.example.domain.ApartmentFilter
import com.example.domain.ApartmentFilterEngine
import com.example.domain.ListingValidator
import com.example.domain.SortOption

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterScreen(
    initialFilter: ApartmentFilter,
    allApartments: List<ApartmentEntity>,
    availableCities: List<String>,
    onApply: (ApartmentFilter) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(initialFilter) { mutableStateOf(initialFilter) }
    var minPriceText by remember(initialFilter) {
        mutableStateOf(initialFilter.minPriceRub?.toString() ?: "")
    }
    var maxPriceText by remember(initialFilter) {
        mutableStateOf(initialFilter.maxPriceRub?.toString() ?: "")
    }

    val minPriceInt = minPriceText.trim().toIntOrNull()
    val maxPriceInt = maxPriceText.trim().toIntOrNull()
    val priceRangeError = ListingValidator.validatePriceRange(minPriceInt, maxPriceInt)

    val effectiveDraft = draft.copy(
        minPriceRub = minPriceInt,
        maxPriceRub = maxPriceInt
    )
    val previewCount = remember(effectiveDraft, allApartments) {
        ApartmentFilterEngine.filterAndSort(allApartments, effectiveDraft).size
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("Фильтры и сортировка") },
                windowInsets = WindowInsets(0, 0, 0, 0),
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("filter_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            draft = ApartmentFilter(searchQuery = initialFilter.searchQuery)
                            minPriceText = ""
                            maxPriceText = ""
                        },
                        modifier = Modifier.testTag("filter_reset_button")
                    ) {
                        Text("Сбросить")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            if (priceRangeError == null) {
                                onApply(effectiveDraft)
                            }
                        },
                        enabled = priceRangeError == null,
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("filter_apply_button")
                    ) {
                        Text("Показать варианты: $previewCount")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Город", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = draft.selectedCity == null,
                        onClick = { draft = draft.copy(selectedCity = null) },
                        label = { Text("Все города") }
                    )
                    availableCities.forEach { city ->
                        FilterChip(
                            selected = draft.selectedCity == city,
                            onClick = {
                                draft = draft.copy(
                                    selectedCity = if (draft.selectedCity == city) null else city
                                )
                            },
                            label = { Text(city) }
                        )
                    }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Цена аренды в месяц (₽)", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = minPriceText,
                        onValueChange = { value ->
                            minPriceText = value.filter { it.isDigit() }
                        },
                        label = { Text("От, ₽") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = priceRangeError != null,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_min_price_input")
                    )
                    OutlinedTextField(
                        value = maxPriceText,
                        onValueChange = { value ->
                            maxPriceText = value.filter { it.isDigit() }
                        },
                        label = { Text("До, ₽") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = priceRangeError != null,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_max_price_input")
                    )
                }
                if (priceRangeError != null) {
                    Text(
                        text = priceRangeError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Количество комнат", style = MaterialTheme.typography.titleMedium)
                val roomOptions = listOf(0 to "Студия", 1 to "1 комната", 2 to "2 комнаты", 3 to "3+ комнаты")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roomOptions.forEach { (value, label) ->
                        val isSelected = value in draft.selectedRooms
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                val next = if (isSelected) draft.selectedRooms - value else draft.selectedRooms + value
                                draft = draft.copy(selectedRooms = next)
                            },
                            label = { Text(label) }
                        )
                    }
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Удобства", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = draft.requireWifi,
                        onClick = { draft = draft.copy(requireWifi = !draft.requireWifi) },
                        label = { Text("Wi-Fi") }
                    )
                    FilterChip(
                        selected = draft.requirePetsAllowed,
                        onClick = { draft = draft.copy(requirePetsAllowed = !draft.requirePetsAllowed) },
                        label = { Text("Можно с животными") }
                    )
                    FilterChip(
                        selected = draft.requireParking,
                        onClick = { draft = draft.copy(requireParking = !draft.requireParking) },
                        label = { Text("Парковка") }
                    )
                    FilterChip(
                        selected = draft.requireBalcony,
                        onClick = { draft = draft.copy(requireBalcony = !draft.requireBalcony) },
                        label = { Text("Балкон") }
                    )
                    FilterChip(
                        selected = draft.requireAc,
                        onClick = { draft = draft.copy(requireAc = !draft.requireAc) },
                        label = { Text("Кондиционер") }
                    )
                }
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Сортировка", style = MaterialTheme.typography.titleMedium)
                SortOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { draft = draft.copy(sortOption = option) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = draft.sortOption == option,
                            onClick = { draft = draft.copy(sortOption = option) }
                        )
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
