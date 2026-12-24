package com.apsagency.rubberdealer.data

import com.apsagency.rubberdealer.data.model.*

object SampleData {
    private val now = System.currentTimeMillis()
    private const val HOUR = 3_600_000L
    private const val DAY = 86_400_000L

    val prices = listOf(
        RubberPrice(
            id = RubberType.RSS4.docId,
            grade = RubberType.RSS4.label,
            pricePerKg = 186.50,
            previousPrice = 184.00,
            unit = RubberType.RSS4.unit,
            note = "High demand in Kottayam & Kochi markets",
            updatedAt = now - 2 * HOUR
        ),
        RubberPrice(
            id = RubberType.RSS5.docId,
            grade = RubberType.RSS5.label,
            pricePerKg = 179.00,
            previousPrice = 177.50,
            unit = RubberType.RSS5.unit,
            note = "Steady industrial sheet procurement",
            updatedAt = now - 2 * HOUR
        ),
        RubberPrice(
            id = RubberType.LATEX.docId,
            grade = RubberType.LATEX.label,
            pricePerKg = 134.00,
            previousPrice = 135.50,
            unit = RubberType.LATEX.unit,
            note = "60% DRC field latex rate",
            updatedAt = now - 2 * HOUR
        )
    )

    val customers = listOf(
        Customer(
            id = "cust_1",
            name = "Mathew Thomas",
            phone = "9847123456",
            place = "Pala, Kottayam",
            paymentStatus = PaymentStatus.PAID.label,
            totalKg = 420.5,
            totalAmount = 77420.0,
            lastTransactionAt = now - 3 * HOUR,
            createdAt = now - 25 * DAY
        ),
        Customer(
            id = "cust_2",
            name = "Rajesh Nair",
            phone = "9446234567",
            place = "Thodupuzha, Idukki",
            paymentStatus = PaymentStatus.PENDING.label,
            totalKg = 285.0,
            totalAmount = 51015.0,
            lastTransactionAt = now - 5 * HOUR,
            createdAt = now - 18 * DAY
        ),
        Customer(
            id = "cust_3",
            name = "Sebastian Joseph",
            phone = "9745345678",
            place = "Kanjirappally",
            paymentStatus = PaymentStatus.PAID.label,
            totalKg = 610.0,
            totalAmount = 109190.0,
            lastTransactionAt = now - 1 * DAY,
            createdAt = now - 40 * DAY
        ),
        Customer(
            id = "cust_4",
            name = "Anil Kumar",
            phone = "9947456789",
            place = "Muvattupuzha",
            paymentStatus = PaymentStatus.PENDING.label,
            totalKg = 150.0,
            totalAmount = 20100.0,
            lastTransactionAt = now - 2 * DAY,
            createdAt = now - 10 * DAY
        )
    )

    val sales = listOf(
        RubberSale(
            id = "sale_1",
            customerName = "Mathew Thomas",
            customerPhone = "9847123456",
            rubberType = RubberType.RSS4.label,
            quantityKg = 120.5,
            pricePerKg = 186.50,
            totalAmount = 22473.25,
            paymentStatus = PaymentStatus.PAID.label,
            createdAt = now - 3 * HOUR
        ),
        RubberSale(
            id = "sale_2",
            customerName = "Rajesh Nair",
            customerPhone = "9446234567",
            rubberType = RubberType.RSS5.label,
            quantityKg = 85.0,
            pricePerKg = 179.00,
            totalAmount = 15215.00,
            paymentStatus = PaymentStatus.PENDING.label,
            createdAt = now - 5 * HOUR
        ),
        RubberSale(
            id = "sale_3",
            customerName = "Sebastian Joseph",
            customerPhone = "9745345678",
            rubberType = RubberType.LATEX.label,
            quantityKg = 200.0,
            pricePerKg = 134.00,
            totalAmount = 26800.00,
            paymentStatus = PaymentStatus.PAID.label,
            createdAt = now - 1 * DAY
        )
    )

    val orders = listOf(
        RubberOrder(
            id = "ord_1",
            customerName = "Rajesh Nair",
            customerPhone = "9446234567",
            rubberType = RubberType.RSS4.label,
            quantityKg = 250.0,
            estimatedPricePerKg = 186.50,
            status = OrderStatus.PENDING.label,
            notes = "Morning pickup from Thodupuzha depot",
            createdAt = now - 4 * HOUR
        ),
        RubberOrder(
            id = "ord_2",
            customerName = "Anil Kumar",
            customerPhone = "9947456789",
            rubberType = RubberType.LATEX.label,
            quantityKg = 180.0,
            estimatedPricePerKg = 134.00,
            status = OrderStatus.PENDING.label,
            notes = "Barrel collection – 60% DRC",
            createdAt = now - 8 * HOUR
        ),
        RubberOrder(
            id = "ord_3",
            customerName = "Mathew Thomas",
            customerPhone = "9847123456",
            rubberType = RubberType.RSS4.label,
            quantityKg = 300.0,
            estimatedPricePerKg = 184.00,
            status = OrderStatus.COMPLETED.label,
            notes = "Weighed & settled at APS AGENCY yard",
            createdAt = now - 2 * DAY,
            completedAt = now - 1 * DAY
        ),
        RubberOrder(
            id = "ord_4",
            customerName = "Sebastian Joseph",
            customerPhone = "9745345678",
            rubberType = RubberType.RSS5.label,
            quantityKg = 150.0,
            estimatedPricePerKg = 177.50,
            status = OrderStatus.COMPLETED.label,
            notes = "Delivered in 5 bundles",
            createdAt = now - 4 * DAY,
            completedAt = now - 3 * DAY
        )
    )
}
