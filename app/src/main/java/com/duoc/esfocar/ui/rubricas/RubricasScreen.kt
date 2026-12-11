package com.duoc.esfocar.ui.rubricas

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.model.Rol
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme
import com.duoc.esfocar.viewmodel.EstadoRubricas
import com.duoc.esfocar.viewmodel.RubricasViewModel

@Composable
fun RubricasScreen(
    viewModel: RubricasViewModel,
    rol: Rol,
    onBackClick: () -> Unit = {},
    onIniciarEvaluacion: (RubricaItem) -> Unit = {}
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.mensajeMostrado()
        }
    }

    RubricasContenido(
        estado = estado,
        rol = rol,
        onBackClick = onBackClick,
        onRecargar = { viewModel.recargar() },
        onNuevaClick = { viewModel.abrirNueva() },
        onEditarClick = { viewModel.abrirEdicion(it) },
        onEliminarClick = { viewModel.solicitarEliminacion(it) },
        onIniciarEvaluacion = onIniciarEvaluacion
    )

    estado.formulario?.let { formulario ->
        FormularioRubricaDialog(
            formulario = formulario,
            guardando = estado.guardando,
            onTituloChange = viewModel::onTituloChange,
            onCategoriaChange = viewModel::onCategoriaChange,
            onDescripcionChange = viewModel::onDescripcionChange,
            onCriterioNombreChange = viewModel::onCriterioNombreChange,
            onCriterioPonderacionChange = viewModel::onCriterioPonderacionChange,
            onAgregarCriterio = viewModel::agregarCriterio,
            onQuitarCriterio = viewModel::quitarCriterio,
            onGuardar = viewModel::guardarFormulario,
            onCancelar = viewModel::cerrarFormulario
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RubricasContenido(
    estado: EstadoRubricas,
    rol: Rol,
    onBackClick: () -> Unit = {},
    onRecargar: () -> Unit = {},
    onNuevaClick: () -> Unit = {},
    onEditarClick: (RubricaItem) -> Unit = {},
    onEliminarClick: (RubricaItem) -> Unit = {},
    onIniciarEvaluacion: (RubricaItem) -> Unit = {}
) {
    var categoriaSeleccionada by rememberSaveable { mutableStateOf("Todas") }
    var rubricaAEliminar by remember { mutableStateOf<RubricaItem?>(null) }

    val categorias = listOf("Todas") + estado.rubricas.map { it.categoria }.distinct()
    val rubricasFiltradas = if (categoriaSeleccionada == "Todas") {
        estado.rubricas
    } else {
        estado.rubricas.filter { it.categoria.equals(categoriaSeleccionada, ignoreCase = true) }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Rúbricas de Evaluación",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onRecargar, enabled = !estado.cargando) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Actualizar rúbricas",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            if (rol.puedeGestionarRubricas) {
                ExtendedFloatingActionButton(
                    onClick = onNuevaClick,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Nueva rúbrica") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            AnimatedVisibility(visible = estado.cargando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categorias.forEach { cat ->
                    FilterChip(
                        selected = categoriaSeleccionada == cat,
                        onClick = { categoriaSeleccionada = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Instrumentos disponibles (${rubricasFiltradas.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (estado.desdeServidor) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (estado.desdeServidor) "Servidor" else "Locales",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(rubricasFiltradas, key = { it.id }) { rubrica ->
                    TarjetaRubrica(
                        rubrica = rubrica,
                        puedeGestionar = rol.puedeGestionarRubricas,
                        puedeEvaluar = rol.puedeEvaluar,
                        onEditarClick = { onEditarClick(rubrica) },
                        onEliminarClick = { rubricaAEliminar = rubrica },
                        onIniciarClick = { onIniciarEvaluacion(rubrica) }
                    )
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    rubricaAEliminar?.let { rubrica ->
        AlertDialog(
            onDismissRequest = { rubricaAEliminar = null },
            title = { Text("Eliminar rúbrica") },
            text = { Text("Se eliminará \"${rubrica.titulo}\" del servidor. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    onEliminarClick(rubrica)
                    rubricaAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { rubricaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun TarjetaRubrica(
    rubrica: RubricaItem,
    puedeGestionar: Boolean,
    puedeEvaluar: Boolean,
    onEditarClick: () -> Unit,
    onEliminarClick: () -> Unit,
    onIniciarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = rubrica.categoria,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${rubrica.tiempoEstimadoMinutos} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = rubrica.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = rubrica.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Checklist,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${rubrica.criterios.size} criterios de evaluación definidos",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (puedeGestionar) {
                    OutlinedButton(
                        onClick = onEditarClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Editar")
                    }
                    IconButton(onClick = onEliminarClick) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Eliminar rúbrica",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                if (puedeEvaluar) {
                    Button(
                        onClick = onIniciarClick,
                        modifier = Modifier.weight(1.5f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Evaluar")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Rúbricas Administrador", showBackground = true)
@Composable
fun RubricasScreenPreviewClaro() {
    AppEsfocar_Grupo15Theme(darkTheme = false) {
        RubricasContenido(estado = EstadoRubricas(), rol = Rol.Administrador)
    }
}

@Preview(name = "Rúbricas Instructor Modo Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun RubricasScreenPreviewOscuro() {
    AppEsfocar_Grupo15Theme(darkTheme = true) {
        RubricasContenido(estado = EstadoRubricas(), rol = Rol.Instructor)
    }
}
