package com.duoc.esfocar.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import com.duoc.esfocar.ui.theme.Aprobado
import com.duoc.esfocar.ui.theme.Pendiente
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duoc.esfocar.data.EvaluacionEntity
import java.util.Locale

@Composable
fun TabEvaluaciones(
    nombre: String,
    cargo: String = "Docente",
    evaluaciones: List<EvaluacionEntity>,
    hayConexion: Boolean,
    sincronizando: Boolean = false,
    onSincronizar: () -> Unit = {},
    onEditar: ((EvaluacionEntity, String) -> Unit)? = null,
    onEliminar: ((EvaluacionEntity) -> Unit)? = null,
    onEvaluacionClick: (EvaluacionEntity) -> Unit = {}
) {
    val esEstudiante = cargo.equals("Estudiante", ignoreCase = true)
    var evaluacionAEditar by remember { mutableStateOf<EvaluacionEntity?>(null) }
    var textoEdicion by remember { mutableStateOf("") }
    var evaluacionAEliminar by remember { mutableStateOf<EvaluacionEntity?>(null) }

    evaluacionAEditar?.let { evaluacion ->
        AlertDialog(
            onDismissRequest = { evaluacionAEditar = null },
            title = { Text("Editar retroalimentación") },
            text = {
                OutlinedTextField(
                    value = textoEdicion,
                    onValueChange = { textoEdicion = it },
                    label = { Text("Retroalimentación pedagógica") },
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onEditar?.invoke(evaluacion, textoEdicion)
                    evaluacionAEditar = null
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { evaluacionAEditar = null }) { Text("Cancelar") }
            }
        )
    }

    evaluacionAEliminar?.let { evaluacion ->
        AlertDialog(
            onDismissRequest = { evaluacionAEliminar = null },
            title = { Text("Eliminar evaluación") },
            text = { Text("Se eliminará la evaluación de ${evaluacion.aspirante}. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminar?.invoke(evaluacion)
                    evaluacionAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { evaluacionAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Bienvenido, ${if (nombre.isNotEmpty()) nombre else if (esEstudiante) "Estudiante" else "Docente"}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = if (esEstudiante) "Portal del Estudiante: mis evaluaciones y calificaciones" else "Escuela de Formación, Sistema de Evaluación Práctica",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedContent(
                    targetState = hayConexion,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "CambioEstadoRed"
                ) { conectado ->
                    val colorEstado = if (conectado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (conectado) Icons.Filled.Wifi else Icons.Filled.WifiOff,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colorEstado
                        )
                        Text(
                            text = if (conectado) {
                                "Conectado a la red"
                            } else {
                                val guardadas = if (evaluaciones.size == 1) "1 evaluación guardada" else "${evaluaciones.size} evaluaciones guardadas"
                                "Modo Terreno sin conexión: $guardadas en el teléfono"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colorEstado,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (esEstudiante) "Mis Evaluaciones (${evaluaciones.size})" else "Evaluaciones Recientes (${evaluaciones.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onSincronizar, enabled = !sincronizando) {
                Text(if (sincronizando) "Sincronizando..." else "Sincronizar ahora")
            }
        }

        if (evaluaciones.isEmpty()) {
            Text(
                text = if (esEstudiante) "Aún no tienes evaluaciones registradas por tus instructores de terreno." else "Aún no hay evaluaciones guardadas. Usa el botón + para evaluar a un aspirante.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }

        evaluaciones.forEach { evaluacion ->
            TarjetaEvaluacion(
                aspirante = evaluacion.aspirante,
                rubrica = evaluacion.rubricaTitulo,
                calificacion = String.format(Locale.US, "%.2f", evaluacion.nota),
                estado = if (evaluacion.aprobada) "Aprobado" else "No aprobado",
                observaciones = evaluacion.observaciones,
                sincronizado = evaluacion.sincronizada,
                onEditar = onEditar?.let { { textoEdicion = evaluacion.observaciones; evaluacionAEditar = evaluacion } },
                onEliminar = onEliminar?.let { { evaluacionAEliminar = evaluacion } },
                onClick = { onEvaluacionClick(evaluacion) }
            )
        }
    }
}

@Composable
fun TarjetaEvaluacion(
    aspirante: String,
    rubrica: String,
    calificacion: String,
    estado: String,
    observaciones: String? = null,
    sincronizado: Boolean = true,
    onEditar: (() -> Unit)? = null,
    onEliminar: (() -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = aspirante,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = rubrica,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (sincronizado) Icons.Filled.CheckCircle else Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = if (sincronizado) Aprobado else Pendiente
                    )
                    Text(
                        text = if (sincronizado) "Sincronizado con servidor" else "Pendiente de sincronizar",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sincronizado) Aprobado else Pendiente
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Estado: $estado",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (estado == "Aprobado") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
                if (!observaciones.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Retroalimentación: \"$observaciones\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ver ficha completa y promedio",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = calificacion,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 14.sp
                    )
                }
                Row {
                    if (onEditar != null) {
                        IconButton(onClick = onEditar) {
                            Icon(Icons.Filled.Edit, contentDescription = "Editar retroalimentación", modifier = Modifier.size(18.dp))
                        }
                    }
                    if (onEliminar != null) {
                        IconButton(onClick = onEliminar) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Eliminar evaluación",
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
