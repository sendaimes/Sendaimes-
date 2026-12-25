package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CatalogFilters
import com.example.data.model.PartCategory
import com.example.data.model.PartCondition
import com.example.data.model.SparePart
import com.example.data.repository.SparePartsRepository
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SparePartCard
import com.example.ui.theme.OrangeAccent

@Composable
fun SearchScreen(
    filters: CatalogFilters,
    results: List<SparePart>,
    repository: SparePartsRepository,
    onQueryChange: (String) -> Unit,
    onBrandChange: (String?) -> Unit,
    onModelChange: (String?) -> Unit,
    onYearChange: (String?) -> Unit,
    onEngineChange: (String?) -> Unit,
    onCategoryToggle: (PartCategory) -> Unit,
    onConditionChange: (PartCondition) -> Unit,
    onClearFilters: () -> Unit,
    onOpenPartDetails: (String) -> Unit,
    onQuickAddToCart: (SparePart) -> Unit,
    onOpenMissingRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCascadingFilters by remember { mutableStateOf(true) }

    val brands = remember { repository.vehicleCatalog.keys.toList() }
    val models = remember(filters.brand) { repository.modelsForBrand(filters.brand) }
    val engines = remember(filters.brand, filters.model) {
        repository.enginesFor(filters.brand, filters.model)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "البحث الذكي عن القطع",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "ابحث باسم القطعة، OEM أو رقم الهيكل VIN",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (showCascadingFilters) OrangeAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clickable { showCascadingFilters = !showCascadingFilters }
                        .testTag("toggle_filters_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FilterList,
                            contentDescription = "تصفية المركبة",
                            tint = if (showCascadingFilters) OrangeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (filters.activeFilterCount > 0) "فلاتر (${filters.activeFilterCount})" else "فلاتر",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showCascadingFilters) OrangeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // Search input supporting Name / OEM / VIN
        item {
            OutlinedTextField(
                value = filters.query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = "مثال: أقراص فرامل، 40206-7512R، VF1LZ...",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "بحث",
                        tint = OrangeAccent,
                    )
                },
                trailingIcon = {
                    if (filters.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "مسح البحث")
                        }
                    } else {
                        IconButton(onClick = { onQueryChange("VF1LZ") }) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = "تجربة بحث VIN",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = OrangeAccent,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
            )
        }

        // Condition Toggle: All / New Original / Aftermarket / Used Scrap
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(PartCondition.entries) { condition ->
                    val selected = filters.condition == condition
                    FilterChip(
                        selected = selected,
                        onClick = { onConditionChange(condition) },
                        label = {
                            Text(
                                text = condition.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = OrangeAccent,
                            selectedLabelColor = Color.White,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                        ),
                        modifier = Modifier.testTag("condition_chip_${condition.name}"),
                    )
                }
            }
        }

        // Cascading Vehicle Filters Card (Brand -> Model -> Year -> Engine)
        item {
            AnimatedVisibility(visible = showCascadingFilters) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "تصفية حسب المركبة",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (filters.activeFilterCount > 0) {
                                TextButton(onClick = onClearFilters) {
                                    Text(
                                        text = "إعادة ضبط",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OrangeAccent,
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CascadeDropdown(
                                label = "الماركة",
                                value = filters.brand,
                                options = brands,
                                onSelect = onBrandChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_brand"),
                            )
                            CascadeDropdown(
                                label = "الموديل",
                                value = filters.model,
                                options = models,
                                enabled = filters.brand != null,
                                onSelect = onModelChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_model"),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CascadeDropdown(
                                label = "السنة",
                                value = filters.year,
                                options = repository.availableYears,
                                onSelect = onYearChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_year"),
                            )
                            CascadeDropdown(
                                label = "المحرك",
                                value = filters.engine,
                                options = engines,
                                enabled = filters.model != null,
                                onSelect = onEngineChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("filter_engine"),
                            )
                        }
                    }
                }
            }
        }

        // Category Quick Filter Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PartCategory.entries) { category ->
                    val selected = filters.category == category
                    FilterChip(
                        selected = selected,
                        onClick = { onCategoryToggle(category) },
                        label = {
                            Text(
                                text = category.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
        }

        // Results Count
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "النتائج (${results.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "الأسعار بالدينار الجزائري",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (results.isEmpty()) {
            item {
                EmptyStateView(
                    title = "لا توجد قطع مطابقة لبحثك",
                    subtitle = "جرب تعديل الفلاتر أو اطلب القطعة مباشرة من المحلات الموثقة في ولايتك.",
                    actionLabel = "اطلب قطعة غير متوفرة",
                    onAction = onOpenMissingRequest,
                    icon = Icons.Outlined.SearchOff,
                )
            }
        } else {
            items(results, key = { it.id }) { part ->
                SparePartCard(
                    part = part,
                    onClick = { onOpenPartDetails(part.id) },
                    onQuickAdd = { onQuickAddToCart(part) },
                )
            }
        }
    }
}

@Composable
private fun CascadeDropdown(
    label: String,
    value: String?,
    options: List<String>,
    enabled: Boolean = true,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (enabled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
            border = BorderStroke(
                width = 1.dp,
                color = if (value != null) OrangeAccent else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(enabled = enabled) { expanded = true },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = value ?: label,
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        value != null -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = if (value != null) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = label,
                    tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text("الكل ($label)") },
                onClick = {
                    expanded = false
                    onSelect(null)
                },
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        expanded = false
                        onSelect(option)
                    },
                )
            }
        }
    }
}
