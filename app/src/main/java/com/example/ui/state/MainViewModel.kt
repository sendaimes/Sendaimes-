package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.model.AppTab
import com.example.data.model.CartItem
import com.example.data.model.CatalogFilters
import com.example.data.model.MissingPartRequest
import com.example.data.model.Order
import com.example.data.model.OrderItemSnapshot
import com.example.data.model.OrderStatus
import com.example.data.model.PartCategory
import com.example.data.model.PartCondition
import com.example.data.model.PaymentMethod
import com.example.data.model.SavedVehicle
import com.example.data.model.ShippingCarrier
import com.example.data.model.ShopQuote
import com.example.data.model.SparePart
import com.example.data.model.VehicleSelection
import com.example.data.model.WilayaInfo
import com.example.data.payment.AlgerianPaymentGateway
import com.example.data.payment.ChargilySatimSandboxGateway
import com.example.data.payment.PaymentConfirmationResult
import com.example.data.payment.PaymentInitiationResult
import com.example.data.repository.SparePartsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

enum class CheckoutStep {
    DETAILS,
    OTP_VERIFICATION,
    SUCCESS,
}

data class CheckoutUiState(
    val isVisible: Boolean = false,
    val step: CheckoutStep = CheckoutStep.DETAILS,
    val items: List<CartItem> = emptyList(),
    val fullName: String = "كريم بن علي",
    val phone: String = "0550 84 21 90",
    val selectedWilaya: String = "الجزائر العاصمة",
    val address: String = "حي بن عكنون، شارع ديدوش مراد",
    val carrier: ShippingCarrier = ShippingCarrier.YALIDINE_HOME,
    val paymentMethod: PaymentMethod = PaymentMethod.EDAHABIA,
    val cardNumber: String = "",
    val cardExpiry: String = "",
    val cardCvv: String = "",
    val cardHolder: String = "KARIM BENALI",
    val otpSessionToken: String? = null,
    val otpMaskedPhone: String = "",
    val otpDemoHint: String = "",
    val otpInput: String = "",
    val isProcessing: Boolean = false,
    val errorMessage: String? = null,
    val completedOrder: Order? = null,
) {
    val subtotalDzd: Int get() = items.sumOf { it.subtotalDzd }
}

data class MainUiState(
    val currentTab: AppTab = AppTab.HOME,
    val isDarkTheme: Boolean = false,
    val isSellerMode: Boolean = false,
    val selectedVehicle: VehicleSelection? = VehicleSelection("Renault", "Symbol", "2019", "1.5L dCi ديزل"),
    val savedVehicles: List<SavedVehicle> = emptyList(),
    val filters: CatalogFilters = CatalogFilters(),
    val allParts: List<SparePart> = emptyList(),
    val filteredParts: List<SparePart> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val orders: List<Order> = emptyList(),
    val ordersSubTabIndex: Int = 0,
    val missingRequests: List<MissingPartRequest> = emptyList(),
    val selectedPartId: String? = null,
    val showVehicleSelector: Boolean = false,
    val showMissingRequestSheet: Boolean = false,
    val checkout: CheckoutUiState = CheckoutUiState(),
    val selectedOrderForReceipt: Order? = null,
    val sellerActiveSalesDzd: Int = 184500,
    val sellerPendingOrdersCount: Int = 6,
) {
    val selectedPart: SparePart? get() = allParts.firstOrNull { it.id == selectedPartId }
    val cartCount: Int get() = cart.sumOf { it.quantity }
    val totalQuotesCount: Int get() = missingRequests.sumOf { it.quotes.size }
}

class MainViewModel(
    val repository: SparePartsRepository = SparePartsRepository(),
    private val paymentGateway: AlgerianPaymentGateway = ChargilySatimSandboxGateway(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MainUiState(
            allParts = repository.initialParts,
            filteredParts = repository.initialParts,
            orders = repository.initialOrders,
            missingRequests = repository.initialRequests,
            savedVehicles = repository.initialSavedVehicles,
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    val isSandboxPayment: Boolean get() = paymentGateway.isSandboxMode
    val wilayas: List<WilayaInfo> get() = repository.wilayas

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, selectedPartId = null) }
    }

    fun toggleDarkTheme(enabled: Boolean) {
        _uiState.update { it.copy(isDarkTheme = enabled) }
    }

    fun toggleSellerMode(enabled: Boolean) {
        _uiState.update { it.copy(isSellerMode = enabled) }
        emitToast(if (enabled) "تم التبديل إلى وضع البائع والمورد" else "تم العودة إلى وضع المشتري")
    }

    fun selectOrdersSubTab(index: Int) {
        _uiState.update { it.copy(ordersSubTabIndex = index) }
    }

    fun openVehicleSelector(open: Boolean) {
        _uiState.update { it.copy(showVehicleSelector = open) }
    }

    fun applySelectedVehicle(selection: VehicleSelection?, alsoFilterSearch: Boolean = false) {
        _uiState.update { state ->
            val updatedFilters = if (alsoFilterSearch && selection != null) {
                state.filters.copy(
                    brand = selection.brand,
                    model = selection.model,
                    year = selection.year,
                    engine = selection.engine,
                )
            } else state.filters

            state.copy(
                selectedVehicle = selection,
                showVehicleSelector = false,
                filters = updatedFilters,
                filteredParts = applyFilters(state.allParts, updatedFilters),
                currentTab = if (alsoFilterSearch) AppTab.SEARCH else state.currentTab,
            )
        }
        if (selection != null) {
            emitToast("تم اختيار مركبتك: ${selection.summaryAr()}")
        }
    }

    fun openCategoryFromHome(category: PartCategory) {
        _uiState.update { state ->
            val next = state.filters.copy(category = category)
            state.copy(
                currentTab = AppTab.SEARCH,
                selectedPartId = null,
                filters = next,
                filteredParts = applyFilters(state.allParts, next),
            )
        }
    }

    fun openSearchForSupplier(supplierName: String) {
        _uiState.update { state ->
            val next = CatalogFilters(query = supplierName)
            state.copy(
                currentTab = AppTab.SEARCH,
                selectedPartId = null,
                filters = next,
                filteredParts = applyFilters(state.allParts, next),
            )
        }
    }

    fun updateQuery(query: String) {
        updateFilters { it.copy(query = query) }
    }

    fun updateBrandFilter(brand: String?) {
        updateFilters { it.copy(brand = brand, model = null, engine = null) }
    }

    fun updateModelFilter(model: String?) {
        updateFilters { it.copy(model = model, engine = null) }
    }

    fun updateYearFilter(year: String?) {
        updateFilters { it.copy(year = year) }
    }

    fun updateEngineFilter(engine: String?) {
        updateFilters { it.copy(engine = engine) }
    }

    fun updateCategoryFilter(category: PartCategory?) {
        updateFilters { it.copy(category = if (it.category == category) null else category) }
    }

    fun updateConditionFilter(condition: PartCondition) {
        updateFilters { it.copy(condition = condition) }
    }

    fun clearFilters() {
        updateFilters { CatalogFilters() }
    }

    private fun updateFilters(transform: (CatalogFilters) -> CatalogFilters) {
        _uiState.update { state ->
            val updated = transform(state.filters)
            state.copy(
                filters = updated,
                filteredParts = applyFilters(state.allParts, updated),
            )
        }
    }

    private fun applyFilters(parts: List<SparePart>, f: CatalogFilters): List<SparePart> {
        val q = f.query.trim().lowercase(Locale.ROOT)
        return parts.filter { part ->
            val matchesQuery = q.isEmpty() ||
                part.nameAr.lowercase(Locale.ROOT).contains(q) ||
                part.oemNumber.lowercase(Locale.ROOT).contains(q) ||
                part.brand.lowercase(Locale.ROOT).contains(q) ||
                part.manufacturerAr.lowercase(Locale.ROOT).contains(q) ||
                part.supplier.nameAr.lowercase(Locale.ROOT).contains(q) ||
                part.supplier.cityAr.lowercase(Locale.ROOT).contains(q) ||
                part.compatibleModels.any { it.lowercase(Locale.ROOT).contains(q) } ||
                part.compatibleVins.any { q.startsWith(it.lowercase(Locale.ROOT)) || it.lowercase(Locale.ROOT).contains(q) }

            val matchesBrand = f.brand == null || part.brand.equals(f.brand, ignoreCase = true)
            val matchesModel = f.model == null || part.compatibleModels.any { it.equals(f.model, ignoreCase = true) }
            val matchesYear = f.year == null || part.compatibleYears.contains(f.year)
            val matchesEngine = f.engine == null || part.compatibleEngines.any { it.contains(f.engine, ignoreCase = true) }
            val matchesCategory = f.category == null || part.category == f.category
            val matchesCondition = f.condition == PartCondition.ALL || part.condition == f.condition

            matchesQuery && matchesBrand && matchesModel && matchesYear &&
                matchesEngine && matchesCategory && matchesCondition
        }
    }

    fun openPartDetails(partId: String?) {
        _uiState.update { it.copy(selectedPartId = partId) }
    }

    fun addToCart(part: SparePart, quantity: Int = 1) {
        _uiState.update { state ->
            val existing = state.cart.firstOrNull { it.part.id == part.id }
            val newCart = if (existing != null) {
                state.cart.map {
                    if (it.part.id == part.id) it.copy(quantity = (it.quantity + quantity).coerceAtMost(part.stockCount))
                    else it
                }
            } else {
                state.cart + CartItem(part, quantity.coerceIn(1, part.stockCount))
            }
            state.copy(cart = newCart)
        }
        emitToast("تمت إضافة \"${part.nameAr}\" إلى السلة")
    }

    fun updateCartQuantity(partId: String, delta: Int) {
        _uiState.update { state ->
            val next = state.cart.mapNotNull { item ->
                if (item.part.id == partId) {
                    val q = item.quantity + delta
                    if (q <= 0) null else item.copy(quantity = q.coerceAtMost(item.part.stockCount))
                } else item
            }
            state.copy(cart = next, checkout = state.checkout.copy(items = next))
        }
    }

    fun openCartCheckout() {
        val currentCart = _uiState.value.cart
        if (currentCart.isEmpty()) {
            emitToast("السلة فارغة، أضف قطعة أولاً")
            return
        }
        _uiState.update {
            it.copy(
                checkout = it.checkout.copy(
                    isVisible = true,
                    step = CheckoutStep.DETAILS,
                    items = currentCart,
                    errorMessage = null,
                    completedOrder = null,
                    otpInput = "",
                )
            )
        }
    }

    fun startDirectCheckout(part: SparePart, quantity: Int = 1) {
        _uiState.update {
            it.copy(
                checkout = it.checkout.copy(
                    isVisible = true,
                    step = CheckoutStep.DETAILS,
                    items = listOf(CartItem(part, quantity)),
                    errorMessage = null,
                    completedOrder = null,
                    otpInput = "",
                )
            )
        }
    }

    fun acceptQuoteAndCheckout(request: MissingPartRequest, quote: ShopQuote) {
        val syntheticPart = SparePart(
            id = "quote_${quote.id}",
            nameAr = request.partNameAr,
            category = PartCategory.BODY,
            brand = request.vehicleSummaryAr.substringBefore(" "),
            compatibleModels = listOf(request.vehicleSummaryAr),
            compatibleYears = emptyList(),
            compatibleEngines = emptyList(),
            compatibleVins = emptyList(),
            oemNumber = request.oemNumber.ifBlank { "QUOTE-${request.id}" },
            manufacturerAr = quote.supplier.nameAr,
            condition = quote.condition,
            priceDzd = quote.priceDzd,
            stockCount = 1,
            warrantyAr = quote.warrantyAr,
            descriptionAr = quote.noteAr,
            supplier = quote.supplier,
            imageRes = R.drawable.img_hero_parts_1798008716095,
        )
        startDirectCheckout(syntheticPart, 1)
    }

    fun dismissCheckout() {
        val wasSuccess = _uiState.value.checkout.step == CheckoutStep.SUCCESS
        _uiState.update {
            it.copy(
                checkout = it.checkout.copy(
                    isVisible = false,
                    step = CheckoutStep.DETAILS,
                    errorMessage = null,
                    cardCvv = "",
                    cardNumber = "",
                    otpInput = "",
                ),
                selectedPartId = if (wasSuccess) null else it.selectedPartId,
                currentTab = if (wasSuccess) AppTab.ORDERS else it.currentTab,
                ordersSubTabIndex = if (wasSuccess) 0 else it.ordersSubTabIndex,
            )
        }
    }

    fun updateCheckoutForm(
        fullName: String? = null,
        phone: String? = null,
        wilaya: String? = null,
        address: String? = null,
        carrier: ShippingCarrier? = null,
        paymentMethod: PaymentMethod? = null,
        cardNumber: String? = null,
        cardExpiry: String? = null,
        cardCvv: String? = null,
        cardHolder: String? = null,
        otpInput: String? = null,
    ) {
        _uiState.update { state ->
            val c = state.checkout
            state.copy(
                checkout = c.copy(
                    fullName = fullName ?: c.fullName,
                    phone = phone ?: c.phone,
                    selectedWilaya = wilaya ?: c.selectedWilaya,
                    address = address ?: c.address,
                    carrier = carrier ?: c.carrier,
                    paymentMethod = paymentMethod ?: c.paymentMethod,
                    cardNumber = cardNumber ?: c.cardNumber,
                    cardExpiry = cardExpiry ?: c.cardExpiry,
                    cardCvv = cardCvv ?: c.cardCvv,
                    cardHolder = cardHolder ?: c.cardHolder,
                    otpInput = otpInput ?: c.otpInput,
                    errorMessage = null,
                )
            )
        }
    }

    fun fillDemoCard() {
        val method = _uiState.value.checkout.paymentMethod
        val demoNumber = if (method == PaymentMethod.EDAHABIA) "6280123456784219" else "6086987654328804"
        updateCheckoutForm(
            cardNumber = demoNumber,
            cardExpiry = "0929",
            cardCvv = "731",
            cardHolder = "KARIM BENALI",
        )
    }

    fun currentShippingFee(): Int {
        val c = _uiState.value.checkout
        return repository.shippingFeeFor(c.selectedWilaya, c.carrier)
    }

    fun submitCheckout() {
        val c = _uiState.value.checkout
        if (c.items.isEmpty()) {
            _uiState.update { it.copy(checkout = c.copy(errorMessage = "لا توجد قطع في الطلب")) }
            return
        }
        if (c.fullName.trim().length < 3) {
            _uiState.update { it.copy(checkout = c.copy(errorMessage = "يرجى إدخال الاسم الكامل للمستلم")) }
            return
        }
        if (c.phone.filter { it.isDigit() }.length < 9) {
            _uiState.update { it.copy(checkout = c.copy(errorMessage = "يرجى إدخال رقم هاتف جزائري صحيح")) }
            return
        }
        if (!c.carrier.isPickup && c.address.trim().length < 4) {
            _uiState.update { it.copy(checkout = c.copy(errorMessage = "يرجى إدخال عنوان التوصيل")) }
            return
        }

        val cardError = paymentGateway.validateCardInput(
            method = c.paymentMethod,
            cardNumber = c.cardNumber,
            expiryMmYy = c.cardExpiry,
            cvv = c.cardCvv,
            holderName = c.cardHolder,
        )
        if (cardError != null) {
            _uiState.update { it.copy(checkout = c.copy(errorMessage = cardError)) }
            return
        }

        val shippingFee = repository.shippingFeeFor(c.selectedWilaya, c.carrier)
        val total = c.subtotalDzd + shippingFee

        viewModelScope.launch {
            _uiState.update { it.copy(checkout = it.checkout.copy(isProcessing = true, errorMessage = null)) }
            when (
                val res = paymentGateway.initiatePayment(
                    method = c.paymentMethod,
                    amountDzd = total,
                    cardNumber = c.cardNumber,
                    orderHint = c.items.first().part.oemNumber,
                )
            ) {
                is PaymentInitiationResult.RequiresOtp -> {
                    _uiState.update {
                        it.copy(
                            checkout = it.checkout.copy(
                                isProcessing = false,
                                step = CheckoutStep.OTP_VERIFICATION,
                                otpSessionToken = res.sessionToken,
                                otpMaskedPhone = res.maskedPhoneAr,
                                otpDemoHint = res.demoOtpHint,
                                otpInput = "",
                            )
                        )
                    }
                }
                is PaymentInitiationResult.CompletedImmediately -> {
                    finalizeOrder(
                        transactionRef = res.transactionRef,
                        last4 = null,
                        paymentStatusAr = res.paymentStatusAr,
                        isPaid = false,
                    )
                }
                is PaymentInitiationResult.Failed -> {
                    _uiState.update {
                        it.copy(checkout = it.checkout.copy(isProcessing = false, errorMessage = res.messageAr))
                    }
                }
            }
        }
    }

    fun verifyOtpAndCompleteOrder() {
        val c = _uiState.value.checkout
        val token = c.otpSessionToken ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(checkout = it.checkout.copy(isProcessing = true, errorMessage = null)) }
            when (val res = paymentGateway.verifyOtp(token, c.otpInput)) {
                is PaymentConfirmationResult.Success -> {
                    finalizeOrder(
                        transactionRef = res.transactionRef,
                        last4 = res.last4,
                        paymentStatusAr = res.paymentStatusAr,
                        isPaid = true,
                    )
                }
                is PaymentConfirmationResult.Failed -> {
                    _uiState.update {
                        it.copy(checkout = it.checkout.copy(isProcessing = false, errorMessage = res.messageAr))
                    }
                }
            }
        }
    }

    private fun finalizeOrder(
        transactionRef: String,
        last4: String?,
        paymentStatusAr: String,
        isPaid: Boolean,
    ) {
        val state = _uiState.value
        val c = state.checkout
        val shippingFee = repository.shippingFeeFor(c.selectedWilaya, c.carrier)
        val total = c.subtotalDzd + shippingFee
        val wilayaCode = repository.wilayas.firstOrNull { it.nameAr == c.selectedWilaya }?.code ?: "16"
        val carrierPrefix = when (c.carrier) {
            ShippingCarrier.YALIDINE_HOME -> "YLD"
            ShippingCarrier.ZR_STOP_DESK -> "ZRE"
            ShippingCarrier.STORE_PICKUP -> "PKP"
        }
        val orderNum = Random.nextInt(5000, 9999)
        val trackNum = Random.nextInt(10000, 99999)

        val order = Order(
            id = "QG-2026-$orderNum",
            createdAtLabelAr = "الآن",
            items = c.items.map {
                OrderItemSnapshot(
                    partId = it.part.id,
                    partNameAr = it.part.nameAr,
                    oemNumber = it.part.oemNumber,
                    supplierNameAr = it.part.supplier.nameAr,
                    condition = it.part.condition,
                    unitPriceDzd = it.part.priceDzd,
                    quantity = it.quantity,
                    imageRes = it.part.imageRes,
                )
            },
            subtotalDzd = c.subtotalDzd,
            shippingFeeDzd = shippingFee,
            totalDzd = total,
            paymentMethod = c.paymentMethod,
            paymentStatusAr = paymentStatusAr,
            transactionRef = transactionRef,
            maskedCardLast4 = last4,
            shippingCarrier = c.carrier,
            wilayaAr = c.selectedWilaya,
            addressAr = if (c.carrier.isPickup) "استلام مباشر من مقر المورد" else c.address,
            phone = c.phone,
            trackingCode = "$carrierPrefix-$wilayaCode-$trackNum",
            status = OrderStatus.CONFIRMED,
            isPaid = isPaid,
        )

        val paidCartIds = c.items.map { it.part.id }.toSet()
        _uiState.update { current ->
            val remainingCart = current.cart.filterNot { it.part.id in paidCartIds }
            current.copy(
                cart = remainingCart,
                orders = listOf(order) + current.orders,
                checkout = current.checkout.copy(
                    isProcessing = false,
                    step = CheckoutStep.SUCCESS,
                    completedOrder = order,
                    cardNumber = "",
                    cardCvv = "",
                    otpInput = "",
                ),
            )
        }
        emitToast("تم تأكيد طلبك #${order.id} بنجاح!")
    }

    fun advanceOrderStatus(orderId: String) {
        _uiState.update { state ->
            val updated = state.orders.map { order ->
                if (order.id != orderId) order
                else {
                    val nextStatus = when (order.status) {
                        OrderStatus.CONFIRMED -> OrderStatus.PREPARING
                        OrderStatus.PREPARING -> OrderStatus.SHIPPED
                        OrderStatus.SHIPPED -> OrderStatus.DELIVERED
                        else -> order.status
                    }
                    order.copy(status = nextStatus)
                }
            }
            state.copy(orders = updated)
        }
    }

    fun cancelOrder(orderId: String) {
        _uiState.update { state ->
            val updated = state.orders.map { order ->
                if (order.id == orderId && order.status in listOf(OrderStatus.CONFIRMED, OrderStatus.PREPARING)) {
                    order.copy(status = OrderStatus.CANCELLED, paymentStatusAr = if (order.isPaid) "قيد الاسترجاع" else "ملغى")
                } else order
            }
            state.copy(orders = updated)
        }
        emitToast("تم إلغاء الطلب #$orderId")
    }

    fun showReceipt(order: Order?) {
        _uiState.update { it.copy(selectedOrderForReceipt = order) }
    }

    fun openMissingRequestSheet(open: Boolean) {
        _uiState.update { it.copy(showMissingRequestSheet = open) }
    }

    fun submitMissingPartRequest(
        partNameAr: String,
        oemNumber: String,
        vehicleSummaryAr: String,
        condition: PartCondition,
        wilayaAr: String,
        notesAr: String,
        photoUri: String?,
    ) {
        val reqId = "REQ-${Random.nextInt(1000, 9999)}"
        val newRequest = MissingPartRequest(
            id = reqId,
            partNameAr = partNameAr.trim(),
            oemNumber = oemNumber.trim(),
            vehicleSummaryAr = vehicleSummaryAr.trim(),
            conditionPreference = condition,
            wilayaAr = wilayaAr,
            notesAr = notesAr.trim(),
            photoUri = photoUri,
            createdAtLabelAr = "الآن • تم البث للمحلات",
            quotes = emptyList(),
        )

        _uiState.update {
            it.copy(
                missingRequests = listOf(newRequest) + it.missingRequests,
                showMissingRequestSheet = false,
                currentTab = AppTab.ORDERS,
                ordersSubTabIndex = 1,
            )
        }
        emitToast("تم إرسال طلبك إلى 14 محلاً في ولاية $wilayaAr")

        // Simulate receiving a realistic live supplier quote so the user can test the quote-to-checkout journey
        viewModelScope.launch {
            delay(2500)
            val supplier = repository.suppliers.first()
            val quote = ShopQuote(
                id = "q_${Random.nextInt(100, 999)}",
                supplier = supplier,
                priceDzd = 11500,
                condition = if (condition == PartCondition.ALL) PartCondition.NEW_ORIGINAL else condition,
                warrantyAr = "ضمان 6 أشهر مع توصيل سريع",
                noteAr = "القطعة متوفرة لدينا جاهزة للشحن فور تأكيدك.",
            )
            _uiState.update { state ->
                val updated = state.missingRequests.map { req ->
                    if (req.id == reqId) req.copy(quotes = req.quotes + quote) else req
                }
                state.copy(missingRequests = updated)
            }
            emitToast("وصل عرض سعر جديد لطلبك من ${supplier.nameAr}!")
        }
    }

    fun addSellerQuickListing(nameAr: String, oemNumber: String, priceDzd: Int, condition: PartCondition) {
        val newPart = SparePart(
            id = "seller_${Random.nextInt(1000, 9999)}",
            nameAr = nameAr,
            category = PartCategory.ENGINE,
            brand = _uiState.value.selectedVehicle?.brand ?: "Renault",
            compatibleModels = listOf(_uiState.value.selectedVehicle?.model ?: "Symbol"),
            compatibleYears = (2015..2024).map { it.toString() },
            compatibleEngines = listOf(_uiState.value.selectedVehicle?.engine ?: "1.5L dCi ديزل"),
            compatibleVins = emptyList(),
            oemNumber = oemNumber.ifBlank { "OEM-${Random.nextInt(10000, 99999)}" },
            manufacturerAr = "متجري الموثق",
            condition = condition,
            priceDzd = priceDzd,
            stockCount = 3,
            warrantyAr = "ضمان الفحص والتركيب",
            descriptionAr = "قطعة مضافة من لوحة البائع، متوفرة للشحن الفوري لكافة الولايات.",
            supplier = repository.suppliers.first(),
            imageRes = R.drawable.img_part_engine_1798008714384,
            featured = true,
        )
        _uiState.update { state ->
            val updatedAll = listOf(newPart) + state.allParts
            state.copy(
                allParts = updatedAll,
                filteredParts = applyFilters(updatedAll, state.filters),
                sellerPendingOrdersCount = state.sellerPendingOrdersCount + 1,
            )
        }
        emitToast("تم نشر الإعلان بنجاح في سوق قطع الغيار")
    }

    fun emitToast(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }
}
