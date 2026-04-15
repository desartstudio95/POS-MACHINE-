package com.pos.onramp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pos.onramp.api.ApiClient
import com.pos.onramp.api.PaymentRequest
import com.pos.onramp.api.PaymentResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var etAmount: EditText
    private lateinit var rgMethod: RadioGroup
    private lateinit var btnPay: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etAmount = findViewById(R.id.etAmount)
        rgMethod = findViewById(R.id.rgMethod)
        btnPay = findViewById(R.id.btnPay)

        btnPay.setOnClickListener {
            val amount = etAmount.text.toString().toDoubleOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Insira um valor válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val method = when (rgMethod.checkedRadioButtonId) {
                R.id.rbMobileMoney -> "mobile_money"
                R.id.rbCard -> "card"
                R.id.rbCrypto -> "crypto"
                else -> null
            }

            if (method == null) {
                Toast.makeText(this, "Selecione um método", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            createPayment(amount, method)
        }
    }

    private fun createPayment(amount: Double, method: String) {
        val request = PaymentRequest(amount, "MZN", method)
        
        ApiClient.instance.createPayment(request).enqueue(object : Callback<PaymentResponse> {
            override fun onResponse(call: Call<PaymentResponse>, response: Response<PaymentResponse>) {
                if (response.isSuccessful) {
                    val payment = response.body()
                    val intent = Intent(this@MainActivity, PaymentActivity::class.java).apply {
                        putExtra("PAYMENT_ID", payment?.id)
                        putExtra("METHOD", method)
                        putExtra("QR_CODE", payment?.qr_code)
                        putExtra("LINK", payment?.payment_link)
                        putExtra("AMOUNT", amount)
                    }
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, "Erro ao criar pagamento", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<PaymentResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Falha na rede: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
