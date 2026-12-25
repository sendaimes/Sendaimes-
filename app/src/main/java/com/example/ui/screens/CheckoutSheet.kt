package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.Order
import com.example.data.model.PaymentMethod
import com.example.data.model.ShippingCarrier
import com.example.data.model.WilayaInfo
import com.example.ui.components.formatDzd
import com.example.ui.state.CheckoutStep
import com.example.ui.state.CheckoutUiState
import com.example.ui.theme.AmberDark
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CibBlue
import com.example.ui.theme.EdahabiaGold
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft

@Composable
fun CheckoutOverlay(
    state: CheckoutUiState,
    wilayas: List<WilayaInfo>,
    shippingFeeDzd: Int,
    isSandboxMode: Boolean,
    onDismiss: () -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onUpdateForm: (
        fullName: String?,
        phone: String?,
        wilaya: String?,
        address: String?,
        carrier: ShippingCarrier?,
        paymentMethod: PaymentMethod?,
        cardNumber: String?,
        cardExpiry: String?,
        cardCvv: String?,
        cardHolder: String?,
        otpInput: String?,
    ) -> Unit,
    onFillDemoCard: () -> Unit,
    onSubmit: () -> Unit,
    onVerifyOtp: () -> Unit,
) {
    BackHandler(onBack = onDismiss)
    val totalDzd = state.subtotalDzd + shippingFeeDzd

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("checkout_close_button"),
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "إغلاق")
                    }
                    Column {
                        Text(
                            text = when (state.step) {
                                CheckoutStep.DETAILS -> "إتمام الطلب والدفع الآمن"
                                CheckoutStep.OTP_VERIFICATION -> "التحقق الأمني 3D Secure"
                                CheckoutStep.SUCCESS -> "تم الدفع وتأكيد الطلب"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (isSandboxMode) {
                            Text(
                                text = "بوابة دفع تجريبية آمنة • SATIM / Chargily Sandbox",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberDark,
                            )
                        }
                    }
                }
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = "اتصال آمن",
                    tint = VerifiedEmerald,
                    modifier = Modifier.padding(end = 10.dp),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            AnimatedContent(
                targetState = state.step,
                label = "checkout_step",
                modifier = Modifier.weight(1f),
            ) { step ->
                when (step) {
                    CheckoutStep.DETAILS -> CheckoutDetailsStep(
                        state = state,
                        wilayas = wilayas,
                        shippingFeeDzd = shippingFeeDzd,
                        totalDzd = totalDzd,
                        isSandboxMode = isSandboxMode,
                        onUpdateCartQty = onUpdateCartQty,
                        onUpdateForm = onUpdateForm,
                        onFillDemoCard = onFillDemoCard,
                        onSubmit = onSubmit,
                    )

                    CheckoutStep.OTP_VERIFICATION -> OtpVerificationStep(
                        state = state,
                        totalDzd = totalDzd,
                        onOtpChange = { onUpdateForm(null, null, null, null, null, null, null, null, null, null, it) },
                        onUseDemoOtp = { onUpdateForm(null, null, null, null, null, null, null, null, null, null, state.otpDemoHint) },
                        onVerify = onVerifyOtp,
                    )

                    CheckoutStep.SUCCESS -> PaymentSuccessStep(
                        order = state.completedOrder,
                        onGoToOrders = onDismiss,
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckoutDetailsStep(
    state: CheckoutUiState,
    wilayas: List<WilayaInfo>,
    shippingFeeDzd: Int,
    totalDzd: Int,
    isSandboxMode: Boolean,
    onUpdateCartQty: (String, Int) -> Unit,
    onUpdateForm: (
        fullName: String?,
        phone: String?,
        wilaya: String?,
        address: String?,
        carrier: ShippingCarrier?,
        paymentMethod: PaymentMethod?,
        cardNumber: String?,
        cardExpiry: String?,
        cardCvv: String?,
        cardHolder: String?,
        otpInput: String?,
    ) -> Unit,
    onFillDemoCard: () -> Unit,
    onSubmit: () -> Unit,
) {
    var wilayaMenuOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (isSandboxMode) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AmberSoft,
                        border = BorderStroke(1.dp, EdahabiaGold.copy(alpha = 0.5f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Security, null, tint = AmberDark, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "وضع التجربة الآمن (Sandbox): لا يتم خصم أي أموال حقيقية ولا تُحفظ بيانات البطاقة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberDark,
                            )
                        }
                    }
                }
            }

            // Order Items Summary
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("القطع المختارة (${state.items.sumOf { it.quantity }})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        state.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.part.nameAr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${item.part.oemNumber} • ${formatDzd(item.part.priceDzd)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onUpdateCartQty(item.part.id, -1) }) {
                                        Icon(Icons.Outlined.Remove, contentDescription = "إنقاص")
                                    }
                                    Text(item.quantity.toString(), fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onUpdateCartQty(item.part.id, 1) }) {
                                        Icon(Icons.Outlined.Add, contentDescription = "زيادة")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Delivery Details
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocalShipping, null, tint = OrangeAccent)
                            Spacer(Modifier.width(6.dp))
                            Text("معلومات المستلم والتوصيل", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }

                        OutlinedTextField(
                            value = state.fullName,
                            onValueChange = { onUpdateForm(it, null, null, null, null, null, null, null, null, null, null) },
                            label = { Text("الاسم الكامل") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_name"),
                        )

                        OutlinedTextField(
                            value = state.phone,
                            onValueChange = { onUpdateForm(null, it, null, null, null, null, null, null, null, null, null) },
                            label = { Text("رقم الهاتف") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_phone"),
                        )

                        Box {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clickable { wilayaMenuOpen = true }
                                    .testTag("checkout_wilaya_picker"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text("الولاية: ${state.selectedWilaya}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Icon(Icons.Rounded.ArrowDropDown, null)
                                }
                            }
                            DropdownMenu(expanded = wilayaMenuOpen, onDismissRequest = { wilayaMenuOpen = false }) {
                                wilayas.forEach { w ->
                                    DropdownMenuItem(
                                        text = { Text("${w.code} - ${w.nameAr} (${w.estimatedDaysAr})") },
                                        onClick = {
                                            wilayaMenuOpen = false
                                            onUpdateForm(null, null, w.nameAr, null, null, null, null, null, null, null, null)
                                        },
                                    )
                                }
                            }
                        }

                        if (!state.carrier.isPickup) {
                            OutlinedTextField(
                                value = state.address,
                                onValueChange = { onUpdateForm(null, null, null, it, null, null, null, null, null, null, null) },
                                label = { Text("عنوان التوصيل أو اسم المكتب") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        Text("شركة التوصيل", style = MaterialTheme.typography.labelLarge)
                        ShippingCarrier.entries.forEach { carrier ->
                            val selected = state.carrier == carrier
                            val fee = wilayas.firstOrNull { it.nameAr == state.selectedWilaya }?.let {
                                when {
                                    carrier.isPickup -> 0
                                    carrier.isStopDesk -> it.stopDeskFeeDzd
                                    else -> it.homeDeliveryFeeDzd
                                }
                            } ?: 0
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) OrangeAccent.copy(alpha = 0.08f) else Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) OrangeAccent else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdateForm(null, null, null, null, carrier, null, null, null, null, null, null) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onUpdateForm(null, null, null, null, carrier, null, null, null, null, null, null) },
                                        colors = RadioButtonDefaults.colors(selectedColor = OrangeAccent),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(carrier.nameAr, style = MaterialTheme.typography.labelLarge)
                                        Text(carrier.descriptionAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = if (fee == 0) "مجاني" else formatDzd(fee),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (fee == 0) VerifiedEmerald else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Payment Gateway Selector (Edahabia / CIB / COD)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CreditCard, null, tint = OrangeAccent)
                            Spacer(Modifier.width(6.dp))
                            Text("طريقة الدفع الآمن", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }

                        PaymentMethod.entries.forEach { method ->
                            val selected = state.paymentMethod == method
                            val accent = when (method) {
                                PaymentMethod.EDAHABIA -> EdahabiaGold
                                PaymentMethod.CIB -> CibBlue
                                PaymentMethod.COD -> VerifiedEmerald
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) accent.copy(alpha = 0.08f) else Color.Transparent,
                                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdateForm(null, null, null, null, null, method, null, null, null, null, null) }
                                    .testTag("payment_method_${method.id}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onUpdateForm(null, null, null, null, null, method, null, null, null, null, null) },
                                        colors = RadioButtonDefaults.colors(selectedColor = accent),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(method.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(method.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accent.copy(alpha = 0.16f),
                                    ) {
                                        Text(
                                            method.badgeAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Card Fields for Edahabia / CIB
                        if (state.paymentMethod.requiresCard) {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("بيانات البطاقة المشفرة", style = MaterialTheme.typography.labelLarge)
                                TextButton(
                                    onClick = onFillDemoCard,
                                    modifier = Modifier.testTag("fill_demo_card_button"),
                                ) {
                                    Text("تعبئة بطاقة تجريبية", color = OrangeAccent, style = MaterialTheme.typography.labelSmall)
                                }
                            }

                            OutlinedTextField(
                                value = state.cardNumber,
                                onValueChange = { v ->
                                    onUpdateForm(null, null, null, null, null, null, v.filter { it.isDigit() }.take(16), null, null, null, null)
                                },
                                label = { Text("رقم البطاقة (16 رقماً)") },
                                placeholder = {
                                    Text(
                                        if (state.paymentMethod == PaymentMethod.EDAHABIA) "6280 •••• •••• ••••" else "6086 •••• •••• ••••",
                                        fontFamily = JetBrainsMonoFamily,
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_card_number"),
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = state.cardExpiry,
                                    onValueChange = { v ->
                                        onUpdateForm(null, null, null, null, null, null, null, v.filter { it.isDigit() }.take(4), null, null, null)
                                    },
                                    label = { Text("MMYY") },
                                    placeholder = { Text("0929") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = state.cardCvv,
                                    onValueChange = { v ->
                                        onUpdateForm(null, null, null, null, null, null, null, null, v.filter { it.isDigit() }.take(3), null, null)
                                    },
                                    label = { Text("CVV2") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            OutlinedTextField(
                                value = state.cardHolder,
                                onValueChange = { onUpdateForm(null, null, null, null, null, null, null, null, null, it, null) },
                                label = { Text("الاسم على البطاقة") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Price Breakdown
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SummaryLine("مجموع القطع", formatDzd(state.subtotalDzd))
                        SummaryLine("تكلفة الشحن (${state.selectedWilaya})", if (shippingFeeDzd == 0) "مجاني" else formatDzd(shippingFeeDzd))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("الإجمالي للدفع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(formatDzd(totalDzd), style = MaterialTheme.typography.titleLarge, color = OrangeAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (state.errorMessage != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ErrorCrimson.copy(alpha = 0.1f),
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = ErrorCrimson,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }

        // Pay CTA
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
            ) {
                Button(
                    onClick = onSubmit,
                    enabled = !state.isProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeAccent,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("checkout_submit_button"),
                ) {
                    if (state.isProcessing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Icon(
                            imageVector = if (state.paymentMethod == PaymentMethod.COD) Icons.Outlined.Payments else Icons.Outlined.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.paymentMethod == PaymentMethod.COD)
                                "تأكيد الطلب • ${formatDzd(totalDzd)}"
                            else "متابعة الدفع الآمن • ${formatDzd(totalDzd)}",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OtpVerificationStep(
    state: CheckoutUiState,
    totalDzd: Int,
    onOtpChange: (String) -> Unit,
    onUseDemoOtp: () -> Unit,
    onVerify: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = NavyDeep,
            modifier = Modifier.size(72.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Security, null, tint = EdahabiaGold, modifier = Modifier.size(34.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "التحقق عبر رسالة SMS (3D Secure)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "تم إرسال رمز تأكيد مكون من 6 أرقام إلى الرقم\n${state.otpMaskedPhone}\nلتأكيد مبلغ ${formatDzd(totalDzd)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = AmberSoft,
            modifier = Modifier.clickable(onClick = onUseDemoOtp),
        ) {
            Text(
                text = "رمز التجربة (اضغط للتعبئة): ${state.otpDemoHint}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                color = AmberDark,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = state.otpInput,
            onValueChange = { onOtpChange(it.filter { ch -> ch.isDigit() }.take(6)) },
            label = { Text("أدخل رمز التحقق OTP") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("checkout_otp_input"),
        )
        if (state.errorMessage != null) {
            Spacer(Modifier.height(10.dp))
            Text(state.errorMessage, color = ErrorCrimson, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onVerify,
            enabled = !state.isProcessing,
            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("checkout_verify_otp_button"),
        ) {
            if (state.isProcessing) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            } else {
                Text("تأكيد الدفع وإتمام الطلب", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PaymentSuccessStep(
    order: Order?,
    onGoToOrders: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = VerifiedEmeraldSoft,
            modifier = Modifier.size(84.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.CheckCircle, null, tint = VerifiedEmerald, modifier = Modifier.size(46.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "تم تأكيد طلبك بنجاح!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(6.dp))
        if (order != null) {
            Text(
                text = "يمكنك متابعة حالة الشحنة وإيصال الدفع في تبويب طلباتي",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryLine("رقم الطلب", "#${order.id}")
                    SummaryLine("المرجع المالي", order.transactionRef)
                    SummaryLine("طريقة الدفع", order.paymentStatusAr)
                    SummaryLine("رمز التتبع", order.trackingCode)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryLine("المبلغ الإجمالي", formatDzd(order.totalDzd), highlight = true)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onGoToOrders,
            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = Color.White),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("checkout_go_to_orders"),
        ) {
            Text("تتبع طلبي الآن", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun OrderReceiptDialog(
    order: Order,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("إيصال الطلب #${order.id}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryLine("الحالة", order.status.labelAr)
                SummaryLine("المرجع", order.transactionRef)
                SummaryLine("الدفع", order.paymentStatusAr + (if (order.maskedCardLast4 != null) " •••• ${order.maskedCardLast4}" else ""))
                SummaryLine("الشحن", order.shippingCarrier.nameAr)
                SummaryLine("رقم التتبع", order.trackingCode)
                SummaryLine("العنوان", "${order.wilayaAr} - ${order.addressAr}")
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SummaryLine("المجموع الفرعي", formatDzd(order.subtotalDzd))
                SummaryLine("رسوم التوصيل", if (order.shippingFeeDzd == 0) "مجاني" else formatDzd(order.shippingFeeDzd))
                SummaryLine("الإجمالي", formatDzd(order.totalDzd), highlight = true)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", color = OrangeAccent, fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
private fun SummaryLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
            color = if (highlight) OrangeAccent else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
        )
    }
}
