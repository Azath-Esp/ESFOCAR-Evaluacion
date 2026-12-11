package com.duoc.esfocar.ui.rubricas

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.duoc.esfocar.model.Rol
import com.duoc.esfocar.viewmodel.RubricasViewModel
import com.duoc.esfocar.ui.evaluacion.EvaluacionActivity
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme

class RubricasActivity : ComponentActivity() {

    companion object {
        const val EXTRA_ROL = "rol"
    }

    private val rubricasViewModel: RubricasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val rol = Rol.desdeNombre(intent.getStringExtra(EXTRA_ROL).orEmpty())

        setContent {
            AppEsfocar_Grupo15Theme {
                RubricasScreen(
                    viewModel = rubricasViewModel,
                    rol = rol,
                    onBackClick = {
                        finish()
                    },
                    onIniciarEvaluacion = { rubrica ->
                        val intent = Intent(this, EvaluacionActivity::class.java)
                        intent.putExtra(EvaluacionActivity.EXTRA_RUBRICA_ID, rubrica.id)
                        intent.putExtra(EvaluacionActivity.EXTRA_RUBRICA, RubricaSeleccionada.aJson(rubrica))
                        startActivity(intent)
                    }
                )
            }
        }
    }
}
