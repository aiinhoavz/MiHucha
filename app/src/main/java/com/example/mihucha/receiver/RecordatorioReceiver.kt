package com.example.mihucha.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.mihucha.utils.NotificationHelper

class RecordatorioReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val texto =
            intent.getStringExtra("texto")
                ?: "Tienes un recordatorio"

        NotificationHelper.mostrarNotificacion(
            context,
            "⏰ Recordatorio MiHucha",
            texto
        )
    }
}