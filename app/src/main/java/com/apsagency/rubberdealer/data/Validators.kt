package com.apsagency.rubberdealer.data

import android.util.Patterns
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Validators {

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Name is required"
            trimmed.length < 2 -> "Enter at least 2 characters"
            else -> null
        }
    }

    fun normalizePhone(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.length == 12 && digits.startsWith("91")) {
            digits.substring(2)
        } else {
            digits
        }
    }

    fun validatePhone(phone: String): String? {
        val normalized = normalizePhone(phone)
        return when {
            normalized.isEmpty() -> "Phone number is required"
            normalized.length != 10 -> "Enter a valid 10-digit mobile number"
            else -> null
        }
    }

    fun validatePositiveNumber(value: String, fieldLabel: String): String? {
        val trimmed = value.trim()
        val parsed = trimmed.toDoubleOrNull()
        return when {
            trimmed.isEmpty() -> "$fieldLabel is required"
            parsed == null -> "Enter a valid number"
            parsed <= 0.0 -> "$fieldLabel must be greater than 0"
            else -> null
        }
    }

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email is required"
            !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() -> "Enter a valid email address"
            else -> null
        }
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isEmpty() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }
}

object Formatters {
    private val inrFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    private val dateTimeFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val shortDateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    fun currency(amount: Double): String = inrFormat.format(amount)

    fun weight(kg: Double): String {
        return if (kg % 1.0 == 0.0) "${kg.toInt()} kg" else String.format(Locale.US, "%.2f kg", kg)
    }

    fun dateTime(millis: Long): String = dateTimeFormat.format(Date(millis))

    fun shortDate(millis: Long): String = shortDateFormat.format(Date(millis))
}
