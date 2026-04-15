package com.pos.onramp

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PaymentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_payment)

        val paymentId = intent.getStringExtra("PAYMENT_ID")
        val method = intent.getStringExtra("METHOD")
        val qrCodeBase64 = intent.getStringExtra("QR_CODE")
        val link = intent.getStringExtra("LINK")

        val tvInstructions = findViewById<TextView>(R.id.tvInstructions)
        val ivQrCode = findViewById<ImageView>(R.id.ivQrCode)
        val btnCheckStatus = findViewById<Button>(R.id.btnCheckStatus)

        when (method) {
            "mobile_money" -> {
                tvInstructions.text = "Siga as instruções no seu telemóvel para confirmar o pagamento."
                ivQrCode.visibility = View.GONE
            }
            "crypto" -> {
                tvInstructions.text = "Digitalize o QR Code para pagar com Crypto."
                if (qrCodeBase64 != null) {
                    val decodedString = Base64.decode(qrCodeBase64.split(",")[1], Base64.DEFAULT)
                    val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                    ivQrCode.setImageBitmap(decodedByte)
                }
            }
            "card" -> {
                tvInstructions.text = "Insira ou aproxime o cartão no terminal."
                ivQrCode.visibility = View.GONE
            }
        }

        btnCheckStatus.setOnClickListener {
            val intent = Intent(this, StatusActivity::class.java).apply {
                putExtra("PAYMENT_ID", paymentId)
            }
            startActivity(intent)
        }
    }
}
