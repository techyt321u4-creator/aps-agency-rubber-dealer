package com.apsagency.rubberdealer.data.model

enum class RubberType(val label: String, val docId: String, val unit: String, val description: String) {
    RSS4("RSS 4", "rss4", "per kg", "Ribbed Smoked Sheet Grade 4 – Premium"),
    RSS5("RSS 5", "rss5", "per kg", "Ribbed Smoked Sheet Grade 5 – Standard"),
    LATEX("Latex", "latex", "per kg (DRC)", "Natural Rubber Latex (60% DRC)")
}

enum class PaymentStatus(val label: String) {
    PAID("Paid"),
    PENDING("Pending")
}

enum class OrderStatus(val label: String) {
    PENDING("Pending"),
    COMPLETED("Completed")
}

data class RubberPrice(
    val id: String = "",
    val grade: String = "",
    val pricePerKg: Double = 0.0,
    val previousPrice: Double = 0.0,
    val unit: String = "per kg",
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val change: Double get() = pricePerKg - previousPrice
}

data class Customer(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val place: String = "",
    val paymentStatus: String = PaymentStatus.PAID.label,
    val totalKg: Double = 0.0,
    val totalAmount: Double = 0.0,
    val lastTransactionAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

data class RubberSale(
    val id: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val rubberType: String = RubberType.RSS4.label,
    val quantityKg: Double = 0.0,
    val pricePerKg: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paymentStatus: String = PaymentStatus.PAID.label,
    val createdAt: Long = System.currentTimeMillis()
)

data class RubberOrder(
    val id: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val rubberType: String = RubberType.RSS4.label,
    val quantityKg: Double = 0.0,
    val estimatedPricePerKg: Double = 0.0,
    val status: String = OrderStatus.PENDING.label,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

object AgencyConstants {
    const val AGENCY_NAME = "APS AGENCY"
    const val AGENCY_TAGLINE = "RUBBER DEALER"
    const val CONTACT_PHONE = "8137085400"
    const val WHATSAPP_NUMBER = "918137085400"
    const val BUSINESS_LOCATION = "Kerala, India"
    const val BUSINESS_HOURS = "Mon – Sat: 8:00 AM – 6:30 PM"
}
