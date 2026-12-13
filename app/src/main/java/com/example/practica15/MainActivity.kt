package com.example.practica15

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {

    private val tokenFcm = mutableStateOf("")

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificacionesUtils.createNotificationChannel(this)

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val token = task.result
                    tokenFcm.value = token
                    Log.d("FCM_TOKEN", token)
                } else {
                    Log.e(
                        "FCM_TOKEN",
                        "No se pudo obtener el token",
                        task.exception
                    )
                }
            }

        setContent {
            NotificacionScreen(
                tokenFcm = tokenFcm.value,
                onMostrarNotificacion = {
                    NotificacionesUtils.showNotification(
                        this,
                        "Notificación local",
                        "La notificación funciona correctamente"
                    )
                }
            )
        }
    }
}