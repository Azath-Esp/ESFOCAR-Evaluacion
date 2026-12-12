package com.duoc.esfocar.ui.home

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.duoc.esfocar.R
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import com.duoc.esfocar.ui.clima.ClimaScreen
import com.duoc.esfocar.model.Sede
import com.duoc.esfocar.model.Usuario
import com.duoc.esfocar.data.UsuarioDaoEnMemoria
import com.duoc.esfocar.repository.UsuarioRepository
import com.duoc.esfocar.viewmodel.ClimaViewModel
import com.duoc.esfocar.viewmodel.PerfilViewModel
import androidx.compose.material.icons.filled.Cloud
import kotlinx.coroutines.launch
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.data.DocumentoEntity
import com.duoc.esfocar.data.EvaluacionEntity
import com.duoc.esfocar.recursos.AlmacenDocumentos
import com.duoc.esfocar.ui.aspirante.FichaAspiranteActivity
import com.duoc.esfocar.ui.rubricas.RubricasActivity
import com.duoc.esfocar.ui.theme.AppEsfocar_Grupo15Theme

enum class HomeTab(val titulo: String, val icon: ImageVector) {
    EVALUACIONES("Evaluaciones", Icons.AutoMirrored.Filled.Assignment),
    DOCUMENTOS("Documentos", Icons.Filled.Description),
    CLIMA("Clima", Icons.Filled.Cloud),
    PERFIL("Perfil", Icons.Filled.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    perfilViewModel: PerfilViewModel,
    climaViewModel: ClimaViewModel? = null,
    correo: String = "",
    evaluaciones: List<EvaluacionEntity> = emptyList(),
    hayConexion: Boolean = true,
    documentos: List<DocumentoEntity> = emptyList(),
    sincronizando: Boolean = false,
    onSincronizar: () -> Unit = {},
    onEditarEvaluacion: (EvaluacionEntity, String) -> Unit = { _, _ -> },
    onEliminarEvaluacion: (EvaluacionEntity) -> Unit = {},
    onCargarDocumento: (Uri) -> Unit = {},
    onVisualizarDocumento: (DocumentoEntity) -> Unit = {},
    onEliminarDocumento: (DocumentoEntity) -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    val context = LocalContext.current
    var tabSeleccionada by rememberSaveable { mutableStateOf(HomeTab.EVALUACIONES) }
    var menuDesplegado by remember { mutableStateOf(false) }
    val rol = perfilViewModel.rol
    val nombreUsuario = perfilViewModel.usuario?.nombre.orEmpty()
    val sedeUsuario = perfilViewModel.usuario?.sede ?: Sede.SANTIAGO.nombre

    val launcherDocumento = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let(onCargarDocumento)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Image(
                        painter = painterResource(id = R.drawable.logo_esfocar),
                        contentDescription = "Logo ESFOCAR",
                        modifier = Modifier.height(34.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { menuDesplegado = true }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "Opciones",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    DropdownMenu(
                        expanded = menuDesplegado,
                        onDismissRequest = { menuDesplegado = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = nombreUsuario,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (correo.isNotEmpty()) correo else "docente@esfocar.cl",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            onClick = { menuDesplegado = false },
                            leadingIcon = {
                                Icon(Icons.Filled.Person, contentDescription = null)
                            }
                        )

                        HorizontalDivider()

                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = {
                                menuDesplegado = false
                                onCerrarSesion()
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                HomeTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = tabSeleccionada == tab,
                        onClick = { tabSeleccionada = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.titulo) },
                        label = { Text(tab.titulo) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (tabSeleccionada == HomeTab.EVALUACIONES && rol.puedeEvaluar) {
                FloatingActionButton(
                    onClick = {
                        val intent = Intent(context, RubricasActivity::class.java)
                        intent.putExtra(RubricasActivity.EXTRA_ROL, rol.nombre)
                        context.startActivity(intent)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nueva Evaluación")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = tabSeleccionada,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "CambioPestana"
            ) { pestana ->
                when (pestana) {
                    HomeTab.EVALUACIONES -> TabEvaluaciones(
                        nombre = nombreUsuario,
                        cargo = rol.nombre,
                        evaluaciones = if (!rol.veTodasLasEvaluaciones) {
                            evaluaciones.filter {
                                it.aspirante.contains(nombreUsuario, ignoreCase = true) ||
                                        nombreUsuario.contains(it.aspirante, ignoreCase = true)
                            }
                        } else {
                            evaluaciones
                        },
                        hayConexion = hayConexion,
                        sincronizando = sincronizando,
                        onSincronizar = onSincronizar,
                        onEditar = if (rol.puedeEditarEvaluaciones) onEditarEvaluacion else null,
                        onEliminar = if (rol.puedeEliminarEvaluaciones) onEliminarEvaluacion else null,
                        onEvaluacionClick = { evaluacion ->
                            val intent = Intent(context, FichaAspiranteActivity::class.java)
                            intent.putExtra(FichaAspiranteActivity.EXTRA_ASPIRANTE, evaluacion.aspirante)
                            context.startActivity(intent)
                        }
                    )
                    HomeTab.DOCUMENTOS -> TabDocumentos(
                        documentos = documentos,
                        soloLectura = !rol.puedeSubirDocumentos,
                        onCargarClick = {
                            launcherDocumento.launch(AlmacenDocumentos.TIPOS_PERMITIDOS)
                        },
                        onVisualizarClick = onVisualizarDocumento,
                        onEliminarClick = onEliminarDocumento
                    )
                    HomeTab.CLIMA -> if (climaViewModel != null) {
                        ClimaScreen(viewModel = climaViewModel, sede = sedeUsuario)
                    }
                    HomeTab.PERFIL -> TabPerfil(
                        perfilViewModel = perfilViewModel,
                        correo = correo,
                        onCerrarSesion = onCerrarSesion
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AppEsfocar_Grupo15Theme(darkTheme = false) {
        HomeScreen(
            perfilViewModel = PerfilViewModel(UsuarioRepository(UsuarioDaoEnMemoria())).apply {
                mostrar(Usuario("instructor@esfocar.cl", "Instructor Demo", "Instructor"))
            },
            correo = "instructor@esfocar.cl"
        )
    }
}
