package com.duoc.esfocar.recursos

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.duoc.esfocar.R

object NotificadorCodigo {

    private const val CANAL = "recuperacion_contrasena"
    private const val ID_NOTIFICACION = 2001

    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun enviar(context: Context, codigo: String): Boolean {
        if (!tienePermiso(context)) return false
        crearCanal(context)

        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle("Código para recuperar tu contraseña")
            .setContentText("Tu código es $codigo. Vence en 10 minutos.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(ID_NOTIFICACION, notificacion)
            true
        } catch (e: SecurityException) {
            false
        }
    }

    private fun crearCanal(context: Context) {
        val canal = NotificationChannel(CANAL, "Recuperación de contraseña", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Códigos de verificación para cambiar la contraseña"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }
}
