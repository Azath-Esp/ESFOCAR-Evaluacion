package com.duoc.esfocar.ui.recuperar

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme
import com.duoc.esfocar.viewmodel.RecuperarContrasenaViewModel
import kotlinx.coroutines.launch

class RecuperarContrasenaActivity : ComponentActivity() {

    private val recuperarViewModel: RecuperarContrasenaViewModel by viewModels { RecuperarContrasenaViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppEsfocar_Grupo15Theme {
                RecuperarContrasenaScreen(
                    viewModel = recuperarViewModel,
                    onRestablecerClick = {
                        lifecycleScope.launch {
                            if (recuperarViewModel.restablecer()) {
                                Toast.makeText(
                                    this@RecuperarContrasenaActivity,
                                    "Contraseña actualizada. Ya puedes iniciar sesión",
                                    Toast.LENGTH_LONG
                                ).show()
                                finish()
                            }
                        }
                    },
                    onVolverClick = { finish() }
                )
            }
        }
    }
}
