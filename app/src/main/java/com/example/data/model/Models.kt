package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.vector.ImageVector

enum class PartCondition(val labelAr: String, val shortLabelAr: String) {
    ALL("الكل", "الكل"),
    NEW_ORIGINAL("أصلي جديد", "أصلي"),
    AFTERMARKET("تجاري ممتاز", "تجاري"),
    USED_SCRAP("مستعمل / كاس", "مستعمل / كاس"),
}

enum class PartCategory(val id: String, val labelAr: String) {
    ENGINE("engine", "المحرك"),
    BRAKES("brakes", "الفرامل"),
    SUSPENSION("suspension", "التعليق"),
    ELECTRICAL("electrical", "الكهرباء"),
    BODY("body", "الهيكل"),
    TIRES("tires", "الإطارات"),
}

data class VehicleSelection(
    val brand: String,
    val model: String,
    val year: String,
    val engine: String,
) {
    fun summaryAr(): String = "$brand $model • $year"
    fun fullSummaryAr(): String = "$brand $model ($year) - $engine"
}

data class WilayaInfo(
    val code: String,
    val nameAr: String,
    val homeDeliveryFeeDzd: Int,
    val stopDeskFeeDzd: Int,
    val estimatedDaysAr: String,
)

data class Supplier(
    val id: String,
    val nameAr: String,
    val wilayaCode: String,
    val cityAr: String,
    val districtAr: String,
    val rating: Float,
    val reviewsCount: Int,
    val verified: Boolean,
    val phone: String,
    val whatsapp: String,
    val specialtiesAr: String,
    val responseMinutes: Int,
)

data class SparePart(
    val id: String,
    val nameAr: String,
    val category: PartCategory,
    val brand: String,
    val compatibleModels: List<String>,
    val compatibleYears: List<String>,
    val compatibleEngines: List<String>,
    val compatibleVins: List<String>,
    val oemNumber: String,
    val manufacturerAr: String,
    val condition: PartCondition,
    val priceDzd: Int,
    val oldPriceDzd: Int? = null,
    val stockCount: Int,
    val warrantyAr: String,
    val descriptionAr: String,
    val supplier: Supplier,
    @DrawableRes val imageRes: Int,
    val featured: Boolean = false,
)

data class CartItem(
    val part: SparePart,
    val quantity: Int = 1,
) {
    val subtotalDzd: Int get() = part.priceDzd * quantity
}

enum class PaymentMethod(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val badgeAr: String,
    val requiresCard: Boolean,
) {
    EDAHABIA(
        id = "edahabia",
        titleAr = "بطاقة الذهبية (Edahabia)",
        subtitleAr = "بريد الجزائر • عبر بوابة SATIM الآمنة",
        badgeAr = "فوري وآمن",
        requiresCard = true,
    ),
    CIB(
        id = "cib",
        titleAr = "البطاقة البنكية (CIB)",
        subtitleAr = "جميع البنوك الجزائرية • SATIM / Chargily",
        badgeAr = "3D Secure",
        requiresCard = true,
    ),
    COD(
        id = "cod",
        titleAr = "الدفع عند الاستلام",
        subtitleAr = "ادفع نقداً عند استلام القطعة من الموزع",
        badgeAr = "نقدي",
        requiresCard = false,
    ),
}

enum class ShippingCarrier(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val isPickup: Boolean = false,
    val isStopDesk: Boolean = false,
) {
    YALIDINE_HOME("yalidine_home", "ياليدين إكسبرس (للمنزل)", "توصيل سريع إلى باب المنزل أو الورشة"),
    ZR_STOP_DESK("zr_stopdesk", "ZR Express (مكتب التوزيع)", "استلام من أقرب مكتب بسعر مخفض", isStopDesk = true),
    STORE_PICKUP("pickup", "استلام مباشر من المتجر", "مجاني — احجز واستلم بنفسك", isPickup = true),
}

enum class OrderStatus(val stepIndex: Int, val labelAr: String, val descAr: String) {
    CONFIRMED(0, "تم التأكيد", "تم استلام طلبك وتأكيد التوفر من المورد"),
    PREPARING(1, "قيد التحضير", "جاري تغليف القطعة وإصدار بوليصة الشحن"),
    SHIPPED(2, "في الطريق", "الشحنة لدى شركة التوصيل نحو ولايتك"),
    DELIVERED(3, "تم التسليم", "تم تسليم الطلب بنجاح — بالسلامة!"),
    CANCELLED(-1, "ملغى", "تم إلغاء الطلب وإرجاع المبلغ إن وجد"),
}

data class OrderItemSnapshot(
    val partId: String,
    val partNameAr: String,
    val oemNumber: String,
    val supplierNameAr: String,
    val condition: PartCondition,
    val unitPriceDzd: Int,
    val quantity: Int,
    @DrawableRes val imageRes: Int,
)

data class Order(
    val id: String,
    val createdAtLabelAr: String,
    val items: List<OrderItemSnapshot>,
    val subtotalDzd: Int,
    val shippingFeeDzd: Int,
    val totalDzd: Int,
    val paymentMethod: PaymentMethod,
    val paymentStatusAr: String,
    val transactionRef: String,
    val maskedCardLast4: String? = null,
    val shippingCarrier: ShippingCarrier,
    val wilayaAr: String,
    val addressAr: String,
    val phone: String,
    val trackingCode: String,
    val status: OrderStatus,
    val isPaid: Boolean,
)

data class ShopQuote(
    val id: String,
    val supplier: Supplier,
    val priceDzd: Int,
    val condition: PartCondition,
    val warrantyAr: String,
    val noteAr: String,
    val availableNow: Boolean = true,
)

data class MissingPartRequest(
    val id: String,
    val partNameAr: String,
    val oemNumber: String,
    val vehicleSummaryAr: String,
    val conditionPreference: PartCondition,
    val wilayaAr: String,
    val notesAr: String,
    val photoUri: String? = null,
    val createdAtLabelAr: String,
    val quotes: List<ShopQuote> = emptyList(),
)

data class CatalogFilters(
    val query: String = "",
    val brand: String? = null,
    val model: String? = null,
    val year: String? = null,
    val engine: String? = null,
    val category: PartCategory? = null,
    val condition: PartCondition = PartCondition.ALL,
) {
    val activeFilterCount: Int
        get() = listOfNotNull(brand, model, year, engine, category).size +
            (if (condition != PartCondition.ALL) 1 else 0)
}

enum class AppTab(val route: String, val labelAr: String) {
    HOME("home", "الرئيسية"),
    SEARCH("search", "البحث"),
    ORDERS("orders", "طلباتي"),
    PROFILE("profile", "حسابي"),
}

data class SavedVehicle(
    val id: String,
    val selection: VehicleSelection,
    val vin: String,
    val isDefault: Boolean = false,
)
