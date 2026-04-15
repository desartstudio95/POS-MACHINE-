package com.pos.onramp

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pos.onramp.api.ApiClient
import com.pos.onramp.api.PaymentResponse
import com.pos.onramp.utils.PrinterService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class StatusActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var btnPrint: Button
    private var paymentId: String? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isPolling = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_status)

        paymentId = intent.getStringExtra("PAYMENT_ID")
        tvStatus = findViewById(R.id.tvStatus)
        btnPrint = findViewById(R.id.btnPrint)

        btnPrint.isEnabled = false
        btnPrint.setOnClickListener {
            printReceipt()
        }

        startPolling()
    }

    private fun startPolling() {
        handler.post(object : Runnable {
            override fun run() {
                if (!isPolling) return
                checkStatus()
                handler.postDelayed(this, 3000)
            }
        })
    }

    private fun checkStatus() {
        paymentId?.let { id ->
            ApiClient.instance.getPaymentStatus(id).enqueue(object : Callback<PaymentResponse> {
                override fun onResponse(call: Call<PaymentResponse>, response: Response<PaymentResponse>) {
                    if (response.isSuccessful) {
                        val payment = response.body()
                        tvStatus.text = "Status: ${payment?.status?.uppercase()}"
                        
                        if (payment?.status == "success") {
                            isPolling = false
                            btnPrint.isEnabled = true
                            Toast.makeText(this@StatusActivity, "Pagamento Confirmado!", Toast.LENGTH_LONG).show()
                        } else if (payment?.status == "failed") {
                            isPolling = false
                            Toast.makeText(this@StatusActivity, "Pagamento Falhou", Toast.LENGTH_LONG).show()
                        }
                    }
                }

                override fun onFailure(call: Call<PaymentResponse>, t: Throwable) {
                    // Retry logic is implicit in polling
                }
            })
        }
    }

    private fun printReceipt() {
        paymentId?.let { id ->
            ApiClient.instance.getPaymentStatus(id).enqueue(object : Callback<PaymentResponse> {
                override fun onResponse(call: Call<PaymentResponse>, response: Response<PaymentResponse>) {
                    val payment = response.body()
                    payment?.let {
                        PrinterService.print(this@StatusActivity, it)
                    }
                }
                override fun onFailure(call: Call<PaymentResponse>, t: Throwable) {}
            })
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isPolling = false
    }
}
