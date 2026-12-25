package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MissingPartRequest
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.ShopQuote
import com.example.ui.components.ConditionBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatDzd
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CibBlue
import com.example.ui.theme.EdahabiaGold
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft

@Composable
fun OrdersScreen(
    selectedSubTab: Int,
    orders: List<Order>,
    missingRequests: List<MissingPartRequest>,
    onSelectSubTab: (Int) -> Unit,
    onAdvanceOrderStatus: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onShowReceipt: (Order) -> Unit,
    onAcceptQuote: (MissingPartRequest, ShopQuote) -> Unit,
    onOpenMissingRequest: () -> Unit,
    onBrowseParts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)) {
            Text(
                text = "طلباتي وتتبع الشحن",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "سجل المشتريات الإلكترونية وعروض أسعار القطع المطلوبة",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = OrangeAccent,
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { onSelectSubTab(0) },
                text = { Text("المشتريات (${orders.size})", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("orders_purchases_tab"),
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { onSelectSubTab(1) },
                text = { Text("طلبات القطع (${missingRequests.size})", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("orders_requests_tab"),
            )
        }

        if (selectedSubTab == 0) {
            if (orders.isEmpty()) {
                EmptyStateView(
                    title = "لا توجد مشتريات بعد",
                    subtitle = "تصفح قطع الغيار واطلب بأمان عبر بطاقة الذهبية أو CIB أو عند الاستلام.",
                    actionLabel = "تصفح الكتالوج",
                    onAction = onBrowseParts,
                    icon = Icons.Outlined.ShoppingBag,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(orders, key = { it.id }) { order ->
                        OrderTrackingCard(
                            order = order,
                            onAdvanceStatus = { onAdvanceOrderStatus(order.id) },
                            onCancel = { onCancelOrder(order.id) },
                            onShowReceipt = { onShowReceipt(order) },
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Button(
                        onClick = onOpenMissingRequest,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrangeAccent,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("orders_new_missing_request"),
                    ) {
                        Icon(Icons.Outlined.Campaign, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("إرسال طلب جديد لقطعة غير متوفرة", style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (missingRequests.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "لا توجد طلبات مفتوحة",
                            subtitle = "ارفع صورة القطعة التالفة ليصلك أفضل عرض من محلات ولايتك.",
                            icon = Icons.Outlined.Campaign,
                        )
                    }
                } else {
                    items(missingRequests, key = { it.id }) { request ->
                        MissingRequestCard(
                            request = request,
                            onAcceptQuote = { quote -> onAcceptQuote(request, quote) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingCard(
    order: Order,
    onAdvanceStatus: () -> Unit,
    onCancel: () -> Unit,
    onShowReceipt: () -> Unit,
) {
    val paymentColor = when (order.paymentMethod) {
        PaymentMethod.EDAHABIA -> EdahabiaGold
        PaymentMethod.CIB -> CibBlue
        PaymentMethod.COD -> VerifiedEmerald
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.testTag("order_card_${order.id}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "#${order.id}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = order.createdAtLabelAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when (order.status) {
                        OrderStatus.DELIVERED -> VerifiedEmeraldSoft
                        OrderStatus.CANCELLED -> ErrorCrimson.copy(alpha = 0.14f)
                        else -> OrangeAccent.copy(alpha = 0.14f)
                    },
                ) {
                    Text(
                        text = order.status.labelAr,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (order.status) {
                            OrderStatus.DELIVERED -> VerifiedEmerald
                            OrderStatus.CANCELLED -> ErrorCrimson
                            else -> OrangeAccent
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            // Items preview
            order.items.forEach { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(item.imageRes),
                        contentDescription = item.partNameAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.partNameAr,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${item.quantity} × ${formatDzd(item.unitPriceDzd)} • ${item.oemNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Tracking Timeline
            if (order.status != OrderStatus.CANCELLED) {
                OrderStatusStepper(currentStatus = order.status)
            }

            // Carrier & Payment Info
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.CreditCard,
                                contentDescription = null,
                                tint = paymentColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = order.paymentStatusAr + (if (order.maskedCardLast4 != null) " •••• ${order.maskedCardLast4}" else ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = formatDzd(order.totalDzd),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OrangeAccent,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocalShipping,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "${order.shippingCarrier.nameAr} • ${order.wilayaAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = order.trackingCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onShowReceipt,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("order_receipt_${order.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("الإيصال", style = MaterialTheme.typography.labelMedium)
                }

                if (order.status != OrderStatus.DELIVERED && order.status != OrderStatus.CANCELLED) {
                    Button(
                        onClick = onAdvanceStatus,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("order_advance_${order.id}"),
                    ) {
                        Text("تحديث التتبع", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (order.status == OrderStatus.CONFIRMED || order.status == OrderStatus.PREPARING) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.5f)),
                        modifier = Modifier.height(44.dp),
                    ) {
                        Text("إلغاء", color = ErrorCrimson, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderStatusStepper(currentStatus: OrderStatus) {
    val steps = listOf(
        OrderStatus.CONFIRMED,
        OrderStatus.PREPARING,
        OrderStatus.SHIPPED,
        OrderStatus.DELIVERED,
    )
    val activeIdx = currentStatus.stepIndex

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        steps.forEachIndexed { idx, status ->
            val reached = idx <= activeIdx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (idx == 0) Color.Transparent
                                else if (reached) VerifiedEmerald
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (reached) VerifiedEmerald else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(18.dp),
                    ) {
                        if (reached) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.padding(1.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(
                                if (idx == steps.lastIndex) Color.Transparent
                                else if (idx < activeIdx) VerifiedEmerald
                                else MaterialTheme.colorScheme.outlineVariant
                            )
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = status.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (idx == activeIdx) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MissingRequestCard(
    request: MissingPartRequest,
    onAcceptQuote: (ShopQuote) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!request.photoUri.isNullOrBlank()) {
                    AsyncImage(
                        model = request.photoUri,
                        contentDescription = request.partNameAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.partNameAr,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = request.vehicleSummaryAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${request.wilayaAr} • ${request.createdAtLabelAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OrangeAccent,
                    )
                }
                ConditionBadge(condition = request.conditionPreference)
            }

            if (request.notesAr.isNotBlank()) {
                Text(
                    text = request.notesAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = if (request.quotes.isEmpty()) "جاري انتظار عروض المحلات القريبة..."
                else "عروض الأسعار المستلمة (${request.quotes.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            request.quotes.forEach { quote ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = quote.supplier.nameAr,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (quote.supplier.verified) {
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedBadge()
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, tint = AmberGold, modifier = Modifier.size(13.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = "${quote.supplier.rating} • ${quote.supplier.cityAr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Text(
                                text = formatDzd(quote.priceDzd),
                                style = MaterialTheme.typography.titleMedium,
                                color = OrangeAccent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "${quote.noteAr} (${quote.warrantyAr})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { onAcceptQuote(quote) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeAccent,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("accept_quote_${quote.id}"),
                        ) {
                            Text("قبول العرض والدفع الآمن")
                        }
                    }
                }
            }
        }
    }
}
