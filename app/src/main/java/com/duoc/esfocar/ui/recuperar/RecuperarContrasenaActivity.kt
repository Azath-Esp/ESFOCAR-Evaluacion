package com.duoc.esfocar.ui.recuperar

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.duoc.esfocar.recursos.NotificadorCodigo
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme
import com.duoc.esfocar.viewmodel.RecuperarContrasenaViewModel
import kotlinx.coroutines.launch

class RecuperarContrasenaActivity : ComponentActivity() {

    private val recuperarViewModel: RecuperarContrasenaViewModel by viewModels { RecuperarContrasenaViewModel.Factory }

    private val pedirPermisoNotificaciones =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) {
                enviarCodigo()
            } else {
                avisar("Sin permiso de notificaciones no podemos enviarte el código")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppEsfocar_Grupo15Theme {
                RecuperarContrasenaScreen(
                    viewModel = recuperarViewModel,
                    onEnviarCodigoClick = { solicitarCodigo() },
                    onRestablecerClick = {
                        lifecycleScope.launch {
                            if (recuperarViewModel.restablecer()) {
                                avisar("Contraseña actualizada. Ya puedes iniciar sesión")
                                finish()
                            }
                        }
                    },
                    onVolverClick = { finish() }
                )
            }
        }
    }

    private fun solicitarCodigo() {
        if (!NotificadorCodigo.tienePermiso(this) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedirPermisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            enviarCodigo()
        }
    }

    private fun enviarCodigo() {
        lifecycleScope.launch {
            val codigo = recuperarViewModel.solicitarCodigo() ?: return@launch
            if (NotificadorCodigo.enviar(this@RecuperarContrasenaActivity, codigo)) {
                avisar("Te enviamos el código en una notificación")
            } else {
                recuperarViewModel.usarOtroCorreo()
                avisar("No se pudo mostrar la notificación con el código")
            }
        }
    }

    private fun avisar(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}
