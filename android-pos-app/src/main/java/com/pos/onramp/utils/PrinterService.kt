package com.pos.onramp.utils

import android.content.Context
import android.widget.Toast
import com.pos.onramp.api.PaymentResponse

object PrinterService {
    /**
     * This is a mock implementation for the NOVO 8210 POS Printer SDK.
     * In a real implementation, you would use the SDK provided by the manufacturer.
     */
    fun print(context: Context, payment: PaymentResponse) {
        val receipt = """
            --------------------------------
                   ON-RAMP POS SYSTEM
            --------------------------------
            ID: ${payment.id}
            DATA: ${payment.created_at}
            VALOR: ${payment.amount} ${payment.currency}
            METODO: ${payment.method.uppercase()}
            STATUS: ${payment.status.uppercase()}
            --------------------------------
               OBRIGADO PELA PREFERENCIA
            --------------------------------
        """.trimIndent()

        // Mocking the print action
        println(receipt)
        Toast.makeText(context, "Imprimindo Recibo...", Toast.LENGTH_SHORT).show()
        
        // Example of how a real SDK might look:
        // Printer.init()
        // Printer.printText(receipt)
        // Printer.paperFeed(3)
    }
}
