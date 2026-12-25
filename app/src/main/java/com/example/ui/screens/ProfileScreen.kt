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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddBusiness
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.model.PartCondition
import com.example.data.model.SavedVehicle
import com.example.data.model.VehicleSelection
import com.example.ui.components.formatDzd
import com.example.ui.theme.CibBlue
import com.example.ui.theme.EdahabiaGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.VerifiedEmerald

@Composable
fun ProfileScreen(
    isDarkTheme: Boolean,
    isSellerMode: Boolean,
    savedVehicles: List<SavedVehicle>,
    ordersCount: Int,
    sellerSalesDzd: Int,
    sellerPendingOrders: Int,
    onToggleTheme: (Boolean) -> Unit,
    onToggleSellerMode: (Boolean) -> Unit,
    onSelectSavedVehicle: (VehicleSelection) -> Unit,
    onAddQuickListing: (String, String, Int, PartCondition) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddListing by remember { mutableStateOf(false) }
    var listingName by remember { mutableStateOf("") }
    var listingOem by remember { mutableStateOf("") }
    var listingPrice by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Profile Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDeep),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = OrangeAccent,
                        modifier = Modifier.size(58.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSellerMode) Icons.Outlined.Storefront else Icons.Outlined.Person,
                                contentDescription = "صورة الحساب",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSellerMode) "متجر كريم أوتو بارتس" else "كريم بن علي",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                        )
                        Text(
                            text = if (isSellerMode) "مورد موثق • الجزائر العاصمة (16)" else "مشتري • $ordersCount طلبات مكتملة",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VerifiedEmerald.copy(alpha = 0.2f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(Icons.Outlined.VerifiedUser, null, tint = Color(0xFF34D399), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("موثق", style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                        }
                    }
                }
            }
        }

        // Settings Toggles: Dark Mode & Seller Mode
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.DarkMode, null, tint = OrangeAccent)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الوضع الليلي الداكن", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "مريح للعين عند تصفح القطع ليلاً",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = onToggleTheme,
                            colors = SwitchDefaults.colors(checkedTrackColor = OrangeAccent),
                            modifier = Modifier.testTag("profile_dark_mode_switch"),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Storefront, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("وضع البائع والمورد", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "اعرض قطعك واستلم طلبات الزبائن",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = isSellerMode,
                            onCheckedChange = onToggleSellerMode,
                            colors = SwitchDefaults.colors(checkedTrackColor = OrangeAccent),
                            modifier = Modifier.testTag("profile_seller_mode_switch"),
                        )
                    }
                }
            }
        }

        // Seller Mode Dashboard
        item {
            AnimatedVisibility(visible = isSellerMode) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AddBusiness, null, tint = OrangeAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "لوحة تحكم البائع",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("مبيعات هذا الشهر", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        formatDzd(sellerSalesDzd),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OrangeAccent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("طلبات قيد الانتظار", style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "$sellerPendingOrders طلبات",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = VerifiedEmerald,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { showAddListing = !showAddListing },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeAccent,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("seller_toggle_add_listing"),
                        ) {
                            Icon(Icons.Rounded.Add, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (showAddListing) "إخفاء النموذج" else "نشر قطعة جديدة للبيع")
                        }

                        AnimatedVisibility(visible = showAddListing) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = listingName,
                                    onValueChange = { listingName = it },
                                    label = { Text("اسم القطعة") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = listingOem,
                                        onValueChange = { listingOem = it },
                                        label = { Text("رقم OEM") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = listingPrice,
                                        onValueChange = { listingPrice = it.filter { ch -> ch.isDigit() } },
                                        label = { Text("السعر (د.ج)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Button(
                                    onClick = {
                                        val price = listingPrice.toIntOrNull() ?: 0
                                        if (listingName.isNotBlank() && price > 0) {
                                            onAddQuickListing(listingName, listingOem, price, PartCondition.NEW_ORIGINAL)
                                            listingName = ""
                                            listingOem = ""
                                            listingPrice = ""
                                            showAddListing = false
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text("نشر الإعلان الآن")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Algerian Secure Payment Info Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, null, tint = VerifiedEmerald)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "وسائل الدفع المعتمدة في الجزائر",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PaymentMethodPill("الذهبية Edahabia", EdahabiaGold, Modifier.weight(1f))
                        PaymentMethodPill("CIB / SATIM", CibBlue, Modifier.weight(1f))
                    }
                    Text(
                        text = "لا يتم تخزين أرقام البطاقات أو رمز CVV2 على جهازك. جميع المعاملات تمر عبر بوابة دفع مشفرة (وضع التجربة Sandbox مفعل).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Saved Garage Vehicles
        item {
            Text(
                text = "سياراتي المحفوظة (المرآب)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        items(savedVehicles.size) { idx ->
            val vehicle = savedVehicles[idx]
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSavedVehicle(vehicle.selection) },
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.DirectionsCar, null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vehicle.selection.fullSummaryAr(),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "VIN: ${vehicle.vin}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "اختيار",
                        style = MaterialTheme.typography.labelMedium,
                        color = OrangeAccent,
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodPill(title: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Outlined.CreditCard, null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
