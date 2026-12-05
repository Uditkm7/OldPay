package com.example.data.model

enum class MerchantType(
    val displayName: String,
    val code: String,
    val defaultUpiSuffix: String
) {
    HDFC("HDFC Vyapar", "HDFC", "@hdfcbank"),
    PHONEPE("PhonePe Business", "PhonePe", "@ybl"),
    PAYTM("Paytm Business", "Paytm", "@paytm"),
    BHARATPE("BharatPe Business", "BharatPe", "@bharatpe"),
    GOOGLEPAY("Google Pay Business", "GooglePay", "@okaxis");

    companion object {
        fun fromCode(code: String): MerchantType {
            return entries.firstOrNull {
                it.code.equals(code, ignoreCase = true) ||
                    it.displayName.equals(code, ignoreCase = true)
            } ?: HDFC
        }
    }
}

data class SubscriptionPlan(
    val id: Int,
    val name: String,
    val priceInr: Int,
    val durationLabel: String,
    val durationMonths: Int,
    val transactionLimitLabel: String,
    val features: List<Pair<String, Boolean>>,
    val isPopular: Boolean = false
)

object GatewayCatalog {
    val plans = listOf(
        SubscriptionPlan(
            id = 1,
            name = "Trial",
            priceInr = 399,
            durationLabel = "1 Month",
            durationMonths = 1,
            transactionLimitLabel = "200 Transactions",
            features = listOf(
                "4 Merchant Accounts" to true,
                "0% Transaction Fee" to true,
                "Realtime Transaction Sync" to true,
                "No Amount Limit" to true,
                "HDFC Vyapar & All Merchants" to true,
                "Dynamic QR Code" to false,
                "Direct UPI Intent" to false,
                "24×7 WhatsApp Support" to true
            )
        ),
        SubscriptionPlan(
            id = 2,
            name = "Starter",
            priceInr = 699,
            durationLabel = "3 Months",
            durationMonths = 3,
            transactionLimitLabel = "3,000 Transactions",
            features = listOf(
                "4 Merchant Accounts" to true,
                "0% Transaction Fee" to true,
                "Realtime Transaction Sync" to true,
                "No Amount Limit" to true,
                "HDFC, PhonePe, Paytm, BharatPe" to true,
                "Dynamic QR Code" to true,
                "Direct UPI Intent" to false,
                "24×7 WhatsApp Support" to true
            ),
            isPopular = true
        ),
        SubscriptionPlan(
            id = 3,
            name = "Business",
            priceInr = 949,
            durationLabel = "6 Months",
            durationMonths = 6,
            transactionLimitLabel = "10,000 Transactions",
            features = listOf(
                "5 Merchant Accounts" to true,
                "0% Transaction Fee" to true,
                "Realtime Transaction Sync" to true,
                "No Amount Limit" to true,
                "All 5 UPI Gateways" to true,
                "Dynamic QR Code" to true,
                "Direct UPI Intent" to true,
                "24×7 WhatsApp Support" to true
            )
        ),
        SubscriptionPlan(
            id = 4,
            name = "Enterprise",
            priceInr = 1999,
            durationLabel = "12 Months",
            durationMonths = 12,
            transactionLimitLabel = "Unlimited / 50L+ Txns",
            features = listOf(
                "Unlimited Merchant Accounts" to true,
                "0% Transaction Fee" to true,
                "Realtime Webhook Callbacks" to true,
                "No Amount Limit" to true,
                "All 5 UPI Gateways + Priority" to true,
                "Dynamic QR & WordPress Plugin" to true,
                "Direct UPI Intent" to true,
                "24×7 Dedicated Support" to true
            )
        )
    )

    val sdks = listOf(
        SdkPackage("Android SDK", "Kotlin / Jetpack Compose & XML native UPI Intent + QR helper", "sdk/android.zip", "Kotlin / Java"),
        SdkPackage("Kotlin SDK", "Coroutines & Ktor client wrapper for Create & Check Order APIs", "sdk/kotlin.zip", "Kotlin Multiplatform"),
        SdkPackage("PHP SDK", "Drop-in cURL gateway integration for PHP 7.4+ and 8.x", "sdk/php.zip", "PHP"),
        SdkPackage("WordPress / WooCommerce", "Zero-fee UPI QR checkout plugin for WooCommerce stores", "sdk/upi-gateway-woocommerce.zip", "WordPress"),
        SdkPackage("JavaScript / TypeScript", "Node.js & Express webhook receiver + order creator", "sdk/typescript.zip", "Node.js / TS"),
        SdkPackage("Python SDK", "Requests & FastAPI/Django payment verification module", "sdk/python.zip", "Python 3"),
        SdkPackage("Java SDK", "Spring Boot / OkHttp integration kit", "sdk/java.zip", "Java 17+"),
        SdkPackage("Swift SDK", "iOS URLSession payment link & status poller", "sdk/swift.zip", "Swift")
    )
}

data class SdkPackage(
    val title: String,
    val description: String,
    val artifactName: String,
    val platformTag: String
)

sealed class ActionResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : ActionResult<T>()
    data class Error(val message: String) : ActionResult<Nothing>()
}
