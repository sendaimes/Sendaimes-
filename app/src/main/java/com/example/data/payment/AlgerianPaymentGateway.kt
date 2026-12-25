package com.example.data.payment

import com.example.data.model.PaymentMethod
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.random.Random

/**
 * Payment gateway abstraction tailored for the Algerian e-payment ecosystem
 * (Algérie Poste Edahabia & Interbank CIB via SATIM / Chargily Pay + COD).
 *
 * Security design:
 * - Never persists raw PAN (card number) or CVV2 in local state or order history.
 * - Returns only a tokenized transaction reference and the last 4 digits.
 * - In this demo environment without a live merchant secret key, card payments
 *   run explicitly inside a Sandbox 3D-Secure flow with OTP verification.
 */
interface AlgerianPaymentGateway {
    val isSandboxMode: Boolean
    fun validateCardInput(
        method: PaymentMethod,
        cardNumber: String,
        expiryMmYy: String,
        cvv: String,
        holderName: String,
    ): String?

    suspend fun initiatePayment(
        method: PaymentMethod,
        amountDzd: Int,
        cardNumber: String,
        orderHint: String,
    ): PaymentInitiationResult

    suspend fun verifyOtp(
        sessionToken: String,
        otpCode: String,
    ): PaymentConfirmationResult
}

sealed interface PaymentInitiationResult {
    data class RequiresOtp(
        val sessionToken: String,
        val maskedPhoneAr: String,
        val demoOtpHint: String,
        val last4: String,
    ) : PaymentInitiationResult

    data class CompletedImmediately(
        val transactionRef: String,
        val paymentStatusAr: String,
    ) : PaymentInitiationResult

    data class Failed(val messageAr: String) : PaymentInitiationResult
}

sealed interface PaymentConfirmationResult {
    data class Success(
        val transactionRef: String,
        val last4: String,
        val paymentStatusAr: String,
    ) : PaymentConfirmationResult

    data class Failed(val messageAr: String) : PaymentConfirmationResult
}

class ChargilySatimSandboxGateway : AlgerianPaymentGateway {
    override val isSandboxMode: Boolean = true

    private data class PendingSession(
        val method: PaymentMethod,
        val last4: String,
        val expectedOtp: String,
        val amountDzd: Int,
    )

    private val activeSessions = mutableMapOf<String, PendingSession>()

    override fun validateCardInput(
        method: PaymentMethod,
        cardNumber: String,
        expiryMmYy: String,
        cvv: String,
        holderName: String,
    ): String? {
        if (!method.requiresCard) return null

        val digits = cardNumber.filter { it.isDigit() }
        if (digits.length != 16) {
            return "يجب إدخال رقم بطاقة مكون من 16 رقماً"
        }
        if (method == PaymentMethod.EDAHABIA && !digits.startsWith("6280") && !digits.startsWith("6274")) {
            return "بطاقة الذهبية تبدأ عادةً بـ 6280 (للتجربة استخدم 6280 0000 0000 1234)"
        }
        if (method == PaymentMethod.CIB && !digits.startsWith("6086") && !digits.startsWith("4") && !digits.startsWith("5")) {
            return "رقم بطاقة CIB غير صالح (للتجربة استخدم 6086 0000 0000 5678)"
        }

        val cleanExpiry = expiryMmYy.filter { it.isDigit() }
        if (cleanExpiry.length != 4) {
            return "أدخل تاريخ الصلاحية بصيغة MM/YY"
        }
        val month = cleanExpiry.substring(0, 2).toIntOrNull() ?: 0
        val year = cleanExpiry.substring(2, 4).toIntOrNull() ?: 0
        if (month !in 1..12 || year < 25) {
            return "تاريخ صلاحية البطاقة غير صالح أو منتهي"
        }

        if (cvv.filter { it.isDigit() }.length != 3) {
            return "أدخل رمز الأمان CVV2 المكون من 3 أرقام"
        }

        if (holderName.trim().length < 3) {
            return "أدخل الاسم كما يظهر على البطاقة"
        }
        return null
    }

    override suspend fun initiatePayment(
        method: PaymentMethod,
        amountDzd: Int,
        cardNumber: String,
        orderHint: String,
    ): PaymentInitiationResult {
        delay(650)
        if (amountDzd <= 0) {
            return PaymentInitiationResult.Failed("مبلغ الطلب غير صالح")
        }

        if (method == PaymentMethod.COD) {
            val code = Random.nextInt(100000, 999999)
            return PaymentInitiationResult.CompletedImmediately(
                transactionRef = "COD-DZ-$code",
                paymentStatusAr = "الدفع عند الاستلام",
            )
        }

        val digits = cardNumber.filter { it.isDigit() }
        val last4 = if (digits.length >= 4) digits.takeLast(4) else "0000"
        val sessionToken = "SES-${System.currentTimeMillis()}"
        val demoOtp = "482910"

        activeSessions[sessionToken] = PendingSession(
            method = method,
            last4 = last4,
            expectedOtp = demoOtp,
            amountDzd = amountDzd,
        )

        val maskedPhone = if (method == PaymentMethod.EDAHABIA) {
            "06 •• •• •• 42 (بريد الجزائر)"
        } else {
            "05 •• •• •• 89 (البنك / SATIM)"
        }

        return PaymentInitiationResult.RequiresOtp(
            sessionToken = sessionToken,
            maskedPhoneAr = maskedPhone,
            demoOtpHint = demoOtp,
            last4 = last4,
        )
    }

    override suspend fun verifyOtp(
        sessionToken: String,
        otpCode: String,
    ): PaymentConfirmationResult {
        delay(750)
        val session = activeSessions[sessionToken]
            ?: return PaymentConfirmationResult.Failed("انتهت صلاحية جلسة الدفع، يرجى المحاولة مجدداً")

        val cleanOtp = otpCode.filter { it.isDigit() }
        if (cleanOtp != session.expectedOtp) {
            return PaymentConfirmationResult.Failed("رمز التحقق غير صحيح (رمز التجربة: ${session.expectedOtp})")
        }

        activeSessions.remove(sessionToken)
        val prefix = if (session.method == PaymentMethod.EDAHABIA) "EDH" else "CIB"
        val randomNum = String.format(Locale.US, "%06d", Random.nextInt(100000, 999999))
        return PaymentConfirmationResult.Success(
            transactionRef = "SATIM-$prefix-$randomNum",
            last4 = session.last4,
            paymentStatusAr = if (session.method == PaymentMethod.EDAHABIA) {
                "مدفوع • الذهبية"
            } else {
                "مدفوع • CIB"
            },
        )
    }
}
