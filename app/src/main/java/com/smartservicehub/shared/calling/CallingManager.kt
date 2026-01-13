package com.smartservicehub.shared.calling

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.core.content.ContextCompat
import com.smartservicehub.data.models.User

class CallingManager(private val context: Context) {
    
    fun makePhoneCall(phoneNumber: String): CallResult {
        return when {
            !hasPhonePermission() -> CallResult.PERMISSION_DENIED
            phoneNumber.isBlank() -> CallResult.INVALID_NUMBER
            !isValidPhoneNumber(phoneNumber) -> CallResult.INVALID_NUMBER
            else -> {
                try {
                    val intent = Intent(Intent.ACTION_CALL).apply {
                        data = Uri.parse("tel:$phoneNumber")
                    }
                    context.startActivity(intent)
                    CallResult.SUCCESS
                } catch (e: Exception) {
                    CallResult.FAILED
                }
            }
        }
    }
    
    fun hasPhonePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        // Remove all non-digit characters
        val digitsOnly = phoneNumber.replace("[^0-9]".toRegex(), "")
        
        // Check if it's a valid Indian phone number (10 digits starting with 6-9)
        // or international format (with country code)
        return when {
            digitsOnly.length == 10 && digitsOnly.matches(Regex("^[6-9]\\d{9}$")) -> true
            digitsOnly.length == 12 && digitsOnly.startsWith("91") && digitsOnly.substring(2).matches(Regex("^[6-9]\\d{9}$")) -> true
            digitsOnly.length >= 10 && digitsOnly.length <= 15 -> true // International format
            else -> false
        }
    }
    
    fun formatPhoneNumber(phoneNumber: String): String {
        // Remove all non-digit characters
        val digitsOnly = phoneNumber.replace("[^0-9]".toRegex(), "")
        
        return when {
            digitsOnly.length == 10 -> {
                // Format as Indian mobile number
                "+91$digitsOnly"
            }
            digitsOnly.length == 12 && digitsOnly.startsWith("91") -> {
                // Already has country code
                "+$digitsOnly"
            }
            digitsOnly.length >= 10 && digitsOnly.length <= 15 -> {
                // Assume international format
                "+$digitsOnly"
            }
            else -> {
                phoneNumber // Return original if can't format
            }
        }
    }
    
    fun getCallIntent(phoneNumber: String): Intent? {
        return if (isValidPhoneNumber(phoneNumber)) {
            Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:${formatPhoneNumber(phoneNumber)}")
            }
        } else {
            null
        }
    }
    
    fun openDialer(phoneNumber: String = ""): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                if (phoneNumber.isNotEmpty()) {
                    data = Uri.parse("tel:$phoneNumber")
                }
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    fun openPhoneApp(phoneNumber: String = ""): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                if (phoneNumber.isNotEmpty()) {
                    data = Uri.parse("tel:$phoneNumber")
                }
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            false
        }
    }
    
    fun getPhoneNumberFromUser(user: User?): String {
        return user?.phone ?: ""
    }
    
    fun getFormattedPhoneNumber(phoneNumber: String): String {
        val formatted = formatPhoneNumber(phoneNumber)
        return when {
            formatted.startsWith("+91") && formatted.length == 13 -> {
                // Format as: +91 XXXXX XXXXX
                val number = formatted.substring(3)
                "+91 ${number.substring(0, 5)} ${number.substring(5)}"
            }
            formatted.startsWith("+") && formatted.length > 10 -> {
                // International format
                formatted
            }
            formatted.length == 10 -> {
                // Local format
                formatted
            }
            else -> {
                phoneNumber
            }
        }
    }
    
    fun validatePhoneNumber(phoneNumber: String): PhoneValidationResult {
        val digitsOnly = phoneNumber.replace("[^0-9]".toRegex(), "")
        
        return when {
            phoneNumber.isBlank() -> PhoneValidationResult.EMPTY
            digitsOnly.isEmpty() -> PhoneValidationResult.INVALID_FORMAT
            digitsOnly.length < 10 -> PhoneValidationResult.TOO_SHORT
            digitsOnly.length > 15 -> PhoneValidationResult.TOO_LONG
            !digitsOnly.matches(Regex("^[0-9]+$")) -> PhoneValidationResult.INVALID_CHARACTERS
            digitsOnly.length == 10 && !digitsOnly.matches(Regex("^[6-9]\\d{9}$")) -> PhoneValidationResult.INVALID_INDIAN_MOBILE
            digitsOnly.length == 12 && digitsOnly.startsWith("91") && !digitsOnly.substring(2).matches(Regex("^[6-9]\\d{9}$")) -> PhoneValidationResult.INVALID_INDIAN_MOBILE
            else -> PhoneValidationResult.VALID
        }
    }
    
    fun getCallingCode(countryCode: String): String {
        return when (countryCode.uppercase()) {
            "IN", "INDIA" -> "+91"
            "US", "USA" -> "+1"
            "UK" -> "+44"
            "CA", "CANADA" -> "+1"
            "AU", "AUSTRALIA" -> "+61"
            "JP", "JAPAN" -> "+81"
            "DE", "GERMANY" -> "+49"
            "FR", "FRANCE" -> "+33"
            "IT", "ITALY" -> "+39"
            "ES", "SPAIN" -> "+34"
            "CN", "CHINA" -> "+86"
            "RU", "RUSSIA" -> "+7"
            "BR", "BRAZIL" -> "+55"
            "MX", "MEXICO" -> "+52"
            else -> "+91" // Default to India
        }
    }
    
    fun detectCountryCode(phoneNumber: String): String {
        val digitsOnly = phoneNumber.replace("[^0-9]".toRegex(), "")
        
        return when {
            digitsOnly.startsWith("1") && digitsOnly.length == 11 -> "US"
            digitsOnly.startsWith("44") && digitsOnly.length == 12 -> "UK"
            digitsOnly.startsWith("91") && digitsOnly.length == 12 -> "IN"
            digitsOnly.startsWith("61") && digitsOnly.length == 11 -> "AU"
            digitsOnly.startsWith("81") && digitsOnly.length == 11 -> "JP"
            digitsOnly.startsWith("49") && digitsOnly.length == 12 -> "DE"
            digitsOnly.startsWith("33") && digitsOnly.length == 11 -> "FR"
            digitsOnly.startsWith("39") && digitsOnly.length == 11 -> "IT"
            digitsOnly.startsWith("34") && digitsOnly.length == 11 -> "ES"
            digitsOnly.startsWith("86") && digitsOnly.length == 13 -> "CN"
            digitsOnly.startsWith("7") && digitsOnly.length == 11 -> "RU"
            digitsOnly.startsWith("55") && digitsOnly.length == 12 -> "BR"
            digitsOnly.startsWith("52") && digitsOnly.length == 12 -> "MX"
            else -> "IN" // Default to India
        }
    }
    
    fun isIndianNumber(phoneNumber: String): Boolean {
        val digitsOnly = phoneNumber.replace("[^0-9]".toRegex(), "")
        return digitsOnly.length == 10 && digitsOnly.matches(Regex("^[6-9]\\d{9}$")) ||
               (digitsOnly.length == 12 && digitsOnly.startsWith("91") && digitsOnly.substring(2).matches(Regex("^[6-9]\\d{9}$")))
    }
    
    fun isBusinessNumber(phoneNumber: String): Boolean {
        val digitsOnly = phoneNumber.replace("[^0-9]".toRegex(), "")
        
        // Common business number prefixes in India
        val businessPrefixes = listOf("800", "888", "877", "866", "855", "844", "833", "822", "811", "1800")
        
        return businessPrefixes.any { prefix ->
            digitsOnly.startsWith(prefix) || digitsOnly.startsWith("91$prefix")
        }
    }
    
    fun getPhoneType(phoneNumber: String): PhoneType {
        return when {
            isBusinessNumber(phoneNumber) -> PhoneType.TOLL_FREE
            isIndianNumber(phoneNumber) -> PhoneType.MOBILE
            phoneNumber.length >= 10 -> PhoneType.LANDLINE
            else -> PhoneType.UNKNOWN
        }
    }
}

enum class CallResult {
    SUCCESS,
    PERMISSION_DENIED,
    INVALID_NUMBER,
    FAILED
}

enum class PhoneValidationResult {
    VALID,
    EMPTY,
    INVALID_FORMAT,
    TOO_SHORT,
    TOO_LONG,
    INVALID_CHARACTERS,
    INVALID_INDIAN_MOBILE
}

enum class PhoneType {
    MOBILE,
    LANDLINE,
    TOLL_FREE,
    UNKNOWN
}
