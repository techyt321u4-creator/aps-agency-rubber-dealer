package com.apsagency.rubberdealer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.apsagency.rubberdealer.data.RubberRepository
import com.apsagency.rubberdealer.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppViewModel(
    private val repository: RubberRepository = RubberRepository()
) : ViewModel() {

    val prices: StateFlow<List<RubberPrice>> = repository.prices
    val customers: StateFlow<List<Customer>> = repository.customers
    val sales: StateFlow<List<RubberSale>> = repository.sales
    val orders: StateFlow<List<RubberOrder>> = repository.orders
    val isAdminLoggedIn: StateFlow<Boolean> = repository.isAdminLoggedIn
    val adminEmail: StateFlow<String?> = repository.adminEmail

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    fun loginAdmin(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = repository.loginAdmin(email, password)
            _authLoading.value = false
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.localizedMessage
                    ?: "Login failed. Check credentials or use Demo Admin."
            }
        }
    }

    fun loginDemoAdmin() {
        _authError.value = null
        repository.enableDemoAdminSession()
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun logoutAdmin() {
        repository.logoutAdmin()
    }

    fun updateRubberPrice(gradeId: String, newPrice: Double, note: String) {
        repository.updateRubberPrice(gradeId, newPrice, note)
    }

    fun recordSale(
        customerName: String,
        customerPhone: String,
        rubberType: String,
        quantityKg: Double,
        pricePerKg: Double,
        paymentStatus: String
    ): RubberSale {
        return repository.recordRubberSale(
            customerName = customerName,
            customerPhone = customerPhone,
            rubberType = rubberType,
            quantityKg = quantityKg,
            pricePerKg = pricePerKg,
            paymentStatus = paymentStatus
        )
    }

    fun addCustomer(name: String, phone: String, place: String, paymentStatus: String): Customer {
        return repository.addCustomer(name, phone, place, paymentStatus)
    }

    fun toggleCustomerPayment(customerId: String) {
        repository.toggleCustomerPaymentStatus(customerId)
    }

    fun createOrder(
        customerName: String,
        customerPhone: String,
        rubberType: String,
        quantityKg: Double,
        notes: String
    ): RubberOrder {
        return repository.createOrder(customerName, customerPhone, rubberType, quantityKg, notes)
    }

    fun markOrderCompleted(orderId: String) {
        repository.markOrderCompleted(orderId)
    }

    fun deleteOrder(orderId: String) {
        repository.deleteOrder(orderId)
    }

    fun seedSampleData() {
        repository.seedSampleDataToFirestore()
    }
}
