package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.PartCondition
import com.example.data.model.VehicleSelection
import com.example.data.model.WilayaInfo
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.OrangeAccent

@Composable
fun MissingPartRequestOverlay(
    defaultVehicle: VehicleSelection?,
    wilayas: List<WilayaInfo>,
    onDismiss: () -> Unit,
    onSubmit: (
        partNameAr: String,
        oemNumber: String,
        vehicleSummaryAr: String,
        condition: PartCondition,
        wilayaAr: String,
        notesAr: String,
        photoUri: String?,
    ) -> Unit,
) {
    BackHandler(onBack = onDismiss)

    var partName by remember { mutableStateOf("") }
    var oemNumber by remember { mutableStateOf("") }
    var vehicleText by remember { mutableStateOf(defaultVehicle?.fullSummaryAr() ?: "Renault Symbol (2019) - 1.5L dCi ديزل") }
    var selectedCondition by remember { mutableStateOf(PartCondition.NEW_ORIGINAL) }
    var selectedWilaya by remember { mutableStateOf(wilayas.firstOrNull()?.nameAr ?: "الجزائر العاصمة") }
    var notes by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var wilayaMenuOpen by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker (Google Play policy compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "إغلاق")
                }
                Column {
                    Text(
                        text = "اطلب قطعة غير متوفرة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "سيتم إرسال طلبك إلى محلات ولايتك لتصلك أفضل العروض",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Zero-permission Photo Picker Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("missing_part_photo_picker"),
                    ) {
                        if (pickedPhotoUri != null) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = pickedPhotoUri,
                                    contentDescription = "صورة القطعة التالفة",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(18.dp)),
                                )
                                Surface(
                                    color = Color.Black.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(10.dp),
                                ) {
                                    Text(
                                        text = "اضغط لتغيير الصورة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = "إرفاق صورة",
                                    tint = OrangeAccent,
                                    modifier = Modifier.size(42.dp),
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "أضف صورة القطعة التالفة (اختياري)",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "صورة واضحة تساعد المحلات على معرفة الرقم الدقيق",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = partName,
                        onValueChange = {
                            partName = it
                            errorMsg = null
                        },
                        label = { Text("اسم القطعة المطلوبة *") },
                        placeholder = { Text("مثال: مضخة ماء، فانوس خلفي يمين...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("missing_part_name"),
                    )
                }

                item {
                    OutlinedTextField(
                        value = vehicleText,
                        onValueChange = { vehicleText = it },
                        label = { Text("بيانات المركبة (الماركة، الموديل، السنة، المحرك) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item {
                    OutlinedTextField(
                        value = oemNumber,
                        onValueChange = { oemNumber = it },
                        label = { Text("رقم القطعة OEM أو رقم الهيكل VIN (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("الحالة المطلوبة", style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val opts = listOf(
                                PartCondition.NEW_ORIGINAL,
                                PartCondition.AFTERMARKET,
                                PartCondition.USED_SCRAP,
                                PartCondition.ALL,
                            )
                            items(opts) { cond ->
                                FilterChip(
                                    selected = selectedCondition == cond,
                                    onClick = { selectedCondition = cond },
                                    label = { Text(if (cond == PartCondition.ALL) "أي حالة" else cond.labelAr) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = OrangeAccent,
                                        selectedLabelColor = Color.White,
                                    ),
                                )
                            }
                        }
                    }
                }

                item {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clickable { wilayaMenuOpen = true },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("الولاية المستهدفة: $selectedWilaya", style = MaterialTheme.typography.bodyMedium)
                                Icon(Icons.Rounded.ArrowDropDown, null)
                            }
                        }
                        DropdownMenu(expanded = wilayaMenuOpen, onDismissRequest = { wilayaMenuOpen = false }) {
                            wilayas.forEach { w ->
                                DropdownMenuItem(
                                    text = { Text("${w.code} - ${w.nameAr}") },
                                    onClick = {
                                        wilayaMenuOpen = false
                                        selectedWilaya = w.nameAr
                                    },
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("ملاحظات إضافية للموردين") },
                        placeholder = { Text("اللون، الجهة يمين/يسار، ملاحظة ميكانيكية...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (errorMsg != null) {
                    item {
                        Text(errorMsg!!, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                ) {
                    Button(
                        onClick = {
                            if (partName.trim().length < 2) {
                                errorMsg = "يرجى إدخال اسم القطعة المطلوبة"
                            } else {
                                onSubmit(
                                    partName,
                                    oemNumber,
                                    vehicleText,
                                    selectedCondition,
                                    selectedWilaya,
                                    notes,
                                    pickedPhotoUri?.toString(),
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("submit_missing_part_button"),
                    ) {
                        Icon(Icons.Outlined.Campaign, null)
                        Spacer(Modifier.width(8.dp))
                        Text("إرسال الطلب لمحلات الولاية", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
