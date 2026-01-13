package com.smartservicehub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.smartservicehub.ui.SmartServiceHubApp
import com.smartservicehub.ui.theme.SmartServiceHubTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity(), com.razorpay.PaymentResultListener {
    
    private var onPaymentResult: ((Boolean) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.razorpay.Checkout.preload(applicationContext)
        enableEdgeToEdge()
        setContent {
            SmartServiceHubTheme(darkTheme = true) {
                SmartServiceHubApp()
            }
        }
    }

    fun startPayment(amount: Double, email: String, contact: String, listener: (Boolean) -> Unit) {
        this.onPaymentResult = listener
        val checkout = com.razorpay.Checkout()
        checkout.setKeyID("rzp_test_S09NnVdwcUtsWW") 
        
        try {
            val options = org.json.JSONObject()
            options.put("name", "SmartServiceHub")
            options.put("description", "Service Booking")
            options.put("theme.color", "#3399cc")
            options.put("currency", "INR")
            options.put("amount", (amount * 100).toString()) // Amount in paise
            options.put("prefill.email", email)
            options.put("prefill.contact", contact)
            
            checkout.open(this, options)
        } catch (e: Exception) {
            e.printStackTrace()
            listener(false)
        }
    }

    override fun onPaymentSuccess(razorpayPaymentID: String?) {
        onPaymentResult?.invoke(true)
    }

    override fun onPaymentError(code: Int, response: String?) {
        onPaymentResult?.invoke(false)
    }
}
