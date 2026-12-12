package com.duoc.esfocar.ui.home

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.duoc.esfocar.model.Sede
import com.duoc.esfocar.model.Usuario
import com.duoc.esfocar.viewmodel.ClimaViewModel
import com.duoc.esfocar.viewmodel.PerfilViewModel
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.duoc.esfocar.MainActivity
import com.duoc.esfocar.recursos.AlmacenDocumentos
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme
import com.duoc.esfocar.viewmodel.DocumentosViewModel
import com.duoc.esfocar.viewmodel.EvaluacionesViewModel

class HomeActivity : ComponentActivity() {

    companion object {
        const val EXTRA_NOMBRE = "nombre"
        const val EXTRA_CORREO = "correo"
        const val EXTRA_CARGO = "cargo"
        const val EXTRA_SEDE = "sede"
    }

    private val evaluacionesViewModel: EvaluacionesViewModel by viewModels()
    private val documentosViewModel: DocumentosViewModel by viewModels()
    private val perfilViewModel: PerfilViewModel by viewModels { PerfilViewModel.Factory }
    private val climaViewModel: ClimaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val nombre = intent.getStringExtra(EXTRA_NOMBRE).orEmpty()
        val correo = intent.getStringExtra(EXTRA_CORREO).orEmpty()
        val cargo = intent.getStringExtra(EXTRA_CARGO).orEmpty().ifBlank { "Docente" }
        val sede = intent.getStringExtra(EXTRA_SEDE).orEmpty().ifBlank { Sede.SANTIAGO.nombre }

        if (perfilViewModel.usuario == null) {
            perfilViewModel.mostrar(Usuario(correo, nombre, cargo, sede))
        }
        lifecycleScope.launch { perfilViewModel.cargar(correo) }

        setContent {
            val evaluaciones by evaluacionesViewModel.evaluaciones.collectAsState(initial = emptyList())
            val hayConexion by evaluacionesViewModel.hayConexion.collectAsState(initial = true)
            val documentos by documentosViewModel.documentos.collectAsState(initial = emptyList())
            val mensajeServidor = evaluacionesViewModel.mensaje
            androidx.compose.runtime.LaunchedEffect(mensajeServidor) {
                mensajeServidor?.let {
                    Toast.makeText(this@HomeActivity, it, Toast.LENGTH_LONG).show()
                    evaluacionesViewModel.mensajeMostrado()
                }
            }

            AppEsfocar_Grupo15Theme {
                HomeScreen(
                    perfilViewModel = perfilViewModel,
                    climaViewModel = climaViewModel,
                    correo = correo,
                    evaluaciones = evaluaciones,
                    hayConexion = hayConexion,
                    documentos = documentos,
                    sincronizando = evaluacionesViewModel.sincronizando,
                    onSincronizar = { evaluacionesViewModel.sincronizar() },
                    onEditarEvaluacion = { evaluacion, texto -> evaluacionesViewModel.editarObservaciones(evaluacion, texto) },
                    onEliminarEvaluacion = { evaluacion -> evaluacionesViewModel.eliminar(evaluacion) },
                    onCargarDocumento = { uri ->
                        documentosViewModel.cargar(uri) { mensaje ->
                            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onVisualizarDocumento = { documento ->
                        if (!AlmacenDocumentos.abrir(this, documento)) {
                            Toast.makeText(this, "No hay una aplicación para abrir ${documento.nombre}", Toast.LENGTH_LONG).show()
                        }
                    },
                    onEliminarDocumento = { documento ->
                        documentosViewModel.eliminar(documento) {
                            Toast.makeText(this, "Documento eliminado", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCerrarSesion = {
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                )
            }
        }
    }
}
