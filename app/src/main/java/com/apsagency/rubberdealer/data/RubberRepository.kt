package com.apsagency.rubberdealer.data

import android.util.Log
import com.apsagency.rubberdealer.data.model.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class RubberRepository {

    private val auth: FirebaseAuth by lazy { Firebase.auth }
    private val db: FirebaseFirestore by lazy { Firebase.firestore }

    private val _prices = MutableStateFlow(SampleData.prices)
    val prices: StateFlow<List<RubberPrice>> = _prices.asStateFlow()

    private val _customers = MutableStateFlow(SampleData.customers)
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    private val _sales = MutableStateFlow(SampleData.sales)
    val sales: StateFlow<List<RubberSale>> = _sales.asStateFlow()

    private val _orders = MutableStateFlow(SampleData.orders)
    val orders: StateFlow<List<RubberOrder>> = _orders.asStateFlow()

    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    private val _adminEmail = MutableStateFlow<String?>(null)
    val adminEmail: StateFlow<String?> = _adminEmail.asStateFlow()

    private val _firebaseConnected = MutableStateFlow(false)
    val firebaseConnected: StateFlow<Boolean> = _firebaseConnected.asStateFlow()

    init {
        initializeFirebase()
    }

    private fun initializeFirebase() {
        try {
            val currentUser = auth.currentUser
            if (currentUser != null && !currentUser.isAnonymous) {
                _isAdminLoggedIn.value = true
                _adminEmail.value = currentUser.email
            } else if (currentUser == null) {
                auth.signInAnonymously()
                    .addOnSuccessListener {
                        _firebaseConnected.value = true
                        attachFirestoreListeners()
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Anonymous auth unavailable (using local/sample mode): ${e.message}")
                        attachFirestoreListeners()
                    }
            } else {
                _firebaseConnected.value = true
                attachFirestoreListeners()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Firebase init fallback to sample data: ${e.message}")
        }
    }

    private fun attachFirestoreListeners() {
        try {
            db.collection("prices").addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Prices listener: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null && !snapshot.isEmpty) {
                    _firebaseConnected.value = true
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(RubberPrice::class.java)?.copy(id = doc.id)
                    }.sortedBy { priceOrder(it.id) }
                    if (list.isNotEmpty()) _prices.value = list
                }
            }

            db.collection("customers")
                .orderBy("lastTransactionAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    if (snapshot != null && !snapshot.isEmpty) {
                        _firebaseConnected.value = true
                        val list = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(Customer::class.java)?.copy(id = doc.id)
                        }
                        if (list.isNotEmpty()) _customers.value = list
                    }
                }

            db.collection("sales")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    if (snapshot != null && !snapshot.isEmpty) {
                        _firebaseConnected.value = true
                        val list = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(RubberSale::class.java)?.copy(id = doc.id)
                        }
                        if (list.isNotEmpty()) _sales.value = list
                    }
                }

            db.collection("orders")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) return@addSnapshotListener
                    if (snapshot != null && !snapshot.isEmpty) {
                        _firebaseConnected.value = true
                        val list = snapshot.documents.mapNotNull { doc ->
                            doc.toObject(RubberOrder::class.java)?.copy(id = doc.id)
                        }
                        if (list.isNotEmpty()) _orders.value = list
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "Firestore listener setup skipped: ${e.message}")
        }
    }

    private fun priceOrder(id: String): Int = when (id) {
        RubberType.RSS4.docId -> 0
        RubberType.RSS5.docId -> 1
        RubberType.LATEX.docId -> 2
        else -> 3
    }

    suspend fun loginAdmin(email: String, password: String): Result<String> {
        return try {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val userEmail = result.user?.email ?: email.trim()
            _isAdminLoggedIn.value = true
            _adminEmail.value = userEmail
            _firebaseConnected.value = true
            Result.success(userEmail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun enableDemoAdminSession(email: String = "admin@apsagency.in") {
        _isAdminLoggedIn.value = true
        _adminEmail.value = "$email (Demo)"
    }

    fun logoutAdmin() {
        try {
            auth.signOut()
            auth.signInAnonymously()
        } catch (_: Exception) {
        }
        _isAdminLoggedIn.value = false
        _adminEmail.value = null
    }

    fun updateRubberPrice(gradeId: String, newPrice: Double, note: String) {
        val now = System.currentTimeMillis()
        val currentList = _prices.value.toMutableList()
        val idx = currentList.indexOfFirst { it.id == gradeId }
        val existing = if (idx >= 0) currentList[idx] else null
        val updated = RubberPrice(
            id = gradeId,
            grade = existing?.grade ?: when (gradeId) {
                RubberType.RSS4.docId -> RubberType.RSS4.label
                RubberType.RSS5.docId -> RubberType.RSS5.label
                else -> RubberType.LATEX.label
            },
            pricePerKg = newPrice,
            previousPrice = existing?.pricePerKg ?: newPrice,
            unit = existing?.unit ?: "per kg",
            note = note.ifBlank { existing?.note ?: "" },
            updatedAt = now
        )
        if (idx >= 0) currentList[idx] = updated else currentList.add(updated)
        _prices.value = currentList

        try {
            db.collection("prices").document(gradeId).set(updated)
        } catch (e: Exception) {
            Log.w(TAG, "Price saved locally: ${e.message}")
        }
    }

    fun recordRubberSale(
        customerName: String,
        customerPhone: String,
        rubberType: String,
        quantityKg: Double,
        pricePerKg: Double,
        paymentStatus: String
    ): RubberSale {
        val now = System.currentTimeMillis()
        val totalAmount = quantityKg * pricePerKg
        val normalizedPhone = Validators.normalizePhone(customerPhone)
        val saleId = "sale_${UUID.randomUUID().toString().take(8)}"

        val sale = RubberSale(
            id = saleId,
            customerName = customerName.trim(),
            customerPhone = normalizedPhone,
            rubberType = rubberType,
            quantityKg = quantityKg,
            pricePerKg = pricePerKg,
            totalAmount = totalAmount,
            paymentStatus = paymentStatus,
            createdAt = now
        )

        // Update local sales list
        _sales.value = listOf(sale) + _sales.value

        // Upsert customer purchase history
        val currentCustomers = _customers.value.toMutableList()
        val existingIdx = currentCustomers.indexOfFirst {
            Validators.normalizePhone(it.phone) == normalizedPhone
        }
        val updatedCustomer = if (existingIdx >= 0) {
            val prev = currentCustomers[existingIdx]
            prev.copy(
                name = customerName.trim(),
                totalKg = prev.totalKg + quantityKg,
                totalAmount = prev.totalAmount + totalAmount,
                paymentStatus = if (paymentStatus == PaymentStatus.PENDING.label) {
                    PaymentStatus.PENDING.label
                } else {
                    prev.paymentStatus
                },
                lastTransactionAt = now
            ).also { currentCustomers[existingIdx] = it }
        } else {
            Customer(
                id = "cust_${UUID.randomUUID().toString().take(8)}",
                name = customerName.trim(),
                phone = normalizedPhone,
                place = "Local Grower",
                paymentStatus = paymentStatus,
                totalKg = quantityKg,
                totalAmount = totalAmount,
                lastTransactionAt = now,
                createdAt = now
            ).also { currentCustomers.add(0, it) }
        }
        _customers.value = currentCustomers

        try {
            db.collection("sales").document(saleId).set(sale)
            db.collection("customers").document(updatedCustomer.id).set(updatedCustomer)
        } catch (e: Exception) {
            Log.w(TAG, "Sale saved locally: ${e.message}")
        }

        return sale
    }

    fun addCustomer(name: String, phone: String, place: String, paymentStatus: String): Customer {
        val now = System.currentTimeMillis()
        val id = "cust_${UUID.randomUUID().toString().take(8)}"
        val customer = Customer(
            id = id,
            name = name.trim(),
            phone = Validators.normalizePhone(phone),
            place = place.trim().ifEmpty { "Kerala" },
            paymentStatus = paymentStatus,
            totalKg = 0.0,
            totalAmount = 0.0,
            lastTransactionAt = now,
            createdAt = now
        )
        _customers.value = listOf(customer) + _customers.value
        try {
            db.collection("customers").document(id).set(customer)
        } catch (e: Exception) {
            Log.w(TAG, "Customer saved locally: ${e.message}")
        }
        return customer
    }

    fun toggleCustomerPaymentStatus(customerId: String) {
        val updatedList = _customers.value.map { customer ->
            if (customer.id == customerId) {
                val nextStatus = if (customer.paymentStatus == PaymentStatus.PAID.label) {
                    PaymentStatus.PENDING.label
                } else {
                    PaymentStatus.PAID.label
                }
                val updated = customer.copy(paymentStatus = nextStatus)
                try {
                    db.collection("customers").document(customerId)
                        .update("paymentStatus", nextStatus)
                } catch (_: Exception) {
                }
                updated
            } else {
                customer
            }
        }
        _customers.value = updatedList
    }

    fun createOrder(
        customerName: String,
        customerPhone: String,
        rubberType: String,
        quantityKg: Double,
        notes: String
    ): RubberOrder {
        val now = System.currentTimeMillis()
        val id = "ord_${UUID.randomUUID().toString().take(8)}"
        val currentPrice = _prices.value.firstOrNull { it.grade == rubberType }?.pricePerKg ?: 0.0
        val order = RubberOrder(
            id = id,
            customerName = customerName.trim(),
            customerPhone = Validators.normalizePhone(customerPhone),
            rubberType = rubberType,
            quantityKg = quantityKg,
            estimatedPricePerKg = currentPrice,
            status = OrderStatus.PENDING.label,
            notes = notes.trim(),
            createdAt = now
        )
        _orders.value = listOf(order) + _orders.value
        try {
            db.collection("orders").document(id).set(order)
        } catch (e: Exception) {
            Log.w(TAG, "Order saved locally: ${e.message}")
        }
        return order
    }

    fun markOrderCompleted(orderId: String) {
        val now = System.currentTimeMillis()
        _orders.value = _orders.value.map { order ->
            if (order.id == orderId) {
                val updated = order.copy(status = OrderStatus.COMPLETED.label, completedAt = now)
                try {
                    db.collection("orders").document(orderId).update(
                        mapOf("status" to OrderStatus.COMPLETED.label, "completedAt" to now)
                    )
                } catch (_: Exception) {
                }
                updated
            } else {
                order
            }
        }
    }

    fun deleteOrder(orderId: String) {
        _orders.value = _orders.value.filterNot { it.id == orderId }
        try {
            db.collection("orders").document(orderId).delete()
        } catch (_: Exception) {
        }
    }

    fun seedSampleDataToFirestore() {
        _prices.value = SampleData.prices
        _customers.value = SampleData.customers
        _sales.value = SampleData.sales
        _orders.value = SampleData.orders

        try {
            val batch = db.batch()
            SampleData.prices.forEach { batch.set(db.collection("prices").document(it.id), it) }
            SampleData.customers.forEach { batch.set(db.collection("customers").document(it.id), it) }
            SampleData.sales.forEach { batch.set(db.collection("sales").document(it.id), it) }
            SampleData.orders.forEach { batch.set(db.collection("orders").document(it.id), it) }
            batch.commit()
        } catch (e: Exception) {
            Log.w(TAG, "Batch seed fallback: ${e.message}")
        }
    }

    companion object {
        private const val TAG = "RubberRepository"
    }
}
